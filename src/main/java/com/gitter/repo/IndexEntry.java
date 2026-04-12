package com.gitter.repo;

import java.util.Objects;

/**
 * One staged path in the index (see {@link IndexRecord}).
 */
public record IndexEntry(String path, String blobId, int stage) {

    public IndexEntry {
        Objects.requireNonNull(path, "path");
        Objects.requireNonNull(blobId, "blobId");
    }
}
