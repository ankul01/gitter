package com.gitter.command.impl;

import com.gitter.command.CommandContext;
import picocli.CommandLine.Command;

@Command(name = "init", description = "Create an empty gitter repository")
public final class InitCommand extends AbstractStubCommand {

    @Override
    public String name() {
        return "init";
    }

    @Override
    public int execute(CommandContext ctx) {
        ctx.err().println("init: not implemented");
        return 1;
    }
}
