package com.gitter.command;

/**
 * Executable command (Command pattern); Picocli subcommands delegate here.
 */
public interface GitterCommand {

    /**
     * Short name used on the CLI (e.g. {@code init}).
     */
    String name();

    /**
     * @return process exit code ({@code 0} success, non-zero failure)
     */
    int execute(CommandContext ctx);
}
