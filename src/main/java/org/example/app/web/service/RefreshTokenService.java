package org.example.app.web.service;

import lombok.RequiredArgsConstructor;
import org.example.app.global.jwt.TokenProvider;
import org.example.app.web.domain.RefreshToken;
import org.example.app.web.domain.Role;
import org.example.app.web.repository.RefreshTokenRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {
    private final RefreshTokenRepository refreshTokenRepository;
    private final TokenProvider tokenProvider;

    @Transactional
    public void saveOrUpdate(String loginId, Role role, String token) {
        LocalDateTime expiresAt = LocalDateTime.now()
                .plus(Duration.ofMillis(tokenProvider.getRefreshTokenValidity()));

        refreshTokenRepository.findByLoginIdAndRole(loginId, role)
                .ifPresentOrElse(
                        rt -> rt.rotate(token, expiresAt),
                        () -> refreshTokenRepository.save(
                                RefreshToken.create(loginId, role, token, expiresAt)));
    }

    @Transactional(readOnly = true)
    public String findToken(String loginId, Role role) {
        return refreshTokenRepository.findByLoginIdAndRole(loginId, role)
                .map(RefreshToken::getToken)
                .orElse(null);
    }

    @Transactional
    public void delete(String loginId, Role role) {
        refreshTokenRepository.deleteByLoginIdAndRole(loginId, role);
    }

}
