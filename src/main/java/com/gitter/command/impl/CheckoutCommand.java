package com.gitter.command.impl;

import com.gitter.command.CommandContext;
import com.gitter.error.LockException;
import com.gitter.error.RefNotFoundException;
import com.gitter.object.Blob;
import com.gitter.repo.CommitTrees;
import com.gitter.repo.Index;
import com.gitter.repo.IndexEntry;
import com.gitter.repo.IndexRecord;
import com.gitter.repo.Repository;
import com.gitter.repo.RepositoryLock;
import com.gitter.repo.Refs;
import com.gitter.repo.RevisionResolver;
import com.gitter.repo.TreeMaterializer;
import com.gitter.repo.WorkingTreeStatus;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@Command(name = "checkout", description = "Switch branches or restore paths")
public final class CheckoutCommand extends AbstractStubCommand {

    @Option(names = "-b", paramLabel = "BRANCH", description = "Create and switch to a new branch")
    String newBranch;

    @Parameters(arity = "0..1", paramLabel = "TARGET", description = "Branch name or file path")
    String target;

    @Override
    public String name() {
        return "checkout";
    }

    @Override
    public int execute(CommandContext ctx) {
        String createBranch = newBranch == null ? null : newBranch.trim();
        String arg = target == null ? null : target.trim();

        if (createBranch != null && !createBranch.isEmpty()) {
            if (arg != null && !arg.isEmpty()) {
                ctx.err().println("checkout: too many arguments");
                return 1;
            }
            return createBranch(ctx, createBranch);
        }
        if (arg == null || arg.isEmpty()) {
            ctx.err().println("checkout: missing branch or path");
            return 1;
        }
        return switchBranchOrRestorePath(ctx, arg);
    }

    private static int createBranch(CommandContext ctx, String branchName) {
        if (!RevisionResolver.isValidBranchName(branchName)) {
            ctx.err().println("checkout: invalid branch name: " + branchName);
            return 1;
        }
        try {
            Repository repo = Repository.open(ctx.cwd());
            try (RepositoryLock ignored = RepositoryLock.acquire(repo.gitterDir())) {
                Refs refs = repo.refs();
                if (refs.branchRefExists(branchName)) {
                    ctx.err().println("a branch named '" + branchName + "' already exists");
                    return 1;
                }
                String tip = refs.readHeadCommitId();
                refs.writeBranch(branchName, tip);
                refs.writeHeadSymbolic("refs/heads/" + branchName);
            }
            ctx.out().println("Switched to a new branch '" + branchName + "'");
            return 0;
        } catch (LockException e) {
            ctx.err().println(e.getMessage());
            return 1;
        } catch (IOException e) {
            ctx.err().println("checkout: " + e.getMessage());
            return 1;
        }
    }

    private static int switchBranchOrRestorePath(CommandContext ctx, String arg) {
        try {
            Repository repo = Repository.open(ctx.cwd());
            Refs refs = repo.refs();
            if (refs.branchRefExists(arg)) {
                return switchBranch(ctx, repo, arg);
            }
            return restorePath(ctx, repo, arg);
        } catch (LockException e) {
            ctx.err().println(e.getMessage());
            return 1;
        } catch (UncheckedIOException e) {
            Throwable c = e.getCause();
            ctx.err().println("checkout: " + (c != null ? c.getMessage() : e.getMessage()));
            return 1;
        } catch (IOException e) {
            ctx.err().println("checkout: " + e.getMessage());
            return 1;
        }
    }

    private static int switchBranch(CommandContext ctx, Repository repo, String branchName) throws IOException {
        try (RepositoryLock ignored = RepositoryLock.acquire(repo.gitterDir())) {
            WorkingTreeStatus.Result st = WorkingTreeStatus.analyze(repo);
            if (!st.stagedForCommit().isEmpty() || !st.changesNotStaged().isEmpty()) {
                ctx.err().println(
                        "checkout: local changes would be overwritten; commit or reset your changes first");
                return 1;
            }
            Refs refs = repo.refs();
            String oldTip = refs.readHeadCommitId();
            String newTip;
            try {
                newTip = refs.readRef("refs/heads/" + branchName);
            } catch (RefNotFoundException e) {
                ctx.err().println(branchName + " does not exist");
                return 1;
            }
            refs.writeHeadSymbolic("refs/heads/" + branchName);
            TreeMaterializer.syncWorkingTree(repo, oldTip, newTip);

            Index idx = Index.loadOrEmpty(repo.gitterDir());
            if (newTip.isEmpty()) {
                idx.replace(IndexRecord.empty());
            } else {
                Map<String, String> blobs = CommitTrees.flattenBlobsAtCommit(repo.objectStore(), newTip);
                List<IndexEntry> entries = new ArrayList<>();
                for (Map.Entry<String, String> e : blobs.entrySet()) {
                    entries.add(new IndexEntry(e.getKey(), e.getValue(), 0));
                }
                entries.sort(Comparator.comparing(IndexEntry::path));
                idx.replace(new IndexRecord(1, List.copyOf(entries)));
            }
            idx.save();
        }
        ctx.out().println("Switched to branch '" + branchName + "'");
        return 0;
    }

    private static int restorePath(CommandContext ctx, Repository repo, String pathArg) throws IOException {
        String rel;
        try {
            rel = repo.toRepoRelativePath(ctx.cwd(), pathArg);
        } catch (IllegalArgumentException e) {
            ctx.err().println("checkout: " + e.getMessage());
            return 1;
        }
        try (RepositoryLock ignored = RepositoryLock.acquire(repo.gitterDir())) {
            Refs refs = repo.refs();
            String headCommit = refs.readHeadCommitId();
            if (headCommit.isEmpty()) {
                Path absPath = repo.root().resolve(rel);
                if (RevisionResolver.isValidBranchName(pathArg) && !Files.isRegularFile(absPath)) {
                    ctx.err().println(pathArg + " does not exist");
                } else {
                    ctx.err().println("checkout: no commits yet on this branch");
                }
                return 1;
            }
            Map<String, String> blobs = CommitTrees.flattenBlobsAtCommit(repo.objectStore(), headCommit);
            String blobId = blobs.get(rel);
            if (blobId == null) {
                if (RevisionResolver.isValidBranchName(pathArg)) {
                    ctx.err().println(pathArg + " does not exist");
                } else {
                    ctx.err().println("checkout: path not in HEAD: " + rel);
                }
                return 1;
            }
            byte[] canon = repo.objectStore().read(blobId);
            Blob blob = Blob.decode(canon);
            Path abs = repo.root().resolve(rel);
            Files.createDirectories(abs.getParent());
            Files.write(abs, blob.content());

            Index idx = Index.loadOrEmpty(repo.gitterDir());
            List<IndexEntry> entries = new ArrayList<>(idx.data().entries());
            entries.removeIf(e -> e.path().equals(rel));
            entries.add(new IndexEntry(rel, blobId, 0));
            entries.sort(Comparator.comparing(IndexEntry::path));
            idx.replace(new IndexRecord(1, List.copyOf(entries)));
            idx.save();
        }
        ctx.out().println("Updated 1 path from HEAD");
        return 0;
    }
}
