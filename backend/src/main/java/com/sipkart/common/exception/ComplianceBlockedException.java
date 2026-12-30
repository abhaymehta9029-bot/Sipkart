package com.sipkart.common.exception;

import org.springframework.http.HttpStatus;

public class ComplianceBlockedException extends ApiException {
    public ComplianceBlockedException(String message) {
        super(HttpStatus.FORBIDDEN, message);
    }
}
