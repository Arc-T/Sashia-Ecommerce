package com.sashia.ecommerce.identity.authentication;

import com.jayway.jsonpath.JsonPath;
import com.sashia.ecommerce.identity.authentication.dto.LoginRequest;
import com.sashia.ecommerce.identity.authentication.dto.LoginType;
import com.sashia.ecommerce.identity.authentication.dto.OtpSendRequest;
import com.sashia.ecommerce.identity.authentication.dto.OtpVerifyRequest;
import com.sashia.ecommerce.identity.authentication.dto.PasswordResetRequest;
import com.sashia.ecommerce.identity.authentication.dto.RegisterRequest;
import com.sashia.ecommerce.identity.user.dto.GenderType;
import com.sashia.ecommerce.notification.email.EmailService;
import com.sashia.ecommerce.notification.email.dto.SendEmailEvent;
import com.sashia.ecommerce.notification.sms.SmsService;
import com.sashia.ecommerce.notification.sms.dto.SendSmsEvent;
import com.sashia.shared.BaseControllerTest;
import com.sashia.shared.Language;
import com.sashia.shared.TestWithLocale;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("Authentication Controller Tests")
class AuthControllerTest extends BaseControllerTest {

    private static final String BASE_URL = "/authentication";
    private static final String EXISTING_PHONE = "361629708";
    private static final String EXISTING_EMAIL = "hajivandtaha@gmail.com";

    @MockitoSpyBean
    private SmsService smsService;

    @MockitoSpyBean
    private EmailService emailService;

    @Nested
    @DisplayName("POST " + BASE_URL)
    class Login {

        @Test
        @DisplayName("Should authenticate user by phone and return JWT usable on /users/me")
        void shouldAuthenticateUser() throws Exception {
            LoginRequest request = new LoginRequest(EXISTING_PHONE, "1234321", false);

            String body = mockMvc().perform(post(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.token").exists())
                    .andReturn().getResponse().getContentAsString();

            String token = JsonPath.read(body, "$.token");
            mockMvc().perform(get("/users/me")
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.phone").value(EXISTING_PHONE))
                    .andExpect(jsonPath("$.email").value(EXISTING_EMAIL));
        }

        @Test
        @DisplayName("Should authenticate user by email and password")
        void shouldAuthenticateUserByEmail() throws Exception {
            LoginRequest request = new LoginRequest("HAJIVANDTAHA@gmail.com", "1234321", false);

            mockMvc().perform(post(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.token").isString());
        }

        @TestWithLocale
        @DisplayName("Should return 401 when credentials are invalid")
        void shouldReturnUnauthorized_whenCredentialsAreInvalid(Language language) throws Exception {
            LoginRequest request = new LoginRequest("00000000000", "88888888888", false);

            mockMvc().perform(post(BASE_URL)
                            .locale(language.getLocale())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(request)))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.message").value(message("authentication.invalid", language.getLocale())));
        }

        @TestWithLocale
        @DisplayName("Should return 400 when login request validation fails")
        void shouldReturnBadRequest_whenRequestIsInvalid(Language language) throws Exception {
            LoginRequest request = new LoginRequest(null, null, false);

            mockMvc().perform(post(BASE_URL)
                            .locale(language.getLocale())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value(message("invalid.method.params", language.getLocale())))
                    .andExpect(jsonPath("$.fieldErrors.username[0]").value(message("username.required", language.getLocale())))
                    .andExpect(jsonPath("$.fieldErrors.password[0]").value(message("password.required", language.getLocale())));
        }

    }

    @Nested
    @DisplayName("POST " + BASE_URL + "/otp (SMS & Email)")
    class OtpLogin {

        @Test
        @DirtiesContext(methodMode = DirtiesContext.MethodMode.AFTER_METHOD)
        @DisplayName("Should send OTP by SMS, verify, enforce cooldown & single-use burn")
        void shouldLoginWithSmsOtp() throws Exception {
            var sendRequest = new OtpSendRequest(EXISTING_PHONE, LoginType.SMS);
            mockMvc().perform(post(BASE_URL + "/otp")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(sendRequest)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.channel").value("SMS"))
                    .andExpect(jsonPath("$.destination").value("36****08"))
                    .andExpect(jsonPath("$.expiresInSeconds").value(120));

            ArgumentCaptor<SendSmsEvent> smsCaptor = ArgumentCaptor.forClass(SendSmsEvent.class);
            verify(smsService, atLeastOnce()).send(smsCaptor.capture());
            String code = smsCaptor.getValue().params().getFirst();
            assertThat(code).matches("\\d{6}");

            // Cooldown should reject immediate resend
            mockMvc().perform(post(BASE_URL + "/otp")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(sendRequest)))
                    .andExpect(status().isUnprocessableContent());

            // Verify succeeds and returns JWT
            var verifyRequest = new OtpVerifyRequest(EXISTING_PHONE, code, LoginType.SMS, false);
            String verifyBody = mockMvc().perform(post(BASE_URL + "/otp/verify")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(verifyRequest)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.token").isString())
                    .andReturn().getResponse().getContentAsString();

            String token = JsonPath.read(verifyBody, "$.token");
            mockMvc().perform(get("/users/me")
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.phone").value(EXISTING_PHONE));

            // Single-use: replay must fail with 401
            mockMvc().perform(post(BASE_URL + "/otp/verify")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(verifyRequest)))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DirtiesContext(methodMode = DirtiesContext.MethodMode.AFTER_METHOD)
        @DisplayName("Should send OTP by Email, normalize email, and issue JWT")
        void shouldLoginWithEmailOtp() throws Exception {
            var sendRequest = new OtpSendRequest("HAJIVANDTAHA@gmail.com", LoginType.EMAIL);
            mockMvc().perform(post(BASE_URL + "/otp")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(sendRequest)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.channel").value("EMAIL"))
                    .andExpect(jsonPath("$.destination").value("h***@gmail.com"))
                    .andExpect(jsonPath("$.expiresInSeconds").value(120));

            ArgumentCaptor<SendEmailEvent> emailCaptor = ArgumentCaptor.forClass(SendEmailEvent.class);
            verify(emailService, atLeastOnce()).send(emailCaptor.capture());
            String code = emailCaptor.getValue().params().getFirst();
            assertThat(code).matches("\\d{6}");

            var verifyRequest = new OtpVerifyRequest(EXISTING_EMAIL, code, LoginType.EMAIL, true);
            String verifyBody = mockMvc().perform(post(BASE_URL + "/otp/verify")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(verifyRequest)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.token").isString())
                    .andReturn().getResponse().getContentAsString();

            String token = JsonPath.read(verifyBody, "$.token");
            mockMvc().perform(get("/users/me")
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.email").value(EXISTING_EMAIL));
        }

        @Test
        @DirtiesContext(methodMode = DirtiesContext.MethodMode.AFTER_METHOD)
        @DisplayName("Should lock out OTP after max failed verification attempts")
        void shouldRejectBruteForceAfterMaxAttempts() throws Exception {
            var sendRequest = new OtpSendRequest(EXISTING_EMAIL, LoginType.EMAIL);
            mockMvc().perform(post(BASE_URL + "/otp")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(sendRequest)))
                    .andExpect(status().isOk());

            ArgumentCaptor<SendEmailEvent> emailCaptor = ArgumentCaptor.forClass(SendEmailEvent.class);
            verify(emailService).send(emailCaptor.capture());
            String realCode = emailCaptor.getValue().params().getFirst();

            var wrong = new OtpVerifyRequest(EXISTING_EMAIL, "000000", LoginType.EMAIL, false);
            for (int i = 0; i < 5; i++) {
                mockMvc().perform(post(BASE_URL + "/otp/verify")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(jsonMapper().writeValueAsString(wrong)))
                        .andExpect(status().isUnauthorized());
            }

            // Real code must now also fail because entry was burned on lockout
            var realAttempt = new OtpVerifyRequest(EXISTING_EMAIL, realCode, LoginType.EMAIL, false);
            mockMvc().perform(post(BASE_URL + "/otp/verify")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(realAttempt)))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DirtiesContext(methodMode = DirtiesContext.MethodMode.AFTER_METHOD)
        @DisplayName("Should not send email or leak account existence for unknown email")
        void shouldNotLeakAccountExistence_whenEmailUnknown() throws Exception {
            var sendRequest = new OtpSendRequest("unknown@example.com", LoginType.EMAIL);
            mockMvc().perform(post(BASE_URL + "/otp")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(sendRequest)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.destination").value("u***@example.com"));

            verify(emailService, never()).send(any());
        }

        @Test
        @DisplayName("Should return 422 for unsupported channel or malformed email")
        void shouldRejectUnsupportedChannelOrMalformedEmail() throws Exception {
            var passwordChannel = new OtpSendRequest(EXISTING_PHONE, LoginType.PASSWORD);
            mockMvc().perform(post(BASE_URL + "/otp")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(passwordChannel)))
                    .andExpect(status().isUnprocessableContent());

            var badEmail = new OtpSendRequest("not-an-email", LoginType.EMAIL);
            mockMvc().perform(post(BASE_URL + "/otp")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(badEmail)))
                    .andExpect(status().isUnprocessableContent());
        }

    }

    @Nested
    @DisplayName("POST " + BASE_URL + "/validate")
    class ValidateToken {

        @Test
        @DisplayName("Should validate a valid JWT")
        void shouldValidateToken() throws Exception {
            LoginRequest request = new LoginRequest(EXISTING_PHONE, "1234321", false);
            String loginBody = mockMvc().perform(post(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andReturn().getResponse().getContentAsString();
            String token = JsonPath.read(loginBody, "$.token");

            mockMvc().perform(post(BASE_URL + "/validate")
                            .contentType(MediaType.APPLICATION_JSON)
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk());
        }

        @TestWithLocale
        @DisplayName("Should return 401 when JWT is invalid")
        void shouldReturnUnauthorized_whenTokenIsInvalid(Language language) throws Exception {
            mockMvc().perform(post(BASE_URL + "/validate")
                            .locale(language.getLocale())
                            .contentType(MediaType.APPLICATION_JSON)
                            .header("Authorization", "Bearer invalid-token"))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.error").value("AUTHENTICATION_FAILED"))
                    .andExpect(jsonPath("$.message").value(message("authentication.invalid", language.getLocale())));
        }

    }

    @Nested
    @DisplayName("POST " + BASE_URL + "/register & /password/reset")
    class RegistrationAndPasswordReset {

        @Test
        @DirtiesContext(methodMode = DirtiesContext.MethodMode.AFTER_METHOD)
        @DisplayName("Should register new customer, return JWT usable on /users/me, and reject duplicate phone")
        void shouldRegisterCustomer() throws Exception {
            var req = new RegisterRequest(
                    "Sara",
                    "Mohammadi",
                    "09123456789",
                    "sara.mohammadi@example.com",
                    "StrongPass123",
                    GenderType.FEMALE,
                    false
            );

            String body = mockMvc().perform(post(BASE_URL + "/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(req)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.token").isString())
                    .andReturn().getResponse().getContentAsString();

            String token = JsonPath.read(body, "$.token");
            mockMvc().perform(get("/users/me")
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.phone").value("09123456789"))
                    .andExpect(jsonPath("$.email").value("sara.mohammadi@example.com"));

            mockMvc().perform(post(BASE_URL + "/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(req)))
                    .andExpect(status().isUnprocessableContent());
        }

        @Test
        @DirtiesContext(methodMode = DirtiesContext.MethodMode.AFTER_METHOD)
        @DisplayName("Should reset password via Email OTP, evict auth cache, and accept new password")
        void shouldResetPasswordViaEmailOtp() throws Exception {
            // Populate auth cache with current password first
            mockMvc().perform(post(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(new LoginRequest(EXISTING_EMAIL, "1234321", false))))
                    .andExpect(status().isOk());

            mockMvc().perform(post(BASE_URL + "/otp")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(new OtpSendRequest(EXISTING_EMAIL, LoginType.EMAIL))))
                    .andExpect(status().isOk());

            ArgumentCaptor<SendEmailEvent> captor = ArgumentCaptor.forClass(SendEmailEvent.class);
            verify(emailService).send(captor.capture());
            String code = captor.getValue().params().getFirst();

            var resetReq = new PasswordResetRequest(EXISTING_EMAIL, code, LoginType.EMAIL, "NewPass12345");
            mockMvc().perform(post(BASE_URL + "/password/reset")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(resetReq)))
                    .andExpect(status().isNoContent());

            mockMvc().perform(post(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(new LoginRequest(EXISTING_EMAIL, "1234321", false))))
                    .andExpect(status().isUnauthorized());

            mockMvc().perform(post(BASE_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(jsonMapper().writeValueAsString(new LoginRequest(EXISTING_EMAIL, "NewPass12345", false))))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.token").isString());
        }

    }

}
