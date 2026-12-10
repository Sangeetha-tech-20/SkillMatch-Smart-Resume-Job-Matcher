package com.skillmatch.dto.auth;

import com.skillmatch.entity.User;

public record UserResponse(
        Long id,
        String fullName,
        String email,
        String phone,
        String headline,
        String preferredTheme
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getHeadline(),
                user.getPreferredTheme()
        );
    }
}
