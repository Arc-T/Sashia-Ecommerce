package com.sashia.ecommerce.notification.email.gateway;

import com.sashia.ecommerce.notification.email.gateway.dto.EmailSendRequest;
import com.sashia.ecommerce.notification.email.gateway.dto.EmailSendResult;

public interface EmailGateway {

    EmailGatewayType type();

    EmailSendResult send(EmailSendRequest request);

}
