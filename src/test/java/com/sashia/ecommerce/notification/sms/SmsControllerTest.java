package com.sashia.ecommerce.notification.sms;

import com.jayway.jsonpath.JsonPath;
import com.sashia.ecommerce.notification.sms.dto.SendSmsEvent;
import com.sashia.ecommerce.notification.sms.dto.SmsDirectRequest;
import com.sashia.ecommerce.notification.sms.gateway.SmsGatewayType;
import com.sashia.ecommerce.notification.sms.internal.SmsRepository;
import com.sashia.ecommerce.notification.sms.status.SmsStatusCode;
import com.sashia.shared.BaseControllerTest;
import com.sashia.shared.WithDefaultUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.MediaType;
import org.springframework.transaction.support.TransactionOperations;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("SMS Controller & Event Tests")
class SmsControllerTest extends BaseControllerTest {

    private static final String BASE_URL = "/sms";

    @Autowired
    private SmsRepository smsRepository;

    @Autowired
    private SmsService smsService;

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @Autowired
    private TransactionOperations transactionOperations;

    @BeforeEach
    void cleanUp() {
        smsRepository.deleteAll();
    }

    @Nested
    @DisplayName("POST " + BASE_URL + "/send")
    class DirectSendTests {

        @Test
        @WithDefaultUser(authorities = "SEND_SMS")
        @DisplayName("Should send SMS using a database template")
        void shouldSendWithTemplate() throws Exception {
            var request = new SmsDirectRequest(
                    "09121111111",
                    "OTP",
                    List.of("123456"),
                    null,
                    SmsGatewayType.MOCK
            );

            mockMvc().perform(post(BASE_URL + "/send")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.phone").value("09121111111"))
                    .andExpect(jsonPath("$.status").value("SENT"))
                    .andExpect(jsonPath("$.text", containsString("123456")))
                    .andExpect(jsonPath("$.provider").value("MOCK"))
                    .andExpect(jsonPath("$.templateName").value("OTP"));

            List<Sms> all = smsRepository.findAllWithDetails();
            assertThat(all).hasSize(1);
            assertThat(all.getFirst().getStatus().getCode()).isEqualTo(SmsStatusCode.SENT);
            assertThat(all.getFirst().getText()).contains("123456");
        }

        @Test
        @WithDefaultUser(authorities = "SEND_SMS")
        @DisplayName("Should send SMS with raw text directly")
        void shouldSendWithRawText() throws Exception {
            var request = new SmsDirectRequest(
                    "09122222222",
                    null,
                    null,
                    "Hello custom message",
                    SmsGatewayType.MOCK
            );

            mockMvc().perform(post(BASE_URL + "/send")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.phone").value("09122222222"))
                    .andExpect(jsonPath("$.status").value("SENT"))
                    .andExpect(jsonPath("$.text").value("Hello custom message"));

            List<Sms> all = smsRepository.findAllWithDetails();
            assertThat(all).hasSize(1);
            assertThat(all.getFirst().getText()).isEqualTo("Hello custom message");
        }

        @Test
        @WithDefaultUser(authorities = "SEND_SMS")
        @DisplayName("Should return 404 when template is unknown")
        void shouldFailOnUnknownTemplate() throws Exception {
            var request = new SmsDirectRequest(
                    "09123333333",
                    "NON_EXISTING_TEMPLATE",
                    null,
                    null,
                    SmsGatewayType.MOCK
            );

            mockMvc().perform(post(BASE_URL + "/send")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(request)))
                    .andExpect(status().isNotFound());
        }

        @Test
        @WithDefaultUser
        @DisplayName("Should return 403 when user lacks SEND_SMS authority")
        void shouldBeForbiddenWithoutAuthority() throws Exception {
            var request = new SmsDirectRequest(
                    "09124444444",
                    "OTP",
                    List.of("123456"),
                    null,
                    SmsGatewayType.MOCK
            );

            mockMvc().perform(post(BASE_URL + "/send")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(request)))
                    .andExpect(status().isForbidden());
        }

    }

    @Nested
    @DisplayName("GET " + BASE_URL)
    class QueryTests {

        @Test
        @WithDefaultUser(authorities = {"SEND_SMS", "READ_ALL_NOTIFICATION"})
        @DisplayName("Should read single SMS log by id")
        void shouldReadById() throws Exception {
            var directRequest = new SmsDirectRequest("09125555555", "OTP", List.of("8888"), null, SmsGatewayType.MOCK);
            String responseBody = mockMvc().perform(post(BASE_URL + "/send")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(directRequest)))
                    .andExpect(status().isOk())
                    .andReturn().getResponse().getContentAsString();

            long id = ((Number) JsonPath.read(responseBody, "$.id")).longValue();

            mockMvc().perform(get(BASE_URL + "/" + id))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(id))
                    .andExpect(jsonPath("$.phone").value("09125555555"))
                    .andExpect(jsonPath("$.status").value("SENT"));
        }

        @Test
        @WithDefaultUser(authorities = {"SEND_SMS", "READ_ALL_NOTIFICATION"})
        @DisplayName("Should search SMS logs with pagination and filters")
        void shouldSearchWithFilters() throws Exception {
            smsService.sendDirect(new SmsDirectRequest("09126666661", "OTP", List.of("1111"), null, SmsGatewayType.MOCK));
            smsService.sendDirect(new SmsDirectRequest("09126666662", "OTP", List.of("2222"), null, SmsGatewayType.MOCK));

            mockMvc().perform(get(BASE_URL).param("phone", "09126666661"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content.length()").value(1))
                    .andExpect(jsonPath("$.content[0].phone").value("09126666661"));
        }

    }

    @Nested
    @DisplayName("Transactional Event-based SMS")
    class EventTests {

        @Test
        @DisplayName("Should handle SendSmsEvent published across modules")
        void shouldHandlePublishedEvent() throws InterruptedException {
            transactionOperations.executeWithoutResult(status ->
                    eventPublisher.publishEvent(new SendSmsEvent("09127777777", "OTP", List.of("999999"), SmsGatewayType.MOCK))
            );

            Thread.sleep(1000);

            List<Sms> all = smsRepository.findAllWithDetails();
            assertThat(all).hasSize(1);
            Sms sms = all.getFirst();
            assertThat(sms.getPhone()).isEqualTo("09127777777");
            assertThat(sms.getStatus().getCode()).isEqualTo(SmsStatusCode.SENT);
            assertThat(sms.getText()).contains("999999");
        }

    }

}
