package com.sashia.ecommerce.storefront.internal;

import com.sashia.ecommerce.catalog.attribute.dto.AttributeResponse;
import com.sashia.ecommerce.catalog.attribute.dto.AttributeValueRequest;
import com.sashia.ecommerce.catalog.category.dto.CategoryResponse;
import com.sashia.ecommerce.catalog.item.ItemVariantResponse;
import com.sashia.ecommerce.catalog.item.dto.ItemSummaryResponse;
import com.sashia.ecommerce.catalog.item.dto.PriceResponse;
import com.sashia.ecommerce.catalog.product.dto.ProductResponse;
import com.sashia.ecommerce.catalog.tag.dto.TagResponse;
import com.sashia.ecommerce.media.dto.MediaResponse;
import com.sashia.ecommerce.ordering.delivery.internal.DeliveryDTO;
import com.sashia.ecommerce.pricing.CurrencyCode;
import com.sashia.ecommerce.storefront.dto.*;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class StorefrontMapper {

    private StorefrontMapper() {
    }

    public static StorefrontProductSummaryResponse toProductSummary(
            ItemSummaryResponse item,
            String categoryName,
            List<MediaResponse> media
    ) {
        List<StorefrontVariantResponse> variants = mapVariants(item.itemVariants());
        StorefrontVariantResponse lowest = variants.stream()
                .filter(v -> v.finalPrice() != null)
                .min(Comparator.comparing(StorefrontVariantResponse::finalPrice))
                .orElse(variants.isEmpty() ? null : variants.getFirst());

        String thumbnailUrl = (media == null || media.isEmpty()) ? null : media.getFirst().url();
        boolean inStock = variants.stream().anyMatch(v -> v.quantity() != null && v.quantity() > 0);

        return new StorefrontProductSummaryResponse(
                item.id(),
                item.title(),
                item.categoryId(),
                categoryName,
                thumbnailUrl,
                lowest != null ? lowest.unitPrice() : null,
                lowest != null ? lowest.finalPrice() : null,
                lowest != null ? lowest.currency() : CurrencyCode.IRR,
                inStock,
                variants
        );
    }

    public static StorefrontProductDetailResponse toProductDetail(
            ProductResponse product,
            String categoryName,
            Map<Long, String> tagNames
    ) {
        List<String> tags = product.tagIds() == null
                ? List.of()
                : product.tagIds().stream()
                .map(tagNames::get)
                .filter(Objects::nonNull)
                .toList();

        List<StorefrontMediaResponse> media = product.media() == null
                ? List.of()
                : product.media().stream()
                .map(StorefrontMapper::toMedia)
                .toList();

        return new StorefrontProductDetailResponse(
                product.id(),
                product.title(),
                product.categoryId(),
                categoryName,
                product.featured(),
                product.description(),
                tags,
                media,
                mapVariants(product.variants())
        );
    }

    public static StorefrontVariantResponse toVariant(ItemVariantResponse variant) {
        PriceResponse price = variant.priceable();
        BigDecimal unitPrice = price != null ? price.unitPrice() : null;
        BigDecimal finalPrice = price != null ? (price.total() != null ? price.total() : price.unitPrice()) : null;
        BigDecimal discount = price != null ? price.totalDiscountAmount() : null;
        CurrencyCode currency = price != null && price.currency() != null ? price.currency() : CurrencyCode.IRR;

        List<StorefrontVariantAttributeResponse> attributes = variant.attributes() == null
                ? List.of()
                : variant.attributes().stream()
                .map(attr -> new StorefrontVariantAttributeResponse(attr.attributeName(), attr.value()))
                .toList();

        return new StorefrontVariantResponse(
                variant.id(),
                variant.quantity(),
                unitPrice,
                finalPrice,
                discount,
                currency,
                attributes
        );
    }

    public static StorefrontMediaResponse toMedia(MediaResponse media) {
        return new StorefrontMediaResponse(media.id(), media.url(), media.description());
    }

    public static StorefrontCategoryResponse toCategory(CategoryResponse category) {
        return new StorefrontCategoryResponse(
                category.id(),
                category.name(),
                category.url(),
                category.icon(),
                category.parentId(),
                category.displayOrder(),
                category.description()
        );
    }

    public static StorefrontAttributeFilterResponse toAttributeFilter(AttributeResponse attribute) {
        List<String> values = attribute.values() == null
                ? List.of()
                : attribute.values().stream()
                .map(AttributeValueRequest::value)
                .filter(Objects::nonNull)
                .toList();

        return new StorefrontAttributeFilterResponse(
                attribute.id(),
                attribute.name(),
                attribute.categoryId(),
                values
        );
    }

    public static StorefrontTagResponse toTag(TagResponse tag) {
        return new StorefrontTagResponse(tag.id(), tag.name());
    }

    public static StorefrontFiltersResponse toFilters(
            List<StorefrontCategoryResponse> categories,
            List<StorefrontAttributeFilterResponse> attributes,
            List<StorefrontTagResponse> tags
    ) {
        return new StorefrontFiltersResponse(categories, attributes, tags);
    }

    public static StorefrontDeliveryMethodResponse toDeliveryMethod(DeliveryDTO delivery) {
        return new StorefrontDeliveryMethodResponse(
                delivery.id(),
                delivery.name(),
                delivery.unitPrice(),
                delivery.currency(),
                delivery.description()
        );
    }

    /* ********************************** HELPERS ************************************* */

    private static List<StorefrontVariantResponse> mapVariants(List<ItemVariantResponse> variants) {
        if (variants == null || variants.isEmpty())
            return List.of();
        return variants.stream().map(StorefrontMapper::toVariant).toList();
    }

}
