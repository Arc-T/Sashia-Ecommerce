package com.sashia.ecommerce.notification.sms;

import com.sashia.ecommerce.notification.sms.dto.SendSmsEvent;
import com.sashia.ecommerce.notification.sms.dto.SmsDirectRequest;
import com.sashia.ecommerce.notification.sms.dto.SmsResponse;
import com.sashia.ecommerce.notification.sms.dto.SmsSearchRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

/**
 * Application service for sending templated or direct SMS messages and querying SMS history.
 */
public interface SmsService {

    /**
     * Dispatch a templated SMS event through the configured gateway provider and persist the log.
     */
    void send(SendSmsEvent event);

    /**
     * Send an SMS directly (by template name or raw message) and return the persisted log response.
     */
    SmsResponse sendDirect(SmsDirectRequest request);

    /**
     * Read an SMS log entry by its identifier.
     */
    Optional<SmsResponse> read(Long id);

    /**
     * Search SMS delivery logs with pagination.
     */
    Page<SmsResponse> readAll(Pageable pageable, SmsSearchRequest search);

}
