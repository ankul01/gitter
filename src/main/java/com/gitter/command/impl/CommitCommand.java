package com.gitter.command.impl;

import com.gitter.command.CommandContext;
import picocli.CommandLine.Command;

@Command(name = "commit", description = "Record a snapshot")
public final class CommitCommand extends AbstractStubCommand {

    @Override
    public String name() {
        return "commit";
    }

    @Override
    public int execute(CommandContext ctx) {
        ctx.err().println("commit: not implemented");
        return 1;
    }
}
