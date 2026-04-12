package com.gitter.error;

/**
 * Raised when stored object bytes cannot be parsed or fail integrity checks.
 */
public final class InvalidObjectException extends GitterException {

    public InvalidObjectException(String message) {
        super(message);
    }

    public InvalidObjectException(String message, Throwable cause) {
        super(message, cause);
    }
}
