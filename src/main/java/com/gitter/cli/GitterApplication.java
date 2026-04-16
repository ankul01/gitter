package com.gitter.cli;

import com.gitter.command.impl.AddCommand;
import com.gitter.command.impl.CheckoutCommand;
import com.gitter.command.impl.CommitCommand;
import com.gitter.command.impl.HelpCommand;
import com.gitter.command.impl.InitCommand;
import com.gitter.command.impl.LogCommand;
import com.gitter.command.impl.ResetCommand;
import com.gitter.command.impl.StatusCommand;
import com.gitter.error.GitterException;
import picocli.CommandLine;
import picocli.CommandLine.ExecutionException;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;

/**
 * Picocli entry: {@code gitter <subcommand> ...}. Registers all subcommands and global {@code -C};
 * when no subcommand is given, prints usage. {@link #main(String[])} installs an execution handler
 * that prints {@link GitterException} messages to stderr and returns exit code {@code 1}.
 */
@CommandLine.Command(
        name = "gitter",
        mixinStandardHelpOptions = true,
        version = "gitter 0.1.0-SNAPSHOT",
        description = "Git-like local version control",
        subcommands = {
                HelpCommand.class,
                InitCommand.class,
                AddCommand.class,
                StatusCommand.class,
                CommitCommand.class,
                LogCommand.class,
                ResetCommand.class,
                CheckoutCommand.class
        })
public class GitterApplication implements Runnable {

    /**
     * Inherited by subcommands for repository-relative operations and tests.
     */
    @CommandLine.Option(
            names = {"-C", "--directory"},
            scope = CommandLine.ScopeType.INHERIT,
            description = "Run as if gitter was started in this directory")
    public Path workingDirectory;

    @Override
    public void run() {
        CommandLine.usage(this, System.out);
    }

    public static void main(String[] args) {
        CommandLine cmd = new CommandLine(new GitterApplication())
                .setExecutionExceptionHandler(GitterApplication::handleExecutionFailure);
        int exitCode = cmd.execute(args);
        System.exit(exitCode);
    }

    private static int handleExecutionFailure(Exception ex, CommandLine commandLine, CommandLine.ParseResult parseResult) {
        GitterException gitter = findGitterException(ex);
        if (gitter != null) {
            commandLine.getErr().println(gitter.getMessage());
            return 1;
        }
        if (ex instanceof ExecutionException ee) {
            Throwable c = ee.getCause();
            if (c instanceof IllegalArgumentException ia) {
                commandLine.getErr().println(ia.getMessage());
                return 1;
            }
            if (c instanceof IOException ioe) {
                commandLine.getErr().println(ioe.getMessage());
                return 1;
            }
            if (c instanceof UncheckedIOException uio) {
                Throwable i = uio.getCause();
                commandLine.getErr().println(i != null ? i.getMessage() : uio.getMessage());
                return 1;
            }
            if (c != null && c.getMessage() != null && !c.getMessage().isBlank()) {
                commandLine.getErr().println(c.getMessage());
                return 1;
            }
        }
        if (ex.getMessage() != null && !ex.getMessage().isBlank()) {
            commandLine.getErr().println(ex.getMessage());
            return 1;
        }
        ex.printStackTrace(commandLine.getErr());
        return 1;
    }

    private static GitterException findGitterException(Throwable t) {
        while (t != null) {
            if (t instanceof GitterException ge) {
                return ge;
            }
            t = t.getCause();
        }
        return null;
    }
}
