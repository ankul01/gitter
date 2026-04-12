package com.gitter.error;

/**
 * Raised when no {@code .gitter} repository is found from the current path.
 */
public final class RepositoryNotFoundException extends GitterException {

    public RepositoryNotFoundException(String message) {
        super(message);
    }
}
