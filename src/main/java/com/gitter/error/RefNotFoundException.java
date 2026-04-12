package com.gitter.error;

/**
 * Raised when a named ref or symbolic target does not exist.
 */
public final class RefNotFoundException extends GitterException {

    public RefNotFoundException(String message) {
        super(message);
    }
}
