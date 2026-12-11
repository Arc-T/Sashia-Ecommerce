package com.sashia.ecommerce.storefront.internal;

import com.sashia.ecommerce.catalog.attribute.AttributeService;
import com.sashia.ecommerce.catalog.attribute.dto.AttributeSearchRequest;
import com.sashia.ecommerce.catalog.category.CategoryService;
import com.sashia.ecommerce.catalog.category.dto.CategoryResponse;
import com.sashia.ecommerce.catalog.category.dto.CategorySearchRequest;
import com.sashia.ecommerce.catalog.item.dto.ItemSummaryResponse;
import com.sashia.ecommerce.catalog.item.internal.ProductSearchRequest;
import com.sashia.ecommerce.catalog.product.ProductService;
import com.sashia.ecommerce.catalog.tag.Tag;
import com.sashia.ecommerce.catalog.tag.TagService;
import com.sashia.ecommerce.catalog.tag.dto.TagSearchRequest;
import com.sashia.ecommerce.media.MediaResourceType;
import com.sashia.ecommerce.media.MediaService;
import com.sashia.ecommerce.media.dto.MediaResponse;
import com.sashia.ecommerce.ordering.delivery.DeliveryService;
import com.sashia.ecommerce.storefront.StorefrontService;
import com.sashia.ecommerce.storefront.dto.*;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class StorefrontServiceImpl implements StorefrontService {

    private static final int MAX_LIST_SIZE = 200;

    private final TagService tagService;
    private final MediaService mediaService;
    private final ProductService productService;
    private final CategoryService categoryService;
    private final DeliveryService deliveryService;
    private final AttributeService attributeService;

    @Override
    public Page<StorefrontProductSummaryResponse> readProducts(
            Pageable pageable,
            @Nullable String name,
            @Nullable Long categoryId
    ) {
        Page<ItemSummaryResponse> page = productService.readAll(pageable, new ProductSearchRequest(name, categoryId));
        if (page.isEmpty())
            return page.map(item -> StorefrontMapper.toProductSummary(item, null, List.of()));

        List<Long> productIds = page.getContent().stream().map(ItemSummaryResponse::id).toList();
        Map<Long, List<MediaResponse>> mediaByProduct = mediaService.readByResourceIds(MediaResourceType.PRODUCT, productIds);
        Map<Long, String> categoryNames = loadCategoryNames();

        return page.map(item -> StorefrontMapper.toProductSummary(
                item,
                categoryNames.get(item.categoryId()),
                mediaByProduct.getOrDefault(item.id(), List.of())
        ));
    }

    @Override
    public Optional<StorefrontProductDetailResponse> readProduct(Long id) {
        return productService.read(id).map(product -> {
            String categoryName = categoryService.read(product.categoryId())
                    .map(CategoryResponse::name)
                    .orElse(null);

            Map<Long, String> tagNames = product.tagIds() == null || product.tagIds().isEmpty()
                    ? Map.of()
                    : tagService.findAllByIds(product.tagIds()).stream()
                    .collect(Collectors.toMap(Tag::getId, Tag::getName));

            return StorefrontMapper.toProductDetail(product, categoryName, tagNames);
        });
    }

    @Override
    public List<StorefrontCategoryResponse> readCategories() {
        Pageable ordered = PageRequest.of(0, MAX_LIST_SIZE, Sort.by(Sort.Direction.ASC, "displayOrder", "id"));
        return categoryService.readAll(ordered, new CategorySearchRequest(null, null, null))
                .getContent()
                .stream()
                .map(StorefrontMapper::toCategory)
                .toList();
    }

    @Override
    public StorefrontFiltersResponse readFilters(@Nullable Long categoryId) {
        List<StorefrontCategoryResponse> categories = readCategories();

        Pageable attrPage = PageRequest.of(0, MAX_LIST_SIZE, Sort.by(Sort.Direction.ASC, "name"));
        List<StorefrontAttributeFilterResponse> attributes = attributeService
                .readAll(attrPage, new AttributeSearchRequest(null))
                .getContent()
                .stream()
                .filter(attr -> Boolean.TRUE.equals(attr.isFilterable()))
                .filter(attr -> categoryId == null || Objects.equals(attr.categoryId(), categoryId))
                .map(StorefrontMapper::toAttributeFilter)
                .toList();

        Pageable tagPage = PageRequest.of(0, MAX_LIST_SIZE, Sort.by(Sort.Direction.ASC, "name"));
        List<StorefrontTagResponse> tags = tagService
                .readAll(new TagSearchRequest(null), tagPage)
                .getContent()
                .stream()
                .map(StorefrontMapper::toTag)
                .toList();

        return StorefrontMapper.toFilters(categories, attributes, tags);
    }

    @Override
    public List<StorefrontDeliveryMethodResponse> readDeliveryMethods() {
        return deliveryService.readAll(PageRequest.of(0, 50))
                .getContent()
                .stream()
                .map(StorefrontMapper::toDeliveryMethod)
                .toList();
    }

    /* ********************************** HELPERS ************************************* */

    private Map<Long, String> loadCategoryNames() {
        return categoryService
                .readAll(PageRequest.of(0, MAX_LIST_SIZE), new CategorySearchRequest(null, null, null))
                .getContent()
                .stream()
                .collect(Collectors.toMap(CategoryResponse::id, CategoryResponse::name, (a, b) -> a));
    }

}
