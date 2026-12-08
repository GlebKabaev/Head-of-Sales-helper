package com.teamt.dir.exception;

import lombok.Getter;

@Getter
public class ExternalServiceException extends RuntimeException {
    private final IntegrationError error;

    public ExternalServiceException(IntegrationError error, Throwable cause) {
        super(error.message(), cause);
        this.error = error;
    }

}