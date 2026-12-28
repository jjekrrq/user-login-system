package org.example.app.web.service;

import lombok.RequiredArgsConstructor;
import org.example.app.global.code.ErrorCode;
import org.example.app.global.exception.AuthException;
import org.example.app.global.jwt.TokenProvider;
import org.example.app.web.domain.Admin;
import org.example.app.web.domain.Role;
import org.example.app.web.domain.User;
import org.example.app.web.dto.command.UserCreateCommand;
import org.example.app.web.dto.request.AdminLoginRequest;
import org.example.app.web.dto.request.MemberJoinRequest;
import org.example.app.web.dto.request.MemberLoginRequest;
import org.example.app.web.dto.request.RefreshTokenReissueRequest;
import org.example.app.web.dto.response.LoginResponse;
import org.example.app.web.dto.response.TokenResponse;
import org.example.app.web.repository.AdminRepository;
import org.example.app.web.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final TokenProvider tokenProvider;
    private final RefreshTokenService refreshTokenService;
    private final UserRepository userRepository;
    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    // member 회원가입
    @Transactional
    public void memberSignup(MemberJoinRequest memberJoinRequest){
        if (userRepository.existsByUserId(memberJoinRequest.getUserId())) {
            throw new AuthException(ErrorCode.ALREADY_EXIST_USER);
        }
        if (userRepository.existsByEmail(memberJoinRequest.getEmail())) {
            throw new AuthException(ErrorCode.ALREADY_EXIST_EMAIL);
        }

        UserCreateCommand userCreateCommand = UserCreateCommand.builder()
                .userId(memberJoinRequest.getUserId())
                .encodedPassword(passwordEncoder.encode(memberJoinRequest.getPassword()))
                .name(memberJoinRequest.getName())
                .email(memberJoinRequest.getEmail())
                .tel(memberJoinRequest.getTel())
                .address(memberJoinRequest.getAddress())
                .build();
        userRepository.save(User.createNotAdminUser(userCreateCommand));
    }

    // member 로그인
    @Transactional
    public LoginResponse memberLogin(MemberLoginRequest memberLoginRequest){
        User user = userRepository.findByUserId(memberLoginRequest.getUserId())
                .orElseThrow(() -> new AuthException(ErrorCode.INVALID_CREDENTIAL));

        if(!passwordEncoder.matches(memberLoginRequest.getPassword(), user.getUserPw())){
            throw new AuthException(ErrorCode.INVALID_CREDENTIAL);
        }

        return issueTokens(user.getUserId(), user.getName(), Role.USER);
    }

    @Transactional
    public LoginResponse adminLogin(AdminLoginRequest request) {
        Admin admin = adminRepository.findByAdminId(request.getAdminId())
                .orElseThrow(() -> new AuthException(ErrorCode.INVALID_CREDENTIAL));

        if (!passwordEncoder.matches(request.getPassword(), admin.getAdminPw())) {
            throw new AuthException(ErrorCode.INVALID_CREDENTIAL);
        }
        if (!admin.isActive()) {
            throw new AuthException(ErrorCode.DISABLED_ADMIN);
        }

        return issueTokens(admin.getAdminId(), admin.getAdminName(), Role.ADMIN);
    }

    // noRollbackFor: 탈취 의심 시 강제 로그아웃(delete) 후 예외를 던져도 delete가 롤백되지 않게
    @Transactional(noRollbackFor = AuthException.class)
    public TokenResponse reissue(RefreshTokenReissueRequest request) {
        String refreshToken = request.getRefreshToken();

        // 서명/만료/타입(REFRESH) 검증 — Access 토큰으로는 재발급 불가
        if (!tokenProvider.validateRefreshToken(refreshToken)) {
            throw new AuthException(ErrorCode.EXPIRED_REFRESH_TOKEN);
        }

        String loginId = tokenProvider.getLoginId(refreshToken);
        Role role = tokenProvider.getRole(refreshToken);
        String savedToken = refreshTokenService.findToken(loginId, role);

        // DB에 없음 → 로그아웃된 사용자
        if (savedToken == null) {
            throw new AuthException(ErrorCode.TOKEN_INVALID);
        }

        // DB 값과 다름 → 이미 교체된 토큰의 재사용(탈취 의심) → 강제 로그아웃
        if (!savedToken.equals(refreshToken)) {
            refreshTokenService.delete(loginId, role);
            throw new AuthException(ErrorCode.TOKEN_INVALID);
        }

        // 정지되었거나 삭제된 관리자는 재발급 불가
        if (role == Role.ADMIN) {
            boolean active = adminRepository.findByAdminId(loginId)
                    .map(Admin::isActive)
                    .orElse(false);
            if (!active) {
                refreshTokenService.delete(loginId, role);
                throw new AuthException(ErrorCode.DISABLED_ADMIN);
            }
        }

        String newAccessToken = tokenProvider.createAccessToken(loginId, role);
        String newRefreshToken = tokenProvider.createRefreshToken(loginId, role);
        refreshTokenService.saveOrUpdate(loginId, role, newRefreshToken);

        return new TokenResponse(newAccessToken, newRefreshToken);
    }

    @Transactional
    public void logout(String loginId, Role role) {
        refreshTokenService.delete(loginId, role);
    }

    private LoginResponse issueTokens(String loginId, String name, Role role) {
        String accessToken = tokenProvider.createAccessToken(loginId, role);
        String refreshToken = tokenProvider.createRefreshToken(loginId, role);
        refreshTokenService.saveOrUpdate(loginId, role, refreshToken);

        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .loginId(loginId)
                .name(name)
                .role("ROLE_" + role.name())
                .build();
    }
}
