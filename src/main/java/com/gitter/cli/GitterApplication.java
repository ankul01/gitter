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
                .setExecutionExceptionHandler((ex, commandLine, parseResult) -> {
                    Throwable cause = ex.getCause();
                    if (cause instanceof GitterException ge) {
                        commandLine.getErr().println(ge.getMessage());
                        return 1;
                    }
                    if (ex instanceof GitterException ge) {
                        commandLine.getErr().println(ge.getMessage());
                        return 1;
                    }
                    if (cause != null) {
                        cause.printStackTrace(commandLine.getErr());
                    } else {
                        ex.printStackTrace(commandLine.getErr());
                    }
                    return 1;
                });
        int exitCode = cmd.execute(args);
        System.exit(exitCode);
    }
}
