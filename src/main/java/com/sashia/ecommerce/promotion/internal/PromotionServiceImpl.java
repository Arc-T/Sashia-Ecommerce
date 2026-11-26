package com.sashia.ecommerce.promotion.internal;

import com.sashia.ecommerce.promotion.Promotion;
import com.sashia.ecommerce.promotion.PromotionMapper;
import com.sashia.ecommerce.promotion.PromotionRepository;
import com.sashia.ecommerce.promotion.PromotionService;
import com.sashia.ecommerce.promotion.buyxgety.BuyXGetY;
import com.sashia.ecommerce.promotion.buyxgety.BuyXGetYMapper;
import com.sashia.ecommerce.promotion.buyxgety.BuyXGetYRepository;
import com.sashia.ecommerce.promotion.condition.Condition;
import com.sashia.ecommerce.promotion.condition.ConditionMapper;
import com.sashia.ecommerce.promotion.condition.ConditionRepository;
import com.sashia.ecommerce.promotion.condition.dto.ConditionRequest;
import com.sashia.ecommerce.promotion.condition.operator.ConditionOperator;
import com.sashia.ecommerce.promotion.condition.operator.ConditionOperatorCode;
import com.sashia.ecommerce.promotion.condition.operator.ConditionOperatorRepository;
import com.sashia.ecommerce.promotion.condition.type.ConditionType;
import com.sashia.ecommerce.promotion.condition.type.ConditionTypeRepository;
import com.sashia.ecommerce.promotion.discount.Discount;
import com.sashia.ecommerce.promotion.discount.DiscountRepository;
import com.sashia.ecommerce.promotion.discount.type.DiscountType;
import com.sashia.ecommerce.promotion.discount.type.DiscountTypeRepository;
import com.sashia.ecommerce.promotion.dto.PromotionCreateRequest;
import com.sashia.ecommerce.promotion.dto.PromotionResponse;
import com.sashia.ecommerce.promotion.dto.PromotionSearchRequest;
import com.sashia.ecommerce.promotion.dto.PromotionUpdateRequest;
import com.sashia.ecommerce.promotion.scope.Scope;
import com.sashia.ecommerce.promotion.scope.ScopeRepository;
import com.sashia.ecommerce.promotion.target.Target;
import com.sashia.ecommerce.promotion.target.TargetMapper;
import com.sashia.ecommerce.promotion.target.TargetRepository;
import com.sashia.ecommerce.promotion.target.dto.TargetRequest;
import com.sashia.ecommerce.promotion.target.type.TargetType;
import com.sashia.ecommerce.promotion.target.type.TargetTypeRepository;
import com.sashia.ecommerce.promotion.type.Type;
import com.sashia.ecommerce.promotion.type.TypeCode;
import com.sashia.ecommerce.promotion.type.TypeRepository;
import com.sashia.shared.exception.BusinessRuleException;
import com.sashia.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class PromotionServiceImpl implements PromotionService {

    private final TypeRepository typeRepository;
    private final ScopeRepository scopeRepository;
    private final TargetRepository targetRepository;
    private final BuyXGetYRepository buyXGetYRepository;
    private final DiscountRepository discountRepository;
    private final ConditionRepository conditionRepository;
    private final PromotionRepository promotionRepository;
    private final TargetTypeRepository targetTypeRepository;
    private final DiscountTypeRepository discountTypeRepository;
    private final ConditionTypeRepository conditionTypeRepository;
    private final ConditionOperatorRepository conditionOperatorRepository;

    @Override
    @Transactional
    public Long create(PromotionCreateRequest request) {
        validateValidityPeriod(request.validFrom(), request.validUntil());
        validateTargetConsistency(request.targetType(), request.targets());

        Type type = typeRepository.findByCode(request.type())
                .orElseThrow(() -> new ResourceNotFoundException("promotion.type.not.found"));

        Scope scope = scopeRepository.findByCode(request.scope())
                .orElseThrow(() -> new ResourceNotFoundException("promotion.scope.not.found"));

        TargetType targetType = null;
        if (request.targetType() != null) {
            targetType = targetTypeRepository.findByCode(request.targetType())
                    .orElseThrow(() -> new ResourceNotFoundException("promotion.targetType.not.found"));
        }

        Promotion promotion = PromotionMapper.toEntity(request, type, scope, targetType);
        Promotion saved = promotionRepository.save(promotion);

        if (request.discount() != null) {
            DiscountType discountType = discountTypeRepository.findByCode(request.discount().type())
                    .orElseThrow(() -> new ResourceNotFoundException("promotion.discount.type.not.found"));

            Discount discount = new Discount();
            discount.setPromotion(saved);
            discount.setType(discountType);
            discount.setAmount(request.discount().amount());
            discountRepository.save(discount);
            saved.setDiscount(discount);
        } else if (request.type() == TypeCode.DISCOUNT) {
            throw new BusinessRuleException("promotion.discount.required");
        }

        if (request.buyXGetY() != null) {
            BuyXGetY buyXGetY = BuyXGetYMapper.toEntity(request.buyXGetY(), saved);
            buyXGetYRepository.save(buyXGetY);
            saved.setBuyXGetY(buyXGetY);
        } else if (request.type() == TypeCode.BUY_X_GET_Y) {
            throw new BusinessRuleException("promotion.buyxgety.required");
        }

        if (request.conditions() != null && !request.conditions().isEmpty()) {
            saveConditions(saved, request.conditions());
        }

        if (request.targets() != null && !request.targets().isEmpty()) {
            saveTargets(saved, request.targets());
        }

        return saved.getId();
    }

    @Override
    public Optional<PromotionResponse> read(Long id) {
        return promotionRepository.findById(id).map(PromotionMapper::toResponse);
    }

    @Override
    public Page<PromotionResponse> readAll(PromotionSearchRequest search, Pageable pageable) {
        return promotionRepository.findAll(PromotionSpecification.toSpecification(search), pageable)
                .map(PromotionMapper::toResponse);
    }

    @Override
    @Transactional
    public void update(Long id, PromotionUpdateRequest request) {
        validateValidityPeriod(request.validFrom(), request.validUntil());

        Promotion promotion = promotionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("promotion.not.found"));

        validateTargetConsistency(request.targetType(),
                request.targets() != null ? request.targets() : promotion.getTargets());

        Type type = typeRepository.findByCode(request.type())
                .orElseThrow(() -> new ResourceNotFoundException("promotion.type.not.found"));

        Scope scope = scopeRepository.findByCode(request.scope())
                .orElseThrow(() -> new ResourceNotFoundException("promotion.scope.not.found"));

        TargetType targetType = null;
        if (request.targetType() != null) {
            targetType = targetTypeRepository.findByCode(request.targetType())
                    .orElseThrow(() -> new ResourceNotFoundException("promotion.targetType.not.found"));
        }

        PromotionMapper.update(promotion, request, type, scope, targetType);

        if (request.discount() != null) {
            DiscountType discountType = discountTypeRepository.findByCode(request.discount().type())
                    .orElseThrow(() -> new ResourceNotFoundException("promotion.discount.type.not.found"));

            Discount discount = promotion.getDiscount();
            if (discount == null) {
                discount = new Discount();
                discount.setPromotion(promotion);
            }
            discount.setType(discountType);
            discount.setAmount(request.discount().amount());
            discountRepository.save(discount);
            promotion.setDiscount(discount);
        } else if (request.type() == TypeCode.DISCOUNT) {
            throw new BusinessRuleException("promotion.discount.required");
        } else if (promotion.getDiscount() != null) {
            discountRepository.delete(promotion.getDiscount());
            promotion.setDiscount(null);
        }

        if (request.buyXGetY() != null) {
            BuyXGetY buyXGetY = promotion.getBuyXGetY();
            if (buyXGetY == null) {
                buyXGetY = BuyXGetYMapper.toEntity(request.buyXGetY(), promotion);
            } else {
                BuyXGetYMapper.update(buyXGetY, request.buyXGetY());
            }
            buyXGetYRepository.save(buyXGetY);
            promotion.setBuyXGetY(buyXGetY);
        } else if (request.type() == TypeCode.BUY_X_GET_Y) {
            throw new BusinessRuleException("promotion.buyxgety.required");
        } else if (promotion.getBuyXGetY() != null) {
            buyXGetYRepository.delete(promotion.getBuyXGetY());
            promotion.setBuyXGetY(null);
        }

        if (request.conditions() != null) {
            conditionRepository.deleteByPromotionId(promotion.getId());
            promotion.getConditions().clear();
            saveConditions(promotion, request.conditions());
        }

        if (request.targets() != null) {
            targetRepository.deleteByPromotionId(promotion.getId());
            promotion.getTargets().clear();
            saveTargets(promotion, request.targets());
        }
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Promotion promotion = promotionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("promotion.not.found"));

        if (promotion.getDiscount() != null) {
            discountRepository.delete(promotion.getDiscount());
        }
        if (promotion.getBuyXGetY() != null) {
            buyXGetYRepository.delete(promotion.getBuyXGetY());
        }
        conditionRepository.deleteByPromotionId(promotion.getId());
        targetRepository.deleteByPromotionId(promotion.getId());
        promotionRepository.delete(promotion);
    }

    private void saveConditions(Promotion promotion, List<ConditionRequest> conditionRequests) {
        for (ConditionRequest cr : conditionRequests) {
            ConditionType cType = conditionTypeRepository.findByCode(cr.type())
                    .orElseThrow(() -> new ResourceNotFoundException("condition.type.not.found"));
            ConditionOperatorCode opCode = cr.operator() != null ? cr.operator() : ConditionOperatorCode.EQ;
            ConditionOperator cOp = conditionOperatorRepository.findByCode(opCode)
                    .orElseThrow(() -> new ResourceNotFoundException("condition.operator.not.found"));
            Condition cond = ConditionMapper.toEntity(cr, promotion, cType, cOp);
            conditionRepository.save(cond);
            promotion.getConditions().add(cond);
        }
    }

    private void saveTargets(Promotion promotion, List<TargetRequest> targetRequests) {
        for (TargetRequest tr : targetRequests) {
            Target target = TargetMapper.toEntity(tr, promotion);
            targetRepository.save(target);
            promotion.getTargets().add(target);
        }
    }

    private void validateTargetConsistency(Object targetType, java.util.Collection<?> targets) {
        if (targets != null && !targets.isEmpty() && targetType == null) {
            throw new BusinessRuleException("promotion.targetType.required");
        }
    }

    private void validateValidityPeriod(LocalDateTime validFrom, LocalDateTime validUntil) {
        if (validFrom != null && validUntil != null && !validUntil.isAfter(validFrom)) {
            throw new BusinessRuleException("promotion.validity.invalid");
        }
    }

}
