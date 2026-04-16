package com.gitter.repo;

import com.gitter.object.Blob;
import com.gitter.object.ObjectStore;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/**
 * Writes trees from the object store into the working directory (checkout / branch switch).
 */
public final class TreeMaterializer {

    private TreeMaterializer() {
    }

    /**
     * Updates the working tree from {@code fromCommitId} layout to {@code toCommitId} layout.
     * Paths present in the old tree but not the new tree are deleted; paths in the new tree are written.
     *
     * @param fromCommitId may be empty (no prior tree)
     * @param toCommitId   may be empty (empty tree)
     */
    public static void syncWorkingTree(Repository repo, String fromCommitId, String toCommitId) throws IOException {
        ObjectStore store = repo.objectStore();
        Path root = repo.root();
        Path gitterAbs = repo.gitterDir().toAbsolutePath().normalize();

        Map<String, String> fromBlobs =
                fromCommitId.isEmpty() ? Map.of() : CommitTrees.flattenBlobsAtCommit(store, fromCommitId);
        Map<String, String> toBlobs =
                toCommitId.isEmpty() ? Map.of() : CommitTrees.flattenBlobsAtCommit(store, toCommitId);

        for (String p : fromBlobs.keySet()) {
            if (!toBlobs.containsKey(p)) {
                Path f = root.resolve(p);
                if (Files.isRegularFile(f)) {
                    Files.delete(f);
                }
            }
        }
        for (Map.Entry<String, String> e : toBlobs.entrySet()) {
            Path target = root.resolve(e.getKey()).normalize();
            if (!target.startsWith(root.normalize())) {
                throw new IOException("path escapes repository: " + e.getKey());
            }
            if (target.startsWith(gitterAbs)) {
                continue;
            }
            Files.createDirectories(target.getParent());
            byte[] canon = store.read(e.getValue());
            Blob blob = Blob.decode(canon);
            Files.write(target, blob.content());
        }
    }
}
