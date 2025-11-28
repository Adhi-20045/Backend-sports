package com.slms.service;

import com.slms.entity.PasswordResetToken;
import com.slms.entity.User;
import com.slms.repository.PasswordResetTokenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class PasswordResetTokenService {

    @Autowired
    private PasswordResetTokenRepository tokenRepository;

    @Value("${security.reset-token.expiration-minutes:30}")
    private long expirationMinutes;

    public PasswordResetToken createToken(User user) {
        String token = UUID.randomUUID().toString();
        PasswordResetToken resetToken = new PasswordResetToken(
                token,
                user,
                LocalDateTime.now().plusMinutes(expirationMinutes)
        );
        return tokenRepository.save(resetToken);
    }

    public Optional<PasswordResetToken> findValidToken(String token) {
        return tokenRepository.findByToken(token)
                .filter(t -> !t.isUsed())
                .filter(t -> !t.isExpired());
    }

    public void markTokenUsed(PasswordResetToken token) {
        token.setUsedAt(LocalDateTime.now());
        tokenRepository.save(token);
    }

    public void invalidateTokensForUser(User user) {
        tokenRepository.deleteByUser(user);
    }

    public void purgeExpiredTokens() {
        tokenRepository.deleteAll(tokenRepository.findByExpiresAtBefore(LocalDateTime.now()));
    }
}
