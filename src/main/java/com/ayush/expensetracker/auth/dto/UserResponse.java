package com.ayush.expensetracker.auth.dto;

import com.ayush.expensetracker.auth.domain.Role;
import com.ayush.expensetracker.auth.domain.User;
import java.util.UUID;

public record UserResponse(
        UUID id,
        String name,
        String email,
        Role role,
        boolean emailVerified
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.isEmailVerified()
        );
    }
}
