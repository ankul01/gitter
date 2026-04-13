package com.gitter.repo;

import com.gitter.object.Commit;
import com.gitter.object.ObjectStore;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Walks commit objects from the current {@code HEAD} tip along the first-parent chain.
 */
public final class CommitLog {

    public record Entry(String id, Commit commit) {
    }

    private CommitLog() {
    }

    /**
     * Returns commits in <strong>newest-first</strong> order (tip, then first parent, …).
     * Empty list when {@code HEAD} has no commit (unborn branch).
     */
    public static List<Entry> walkFirstParentNewestFirst(Repository repo) throws IOException {
        String id = repo.refs().readHeadCommitId();
        if (id == null || id.isEmpty()) {
            return List.of();
        }
        ObjectStore store = repo.objectStore();
        List<Entry> out = new ArrayList<>();
        String current = id;
        while (!current.isEmpty()) {
            Commit commit = Commit.decode(store.read(current));
            out.add(new Entry(current, commit));
            if (commit.parentIds().isEmpty()) {
                break;
            }
            current = commit.parentIds().get(0);
        }
        return List.copyOf(out);
    }
}
