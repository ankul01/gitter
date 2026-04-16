package com.gitter.object;

import com.gitter.error.InvalidObjectException;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/**
 * Loose object read/write under {@code .gitter/objects/aa/bb…}.
 */
public final class ObjectStore {

    private final Path objectsDir;

    public ObjectStore(Path gitterDir) {
        this.objectsDir = gitterDir.resolve("objects");
    }

    public Path objectsDir() {
        return objectsDir;
    }

    /**
     * Writes canonical object bytes and returns the object id.
     */
    public String write(byte[] canonicalObjectBytes) {
        String id = Hashing.objectId(canonicalObjectBytes);
        Path path = pathForId(id);
        try {
            Files.createDirectories(path.getParent());
            Files.write(path, canonicalObjectBytes, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return id;
    }

    /**
     * Reads raw object bytes for the given id.
     */
    public byte[] read(String objectId) {
        if (!Hashing.isValidObjectId(objectId)) {
            throw new InvalidObjectException("invalid object id: " + objectId);
        }
        Path path = pathForId(objectId);
        try {
            if (!Files.isRegularFile(path)) {
                throw new InvalidObjectException("missing object: " + objectId);
            }
            byte[] bytes = Files.readAllBytes(path);
            String actual = Hashing.objectId(bytes);
            if (!actual.equals(objectId)) {
                throw new InvalidObjectException(
                        "object corrupt: id mismatch for " + objectId + " (stored hash " + actual + ")");
            }
            return bytes;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public Path pathForId(String objectId) {
        String prefix = objectId.substring(0, 2);
        String suffix = objectId.substring(2);
        return objectsDir.resolve(prefix).resolve(suffix);
    }
}
