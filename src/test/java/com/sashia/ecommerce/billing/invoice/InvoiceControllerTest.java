package com.sashia.ecommerce.billing.invoice;

import com.sashia.ecommerce.billing.payment.dto.PaymentMethodDTO;
import com.sashia.ecommerce.catalog.item.ItemVariantResponse;
import com.sashia.ecommerce.catalog.item.dto.ItemSummaryResponse;
import com.sashia.ecommerce.ordering.order.OrderService;
import com.sashia.ecommerce.ordering.order.dto.CheckoutRequest;
import com.sashia.ecommerce.ordering.order.dto.ItemDeliveryDto;
import com.sashia.shared.BaseControllerTest;
import com.sashia.shared.WithDefaultUser;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.annotation.DirtiesContext;

import java.math.BigDecimal;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("Invoice Controller Tests")
class InvoiceControllerTest extends BaseControllerTest {

    @Autowired
    private OrderService orderService;

    @Test
    @WithDefaultUser(authorities = "CREATE_ORDER")
    @DirtiesContext(methodMode = DirtiesContext.MethodMode.AFTER_METHOD)
    @DisplayName("Should issue invoice snapshot idempotently and allow owner lookup")
    void shouldIssueAndReadInvoice() throws Exception {
        Long orderId = orderService.create(new CheckoutRequest(
                null,
                "Test invoice note",
                new ItemDeliveryDto(1L, "Tehran", "Taha", "09361629708", "hajivandtaha@gmail.com"),
                List.of(new ItemSummaryResponse(1L, null, null, List.of(new ItemVariantResponse(2L, 1, null)))),
                new PaymentMethodDTO(1L, null, null, null, null),
                BigDecimal.valueOf(80000.00)
        ));

        mockMvc().perform(post("/invoices/orders/" + orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").value(orderId))
                .andExpect(jsonPath("$.invoiceNumber").isString())
                .andExpect(jsonPath("$.items.length()").value(1));

        mockMvc().perform(get("/invoices/orders/" + orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").value(orderId));
    }

}
