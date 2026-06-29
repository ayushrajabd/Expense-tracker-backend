package com.ayush.expensetracker.auth.dto;

public record RegistrationResponse(
        UserResponse user,
        String emailVerificationToken
) {
}
