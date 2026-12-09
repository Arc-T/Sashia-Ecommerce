package com.sashia.ecommerce.notification.email.internal;

import com.sashia.ecommerce.notification.email.EmailService;
import com.sashia.ecommerce.notification.email.dto.EmailDirectRequest;
import com.sashia.ecommerce.notification.email.dto.EmailResponse;
import com.sashia.ecommerce.notification.email.dto.EmailSearchRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/emails")
class EmailController {

    private final EmailService emailService;

    @PostMapping("/send")
    @PreAuthorize("hasAuthority('SEND_EMAIL')")
    ResponseEntity<EmailResponse> send(@RequestBody @Valid EmailDirectRequest request) {
        return ResponseEntity.ok(emailService.sendDirect(request));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('READ_ALL_NOTIFICATION')")
    ResponseEntity<EmailResponse> read(@PathVariable Long id) {
        return ResponseEntity.of(emailService.read(id));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('READ_ALL_NOTIFICATION')")
    ResponseEntity<Page<EmailResponse>> readAll(Pageable pageable, EmailSearchRequest search) {
        return ResponseEntity.ok(emailService.readAll(pageable, search));
    }

}
