package com.slms.repository;

import com.slms.entity.PasswordResetToken;
import com.slms.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
    Optional<PasswordResetToken> findByToken(String token);

    void deleteByUser(User user);

    List<PasswordResetToken> findByExpiresAtBefore(LocalDateTime threshold);
}
