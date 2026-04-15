package com.gitter.contracts;

import com.gitter.support.CliTestSupport;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Golden regex and substrings aligned with {@code specs/001-gitter-core-commands/contracts/cli-commands.md}
 * (Principle V). When contract patterns change, update this class and the spec together.
 */
class CliContractGoldenTest {

    /** init success — contract: {@code (?i).*(initialized|created).*\.gitter.*} */
    static final String INIT_SUCCESS_STDOUT = "(?i).*(initialized|created).*\\.gitter.*";

    /** commit success — contract: {@code (?i).*commit.*[0-9a-f]{12,64}.*} */
    static final String COMMIT_SUCCESS_STDOUT = "(?i).*commit.*[0-9a-f]{12,64}.*";

    /** log empty history — contract: {@code (?i).*(no commits|empty).*} */
    static final String LOG_EMPTY_STDOUT = "(?i).*(no commits|empty).*";

    @Test
    void initSuccessStdoutMatchesContract(@TempDir Path repo) {
        CliTestSupport.Result r = CliTestSupport.runCapturing("-C", repo.toString(), "init");
        assertEquals(0, r.exitCode(), r.stderr());
        assertTrue(CliTestSupport.matches(r.stdout(), INIT_SUCCESS_STDOUT), r.stdout());
    }

    @Test
    void commitSuccessStdoutMatchesContract(@TempDir Path repo) throws Exception {
        assertEquals(0, CliTestSupport.runCapturing("-C", repo.toString(), "init").exitCode());
        Files.writeString(repo.resolve("a.txt"), "x");
        assertEquals(0, CliTestSupport.runCapturing("-C", repo.toString(), "add", "a.txt").exitCode());
        CliTestSupport.Result r =
                CliTestSupport.runCapturing("-C", repo.toString(), "commit", "-m", "c");
        assertEquals(0, r.exitCode(), r.stderr());
        assertTrue(CliTestSupport.matches(r.stdout(), COMMIT_SUCCESS_STDOUT), r.stdout());
    }

    @Test
    void commitEmptyMessageStderrMatchesContract(@TempDir Path repo) throws Exception {
        assertEquals(0, CliTestSupport.runCapturing("-C", repo.toString(), "init").exitCode());
        Files.writeString(repo.resolve("a.txt"), "x");
        assertEquals(0, CliTestSupport.runCapturing("-C", repo.toString(), "add", "a.txt").exitCode());
        CliTestSupport.Result r = CliTestSupport.runCapturing("-C", repo.toString(), "commit", "-m", "   ");
        assertNotEquals(0, r.exitCode());
        assertTrue(r.stderr().toLowerCase().contains("message"), r.stderr());
    }
}
