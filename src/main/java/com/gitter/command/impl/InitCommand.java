package com.gitter.command.impl;

import com.gitter.command.CommandContext;
import com.gitter.error.RepositoryAlreadyExistsException;
import com.gitter.repo.Repository;
import picocli.CommandLine.Command;

import java.io.IOException;

@Command(name = "init", description = "Create an empty gitter repository")
public final class InitCommand extends AbstractStubCommand {

    @Override
    public String name() {
        return "init";
    }

    @Override
    public int execute(CommandContext ctx) {
        try {
            Repository.init(ctx.cwd());
            ctx.out().println("Initialized empty gitter repository in " + ctx.cwd().resolve(".gitter"));
            return 0;
        } catch (RepositoryAlreadyExistsException e) {
            ctx.err().println("init: " + e.getMessage());
            return 1;
        } catch (IOException e) {
            ctx.err().println("init: " + e.getMessage());
            return 1;
        }
    }
}
