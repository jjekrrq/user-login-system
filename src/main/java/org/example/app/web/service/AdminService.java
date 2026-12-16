package org.example.app.web.service;

import lombok.RequiredArgsConstructor;
import org.example.app.global.code.ErrorCode;
import org.example.app.global.exception.AuthException;
import org.example.app.web.domain.Admin;
import org.example.app.web.dto.command.AdminCreateCommand;
import org.example.app.web.dto.request.AdminCreateRequest;
import org.example.app.web.repository.AdminRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public void register(AdminCreateRequest request) {
        if (adminRepository.existsByAdminId(request.getAdminId())) {
            throw new AuthException(ErrorCode.ALREADY_EXIST_ADMIN);
        }

        AdminCreateCommand command = AdminCreateCommand.builder()
                .adminId(request.getAdminId())
                .encodedPassword(passwordEncoder.encode(request.getPassword()))
                .adminName(request.getAdminName())
                .useYn(request.getUseYn())
                .build();

        adminRepository.save(Admin.createAdmin(command));
    }
}