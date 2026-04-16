package com.gitter.repo;

import java.io.File;
import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * Resolves user path arguments (files, directories, globs) into repo-relative POSIX file paths for staging.
 */
public final class StagePathCollector {

    private StagePathCollector() {
    }

    /**
     * @param cwd     current working directory for resolving relative arguments
     * @param pathArg user-supplied path (may contain glob metacharacters)
     * @return distinct repo-relative paths using {@code /} separators
     */
    public static List<String> collectRepoRelativeFiles(Path cwd, Repository repo, String pathArg) throws IOException {
        Path normRoot = repo.root().toAbsolutePath().normalize();
        Path gitterAbs = repo.gitterDir().toAbsolutePath().normalize();

        boolean hasGlob = pathArg.contains("*") || pathArg.contains("?");
        if (hasGlob) {
            return expandGlob(cwd, normRoot, gitterAbs, pathArg);
        }

        Path resolved = cwd.resolve(pathArg).toAbsolutePath().normalize();
        if (!resolved.startsWith(normRoot)) {
            throw new IllegalArgumentException("path outside repository: " + pathArg);
        }
        if (resolved.startsWith(gitterAbs)) {
            throw new IllegalArgumentException("cannot stage paths under .gitter");
        }
        if (!Files.exists(resolved)) {
            throw new IllegalArgumentException("path not found: " + pathArg);
        }
        if (Files.isRegularFile(resolved)) {
            return List.of(toRepoRel(normRoot, resolved));
        }
        if (Files.isDirectory(resolved)) {
            return walkDirectoryFiles(normRoot, gitterAbs, resolved);
        }
        throw new IllegalArgumentException("not a file or directory: " + pathArg);
    }

    private static List<String> walkDirectoryFiles(Path normRoot, Path gitterAbs, Path dir) throws IOException {
        List<String> out = new ArrayList<>();
        try (Stream<Path> w = Files.walk(dir)) {
            w.filter(Files::isRegularFile)
                    .map(Path::toAbsolutePath)
                    .map(Path::normalize)
                    .filter(p -> !p.startsWith(gitterAbs))
                    .forEach(p -> out.add(toRepoRel(normRoot, p)));
        }
        return out.stream().distinct().sorted().toList();
    }

    private static List<String> expandGlob(Path cwd, Path normRoot, Path gitterAbs, String pathArg) throws IOException {
        Path patternPath = cwd.resolve(pathArg).toAbsolutePath().normalize();
        Path baseDir = patternPath.getParent();
        String globToken = patternPath.getFileName().toString();
        if (baseDir == null || !Files.isDirectory(baseDir)) {
            return List.of();
        }
        PathMatcher matcher = FileSystems.getDefault().getPathMatcher("glob:" + globToken);
        List<String> out = new ArrayList<>();
        try (Stream<Path> s = Files.list(baseDir)) {
            s.filter(Files::isRegularFile)
                    .filter(p -> matcher.matches(p.getFileName()))
                    .map(Path::toAbsolutePath)
                    .map(Path::normalize)
                    .filter(p -> p.startsWith(normRoot))
                    .filter(p -> !p.startsWith(gitterAbs))
                    .forEach(p -> out.add(toRepoRel(normRoot, p)));
        }
        return out.stream().distinct().sorted().toList();
    }

    private static String toRepoRel(Path normRoot, Path absoluteFile) {
        return normRoot.relativize(absoluteFile).toString().replace(File.separatorChar, '/');
    }
}
