package com.sashia.ecommerce.identity.user.internal;

import com.sashia.ecommerce.identity.user.User;
import com.sashia.ecommerce.identity.user.UserRepository;
import com.sashia.ecommerce.identity.user.UserService;
import com.sashia.ecommerce.identity.user.dto.GenderType;
import com.sashia.ecommerce.identity.user.dto.UserDTO;
import com.sashia.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
class UserServiceImp implements UserService {

    private final UserRepository userRepository;

    @Override
    public Optional<UserDTO> read(Long id) {
        return userRepository.findById(id).map(UserMapper::toDTO);
    }

    @Override
    public Optional<UserDTO> readProfile(Long id) {
        return read(id);
    }

    @Override
    public Long create(UserDTO user) {
        throw new UnsupportedOperationException("Use registration endpoints or dedicated creation flow");
    }

    @Override
    @Transactional
    public void update(Long id, UserDTO dto) {
        User existing = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("user.not.found"));
        if (dto.email() != null) {
            existing.setEmail(dto.email().trim());
        }
        if (dto.phone() != null) {
            existing.setPhone(dto.phone().trim());
        }
        if (dto.gender() != null) {
            existing.setGender(GenderType.valueOf(dto.gender()));
        }
        if (dto.description() != null) {
            existing.setDescription(dto.description());
        }
        userRepository.save(existing);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("user.not.found");
        }
        userRepository.deleteById(id);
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
