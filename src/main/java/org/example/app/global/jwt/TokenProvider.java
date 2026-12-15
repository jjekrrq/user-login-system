package org.example.app.global.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import org.example.app.web.domain.Role;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import java.util.UUID;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.List;

@Component
public class TokenProvider {
    private static final String ROLE_CLAIM = "role";
    private static final String TYPE_CLAIM = "type";
    private static final String TYPE_ACCESS = "ACCESS";
    private static final String TYPE_REFRESH = "REFRESH";
    private static final String BEARER = "Bearer ";
    private static final String AUTHORIZATION = "Authorization";

    private final SecretKey key;
    private final long accessTokenValidity;
    private final long refreshTokenValidity;

    public TokenProvider(
            @Value("${jwt.secret}") String secretKeyBase64,
            @Value("${jwt.access-token-validity-in-ms}") long accessTokenValidity,
            @Value("${jwt.refresh-token-validity-in-ms}") long refreshTokenValidity
    ) {
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secretKeyBase64));
        this.accessTokenValidity = accessTokenValidity;
        this.refreshTokenValidity = refreshTokenValidity;
    }

    public String createAccessToken(String loginId, Role role) {
        return createToken(loginId, role, TYPE_ACCESS, accessTokenValidity);
    }

    public String createRefreshToken(String loginId, Role role) {
        return createToken(loginId, role, TYPE_REFRESH, refreshTokenValidity);
    }

    public long getRefreshTokenValidity() {
        return refreshTokenValidity;
    }

    private String createToken(String loginId, Role role, String type, long validity) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .subject(loginId)
                .claim(ROLE_CLAIM, role.name())
                .claim(TYPE_CLAIM, type)
                .id(UUID.randomUUID().toString())     // 같은 초에 재발급해도 토큰이 달라지게
                .issuedAt(new Date(now))
                .expiration(new Date(now + validity))
                .signWith(key)
                .compact();
    }

    public boolean validateAccessToken(String token) {
        return validate(token, TYPE_ACCESS);
    }

    public boolean validateRefreshToken(String token) {
        return validate(token, TYPE_REFRESH);
    }

    private boolean validate(String token, String expectedType) {
        try {
            return expectedType.equals(parseClaims(token).get(TYPE_CLAIM, String.class));
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public Authentication getAuthentication(String token) {
        Claims claims = parseClaims(token);
        String role = claims.get(ROLE_CLAIM, String.class);
        return new UsernamePasswordAuthenticationToken(
                claims.getSubject(), "",
                List.of(new SimpleGrantedAuthority("ROLE_" + role)));
    }

    public String getLoginId(String token) {
        return parseClaims(token).getSubject();
    }

    public Role getRole(String token) {
        return Role.valueOf(parseClaims(token).get(ROLE_CLAIM, String.class));
    }

    public String resolveToken(HttpServletRequest request) {
        String bearer = request.getHeader(AUTHORIZATION);
        if (StringUtils.hasText(bearer) && bearer.startsWith(BEARER)) {
            return bearer.substring(BEARER.length());
        }
        return null;
    }

    private Claims parseClaims(String token) {
        return Jwts.parser().verifyWith(key).build()
                .parseSignedClaims(token).getPayload();
    }
}
