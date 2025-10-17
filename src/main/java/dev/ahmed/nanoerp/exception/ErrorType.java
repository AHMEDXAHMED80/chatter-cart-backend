package dev.ahmed.nanoerp.exception;

import org.springframework.http.HttpStatus;

public enum ErrorType {
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "AUTH_401"),
    FORBIDDEN(HttpStatus.FORBIDDEN, "AUTH_403"),
    NOT_FOUND(HttpStatus.NOT_FOUND, "COMMON_404"),
    VALIDATION(HttpStatus.BAD_REQUEST, "VALID_400"),
    BUSINESS(HttpStatus.UNPROCESSABLE_ENTITY, "BIZ_422"),
    CONFLICT(HttpStatus.CONFLICT, "COMMON_409");

    public final HttpStatus status;
    public final String code;

    ErrorType(HttpStatus s, String c) { this.status = s; this.code = c; }
}
