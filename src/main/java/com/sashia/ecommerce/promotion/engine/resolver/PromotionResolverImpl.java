package com.sashia.ecommerce.promotion.engine.resolver;

import com.sashia.ecommerce.promotion.Promotion;
import com.sashia.ecommerce.promotion.PromotionRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class PromotionResolverImpl implements PromotionResolver {

    private final PromotionRepository promotionRepository;

    public PromotionResolverImpl(PromotionRepository promotionRepository) {
        this.promotionRepository = promotionRepository;
    }

    @Override
    public List<Promotion> resolve() {
        List<Promotion> promotions = new ArrayList<>(promotionRepository.findAllActivePromotions());
        promotions.sort(Comparator.comparing(
                Promotion::getPriority,
                Comparator.nullsLast(Comparator.reverseOrder())
        ));
        return promotions;
    }

}
