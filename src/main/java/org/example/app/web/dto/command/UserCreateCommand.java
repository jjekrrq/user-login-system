package org.example.app.web.dto.command;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class UserCreateCommand {
    private final String userId;
    private final String encodedPassword;
    private final String name;
    private final String email;
    private final String tel;
    private final String address;
}
