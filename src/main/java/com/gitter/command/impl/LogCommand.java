package com.gitter.command.impl;

import com.gitter.command.CommandContext;
import com.gitter.repo.CommitLog;
import com.gitter.repo.Repository;
import picocli.CommandLine.Command;

import java.io.IOException;
import java.util.List;

@Command(name = "log", description = "Show commit history (newest first)")
public final class LogCommand extends AbstractStubCommand {

    @Override
    public String name() {
        return "log";
    }

    @Override
    public int execute(CommandContext ctx) {
        try {
            Repository repo = Repository.open(ctx.cwd());
            List<CommitLog.Entry> entries = CommitLog.walkFirstParentNewestFirst(repo);
            if (entries.isEmpty()) {
                ctx.out().println("No commits yet — history is empty.");
                return 0;
            }
            for (CommitLog.Entry e : entries) {
                String msg = e.commit().message();
                int nl = msg.indexOf('\n');
                String line = nl < 0 ? msg : msg.substring(0, nl);
                ctx.out().println(e.id().substring(0, 12) + "  " + line);
            }
            return 0;
        } catch (IOException e) {
            ctx.err().println("log: " + e.getMessage());
            return 1;
        }
    }
}
