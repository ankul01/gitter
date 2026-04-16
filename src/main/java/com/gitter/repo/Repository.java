package com.gitter.repo;

import com.gitter.error.RepositoryAlreadyExistsException;
import com.gitter.error.RepositoryNotFoundException;
import com.gitter.object.ObjectStore;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

/**
 * Working tree root and {@code .gitter} metadata.
 */
public final class Repository {

    private final Path root;
    private final Path gitterDir;

    private Repository(Path root, Path gitterDir) {
        this.root = root;
        this.gitterDir = gitterDir;
    }

    public Path root() {
        return root;
    }

    public Path gitterDir() {
        return gitterDir;
    }

    public ObjectStore objectStore() {
        return new ObjectStore(gitterDir);
    }

    public Refs refs() {
        return new Refs(gitterDir);
    }

    /**
     * Walks parents from {@code start} (typically cwd) until a {@code .gitter} directory is found.
     */
    public static Optional<Path> findRepoRoot(Path start) {
        Path current = start.toAbsolutePath().normalize();
        while (true) {
            if (Files.isDirectory(current.resolve(".gitter"))) {
                return Optional.of(current);
            }
            Path parent = current.getParent();
            if (parent == null) {
                return Optional.empty();
            }
            current = parent;
        }
    }

    /**
     * Opens an existing repository from the current working directory upward.
     */
    public static Repository open(Path cwd) throws IOException {
        Optional<Path> root = findRepoRoot(cwd);
        if (root.isEmpty()) {
            throw new RepositoryNotFoundException("not a gitter repository (or any parent): .gitter");
        }
        return new Repository(root.get(), root.get().resolve(".gitter"));
    }

    /**
     * Creates a new repository at {@code root} (must not already contain {@code .gitter}).
     * Uses an exclusive lock while writing metadata (FR-011).
     */
    public static Repository init(Path root) throws IOException {
        Path abs = root.toAbsolutePath().normalize();
        Path gd = abs.resolve(".gitter");
        if (Files.exists(gd)) {
            throw new RepositoryAlreadyExistsException("already a gitter repository: " + gd);
        }
        Files.createDirectories(gd);
        try (RepositoryLock ignored = RepositoryLock.acquire(gd)) {
            Files.createDirectories(gd.resolve("objects"));
            Files.createDirectories(gd.resolve("refs/heads"));
            Files.writeString(gd.resolve("HEAD"), "ref: refs/heads/main\n");
            Files.writeString(gd.resolve("refs/heads/main"), "");
            Index empty = Index.loadOrEmpty(gd);
            empty.save();
        }
        return new Repository(abs, gd);
    }

    /**
     * Returns a POSIX-style repo-relative path for {@code absoluteOrRelative} resolved from {@code cwd}.
     *
     * @throws IllegalArgumentException if the path escapes the repository root
     */
    public String toRepoRelativePath(Path cwd, String pathArg) {
        Path normRoot = root.toAbsolutePath().normalize();
        Path target = cwd.resolve(pathArg).toAbsolutePath().normalize();
        if (!target.startsWith(normRoot)) {
            throw new IllegalArgumentException("path outside repository: " + pathArg);
        }
        Path rel = normRoot.relativize(target);
        if (rel.getNameCount() == 0) {
            throw new IllegalArgumentException("invalid path: " + pathArg);
        }
        return rel.toString().replace(java.io.File.separatorChar, '/');
    }

    /**
     * Opens a repository whose root is already known (tests).
     */
    public static Repository openAt(Path root) {
        Path gd = root.resolve(".gitter");
        if (!Files.isDirectory(gd)) {
            throw new RepositoryNotFoundException("not a gitter repository: " + gd);
        }
        return new Repository(root.toAbsolutePath().normalize(), gd);
    }
}
