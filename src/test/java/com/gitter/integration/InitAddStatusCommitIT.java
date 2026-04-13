package com.gitter.integration;

import com.gitter.support.CliTestSupport;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InitAddStatusCommitIT {

    @Test
    void initAddStatusCommitFlow(@TempDir Path repo) throws Exception {
        CliTestSupport.Result init = CliTestSupport.runCapturing("-C", repo.toString(), "init");
        assertEquals(0, init.exitCode(), init.stderr());
        assertTrue(
                CliTestSupport.matches(init.stdout(), "(?i).*(initialized|created).*\\.gitter.*"),
                init.stdout());

        Files.writeString(repo.resolve("a.txt"), "hello\n");

        CliTestSupport.Result add = CliTestSupport.runCapturing("-C", repo.toString(), "add", "a.txt");
        assertEquals(0, add.exitCode(), add.stderr());

        CliTestSupport.Result statusStaged = CliTestSupport.runCapturing("-C", repo.toString(), "status");
        assertEquals(0, statusStaged.exitCode(), statusStaged.stderr());
        assertTrue(
                statusStaged.stdout().contains("Staged") || statusStaged.stdout().toLowerCase().contains("staged"),
                statusStaged.stdout());

        CliTestSupport.Result commit =
                CliTestSupport.runCapturing("-C", repo.toString(), "commit", "-m", "first");
        assertEquals(0, commit.exitCode(), commit.stderr());
        assertTrue(
                CliTestSupport.matches(commit.stdout(), "(?i).*commit.*[0-9a-f]{12,64}.*"),
                commit.stdout());

        CliTestSupport.Result statusClean = CliTestSupport.runCapturing("-C", repo.toString(), "status");
        assertEquals(0, statusClean.exitCode(), statusClean.stderr());
        String out = statusClean.stdout().toLowerCase();
        assertTrue(out.contains("nothing") || out.contains("clean"), statusClean.stdout());
    }

    @Test
    void initRefusesExistingRepo(@TempDir Path repo) {
        CliTestSupport.Result first = CliTestSupport.runCapturing("-C", repo.toString(), "init");
        assertEquals(0, first.exitCode());
        CliTestSupport.Result second = CliTestSupport.runCapturing("-C", repo.toString(), "init");
        assertTrue(second.exitCode() != 0);
        assertTrue(second.stderr().toLowerCase().contains("already") || second.stderr().contains("repository"),
                second.stderr());
    }
}
