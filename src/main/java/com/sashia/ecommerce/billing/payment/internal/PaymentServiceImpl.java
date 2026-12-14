package com.sashia.ecommerce.billing.payment.internal;

import com.sashia.ecommerce.billing.payment.Payment;
import com.sashia.ecommerce.billing.payment.PaymentRepository;
import com.sashia.ecommerce.billing.payment.PaymentService;
import com.sashia.ecommerce.billing.payment.dto.PaymentDTO;
import com.sashia.ecommerce.billing.payment.dto.PaymentStatus;
import com.sashia.ecommerce.billing.payment.opg.PaymentGateway;
import com.sashia.ecommerce.billing.payment.opg.PaymentGatewayRegistry;
import com.sashia.ecommerce.billing.payment.opg.PaymentGatewayType;
import com.sashia.ecommerce.billing.payment.opg.PaymentLockService;
import com.sashia.ecommerce.billing.payment.opg.dto.PaymentInitiateRequest;
import com.sashia.ecommerce.billing.payment.opg.dto.PaymentInitiateResult;
import com.sashia.ecommerce.billing.payment.opg.dto.PaymentVerifyRequest;
import com.sashia.ecommerce.billing.payment.opg.dto.PaymentVerifyResult;
import com.sashia.ecommerce.identity.user.User;
import com.sashia.ecommerce.identity.user.UserService;
import com.sashia.ecommerce.ordering.order.Order;
import com.sashia.ecommerce.ordering.order.OrderService;
import com.sashia.ecommerce.ordering.order.dto.OrderStatusType;
import com.sashia.shared.exception.BusinessRuleException;
import com.sashia.shared.exception.InvalidResourceException;
import com.sashia.shared.exception.ResourceNotFoundException;
import com.sashia.shared.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PaymentServiceImpl implements PaymentService {

    private final UserService userService;
    private final OrderService orderService;
    private final PaymentLockService lockService;
    private final PaymentRepository paymentRepository;
    private final PaymentGatewayRegistry gatewayRegistry;

    private static PaymentVerifyResult alreadyPaidResult(PaymentGatewayType gatewayType, Payment payment) {
        return new PaymentVerifyResult(
                gatewayType,
                PaymentStatus.PAID,
                payment.getAuthority(),
                payment.getReferenceId(),
                payment.getFeeType(),
                payment.getFee() != 0 ? payment.getFee() : null
        );
    }

    @Override
    @Transactional
    public PaymentInitiateResult initiate(PaymentInitiateRequest request) {
        return lockService.execute(request.orderId(), () -> doInitiate(request));
    }

    @Override
    @Transactional
    public PaymentVerifyResult verify(PaymentVerifyRequest request) {
        return lockService.execute(request.orderId(), () -> doVerify(request, true));
    }

    @Override
    public Optional<PaymentDTO> read(Long id) {
        return paymentRepository.findByIdWithOrderAndUser(id).map(payment -> {
            requireOrderOwnership(payment.getOrder());
            return PaymentMapper.toDTO(payment);
        });
    }

    @Override
    public Optional<PaymentDTO> readByAuthority(String authority) {
        return paymentRepository.findByAuthorityWithOrder(authority).map(payment -> {
            requireOrderOwnership(payment.getOrder());
            return PaymentMapper.toDTO(payment);
        });
    }

    /* ********************************** HELPERS ************************************* */

    @Override
    @Transactional
    public PaymentVerifyResult verifyCallback(String authority, String status, PaymentGatewayType gatewayType) {
        if (!StringUtils.hasText(authority)) {
            throw new InvalidResourceException("payment.callback.invalid");
        }

        Payment payment = paymentRepository.findByAuthorityWithOrder(authority)
                .orElseThrow(() -> new ResourceNotFoundException("payment.not.found"));

        PaymentGatewayType resolvedGateway = gatewayType != null ? gatewayType : PaymentGatewayType.ZARINPAL;
        Long orderId = payment.getOrder().getId();

        return lockService.execute(orderId, () -> {
            if (payment.getStatus() == PaymentStatus.PAID) {
                return alreadyPaidResult(resolvedGateway, payment);
            }
            if (!"OK".equalsIgnoreCase(status)) {
                payment.setStatus(PaymentStatus.FAILED);
                paymentRepository.save(payment);
                return new PaymentVerifyResult(resolvedGateway, PaymentStatus.FAILED, authority, null, null, null);
            }
            return doVerify(new PaymentVerifyRequest(resolvedGateway, authority, payment.getAmount(), orderId), false);
        });
    }

    private PaymentInitiateResult doInitiate(PaymentInitiateRequest request) {
        Order order = orderService.findEntityById(request.orderId())
                .orElseThrow(() -> new ResourceNotFoundException("order.not.found"));

        requireOrderOwnership(order);

        if (order.getStatus() != OrderStatusType.PENDING) {
            throw new BusinessRuleException("payment.order.status.not.pending");
        }

        User user = userService.findEntityById(SecurityUtils.getCurrentUserId())
                .orElseThrow(() -> new ResourceNotFoundException("user.not.found"));

        boolean alreadyPaid = paymentRepository.findByOrderId(request.orderId()).stream()
                .anyMatch(p -> p.getStatus() == PaymentStatus.PAID);

        if (alreadyPaid) {
            throw new BusinessRuleException("payment.order.already.paid");
        }

        PaymentGateway gateway = gatewayRegistry.get(request.gatewayType());
        PaymentInitiateResult result = gateway.initiate(request);

        Payment payment = PaymentMapper.toPendingEntity(request, result, user, order);
        paymentRepository.save(payment);

        return result;
    }

    private PaymentVerifyResult doVerify(PaymentVerifyRequest request, boolean enforceCallerOwnership) {
        Payment payment = paymentRepository.findByAuthorityWithOrder(request.authority())
                .orElseThrow(() -> new ResourceNotFoundException("payment.not.found"));

        if (enforceCallerOwnership) {
            requireOrderOwnership(payment.getOrder());
        }

        if (payment.getStatus() == PaymentStatus.PAID) {
            return alreadyPaidResult(request.gatewayType(), payment);
        }

        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new BusinessRuleException("payment.status.not.pending");
        }

        if (!Objects.equals(payment.getAmount(), request.amount())) {
            throw new BusinessRuleException("payment.amount.mismatch");
        }

        PaymentGateway gateway = gatewayRegistry.get(request.gatewayType());
        PaymentVerifyResult result = gateway.verify(request);

        PaymentMapper.applyVerify(payment, result);
        paymentRepository.save(payment);

        applyOrderStatusAfterPayment(payment.getOrder().getId(), result);

        return result;
    }

    private void requireOrderOwnership(Order order) {
        if (SecurityUtils.hasAnyAuthority("READ_ALL_PAYMENTS", "READ_ALL_ORDERS", "ROLE_SUPER_ADMIN")) {
            return;
        }
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (order == null || order.getUser() == null || !Objects.equals(order.getUser().getId(), currentUserId)) {
            throw new AccessDeniedException("authorization.invalid");
        }
    }

    private void applyOrderStatusAfterPayment(Long orderId, PaymentVerifyResult result) {
        if (result.isSuccessful()) {
            orderService.transitionStatus(
                    orderId,
                    OrderStatusType.PAID,
                    "Payment verified | authority=" + result.authority()
                            + (result.referenceId() != null ? " ref=" + result.referenceId() : "")
            );
        }
    }
}
