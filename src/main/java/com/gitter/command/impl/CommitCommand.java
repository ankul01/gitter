package com.gitter.command.impl;

import com.gitter.command.CommandContext;
import com.gitter.error.LockException;
import com.gitter.object.Commit;
import com.gitter.object.TreeBuilder;
import com.gitter.repo.Index;
import com.gitter.repo.IndexRecord;
import com.gitter.repo.Refs;
import com.gitter.repo.Repository;
import com.gitter.repo.RepositoryLock;
import com.gitter.repo.UserIdentity;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;

@Command(name = "commit", description = "Record a snapshot")
public final class CommitCommand extends AbstractStubCommand {

    @Option(names = {"-m", "--message"}, required = true, description = "Commit message")
    String message;

    @Override
    public String name() {
        return "commit";
    }

    @Override
    public int execute(CommandContext ctx) {
        String msg = message == null ? "" : message.trim();
        if (msg.isEmpty()) {
            ctx.err().println("commit: empty message");
            return 1;
        }
        try {
            Repository repo = Repository.open(ctx.cwd());
            try (RepositoryLock ignored = RepositoryLock.acquire(repo.gitterDir())) {
                Index idx = Index.loadOrEmpty(repo.gitterDir());
                if (idx.data().entries().isEmpty()) {
                    ctx.err().println("commit: nothing staged");
                    return 1;
                }
                String treeId = TreeBuilder.buildAndStore(repo.objectStore(), idx.data());
                Refs refs = repo.refs();
                String parent = refs.readHeadCommitId();
                List<String> parents = parent.isEmpty() ? List.of() : List.of(parent);
                var sig = UserIdentity.signatureNow();
                Commit commit = new Commit(treeId, parents, sig, sig, msg);
                byte[] raw = commit.canonicalBytes();
                String commitId = commit.objectId();
                repo.objectStore().write(raw);
                updateBranchTipFromHead(refs, commitId);
                idx.replace(IndexRecord.empty());
                idx.save();
                ctx.out().println("Committed " + commitId);
                return 0;
            }
        } catch (LockException e) {
            ctx.err().println(e.getMessage());
            return 1;
        } catch (IllegalArgumentException e) {
            ctx.err().println("commit: " + e.getMessage());
            return 1;
        } catch (UncheckedIOException e) {
            Throwable c = e.getCause();
            ctx.err().println("commit: " + (c != null ? c.getMessage() : e.getMessage()));
            return 1;
        } catch (IOException e) {
            ctx.err().println("commit: " + e.getMessage());
            return 1;
        }
    }

    private static void updateBranchTipFromHead(Refs refs, String commitId) throws IOException {
        String head = refs.readHead();
        if (head.startsWith("ref: ")) {
            String refPath = head.substring(5).trim();
            if (!refPath.startsWith("refs/heads/")) {
                throw new IOException("unsupported HEAD ref: " + refPath);
            }
            String branch = refPath.substring("refs/heads/".length());
            refs.writeBranch(branch, commitId);
            return;
        }
        refs.writeHeadDetached(commitId);
    }
}
