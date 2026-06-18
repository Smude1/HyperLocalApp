package com.hyperlocal.app.auth.data.repository;

import com.hyperlocal.app.auth.data.remote.dto.UserDto;
import com.hyperlocal.app.auth.domain.model.User;
import com.hyperlocal.app.auth.domain.model.UserRole;

final class UserMapper {

    private UserMapper() {
    }

    static User toDomain(UserDto dto) {
        return new User(
                dto.getId(),
                dto.getName(),
                dto.getEmail(),
                dto.getPhone(),
                UserRole.fromString(dto.getRole()),
                dto.getProfileImageUrl(),
                dto.getRating()
        );
    }
}
