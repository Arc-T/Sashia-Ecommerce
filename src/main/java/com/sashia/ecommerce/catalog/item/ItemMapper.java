package com.sashia.ecommerce.catalog.item;

import com.sashia.ecommerce.catalog.item.dto.ItemSummaryResponse;
import com.sashia.ecommerce.catalog.item.dto.ItemVariantAttributeResponse;
import com.sashia.ecommerce.catalog.item.dto.PriceResponse;
import com.sashia.ecommerce.catalog.item.variant.ItemVariant;
import com.sashia.ecommerce.promotion.PromotionMapper;

import java.util.List;

public class ItemMapper {

    public static ItemSummaryResponse toResponse(Item item) {
        return new ItemSummaryResponse(
                item.getId(),
                item.getTitle(),
                item.getCategory().getId(),
                item
                        .getItemVariants()
                        .stream()
                        .map(ItemMapper::toItemVariantDTO)
                        .toList()
        );
    }

    public static ItemVariantResponse toItemVariantDTO(ItemVariant itemVariant) {
        List<ItemVariantAttributeResponse> attributes = itemVariant.getItemVariantAttributeValues() == null
                || itemVariant.getItemVariantAttributeValues().isEmpty()
                ? null
                : itemVariant.getItemVariantAttributeValues().stream()
                .map(ivav -> new ItemVariantAttributeResponse(
                        ivav.getAttribute().getId(),
                        ivav.getAttribute().getName(),
                        ivav.getAttributeValue().getId(),
                        ivav.getAttributeValue().getAttributeValue()
                ))
                .toList();

        return new ItemVariantResponse(
                itemVariant.getId(),
                itemVariant.getStock(),
                new PriceResponse(
                        itemVariant.getUnitPrice(),
                        itemVariant.calculateSubTotal(),
                        itemVariant.calculateTotalDiscountAmount(),
                        itemVariant.calculateTotal(),
                        itemVariant.getCurrency(),
                        !itemVariant
                                .getAppliedPromotions().isEmpty() ?
                                itemVariant.getAppliedPromotions()
                                        .stream()
                                        .map(PromotionMapper::toDTO)
                                        .toList()
                                : null
                ),
                attributes
        );
    }
}
