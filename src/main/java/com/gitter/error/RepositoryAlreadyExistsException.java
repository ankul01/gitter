package com.gitter.error;

/**
 * Raised when {@code gitter init} targets a directory that already contains {@code .gitter}.
 */
public final class RepositoryAlreadyExistsException extends GitterException {

    public RepositoryAlreadyExistsException(String message) {
        super(message);
    }
}
