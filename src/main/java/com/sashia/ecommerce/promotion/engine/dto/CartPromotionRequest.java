package com.sashia.ecommerce.promotion.engine.dto;

import com.sashia.ecommerce.catalog.item.variant.ItemVariant;
import com.sashia.ecommerce.ordering.delivery.option.DeliveryOption;
import com.sashia.ecommerce.promotion.coupon.Coupon;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.List;

public record CartPromotionRequest(
        @Nullable Coupon coupon,
        @NonNull DeliveryOption deliveryOption,
        @NonNull List<ItemVariant> itemVariants,
        @Nullable String paymentMethod,
        @Nullable String channel) implements PromotionRequest {

    public CartPromotionRequest(@Nullable Coupon coupon, @NonNull DeliveryOption deliveryOption, @NonNull List<ItemVariant> itemVariants) {
        this(coupon, deliveryOption, itemVariants, null, null);
    }

    public CartPromotionRequest(@Nullable Coupon coupon, @NonNull DeliveryOption deliveryOption, @NonNull List<ItemVariant> itemVariants, @Nullable String paymentMethod) {
        this(coupon, deliveryOption, itemVariants, paymentMethod, null);
    }

}
