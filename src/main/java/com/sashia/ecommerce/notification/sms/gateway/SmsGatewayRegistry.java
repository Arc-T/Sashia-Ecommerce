package com.sashia.ecommerce.notification.sms.gateway;

import com.sashia.shared.exception.ResourceNotFoundException;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
public class SmsGatewayRegistry {

    private final Map<SmsGatewayType, SmsGateway> gateways;

    public SmsGatewayRegistry(List<SmsGateway> gatewayList) {
        this.gateways = new EnumMap<>(SmsGatewayType.class);
        for (SmsGateway gateway : gatewayList) {
            SmsGateway previous = gateways.put(gateway.type(), gateway);
            if (previous != null) {
                throw new IllegalStateException(
                        "Duplicate SmsGateway for type " + gateway.type()
                                + ": " + previous.getClass().getName()
                                + " and " + gateway.getClass().getName());
            }
        }
    }

    public SmsGateway get(SmsGatewayType type) {
        SmsGateway gateway = gateways.get(type);
        if (gateway == null) {
            throw new ResourceNotFoundException("sms.gateway.not.found");
        }
        return gateway;
    }

    public boolean supports(SmsGatewayType type) {
        return gateways.containsKey(type);
    }

}
