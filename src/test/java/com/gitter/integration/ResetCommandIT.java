package com.gitter.integration;

import com.gitter.object.Commit;
import com.gitter.object.ObjectStore;
import com.gitter.repo.CommitTrees;
import com.gitter.repo.Index;
import com.gitter.repo.Repository;
import com.gitter.support.CliTestSupport;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ResetCommandIT {

    @Test
    void resetMixedMovesBranchAndIndexToFirstCommit(@TempDir Path repo) throws Exception {
        assertEquals(0, CliTestSupport.runCapturing("-C", repo.toString(), "init").exitCode());
        Files.writeString(repo.resolve("f.txt"), "v1\n");
        assertEquals(0, CliTestSupport.runCapturing("-C", repo.toString(), "add", "f.txt").exitCode());
        assertEquals(
                0,
                CliTestSupport.runCapturing("-C", repo.toString(), "commit", "-m", "first").exitCode());

        Files.writeString(repo.resolve("f.txt"), "v2\n");
        assertEquals(0, CliTestSupport.runCapturing("-C", repo.toString(), "add", "f.txt").exitCode());
        assertEquals(
                0,
                CliTestSupport.runCapturing("-C", repo.toString(), "commit", "-m", "second").exitCode());

        Repository r = Repository.openAt(repo);
        ObjectStore store = r.objectStore();
        String headId = Files.readString(repo.resolve(".gitter/refs/heads/main"), StandardCharsets.UTF_8).trim();
        Commit head = Commit.decode(store.read(headId));
        String firstId = head.parentIds().get(0);

        CliTestSupport.Result reset = CliTestSupport.runCapturing("-C", repo.toString(), "reset", firstId);
        assertEquals(0, reset.exitCode(), reset.stderr());

        String afterRef = Files.readString(repo.resolve(".gitter/refs/heads/main"), StandardCharsets.UTF_8).trim();
        assertEquals(firstId, afterRef);

        Index idx = Index.loadOrEmpty(r.gitterDir());
        Map<String, String> expected = CommitTrees.flattenBlobsAtCommit(store, firstId);
        assertEquals(expected.size(), idx.data().entries().size());
        for (var e : idx.data().entries()) {
            assertEquals(expected.get(e.path()), e.blobId(), e.path());
        }
    }

    @Test
    void resetUnknownRefLeavesRepoUnchanged(@TempDir Path repo) throws Exception {
        assertEquals(0, CliTestSupport.runCapturing("-C", repo.toString(), "init").exitCode());
        Files.writeString(repo.resolve("f.txt"), "v1\n");
        assertEquals(0, CliTestSupport.runCapturing("-C", repo.toString(), "add", "f.txt").exitCode());
        assertEquals(
                0,
                CliTestSupport.runCapturing("-C", repo.toString(), "commit", "-m", "only").exitCode());

        String before = Files.readString(repo.resolve(".gitter/refs/heads/main"), StandardCharsets.UTF_8).trim();

        String fake = "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa";
        CliTestSupport.Result bad = CliTestSupport.runCapturing("-C", repo.toString(), "reset", fake);
        assertNotEquals(0, bad.exitCode());
        assertTrue(bad.stderr().toLowerCase().contains("unknown") || bad.stderr().contains("ref"),
                bad.stderr());

        String after = Files.readString(repo.resolve(".gitter/refs/heads/main"), StandardCharsets.UTF_8).trim();
        assertEquals(before, after);
    }

    @Test
    void resetHeadTildeOneMovesToParent(@TempDir Path repo) throws Exception {
        assertEquals(0, CliTestSupport.runCapturing("-C", repo.toString(), "init").exitCode());
        Files.writeString(repo.resolve("f.txt"), "v1\n");
        assertEquals(0, CliTestSupport.runCapturing("-C", repo.toString(), "add", "f.txt").exitCode());
        assertEquals(0, CliTestSupport.runCapturing("-C", repo.toString(), "commit", "-m", "first").exitCode());

        Files.writeString(repo.resolve("f.txt"), "v2\n");
        assertEquals(0, CliTestSupport.runCapturing("-C", repo.toString(), "add", "f.txt").exitCode());
        assertEquals(0, CliTestSupport.runCapturing("-C", repo.toString(), "commit", "-m", "second").exitCode());

        Repository r = Repository.openAt(repo);
        ObjectStore store = r.objectStore();
        String headId = Files.readString(repo.resolve(".gitter/refs/heads/main"), StandardCharsets.UTF_8).trim();
        Commit head = Commit.decode(store.read(headId));
        String firstId = head.parentIds().get(0);

        CliTestSupport.Result reset = CliTestSupport.runCapturing("-C", repo.toString(), "reset", "HEAD~1");
        assertEquals(0, reset.exitCode(), reset.stderr());

        String afterRef = Files.readString(repo.resolve(".gitter/refs/heads/main"), StandardCharsets.UTF_8).trim();
        assertEquals(firstId, afterRef);
    }
}
