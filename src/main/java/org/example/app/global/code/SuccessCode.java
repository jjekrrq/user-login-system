package org.example.app.global.code;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum SuccessCode {
    // Auth
    USER_SIGNUP_SUCCESS(HttpStatus.CREATED, "회원가입 성공"), // 201
    USER_LOGIN_SUCCESS(HttpStatus.OK, "로그인 성공"), // 200
    USER_LOGOUT_SUCCESS(HttpStatus.OK, "로그아웃 성공"), // 200
    TOKEN_REFRESH_SUCCESS(HttpStatus.OK, "Access Token 재발급 성공"), // 200

    // Admin
    ADMIN_LOGIN_SUCCESS(HttpStatus.OK, "관리자 로그인 성공"), // 200
    ADMIN_CREATE_SUCCESS(HttpStatus.CREATED, "관리자 등록 성공"); // 201

    private final HttpStatus httpStatus;
    private final String message;
}