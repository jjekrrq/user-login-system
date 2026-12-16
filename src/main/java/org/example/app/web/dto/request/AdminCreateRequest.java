package org.example.app.web.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.example.app.web.domain.UseYn;

@Getter
@NoArgsConstructor
public class AdminCreateRequest {
    @NotBlank(message = "관리자 아이디는 필수입니다.")
    @Pattern(regexp = "^[a-zA-Z0-9]{4,20}$",
            message = "아이디는 영문/숫자 4~20자입니다.")
    private String adminId;

    @NotBlank(message = "비밀번호는 필수입니다.")
    @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d)(?=.*[!@#$%^&*]).{8,20}$",
            message = "비밀번호는 영문, 숫자, 특수문자를 포함한 8~20자입니다.")
    private String password;

    @NotBlank(message = "관리자명은 필수입니다.")
    @Size(max = 60, message = "관리자명은 60자 이하입니다.")
    private String adminName;

    @NotNull(message = "사용 유/무를 선택하세요.")
    private UseYn useYn;
}
