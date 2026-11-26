package com.sashia.ecommerce.notification.sms.dto;

import com.sashia.ecommerce.notification.sms.gateway.SmsGatewayType;
import jakarta.validation.constraints.NotBlank;
import org.jspecify.annotations.Nullable;

import java.util.List;

public record SmsDirectRequest(
        @NotBlank(message = "sms.phone.not.blank") String phone,
        @Nullable String templateName,
        @Nullable List<String> params,
        @Nullable String text,
        @Nullable SmsGatewayType provider
) {
}
