package com.gitter.object;

import com.gitter.repo.IndexEntry;
import com.gitter.repo.IndexRecord;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Builds nested tree objects from staged index entries and stores them in {@link ObjectStore}.
 */
public final class TreeBuilder {

    private static final String MODE_FILE = "100644";
    private static final String MODE_TREE = "40000";

    private TreeBuilder() {
    }

    /**
     * @return root tree object id
     */
    public static String buildAndStore(ObjectStore store, IndexRecord index) {
        if (index.entries().isEmpty()) {
            throw new IllegalArgumentException("cannot build tree from empty index");
        }
        DirNode root = new DirNode();
        for (IndexEntry e : index.entries()) {
            insert(root, e.path(), e.blobId());
        }
        return writeTree(store, root);
    }

    private static void insert(DirNode root, String path, String blobId) {
        String[] parts = path.split("/");
        DirNode cur = root;
        for (int i = 0; i < parts.length - 1; i++) {
            cur = cur.dirs.computeIfAbsent(parts[i], k -> new DirNode());
        }
        cur.blobs.put(parts[parts.length - 1], blobId);
    }

    private static String writeTree(ObjectStore store, DirNode node) {
        List<Tree.TreeEntry> entries = new ArrayList<>();
        for (Map.Entry<String, DirNode> d : node.dirs.entrySet()) {
            String subtreeId = writeTree(store, d.getValue());
            entries.add(new Tree.TreeEntry(MODE_TREE, d.getKey(), subtreeId));
        }
        for (Map.Entry<String, String> b : node.blobs.entrySet()) {
            entries.add(new Tree.TreeEntry(MODE_FILE, b.getKey(), b.getValue()));
        }
        Tree tree = new Tree(entries);
        return store.write(tree.canonicalBytes());
    }

    private static final class DirNode {
        private final Map<String, DirNode> dirs = new TreeMap<>();
        private final Map<String, String> blobs = new TreeMap<>();
    }
}
