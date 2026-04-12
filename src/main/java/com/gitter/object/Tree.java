package com.gitter.object;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Directory listing. Canonical encoding: one line per entry, UTF-8,
 * {@code <mode> <name> <64-hex-id>}, sorted by {@code name} (Unicode string order).
 */
public record Tree(List<TreeEntry> entries) {

    public Tree {
        List<TreeEntry> sorted = new ArrayList<>(entries);
        sorted.sort(Comparator.comparing(TreeEntry::name));
        entries = List.copyOf(sorted);
    }

    public byte[] canonicalBytes() {
        StringBuilder sb = new StringBuilder();
        for (TreeEntry e : entries) {
            if (!Hashing.isValidObjectId(e.objectId())) {
                throw new IllegalArgumentException("invalid object id in tree entry: " + e.name());
            }
            sb.append(e.mode()).append(' ').append(e.name()).append(' ').append(e.objectId()).append('\n');
        }
        byte[] body = sb.toString().getBytes(StandardCharsets.UTF_8);
        String header = "tree " + body.length + "\0";
        byte[] head = header.getBytes(StandardCharsets.UTF_8);
        byte[] out = new byte[head.length + body.length];
        System.arraycopy(head, 0, out, 0, head.length);
        System.arraycopy(body, 0, out, head.length, body.length);
        return out;
    }

    public String objectId() {
        return Hashing.objectId(canonicalBytes());
    }

    public static Tree decode(byte[] canonicalObjectBytes) {
        int nul = indexOfNul(canonicalObjectBytes);
        if (nul < 0) {
            throw new IllegalArgumentException("invalid tree object: missing nul after header");
        }
        String header = new String(canonicalObjectBytes, 0, nul, StandardCharsets.UTF_8);
        if (!header.startsWith("tree ")) {
            throw new IllegalArgumentException("invalid tree object: bad header");
        }
        int declared = Integer.parseInt(header.substring(5));
        byte[] bodyBytes = java.util.Arrays.copyOfRange(canonicalObjectBytes, nul + 1, canonicalObjectBytes.length);
        if (bodyBytes.length != declared) {
            throw new IllegalArgumentException("invalid tree object: size mismatch");
        }
        String body = new String(bodyBytes, StandardCharsets.UTF_8);
        List<TreeEntry> list = new ArrayList<>();
        for (String line : body.split("\n", -1)) {
            if (line.isEmpty()) {
                continue;
            }
            int sp1 = line.indexOf(' ');
            int sp2 = line.indexOf(' ', sp1 + 1);
            if (sp1 < 0 || sp2 < 0) {
                throw new IllegalArgumentException("invalid tree line: " + line);
            }
            String mode = line.substring(0, sp1);
            String name = line.substring(sp1 + 1, sp2);
            String id = line.substring(sp2 + 1);
            list.add(new TreeEntry(mode, name, id));
        }
        return new Tree(list);
    }

    private static int indexOfNul(byte[] bytes) {
        for (int i = 0; i < bytes.length; i++) {
            if (bytes[i] == 0) {
                return i;
            }
        }
        return -1;
    }

    public record TreeEntry(String mode, String name, String objectId) {

        public TreeEntry {
            Objects.requireNonNull(mode, "mode");
            Objects.requireNonNull(name, "name");
            Objects.requireNonNull(objectId, "objectId");
        }
    }
}
