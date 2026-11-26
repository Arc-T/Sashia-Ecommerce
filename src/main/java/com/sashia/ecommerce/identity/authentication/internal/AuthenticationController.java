package com.sashia.ecommerce.identity.authentication.internal;

import com.sashia.ecommerce.identity.authentication.AuthenticationService;
import com.sashia.ecommerce.identity.authentication.dto.*;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/authentication")
class AuthenticationController {

    private final AuthenticationService authenticationService;

    @PostMapping
    ResponseEntity<AuthenticationResponse> login(@RequestBody @Valid LoginRequest credentials) {
        return ResponseEntity.ok(authenticationService.authenticate(credentials));
    }

    @PostMapping("/otp")
    ResponseEntity<OtpSendResponse> sendOtp(@RequestBody @Valid OtpSendRequest request) {
        return ResponseEntity.ok(authenticationService.sendOtp(request));
    }

    @PostMapping("/otp/verify")
    ResponseEntity<AuthenticationResponse> verifyOtp(@RequestBody @Valid OtpVerifyRequest request) {
        return ResponseEntity.ok(authenticationService.verifyOtp(request));
    }

    @PostMapping("/logout")
    @PreAuthorize("hasRole('SHOP_OWNER')")
    ResponseEntity<Void> logout(HttpServletResponse response) {
        Cookie refreshCookie = new Cookie("token", null);
        refreshCookie.setHttpOnly(true);
        refreshCookie.setSecure(true);
        refreshCookie.setPath("/");
        refreshCookie.setMaxAge(0);
        refreshCookie.setAttribute("SameSite", "Strict");
        response.addCookie(refreshCookie);

        return ResponseEntity.ok().build();
    }

    @PostMapping("/validate")
    @PreAuthorize("hasRole('SHOP_OWNER')")
    ResponseEntity<Boolean> validate() {
        return ResponseEntity.ok(true);
    }

}
