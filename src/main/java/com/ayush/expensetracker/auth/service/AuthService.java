package com.ayush.expensetracker.auth.service;

import com.ayush.expensetracker.auth.domain.EmailVerificationToken;
import com.ayush.expensetracker.auth.domain.PasswordResetToken;
import com.ayush.expensetracker.auth.domain.RefreshToken;
import com.ayush.expensetracker.auth.domain.User;
import com.ayush.expensetracker.auth.dto.AuthResponse;
import com.ayush.expensetracker.auth.dto.ChangePasswordRequest;
import com.ayush.expensetracker.auth.dto.ForgotPasswordRequest;
import com.ayush.expensetracker.auth.dto.ForgotPasswordResponse;
import com.ayush.expensetracker.auth.dto.LoginRequest;
import com.ayush.expensetracker.auth.dto.RefreshTokenRequest;
import com.ayush.expensetracker.auth.dto.RegisterRequest;
import com.ayush.expensetracker.auth.dto.RegistrationResponse;
import com.ayush.expensetracker.auth.dto.ResetPasswordRequest;
import com.ayush.expensetracker.auth.dto.UpdateProfileRequest;
import com.ayush.expensetracker.auth.dto.UserResponse;
import com.ayush.expensetracker.auth.repository.EmailVerificationTokenRepository;
import com.ayush.expensetracker.auth.repository.PasswordResetTokenRepository;
import com.ayush.expensetracker.auth.repository.RefreshTokenRepository;
import com.ayush.expensetracker.auth.repository.UserRepository;
import com.ayush.expensetracker.common.exception.ApiException;
import com.ayush.expensetracker.common.security.JwtService;
import com.ayush.expensetracker.common.security.UserPrincipal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final EmailVerificationTokenRepository emailVerificationTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final TokenGenerator tokenGenerator;
    private final long refreshTokenExpirationDays;

    public AuthService(
            UserRepository userRepository,
            RefreshTokenRepository refreshTokenRepository,
            EmailVerificationTokenRepository emailVerificationTokenRepository,
            PasswordResetTokenRepository passwordResetTokenRepository,
            AuthenticationManager authenticationManager,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            TokenGenerator tokenGenerator,
            @Value("${app.security.refresh-token-expiration-days}") long refreshTokenExpirationDays
    ) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.emailVerificationTokenRepository = emailVerificationTokenRepository;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.authenticationManager = authenticationManager;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.tokenGenerator = tokenGenerator;
        this.refreshTokenExpirationDays = refreshTokenExpirationDays;
    }

    @Transactional
    public RegistrationResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.email());
        if (userRepository.existsByEmail(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "Email is already registered");
        }

        User user = userRepository.save(new User(
                request.name().trim(),
                email,
                passwordEncoder.encode(request.password())
        ));
        String verificationToken = tokenGenerator.generateOpaqueToken();
        emailVerificationTokenRepository.save(new EmailVerificationToken(
                user,
                tokenGenerator.hash(verificationToken),
                Instant.now().plus(24, ChronoUnit.HOURS)
        ));

        return new RegistrationResponse(UserResponse.from(user), verificationToken);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        String email = normalizeEmail(request.email());
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, request.password()));
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
        return issueTokens(user);
    }

    @Transactional
    public AuthResponse refresh(RefreshTokenRequest request) {
        RefreshToken refreshToken = refreshTokenRepository.findByTokenHash(tokenGenerator.hash(request.refreshToken()))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid refresh token"));
        if (refreshToken.isRevoked() || refreshToken.getExpiresAt().isBefore(Instant.now())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Refresh token has expired or was revoked");
        }
        refreshToken.revoke();
        return issueTokens(refreshToken.getUser());
    }

    @Transactional
    public void logout(RefreshTokenRequest request) {
        refreshTokenRepository.findByTokenHash(tokenGenerator.hash(request.refreshToken()))
                .ifPresent(RefreshToken::revoke);
    }

    @Transactional
    public UserResponse verifyEmail(String rawToken) {
        EmailVerificationToken token = emailVerificationTokenRepository.findByTokenHash(tokenGenerator.hash(rawToken))
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Invalid verification token"));
        if (token.isConsumed() || token.getExpiresAt().isBefore(Instant.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Verification token has expired or was already used");
        }
        token.consume();
        token.getUser().verifyEmail();
        return UserResponse.from(token.getUser());
    }

    @Transactional
    public ForgotPasswordResponse forgotPassword(ForgotPasswordRequest request) {
        String resetToken = tokenGenerator.generateOpaqueToken();
        userRepository.findByEmail(normalizeEmail(request.email())).ifPresent(user ->
                passwordResetTokenRepository.save(new PasswordResetToken(
                        user,
                        tokenGenerator.hash(resetToken),
                        Instant.now().plus(30, ChronoUnit.MINUTES)
                ))
        );
        return new ForgotPasswordResponse(resetToken);
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        PasswordResetToken token = passwordResetTokenRepository.findByTokenHash(tokenGenerator.hash(request.token()))
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Invalid password reset token"));
        if (token.isConsumed() || token.getExpiresAt().isBefore(Instant.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Password reset token has expired or was already used");
        }
        token.consume();
        token.getUser().changePassword(passwordEncoder.encode(request.newPassword()));
        refreshTokenRepository.revokeAllByUser(token.getUser());
    }

    @Transactional
    public void changePassword(UUID userId, ChangePasswordRequest request) {
        User user = findUser(userId);
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Current password is incorrect");
        }
        user.changePassword(passwordEncoder.encode(request.newPassword()));
        refreshTokenRepository.revokeAllByUser(user);
    }

    @Transactional
    public UserResponse updateProfile(UUID userId, UpdateProfileRequest request) {
        User user = findUser(userId);
        user.updateProfile(request.name().trim());
        return UserResponse.from(user);
    }

    @Transactional(readOnly = true)
    public UserResponse me(UUID userId) {
        return UserResponse.from(findUser(userId));
    }

    private AuthResponse issueTokens(User user) {
        UserPrincipal principal = new UserPrincipal(user);
        String accessToken = jwtService.generateAccessToken(principal);
        String refreshToken = tokenGenerator.generateOpaqueToken();
        refreshTokenRepository.save(new RefreshToken(
                user,
                tokenGenerator.hash(refreshToken),
                Instant.now().plus(refreshTokenExpirationDays, ChronoUnit.DAYS)
        ));
        return new AuthResponse(accessToken, refreshToken, "Bearer", UserResponse.from(user));
    }

    private User findUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }
}
