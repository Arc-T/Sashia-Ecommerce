package com.sashia.ecommerce.notification.sms.gateway.melipayamak;

import com.sashia.ecommerce.notification.sms.gateway.dto.SmsSendRequest;
import com.sashia.ecommerce.notification.sms.gateway.dto.SmsSendResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.HttpServerErrorException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

@DisplayName("Melipayamak Gateway Mock Client Tests")
class MelipayamakGatewayTest {

    private static final String URL = "https://rest.payamak-panel.com/api/SendSMS/SendSMS";

    private MockRestServiceServer mockServer;
    private MelipayamakGateway gateway;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        this.mockServer = MockRestServiceServer.bindTo(builder).build();
        MelipayamakProperties properties = new MelipayamakProperties(
                "testuser",
                "testpassword",
                "50004000",
                URL
        );
        this.gateway = new MelipayamakGateway(builder, properties);
    }

    @Test
    @DisplayName("Should serialize request correctly and return success result on RetStatus = 1")
    void shouldSendSmsSuccessfully() {
        mockServer.expect(requestTo(URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.username").value("testuser"))
                .andExpect(jsonPath("$.password").value("testpassword"))
                .andExpect(jsonPath("$.from").value("50004000"))
                .andExpect(jsonPath("$.to").value("09361629708"))
                .andExpect(jsonPath("$.text").value("Your OTP code: 4567"))
                .andExpect(jsonPath("$.isFlash").value(false))
                .andRespond(withSuccess("""
                        {
                            "Value": "1234567890",
                            "RetStatus": 1,
                            "StrRetStatus": "Ok"
                        }
                        """, MediaType.APPLICATION_JSON));

        SmsSendResult result = gateway.send(new SmsSendRequest("09361629708", "Your OTP code: 4567"));

        mockServer.verify();
        assertThat(result.successful()).isTrue();
        assertThat(result.messageId()).isEqualTo("1234567890");
        assertThat(result.errorMessage()).isNull();
        assertThat(result.rawResponse()).contains("RetStatus=1");
    }

    @Test
    @DisplayName("Should handle provider rejection when RetStatus != 1")
    void shouldHandleProviderRejection() {
        mockServer.expect(requestTo(URL))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("""
                        {
                            "Value": "0",
                            "RetStatus": 3,
                            "StrRetStatus": "Invalid Credentials"
                        }
                        """, MediaType.APPLICATION_JSON));

        SmsSendResult result = gateway.send(new SmsSendRequest("09361629708", "Test message"));

        mockServer.verify();
        assertThat(result.successful()).isFalse();
        assertThat(result.messageId()).isNull();
        assertThat(result.errorMessage()).isEqualTo("Invalid Credentials");
        assertThat(result.rawResponse()).contains("RetStatus=3");
    }

    @Test
    @DisplayName("Should handle empty JSON response gracefully as failure")
    void shouldHandleEmptyResponse() {
        mockServer.expect(requestTo(URL))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("", MediaType.APPLICATION_JSON));

        SmsSendResult result = gateway.send(new SmsSendRequest("09361629708", "Test message"));

        mockServer.verify();
        assertThat(result.successful()).isFalse();
        assertThat(result.errorMessage()).contains("Empty response");
    }

    @Test
    @DisplayName("Should log and rethrow when HTTP call fails with server error")
    void shouldPropagateHttpErrors() {
        mockServer.expect(requestTo(URL))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withServerError());

        assertThatThrownBy(() -> gateway.send(new SmsSendRequest("09361629708", "Test message")))
                .isInstanceOf(HttpServerErrorException.class);

        mockServer.verify();
    }
}
