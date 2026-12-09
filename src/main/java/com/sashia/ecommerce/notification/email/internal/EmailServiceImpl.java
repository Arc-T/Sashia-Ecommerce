package com.sashia.ecommerce.notification.email.internal;

import com.sashia.ecommerce.notification.email.Email;
import com.sashia.ecommerce.notification.email.EmailProperties;
import com.sashia.ecommerce.notification.email.EmailService;
import com.sashia.ecommerce.notification.email.dto.EmailDirectRequest;
import com.sashia.ecommerce.notification.email.dto.EmailResponse;
import com.sashia.ecommerce.notification.email.dto.EmailSearchRequest;
import com.sashia.ecommerce.notification.email.dto.SendEmailEvent;
import com.sashia.ecommerce.notification.email.gateway.EmailGateway;
import com.sashia.ecommerce.notification.email.gateway.EmailGatewayRegistry;
import com.sashia.ecommerce.notification.email.gateway.EmailGatewayType;
import com.sashia.ecommerce.notification.email.gateway.dto.EmailSendRequest;
import com.sashia.ecommerce.notification.email.gateway.dto.EmailSendResult;
import com.sashia.ecommerce.notification.email.status.EmailStatus;
import com.sashia.ecommerce.notification.email.status.EmailStatusCode;
import com.sashia.ecommerce.notification.email.template.EmailTemplate;
import com.sashia.ecommerce.notification.email.template.EmailTemplateService;
import com.sashia.shared.exception.InvalidResourceException;
import com.sashia.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.util.HtmlUtils;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class EmailServiceImpl implements EmailService {

    private static final int MAX_LOG_TEXT_LENGTH = 500;

    private final EmailProperties properties;
    private final EmailRepository emailRepository;
    private final EmailGatewayRegistry gatewayRegistry;
    private final EmailStatusRepository statusRepository;
    private final EmailTemplateService emailTemplateService;

    @Override
    @Transactional
    public void send(SendEmailEvent event) {
        dispatchAndPersist(
                event.to(),
                event.templateName(),
                event.params(),
                event.subject(),
                event.body(),
                event.html(),
                event.provider()
        );
    }

    @Override
    @Transactional
    public EmailResponse sendDirect(EmailDirectRequest request) {
        return dispatchAndPersist(
                request.to(),
                request.templateName(),
                request.params(),
                request.subject(),
                request.body(),
                request.html(),
                request.provider()
        );
    }

    @Override
    public Optional<EmailResponse> read(Long id) {
        return emailRepository.findByIdWithDetails(id).map(EmailMapper::toDTO);
    }

    @Override
    public Page<EmailResponse> readAll(Pageable pageable, EmailSearchRequest search) {
        return emailRepository.findAll(EmailSpecification.bySearch(search), pageable)
                .map(EmailMapper::toDTO);
    }

    private EmailResponse dispatchAndPersist(
            String recipient,
            @Nullable String templateName,
            @Nullable List<String> params,
            @Nullable String rawSubject,
            @Nullable String rawBody,
            @Nullable String rawHtml,
            @Nullable EmailGatewayType requestedProvider
    ) {
        if (!StringUtils.hasText(recipient)) {
            throw new InvalidResourceException("email.address.required");
        }

        EmailTemplate template = null;
        String subject;
        String body;
        String html;

        if (StringUtils.hasText(templateName)) {
            template = emailTemplateService.findEntityByName(templateName)
                    .orElseThrow(() -> new ResourceNotFoundException("email.template.not.found"));
            subject = formatTemplate(template.getSubject(), params, false);
            body = formatTemplate(template.getBody(), params, false);
            html = formatTemplate(template.getHtml(), params, true);
        } else {
            if (!StringUtils.hasText(rawSubject)) {
                throw new InvalidResourceException("email.subject.required");
            }
            if (!StringUtils.hasText(rawBody) && !StringUtils.hasText(rawHtml)) {
                throw new InvalidResourceException("email.content.required");
            }
            subject = rawSubject;
            body = rawBody;
            html = rawHtml;
        }

        EmailGatewayType provider = requestedProvider != null ? requestedProvider : properties.defaultProvider();
        EmailGateway gateway = gatewayRegistry.get(provider);

        EmailSendResult result;
        try {
            result = gateway.send(new EmailSendRequest(properties.from(), recipient, subject, body, html));
        } catch (Exception e) {
            result = EmailSendResult.failure(e.getMessage());
        }

        EmailStatusCode statusCode = result.successful() ? EmailStatusCode.SENT : EmailStatusCode.FAILED;
        EmailStatus status = statusRepository.findByCode(statusCode)
                .orElseThrow(() -> new ResourceNotFoundException("email.status.not.found"));

        Email email = new Email();
        email.setRecipient(recipient);
        email.setProvider(provider);
        email.setSubject(subject);
        email.setBody(body);
        email.setHtml(html);
        email.setTemplate(template);
        email.setStatus(status);
        email.setResponse(truncate(result.messageId(), MAX_LOG_TEXT_LENGTH));
        email.setDescription(truncate(result.errorMessage(), MAX_LOG_TEXT_LENGTH));

        return EmailMapper.toDTO(emailRepository.save(email));
    }

    private static @Nullable String formatTemplate(
            @Nullable String pattern,
            @Nullable List<String> params,
            boolean escapeHtml
    ) {
        if (pattern == null || params == null || params.isEmpty()) {
            return pattern;
        }

        String formatted = pattern;
        for (int i = 0; i < params.size(); i++) {
            String raw = params.get(i) != null ? params.get(i) : "";
            String value = escapeHtml ? HtmlUtils.htmlEscape(raw) : raw;
            formatted = formatted.replace("{" + i + "}", value);
        }
        return formatted;
    }

    private static @Nullable String truncate(@Nullable String value, int maxLength) {
        if (value == null || value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength);
    }

}
