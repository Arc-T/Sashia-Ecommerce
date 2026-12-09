package com.sashia.ecommerce.notification.email.gateway.resend;

import com.sashia.ecommerce.notification.email.gateway.AbstractEmailGateway;
import com.sashia.ecommerce.notification.email.gateway.EmailGatewayType;
import com.sashia.ecommerce.notification.email.gateway.dto.EmailSendRequest;
import com.sashia.ecommerce.notification.email.gateway.dto.EmailSendResult;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class ResendEmailGateway extends AbstractEmailGateway {

    private final RestClient restClient;
    private final ResendProperties properties;

    public ResendEmailGateway(RestClient.Builder restClientBuilder, ResendProperties properties) {
        this.restClient = restClientBuilder.build();
        this.properties = properties;
    }

    @Override
    public EmailGatewayType type() {
        return EmailGatewayType.RESEND;
    }

    @Override
    protected EmailSendResult doSend(EmailSendRequest request) {
        if (!StringUtils.hasText(properties.apiKey())) {
            return EmailSendResult.failure("Resend API key is not configured");
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("from", request.from());
        payload.put("to", List.of(request.to()));
        payload.put("subject", request.subject());
        if (StringUtils.hasText(request.html())) {
            payload.put("html", request.html());
        }
        if (StringUtils.hasText(request.body())) {
            payload.put("text", request.body());
        }

        try {
            ResendResponse response = restClient.post()
                    .uri(properties.url())
                    .header("Authorization", "Bearer " + properties.apiKey())
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .body(ResendResponse.class);

            if (response == null || !StringUtils.hasText(response.id())) {
                return EmailSendResult.failure("Empty response from Resend");
            }

            return EmailSendResult.success(response.id());
        } catch (RestClientResponseException e) {
            return EmailSendResult.failure("HTTP " + e.getStatusCode().value() + ": " + e.getResponseBodyAsString());
        }
    }

    record ResendResponse(String id) {
    }

}
