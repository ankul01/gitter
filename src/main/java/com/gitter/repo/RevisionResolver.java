package com.gitter.repo;

import com.gitter.error.RefNotFoundException;
import com.gitter.object.Commit;
import com.gitter.object.Hashing;
import com.gitter.object.ObjectStore;

import java.io.IOException;

/**
 * Resolves a user revision string to a commit object id (64-hex or branch name).
 */
public final class RevisionResolver {

    private RevisionResolver() {
    }

    /**
     * @param rev 64-hex commit id or branch name (e.g. {@code main})
     * @return resolved commit id
     * @throws RefNotFoundException if the revision cannot be resolved to an existing commit
     */
    public static String resolveCommit(String rev, Repository repo) throws IOException {
        String s = rev == null ? "" : rev.trim();
        if (s.isEmpty()) {
            throw new RefNotFoundException("unknown ref: (empty)");
        }
        ObjectStore store = repo.objectStore();
        Refs refs = repo.refs();

        if (Hashing.isValidObjectId(s)) {
            if (isCommit(store, s)) {
                return s;
            }
            throw new RefNotFoundException("unknown ref: " + rev);
        }

        if (isSafeBranchToken(s)) {
            try {
                String id = refs.readRef("refs/heads/" + s);
                if (!id.isEmpty() && isCommit(store, id)) {
                    return id;
                }
            } catch (RefNotFoundException ignored) {
                // fall through
            }
        }

        throw new RefNotFoundException("unknown ref: " + rev);
    }

    private static boolean isSafeBranchToken(String name) {
        if (name.isEmpty() || name.startsWith(".") || name.contains("..")) {
            return false;
        }
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            if (!(c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z' || c >= '0' && c <= '9' || c == '.' || c == '_' || c == '-')) {
                return false;
            }
        }
        return true;
    }

    private static boolean isCommit(ObjectStore store, String id) {
        try {
            Commit.decode(store.read(id));
            return true;
        } catch (RuntimeException e) {
            return false;
        }
    }
}
