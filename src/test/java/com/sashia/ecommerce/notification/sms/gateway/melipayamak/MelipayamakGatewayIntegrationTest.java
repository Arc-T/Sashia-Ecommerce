package com.sashia.ecommerce.notification.sms.gateway.melipayamak;

import com.sashia.ecommerce.notification.sms.gateway.dto.SmsSendRequest;
import com.sashia.ecommerce.notification.sms.gateway.dto.SmsSendResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledIfEnvironmentVariable;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        "melipayamak.username=${MELIPAYAMAK_USERNAME:}",
        "melipayamak.password=${MELIPAYAMAK_PASSWORD:${melipayamak.password:}}",
        "melipayamak.from=${MELIPAYAMAK_FROM:${melipayamak.from:}}"
})
@Tag("integration")
@EnabledIfEnvironmentVariable(named = "MELIPAYAMAK_TEST_USERNAME", matches = ".+")
@DisabledIfEnvironmentVariable(named = "SPRING_PROFILES_ACTIVE", matches = ".*prod.*")
@DisplayName("Melipayamak Gateway Live Integration Test")
class MelipayamakGatewayIntegrationTest {

    @Autowired
    private MelipayamakGateway gateway;

    @Value("${MELIPAYAMAK_TEST_PHONE:09361629708}")
    private String testPhone;

    @Test
    @DisplayName("Should send live SMS via Melipayamak when test credentials are provided in environment")
    void shouldSendLiveSms() {
        var result = gateway.send(new SmsSendRequest(testPhone, "Sashia live test message"));

        assertThat(result).isNotNull();
        assertThat(result.successful()).isTrue();
        assertThat(result.messageId()).isNotBlank();
    }
}
