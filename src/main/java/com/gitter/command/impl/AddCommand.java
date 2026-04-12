package com.gitter.command.impl;

import com.gitter.command.CommandContext;
import picocli.CommandLine.Command;

@Command(name = "add", description = "Stage files for the next commit")
public final class AddCommand extends AbstractStubCommand {

    @Override
    public String name() {
        return "add";
    }

    @Override
    public int execute(CommandContext ctx) {
        ctx.err().println("add: not implemented");
        return 1;
    }
}
