package com.sashia.ecommerce.notification.sms.internal;

import com.sashia.ecommerce.notification.sms.SmsService;
import com.sashia.ecommerce.notification.sms.dto.SmsDirectRequest;
import com.sashia.ecommerce.notification.sms.dto.SmsResponse;
import com.sashia.ecommerce.notification.sms.dto.SmsSearchRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/sms")
class SmsController {

    private final SmsService smsService;

    @PostMapping("/send")
    @PreAuthorize("hasAuthority('SEND_SMS')")
    ResponseEntity<SmsResponse> send(@RequestBody @Valid SmsDirectRequest request) {
        return ResponseEntity.ok(smsService.sendDirect(request));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('READ_ALL_NOTIFICATION')")
    ResponseEntity<SmsResponse> read(@PathVariable Long id) {
        return ResponseEntity.of(smsService.read(id));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('READ_ALL_NOTIFICATION')")
    ResponseEntity<Page<SmsResponse>> readAll(Pageable pageable, SmsSearchRequest search) {
        return ResponseEntity.ok(smsService.readAll(pageable, search));
    }

}
