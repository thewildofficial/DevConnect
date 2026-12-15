package com.devconnect.DevConnect.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Thrown when a request body is structurally valid JSON but breaks a rule the
 * DTO annotations cannot express, for example a PATCH that sets a required
 * field to null, or a project that lists the same developer twice.
 * Mapped to HTTP 400 by @ResponseStatus.
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InvalidRequestException extends RuntimeException {

    public InvalidRequestException(String message) {
        super(message);
    }
}
