package org.example.app.web.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.app.global.code.SuccessCode;
import org.example.app.global.responseTemplate.ApiResponseTemplate;
import org.example.app.web.dto.request.MemberJoinRequest;
import org.example.app.web.dto.request.MemberLoginRequest;
import org.example.app.web.dto.response.LoginResponse;
import org.example.app.web.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/member")
@RequiredArgsConstructor
public class MemberController {

    private final AuthService authService;

    // member_join.html
    @PostMapping("/join")
    public ResponseEntity<ApiResponseTemplate<Void>> join(@Valid @RequestBody MemberJoinRequest request) {
        authService.memberSignup(request);
        return ApiResponseTemplate.success(SuccessCode.USER_SIGNUP_SUCCESS, null);
    }

    // member_login.html
    @PostMapping("/login")
    public ResponseEntity<ApiResponseTemplate<LoginResponse>> login(@Valid @RequestBody MemberLoginRequest request) {
        return ApiResponseTemplate.success(SuccessCode.USER_LOGIN_SUCCESS, authService.memberLogin(request));
    }
}