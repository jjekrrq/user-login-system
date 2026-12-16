package org.example.app.web.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class AdminLoginRequest {
    @NotBlank(message = "관리자 아이디는 필수입니다")
    private String adminId;

    @NotBlank(message = "비밀번호 입력은 필수입니다.")
    private String password;
}
