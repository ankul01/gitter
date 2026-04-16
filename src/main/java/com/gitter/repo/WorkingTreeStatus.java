package com.gitter.repo;

import com.gitter.object.Blob;
import com.gitter.object.ObjectStore;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

/**
 * Compares HEAD tree, index, and working tree files for {@link com.gitter.command.impl.StatusCommand}.
 */
public final class WorkingTreeStatus {

    private WorkingTreeStatus() {
    }

    /**
     * @param stagedForCommit paths in index that differ from HEAD (or are new to the tree)
     * @param changesNotStaged  working tree differs from index, or from HEAD when not in index
     * @param untracked         files on disk that are neither in the index nor in HEAD
     */
    public record Result(
            List<String> stagedForCommit,
            List<String> changesNotStaged,
            List<String> untracked,
            boolean clean) {
    }

    public static Result analyze(Repository repo) throws IOException {
        Index idx = Index.loadOrEmpty(repo.gitterDir());
        Refs refs = repo.refs();
        ObjectStore store = repo.objectStore();

        String headCommit = refs.readHeadCommitId();

        Map<String, String> headBlobs = new HashMap<>();
        if (!headCommit.isEmpty()) {
            headBlobs.putAll(CommitTrees.flattenBlobsAtCommit(store, headCommit));
        }

        Set<String> indexPaths = new HashSet<>();
        Map<String, String> indexBlobByPath = new HashMap<>();
        for (IndexEntry e : idx.data().entries()) {
            indexPaths.add(e.path());
            indexBlobByPath.put(e.path(), e.blobId());
        }

        List<String> staged = new ArrayList<>();
        for (String p : indexPaths) {
            String ib = indexBlobByPath.get(p);
            String hb = headBlobs.get(p);
            if (hb == null || !hb.equals(ib)) {
                staged.add(p);
            }
        }

        List<String> unstaged = new ArrayList<>();
        for (String p : indexPaths) {
            Path file = repo.root().resolve(p);
            if (!Files.isRegularFile(file)) {
                unstaged.add(p);
                continue;
            }
            String workId = new Blob(Files.readAllBytes(file)).objectId();
            if (!workId.equals(indexBlobByPath.get(p))) {
                unstaged.add(p);
            }
        }
        for (Map.Entry<String, String> he : headBlobs.entrySet()) {
            if (indexPaths.contains(he.getKey())) {
                continue;
            }
            Path file = repo.root().resolve(he.getKey());
            if (Files.isRegularFile(file)) {
                String workId = new Blob(Files.readAllBytes(file)).objectId();
                if (!workId.equals(he.getValue())) {
                    unstaged.add(he.getKey());
                }
            }
        }

        Path root = repo.root().toAbsolutePath().normalize();
        Path gitterAbs = repo.gitterDir().toAbsolutePath().normalize();
        List<String> untracked = new ArrayList<>();
        if (Files.isDirectory(root)) {
            try (Stream<Path> walk = Files.walk(root)) {
                List<Path> files = walk.filter(Files::isRegularFile).toList();
                for (Path path : files) {
                    Path abs = path.toAbsolutePath().normalize();
                    if (abs.startsWith(gitterAbs)) {
                        continue;
                    }
                    String rel = root.relativize(abs).toString().replace(File.separatorChar, '/');
                    if (!indexPaths.contains(rel) && !headBlobs.containsKey(rel)) {
                        untracked.add(rel);
                    }
                }
            }
        }

        Collections.sort(staged);
        Collections.sort(unstaged);
        Collections.sort(untracked);
        boolean clean = staged.isEmpty() && unstaged.isEmpty() && untracked.isEmpty();
        return new Result(staged, unstaged, untracked, clean);
    }
}
