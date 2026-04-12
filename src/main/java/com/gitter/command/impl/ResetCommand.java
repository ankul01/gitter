package com.gitter.command.impl;

import com.gitter.command.CommandContext;
import picocli.CommandLine.Command;

@Command(name = "reset", description = "Reset branch and staging area")
public final class ResetCommand extends AbstractStubCommand {

    @Override
    public String name() {
        return "reset";
    }

    @Override
    public int execute(CommandContext ctx) {
        ctx.err().println("reset: not implemented");
        return 1;
    }
}
