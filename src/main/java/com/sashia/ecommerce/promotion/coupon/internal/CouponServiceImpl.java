package com.sashia.ecommerce.promotion.coupon.internal;

import com.sashia.ecommerce.promotion.Promotion;
import com.sashia.ecommerce.promotion.PromotionRepository;
import com.sashia.ecommerce.promotion.coupon.Coupon;
import com.sashia.ecommerce.promotion.coupon.CouponRepository;
import com.sashia.ecommerce.promotion.coupon.CouponService;
import com.sashia.ecommerce.promotion.coupon.dto.*;
import com.sashia.ecommerce.promotion.port.PromotionCustomerOrderHistoryPort;
import com.sashia.shared.exception.BusinessRuleException;
import com.sashia.shared.exception.ResourceNotFoundException;
import com.sashia.shared.util.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
class CouponServiceImpl implements CouponService {

    private final CouponRepository couponRepository;
    private final PromotionRepository promotionRepository;
    private final Optional<PromotionCustomerOrderHistoryPort> orderHistoryPort;

    CouponServiceImpl(CouponRepository couponRepository, PromotionRepository promotionRepository) {
        this(couponRepository, promotionRepository, Optional.empty());
    }

    @Autowired
    CouponServiceImpl(
            CouponRepository couponRepository,
            PromotionRepository promotionRepository,
            Optional<PromotionCustomerOrderHistoryPort> orderHistoryPort
    ) {
        this.couponRepository = couponRepository;
        this.promotionRepository = promotionRepository;
        this.orderHistoryPort = orderHistoryPort;
    }

    @Override
    @Transactional
    public Long create(CouponCreateRequest request) {
        String normalizedCode = normalizeCode(request.code());

        if (couponRepository.existsByCode(normalizedCode)) {
            throw new BusinessRuleException("coupon.code.already.exists");
        }

        validateValidityPeriod(request.validFrom(), request.validUntil());

        Promotion promotion = promotionRepository.findById(request.promotionId())
                .orElseThrow(() -> new ResourceNotFoundException("promotion.not.found"));

        Coupon coupon = CouponMapper.toEntity(request, promotion);
        coupon.setCode(normalizedCode);
        return couponRepository.save(coupon).getId();
    }

    @Override
    public Optional<CouponResponse> read(Long id) {
        return couponRepository.findById(id).map(CouponMapper::toResponse);
    }

    @Override
    public Page<CouponResponse> readAll(CouponSearchRequest search, Pageable pageable) {
        return couponRepository.findAll(CouponSpecification.toSpecification(search), pageable)
                .map(CouponMapper::toResponse);
    }

    @Override
    @Transactional
    public void update(Long id, CouponUpdateRequest request) {
        Coupon coupon = couponRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("coupon.not.found"));

        String normalizedCode = normalizeCode(request.code());
        if (couponRepository.existsByCodeAndIdNot(normalizedCode, id)) {
            throw new BusinessRuleException("coupon.code.already.exists");
        }

        validateValidityPeriod(request.validFrom(), request.validUntil());

        CouponMapper.update(coupon, request);
        coupon.setCode(normalizedCode);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Coupon coupon = couponRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("coupon.not.found"));
        couponRepository.delete(coupon);
    }

    @Override
    public CouponValidateResponse validate(String code) {
        if (!StringUtils.hasText(code)) {
            return CouponValidateResponse.invalid(code, "coupon.code.required");
        }

        String normalizedCode = normalizeCode(code);
        Optional<Coupon> couponOpt = couponRepository.findActiveWithPromotionByCode(normalizedCode);
        if (couponOpt.isEmpty()) {
            return CouponValidateResponse.invalid(normalizedCode, "coupon.not.found");
        }

        Coupon coupon = couponOpt.get();
        LocalDateTime now = LocalDateTime.now();

        if (coupon.getValidFrom() != null && now.isBefore(coupon.getValidFrom())) {
            return CouponValidateResponse.invalid(normalizedCode, "coupon.not.started");
        }

        if (coupon.getValidUntil() != null && now.isAfter(coupon.getValidUntil())) {
            return CouponValidateResponse.invalid(normalizedCode, "coupon.expired");
        }

        if (coupon.getUsageLimit() != null && coupon.getUsageCount() >= coupon.getUsageLimit()) {
            return CouponValidateResponse.invalid(normalizedCode, "coupon.usage.limit.exceeded");
        }

        Promotion promotion = coupon.getPromotion();
        if (promotion == null || !promotion.isActive()) {
            return CouponValidateResponse.invalid(normalizedCode, "coupon.promotion.inactive");
        }

        if (promotion.getValidFrom() != null && now.isBefore(promotion.getValidFrom())) {
            return CouponValidateResponse.invalid(normalizedCode, "coupon.promotion.inactive");
        }

        if (promotion.getValidUntil() != null && now.isAfter(promotion.getValidUntil())) {
            return CouponValidateResponse.invalid(normalizedCode, "coupon.promotion.inactive");
        }

        if (coupon.getUsageLimitPerUser() != null && SecurityUtils.isAuthenticated() && orderHistoryPort.isPresent()) {
            Long userId = SecurityUtils.getCurrentUserId();
            if (userId != null) {
                long userUsageCount = orderHistoryPort.get().countOrdersWithPromotion(userId, promotion.getId());
                if (userUsageCount >= coupon.getUsageLimitPerUser()) {
                    return CouponValidateResponse.invalid(normalizedCode, "coupon.user.usage.limit.exceeded");
                }
            }
        }

        return CouponValidateResponse.valid(normalizedCode, promotion.getId(), promotion.getName());
    }

    @Override
    public Coupon resolveUsableCoupon(String code) {
        CouponValidateResponse validation = validate(code);
        if (!validation.valid()) {
            if ("coupon.not.found".equals(validation.message())) {
                throw new ResourceNotFoundException("coupon.not.found");
            }
            throw new BusinessRuleException(validation.message());
        }

        return couponRepository.findActiveWithPromotionByCode(normalizeCode(code))
                .orElseThrow(() -> new ResourceNotFoundException("coupon.not.found"));
    }

    @Override
    @Transactional
    public void incrementUsage(Long couponId) {
        consumeUsage(couponId, null);
    }

    @Override
    @Transactional
    public void consumeUsage(Long couponId, @org.jspecify.annotations.Nullable Long userId) {
        Coupon coupon = couponRepository.findByIdForUpdate(couponId)
                .orElseThrow(() -> new ResourceNotFoundException("coupon.not.found"));
        if (coupon.getUsageLimit() != null && coupon.getUsageCount() >= coupon.getUsageLimit()) {
            throw new BusinessRuleException("coupon.usage.limit.exceeded");
        }
        Promotion promotion = coupon.getPromotion();
        if (userId != null
                && coupon.getUsageLimitPerUser() != null
                && promotion != null
                && orderHistoryPort.isPresent()) {
            long userUsageCount = orderHistoryPort.get().countOrdersWithPromotion(userId, promotion.getId());
            if (userUsageCount >= coupon.getUsageLimitPerUser()) {
                throw new BusinessRuleException("coupon.user.usage.limit.exceeded");
            }
        }
        coupon.setUsageCount(coupon.getUsageCount() + 1);
    }

    private String normalizeCode(String code) {
        return code != null ? code.trim().toUpperCase() : "";
    }

    private void validateValidityPeriod(LocalDateTime validFrom, LocalDateTime validUntil) {
        if (validFrom != null && validUntil != null && !validUntil.isAfter(validFrom)) {
            throw new BusinessRuleException("coupon.validity.invalid");
        }
    }

}
