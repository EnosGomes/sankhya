package com.vidya.integracao_sankhya.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class SankhyaIntegrationException extends RuntimeException {
    public SankhyaIntegrationException(String message) {
        super(message);
    }

    public SankhyaIntegrationException(String message, Throwable cause) {
        super(message, cause);
    }
}
