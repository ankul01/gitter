package com.gitter.command.impl;

import com.gitter.command.CommandContext;
import com.gitter.error.LockException;
import com.gitter.error.RefNotFoundException;
import com.gitter.repo.CommitTrees;
import com.gitter.repo.Index;
import com.gitter.repo.IndexEntry;
import com.gitter.repo.IndexRecord;
import com.gitter.repo.Repository;
import com.gitter.repo.RepositoryLock;
import com.gitter.repo.RevisionResolver;
import picocli.CommandLine.Command;
import picocli.CommandLine.Parameters;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Mixed reset (default): moves {@code HEAD} branch to the target commit and replaces the index
 * with that commit's tree; working tree files are left unchanged ({@code research.md} §8).
 */
@Command(name = "reset", description = "Reset branch tip and index to a commit (mixed; working tree unchanged)")
public final class ResetCommand extends AbstractStubCommand {

    @Parameters(arity = "1", paramLabel = "REV", description = "Commit id (64 hex), branch name, HEAD, or HEAD~n")
    String revision;

    @Override
    public String name() {
        return "reset";
    }

    @Override
    public int execute(CommandContext ctx) {
        try {
            Repository repo = Repository.open(ctx.cwd());
            final String targetCommit;
            try {
                targetCommit = RevisionResolver.resolveCommit(revision, repo);
            } catch (RefNotFoundException e) {
                ctx.err().println("reset: " + e.getMessage());
                return 1;
            }
            try (RepositoryLock ignored = RepositoryLock.acquire(repo.gitterDir())) {
                Map<String, String> blobs = CommitTrees.flattenBlobsAtCommit(repo.objectStore(), targetCommit);
                List<IndexEntry> entries = new ArrayList<>();
                for (Map.Entry<String, String> e : blobs.entrySet()) {
                    entries.add(new IndexEntry(e.getKey(), e.getValue(), 0));
                }
                entries.sort(Comparator.comparing(IndexEntry::path));
                Index idx = Index.loadOrEmpty(repo.gitterDir());
                idx.replace(new IndexRecord(1, List.copyOf(entries)));
                idx.save();
                repo.refs().moveHeadBranchTo(targetCommit);
            }
            return 0;
        } catch (LockException e) {
            ctx.err().println(e.getMessage());
            return 1;
        } catch (UncheckedIOException e) {
            Throwable c = e.getCause();
            ctx.err().println("reset: " + (c != null ? c.getMessage() : e.getMessage()));
            return 1;
        } catch (IOException e) {
            ctx.err().println("reset: " + e.getMessage());
            return 1;
        }
    }
}
