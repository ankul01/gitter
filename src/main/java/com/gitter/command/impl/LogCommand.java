package com.gitter.command.impl;

import com.gitter.command.CommandContext;
import picocli.CommandLine.Command;

@Command(name = "log", description = "Show commit history")
public final class LogCommand extends AbstractStubCommand {

    @Override
    public String name() {
        return "log";
    }

    @Override
    public int execute(CommandContext ctx) {
        ctx.err().println("log: not implemented");
        return 1;
    }
}
