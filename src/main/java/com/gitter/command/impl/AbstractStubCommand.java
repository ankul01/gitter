package com.gitter.command.impl;

import com.gitter.command.CommandContext;
import com.gitter.command.GitterCommand;
import picocli.CommandLine;

import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.Optional;
import java.util.concurrent.Callable;

/**
 * Bridges Picocli {@link CommandLine} streams into {@link CommandContext}.
 */
public abstract class AbstractStubCommand implements Callable<Integer>, GitterCommand {

    @CommandLine.Spec
    CommandLine.Model.CommandSpec spec;

    @Override
    public final Integer call() {
        if (spec == null) {
            return execute(CommandContext.defaultContext());
        }
        CommandLine cl = spec.commandLine();
        PrintStream out = new PrintStream(new OutputStream() {
            @Override
            public void write(int b) {
                cl.getOut().write(b);
            }
        }, true);
        PrintStream err = new PrintStream(new OutputStream() {
            @Override
            public void write(int b) {
                cl.getErr().write(b);
            }
        }, true);
        CommandContext ctx = new CommandContext(Path.of("").toAbsolutePath(), out, err, Optional.empty());
        return execute(ctx);
    }
}
