/**
 * Shared command API: each subcommand implements {@link com.gitter.command.GitterCommand} and receives
 * a {@link com.gitter.command.CommandContext} (cwd, stdout/stderr, optional opened repository).
 *
 * <p>{@link com.gitter.command.CommandRegistry} lists commands in stable order for help and tests.
 * Concrete Picocli {@code @Command} classes live in {@link com.gitter.command.impl}.
 */
package com.gitter.command;
