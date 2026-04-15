/**
 * Command-line entry for gitter: Picocli parses arguments, dispatches subcommands, and applies
 * {@code -C}/{@code --directory} so all paths resolve relative to the chosen working tree.
 *
 * <p>Primary type: {@link com.gitter.cli.GitterApplication} — root command, subcommand registration,
 * and {@code main} with a small execution handler for {@link com.gitter.error.GitterException}.
 */
package com.gitter.cli;
