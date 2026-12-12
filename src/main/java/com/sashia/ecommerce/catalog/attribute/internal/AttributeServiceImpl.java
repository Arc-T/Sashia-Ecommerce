package com.sashia.ecommerce.catalog.attribute.internal;

import com.sashia.ecommerce.catalog.attribute.Attribute;
import com.sashia.ecommerce.catalog.attribute.AttributeService;
import com.sashia.ecommerce.catalog.attribute.dto.AttributeCreateRequest;
import com.sashia.ecommerce.catalog.attribute.dto.AttributeResponse;
import com.sashia.ecommerce.catalog.attribute.dto.AttributeSearchRequest;
import com.sashia.ecommerce.catalog.attribute.dto.AttributeUpdateRequest;
import com.sashia.ecommerce.catalog.attribute.dto.AttributeValueRequest;
import com.sashia.ecommerce.catalog.category.Category;
import com.sashia.ecommerce.catalog.category.CategoryRepository;
import com.sashia.shared.exception.BusinessRuleException;
import com.sashia.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class AttributeServiceImpl implements AttributeService {

    private final CategoryRepository categoryRepository;
    private final AttributeRepository attributeRepository;

    @Override
    @Transactional
    public Long create(AttributeCreateRequest request) {
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("category.not.found"));

        Attribute attribute = AttributeMapper.toEntity(request, category);
        boolean requiresValues = Boolean.TRUE.equals(request.isFilterable()) || Boolean.TRUE.equals(request.isRequired());
        syncAttributeValues(attribute, requiresValues, request.values());

        return attributeRepository.save(attribute).getId();
    }

    @Override
    public Optional<AttributeResponse> read(Long id) {
        return attributeRepository.findByIdWithFullDetails(id).map(AttributeMapper::toDTO);
    }

    @Override
    public Page<AttributeResponse> readAll(Pageable pageable, AttributeSearchRequest search) {
        return attributeRepository.findAll(AttributeSpecification.hasName(search.name()), pageable).map(AttributeMapper::toDTO);
    }

    @Override
    public List<Attribute> findAllByCategoryIdWithValues(Long categoryId) {
        return attributeRepository.findAllByCategoryIdWithValues(categoryId);
    }

    @Override
    @Transactional
    public void update(Long id, AttributeUpdateRequest request) {
        Attribute attribute = attributeRepository.findByIdWithFullDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("attribute.not.found"));

        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("category.not.found"));

        boolean requiresValues = Boolean.TRUE.equals(request.isFilterable()) || Boolean.TRUE.equals(request.isRequired());
        syncAttributeValues(attribute, requiresValues, request.values());
        AttributeMapper.update(attribute, request, category);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!attributeRepository.existsById(id))
            throw new ResourceNotFoundException("attribute.not.found");
        attributeRepository.deleteById(id);
    }

    /* ********************************** HELPERS ************************************* */

    /**
     * Reconciles attribute values in-place so Hibernate never inserts a duplicate before
     * flushing orphan removals against {@code uk_attribute_values_attribute_attribute_value}.
     */
    private void syncAttributeValues(Attribute attribute, boolean isFilterable, List<AttributeValueRequest> rawValues) {
        if (!isFilterable) {
            attribute.clearAttributeValues();
            return;
        }

        if (CollectionUtils.isEmpty(rawValues))
            throw new BusinessRuleException("attribute.values.not.empty");

        Set<String> desiredValues = rawValues.stream()
                .map(AttributeValueRequest::value)
                .filter(StringUtils::hasText)
                .map(String::trim)
                .collect(Collectors.toCollection(LinkedHashSet::new));

        if (desiredValues.isEmpty())
            throw new BusinessRuleException("attribute.values.not.empty");

        attribute.getAttributeValues().removeIf(existing -> !desiredValues.contains(existing.getAttributeValue()));

        Set<String> keptValues = attribute.getAttributeValues().stream()
                .map(AttributeValue::getAttributeValue)
                .collect(Collectors.toSet());

        for (String value : desiredValues) {
            if (!keptValues.contains(value)) {
                attribute.addAttributeValue(AttributeValueMapper.toEntity(new AttributeValueRequest(value)));
            }
        }
    }

}
