package com.example.bankapp.common.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.web.firewall.RequestRejectedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private final MessageSource messageSource;

    public GlobalExceptionHandler(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidation(MethodArgumentNotValidException ex,
            HttpServletRequest request, Locale locale) {
        Map<String, String> details = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            details.put(error.getField(), error.getDefaultMessage());
        }
        return ResponseEntity.badRequest().body(baseError(HttpStatus.BAD_REQUEST, localized("error.validation", locale),
                request.getRequestURI(), details));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiErrorResponse> handleConstraint(ConstraintViolationException ex,
            HttpServletRequest request, Locale locale) {
        return ResponseEntity.badRequest().body(baseError(HttpStatus.BAD_REQUEST, localized("error.validation", locale),
                request.getRequestURI(), Map.of()));
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiErrorResponse> handleBusiness(BusinessException ex, HttpServletRequest request,
            Locale locale) {
        HttpStatus status = ex.getStatus();
        return ResponseEntity.status(status)
                .body(baseError(status, localized(ex.getMessageKey(), locale), request.getRequestURI(), Map.of()));
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiErrorResponse> handleBadCredentials(HttpServletRequest request, Locale locale) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(baseError(HttpStatus.UNAUTHORIZED, localized("error.auth.bad-credentials", locale),
                        request.getRequestURI(), Map.of()));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiErrorResponse> handleForbidden(HttpServletRequest request, Locale locale) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(baseError(HttpStatus.FORBIDDEN, localized("error.auth.forbidden", locale),
                        request.getRequestURI(), Map.of()));
    }

    @ExceptionHandler(RequestRejectedException.class)
    public ResponseEntity<ApiErrorResponse> handleRejectedRequest(HttpServletRequest request, Locale locale) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(baseError(HttpStatus.BAD_REQUEST, localized("error.security.rejected-request", locale),
                        request.getRequestURI(), Map.of()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleOther(HttpServletRequest request, Locale locale) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(baseError(HttpStatus.INTERNAL_SERVER_ERROR, localized("error.internal", locale),
                        request.getRequestURI(), Map.of()));
    }

    private ApiErrorResponse baseError(HttpStatus status, String message, String path, Map<String, String> details) {
        return ApiErrorResponse.builder()
                .timestamp(Instant.now())
                .status(status.value())
                .error(status.getReasonPhrase())
                .message(message)
                .path(path)
                .details(details)
                .build();
    }

    private String localized(String key, Locale locale) {
        return messageSource.getMessage(key, null, key, locale);
    }
}
