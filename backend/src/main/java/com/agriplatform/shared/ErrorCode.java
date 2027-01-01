package com.agriplatform.shared;

import org.springframework.http.HttpStatus;

/**
 * The error codes other groups will meet, with their status (docs/contracts.md, section 6). They keep their names.
 * A module's own codes start with the module's name (such as {@code LOGISTICS_SHIPMENT_NOT_BOOKED}) and are thrown with the
 * plain {@link ApiException} factories instead.
 */
public enum ErrorCode {
    VALIDATION_ERROR(HttpStatus.BAD_REQUEST),
    COMPANY_REQUIRED(HttpStatus.BAD_REQUEST),
    UNIT_MISMATCH(HttpStatus.BAD_REQUEST),
    FILE_TYPE(HttpStatus.BAD_REQUEST),
    FILE_TOO_LARGE(HttpStatus.BAD_REQUEST),
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED),
    WRONG_SIGN_IN(HttpStatus.UNAUTHORIZED),
    FORBIDDEN(HttpStatus.FORBIDDEN),
    NOT_FOUND(HttpStatus.NOT_FOUND),
    EMAIL_TAKEN(HttpStatus.CONFLICT),
    PRODUCT_NOT_ACTIVE(HttpStatus.CONFLICT),
    QUOTE_EXPIRED(HttpStatus.CONFLICT),
    ORDER_NOT_CONFIRMED(HttpStatus.CONFLICT),
    ORDER_NOT_SHIPPED(HttpStatus.CONFLICT),
    INVOICE_ALREADY_ISSUED(HttpStatus.CONFLICT),
    CURRENCY_MISMATCH(HttpStatus.CONFLICT),
    ALREADY_BOOKED(HttpStatus.CONFLICT),
    PAYMENT_TOO_LARGE(HttpStatus.CONFLICT);

    private final HttpStatus status;

    ErrorCode(HttpStatus status) { this.status = status; }

    public HttpStatus status() { return status; }
}
