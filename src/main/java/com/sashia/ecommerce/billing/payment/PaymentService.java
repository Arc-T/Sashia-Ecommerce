package com.sashia.ecommerce.billing.payment;

import com.sashia.ecommerce.billing.payment.dto.PaymentDTO;
import com.sashia.ecommerce.billing.payment.opg.PaymentGatewayType;
import com.sashia.ecommerce.billing.payment.opg.dto.PaymentInitiateRequest;
import com.sashia.ecommerce.billing.payment.opg.dto.PaymentInitiateResult;
import com.sashia.ecommerce.billing.payment.opg.dto.PaymentVerifyRequest;
import com.sashia.ecommerce.billing.payment.opg.dto.PaymentVerifyResult;

import java.util.Optional;

/**
 * Application service for payments: gateway orchestration and persistence.
 */
public interface PaymentService {

    /**
     * Initiate payment at the selected gateway and persist a {@code PENDING} payment row.
     */
    PaymentInitiateResult initiate(PaymentInitiateRequest request);

    /**
     * Verify payment at the gateway and update the payment and order state.
     */
    PaymentVerifyResult verify(PaymentVerifyRequest request);

    /**
     * Read a payment record by its identifier.
     */
    Optional<PaymentDTO> read(Long id);

    /**
     * Read a payment record by its gateway authority token.
     */
    Optional<PaymentDTO> readByAuthority(String authority);

    /**
     * Handle an external payment gateway callback redirect and trigger verification.
     */
    PaymentVerifyResult verifyCallback(String authority, String status, PaymentGatewayType gatewayType);

}
