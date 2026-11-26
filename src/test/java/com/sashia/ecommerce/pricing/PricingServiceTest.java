package com.sashia.ecommerce.pricing;

import com.sashia.ecommerce.catalog.item.variant.ItemVariant;
import com.sashia.ecommerce.ordering.delivery.option.DeliveryOption;
import com.sashia.ecommerce.pricing.dto.LinePricingResult;
import com.sashia.ecommerce.pricing.dto.OrderPricingResult;
import com.sashia.ecommerce.pricing.dto.PricingLineRequest;
import com.sashia.shared.exception.BusinessRuleException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;

@SpringBootTest
@DisplayName("Pricing Service & Value Object Tests")
class PricingServiceTest {

    @Autowired
    private PricingService pricingService;

    @Nested
    @DisplayName("CurrencyCode & Money")
    class CurrencyAndMoneyTests {

        @Test
        @DisplayName("Should perform arithmetic, percentage, and minor-unit conversions accurately")
        void shouldPerformMoneyOperationsAccurately() {
            Money usd = Money.of(new BigDecimal("19.995"), CurrencyCode.USD);
            assertThat(usd.amount()).isEqualByComparingTo(new BigDecimal("20.00"));
            assertThat(CurrencyCode.USD.toMinorUnits(usd.amount())).isEqualTo(2000L);
            assertThat(CurrencyCode.USD.fromMinorUnits(2000L)).isEqualByComparingTo(new BigDecimal("20.00"));

            Money sum = usd.add(Money.of(new BigDecimal("5.50"), CurrencyCode.USD));
            assertThat(sum.amount()).isEqualByComparingTo(new BigDecimal("25.50"));

            Money tax = Money.of(new BigDecimal("100.00"), CurrencyCode.IRR)
                    .percentage(new BigDecimal("9"));
            assertThat(tax.amount()).isEqualByComparingTo(new BigDecimal("9.00"));
            assertThat(CurrencyCode.IRR.toMinorUnits(new BigDecimal("50000"))).isEqualTo(50000L);
        }

        @Test
        @DisplayName("Should reject currency mismatch and negative monetary values")
        void shouldRejectCurrencyMismatchAndNegativeAmounts() {
            Money irr = Money.of(new BigDecimal("100.00"), CurrencyCode.IRR);
            Money usd = Money.of(new BigDecimal("10.00"), CurrencyCode.USD);

            assertThatThrownBy(() -> irr.add(usd))
                    .isInstanceOf(BusinessRuleException.class)
                    .satisfies(ex -> assertThat(((BusinessRuleException) ex).getMessageKey())
                            .isEqualTo("pricing.currency.mismatch"));

            assertThatThrownBy(() -> Money.of(new BigDecimal("-1.00"), CurrencyCode.IRR))
                    .isInstanceOf(BusinessRuleException.class)
                    .satisfies(ex -> assertThat(((BusinessRuleException) ex).getMessageKey())
                            .isEqualTo("pricing.amount.negative"));
        }

    }

    @Nested
    @DisplayName("Priceable Null-Safe Subtotals")
    class PriceableTests {

        @Test
        @DisplayName("Should safely return zero when unitPrice or quantity is missing or non-positive")
        void shouldSafelyCalculateSubTotal() {
            ItemVariant unpriced = new ItemVariant();
            assertThat(unpriced.calculateSubTotal()).isEqualByComparingTo(BigDecimal.ZERO);

            ItemVariant zeroQty = new ItemVariant();
            zeroQty.setUnitPrice(new BigDecimal("50.00"));
            zeroQty.setQuantity(0);
            assertThat(zeroQty.calculateSubTotal()).isEqualByComparingTo(BigDecimal.ZERO);

            ItemVariant priced = new ItemVariant();
            priced.setUnitPrice(new BigDecimal("50.00"));
            priced.setQuantity(3);
            assertThat(priced.calculateSubTotal()).isEqualByComparingTo(new BigDecimal("150.00"));
        }

    }

    @Nested
    @DisplayName("PricingService Calculations")
    class PricingServiceCalculations {

        @Test
        @DisplayName("Should derive non-default currency consistently and reject mixed currencies")
        void shouldResolveAndValidateCurrencyConsistency() {
            ItemVariant usdItem = new ItemVariant();
            usdItem.setUnitPrice(new BigDecimal("25.00"));
            usdItem.setCurrency(CurrencyCode.USD);
            usdItem.setQuantity(2);

            DeliveryOption usdDelivery = new DeliveryOption();
            usdDelivery.setCost(new BigDecimal("5.00"));
            usdDelivery.setCurrency(CurrencyCode.USD);

            assertThat(pricingService.resolveConsistentCurrency(List.of(usdItem), usdDelivery))
                    .isEqualTo(CurrencyCode.USD);

            DeliveryOption irrDelivery = new DeliveryOption();
            irrDelivery.setCost(new BigDecimal("50000.00"));
            irrDelivery.setCurrency(CurrencyCode.IRR);

            assertThatThrownBy(() -> pricingService.resolveConsistentCurrency(List.of(usdItem), irrDelivery))
                    .isInstanceOf(BusinessRuleException.class)
                    .satisfies(ex -> assertThat(((BusinessRuleException) ex).getMessageKey())
                            .isEqualTo("pricing.currency.mismatch"));
        }

        @Test
        @DisplayName("Should calculate line and order pricing breakdown including discounts, tax, and additional charges")
        void shouldCalculateFullOrderBreakdownWithTaxAndCharges() {
            PricingLineRequest item1 = new PricingLineRequest(
                    new BigDecimal("100.00"),
                    2,
                    CurrencyCode.USD,
                    new BigDecimal("20.00")
            );
            PricingLineRequest item2 = new PricingLineRequest(
                    new BigDecimal("50.00"),
                    1,
                    CurrencyCode.USD,
                    new BigDecimal("100.00") // exceeds subtotal -> clamped to 50.00
            );
            PricingLineRequest delivery = new PricingLineRequest(
                    new BigDecimal("30.00"),
                    1,
                    CurrencyCode.USD,
                    new BigDecimal("10.00")
            );

            OrderPricingResult result = pricingService.calculateOrder(
                    List.of(item1, item2),
                    delivery,
                    new BigDecimal("5.00"),
                    new BigDecimal("10") // 10% tax on net taxable amount
            );

            // item1: subtotal=200, discount=20, net=180, tax=18, total=198
            // item2: subtotal=50, discount=50 (clamped), net=0, tax=0, total=0
            // delivery: cost=30-10=20; charges=5; totalDiscount=20+50+10=80; grandTotal=198+20+5=223
            assertAll("Verify full order pricing breakdown",
                    () -> assertThat(result.currency()).isEqualTo(CurrencyCode.USD),
                    () -> assertThat(result.subtotal()).isEqualByComparingTo(new BigDecimal("250.00")),
                    () -> assertThat(result.deliveryCost()).isEqualByComparingTo(new BigDecimal("20.00")),
                    () -> assertThat(result.deliveryDiscount()).isEqualByComparingTo(new BigDecimal("10.00")),
                    () -> assertThat(result.taxRate()).isEqualByComparingTo(new BigDecimal("10")),
                    () -> assertThat(result.taxAmount()).isEqualByComparingTo(new BigDecimal("18.00")),
                    () -> assertThat(result.additionalCharges()).isEqualByComparingTo(new BigDecimal("5.00")),
                    () -> assertThat(result.totalDiscountAmount()).isEqualByComparingTo(new BigDecimal("80.00")),
                    () -> assertThat(result.total()).isEqualByComparingTo(new BigDecimal("223.00")),
                    () -> assertThat(result.lines()).hasSize(2)
            );

            LinePricingResult secondLine = result.lines().get(1);
            assertThat(secondLine.discountAmount()).isEqualByComparingTo(new BigDecimal("50.00"));
            assertThat(secondLine.total()).isEqualByComparingTo(new BigDecimal("0.00"));
        }

        @Test
        @DisplayName("Should validate expected checkout total and fail on mismatch")
        void shouldValidateExpectedTotal() {
            pricingService.verifyExpectedTotal(
                    new BigDecimal("223.000"),
                    new BigDecimal("223.00"),
                    CurrencyCode.USD
            );

            assertThatThrownBy(() -> pricingService.verifyExpectedTotal(
                    new BigDecimal("200.00"),
                    new BigDecimal("223.00"),
                    CurrencyCode.USD
            ))
                    .isInstanceOf(BusinessRuleException.class)
                    .satisfies(ex -> assertThat(((BusinessRuleException) ex).getMessageKey())
                            .isEqualTo("pricing.total.mismatch"));
        }

    }

}
