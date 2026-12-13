package com.sashia.ecommerce.promotion.engine;

import com.sashia.ecommerce.catalog.attribute.Attribute;
import com.sashia.ecommerce.catalog.attribute.internal.AttributeValue;
import com.sashia.ecommerce.catalog.category.Category;
import com.sashia.ecommerce.catalog.item.Item;
import com.sashia.ecommerce.catalog.item.internal.ItemVariantAttributeValue;
import com.sashia.ecommerce.catalog.item.variant.ItemVariant;
import com.sashia.ecommerce.catalog.tag.Tag;
import com.sashia.ecommerce.ordering.delivery.option.DeliveryMethod;
import com.sashia.ecommerce.ordering.delivery.option.DeliveryOption;
import com.sashia.ecommerce.pricing.CurrencyCode;
import com.sashia.ecommerce.promotion.Promotion;
import com.sashia.ecommerce.promotion.buyxgety.BuyXGetY;
import com.sashia.ecommerce.promotion.condition.Condition;
import com.sashia.ecommerce.promotion.condition.operator.ConditionOperator;
import com.sashia.ecommerce.promotion.condition.operator.ConditionOperatorCode;
import com.sashia.ecommerce.promotion.condition.type.ConditionType;
import com.sashia.ecommerce.promotion.condition.type.ConditionTypeCode;
import com.sashia.ecommerce.promotion.discount.Discount;
import com.sashia.ecommerce.promotion.discount.type.DiscountType;
import com.sashia.ecommerce.promotion.discount.type.DiscountTypeCode;
import com.sashia.ecommerce.promotion.engine.condition.ConditionEvaluatorFactory;
import com.sashia.ecommerce.promotion.engine.condition.evaluator.CustomerSegmentConditionEvaluator;
import com.sashia.ecommerce.promotion.engine.condition.evaluator.DeliveryMethodConditionEvaluator;
import com.sashia.ecommerce.promotion.engine.condition.evaluator.FirstPurchaseConditionEvaluator;
import com.sashia.ecommerce.promotion.engine.condition.evaluator.MinItemQuantityConditionEvaluator;
import com.sashia.ecommerce.promotion.engine.condition.evaluator.MinOrderAmountConditionEvaluator;
import com.sashia.ecommerce.promotion.engine.condition.evaluator.PaymentMethodConditionEvaluator;
import com.sashia.ecommerce.promotion.engine.context.PromotableType;
import com.sashia.ecommerce.promotion.engine.context.PromotionContext;
import com.sashia.ecommerce.promotion.engine.dto.AppliedPromotion;
import com.sashia.ecommerce.promotion.engine.dto.CartPromotionRequest;
import com.sashia.ecommerce.promotion.engine.dto.DeliveryPromotionRequest;
import com.sashia.ecommerce.promotion.engine.dto.DiscountedItemVariant;
import com.sashia.ecommerce.promotion.engine.dto.ItemPromotionRequest;
import com.sashia.ecommerce.promotion.engine.effect.BuyXGetYEffect;
import com.sashia.ecommerce.promotion.engine.effect.DeliveryDiscountEffect;
import com.sashia.ecommerce.promotion.engine.effect.DiscountEffect;
import com.sashia.ecommerce.promotion.engine.effect.FreeShippingEffect;
import com.sashia.ecommerce.promotion.engine.effect.GiftEffect;
import com.sashia.ecommerce.promotion.engine.effect.PromotionEffectApplier;
import com.sashia.ecommerce.promotion.engine.pipeline.handler.ScopeHandler;
import com.sashia.ecommerce.promotion.engine.pipeline.handler.TargetHandler;
import com.sashia.ecommerce.promotion.engine.pipeline.handler.target.PromotionTargetMatcherFactory;
import com.sashia.ecommerce.promotion.engine.pipeline.handler.target.matcher.AttributeTargetMatcher;
import com.sashia.ecommerce.promotion.engine.pipeline.handler.target.matcher.AttributeValueTargetMatcher;
import com.sashia.ecommerce.promotion.engine.pipeline.handler.target.matcher.TagTargetMatcher;
import com.sashia.ecommerce.promotion.engine.pipeline.handler.target.matcher.UserTargetMatcher;
import com.sashia.ecommerce.promotion.engine.strategy.PromotionStrategyFactory;
import com.sashia.ecommerce.promotion.engine.strategy.buyxgety.BuyXGetYStrategy;
import com.sashia.ecommerce.promotion.engine.strategy.coupon.CouponStrategy;
import com.sashia.ecommerce.promotion.engine.strategy.discount.DiscountStrategy;
import com.sashia.ecommerce.promotion.engine.strategy.gift.GiftStrategy;
import com.sashia.ecommerce.promotion.engine.strategy.shipping.DeliveryDiscountStrategy;
import com.sashia.ecommerce.promotion.port.PromotionCustomerOrderHistoryPort;
import com.sashia.ecommerce.promotion.scope.Scope;
import com.sashia.ecommerce.promotion.scope.ScopeCode;
import com.sashia.ecommerce.promotion.target.Target;
import com.sashia.ecommerce.promotion.target.type.TargetType;
import com.sashia.ecommerce.promotion.target.type.TargetTypeCode;
import com.sashia.ecommerce.promotion.type.TypeCode;
import com.sashia.shared.WithDefaultUser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

@SpringBootTest
@DisplayName("Promotion Engine Tests")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class PromotionEngineTest {

    @Autowired
    private PromotionEngine promotionEngine;

    @Autowired
    private PromotionEffectApplier promotionEffectApplier;

    @Autowired
    private MinOrderAmountConditionEvaluator minOrderAmountEvaluator;

    @Autowired
    private MinItemQuantityConditionEvaluator minItemQuantityEvaluator;

    @Autowired
    private DeliveryMethodConditionEvaluator deliveryMethodEvaluator;

    @Autowired
    private TagTargetMatcher tagTargetMatcher;

    @Autowired
    private UserTargetMatcher userTargetMatcher;

    @Autowired
    private ScopeHandler scopeHandler;

    @Autowired
    private CouponStrategy couponStrategy;

    @Autowired
    private BuyXGetYStrategy buyXGetYStrategy;

    @Autowired
    private DeliveryDiscountStrategy deliveryDiscountStrategy;

    @Autowired
    private GiftStrategy giftStrategy;

    @Autowired
    private DiscountStrategy discountStrategy;

    @Autowired
    private PaymentMethodConditionEvaluator paymentMethodEvaluator;

    @Autowired
    private CustomerSegmentConditionEvaluator customerSegmentEvaluator;

    @Autowired
    private AttributeTargetMatcher attributeTargetMatcher;

    @Autowired
    private AttributeValueTargetMatcher attributeValueTargetMatcher;

    @Autowired
    private TargetHandler targetHandler;

    @Autowired
    private ConditionEvaluatorFactory conditionEvaluatorFactory;

    @Autowired
    private PromotionTargetMatcherFactory targetMatcherFactory;

    @Autowired
    private PromotionStrategyFactory promotionStrategyFactory;

    @Nested
    @DisplayName("Discount Evaluation")
    class DiscountEvaluation {

        @Test
        @Transactional
        @DisplayName("Should apply 20% discount when item matches category condition")
        void shouldApplyDiscountWhenItemMatchesCategoryCondition() {
            Category category = new Category();
            category.setId(2L);

            Item item = new Item();
            item.setId(50L);
            item.setCategory(category);

            ItemVariant variant = new ItemVariant();
            variant.setId(100L);
            variant.setUnitPrice(new BigDecimal("100.00"));
            variant.setStock(10);
            variant.setItem(item);
            variant.setQuantity(2);

            ItemPromotionRequest request = new ItemPromotionRequest(List.of(variant));

            promotionEngine.apply(request);

            assertAll("Verify applied promotion",
                    () -> assertThat(variant.hasPromotion()).isTrue(),
                    () -> assertThat(variant.getAppliedPromotions()).hasSize(1),
                    () -> assertThat(variant.getAppliedPromotions().getFirst().discountAmount())
                            .isEqualByComparingTo(new BigDecimal("40.00")),
                    () -> assertThat(variant.getAppliedPromotions().getFirst().priceBefore())
                            .isEqualByComparingTo(new BigDecimal("100.00")),
                    () -> assertThat(variant.getAppliedPromotions().getFirst().priceAfter())
                            .isEqualByComparingTo(new BigDecimal("80.00")),
                    () -> assertThat(variant.calculateSubTotal())
                            .isEqualByComparingTo(new BigDecimal("200.00")),
                    () -> assertThat(variant.calculateTotal())
                            .isEqualByComparingTo(new BigDecimal("160.00"))
            );
        }

        @Test
        @Transactional
        @DisplayName("Should not apply discount when item does not match category condition")
        void shouldNotApplyDiscountWhenCategoryDoesNotMatch() {
            Category category = new Category();
            category.setId(999L); // condition requires category 2

            Item item = new Item();
            item.setId(51L);
            item.setCategory(category);

            ItemVariant variant = new ItemVariant();
            variant.setId(101L);
            variant.setUnitPrice(new BigDecimal("100.00"));
            variant.setStock(10);
            variant.setItem(item);
            variant.setQuantity(1);

            ItemPromotionRequest request = new ItemPromotionRequest(List.of(variant));

            promotionEngine.apply(request);

            assertThat(variant.hasPromotion()).isFalse();
            assertThat(variant.getAppliedPromotions()).isEmpty();
            assertThat(variant.calculateTotal()).isEqualByComparingTo(new BigDecimal("100.00"));
        }

    }

    @Nested
    @DisplayName("Free Shipping Evaluation")
    class FreeShippingEvaluation {

        @Test
        @Transactional
        @DisplayName("Should apply free shipping effect to cart delivery option")
        void shouldApplyFreeShippingEffect() {
            Promotion freeShippingPromo = new Promotion();
            freeShippingPromo.setId(200L);
            freeShippingPromo.setName("Free Delivery");
            freeShippingPromo.setActive(true);

            DeliveryOption deliveryOption = new DeliveryOption();
            deliveryOption.setId(1L);
            deliveryOption.setName("Express Courier");
            deliveryOption.setCost(new BigDecimal("35.00"));
            deliveryOption.setCurrency(CurrencyCode.IRR);

            CartPromotionRequest cartRequest = new CartPromotionRequest(null, deliveryOption, List.of());
            PromotionContext context = new PromotionContext(freeShippingPromo, cartRequest);
            context.addEffect(new FreeShippingEffect(freeShippingPromo.getId()));

            promotionEffectApplier.apply(context);

            assertAll("Verify free shipping effect",
                    () -> assertThat(deliveryOption.hasPromotion()).isTrue(),
                    () -> assertThat(deliveryOption.getAppliedPromotions()).hasSize(1),
                    () -> assertThat(deliveryOption.getAppliedPromotions().getFirst().discountAmount())
                            .isEqualByComparingTo(new BigDecimal("35.00")),
                    () -> assertThat(deliveryOption.calculateTotal())
                            .isEqualByComparingTo(BigDecimal.ZERO)
            );
        }

    }

    @Nested
    @DisplayName("Stackability & Priority")
    class StackabilityAndPriority {

        @Test
        @DisplayName("Should exclude item when it already has a non-stackable promotion")
        void shouldExcludeItemWhenAlreadyHasNonStackablePromotion() {
            Promotion nonStackablePromo = new Promotion();
            nonStackablePromo.setId(301L);
            nonStackablePromo.setStackable(false);

            ItemVariant variant = new ItemVariant();
            variant.setId(201L);
            variant.setUnitPrice(new BigDecimal("100.00"));
            variant.addAppliedPromotion(new AppliedPromotion(
                    nonStackablePromo,
                    new BigDecimal("10.00"),
                    new BigDecimal("100.00"),
                    new BigDecimal("90.00")
            ));

            Promotion nextPromo = new Promotion();
            nextPromo.setId(302L);
            nextPromo.setStackable(true);

            ItemPromotionRequest request = new ItemPromotionRequest(List.of(variant));
            PromotionContext context = new PromotionContext(nextPromo, request);

            assertThat(context.isCandidatesEmpty()).isTrue();
        }

        @Test
        @DisplayName("Should exclude item when next promotion is non-stackable and item already has a promotion")
        void shouldExcludeItemWhenNextPromotionIsNonStackable() {
            Promotion stackablePromo = new Promotion();
            stackablePromo.setId(303L);
            stackablePromo.setStackable(true);

            ItemVariant variant = new ItemVariant();
            variant.setId(202L);
            variant.setUnitPrice(new BigDecimal("100.00"));
            variant.addAppliedPromotion(new AppliedPromotion(
                    stackablePromo,
                    new BigDecimal("10.00"),
                    new BigDecimal("100.00"),
                    new BigDecimal("90.00")
            ));

            Promotion nonStackableNextPromo = new Promotion();
            nonStackableNextPromo.setId(304L);
            nonStackableNextPromo.setStackable(false);

            ItemPromotionRequest request = new ItemPromotionRequest(List.of(variant));
            PromotionContext context = new PromotionContext(nonStackableNextPromo, request);

            assertThat(context.isCandidatesEmpty()).isTrue();
        }

        @Test
        @DisplayName("Should stack multiple promotions and accurately compound price discounts")
        void shouldStackMultiplePromotionsCumulatively() {
            Promotion promo1 = new Promotion();
            promo1.setId(305L);
            promo1.setStackable(true);

            Promotion promo2 = new Promotion();
            promo2.setId(306L);
            promo2.setStackable(true);

            ItemVariant variant = new ItemVariant();
            variant.setId(203L);
            variant.setUnitPrice(new BigDecimal("100.00"));
            variant.setQuantity(1);

            ItemPromotionRequest request = new ItemPromotionRequest(List.of(variant));

            // Apply first discount: $20 off $100 -> priceAfter = $80
            PromotionContext context1 = new PromotionContext(promo1, request);
            context1.addEffect(new DiscountEffect(promo1.getId(), List.of(new DiscountedItemVariant(variant.getId(), new BigDecimal("20.00")))));
            promotionEffectApplier.apply(context1);

            // Apply second discount: $15 off $80 -> priceAfter = $65
            PromotionContext context2 = new PromotionContext(promo2, request);
            assertThat(context2.isCandidatesEmpty()).isFalse();
            context2.addEffect(new DiscountEffect(promo2.getId(), List.of(new DiscountedItemVariant(variant.getId(), new BigDecimal("15.00")))));
            promotionEffectApplier.apply(context2);

            assertAll("Verify stacked promotions",
                    () -> assertThat(variant.getAppliedPromotions()).hasSize(2),
                    () -> assertThat(variant.getAppliedPromotions().get(0).priceAfter())
                            .isEqualByComparingTo(new BigDecimal("80.00")),
                    () -> assertThat(variant.getAppliedPromotions().get(1).priceBefore())
                            .isEqualByComparingTo(new BigDecimal("80.00")),
                    () -> assertThat(variant.getAppliedPromotions().get(1).priceAfter())
                            .isEqualByComparingTo(new BigDecimal("65.00")),
                    () -> assertThat(variant.calculateTotal())
                            .isEqualByComparingTo(new BigDecimal("65.00"))
            );
        }

    }

    @Nested
    @DisplayName("Condition Evaluators")
    class ConditionEvaluators {

        @Test
        @DisplayName("Should satisfy MIN_ORDER_AMOUNT when cart subtotal meets threshold")
        void shouldSatisfyMinOrderAmountWhenMet() {
            ConditionType condType = new ConditionType();
            condType.setCode(ConditionTypeCode.MIN_ORDER_AMOUNT);

            ConditionOperator op = new ConditionOperator();
            op.setCode(ConditionOperatorCode.GTE);

            Condition cond = new Condition();
            cond.setConditionType(condType);
            cond.setOperator(op);
            cond.setConditionValue("150.00");

            ItemVariant variant1 = new ItemVariant();
            variant1.setId(401L);
            variant1.setUnitPrice(new BigDecimal("100.00"));
            variant1.setQuantity(2);

            DeliveryOption delivery = new DeliveryOption();
            delivery.setId(1L);

            CartPromotionRequest cartRequest = new CartPromotionRequest(null, delivery, List.of(variant1));
            Promotion promo = new Promotion();
            promo.setStackable(true);

            PromotionContext context = new PromotionContext(promo, cartRequest);
            minOrderAmountEvaluator.evaluate(List.of(cond), context);

            assertThat(context.isCandidatesEmpty()).isFalse();
        }

        @Test
        @DisplayName("Should fail MIN_ORDER_AMOUNT when cart subtotal is below threshold")
        void shouldFailMinOrderAmountWhenBelowThreshold() {
            ConditionType condType = new ConditionType();
            condType.setCode(ConditionTypeCode.MIN_ORDER_AMOUNT);

            ConditionOperator op = new ConditionOperator();
            op.setCode(ConditionOperatorCode.GTE);

            Condition cond = new Condition();
            cond.setConditionType(condType);
            cond.setOperator(op);
            cond.setConditionValue("300.00");

            ItemVariant variant1 = new ItemVariant();
            variant1.setId(402L);
            variant1.setUnitPrice(new BigDecimal("100.00"));
            variant1.setQuantity(2);

            DeliveryOption delivery = new DeliveryOption();
            delivery.setId(1L);

            CartPromotionRequest cartRequest = new CartPromotionRequest(null, delivery, List.of(variant1));
            Promotion promo = new Promotion();
            promo.setStackable(true);

            PromotionContext context = new PromotionContext(promo, cartRequest);
            minOrderAmountEvaluator.evaluate(List.of(cond), context);

            assertThat(context.isCandidatesEmpty()).isTrue();
        }

        @Test
        @DisplayName("Should evaluate MIN_ITEM_QUANTITY accurately")
        void shouldEvaluateMinItemQuantity() {
            ConditionType condType = new ConditionType();
            condType.setCode(ConditionTypeCode.MIN_ITEM_QUANTITY);

            ConditionOperator op = new ConditionOperator();
            op.setCode(ConditionOperatorCode.GTE);

            Condition cond = new Condition();
            cond.setConditionType(condType);
            cond.setOperator(op);
            cond.setConditionValue("3");

            ItemVariant variant = new ItemVariant();
            variant.setId(403L);
            variant.setUnitPrice(new BigDecimal("50.00"));
            variant.setQuantity(4);

            Promotion promo = new Promotion();
            promo.setStackable(true);

            ItemPromotionRequest request = new ItemPromotionRequest(List.of(variant));
            PromotionContext context = new PromotionContext(promo, request);

            minItemQuantityEvaluator.evaluate(List.of(cond), context);
            assertThat(context.isCandidatesEmpty()).isFalse();

            // When quantity is 2 (less than 3)
            variant.setQuantity(2);
            PromotionContext context2 = new PromotionContext(promo, new ItemPromotionRequest(List.of(variant)));
            minItemQuantityEvaluator.evaluate(List.of(cond), context2);
            assertThat(context2.isCandidatesEmpty()).isTrue();
        }

        @Test
        @DisplayName("Should evaluate DELIVERY_METHOD condition")
        void shouldEvaluateDeliveryMethodCondition() {
            ConditionType condType = new ConditionType();
            condType.setCode(ConditionTypeCode.DELIVERY_METHOD);

            Condition cond = new Condition();
            cond.setConditionType(condType);
            cond.setConditionValue("SHIPPING");

            DeliveryOption deliveryOption = new DeliveryOption();
            deliveryOption.setId(10L);
            deliveryOption.setCode(DeliveryMethod.SHIPPING);

            DeliveryOption wrongOption = new DeliveryOption();
            wrongOption.setId(11L);
            wrongOption.setCode(DeliveryMethod.SHOP_PICKUP);

            Promotion promo = new Promotion();
            promo.setStackable(true);

            // Matching
            CartPromotionRequest matchRequest = new CartPromotionRequest(null, deliveryOption, List.of());
            PromotionContext matchContext = new PromotionContext(promo, matchRequest);
            deliveryMethodEvaluator.evaluate(List.of(cond), matchContext);
            assertThat(matchContext.isCandidatesEmpty()).isFalse();

            // Mismatch
            CartPromotionRequest mismatchRequest = new CartPromotionRequest(null, wrongOption, List.of());
            PromotionContext mismatchContext = new PromotionContext(promo, mismatchRequest);
            deliveryMethodEvaluator.evaluate(List.of(cond), mismatchContext);
            assertThat(mismatchContext.isCandidatesEmpty()).isTrue();
        }

    }

    @Nested
    @DisplayName("Target Matchers")
    class TargetMatchers {

        @Test
        @DisplayName("Should match item by TAG target reference ID")
        void shouldMatchItemByTagTarget() {
            Tag tag1 = new Tag();
            tag1.setId(10L);
            tag1.setName("Special");

            Item item1 = new Item();
            item1.setId(501L);
            item1.setTags(Set.of(tag1));

            ItemVariant variant1 = new ItemVariant();
            variant1.setId(601L);
            variant1.setItem(item1);

            Tag tag2 = new Tag();
            tag2.setId(20L);
            tag2.setName("Normal");

            Item item2 = new Item();
            item2.setId(502L);
            item2.setTags(Set.of(tag2));

            ItemVariant variant2 = new ItemVariant();
            variant2.setId(602L);
            variant2.setItem(item2);

            Target target = new Target();
            target.setReferenceId(10L);

            Promotion promo = new Promotion();
            promo.setStackable(true);

            ItemPromotionRequest request = new ItemPromotionRequest(List.of(variant1, variant2));
            PromotionContext context = new PromotionContext(promo, request);

            tagTargetMatcher.match(Set.of(target), context);

            assertAll("Verify matched targets",
                    () -> assertThat(context.getCandidateItems(PromotableType.ITEM_VARIANT)).containsKey(601L),
                    () -> assertThat(context.getCandidateItems(PromotableType.ITEM_VARIANT)).doesNotContainKey(602L)
            );
        }

        @Test
        @DisplayName("Should clear candidates when user is unauthenticated or not matching USER target")
        void shouldFilterCandidatesByUnauthenticatedUserTarget() {
            Target target = new Target();
            target.setReferenceId(999L);

            Promotion promo = new Promotion();
            promo.setStackable(true);

            ItemVariant variant = new ItemVariant();
            variant.setId(701L);

            ItemPromotionRequest request = new ItemPromotionRequest(List.of(variant));
            PromotionContext context = new PromotionContext(promo, request);

            userTargetMatcher.match(Set.of(target), context);
            assertThat(context.isCandidatesEmpty()).isTrue();
        }

    }

    @Nested
    @DisplayName("Scope Enforcement")
    class ScopeEnforcement {

        @Test
        @DisplayName("Should reject CART scoped promotion on individual ItemPromotionRequest")
        void shouldRejectCartScopeOnItemRequest() {
            Scope cartScope = new Scope();
            cartScope.setCode(ScopeCode.CART);

            Promotion promo = new Promotion();
            promo.setScope(cartScope);

            ItemVariant variant = new ItemVariant();
            variant.setId(801L);

            ItemPromotionRequest itemRequest = new ItemPromotionRequest(List.of(variant));
            PromotionContext context = new PromotionContext(promo, itemRequest);

            var result = scopeHandler.handle(context);
            assertThat(result.proceed()).isFalse();
        }

        @Test
        @DisplayName("Should allow CART scoped promotion on CartPromotionRequest")
        void shouldAllowCartScopeOnCartRequest() {
            Scope cartScope = new Scope();
            cartScope.setCode(ScopeCode.CART);

            Promotion promo = new Promotion();
            promo.setScope(cartScope);

            DeliveryOption deliveryOption = new DeliveryOption();
            deliveryOption.setId(1L);

            CartPromotionRequest cartRequest = new CartPromotionRequest(null, deliveryOption, List.of());
            PromotionContext context = new PromotionContext(promo, cartRequest);

            var result = scopeHandler.handle(context);
            assertThat(result.proceed()).isTrue();
        }

    }

    @Nested
    @DisplayName("Coupon Strategy")
    class CouponStrategyTests {

        @Test
        @DisplayName("Should execute coupon strategy and generate discount effect when discount is configured")
        void shouldGenerateDiscountEffectForCouponPromotion() {
            DiscountType discountType = new DiscountType();
            discountType.setCode(DiscountTypeCode.PERCENT);

            Discount discount = new Discount();
            discount.setType(discountType);
            discount.setAmount(new BigDecimal("15.00")); // 15% discount

            Promotion promo = new Promotion();
            promo.setId(901L);
            promo.setDiscount(discount);
            promo.setStackable(true);

            ItemVariant variant = new ItemVariant();
            variant.setId(902L);
            variant.setUnitPrice(new BigDecimal("100.00"));
            variant.setQuantity(1);

            DeliveryOption delivery = new DeliveryOption();
            delivery.setId(1L);

            CartPromotionRequest request = new CartPromotionRequest(null, delivery, List.of(variant));
            PromotionContext context = new PromotionContext(promo, request);

            couponStrategy.execute(context);

            assertThat(context.getEffects()).hasSize(1);
            assertThat(context.getEffects().getFirst()).isInstanceOf(DiscountEffect.class);
            DiscountEffect effect = (DiscountEffect) context.getEffects().getFirst();
            assertThat(effect.discountedItemVariants().getFirst().amount())
                    .isEqualByComparingTo(new BigDecimal("15.00"));
        }

        @Test
        @DisplayName("Should generate free shipping effect for coupon promotion without discount")
        void shouldGenerateFreeShippingEffectForCouponPromotion() {
            Promotion promo = new Promotion();
            promo.setId(903L);
            promo.setStackable(true);

            DeliveryOption delivery = new DeliveryOption();
            delivery.setId(1L);

            CartPromotionRequest request = new CartPromotionRequest(null, delivery, List.of());
            PromotionContext context = new PromotionContext(promo, request);

            couponStrategy.execute(context);

            assertThat(context.getEffects()).hasSize(1);
            assertThat(context.getEffects().getFirst()).isInstanceOf(FreeShippingEffect.class);
        }

    }

    @Nested
    @DisplayName("Buy X Get Y Strategy")
    class BuyXGetYStrategyTests {

        @Test
        @DisplayName("Should apply Buy 2 Get 1 Free promotion accurately")
        void shouldApplyBuy2Get1FreePromotion() {
            BuyXGetY rule = new BuyXGetY();
            rule.setBuyQuantity(2);
            rule.setRewardQuantity(1);
            rule.setFree(true);

            Promotion promo = new Promotion();
            promo.setId(1001L);
            promo.setBuyXGetY(rule);
            promo.setStackable(true);

            ItemVariant variant = new ItemVariant();
            variant.setId(1002L);
            variant.setUnitPrice(new BigDecimal("40.00"));
            variant.setQuantity(3); // Buy 2 + 1 free -> 1 free unit

            DeliveryOption delivery = new DeliveryOption();
            delivery.setId(1L);

            CartPromotionRequest request = new CartPromotionRequest(null, delivery, List.of(variant));
            PromotionContext context = new PromotionContext(promo, request);

            buyXGetYStrategy.execute(context);

            assertThat(context.getEffects()).hasSize(1);
            assertThat(context.getEffects().getFirst()).isInstanceOf(BuyXGetYEffect.class);

            BuyXGetYEffect effect = (BuyXGetYEffect) context.getEffects().getFirst();
            assertThat(effect.rewardedQuantity()).isEqualTo(1);
            assertThat(effect.discountAmount()).isEqualByComparingTo(new BigDecimal("40.00"));

            promotionEffectApplier.apply(context);

            assertAll("Verify BuyXGetY applied effect",
                    () -> assertThat(variant.hasPromotion()).isTrue(),
                    () -> assertThat(variant.getAppliedPromotions().getFirst().discountAmount())
                            .isEqualByComparingTo(new BigDecimal("40.00")),
                    () -> assertThat(variant.calculateSubTotal())
                            .isEqualByComparingTo(new BigDecimal("120.00")),
                    () -> assertThat(variant.calculateTotal())
                            .isEqualByComparingTo(new BigDecimal("80.00")) // Paid for 2 ($80), 3rd is free
            );
        }

    }

    @Nested
    @DisplayName("Registry Completeness & New Strategies / Evaluators / Matchers")
    class RegistryCompletenessAndNewComponents {

        @Test
        @DisplayName("Should resolve all ConditionTypeCode, TargetTypeCode, and TypeCode factories without missing implementations")
        void shouldResolveAllFactoriesCompletely() {
            for (ConditionTypeCode code : ConditionTypeCode.values()) {
                assertThat(conditionEvaluatorFactory.resolve(code)).isNotNull();
            }
            for (TargetTypeCode code : TargetTypeCode.values()) {
                assertThat(targetMatcherFactory.get(code)).isNotNull();
            }
            for (TypeCode code : TypeCode.values()) {
                assertThat(promotionStrategyFactory.resolve(code)).isNotNull();
            }
        }

        @Test
        @DisplayName("Should evaluate PAYMENT_METHOD condition accurately")
        void shouldEvaluatePaymentMethodCondition() {
            ConditionType condType = new ConditionType();
            condType.setCode(ConditionTypeCode.PAYMENT_METHOD);

            Condition cond = new Condition();
            cond.setConditionType(condType);
            cond.setConditionValue("CARD,GATEWAY");

            DeliveryOption delivery = new DeliveryOption();
            delivery.setId(1L);

            Promotion promo = new Promotion();
            promo.setStackable(true);

            PromotionContext matchCtx = new PromotionContext(
                    promo,
                    new CartPromotionRequest(null, delivery, List.of(), "CARD", "WEB")
            );
            paymentMethodEvaluator.evaluate(List.of(cond), matchCtx);
            assertThat(matchCtx.isCandidatesEmpty()).isFalse();

            PromotionContext mismatchCtx = new PromotionContext(
                    promo,
                    new CartPromotionRequest(null, delivery, List.of(), "CASH", "WEB")
            );
            paymentMethodEvaluator.evaluate(List.of(cond), mismatchCtx);
            assertThat(mismatchCtx.isCandidatesEmpty()).isTrue();
        }

        @Test
        @WithDefaultUser(authorities = "VIP_GOLD")
        @DisplayName("Should evaluate CUSTOMER_SEGMENT condition for VIP group and authorities")
        void shouldEvaluateCustomerSegmentCondition() {
            ConditionType condType = new ConditionType();
            condType.setCode(ConditionTypeCode.CUSTOMER_SEGMENT);

            Condition vipCond = new Condition();
            vipCond.setConditionType(condType);
            vipCond.setConditionValue("VIP_GOLD");

            DeliveryOption delivery = new DeliveryOption();
            delivery.setId(1L);

            Promotion promo = new Promotion();
            promo.setStackable(true);

            PromotionContext matchCtx = new PromotionContext(
                    promo,
                    new CartPromotionRequest(null, delivery, List.of())
            );
            customerSegmentEvaluator.evaluate(List.of(vipCond), matchCtx);
            assertThat(matchCtx.isCandidatesEmpty()).isFalse();

            Condition wrongCond = new Condition();
            wrongCond.setConditionType(condType);
            wrongCond.setConditionValue("WHOLESALE");

            PromotionContext mismatchCtx = new PromotionContext(
                    promo,
                    new CartPromotionRequest(null, delivery, List.of())
            );
            customerSegmentEvaluator.evaluate(List.of(wrongCond), mismatchCtx);
            assertThat(mismatchCtx.isCandidatesEmpty()).isTrue();
        }

        @Test
        @WithDefaultUser
        @DisplayName("Should evaluate FIRST_PURCHASE condition using order history port")
        void shouldEvaluateFirstPurchaseCondition() {
            ConditionType condType = new ConditionType();
            condType.setCode(ConditionTypeCode.FIRST_PURCHASE);

            Condition firstPurchaseCond = new Condition();
            firstPurchaseCond.setConditionType(condType);
            firstPurchaseCond.setConditionValue("true");

            DeliveryOption delivery = new DeliveryOption();
            delivery.setId(1L);

            Promotion promo = new Promotion();
            promo.setStackable(true);

            var zeroOrdersPort = new PromotionCustomerOrderHistoryPort() {
                @Override
                public long countOrders(Long userId) {
                    return 0L;
                }

                @Override
                public long countOrdersWithPromotion(Long userId, Long promotionId) {
                    return 0L;
                }
            };
            var firstPurchaseEvaluator = new FirstPurchaseConditionEvaluator(java.util.Optional.of(zeroOrdersPort));

            PromotionContext firstOrderCtx = new PromotionContext(
                    promo,
                    new CartPromotionRequest(null, delivery, List.of())
            );
            firstPurchaseEvaluator.evaluate(List.of(firstPurchaseCond), firstOrderCtx);
            assertThat(firstOrderCtx.isCandidatesEmpty()).isFalse();

            var returningOrdersPort = new PromotionCustomerOrderHistoryPort() {
                @Override
                public long countOrders(Long userId) {
                    return 2L;
                }

                @Override
                public long countOrdersWithPromotion(Long userId, Long promotionId) {
                    return 0L;
                }
            };
            var returningEvaluator = new FirstPurchaseConditionEvaluator(java.util.Optional.of(returningOrdersPort));

            PromotionContext returningCtx = new PromotionContext(
                    promo,
                    new CartPromotionRequest(null, delivery, List.of())
            );
            returningEvaluator.evaluate(List.of(firstPurchaseCond), returningCtx);
            assertThat(returningCtx.isCandidatesEmpty()).isTrue();
        }

        @Test
        @DisplayName("Should match ATTRIBUTE and ATTRIBUTE_VALUE targets accurately")
        void shouldMatchAttributeAndAttributeValueTargets() {
            Attribute colorAttr = new Attribute();
            colorAttr.setId(11L);
            AttributeValue redVal = new AttributeValue();
            redVal.setId(101L);

            ItemVariantAttributeValue ivav1 = new ItemVariantAttributeValue();
            ivav1.setAttribute(colorAttr);
            ivav1.setAttributeValue(redVal);

            ItemVariant matchingVariant = new ItemVariant();
            matchingVariant.setId(2001L);
            matchingVariant.setItemVariantAttributeValues(Set.of(ivav1));

            Attribute sizeAttr = new Attribute();
            sizeAttr.setId(22L);
            AttributeValue largeVal = new AttributeValue();
            largeVal.setId(202L);

            ItemVariantAttributeValue ivav2 = new ItemVariantAttributeValue();
            ivav2.setAttribute(sizeAttr);
            ivav2.setAttributeValue(largeVal);

            ItemVariant otherVariant = new ItemVariant();
            otherVariant.setId(2002L);
            otherVariant.setItemVariantAttributeValues(Set.of(ivav2));

            Promotion promo = new Promotion();
            promo.setStackable(true);

            Target attrTarget = new Target();
            attrTarget.setReferenceId(11L);
            PromotionContext attrCtx = new PromotionContext(promo, new ItemPromotionRequest(List.of(matchingVariant, otherVariant)));
            attributeTargetMatcher.match(Set.of(attrTarget), attrCtx);
            assertThat(attrCtx.getCandidateItems(PromotableType.ITEM_VARIANT)).containsOnlyKeys(2001L);

            Target valTarget = new Target();
            valTarget.setReferenceId(202L);
            PromotionContext valCtx = new PromotionContext(promo, new ItemPromotionRequest(List.of(matchingVariant, otherVariant)));
            attributeValueTargetMatcher.match(Set.of(valTarget), valCtx);
            assertThat(valCtx.getCandidateItems(PromotableType.ITEM_VARIANT)).containsOnlyKeys(2002L);
        }

        @Test
        @DisplayName("Should match channel targets (MOBILE, CARD_TRANSACTION) via TargetHandler")
        void shouldMatchChannelAndCardTargets() {
            TargetType mobileType = new TargetType();
            mobileType.setCode(TargetTypeCode.MOBILE);

            Promotion mobilePromo = new Promotion();
            mobilePromo.setTargetType(mobileType);
            mobilePromo.setStackable(true);

            DeliveryOption delivery = new DeliveryOption();
            delivery.setId(1L);

            PromotionContext mobileCtx = new PromotionContext(
                    mobilePromo,
                    new CartPromotionRequest(null, delivery, List.of(), "CASH", "MOBILE")
            );
            assertThat(targetHandler.handle(mobileCtx).proceed()).isTrue();

            PromotionContext webCtx = new PromotionContext(
                    mobilePromo,
                    new CartPromotionRequest(null, delivery, List.of(), "CASH", "WEB")
            );
            assertThat(targetHandler.handle(webCtx).proceed()).isFalse();

            TargetType cardType = new TargetType();
            cardType.setCode(TargetTypeCode.CARD_TRANSACTION);
            Promotion cardPromo = new Promotion();
            cardPromo.setTargetType(cardType);
            cardPromo.setStackable(true);

            PromotionContext cardCtx = new PromotionContext(
                    cardPromo,
                    new CartPromotionRequest(null, delivery, List.of(), "CARD", "WEB")
            );
            assertThat(targetHandler.handle(cardCtx).proceed()).isTrue();
        }

        @Test
        @DisplayName("Should apply partial DeliveryDiscountEffect for SHIPPING promotion with discount")
        void shouldApplyPartialShippingDiscount() {
            DiscountType discountType = new DiscountType();
            discountType.setCode(DiscountTypeCode.FIXED);

            Discount discount = new Discount();
            discount.setType(discountType);
            discount.setAmount(new BigDecimal("15.00"));

            Promotion promo = new Promotion();
            promo.setId(1101L);
            promo.setDiscount(discount);
            promo.setStackable(true);

            DeliveryOption delivery = new DeliveryOption();
            delivery.setId(50L);
            delivery.setCost(new BigDecimal("40.00"));

            DeliveryPromotionRequest request = new DeliveryPromotionRequest(List.of(delivery));
            PromotionContext context = new PromotionContext(promo, request);

            deliveryDiscountStrategy.execute(context);
            assertThat(context.getEffects()).hasSize(1);
            assertThat(context.getEffects().getFirst()).isInstanceOf(DeliveryDiscountEffect.class);

            promotionEffectApplier.apply(context);
            assertThat(delivery.calculateTotalDiscountAmount()).isEqualByComparingTo(new BigDecimal("15.00"));
            assertThat(delivery.calculateTotal()).isEqualByComparingTo(new BigDecimal("25.00"));
        }

        @Test
        @DisplayName("Should apply GiftEffect for GIFT promotion without explicit discount")
        void shouldApplyGiftEffect() {
            Promotion promo = new Promotion();
            promo.setId(1201L);
            promo.setStackable(true);

            ItemVariant variant = new ItemVariant();
            variant.setId(3001L);
            variant.setUnitPrice(new BigDecimal("50.00"));
            variant.setQuantity(2);

            DeliveryOption delivery = new DeliveryOption();
            delivery.setId(1L);

            CartPromotionRequest request = new CartPromotionRequest(null, delivery, List.of(variant));
            PromotionContext context = new PromotionContext(promo, request);

            giftStrategy.execute(context);
            assertThat(context.getEffects()).hasSize(1);
            assertThat(context.getEffects().getFirst()).isInstanceOf(GiftEffect.class);

            promotionEffectApplier.apply(context);
            assertThat(variant.getAppliedPromotions().getFirst().discountAmount())
                    .isEqualByComparingTo(new BigDecimal("50.00"));
            assertThat(variant.calculateTotal()).isEqualByComparingTo(new BigDecimal("50.00"));
        }

        @Test
        @DisplayName("Should distribute CART-scoped FIXED discount across items without multiplying per item")
        void shouldDistributeCartFixedDiscountAcrossItems() {
            Scope cartScope = new Scope();
            cartScope.setCode(ScopeCode.CART);

            DiscountType discountType = new DiscountType();
            discountType.setCode(DiscountTypeCode.FIXED);

            Discount discount = new Discount();
            discount.setType(discountType);
            discount.setAmount(new BigDecimal("50.00"));

            Promotion promo = new Promotion();
            promo.setId(1301L);
            promo.setScope(cartScope);
            promo.setDiscount(discount);
            promo.setStackable(true);

            ItemVariant v1 = new ItemVariant();
            v1.setId(4001L);
            v1.setUnitPrice(new BigDecimal("30.00"));
            v1.setQuantity(1);

            ItemVariant v2 = new ItemVariant();
            v2.setId(4002L);
            v2.setUnitPrice(new BigDecimal("40.00"));
            v2.setQuantity(2);

            DeliveryOption delivery = new DeliveryOption();
            delivery.setId(1L);

            PromotionContext context = new PromotionContext(
                    promo,
                    new CartPromotionRequest(null, delivery, List.of(v1, v2))
            );

            discountStrategy.execute(context);
            promotionEffectApplier.apply(context);

            BigDecimal totalDiscountApplied = v1.calculateTotalDiscountAmount().add(v2.calculateTotalDiscountAmount());
            assertThat(totalDiscountApplied).isEqualByComparingTo(new BigDecimal("50.00"));
            assertThat(v1.calculateTotal().add(v2.calculateTotal())).isEqualByComparingTo(new BigDecimal("60.00"));
        }

        @Test
        @DisplayName("Should scale PRODUCT-scoped FIXED discount by quantity and stack accurately")
        void shouldScaleProductFixedDiscountAndStackWithMultiQty() {
            Scope productScope = new Scope();
            productScope.setCode(ScopeCode.PRODUCT);

            DiscountType fixedType = new DiscountType();
            fixedType.setCode(DiscountTypeCode.FIXED);

            Discount fixedDiscount = new Discount();
            fixedDiscount.setType(fixedType);
            fixedDiscount.setAmount(new BigDecimal("10.00")); // $10 per unit

            Promotion promo1 = new Promotion();
            promo1.setId(1401L);
            promo1.setScope(productScope);
            promo1.setDiscount(fixedDiscount);
            promo1.setStackable(true);

            ItemVariant variant = new ItemVariant();
            variant.setId(4003L);
            variant.setUnitPrice(new BigDecimal("100.00"));
            variant.setQuantity(2);

            DeliveryOption delivery = new DeliveryOption();
            delivery.setId(1L);

            PromotionContext ctx1 = new PromotionContext(
                    promo1,
                    new CartPromotionRequest(null, delivery, List.of(variant))
            );
            discountStrategy.execute(ctx1);
            promotionEffectApplier.apply(ctx1);

            assertThat(variant.calculateTotalDiscountAmount()).isEqualByComparingTo(new BigDecimal("20.00"));
            assertThat(variant.getAppliedPromotions().getFirst().priceAfter()).isEqualByComparingTo(new BigDecimal("90.00"));
            assertThat(variant.calculateTotal()).isEqualByComparingTo(new BigDecimal("180.00"));

            Promotion promo2 = new Promotion();
            promo2.setId(1402L);
            promo2.setStackable(true);
            PromotionContext ctx2 = new PromotionContext(
                    promo2,
                    new CartPromotionRequest(null, delivery, List.of(variant))
            );
            ctx2.addEffect(new DiscountEffect(promo2.getId(), List.of(new DiscountedItemVariant(variant.getId(), new BigDecimal("20.00")))));
            promotionEffectApplier.apply(ctx2);

            assertThat(variant.getAppliedPromotions().get(1).priceBefore()).isEqualByComparingTo(new BigDecimal("90.00"));
            assertThat(variant.getAppliedPromotions().get(1).priceAfter()).isEqualByComparingTo(new BigDecimal("80.00"));
            assertThat(variant.calculateTotal()).isEqualByComparingTo(new BigDecimal("160.00"));
        }

    }

}
