package com.sashia.ecommerce.notification.sms.dto;

import com.sashia.ecommerce.notification.sms.gateway.SmsGatewayType;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.List;

public record SendSmsEvent(
        @NonNull String phone,
        @NonNull String templateName,
        @Nullable List<String> params,
        @Nullable SmsGatewayType provider
) {
    public SendSmsEvent(String phone, String templateName, List<String> params) {
        this(phone, templateName, params, null);
    }

    public SendSmsEvent(String phone, String templateName, String... params) {
        this(phone, templateName, params == null ? List.of() : List.of(params), null);
    }
}
