package org.example.app.global.exception;

import lombok.Getter;
import org.example.app.global.code.ErrorCode;

@Getter
public class AuthException extends RuntimeException{
    private final ErrorCode errorCode;

    public AuthException(ErrorCode errorCode){
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }
}
