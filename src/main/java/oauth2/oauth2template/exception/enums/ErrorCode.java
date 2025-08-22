package oauth2.oauth2template.exception.enums;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {

    // REFRESH TOKEN
    TOKEN_EXPIRED("Your session has expired. Please log in again", "A token has expired.", HttpStatus.UNAUTHORIZED),
    GEN_REQUEST_VALIDATION_FAILED("GEN_REQUEST_VALIDATION_FAILED", "The provided input is invalid. Please check the details.", HttpStatus.BAD_REQUEST),
    AUTH_INVALID_CREDENTIALS("AUTH_INVALID_CREDENTIALS", "The email or password you entered is incorrect. Please try again.", HttpStatus.UNAUTHORIZED),
    GEN_FORBIDDEN("GEN_FORBIDDEN", "You do not have permission to perform this action.", HttpStatus.FORBIDDEN),
    JWT_TOKEN_INVALID("JWT_TOKEN_INVALID", "Authentication token is invalid or could not be processed. Please log in again.", HttpStatus.UNAUTHORIZED),
    GEN_INTERNAL_SERVER_ERROR("GEN_INTERNAL_SERVER_ERROR", "An internal server error occurred. Please try again later.", HttpStatus.INTERNAL_SERVER_ERROR)
    ;

    private final String code;
    private final String message;
    private final HttpStatus httpStatus;

    ErrorCode(String code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }
}
