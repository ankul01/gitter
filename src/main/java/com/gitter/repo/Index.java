package com.gitter.repo;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

/**
 * Loads and saves the staging index JSON at {@code .gitter/index}.
 */
public final class Index {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final Path indexPath;
    private IndexRecord data;

    private Index(Path indexPath, IndexRecord data) {
        this.indexPath = indexPath;
        this.data = Objects.requireNonNull(data, "data");
    }

    public static Index loadOrEmpty(Path gitterDir) throws IOException {
        Path p = gitterDir.resolve("index");
        if (!Files.isRegularFile(p)) {
            return new Index(p, IndexRecord.empty());
        }
        try (Reader reader = Files.newBufferedReader(p, StandardCharsets.UTF_8)) {
            IndexRecord record = GSON.fromJson(reader, IndexRecord.class);
            if (record == null) {
                record = IndexRecord.empty();
            }
            return new Index(p, record);
        }
    }

    public IndexRecord data() {
        return data;
    }

    public void replace(IndexRecord next) {
        this.data = Objects.requireNonNull(next, "next");
    }

    public void save() throws IOException {
        Files.createDirectories(indexPath.getParent());
        try (Writer w = Files.newBufferedWriter(indexPath, StandardCharsets.UTF_8)) {
            GSON.toJson(data, w);
        }
    }

    public Path path() {
        return indexPath;
    }
}
