package com.quickstart.template.platform.web;

import com.quickstart.template.contexts.entitlement.application.EntitlementBlockedException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        List<ApiErrorResponse.FieldError> fields = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> new ApiErrorResponse.FieldError(fe.getField(), fe.getDefaultMessage()))
                .collect(Collectors.toList());
        ApiErrorResponse body = ApiErrorResponse.of(ErrorCode.VALIDATION_FAILED, "请求参数校验失败", RequestIdFilter.resolve(request));
        body.setFields(fields);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiErrorResponse> handleConstraintViolation(ConstraintViolationException ex, HttpServletRequest request) {
        List<ApiErrorResponse.FieldError> fields = ex.getConstraintViolations().stream()
                .map(v -> new ApiErrorResponse.FieldError(lastNode(v), v.getMessage()))
                .collect(Collectors.toList());
        ApiErrorResponse body = ApiErrorResponse.of(ErrorCode.VALIDATION_FAILED, "请求参数校验失败", RequestIdFilter.resolve(request));
        body.setFields(fields);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponse> handleNotReadable(HttpMessageNotReadableException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiErrorResponse.of(ErrorCode.BAD_REQUEST, "请求体格式错误", RequestIdFilter.resolve(request)));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        ApiErrorResponse body = ApiErrorResponse.of(ErrorCode.BAD_REQUEST,
                "参数类型错误: " + ex.getName(), RequestIdFilter.resolve(request));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiErrorResponse> handleIllegalArgument(IllegalArgumentException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiErrorResponse.of(ErrorCode.BAD_REQUEST, ex.getMessage(), RequestIdFilter.resolve(request)));
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiErrorResponse> handleAuthentication(AuthenticationException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(ApiErrorResponse.of(ErrorCode.UNAUTHORIZED, "Authentication required", RequestIdFilter.resolve(request)));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiErrorResponse> handleAccessDenied(AccessDeniedException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(ApiErrorResponse.of(ErrorCode.FORBIDDEN, "Access denied", RequestIdFilter.resolve(request)));
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleNotFound(NoHandlerFoundException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiErrorResponse.of(ErrorCode.NOT_FOUND, "Resource not found", RequestIdFilter.resolve(request)));
    }

    @ExceptionHandler(EntitlementBlockedException.class)
    public ResponseEntity<ApiErrorResponse> handleEntitlementBlocked(EntitlementBlockedException ex, HttpServletRequest request) {
        ApiErrorResponse body = ApiErrorResponse.of(ErrorCode.ENTITLEMENT_BLOCKED, ex.getMessage(), RequestIdFilter.resolve(request));
        Map<String, Object> details = new LinkedHashMap<>();
        details.put("blockingReason", ex.getBlockingReason());
        if (ex.getStatus() != null) {
            Map<String, Object> status = new LinkedHashMap<>();
            status.put("workspaceId", ex.getStatus().getWorkspaceId());
            status.put("dailyQuota", ex.getStatus().getDailyQuota());
            status.put("usedToday", ex.getStatus().getUsedToday());
            status.put("freeRemaining", ex.getStatus().getFreeRemaining());
            status.put("creditBalance", ex.getStatus().getCreditBalance());
            details.put("status", status);
        }
        body.setDetails(details);
        return ResponseEntity.status(HttpStatus.PAYMENT_REQUIRED).body(body);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponse> handleUnknown(Exception ex, HttpServletRequest request) {
        String requestId = RequestIdFilter.resolve(request);
        log.error("Unhandled exception (requestId={})", requestId, ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiErrorResponse.of(ErrorCode.INTERNAL_ERROR, "服务器内部错误", requestId));
    }

    private String lastNode(ConstraintViolation<?> v) {
        String path = v.getPropertyPath() == null ? "" : v.getPropertyPath().toString();
        int dot = path.lastIndexOf('.');
        return dot >= 0 ? path.substring(dot + 1) : path;
    }
}
