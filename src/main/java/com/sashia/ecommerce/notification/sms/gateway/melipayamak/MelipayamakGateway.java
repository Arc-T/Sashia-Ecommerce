package com.sashia.ecommerce.notification.sms.gateway.melipayamak;

import com.sashia.ecommerce.notification.sms.gateway.AbstractSmsGateway;
import com.sashia.ecommerce.notification.sms.gateway.SmsGatewayType;
import com.sashia.ecommerce.notification.sms.gateway.dto.SmsSendRequest;
import com.sashia.ecommerce.notification.sms.gateway.dto.SmsSendResult;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@EnableConfigurationProperties(MelipayamakProperties.class)
public class MelipayamakGateway extends AbstractSmsGateway {

    private final RestClient restClient;
    private final MelipayamakProperties properties;

    public MelipayamakGateway(RestClient.Builder restClientBuilder, MelipayamakProperties properties) {
        this.restClient = restClientBuilder.build();
        this.properties = properties;
    }

    @Override
    public SmsGatewayType type() {
        return SmsGatewayType.MELIPAYAMAK;
    }

    @Override
    protected SmsSendResult doSend(SmsSendRequest request) {
        MeliPayamakRequest body = new MeliPayamakRequest(
                properties.username(),
                properties.password(),
                properties.from(),
                request.to(),
                request.text(),
                false
        );

        MeliPayamakResponse response = restClient.post()
                .uri(properties.url())
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(MeliPayamakResponse.class);

        if (response == null) {
            return SmsSendResult.failure(null, "Empty response from Melipayamak");
        }

        boolean successful = response.RetStatus() != null && response.RetStatus() == 1L;
        String raw = "RetStatus=%s, StrRetStatus=%s, Value=%s".formatted(
                response.RetStatus(), response.StrRetStatus(), response.Value());

        if (successful) {
            return SmsSendResult.success(response.Value(), raw);
        } else {
            return SmsSendResult.failure(raw, response.StrRetStatus());
        }
    }

    record MeliPayamakRequest(
            String username,
            String password,
            String from,
            String to,
            String text,
            boolean isFlash
    ) {
    }

    record MeliPayamakResponse(
            String Value,
            Long RetStatus,
            String StrRetStatus
    ) {
    }

}
