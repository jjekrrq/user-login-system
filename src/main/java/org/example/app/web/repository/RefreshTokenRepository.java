package org.example.app.web.repository;

import org.example.app.web.domain.RefreshToken;
import org.example.app.web.domain.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByLoginIdAndRole(String loginId, Role role);
    void deleteByLoginIdAndRole(String loginId, Role role);
}
