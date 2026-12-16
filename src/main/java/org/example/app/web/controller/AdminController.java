package org.example.app.web.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.app.global.code.SuccessCode;
import org.example.app.global.responseTemplate.ApiResponseTemplate;
import org.example.app.web.dto.request.AdminCreateRequest;
import org.example.app.web.dto.request.AdminLoginRequest;
import org.example.app.web.dto.response.LoginResponse;
import org.example.app.web.service.AdminService;
import org.example.app.web.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AuthService authService;
    private final AdminService adminService;

    // admin_login.html — SecurityConfig에서 permitAll
    @PostMapping("/login")
    public ResponseEntity<ApiResponseTemplate<LoginResponse>> login(@Valid @RequestBody AdminLoginRequest request) {
        return ApiResponseTemplate.success(SuccessCode.ADMIN_LOGIN_SUCCESS, authService.adminLogin(request));
    }

    // admin_info.html (관리자 등록) — SecurityConfig에서 hasRole("ADMIN")
    @PostMapping
    public ResponseEntity<ApiResponseTemplate<Void>> create(@Valid @RequestBody AdminCreateRequest request) {
        adminService.register(request);
        return ApiResponseTemplate.success(SuccessCode.ADMIN_CREATE_SUCCESS, null);
    }
}