package com.gitter.command;

import com.gitter.repo.Repository;

import java.io.PrintStream;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Optional;

/**
 * Per-invocation IO and working directory; optional opened {@link Repository}.
 * 
 */
public record CommandContext(Path cwd, PrintStream out, PrintStream err, Optional<Repository> repository) {

    public CommandContext {
        Objects.requireNonNull(cwd, "cwd");
        Objects.requireNonNull(out, "out");
        Objects.requireNonNull(err, "err");
        Objects.requireNonNull(repository, "repository");
    }

    public static CommandContext defaultContext() {
        return new CommandContext(Path.of("").toAbsolutePath(), System.out, System.err, Optional.empty());
    }

    public CommandContext withRepository(Repository repo) {
        return new CommandContext(cwd, out, err, Optional.of(repo));
    }
}
