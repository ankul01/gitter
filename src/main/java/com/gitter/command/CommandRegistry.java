package com.gitter.command;

import com.gitter.command.impl.AddCommand;
import com.gitter.command.impl.CheckoutCommand;
import com.gitter.command.impl.CommitCommand;
import com.gitter.command.impl.HelpCommand;
import com.gitter.command.impl.InitCommand;
import com.gitter.command.impl.LogCommand;
import com.gitter.command.impl.ResetCommand;
import com.gitter.command.impl.StatusCommand;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Stable registration order for help and tests.
 */
public final class CommandRegistry {

    private final Map<String, GitterCommand> commands = new LinkedHashMap<>();

    public void register(GitterCommand command) {
        Objects.requireNonNull(command, "command");
        commands.put(command.name(), command);
    }

    public GitterCommand get(String name) {
        return commands.get(name);
    }

    public Collection<GitterCommand> commands() {
        return commands.values();
    }

    public static CommandRegistry defaultRegistry() {
        CommandRegistry r = new CommandRegistry();
        r.register(new HelpCommand());
        r.register(new InitCommand());
        r.register(new AddCommand());
        r.register(new StatusCommand());
        r.register(new CommitCommand());
        r.register(new LogCommand());
        r.register(new ResetCommand());
        r.register(new CheckoutCommand());
        return r;
    }
}
