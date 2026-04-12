package com.gitter.command.impl;

import com.gitter.command.CommandContext;
import picocli.CommandLine.Command;

/**
 * Lists the eight supported commands (stub until US2 expands help text).
 */
@Command(name = "help", description = "Show help for gitter commands")
public final class HelpCommand extends AbstractStubCommand {

    @Override
    public String name() {
        return "help";
    }

    @Override
    public int execute(CommandContext ctx) {
        ctx.out().println("gitter commands: help, init, add, status, commit, log, reset, checkout");
        return 0;
    }
}
