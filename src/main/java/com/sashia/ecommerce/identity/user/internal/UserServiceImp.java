package com.sashia.ecommerce.identity.user.internal;

import com.sashia.ecommerce.identity.authentication.UserGroup;
import com.sashia.ecommerce.identity.user.User;
import com.sashia.ecommerce.identity.user.UserRepository;
import com.sashia.ecommerce.identity.user.UserService;
import com.sashia.ecommerce.identity.user.dto.GenderType;
import com.sashia.ecommerce.identity.user.dto.UserDTO;
import com.sashia.ecommerce.identity.user.dto.UserUpdatedEvent;
import com.sashia.ecommerce.identity.user.vip.VipGroup;
import com.sashia.ecommerce.identity.user.vip.VipGroupRepository;
import com.sashia.shared.exception.BusinessRuleException;
import com.sashia.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Locale;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class UserServiceImp implements UserService {

    private static final String DEFAULT_VIP_GROUP = "NORMAL";

    private final UserRepository userRepository;
    private final VipGroupRepository vipGroupRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public Optional<UserDTO> read(Long id) {
        return userRepository.findById(id).map(UserMapper::toDTO);
    }

    @Override
    public Optional<UserDTO> readProfile(Long id) {
        return read(id);
    }

    @Override
    @Transactional
    public User registerCustomer(
            String firstName,
            String lastName,
            String phone,
            @Nullable String email,
            String encodedPassword,
            GenderType gender,
            UserGroup customerGroup
    ) {
        String normalizedPhone = phone.trim();
        if (userRepository.existsByPhone(normalizedPhone)) {
            throw new BusinessRuleException("user.phone.already.exists");
        }

        String normalizedEmail = StringUtils.hasText(email) ? email.trim().toLowerCase(Locale.ROOT) : null;
        if (normalizedEmail != null && userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new BusinessRuleException("user.email.already.exists");
        }

        VipGroup defaultVip = vipGroupRepository.findByName(DEFAULT_VIP_GROUP)
                .orElseThrow(() -> new ResourceNotFoundException("user.vip.group.not.found"));

        User user = new User();
        user.setFirstName(firstName.trim());
        user.setLastName(lastName.trim());
        user.setPhone(normalizedPhone);
        user.setEmail(normalizedEmail);
        user.setPassword(encodedPassword);
        user.setGender(gender);
        user.setUserGroup(customerGroup);
        user.setVipGroup(defaultVip);

        return userRepository.save(user);
    }

    @Override
    @Transactional
    public void updatePasswordByIdentifier(String identifier, String encodedPassword) {
        User user = userRepository.findByIdentifierWithAuthorities(identifier.trim())
                .orElseThrow(() -> new ResourceNotFoundException("user.not.found"));
        user.setPassword(encodedPassword);
        userRepository.save(user);
        eventPublisher.publishEvent(new UserUpdatedEvent(user.getPhone(), user.getEmail(), null, null));
    }

    @Override
    public Long create(UserDTO user) {
        throw new UnsupportedOperationException("Use POST /authentication/register");
    }

    @Override
    @Transactional
    public void update(Long id, UserDTO dto) {
        User existing = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("user.not.found"));

        String previousPhone = existing.getPhone();
        String previousEmail = existing.getEmail();

        if (StringUtils.hasText(dto.email())) {
            String normalizedEmail = dto.email().trim().toLowerCase(Locale.ROOT);
            if (userRepository.existsByEmailIgnoreCaseAndIdNot(normalizedEmail, id)) {
                throw new BusinessRuleException("user.email.already.exists");
            }
            existing.setEmail(normalizedEmail);
        }
        if (StringUtils.hasText(dto.phone())) {
            String normalizedPhone = dto.phone().trim();
            if (userRepository.existsByPhoneAndIdNot(normalizedPhone, id)) {
                throw new BusinessRuleException("user.phone.already.exists");
            }
            existing.setPhone(normalizedPhone);
        }
        if (dto.gender() != null) {
            existing.setGender(GenderType.valueOf(dto.gender()));
        }
        if (dto.description() != null) {
            existing.setDescription(dto.description());
        }

        User saved = userRepository.save(existing);
        eventPublisher.publishEvent(new UserUpdatedEvent(saved.getPhone(), saved.getEmail(), previousPhone, previousEmail));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        User existing = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("user.not.found"));
        userRepository.delete(existing);
        eventPublisher.publishEvent(new UserUpdatedEvent(existing.getPhone(), existing.getEmail(), null, null));
    }

    @Override
    public Optional<User> findEntityById(Long id) {
        return userRepository.findById(id);
    }

    @Override
    public User getReference(Long id) {
        return userRepository.getReferenceById(id);
    }

    @Override
    public Optional<User> findByPhoneWithAuthorities(String phone) {
        return userRepository.findByPhoneWithAuthorities(phone);
    }

    @Override
    public Optional<User> findByEmailWithAuthorities(String email) {
        return userRepository.findByEmailWithAuthorities(email);
    }

    @Override
    public Optional<User> findByIdentifierWithAuthorities(String identifier) {
        return userRepository.findByIdentifierWithAuthorities(identifier);
    }

    @Override
    public boolean existsByPhone(String phone) {
        return userRepository.existsByPhone(phone);
    }

    @Override
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmailIgnoreCase(email);
    }

}
