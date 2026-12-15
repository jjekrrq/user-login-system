package org.example.app.web.dto.command;

import lombok.Builder;
import lombok.Getter;
import org.example.app.web.domain.UseYn;

@Getter
@Builder
public class AdminCreateCommand {
    private final String adminId;
    private final String encodedPassword;
    private final String adminName;
    private final UseYn useYn;
}
