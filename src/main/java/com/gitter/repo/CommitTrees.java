package com.gitter.repo;

import com.gitter.object.Commit;
import com.gitter.object.ObjectStore;
import com.gitter.object.Tree;

import java.util.HashMap;
import java.util.Map;

/**
 * Maps repository-relative paths to blob ids for a given commit (walks root tree).
 */
public final class CommitTrees {

    private CommitTrees() {
    }

    /**
     * All blob paths under the commit's root tree (POSIX-style paths, {@code /} separators).
     */
    public static Map<String, String> flattenBlobsAtCommit(ObjectStore store, String commitId) {
        byte[] commitBytes = store.read(commitId);
        Commit commit = Commit.decode(commitBytes);
        return flattenTree(store, commit.treeId(), "");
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
