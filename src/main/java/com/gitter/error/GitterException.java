package com.gitter.error;

/**
 * Base type for recoverable gitter failures surfaced to the CLI.
 */
public class GitterException extends RuntimeException {

    public GitterException(String message) {
        super(message);
    }

    public GitterException(String message, Throwable cause) {
        super(message, cause);
    }
}
