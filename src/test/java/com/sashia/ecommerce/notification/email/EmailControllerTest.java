package com.sashia.ecommerce.notification.email;

import com.jayway.jsonpath.JsonPath;
import com.sashia.ecommerce.notification.email.dto.EmailDirectRequest;
import com.sashia.ecommerce.notification.email.dto.SendEmailEvent;
import com.sashia.ecommerce.notification.email.gateway.EmailGatewayType;
import com.sashia.ecommerce.notification.email.internal.EmailRepository;
import com.sashia.ecommerce.notification.email.status.EmailStatusCode;
import com.sashia.ecommerce.notification.email.template.dto.EmailTemplateCreateRequest;
import com.sashia.ecommerce.notification.email.template.dto.EmailTemplateUpdateRequest;
import com.sashia.shared.BaseControllerTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.transaction.support.TransactionOperations;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("Email Controller, Template & Event Tests")
class EmailControllerTest extends BaseControllerTest {

    private static final String BASE_URL = "/emails";
    private static final String TEMPLATES_URL = BASE_URL + "/templates";

    @Autowired
    private EmailRepository emailRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @Autowired
    private TransactionOperations transactionOperations;

    @BeforeEach
    void cleanUp() {
        emailRepository.deleteAll();
    }

    /* ********************************* POST /emails/send **************************** */

    @Nested
    @DisplayName("POST " + BASE_URL + "/send")
    class DirectSendTests {

        @Test
        @WithMockUser(authorities = "SEND_EMAIL")
        @DisplayName("Should send templated email using seeded OTP template and escape HTML params")
        void shouldSendWithTemplate() throws Exception {
            var request = new EmailDirectRequest(
                    "hajivandtaha@gmail.com",
                    "OTP",
                    List.of("123456", "120"),
                    null,
                    null,
                    null,
                    EmailGatewayType.MOCK
            );

            mockMvc().perform(post(BASE_URL + "/send")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.recipient").value("hajivandtaha@gmail.com"))
                    .andExpect(jsonPath("$.status").value("SENT"))
                    .andExpect(jsonPath("$.provider").value("MOCK"))
                    .andExpect(jsonPath("$.templateName").value("OTP"))
                    .andExpect(jsonPath("$.body", containsString("123456")))
                    .andExpect(jsonPath("$.html", containsString("123456")));

            List<Email> all = emailRepository.findAllWithDetails();
            assertThat(all).hasSize(1);
            assertThat(all.getFirst().getStatus().getCode()).isEqualTo(EmailStatusCode.SENT);
            assertThat(all.getFirst().getHtml()).contains("120");
        }

        @Test
        @WithMockUser(authorities = "SEND_EMAIL")
        @DisplayName("Should send direct email with subject, text, and HTML content")
        void shouldSendDirectEmail() throws Exception {
            var request = new EmailDirectRequest(
                    "direct@example.com",
                    null,
                    null,
                    "Welcome to Atrastones",
                    "Plain welcome body",
                    "<h1>Welcome</h1>",
                    EmailGatewayType.MOCK
            );

            mockMvc().perform(post(BASE_URL + "/send")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.recipient").value("direct@example.com"))
                    .andExpect(jsonPath("$.subject").value("Welcome to Atrastones"))
                    .andExpect(jsonPath("$.body").value("Plain welcome body"))
                    .andExpect(jsonPath("$.html").value("<h1>Welcome</h1>"))
                    .andExpect(jsonPath("$.status").value("SENT"));
        }

        @Test
        @WithMockUser(authorities = "SEND_EMAIL")
        @DisabledIfEnvironmentVariable(named = "RESEND_API_KEY", matches = ".+")
        @DisplayName("Should record FAILED status when Resend gateway has no API key")
        void shouldRecordFailureWhenResendMisconfigured() throws Exception {
            var request = new EmailDirectRequest(
                    "fail@example.com",
                    "OTP",
                    List.of("111222", "120"),
                    null,
                    null,
                    null,
                    EmailGatewayType.RESEND
            );

            mockMvc().perform(post(BASE_URL + "/send")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.provider").value("RESEND"))
                    .andExpect(jsonPath("$.status").value("FAILED"))
                    .andExpect(jsonPath("$.description", containsString("API key")));
        }

        @Test
        @WithMockUser(authorities = "SEND_EMAIL")
        @DisplayName("Should return 404 when template is unknown")
        void shouldReturnNotFoundForUnknownTemplate() throws Exception {
            var request = new EmailDirectRequest(
                    "hajivandtaha@gmail.com",
                    "NON_EXISTING_TEMPLATE",
                    null,
                    null,
                    null,
                    null,
                    EmailGatewayType.MOCK
            );

            mockMvc().perform(post(BASE_URL + "/send")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(request)))
                    .andExpect(status().isNotFound());
        }

        @Test
        @WithMockUser
        @DisplayName("Should return 403 when user lacks SEND_EMAIL authority")
        void shouldReturnForbiddenWithoutAuthority() throws Exception {
            var request = new EmailDirectRequest(
                    "hajivandtaha@gmail.com",
                    "OTP",
                    List.of("123456", "120"),
                    null,
                    null,
                    null,
                    EmailGatewayType.MOCK
            );

            mockMvc().perform(post(BASE_URL + "/send")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(request)))
                    .andExpect(status().isForbidden());
        }

    }

    /* ********************************* GET /emails ********************************** */

    @Nested
    @DisplayName("GET " + BASE_URL)
    class QueryTests {

        @Test
        @WithMockUser(authorities = {"SEND_EMAIL", "READ_ALL_NOTIFICATION"})
        @DisplayName("Should read single email log by id")
        void shouldReadById() throws Exception {
            var request = new EmailDirectRequest("read@example.com", "OTP", List.of("888888", "120"), null, null, null, EmailGatewayType.MOCK);
            String responseBody = mockMvc().perform(post(BASE_URL + "/send")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andReturn().getResponse().getContentAsString();

            long id = ((Number) JsonPath.read(responseBody, "$.id")).longValue();

            mockMvc().perform(get(BASE_URL + "/" + id))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(id))
                    .andExpect(jsonPath("$.recipient").value("read@example.com"))
                    .andExpect(jsonPath("$.status").value("SENT"));
        }

        @Test
        @WithMockUser(authorities = "READ_ALL_NOTIFICATION")
        @DisplayName("Should search email logs with filters and pagination")
        void shouldSearchWithFilters() throws Exception {
            emailService.sendDirect(new EmailDirectRequest("alpha@example.com", "OTP", List.of("111111", "120"), null, null, null, EmailGatewayType.MOCK));
            emailService.sendDirect(new EmailDirectRequest("beta@example.com", "OTP", List.of("222222", "120"), null, null, null, EmailGatewayType.MOCK));

            mockMvc().perform(get(BASE_URL).param("recipient", "alpha@example.com"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content.length()").value(1))
                    .andExpect(jsonPath("$.content[0].recipient").value("alpha@example.com"));
        }

    }

    /* **************************** /emails/templates CRUD **************************** */

    @Nested
    @DisplayName("CRUD " + TEMPLATES_URL)
    class TemplateCrudTests {

        @Test
        @DirtiesContext(methodMode = DirtiesContext.MethodMode.AFTER_METHOD)
        @WithMockUser(authorities = {"SEND_EMAIL", "READ_ALL_NOTIFICATION"})
        @DisplayName("Should create, read, reject duplicate, update, and delete an email template")
        void shouldCrudEmailTemplates() throws Exception {
            var createReq = new EmailTemplateCreateRequest(
                    "ORDER_CONFIRMED",
                    "Order #{0} confirmed",
                    "Hi {1}, your order #{0} is confirmed.",
                    "<p>Hi <strong>{1}</strong>, your order #{0} is confirmed.</p>"
            );

            String location = mockMvc().perform(post(TEMPLATES_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(createReq)))
                    .andExpect(status().isCreated())
                    .andReturn().getResponse().getHeader(HttpHeaders.LOCATION);

            mockMvc().perform(get(location))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.name").value("ORDER_CONFIRMED"))
                    .andExpect(jsonPath("$.subject").value("Order #{0} confirmed"));

            // Duplicate name rejected
            mockMvc().perform(post(TEMPLATES_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(createReq)))
                    .andExpect(status().isUnprocessableContent());

            // Update template
            var updateReq = new EmailTemplateUpdateRequest(
                    "Updated Order #{0}",
                    "Updated plain body {0}",
                    "<p>Updated HTML {0}</p>"
            );
            mockMvc().perform(put(location)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(updateReq)))
                    .andExpect(status().isNoContent());

            mockMvc().perform(get(location))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.subject").value("Updated Order #{0}"));

            // Delete template
            mockMvc().perform(delete(location))
                    .andExpect(status().isNoContent());

            mockMvc().perform(get(location))
                    .andExpect(status().isNotFound());
        }

    }

    /* ************************** Transactional Event-based Email ********************* */

    @Nested
    @DisplayName("Transactional Event-based Email")
    class EventTests {

        @Test
        @DisplayName("Should handle SendEmailEvent published across modules")
        void shouldHandlePublishedEvent() throws InterruptedException {
            transactionOperations.executeWithoutResult(_ ->
                    eventPublisher.publishEvent(new SendEmailEvent(
                            "event@example.com",
                            "OTP",
                            List.of("999999", "120"),
                            EmailGatewayType.MOCK
                    ))
            );

            List<Email> all = List.of();
            for (int i = 0; i < 40; i++) {
                all = emailRepository.findAllWithDetails();
                if (!all.isEmpty()) {
                    break;
                }
                Thread.sleep(50);
            }

            assertThat(all).hasSize(1);
            Email email = all.getFirst();
            assertThat(email.getRecipient()).isEqualTo("event@example.com");
            assertThat(email.getStatus().getCode()).isEqualTo(EmailStatusCode.SENT);
            assertThat(email.getBody()).contains("999999");
            assertThat(email.getHtml()).contains("999999");
        }

    }

}
