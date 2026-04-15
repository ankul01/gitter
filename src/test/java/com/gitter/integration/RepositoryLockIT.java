package com.gitter.integration;

import com.gitter.error.LockException;
import com.gitter.repo.RepositoryLock;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RepositoryLockIT {

    @Test
    void cannotAcquireExclusiveLockWhileHolderActiveSameProcess(@TempDir Path tmp) throws Exception {
        Path gd = tmp.resolve(".gitter");
        Files.createDirectories(gd);

        try (RepositoryLock ignored = RepositoryLock.acquire(gd)) {
            LockException ex = assertThrows(LockException.class, () -> RepositoryLock.acquire(gd));
            assertTrue(
                    ex.getMessage().toLowerCase().contains("lock"),
                    "stderr/contract G-2 expects 'lock' in message: " + ex.getMessage());
        }
    }

    @Test
    void secondThreadCannotAcquireWhileFirstHolds(@TempDir Path tmp) throws Exception {
        Path gd = tmp.resolve(".gitter");
        Files.createDirectories(gd);

        CountDownLatch holding = new CountDownLatch(1);
        CountDownLatch mayExit = new CountDownLatch(1);
        AtomicReference<Throwable> backgroundError = new AtomicReference<>();

        Thread t = new Thread(() -> {
            try (RepositoryLock ignored = RepositoryLock.acquire(gd)) {
                holding.countDown();
                assertTrue(mayExit.await(10, TimeUnit.SECONDS));
            } catch (Throwable e) {
                backgroundError.set(e);
            }
        });
        t.start();
        assertTrue(holding.await(10, TimeUnit.SECONDS));

        try {
            assertThrows(LockException.class, () -> RepositoryLock.acquire(gd));
        } finally {
            mayExit.countDown();
            t.join(10_000);
        }

        Throwable err = backgroundError.get();
        if (err != null) {
            if (err instanceof RuntimeException re) {
                throw re;
            }
            if (err instanceof Error e) {
                throw e;
            }
            throw new IllegalStateException(err);
        }
    }
}
