package com.sashia.ecommerce.notification.email.internal;

import com.sashia.ecommerce.notification.email.Email;
import com.sashia.ecommerce.notification.email.dto.EmailSearchRequest;
import com.sashia.ecommerce.notification.email.gateway.EmailGatewayType;
import com.sashia.ecommerce.notification.email.status.EmailStatusCode;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

final class EmailSpecification {

    private EmailSpecification() {
    }

    static Specification<Email> bySearch(EmailSearchRequest search) {
        if (search == null) {
            return (root, _, _) -> null;
        }
        return hasRecipient(search.recipient())
                .and(hasStatus(search.status()))
                .and(hasProvider(search.provider()))
                .and(hasTemplate(search.templateName()));
    }

    static Specification<Email> hasRecipient(String recipient) {
        return (root, _, cb) -> !StringUtils.hasText(recipient) ? null : cb.equal(root.get("recipient"), recipient);
    }

    static Specification<Email> hasStatus(EmailStatusCode status) {
        return (root, _, cb) -> status == null ? null : cb.equal(root.get("status").get("code"), status);
    }

    static Specification<Email> hasProvider(EmailGatewayType provider) {
        return (root, _, cb) -> provider == null ? null : cb.equal(root.get("provider"), provider);
    }

    static Specification<Email> hasTemplate(String templateName) {
        return (root, _, cb) -> !StringUtils.hasText(templateName) ? null : cb.equal(root.get("template").get("name"), templateName);
    }

}
