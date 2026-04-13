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
        Path cwd = resolveWorkingDirectory(spec);
        CommandContext ctx = new CommandContext(cwd, out, err, Optional.empty());
        return execute(ctx);
    }

    private static Path resolveWorkingDirectory(CommandLine.Model.CommandSpec s) {
        CommandLine.Model.CommandSpec cur = s;
        while (cur != null) {
            Object uo = cur.userObject();
            if (uo instanceof GitterApplication ga) {
                if (ga.workingDirectory != null) {
                    return ga.workingDirectory.toAbsolutePath().normalize();
                }
                break;
            }
            cur = cur.parent();
        }
        return Path.of("").toAbsolutePath().normalize();
    }
}
