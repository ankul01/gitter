package com.gitter.repo;

import com.gitter.error.LockException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.OverlappingFileLockException;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/**
 * Exclusive lock on {@code .gitter/gitter.lock} (FR-011).
 */
public final class RepositoryLock implements AutoCloseable {

    private final FileChannel channel;
    private final FileLock lock;

    private RepositoryLock(FileChannel channel, FileLock lock) {
        this.channel = channel;
        this.lock = lock;
    }

    /**
     * Acquires an exclusive lock or throws {@link LockException}.
     */
    public static RepositoryLock acquire(Path gitterDir) throws IOException {
        Path lockFile = gitterDir.resolve("gitter.lock");
        Files.createDirectories(gitterDir);
        FileChannel ch = FileChannel.open(
                lockFile,
                StandardOpenOption.CREATE,
                StandardOpenOption.WRITE,
                StandardOpenOption.TRUNCATE_EXISTING);
        FileLock fl;
        try {
            fl = ch.tryLock();
        } catch (OverlappingFileLockException e) {
            ch.close();
            throw new LockException("could not acquire repository lock", e);
        }
        if (fl == null) {
            ch.close();
            throw new LockException("could not acquire repository lock");
        }
        return new RepositoryLock(ch, fl);
    }

    @Override
    public void close() throws IOException {
        try (FileChannel ch = channel) {
            if (lock != null && lock.isValid()) {
                lock.release();
            }
        }
    }
}
