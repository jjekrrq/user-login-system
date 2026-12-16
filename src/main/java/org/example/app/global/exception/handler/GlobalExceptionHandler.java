package org.example.app.global.exception.handler;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.example.app.global.code.ErrorCode;
import org.example.app.global.exception.AuthException;
import org.example.app.global.responseTemplate.ApiResponseTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 인증/회원 관련 비즈니스 예외 (AuthException + ErrorCode)
     */
    @ExceptionHandler(AuthException.class)
    public ResponseEntity<ApiResponseTemplate<Object>> handleAuth(AuthException e) {
        return ApiResponseTemplate.error(e.getErrorCode());
    }

    /**
     * DTO Validation 실패 처리 (@RequestBody @Valid)
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponseTemplate<Map<String, String>>> handleValidation(MethodArgumentNotValidException e) {

        Map<String, String> errors = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(fe -> errors.put(fe.getField(), fe.getDefaultMessage()));

        ErrorCode ec = ErrorCode.VALIDATION_EXCEPTION;

        ApiResponseTemplate<Map<String, String>> body = ApiResponseTemplate.<Map<String, String>>builder()
                .status(ec.getHttpStatus().value())
                .success(false)
                .message(ec.getMessage())
                .data(errors)
                .build();

        return ResponseEntity.status(ec.getHttpStatus()).body(body);
    }

    /**
     * 요청 파라미터(@RequestParam/@PathVariable) Validation 실패 처리
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponseTemplate<Map<String, String>>> handleConstraintViolation(ConstraintViolationException e) {
        Map<String, String> errors = new LinkedHashMap<>();

        for (ConstraintViolation<?> v : e.getConstraintViolations()) {
            String path = v.getPropertyPath() == null ? "param" : v.getPropertyPath().toString();
            String key = path.contains(".") ? path.substring(path.lastIndexOf('.') + 1) : path;
            errors.put(key, v.getMessage());
        }

        ErrorCode ec = ErrorCode.VALIDATION_EXCEPTION;

        ApiResponseTemplate<Map<String, String>> body = ApiResponseTemplate.<Map<String, String>>builder()
                .status(ec.getHttpStatus().value())
                .success(false)
                .message(ec.getMessage())
                .data(errors)
                .build();

        return ResponseEntity.status(ec.getHttpStatus()).body(body);
    }

    /**
     * enum 파라미터 등 타입 변환 실패
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponseTemplate<Map<String, String>>> handleTypeMismatch(MethodArgumentTypeMismatchException e) {
        Map<String, String> errors = new LinkedHashMap<>();
        String name = e.getName() == null ? "param" : e.getName();
        errors.put(name, "허용되지 않는 값입니다.");

        ErrorCode ec = ErrorCode.VALIDATION_EXCEPTION;

        ApiResponseTemplate<Map<String, String>> body = ApiResponseTemplate.<Map<String, String>>builder()
                .status(ec.getHttpStatus().value())
                .success(false)
                .message(ec.getMessage())
                .data(errors)
                .build();

        return ResponseEntity.status(ec.getHttpStatus()).body(body);
    }

    /**
     * JSON 형식 오류, 본문 누락, enum 변환 실패 (예: useYn에 "Y"/"N" 외의 값)
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponseTemplate<Object>> handleNotReadable(HttpMessageNotReadableException e) {
        return ApiResponseTemplate.error(ErrorCode.VALIDATION_EXCEPTION);
    }

    /**
     * 예상하지 못한 예외(서버 에러)
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponseTemplate<Object>> handleEtc(Exception e) {
        return ApiResponseTemplate.error(ErrorCode.INTERNAL_SERVER_EXCEPTION);
    }
}