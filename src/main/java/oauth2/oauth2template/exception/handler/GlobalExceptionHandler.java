package oauth2.oauth2template.exception.handler;

import io.jsonwebtoken.JwtException;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import oauth2.oauth2template.exception.enums.ErrorCode;
import oauth2.oauth2template.exception.error.ApiException;
import oauth2.oauth2template.exception.response.ApiErrorDetail;
import oauth2.oauth2template.exception.response.ApiErrorResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {


    private ResponseEntity<Object> buildErrorResponse(
        @NonNull ErrorCode errorCode,
        @NonNull HttpStatus status,
        @Nullable List<ApiErrorDetail> details,
        @Nullable String customMessage) {

        var errorPayload = ApiErrorResponse.ErrorPayload.builder()
            .code(errorCode.getCode())
            .message(customMessage != null ? customMessage : errorCode.getMessage())
            .details(details)
            .build();

        var apiErrorResponse = ApiErrorResponse.builder()
            .status(determineStatusString(status))
            .error(errorPayload)
            .build();
        return new ResponseEntity<>(apiErrorResponse, status);
    }

    private String determineStatusString(@NonNull HttpStatus status) {
        if (status.is4xxClientError()) {
            if (status == HttpStatus.UNAUTHORIZED) return "unauthenticated";
            if (status == HttpStatus.FORBIDDEN) return "forbidden";
            if (status == HttpStatus.BAD_REQUEST) return "failed_validation";
            return "client_error";
        }
        return "error";
    }

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<Object> handleApiException(@NonNull ApiException ex) {
        log.error("ApiException: {} - Code: {} - Details: {}", ex.getMessage(), ex.getErrorCode().getCode(), ex.getDetails(), ex);
        return buildErrorResponse(ex.getErrorCode(), ex.getHttpStatus(), ex.getDetails(), ex.getMessage());
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
        @NonNull MethodArgumentNotValidException ex,
        @NonNull HttpHeaders headers,
        @NonNull HttpStatusCode status,
        @NonNull WebRequest request
    ) {
        log.warn("MethodArgumentNotValidException: {}", ex.getMessage());
        var details = ex.getBindingResult()
            .getFieldErrors()
            .stream()
            .map(error -> new ApiErrorDetail(error.getField(), error.getDefaultMessage(), error.getRejectedValue()))
            .collect(Collectors.toList());
        return buildErrorResponse(ErrorCode.GEN_REQUEST_VALIDATION_FAILED, HttpStatus.BAD_REQUEST, details, null);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Object> handleConstraintViolationException(@NonNull ConstraintViolationException ex) {
        log.warn("ConstraintViolationException: {}", ex.getMessage());
        var details = ex.getConstraintViolations()
            .stream()
            .map(violation -> {
                String field = violation.getPropertyPath().toString();
                if (field.contains(".")) {
                    field = field.substring(field.lastIndexOf('.') + 1);
                }
                return new ApiErrorDetail(field, violation.getMessage(), violation.getInvalidValue());
            })
            .collect(Collectors.toList());
        return buildErrorResponse(ErrorCode.GEN_REQUEST_VALIDATION_FAILED, HttpStatus.BAD_REQUEST, details, null);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Object> handleAuthenticationException(@NonNull AuthenticationException ex) {
        log.warn("AuthenticationException: {}", ex.getMessage());
        var errorCode = ErrorCode.AUTH_INVALID_CREDENTIALS;
        var message = ex.getMessage() != null ? ex.getMessage() : errorCode.getMessage();
        return buildErrorResponse(errorCode, errorCode.getHttpStatus(), null, message);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Object> handleAccessDeniedException(@NonNull AccessDeniedException ex) {
        log.warn("AccessDeniedException: {}", ex.getMessage());
        var message = ex.getMessage() != null ? ex.getMessage() : ErrorCode.GEN_FORBIDDEN.getMessage();
        return buildErrorResponse(ErrorCode.GEN_FORBIDDEN, HttpStatus.FORBIDDEN, null, message);
    }

    @ExceptionHandler(JwtException.class)
    public ResponseEntity<Object> handleJwtException(@NonNull JwtException ex) {
        log.warn("JWT processing error: {}", ex.getMessage());
        return buildErrorResponse(ErrorCode.JWT_TOKEN_INVALID, HttpStatus.UNAUTHORIZED, null, ex.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleUnexpectedException(@NonNull Exception ex) {
        log.error("Unhandled Exception: {}", ex.getMessage(), ex);
        return buildErrorResponse(ErrorCode.GEN_INTERNAL_SERVER_ERROR, HttpStatus.INTERNAL_SERVER_ERROR, null, ErrorCode.GEN_INTERNAL_SERVER_ERROR.getMessage());
    }

}
