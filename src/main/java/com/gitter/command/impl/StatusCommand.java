package com.gitter.command.impl;

import com.gitter.command.CommandContext;
import com.gitter.repo.Repository;
import com.gitter.repo.WorkingTreeStatus;
import picocli.CommandLine.Command;

import java.io.IOException;

@Command(name = "status", description = "Show working tree and staging area")
public final class StatusCommand extends AbstractStubCommand {

    @Override
    public String name() {
        return "status";
    }

    @Override
    public int execute(CommandContext ctx) {
        try {
            Repository repo = Repository.open(ctx.cwd());
            WorkingTreeStatus.Result r = WorkingTreeStatus.analyze(repo);
            if (r.clean()) {
                ctx.out().println("nothing to commit, working tree clean");
            } else {
                if (!r.stagedForCommit().isEmpty()) {
                    ctx.out().println("Staged changes:");
                    for (String p : r.stagedForCommit()) {
                        ctx.out().println("  " + p);
                    }
                }
                if (!r.changesNotStaged().isEmpty()) {
                    ctx.out().println("Changes not staged for commit:");
                    for (String p : r.changesNotStaged()) {
                        ctx.out().println("  " + p);
                    }
                }
                if (!r.untracked().isEmpty()) {
                    ctx.out().println("Untracked files:");
                    for (String p : r.untracked()) {
                        ctx.out().println("  " + p);
                    }
                }
            }
            return 0;
        } catch (IOException e) {
            ctx.err().println("status: " + e.getMessage());
            return 1;
        }
    }
}
