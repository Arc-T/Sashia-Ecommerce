package com.sashia.ecommerce.catalog.product.internal;

import com.sashia.ecommerce.catalog.attribute.Attribute;
import com.sashia.ecommerce.catalog.attribute.internal.AttributeValue;
import com.sashia.ecommerce.catalog.category.Category;
import com.sashia.ecommerce.catalog.item.Item;
import com.sashia.ecommerce.catalog.item.ItemMapper;
import com.sashia.ecommerce.catalog.item.dto.ItemType;
import com.sashia.ecommerce.catalog.item.internal.ItemVariantAttributeValue;
import com.sashia.ecommerce.catalog.item.variant.ItemVariant;
import com.sashia.ecommerce.catalog.item.variant.status.ItemVariantStatusCode;
import com.sashia.ecommerce.catalog.product.Product;
import com.sashia.ecommerce.catalog.product.dto.ProductCreateRequest;
import com.sashia.ecommerce.catalog.product.dto.ProductResponse;
import com.sashia.ecommerce.catalog.product.dto.ProductUpdateRequest;
import com.sashia.ecommerce.catalog.product.dto.ProductVariantRequest;
import com.sashia.ecommerce.catalog.tag.Tag;
import com.sashia.ecommerce.media.dto.MediaResponse;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public final class ProductMapper {

    record ResolvedAttributeValue(Attribute attribute, AttributeValue value) {
    }

    private ProductMapper() {
    }

    public static Product toEntity(
            ProductCreateRequest request,
            Category category,
            Set<Tag> tags,
            List<List<ResolvedAttributeValue>> resolvedVariantAttributes
    ) {
        Item item = new Item();
        item.setItemType(ItemType.PRODUCT);
        item.setTitle(request.title());
        item.setCategory(category);
        item.setFeatured(request.featured());
        item.setTags(tags);

        List<ProductVariantRequest> variants = request.variants();
        for (int i = 0; i < variants.size(); i++) {
            item.addItemVariant(toVariant(variants.get(i), resolvedVariantAttributes.get(i)));
        }

        Product product = new Product();
        product.setItem(item);
        product.setDescription(request.description());
        return product;
    }

    /**
     * Existing variants are matched by id, new ones (id == null) are added, unlisted ones are removed.
     */
    public static void update(
            Product product,
            ProductUpdateRequest request,
            Category category,
            Set<Tag> tags,
            List<List<ResolvedAttributeValue>> resolvedVariantAttributes
    ) {
        Item item = product.getItem();
        item.setTitle(request.title());
        item.setCategory(category);
        item.setFeatured(request.featured());
        item.getTags().clear();
        item.getTags().addAll(tags);
        product.setDescription(request.description());

        Map<Long, ItemVariant> existing = item.getItemVariants().stream()
                .collect(Collectors.toMap(ItemVariant::getId, Function.identity()));
        Set<Long> keptIds = new HashSet<>();

        List<ProductVariantRequest> variants = request.variants();
        for (int i = 0; i < variants.size(); i++) {
            ProductVariantRequest variantRequest = variants.get(i);
            List<ResolvedAttributeValue> attrs = resolvedVariantAttributes.get(i);
            if (variantRequest.id() == null) {
                item.addItemVariant(toVariant(variantRequest, attrs));
            } else {
                ItemVariant variant = existing.get(variantRequest.id());
                apply(variant, variantRequest);
                syncAttributeValues(variant, attrs);
                keptIds.add(variantRequest.id());
            }
        }
        item.getItemVariants().removeIf(v -> v.getId() != null && !keptIds.contains(v.getId()));
    }

    public static ProductResponse toResponse(Product product, List<MediaResponse> media) {
        Item item = product.getItem();
        return new ProductResponse(
                product.getId(),
                item.getTitle(),
                item.getCategory().getId(),
                item.isFeatured(),
                product.getDescription(),
                item.getTags().stream().map(Tag::getId).collect(Collectors.toCollection(LinkedHashSet::new)),
                item.getItemVariants().stream().map(ItemMapper::toItemVariantDTO).toList(),
                media,
                item.getCreatedAt(),
                item.getUpdatedAt()
        );
    }

    /* ********************************** HELPERS ************************************* */

    private static ItemVariant toVariant(ProductVariantRequest request, List<ResolvedAttributeValue> attrs) {
        ItemVariant variant = new ItemVariant();
        apply(variant, request);
        syncAttributeValues(variant, attrs);
        return variant;
    }

    private static void apply(ItemVariant variant, ProductVariantRequest request) {
        variant.setUnitPrice(request.unitPrice());
        variant.setCurrency(request.currency());
        variant.setStock(request.stock());
        variant.setStatus(request.stock() > 0 ? ItemVariantStatusCode.MARKETABLE : ItemVariantStatusCode.OUT_OF_STOCK);
    }

    /**
     * Reconciles variant attribute values in-place so Hibernate never violates
     * {@code uk_item_variant_attribute_values_item_variant_attribute_attribute_value} on update.
     */
    private static void syncAttributeValues(ItemVariant variant, List<ResolvedAttributeValue> desired) {
        Set<String> desiredKeys = desired.stream()
                .map(r -> pairKey(r.attribute().getId(), r.value().getId()))
                .collect(Collectors.toSet());

        variant.getItemVariantAttributeValues().removeIf(existing ->
                !desiredKeys.contains(pairKey(existing.getAttribute().getId(), existing.getAttributeValue().getId())));

        Set<String> keptKeys = variant.getItemVariantAttributeValues().stream()
                .map(ivav -> pairKey(ivav.getAttribute().getId(), ivav.getAttributeValue().getId()))
                .collect(Collectors.toSet());

        for (ResolvedAttributeValue entry : desired) {
            if (!keptKeys.contains(pairKey(entry.attribute().getId(), entry.value().getId()))) {
                variant.addAttributeValue(entry.attribute(), entry.value());
            }
        }
    }

    private static String pairKey(Long attributeId, Long valueId) {
        return attributeId + ":" + valueId;
    }

}
