package com.sashia.ecommerce.notification.email.gateway.resend;

import com.sashia.ecommerce.notification.email.gateway.EmailGatewayType;
import com.sashia.ecommerce.notification.email.gateway.dto.EmailSendRequest;
import com.sashia.ecommerce.notification.email.gateway.dto.EmailSendResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

@DisplayName("Resend Email Gateway Tests")
class ResendEmailGatewayTest {

    private static final String RESEND_URL = "https://api.resend.com/emails";

    @Test
    @DisplayName("Should POST JSON payload with Bearer token to Resend and return message id")
    void shouldSendEmailViaResend() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();

        server.expect(requestTo(RESEND_URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer re_test_123"))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.from").value("noreply@atrastones.com"))
                .andExpect(jsonPath("$.to[0]").value("user@example.com"))
                .andExpect(jsonPath("$.subject").value("Verification Code"))
                .andExpect(jsonPath("$.html").value("<p>123456</p>"))
                .andExpect(jsonPath("$.text").value("Code: 123456"))
                .andRespond(withSuccess("{\"id\":\"email_49a3999c\"}", MediaType.APPLICATION_JSON));

        var gateway = new ResendEmailGateway(builder, new ResendProperties("re_test_123", RESEND_URL));
        EmailSendResult result = gateway.send(new EmailSendRequest(
                "noreply@atrastones.com",
                "user@example.com",
                "Verification Code",
                "Code: 123456",
                "<p>123456</p>"
        ));

        assertThat(gateway.type()).isEqualTo(EmailGatewayType.RESEND);
        assertThat(result.successful()).isTrue();
        assertThat(result.messageId()).isEqualTo("email_49a3999c");
        assertThat(result.errorMessage()).isNull();
        server.verify();
    }

    @Test
    @DisplayName("Should return failure without HTTP call when API key is missing")
    void shouldFailWhenApiKeyMissing() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();

        var gateway = new ResendEmailGateway(builder, new ResendProperties("", RESEND_URL));
        EmailSendResult result = gateway.send(new EmailSendRequest(
                "noreply@atrastones.com",
                "user@example.com",
                "Subject",
                "Body"
        ));

        assertThat(result.successful()).isFalse();
        assertThat(result.errorMessage()).contains("API key");
        server.verify();
    }

    @Test
    @DisplayName("Should return structured failure when Resend API responds with 4xx")
    void shouldReturnFailureOnHttpError() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();

        server.expect(requestTo(RESEND_URL))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.UNPROCESSABLE_CONTENT)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"message\":\"Domain is not verified\"}"));

        var gateway = new ResendEmailGateway(builder, new ResendProperties("re_test_123", RESEND_URL));
        EmailSendResult result = gateway.send(new EmailSendRequest(
                "noreply@atrastones.com",
                "user@example.com",
                "Subject",
                "Body"
        ));

        assertThat(result.successful()).isFalse();
        assertThat(result.errorMessage()).contains("422").contains("Domain is not verified");
        server.verify();
    }

}
