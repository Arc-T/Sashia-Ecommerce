package com.sashia.ecommerce.notification.email.gateway;

import com.sashia.shared.exception.ResourceNotFoundException;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
public class EmailGatewayRegistry {

    private final Map<EmailGatewayType, EmailGateway> gateways;

    public EmailGatewayRegistry(List<EmailGateway> gatewayList) {
        this.gateways = new EnumMap<>(EmailGatewayType.class);
        for (EmailGateway gateway : gatewayList) {
            EmailGateway previous = gateways.put(gateway.type(), gateway);
            if (previous != null) {
                throw new IllegalStateException(
                        "Duplicate EmailGateway for type " + gateway.type()
                                + ": " + previous.getClass().getName()
                                + " and " + gateway.getClass().getName());
            }
        }
    }

    public EmailGateway get(EmailGatewayType type) {
        EmailGateway gateway = gateways.get(type);
        if (gateway == null) {
            throw new ResourceNotFoundException("email.gateway.not.found");
        }
        return gateway;
    }

}
