package com.sashia.ecommerce.notification.sms.internal;

import com.sashia.ecommerce.notification.sms.Sms;
import com.sashia.ecommerce.notification.sms.dto.SmsSearchRequest;
import com.sashia.ecommerce.notification.sms.gateway.SmsGatewayType;
import com.sashia.ecommerce.notification.sms.status.SmsStatusCode;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

final class SmsSpecification {

    private SmsSpecification() {
    }

    static Specification<Sms> bySearch(SmsSearchRequest search) {
        return hasPhone(search.phone())
                .and(hasStatus(search.status()))
                .and(hasProvider(search.provider()))
                .and(hasTemplate(search.templateName()));
    }

    static Specification<Sms> hasPhone(String phone) {
        return (root, _, cb) -> !StringUtils.hasText(phone) ? null : cb.equal(root.get("phone"), phone);
    }

    static Specification<Sms> hasStatus(SmsStatusCode status) {
        return (root, _, cb) -> status == null ? null : cb.equal(root.get("status").get("code"), status);
    }

    static Specification<Sms> hasProvider(SmsGatewayType provider) {
        return (root, _, cb) -> provider == null ? null : cb.equal(root.get("provider"), provider);
    }

    static Specification<Sms> hasTemplate(String templateName) {
        return (root, _, cb) -> !StringUtils.hasText(templateName) ? null : cb.equal(root.get("template").get("name"), templateName);
    }

}
