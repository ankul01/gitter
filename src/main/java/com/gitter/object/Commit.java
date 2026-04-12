package com.gitter.object;

import java.nio.charset.StandardCharsets;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Commit object: tree, parents, author/committer, message body.
 */
public record Commit(
        String treeId,
        List<String> parentIds,
        Signature author,
        Signature committer,
        String message) {

    public Commit {
        Objects.requireNonNull(treeId, "treeId");
        parentIds = List.copyOf(parentIds);
        Objects.requireNonNull(author, "author");
        Objects.requireNonNull(committer, "committer");
        Objects.requireNonNull(message, "message");
    }

    public byte[] canonicalBytes() {
        StringBuilder sb = new StringBuilder();
        sb.append("tree ").append(treeId).append('\n');
        for (String p : parentIds) {
            sb.append("parent ").append(p).append('\n');
        }
        sb.append("author ").append(author.toGitLine()).append('\n');
        sb.append("committer ").append(committer.toGitLine()).append('\n');
        sb.append('\n').append(message);
        byte[] body = sb.toString().getBytes(StandardCharsets.UTF_8);
        String header = "commit " + body.length + "\0";
        byte[] head = header.getBytes(StandardCharsets.UTF_8);
        byte[] out = new byte[head.length + body.length];
        System.arraycopy(head, 0, out, 0, head.length);
        System.arraycopy(body, 0, out, head.length, body.length);
        return out;
    }

    public String objectId() {
        return Hashing.objectId(canonicalBytes());
    }

    /**
     * Parses commit object bytes (after verifying type header).
     */
    public static Commit decode(byte[] canonicalObjectBytes) {
        int nul = indexOfNul(canonicalObjectBytes);
        if (nul < 0) {
            throw new IllegalArgumentException("invalid commit object");
        }
        String header = new String(canonicalObjectBytes, 0, nul, StandardCharsets.UTF_8);
        if (!header.startsWith("commit ")) {
            throw new IllegalArgumentException("invalid commit object header");
        }
        int declared = Integer.parseInt(header.substring(7));
        byte[] bodyBytes = java.util.Arrays.copyOfRange(canonicalObjectBytes, nul + 1, canonicalObjectBytes.length);
        if (bodyBytes.length != declared) {
            throw new IllegalArgumentException("invalid commit object: size mismatch");
        }
        String body = new String(bodyBytes, StandardCharsets.UTF_8);
        String[] lines = body.split("\n", -1);
        int i = 0;
        String treeId = null;
        List<String> parents = new ArrayList<>();
        Signature author = null;
        Signature committer = null;
        while (i < lines.length && !lines[i].isEmpty()) {
            String line = lines[i];
            if (line.startsWith("tree ")) {
                treeId = line.substring(5).trim();
            } else if (line.startsWith("parent ")) {
                parents.add(line.substring(7).trim());
            } else if (line.startsWith("author ")) {
                author = parseSignatureLine(line.substring(7));
            } else if (line.startsWith("committer ")) {
                committer = parseSignatureLine(line.substring(10));
            }
            i++;
        }
        if (treeId == null || author == null || committer == null) {
            throw new IllegalArgumentException("incomplete commit object");
        }
        i++;
        StringBuilder msg = new StringBuilder();
        for (; i < lines.length; i++) {
            if (!msg.isEmpty()) {
                msg.append('\n');
            }
            msg.append(lines[i]);
        }
        return new Commit(treeId, parents, author, committer, msg.toString());
    }

    private static Signature parseSignatureLine(String rest) {
        int gt = rest.lastIndexOf('>');
        if (gt < 0) {
            throw new IllegalArgumentException("bad signature line");
        }
        int emailStart = rest.indexOf('<');
        String name = rest.substring(0, emailStart).trim();
        String email = rest.substring(emailStart + 1, gt).trim();
        String tail = rest.substring(gt + 1).trim();
        String[] parts = tail.split(" ");
        long epoch = Long.parseLong(parts[0]);
        ZoneOffset offset = parseGitOffset(parts[1]);
        return new Signature(new Person(name, email), epoch, offset);
    }

    private static int indexOfNul(byte[] bytes) {
        for (int j = 0; j < bytes.length; j++) {
            if (bytes[j] == 0) {
                return j;
            }
        }
        return -1;
    }

    /**
     * Parses Git {@code ±HHMM} offset (e.g. {@code +0530}).
     */
    static ZoneOffset parseGitOffset(String s) {
        if (s.length() != 5 || (s.charAt(0) != '+' && s.charAt(0) != '-')) {
            throw new IllegalArgumentException("bad timezone offset: " + s);
        }
        int sign = s.charAt(0) == '+' ? 1 : -1;
        int hours = Integer.parseInt(s.substring(1, 3));
        int minutes = Integer.parseInt(s.substring(3, 5));
        return ZoneOffset.ofTotalSeconds(sign * (hours * 3600 + minutes * 60));
    }
}
