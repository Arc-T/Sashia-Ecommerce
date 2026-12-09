package com.sashia.ecommerce.notification.email.template.internal;

import com.sashia.ecommerce.notification.email.template.EmailTemplateService;
import com.sashia.ecommerce.notification.email.template.dto.EmailTemplateCreateRequest;
import com.sashia.ecommerce.notification.email.template.dto.EmailTemplateResponse;
import com.sashia.ecommerce.notification.email.template.dto.EmailTemplateUpdateRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/emails/templates")
class EmailTemplateController {

    private final EmailTemplateService emailTemplateService;

    @GetMapping
    @PreAuthorize("hasAuthority('READ_ALL_NOTIFICATION')")
    ResponseEntity<Page<EmailTemplateResponse>> readAll(Pageable pageable) {
        return ResponseEntity.ok(emailTemplateService.readAll(pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('READ_ALL_NOTIFICATION')")
    ResponseEntity<EmailTemplateResponse> read(@PathVariable Long id) {
        return ResponseEntity.of(emailTemplateService.read(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('SEND_EMAIL')")
    ResponseEntity<Void> create(@RequestBody @Valid EmailTemplateCreateRequest request) {
        Long id = emailTemplateService.create(request);
        return ResponseEntity.created(URI.create("/emails/templates/" + id)).build();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('SEND_EMAIL')")
    ResponseEntity<Void> update(@PathVariable Long id, @RequestBody @Valid EmailTemplateUpdateRequest request) {
        emailTemplateService.update(id, request);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('SEND_EMAIL')")
    ResponseEntity<Void> delete(@PathVariable Long id) {
        emailTemplateService.delete(id);
        return ResponseEntity.noContent().build();
    }

}
