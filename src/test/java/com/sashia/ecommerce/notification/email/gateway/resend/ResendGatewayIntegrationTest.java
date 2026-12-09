package com.sashia.ecommerce.notification.email.gateway.resend;

import com.sashia.ecommerce.notification.email.EmailProperties;
import com.sashia.ecommerce.notification.email.EmailService;
import com.sashia.ecommerce.notification.email.dto.EmailDirectRequest;
import com.sashia.ecommerce.notification.email.dto.EmailResponse;
import com.sashia.ecommerce.notification.email.gateway.EmailGatewayType;
import com.sashia.ecommerce.notification.email.gateway.dto.EmailSendRequest;
import com.sashia.ecommerce.notification.email.gateway.dto.EmailSendResult;
import com.sashia.ecommerce.notification.email.status.EmailStatusCode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Tag("integration")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
@EnabledIfEnvironmentVariable(named = "RESEND_API_KEY", matches = ".+")
@DisplayName("Resend Live Integration Tests")
class ResendGatewayIntegrationTest {

    @Autowired
    private ResendEmailGateway gateway;

    @Autowired
    private EmailService emailService;

    @Autowired
    private EmailProperties emailProperties;

    @Value("${RESEND_TEST_TO:delivered@resend.dev}")
    private String testRecipient;

    @Test
    @DisplayName("Should send live direct email via Resend API")
    void shouldSendDirectEmailViaResend() {
        EmailSendResult result = gateway.send(new EmailSendRequest(
                emailProperties.from(),
                testRecipient,
                "Atrastones Resend Integration Test",
                "Plain-text integration test from Atrastones backend.",
                "<p>Integration test from <strong>Atrastones</strong> backend.</p>"
        ));

        assertThat(result.successful()).isTrue();
        assertThat(result.messageId()).isNotBlank();
        assertThat(result.errorMessage()).isNull();
    }

    @Test
    @DisplayName("Should send live templated OTP email via EmailService and Resend")
    void shouldSendTemplatedOtpEmailViaResend() {
        EmailResponse response = emailService.sendDirect(new EmailDirectRequest(
                testRecipient,
                "OTP",
                List.of("123456", "120"),
                null,
                null,
                null,
                EmailGatewayType.RESEND
        ));

        assertThat(response.provider()).isEqualTo(EmailGatewayType.RESEND);
        assertThat(response.status()).isEqualTo(EmailStatusCode.SENT);
        assertThat(response.response()).isNotBlank();
    }

}
