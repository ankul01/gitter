package com.gitter.integration;

import com.gitter.support.CliTestSupport;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CheckoutCommandIT {

    @Test
    void unknownBranchPrintsDoesNotExist(@TempDir Path repo) {
        assertEquals(0, CliTestSupport.runCapturing("-C", repo.toString(), "init").exitCode());
        CliTestSupport.Result r = CliTestSupport.runCapturing("-C", repo.toString(), "checkout", "missing_branch");
        assertNotEquals(0, r.exitCode());
        assertTrue(r.stderr().contains("does not exist"), r.stderr());
    }

    @Test
    void createBranchWithMinusB(@TempDir Path repo) {
        assertEquals(0, CliTestSupport.runCapturing("-C", repo.toString(), "init").exitCode());
        CliTestSupport.Result r = CliTestSupport.runCapturing("-C", repo.toString(), "checkout", "-b", "feature");
        assertEquals(0, r.exitCode(), r.stderr());
        assertTrue(r.stdout().contains("new branch") && r.stdout().contains("feature"), r.stdout());
    }

    @Test
    void switchBranchRefusesWhenWorkingTreeDirty(@TempDir Path repo) throws Exception {
        assertEquals(0, CliTestSupport.runCapturing("-C", repo.toString(), "init").exitCode());
        Files.writeString(repo.resolve("f.txt"), "main\n");
        assertEquals(0, CliTestSupport.runCapturing("-C", repo.toString(), "add", "f.txt").exitCode());
        assertEquals(0, CliTestSupport.runCapturing("-C", repo.toString(), "commit", "-m", "m1").exitCode());

        assertEquals(0, CliTestSupport.runCapturing("-C", repo.toString(), "checkout", "-b", "side").exitCode());
        Files.writeString(repo.resolve("f.txt"), "side\n");
        assertEquals(0, CliTestSupport.runCapturing("-C", repo.toString(), "add", "f.txt").exitCode());
        assertEquals(0, CliTestSupport.runCapturing("-C", repo.toString(), "commit", "-m", "s1").exitCode());

        assertEquals(0, CliTestSupport.runCapturing("-C", repo.toString(), "checkout", "main").exitCode());

        Files.writeString(repo.resolve("f.txt"), "dirty\n");
        CliTestSupport.Result blocked = CliTestSupport.runCapturing("-C", repo.toString(), "checkout", "side");
        assertNotEquals(0, blocked.exitCode());
        assertTrue(blocked.stderr().toLowerCase().contains("overwritten") || blocked.stderr().toLowerCase().contains("changes"),
                blocked.stderr());
    }

    @Test
    void restoreFileFromHeadUpdatesWorkingTree(@TempDir Path repo) throws Exception {
        assertEquals(0, CliTestSupport.runCapturing("-C", repo.toString(), "init").exitCode());
        Files.writeString(repo.resolve("a.txt"), "v1\n");
        assertEquals(0, CliTestSupport.runCapturing("-C", repo.toString(), "add", "a.txt").exitCode());
        assertEquals(0, CliTestSupport.runCapturing("-C", repo.toString(), "commit", "-m", "c1").exitCode());

        Files.writeString(repo.resolve("a.txt"), "v2\n");
        CliTestSupport.Result co = CliTestSupport.runCapturing("-C", repo.toString(), "checkout", "a.txt");
        assertEquals(0, co.exitCode(), co.stderr());
        assertEquals("v1\n", Files.readString(repo.resolve("a.txt"), StandardCharsets.UTF_8));
    }
}
