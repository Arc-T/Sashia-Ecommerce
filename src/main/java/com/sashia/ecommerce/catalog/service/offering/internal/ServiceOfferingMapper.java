package com.sashia.ecommerce.catalog.service.offering.internal;

import com.sashia.ecommerce.catalog.category.Category;
import com.sashia.ecommerce.catalog.item.Item;
import com.sashia.ecommerce.catalog.item.dto.ItemType;
import com.sashia.ecommerce.catalog.item.variant.ItemVariant;
import com.sashia.ecommerce.catalog.item.variant.status.ItemVariantStatusCode;
import com.sashia.ecommerce.catalog.service.offering.ServiceOffering;
import com.sashia.ecommerce.catalog.service.offering.dto.ServiceOfferingCreateRequest;
import com.sashia.ecommerce.catalog.service.offering.dto.ServiceOfferingResponse;
import com.sashia.ecommerce.catalog.service.offering.dto.ServiceUpdateDTO;
import com.sashia.ecommerce.pricing.CurrencyCode;

import java.math.BigDecimal;
import java.util.Optional;

final class ServiceOfferingMapper {

    private ServiceOfferingMapper() {
    }

    static ServiceOffering toEntity(ServiceOfferingCreateRequest request, Category category) {
        Item item = new Item();
        item.setItemType(ItemType.SERVICE_OFFERING);
        item.setTitle(request.name());
        item.setCategory(category);
        item.setFeatured(false);

        ItemVariant variant = new ItemVariant();
        variant.setCurrency(CurrencyCode.IRR);
        variant.setUnitPrice(request.cost());
        variant.setStock(1);
        variant.setStatus(ItemVariantStatusCode.MARKETABLE);
        item.addItemVariant(variant);

        ServiceOffering serviceOffering = new ServiceOffering();
        serviceOffering.setItem(item);
        serviceOffering.setName(request.name());
        serviceOffering.setDescription(request.description());
        return serviceOffering;
    }

    static void update(ServiceOffering serviceOffering, ServiceUpdateDTO request, Category category) {
        serviceOffering.setName(request.name());
        serviceOffering.setDescription(request.description());

        Item item = serviceOffering.getItem();
        item.setTitle(request.name());
        item.setCategory(category);

        ItemVariant defaultVariant = item.getDefaultItemVariant();
        if (defaultVariant == null) {
            defaultVariant = new ItemVariant();
            defaultVariant.setCurrency(CurrencyCode.IRR);
            defaultVariant.setStock(1);
            defaultVariant.setStatus(ItemVariantStatusCode.MARKETABLE);
            item.addItemVariant(defaultVariant);
        }
        defaultVariant.setUnitPrice(request.cost());
    }

    static ServiceOfferingResponse toResponse(ServiceOffering serviceOffering) {
        Item item = serviceOffering.getItem();
        BigDecimal cost = Optional.ofNullable(item)
                .map(Item::getDefaultItemVariant)
                .map(ItemVariant::getUnitPrice)
                .orElse(BigDecimal.ZERO);
        Long groupId = Optional.ofNullable(item)
                .map(Item::getCategory)
                .map(Category::getId)
                .orElse(null);

        return new ServiceOfferingResponse(
                serviceOffering.getId(),
                serviceOffering.getName(),
                cost,
                groupId,
                serviceOffering.getDescription()
        );
    }

}
