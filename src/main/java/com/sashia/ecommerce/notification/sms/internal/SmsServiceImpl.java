package com.sashia.ecommerce.notification.sms.internal;

import com.sashia.ecommerce.notification.sms.Sms;
import com.sashia.ecommerce.notification.sms.SmsProperties;
import com.sashia.ecommerce.notification.sms.SmsService;
import com.sashia.ecommerce.notification.sms.dto.SendSmsEvent;
import com.sashia.ecommerce.notification.sms.dto.SmsDirectRequest;
import com.sashia.ecommerce.notification.sms.dto.SmsResponse;
import com.sashia.ecommerce.notification.sms.dto.SmsSearchRequest;
import com.sashia.ecommerce.notification.sms.gateway.SmsGateway;
import com.sashia.ecommerce.notification.sms.gateway.SmsGatewayRegistry;
import com.sashia.ecommerce.notification.sms.gateway.SmsGatewayType;
import com.sashia.ecommerce.notification.sms.gateway.dto.SmsSendRequest;
import com.sashia.ecommerce.notification.sms.gateway.dto.SmsSendResult;
import com.sashia.ecommerce.notification.sms.status.SmsStatus;
import com.sashia.ecommerce.notification.sms.status.SmsStatusCode;
import com.sashia.ecommerce.notification.sms.template.SmsTemplate;
import com.sashia.shared.exception.InvalidResourceException;
import com.sashia.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@EnableConfigurationProperties(SmsProperties.class)
@Transactional(readOnly = true)
public class SmsServiceImpl implements SmsService {

    private final SmsRepository smsRepository;
    private final SmsStatusRepository statusRepository;
    private final SmsTemplateRepository templateRepository;
    private final SmsGatewayRegistry gatewayRegistry;
    private final SmsProperties properties;

    @Override
    @Transactional
    public void send(SendSmsEvent event) {
        if (!StringUtils.hasText(event.phone()))
            throw new InvalidResourceException("sms.phone.required");

        SmsTemplate template = templateRepository.findByName(event.templateName())
                .orElseThrow(() -> new ResourceNotFoundException("sms.template.not.found"));

        String text = formatMessage(template.getMessage(), event.params());
        SmsGatewayType provider = event.provider() != null ? event.provider() : properties.defaultProvider();
        SmsGateway gateway = gatewayRegistry.get(provider);

        SmsSendResult result;
        try {
            result = gateway.send(new SmsSendRequest(event.phone(), text));
        } catch (Exception e) {
            result = SmsSendResult.failure(null, e.getMessage());
        }

        SmsStatusCode statusCode = result.successful() ? SmsStatusCode.SENT : SmsStatusCode.FAILED;
        SmsStatus status = statusRepository.findByCode(statusCode)
                .orElseThrow(() -> new ResourceNotFoundException("sms.status.not.found"));

        Sms sms = new Sms();
        sms.setPhone(event.phone());
        sms.setProvider(provider);
        sms.setText(text);
        sms.setTemplate(template);
        sms.setStatus(status);
        sms.setResponse(result.messageId() != null ? result.messageId() : result.rawResponse());
        sms.setDescription(result.errorMessage());

        smsRepository.save(sms);
    }

    @Override
    @Transactional
    public SmsResponse sendDirect(SmsDirectRequest request) {
        if (!StringUtils.hasText(request.phone()))
            throw new InvalidResourceException("sms.phone.required");

        SmsTemplate template = null;
        String text;

        if (StringUtils.hasText(request.templateName())) {
            template = templateRepository.findByName(request.templateName())
                    .orElseThrow(() -> new ResourceNotFoundException("sms.template.not.found"));
            text = formatMessage(template.getMessage(), request.params());
        } else if (StringUtils.hasText(request.text())) {
            text = request.text();
        } else {
            throw new InvalidResourceException("sms.content.required");
        }

        SmsGatewayType provider = request.provider() != null ? request.provider() : properties.defaultProvider();
        SmsGateway gateway = gatewayRegistry.get(provider);

        SmsSendResult result;
        try {
            result = gateway.send(new SmsSendRequest(request.phone(), text));
        } catch (Exception e) {
            result = SmsSendResult.failure(null, e.getMessage());
        }

        SmsStatusCode statusCode = result.successful() ? SmsStatusCode.SENT : SmsStatusCode.FAILED;
        SmsStatus status = statusRepository.findByCode(statusCode)
                .orElseThrow(() -> new ResourceNotFoundException("sms.status.not.found"));

        Sms sms = new Sms();
        sms.setPhone(request.phone());
        sms.setProvider(provider);
        sms.setText(text);
        sms.setTemplate(template);
        sms.setStatus(status);
        sms.setResponse(result.messageId() != null ? result.messageId() : result.rawResponse());
        sms.setDescription(result.errorMessage());

        return SmsMapper.toDTO(smsRepository.save(sms));
    }

    @Override
    public Optional<SmsResponse> read(Long id) {
        return smsRepository.findById(id).map(SmsMapper::toDTO);
    }

    @Override
    public Page<SmsResponse> readAll(Pageable pageable, SmsSearchRequest search) {
        return smsRepository.findAll(SmsSpecification.bySearch(search), pageable).map(SmsMapper::toDTO);
    }

    private String formatMessage(String templateMessage, List<String> params) {
        if (params == null || params.isEmpty() || templateMessage == null)
            return templateMessage;

        String formatted = templateMessage;
        for (int i = 0; i < params.size(); i++) {
            String value = params.get(i) != null ? params.get(i) : "";
            formatted = formatted.replace("{" + i + "}", value);
        }
        return formatted;
    }

}
