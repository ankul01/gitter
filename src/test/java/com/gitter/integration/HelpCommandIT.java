package com.gitter.integration;

import com.gitter.support.CliTestSupport;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HelpCommandIT {

    @Test
    void rootHelpListsAllCommands() {
        CliTestSupport.Result r = CliTestSupport.runCapturing("help");
        assertEquals(0, r.exitCode(), r.stderr());
        assertTrue(
                CliTestSupport.matches(
                        r.stdout(), "(?s).*(help|init|add|status|commit|log|reset|checkout).*"),
                r.stdout());
    }

    @Test
    void helpForCommandShowsUsage() {
        CliTestSupport.Result r = CliTestSupport.runCapturing("help", "init");
        assertEquals(0, r.exitCode(), r.stderr());
        assertTrue(CliTestSupport.matches(r.stdout(), "(?s).*init.*"), r.stdout());
    }

    @Test
    void helpUnknownCommandFails() {
        CliTestSupport.Result r = CliTestSupport.runCapturing("help", "not-a-command");
        assertNotEquals(0, r.exitCode());
        assertTrue(r.stderr().length() > 0, "stderr should explain failure");
    }
}
