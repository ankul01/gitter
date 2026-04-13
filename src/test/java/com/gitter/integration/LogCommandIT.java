package com.gitter.integration;

import com.gitter.support.CliTestSupport;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LogCommandIT {

    @Test
    void logEmptyHistoryShowsFriendlyMessage(@TempDir Path repo) {
        CliTestSupport.Result init = CliTestSupport.runCapturing("-C", repo.toString(), "init");
        assertEquals(0, init.exitCode(), init.stderr());

        CliTestSupport.Result log = CliTestSupport.runCapturing("-C", repo.toString(), "log");
        assertEquals(0, log.exitCode(), log.stderr());
        assertTrue(
                CliTestSupport.matches(log.stdout(), "(?i).*(no commits|empty).*"),
                log.stdout());
    }

    @Test
    void logListsTwoCommitsNewestFirst(@TempDir Path repo) throws Exception {
        assertEquals(0, CliTestSupport.runCapturing("-C", repo.toString(), "init").exitCode());
        Files.writeString(repo.resolve("f.txt"), "v1\n");
        assertEquals(0, CliTestSupport.runCapturing("-C", repo.toString(), "add", "f.txt").exitCode());
        assertEquals(
                0,
                CliTestSupport.runCapturing("-C", repo.toString(), "commit", "-m", "first commit")
                        .exitCode());

        Files.writeString(repo.resolve("f.txt"), "v2\n");
        assertEquals(0, CliTestSupport.runCapturing("-C", repo.toString(), "add", "f.txt").exitCode());
        assertEquals(
                0,
                CliTestSupport.runCapturing("-C", repo.toString(), "commit", "-m", "second commit")
                        .exitCode());

        CliTestSupport.Result log = CliTestSupport.runCapturing("-C", repo.toString(), "log");
        assertEquals(0, log.exitCode(), log.stderr());
        String out = log.stdout();
        assertTrue(out.contains("second commit"), out);
        assertTrue(out.contains("first commit"), out);
        int second = out.indexOf("second commit");
        int first = out.indexOf("first commit");
        assertTrue(second < first, "newest commit should appear before older: " + out);
    }
}
