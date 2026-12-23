package com.authorhistory;

/** Thrown when the remote API cannot be reached or returns an unusable response. */
public class ApiException extends RuntimeException {

    public ApiException(String message) {
        super(message);
    }

    public ApiException(String message, Throwable cause) {
        super(message, cause);
    }
}
