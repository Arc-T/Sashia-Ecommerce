package com.sashia.ecommerce.identity.user.internal;

import com.sashia.ecommerce.identity.user.User;
import com.sashia.ecommerce.identity.user.dto.UserDTO;

final class UserMapper {

    private UserMapper() {
    }

    static UserDTO toDTO(User user) {
        return new UserDTO(
                user.getId(),
                user.getEmail(),
                user.getPhone(),
                user.getUserGroup() != null ? user.getUserGroup().getId() : null,
                user.getGender() != null ? user.getGender().name() : null,
                user.getDescription(),
                user.getCreatedAt()
        );
    }

}
