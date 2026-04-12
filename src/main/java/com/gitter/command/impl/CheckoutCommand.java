package com.gitter.command.impl;

import com.gitter.command.CommandContext;
import picocli.CommandLine.Command;

@Command(name = "checkout", description = "Switch branches or restore paths")
public final class CheckoutCommand extends AbstractStubCommand {

    @Override
    public String name() {
        return "checkout";
    }

    @Override
    public int execute(CommandContext ctx) {
        ctx.err().println("checkout: not implemented");
        return 1;
    }
}
