package com.gitter.command.impl;

import com.gitter.command.CommandContext;
import picocli.CommandLine;

import java.io.PrintWriter;

/**
 * Delegates to Picocli usage for root and per-command help (US2 / contracts/cli-commands.md).
 */
@CommandLine.Command(
        name = "help",
        description = "Show usage for gitter or for a specific command")
public final class HelpCommand extends AbstractStubCommand {

    @CommandLine.Parameters(arity = "0..1", paramLabel = "COMMAND", description = "Command name (e.g. init, add)")
    private String command;

    @Override
    public String name() {
        return "help";
    }

    @Override
    public Integer call() {
        if (spec == null) {
            return execute(CommandContext.defaultContext());
        }
        CommandContext ctx = newCommandContext();
        CommandLine helpLine = spec.commandLine();
        CommandLine root = helpLine.getParent();
        if (root == null) {
            ctx.err().println("help: could not resolve parent command line");
            return 1;
        }
        // Use Picocli's PrintWriter so usage text is not trapped in nested buffers (see AbstractStubCommand).
        PrintWriter picocliOut = helpLine.getOut();
        if (command == null || command.isBlank()) {
            root.usage(picocliOut);
            picocliOut.flush();
            return 0;
        }
        String cmd = command.trim();
        CommandLine sub = root.getSubcommands().get(cmd);
        if (sub == null) {
            ctx.err().println("Unknown command: " + cmd);
            return 1;
        }
        sub.usage(picocliOut);
        picocliOut.flush();
        return 0;
    }

    @Override
    public int execute(CommandContext ctx) {
        ctx.out().println("Commands: help, init, add, status, commit, log, reset, checkout");
        ctx.out().println("Run: gitter help [COMMAND] for full usage.");
        return 0;
    }
}
