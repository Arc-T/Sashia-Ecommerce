package com.sashia.ecommerce.identity.authentication;

import com.sashia.ecommerce.identity.authentication.dto.*;

/**
 * Application service for password authentication, customer registration, password reset, and OTP login.
 */
public interface AuthenticationService {

    /**
     * Authenticate a user with phone/email identifier and password, returning a signed JWT.
     */
    AuthenticationResponse authenticate(LoginRequest request);

    /**
     * Register a new customer account and issue an authenticated JWT.
     */
    AuthenticationResponse register(RegisterRequest request);

    /**
     * Verify a one-time code and update the user's password.
     */
    void resetPassword(PasswordResetRequest request);

    /**
     * Issue a one-time verification code via SMS or email with resend cooldown and anti-enumeration handling.
     */
    OtpSendResponse sendOtp(OtpSendRequest request);

    /**
     * Verify a one-time code for SMS or email login and issue a signed JWT.
     */
    AuthenticationResponse verifyOtp(OtpVerifyRequest request);

}
