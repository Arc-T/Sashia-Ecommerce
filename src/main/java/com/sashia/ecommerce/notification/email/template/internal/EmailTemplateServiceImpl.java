package com.sashia.ecommerce.notification.email.template.internal;

import com.sashia.ecommerce.notification.email.template.EmailTemplate;
import com.sashia.ecommerce.notification.email.template.EmailTemplateService;
import com.sashia.ecommerce.notification.email.template.dto.EmailTemplateCreateRequest;
import com.sashia.ecommerce.notification.email.template.dto.EmailTemplateResponse;
import com.sashia.ecommerce.notification.email.template.dto.EmailTemplateUpdateRequest;
import com.sashia.shared.exception.BusinessRuleException;
import com.sashia.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class EmailTemplateServiceImpl implements EmailTemplateService {

    private final EmailTemplateRepository templateRepository;

    @Override
    @Transactional
    public Long create(EmailTemplateCreateRequest request) {
        String normalizedName = request.name().trim();
        if (templateRepository.existsByName(normalizedName)) {
            throw new BusinessRuleException("email.template.already.exists");
        }
        return templateRepository.save(EmailTemplateMapper.toEntity(request)).getId();
    }

    @Override
    public Optional<EmailTemplateResponse> read(Long id) {
        return templateRepository.findById(id).map(EmailTemplateMapper::toDTO);
    }

    @Override
    public Page<EmailTemplateResponse> readAll(Pageable pageable) {
        return templateRepository.findAll(pageable).map(EmailTemplateMapper::toDTO);
    }

    @Override
    @Transactional
    public void update(Long id, EmailTemplateUpdateRequest request) {
        EmailTemplate template = templateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("email.template.not.found"));
        EmailTemplateMapper.updateEntity(template, request);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        EmailTemplate template = templateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("email.template.not.found"));
        templateRepository.delete(template);
    }

    @Override
    public Optional<EmailTemplate> findEntityByName(String name) {
        return templateRepository.findByName(name);
    }

}
