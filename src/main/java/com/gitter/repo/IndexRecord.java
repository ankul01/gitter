package com.gitter.repo;

import java.util.List;

/**
 * Gson root for {@code .gitter/index}.
 */
public record IndexRecord(int version, List<IndexEntry> entries) {

    public static IndexRecord empty() {
        return new IndexRecord(1, List.of());
    }
}
