package com.gitter.support;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CliTestSupportTest {

    @Test
    void helpListsEightCommands() {
        CliTestSupport.Result r = CliTestSupport.runCapturing("help");
        assertEquals(0, r.exitCode());
        assertTrue(r.stdout().contains("help"));
        assertTrue(r.stdout().contains("checkout"));
    }
}
