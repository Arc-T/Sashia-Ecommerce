package com.sashia.ecommerce.notification.email.template.internal;

import com.sashia.ecommerce.notification.email.template.EmailTemplate;
import com.sashia.ecommerce.notification.email.template.dto.EmailTemplateCreateRequest;
import com.sashia.ecommerce.notification.email.template.dto.EmailTemplateResponse;
import com.sashia.ecommerce.notification.email.template.dto.EmailTemplateUpdateRequest;

final class EmailTemplateMapper {

    private EmailTemplateMapper() {
    }

    static EmailTemplateResponse toDTO(EmailTemplate template) {
        return new EmailTemplateResponse(
                template.getId(),
                template.getName(),
                template.getSubject(),
                template.getBody(),
                template.getHtml(),
                template.getCreatedAt(),
                template.getUpdatedAt()
        );
    }

    static EmailTemplate toEntity(EmailTemplateCreateRequest request) {
        EmailTemplate template = new EmailTemplate();
        template.setName(request.name().trim());
        template.setSubject(request.subject());
        template.setBody(request.body());
        template.setHtml(request.html());
        return template;
    }

    static void updateEntity(EmailTemplate template, EmailTemplateUpdateRequest request) {
        template.setSubject(request.subject());
        template.setBody(request.body());
        template.setHtml(request.html());
    }

}
