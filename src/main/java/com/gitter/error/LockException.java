package com.gitter.error;

/**
 * Raised when the exclusive repository lock cannot be acquired (FR-011).
 */
public final class LockException extends GitterException {

    public LockException(String message) {
        super(message);
    }

    public LockException(String message, Throwable cause) {
        super(message, cause);
    }
}
