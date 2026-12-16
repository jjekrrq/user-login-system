package org.example.app.web.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.app.global.code.ErrorCode;
import org.example.app.global.code.SuccessCode;
import org.example.app.global.exception.AuthException;
import org.example.app.global.responseTemplate.ApiResponseTemplate;
import org.example.app.web.domain.Role;
import org.example.app.web.dto.request.RefreshTokenReissueRequest;
import org.example.app.web.dto.response.TokenResponse;
import org.example.app.web.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    // Access 만료 시 프론트가 호출 — SecurityConfig에서 permitAll
    @PostMapping("/reissue")
    public ResponseEntity<ApiResponseTemplate<TokenResponse>> reissue(
            @Valid @RequestBody RefreshTokenReissueRequest request) {
        return ApiResponseTemplate.success(SuccessCode.TOKEN_REFRESH_SUCCESS, authService.reissue(request));
    }

    // Access 토큰 필요 (회원/관리자 공용)
    @PostMapping("/logout")
    public ResponseEntity<ApiResponseTemplate<Void>> logout(Authentication authentication) {
        if (authentication == null) {
            throw new AuthException(ErrorCode.AUTH_REQUIRED);
        }
        authService.logout(authentication.getName(), extractRole(authentication));
        return ApiResponseTemplate.success(SuccessCode.USER_LOGOUT_SUCCESS, null);
    }

    // JwtFilter가 넣어준 권한("ROLE_USER" / "ROLE_ADMIN") → Role
    private Role extractRole(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a.startsWith("ROLE_"))
                .map(a -> Role.valueOf(a.substring("ROLE_".length())))
                .findFirst()
                .orElseThrow(() -> new AuthException(ErrorCode.AUTH_INVALID_PRINCIPAL));
    }
}