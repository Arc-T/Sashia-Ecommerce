package com.sashia.ecommerce.storefront;

import com.sashia.ecommerce.storefront.dto.*;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

/**
 * Public read-only storefront service returning lean customer-facing catalog projections
 * without administrative or audit fields.
 */
public interface StorefrontService {

    /**
     * Read a paginated list of products with thumbnail URLs, category names, and storefront pricing.
     */
    Page<StorefrontProductSummaryResponse> readProducts(Pageable pageable, @Nullable String name, @Nullable Long categoryId);

    /**
     * Read lean customer-facing product details including resolved tags, gallery media, and variants.
     */
    Optional<StorefrontProductDetailResponse> readProduct(Long id);

    /**
     * Read ordered public storefront categories.
     */
    List<StorefrontCategoryResponse> readCategories();

    /**
     * Read customer-facing catalog filters: categories, filterable attributes, and tags.
     */
    StorefrontFiltersResponse readFilters(@Nullable Long categoryId);

    /**
     * Read available delivery methods with customer-facing prices.
     */
    List<StorefrontDeliveryMethodResponse> readDeliveryMethods();

}
