package com.gitter.command.impl;

import com.gitter.command.CommandContext;
import com.gitter.error.LockException;
import com.gitter.object.Blob;
import com.gitter.repo.Index;
import com.gitter.repo.IndexEntry;
import com.gitter.repo.IndexRecord;
import com.gitter.repo.Repository;
import com.gitter.repo.RepositoryLock;
import picocli.CommandLine.Command;
import picocli.CommandLine.Parameters;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Command(name = "add", description = "Stage files for the next commit")
public final class AddCommand extends AbstractStubCommand {

    @Parameters(arity = "1..*", paramLabel = "PATH", description = "Paths to stage")
    List<String> paths;

    @Override
    public String name() {
        return "add";
    }

    @Override
    public int execute(CommandContext ctx) {
        List<String> toStage = paths == null ? List.of() : paths;
        if (toStage.isEmpty()) {
            ctx.err().println("add: at least one path is required");
            return 1;
        }
        try {
            Repository repo = Repository.open(ctx.cwd());
            try (RepositoryLock ignored = RepositoryLock.acquire(repo.gitterDir())) {
                Index idx = Index.loadOrEmpty(repo.gitterDir());
                List<IndexEntry> entries = new ArrayList<>(idx.data().entries());
                for (String pathArg : toStage) {
                    Path abs = ctx.cwd().resolve(pathArg).normalize();
                    if (!Files.isRegularFile(abs)) {
                        ctx.err().println("add: path not found or not a file: " + pathArg);
                        return 1;
                    }
                    String rel;
                    try {
                        rel = repo.toRepoRelativePath(ctx.cwd(), pathArg);
                    } catch (IllegalArgumentException e) {
                        ctx.err().println("add: " + e.getMessage());
                        return 1;
                    }
                    byte[] raw = Files.readAllBytes(abs);
                    Blob blob = new Blob(raw);
                    String blobId = repo.objectStore().write(blob.canonicalBytes());
                    entries.removeIf(e -> e.path().equals(rel));
                    entries.add(new IndexEntry(rel, blobId, 0));
                }
                entries.sort(Comparator.comparing(IndexEntry::path));
                idx.replace(new IndexRecord(1, List.copyOf(entries)));
                idx.save();
            }
            return 0;
        } catch (LockException e) {
            ctx.err().println(e.getMessage());
            return 1;
        } catch (UncheckedIOException e) {
            Throwable c = e.getCause();
            ctx.err().println("add: " + (c != null ? c.getMessage() : e.getMessage()));
            return 1;
        } catch (IOException e) {
            ctx.err().println("add: " + e.getMessage());
            return 1;
        }
    }
}
