package com.gitter.command.impl;

import com.gitter.command.CommandContext;
import picocli.CommandLine.Command;

@Command(name = "status", description = "Show working tree and staging area")
public final class StatusCommand extends AbstractStubCommand {

    @Override
    public String name() {
        return "status";
    }

    @Override
    public int execute(CommandContext ctx) {
        ctx.err().println("status: not implemented");
        return 1;
    }
}
