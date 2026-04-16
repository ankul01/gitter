package com.gitter.command.impl;

import com.gitter.cli.GitterApplication;
import com.gitter.command.CommandContext;
import com.gitter.command.GitterCommand;
import picocli.CommandLine;

import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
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
        if (spec == null) {
            return execute(CommandContext.defaultContext());
        }
        try {
            return execute(newCommandContext());
        } finally {
            CommandLine cl = spec.commandLine();
            cl.getOut().flush();
            cl.getErr().flush();
        }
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

            @Override
            public void write(byte[] b, int off, int len) {
                if (len > 0) {
                    // ISO-8859-1 preserves byte values when bridging to a character-based PrintWriter
                    cl.getOut().write(new String(b, off, len, StandardCharsets.ISO_8859_1));
                }
            }

            @Override
            public void flush() {
                cl.getOut().flush();
            }
        }, true, StandardCharsets.UTF_8);
        PrintStream err = new PrintStream(new OutputStream() {
            @Override
            public void write(int b) {
                cl.getErr().write(b);
            }

            @Override
            public void write(byte[] b, int off, int len) {
                if (len > 0) {
                    cl.getErr().write(new String(b, off, len, StandardCharsets.ISO_8859_1));
                }
            }

            @Override
            public void flush() {
                cl.getErr().flush();
            }
        }, true, StandardCharsets.UTF_8);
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
