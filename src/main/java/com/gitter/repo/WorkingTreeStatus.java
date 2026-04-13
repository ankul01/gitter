package com.gitter.repo;

import com.gitter.object.Blob;
import com.gitter.object.Commit;
import com.gitter.object.ObjectStore;
import com.gitter.object.Tree;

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

/**
 * Compares HEAD tree, index, and working tree files for {@link StatusCommand}.
 */
public final class WorkingTreeStatus {

    private WorkingTreeStatus() {
    }

    /**
     * @param stagedForCommit paths in index that differ from HEAD (or are new)
     * @param changesNotStaged working tree differs from index, or from HEAD when not in index
     */
    public record Result(List<String> stagedForCommit, List<String> changesNotStaged, boolean clean) {
    }

    public static Result analyze(Repository repo) throws IOException {
        Index idx = Index.loadOrEmpty(repo.gitterDir());
        Refs refs = repo.refs();
        ObjectStore store = repo.objectStore();

        String headCommit = refs.readHeadCommitId();

        Map<String, String> headBlobs = new HashMap<>();
        if (!headCommit.isEmpty()) {
            byte[] commitBytes = store.read(headCommit);
            Commit commit = Commit.decode(commitBytes);
            headBlobs.putAll(flattenTree(store, commit.treeId(), ""));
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

        Collections.sort(staged);
        Collections.sort(unstaged);
        boolean clean = staged.isEmpty() && unstaged.isEmpty();
        return new Result(staged, unstaged, clean);
    }

    private static Map<String, String> flattenTree(ObjectStore store, String treeId, String prefix) {
        Map<String, String> out = new HashMap<>();
        byte[] tbytes = store.read(treeId);
        Tree t = Tree.decode(tbytes);
        for (Tree.TreeEntry e : t.entries()) {
            String path = prefix.isEmpty() ? e.name() : prefix + "/" + e.name();
            if ("40000".equals(e.mode())) {
                out.putAll(flattenTree(store, e.objectId(), path));
            } else {
                out.put(path, e.objectId());
            }
        }
        return out;
    }
}
