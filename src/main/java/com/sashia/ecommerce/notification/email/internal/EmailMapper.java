package com.sashia.ecommerce.notification.email.internal;

import com.sashia.ecommerce.notification.email.Email;
import com.sashia.ecommerce.notification.email.dto.EmailResponse;

final class EmailMapper {

    private EmailMapper() {
    }

    static EmailResponse toDTO(Email email) {
        return new EmailResponse(
                email.getId(),
                email.getRecipient(),
                email.getProvider(),
                email.getSubject(),
                email.getBody(),
                email.getHtml(),
                email.getStatus() != null ? email.getStatus().getCode() : null,
                email.getStatus() != null ? email.getStatus().getStatus() : null,
                email.getTemplate() != null ? email.getTemplate().getName() : null,
                email.getResponse(),
                email.getDescription(),
                email.getCreatedAt(),
                email.getUpdatedAt()
        );
    }

}
