package com.sashia.ecommerce.catalog.product.internal;

import com.sashia.ecommerce.catalog.attribute.Attribute;
import com.sashia.ecommerce.catalog.attribute.AttributeService;
import com.sashia.ecommerce.catalog.attribute.internal.AttributeValue;
import com.sashia.ecommerce.catalog.category.Category;
import com.sashia.ecommerce.catalog.category.CategoryRepository;
import com.sashia.ecommerce.catalog.item.Item;
import com.sashia.ecommerce.catalog.item.ItemMapper;
import com.sashia.ecommerce.catalog.item.ItemRepository;
import com.sashia.ecommerce.catalog.item.dto.ItemSummaryResponse;
import com.sashia.ecommerce.catalog.item.dto.ItemType;
import com.sashia.ecommerce.catalog.item.internal.ItemSpecification;
import com.sashia.ecommerce.catalog.item.internal.ProductSearchRequest;
import com.sashia.ecommerce.catalog.item.variant.ItemVariant;
import com.sashia.ecommerce.catalog.product.Product;
import com.sashia.ecommerce.catalog.product.ProductRepository;
import com.sashia.ecommerce.catalog.product.ProductService;
import com.sashia.ecommerce.catalog.product.dto.ProductCreateRequest;
import com.sashia.ecommerce.catalog.product.dto.ProductResponse;
import com.sashia.ecommerce.catalog.product.dto.ProductUpdateRequest;
import com.sashia.ecommerce.catalog.product.dto.ProductVariantAttributeRequest;
import com.sashia.ecommerce.catalog.product.dto.ProductVariantRequest;
import com.sashia.ecommerce.catalog.tag.Tag;
import com.sashia.ecommerce.catalog.tag.TagService;
import com.sashia.ecommerce.media.MediaResourceType;
import com.sashia.ecommerce.media.MediaService;
import com.sashia.ecommerce.promotion.engine.PromotionEngine;
import com.sashia.ecommerce.promotion.engine.dto.ItemPromotionRequest;
import com.sashia.shared.exception.BusinessRuleException;
import com.sashia.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductServiceImpl implements ProductService {

    private final TagService tagService;
    private final MediaService mediaService;
    private final ItemRepository itemRepository;
    private final PromotionEngine promotionEngine;
    private final AttributeService attributeService;
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    @Override
    @Transactional
    public Long create(ProductCreateRequest request) {
        Category category = findProductCategory(request.categoryId());
        Set<Tag> tags = tagService.findAllByIds(request.tagIds());
        var resolvedAttributes = validateAndResolveVariantAttributes(category.getId(), request.variants());

        Product product = productRepository.save(ProductMapper.toEntity(request, category, tags, resolvedAttributes));

        syncMedia(product.getId(), request.mediaIds());
        return product.getId();
    }

    @Override
    public Optional<ProductResponse> read(Long id) {
        return productRepository.findByIdWithItem(id).map(product -> {
            promotionEngine.apply(new ItemPromotionRequest(List.copyOf(product.getItem().getItemVariants())));
            return ProductMapper.toResponse(product, mediaService.readByResource(MediaResourceType.PRODUCT, id));
        });
    }

    @Override
    public Page<ItemSummaryResponse> readAll(Pageable pageable, ProductSearchRequest search) {
        Page<Item> items = itemRepository.findAll(ItemSpecification.bySearch(search), pageable);

        promotionEngine.apply(new ItemPromotionRequest(
                items.stream().flatMap(item -> item.getItemVariants().stream()).toList()));

        return items.map(ItemMapper::toResponse);
    }

    @Override
    @Transactional
    public void update(Long id, ProductUpdateRequest request) {
        Product product = productRepository.findByIdWithItem(id)
                .orElseThrow(() -> new ResourceNotFoundException("product.not.found"));

        requireOwnVariants(product, request.variants());
        Category category = findProductCategory(request.categoryId());
        Set<Tag> tags = tagService.findAllByIds(request.tagIds());
        var resolvedAttributes = validateAndResolveVariantAttributes(category.getId(), request.variants());

        ProductMapper.update(product, request, category, tags, resolvedAttributes);

        syncMedia(id, request.mediaIds());
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!productRepository.existsByIdAndItemDeletedAtIsNull(id))
            throw new ResourceNotFoundException("product.not.found");

        itemRepository.deleteById(id);
        mediaService.deleteByResource(MediaResourceType.PRODUCT, id);
    }

    /* ********************************** HELPERS ************************************* */

    private void syncMedia(Long productId, List<Long> mediaIds) {
        if (mediaIds != null)
            mediaService.sync(MediaResourceType.PRODUCT, productId, mediaIds);
    }

    private Category findProductCategory(Long categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("category.not.found"));
        if (category.getItemType() != ItemType.PRODUCT)
            throw new BusinessRuleException("product.category.invalid");
        return category;
    }

    private void requireOwnVariants(Product product, List<ProductVariantRequest> variants) {
        Set<Long> ownIds = product.getItem().getItemVariants().stream()
                .map(ItemVariant::getId).collect(Collectors.toSet());
        for (ProductVariantRequest variant : variants)
            if (variant.id() != null && !ownIds.contains(variant.id()))
                throw new ResourceNotFoundException("product.variant.not.found");
    }

    /**
     * Validates that every variant provides all mandatory attributes for the category and that
     * every supplied attribute and attribute value belongs to the category and attribute respectively.
     */
    private List<List<ProductMapper.ResolvedAttributeValue>> validateAndResolveVariantAttributes(
            Long categoryId,
            List<ProductVariantRequest> variants
    ) {
        List<Attribute> categoryAttributes = attributeService.findAllByCategoryIdWithValues(categoryId);

        Map<Long, Attribute> attributesById = categoryAttributes.stream()
                .collect(Collectors.toMap(Attribute::getId, Function.identity()));

        Map<Long, Map<Long, AttributeValue>> valuesByAttributeId = new HashMap<>();
        Set<Long> requiredAttributeIds = new HashSet<>();

        for (Attribute attribute : categoryAttributes) {
            if (Boolean.TRUE.equals(attribute.getIsRequired())) {
                requiredAttributeIds.add(attribute.getId());
            }
            Map<Long, AttributeValue> valueMap = attribute.getAttributeValues() == null
                    ? Map.of()
                    : attribute.getAttributeValues().stream()
                    .collect(Collectors.toMap(AttributeValue::getId, Function.identity()));
            valuesByAttributeId.put(attribute.getId(), valueMap);
        }

        List<List<ProductMapper.ResolvedAttributeValue>> resolvedPerVariant = new ArrayList<>(variants.size());

        for (ProductVariantRequest variant : variants) {
            List<ProductVariantAttributeRequest> requested = variant.attributes() == null
                    ? List.of()
                    : variant.attributes();

            Set<Long> providedAttributeIds = new HashSet<>();
            Set<String> seenPairs = new HashSet<>();
            List<ProductMapper.ResolvedAttributeValue> resolved = new ArrayList<>(requested.size());

            for (ProductVariantAttributeRequest entry : requested) {
                Attribute attribute = attributesById.get(entry.attributeId());
                if (attribute == null) {
                    throw new BusinessRuleException("product.attribute.invalid");
                }
                AttributeValue value = valuesByAttributeId
                        .getOrDefault(entry.attributeId(), Map.of())
                        .get(entry.attributeValueId());
                if (value == null) {
                    throw new BusinessRuleException("product.attribute.value.invalid");
                }

                providedAttributeIds.add(attribute.getId());
                if (seenPairs.add(attribute.getId() + ":" + value.getId())) {
                    resolved.add(new ProductMapper.ResolvedAttributeValue(attribute, value));
                }
            }

            if (!providedAttributeIds.containsAll(requiredAttributeIds)) {
                throw new BusinessRuleException("product.attribute.required");
            }

            resolvedPerVariant.add(resolved);
        }

        return resolvedPerVariant;
    }

}
