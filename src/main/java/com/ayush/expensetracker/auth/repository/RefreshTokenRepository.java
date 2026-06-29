package com.ayush.expensetracker.auth.repository;

import com.ayush.expensetracker.auth.domain.RefreshToken;
import com.ayush.expensetracker.auth.domain.User;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {

    Optional<RefreshToken> findByTokenHash(String tokenHash);

    @Modifying
    @Query("update RefreshToken token set token.revoked = true where token.user = :user")
    void revokeAllByUser(User user);
}
