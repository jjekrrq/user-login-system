package org.example.app.web.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class RefreshTokenReissueRequest {
    @NotBlank(message = "리프레시 토큰이 필요합니다.")
    private String refreshToken;
}
