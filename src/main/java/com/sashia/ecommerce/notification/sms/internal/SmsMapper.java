package com.sashia.ecommerce.notification.sms.internal;

import com.sashia.ecommerce.notification.sms.Sms;
import com.sashia.ecommerce.notification.sms.dto.SmsResponse;

final class SmsMapper {

    private SmsMapper() {
    }

    public static SmsResponse toDTO(Sms sms) {
        return new SmsResponse(
                sms.getId(),
                sms.getPhone(),
                sms.getProvider(),
                sms.getText(),
                sms.getStatus() != null ? sms.getStatus().getCode() : null,
                sms.getStatus() != null ? sms.getStatus().getStatus() : null,
                sms.getTemplate() != null ? sms.getTemplate().getName() : null,
                sms.getResponse(),
                sms.getDescription(),
                sms.getCreatedAt(),
                sms.getUpdatedAt()
        );
    }

}
