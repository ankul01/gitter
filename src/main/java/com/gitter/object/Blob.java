package com.gitter.object;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**
 * File snapshot. Canonical bytes: Git-style {@code blob <size>\\0} + raw content.
 */
public record Blob(byte[] content) {

    public Blob {
        content = Arrays.copyOf(content, content.length);
    }

    /**
     * Canonical object bytes hashed for storage (see {@link Hashing#objectId(byte[])}).
     */
    public byte[] canonicalBytes() {
        String header = "blob " + content.length + "\0";
        byte[] h = header.getBytes(StandardCharsets.UTF_8);
        byte[] out = Arrays.copyOf(h, h.length + content.length);
        System.arraycopy(content, 0, out, h.length, content.length);
        return out;
    }

    public String objectId() {
        return Hashing.objectId(canonicalBytes());
    }

    /**
     * Parses canonical blob bytes after the object header.
     */
    public static Blob decode(byte[] canonicalObjectBytes) {
        int nul = indexOfNul(canonicalObjectBytes);
        if (nul < 0) {
            throw new IllegalArgumentException("invalid blob object: missing nul after header");
        }
        String header = new String(canonicalObjectBytes, 0, nul, StandardCharsets.UTF_8);
        if (!header.startsWith("blob ")) {
            throw new IllegalArgumentException("invalid blob object: bad header");
        }
        int size = Integer.parseInt(header.substring(5));
        byte[] body = Arrays.copyOfRange(canonicalObjectBytes, nul + 1, canonicalObjectBytes.length);
        if (body.length != size) {
            throw new IllegalArgumentException("invalid blob object: size mismatch");
        }
        return new Blob(body);
    }

    private static int indexOfNul(byte[] bytes) {
        for (int i = 0; i < bytes.length; i++) {
            if (bytes[i] == 0) {
                return i;
            }
        }
        return -1;
    }
}
