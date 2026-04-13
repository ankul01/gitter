package com.gitter.command.impl;

import com.gitter.cli.GitterApplication;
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
    public Integer call() {
        return execute(newCommandContext());
    }

    /**
     * Picocli streams and cwd for this command (subclasses may use for non-execute flows).
     */
    protected final CommandContext newCommandContext() {
        if (spec == null) {
            return CommandContext.defaultContext();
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
        Path cwd = resolveWorkingDirectory(spec);
        return new CommandContext(cwd, out, err, Optional.empty());
    }

    private static Path resolveWorkingDirectory(CommandLine.Model.CommandSpec s) {
        Object uo = s.root().userObject();
        if (uo instanceof GitterApplication ga && ga.workingDirectory != null) {
            return ga.workingDirectory.toAbsolutePath().normalize();
        }
        return Path.of("").toAbsolutePath().normalize();
    }
}
