package com.gitter.repo;

import com.gitter.error.RefNotFoundException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Reads and writes {@code HEAD} and {@code refs/heads/*}.
 */
public final class Refs {

    private final Path gitterDir;

    public Refs(Path gitterDir) {
        this.gitterDir = gitterDir;
    }

    public Path gitterDir() {
        return gitterDir;
    }

    /**
     * Raw {@code HEAD} contents (symbolic ref line or detached commit id).
     */
    public String readHead() throws IOException {
        Path head = gitterDir.resolve("HEAD");
        if (!Files.isRegularFile(head)) {
            throw new RefNotFoundException("HEAD not found");
        }
        return Files.readString(head, StandardCharsets.UTF_8).trim();
    }

    /**
     * Resolves {@code HEAD} to a 64-hex commit id, following one symbolic ref.
     */
    public String readHeadCommitId() throws IOException {
        String head = readHead();
        if (head.startsWith("ref: ")) {
            String ref = head.substring(5).trim();
            return readRef(ref);
        }
        return head;
    }

    /**
     * Reads a ref path relative to the repository (e.g. {@code refs/heads/main}).
     */
    public String readRef(String refPath) throws IOException {
        Path p = gitterDir.resolve(refPath);
        if (!Files.isRegularFile(p)) {
            throw new RefNotFoundException("ref not found: " + refPath);
        }
        return Files.readString(p, StandardCharsets.UTF_8).trim();
    }

    public void writeHeadSymbolic(String refPath) throws IOException {
        Path head = gitterDir.resolve("HEAD");
        Files.createDirectories(head.getParent());
        Files.writeString(head, "ref: " + refPath + "\n", StandardCharsets.UTF_8);
    }

    public void writeHeadDetached(String commitId) throws IOException {
        Path head = gitterDir.resolve("HEAD");
        Files.createDirectories(head.getParent());
        Files.writeString(head, commitId + "\n", StandardCharsets.UTF_8);
    }

    public void writeBranch(String branchName, String commitId) throws IOException {
        Path p = gitterDir.resolve("refs/heads").resolve(branchName);
        Files.createDirectories(p.getParent());
        Files.writeString(p, commitId + "\n", StandardCharsets.UTF_8);
    }

    /**
     * @return {@code true} if {@code refs/heads/<branchName>} exists (may point at an empty / unborn tip).
     */
    public boolean branchRefExists(String branchName) {
        Path p = gitterDir.resolve("refs/heads").resolve(branchName);
        return Files.isRegularFile(p);
    }

    /**
     * Points the current {@code HEAD} branch (or detached {@code HEAD}) at {@code commitId}.
     */
    public void moveHeadBranchTo(String commitId) throws IOException {
        String head = readHead();
        if (head.startsWith("ref: ")) {
            String refPath = head.substring(5).trim();
            if (!refPath.startsWith("refs/heads/")) {
                throw new IOException("unsupported HEAD ref: " + refPath);
            }
            String branch = refPath.substring("refs/heads/".length());
            writeBranch(branch, commitId);
            return;
        }
        writeHeadDetached(commitId);
    }
}
