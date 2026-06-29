package com.ayush.expensetracker.auth;

import com.ayush.expensetracker.auth.dto.AuthResponse;
import com.ayush.expensetracker.auth.dto.ChangePasswordRequest;
import com.ayush.expensetracker.auth.dto.ForgotPasswordRequest;
import com.ayush.expensetracker.auth.dto.ForgotPasswordResponse;
import com.ayush.expensetracker.auth.dto.LoginRequest;
import com.ayush.expensetracker.auth.dto.RefreshTokenRequest;
import com.ayush.expensetracker.auth.dto.RegisterRequest;
import com.ayush.expensetracker.auth.dto.RegistrationResponse;
import com.ayush.expensetracker.auth.dto.ResetPasswordRequest;
import com.ayush.expensetracker.auth.dto.TokenRequest;
import com.ayush.expensetracker.auth.dto.UpdateProfileRequest;
import com.ayush.expensetracker.auth.dto.UserResponse;
import com.ayush.expensetracker.auth.service.AuthService;
import com.ayush.expensetracker.common.response.ApiResponse;
import com.ayush.expensetracker.common.security.SecurityUtils;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<RegistrationResponse>> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Registration successful. Verify email before login.", authService.register(request)));
    }

    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.ok("Login successful", authService.login(request));
    }

    @PostMapping("/refresh")
    public ApiResponse<AuthResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return ApiResponse.ok("Token refreshed", authService.refresh(request));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@Valid @RequestBody RefreshTokenRequest request) {
        authService.logout(request);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/verify-email")
    public ApiResponse<UserResponse> verifyEmail(@Valid @RequestBody TokenRequest request) {
        return ApiResponse.ok("Email verified", authService.verifyEmail(request.token()));
    }

    @PostMapping("/forgot-password")
    public ApiResponse<ForgotPasswordResponse> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        return ApiResponse.ok("Password reset token generated if the email exists", authService.forgotPassword(request));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Void> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/change-password")
    public ResponseEntity<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        authService.changePassword(SecurityUtils.currentUserId(), request);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/profile")
    public ApiResponse<UserResponse> updateProfile(@Valid @RequestBody UpdateProfileRequest request) {
        return ApiResponse.ok("Profile updated", authService.updateProfile(SecurityUtils.currentUserId(), request));
    }

    @GetMapping("/me")
    public ApiResponse<UserResponse> me() {
        return ApiResponse.ok("Current user", authService.me(SecurityUtils.currentUserId()));
    }
}
