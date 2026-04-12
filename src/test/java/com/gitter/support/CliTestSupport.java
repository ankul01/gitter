package com.gitter.support;

import com.gitter.cli.GitterApplication;
import picocli.CommandLine;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.regex.Pattern;

/**
 * Invokes the Picocli root with optional stdout/stderr capture for contract tests.
 */
public final class CliTestSupport {

    private CliTestSupport() {
    }

    public static int run(String... args) {
        return new CommandLine(new GitterApplication()).execute(args);
    }

    /**
     * Runs with writers wired to Picocli (subcommand output is captured when using {@link com.gitter.command.impl.AbstractStubCommand}).
     */
    public static Result runCapturing(String... args) {
        StringWriter out = new StringWriter();
        StringWriter err = new StringWriter();
        int code = new CommandLine(new GitterApplication())
                .setOut(new PrintWriter(out, true))
                .setErr(new PrintWriter(err, true))
                .execute(args);
        return new Result(code, out.toString(), err.toString());
    }

    public static boolean matches(String text, String regex) {
        if (text == null) {
            return false;
        }
        return Pattern.compile(regex, Pattern.DOTALL).matcher(text).find();
    }

    public record Result(int exitCode, String stdout, String stderr) {
    }
}
