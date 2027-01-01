package com.agriplatform.shared;

import org.springframework.http.HttpStatus;

/** Throw this for any answer that is not a success; {@link ErrorHandler} turns it into the agreed error shape. */
public class ApiException extends RuntimeException {

    private final HttpStatus status;
    private final String error;

    private ApiException(HttpStatus status, String error, String message) {
        super(message);
        this.status = status;
        this.error = error;
    }

    /** One of the shared codes, with its agreed status: {@code throw ApiException.of(ErrorCode.INVOICE_ALREADY_ISSUED, "...")}. */
    public static ApiException of(ErrorCode code, String message) { return new ApiException(code.status(), code.name(), message); }

    public static ApiException badRequest(String error, String message) { return new ApiException(HttpStatus.BAD_REQUEST, error, message); }
    public static ApiException forbidden(String message) { return new ApiException(HttpStatus.FORBIDDEN, "FORBIDDEN", message); }
    public static ApiException notFound(String what) { return new ApiException(HttpStatus.NOT_FOUND, "NOT_FOUND", what + " not found"); }
    public static ApiException unauthorized() { return new ApiException(HttpStatus.UNAUTHORIZED, "UNAUTHORIZED", "Sign in first"); }
    public static ApiException conflict(String error, String message) { return new ApiException(HttpStatus.CONFLICT, error, message); }

    public HttpStatus status() { return status; }
    public String error() { return error; }
}
