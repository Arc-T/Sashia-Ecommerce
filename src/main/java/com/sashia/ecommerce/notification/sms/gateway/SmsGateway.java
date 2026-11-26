package com.sashia.ecommerce.notification.sms.gateway;

import com.sashia.ecommerce.notification.sms.gateway.dto.SmsSendRequest;
import com.sashia.ecommerce.notification.sms.gateway.dto.SmsSendResult;

public interface SmsGateway {

    SmsGatewayType type();

    SmsSendResult send(SmsSendRequest request);

}
