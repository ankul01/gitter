package com.gitter.repo;

import com.gitter.error.InvalidObjectException;
import com.gitter.error.RefNotFoundException;
import com.gitter.object.Commit;
import com.gitter.object.Hashing;
import com.gitter.object.ObjectStore;

import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Resolves a user revision string to a commit object id (64-hex, branch name, {@code HEAD}, or {@code HEAD~n}).
 */
public final class RevisionResolver {

    private static final Pattern HEAD_TILDE = Pattern.compile("^HEAD~(\\d+)$", Pattern.CASE_INSENSITIVE);

    private RevisionResolver() {
    }

    /**
     * @param rev 64-hex commit id, branch name, {@code HEAD}, or {@code HEAD~n}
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

        if ("HEAD".equalsIgnoreCase(s)) {
            String id = refs.readHeadCommitId();
            if (id.isEmpty() || !isCommit(store, id)) {
                throw new RefNotFoundException("unknown ref: " + rev);
            }
            return id;
        }

        Matcher headTilde = HEAD_TILDE.matcher(s);
        if (headTilde.matches()) {
            int n = Integer.parseInt(headTilde.group(1));
            String tip = refs.readHeadCommitId();
            if (tip.isEmpty() || !isCommit(store, tip)) {
                throw new RefNotFoundException("unknown ref: " + rev);
            }
            if (n == 0) {
                return tip;
            }
            return ancestorFirstParent(store, tip, n);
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

    /**
     * @param n number of first-parent steps ({@code HEAD~1} is the immediate parent)
     */
    private static String ancestorFirstParent(ObjectStore store, String tip, int n) throws IOException {
        String current = tip;
        for (int i = 0; i < n; i++) {
            Commit c = Commit.decode(store.read(current));
            if (c.parentIds().isEmpty()) {
                throw new RefNotFoundException("unknown ref: HEAD~" + n);
            }
            current = c.parentIds().get(0);
        }
        return current;
    }

    /**
     * Branch names allowed for {@code refs/heads/*} (conservative, path-safe).
     */
    public static boolean isValidBranchName(String name) {
        return isSafeBranchToken(name);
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
        } catch (InvalidObjectException | IllegalArgumentException e) {
            return false;
        }
    }
}
