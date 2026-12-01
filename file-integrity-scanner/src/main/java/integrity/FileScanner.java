package integrity;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.BiConsumer;

public final class FileScanner {
    private final int parallelism;

    public FileScanner() {
        this(Math.max(1, Runtime.getRuntime().availableProcessors()));
    }

    public FileScanner(int parallelism) {
        if (parallelism < 1) {
            throw new IllegalArgumentException("Parallelism must be positive");
        }
        this.parallelism = parallelism;
    }

    public ScanReport scan(Path directory) throws IOException, InterruptedException {
        return scan(directory, (completed, total) -> {
        });
    }

    public ScanReport scan(Path directory, BiConsumer<Integer, Integer> progress)
            throws IOException, InterruptedException {
        Path root = Objects.requireNonNull(directory).toAbsolutePath().normalize();
        Objects.requireNonNull(progress);
        if (!Files.isDirectory(root, LinkOption.NOFOLLOW_LINKS)) {
            throw new IOException("Scan root is not a directory: " + root);
        }

        List<Path> files = findFiles(root);
        List<FileDigest> digests = new ArrayList<>(files.size());
        try (var executor = Executors.newFixedThreadPool(parallelism, Thread.ofVirtual().factory())) {
            List<Future<FileDigest>> futures = new ArrayList<>(files.size());
            for (Path file : files) {
                futures.add(executor.submit(() -> digest(root, file)));
            }
            if (futures.isEmpty()) {
                progress.accept(0, 0);
            }
            for (int index = 0; index < futures.size(); index++) {
                try {
                    digests.add(futures.get(index).get());
                } catch (ExecutionException exception) {
                    Throwable cause = exception.getCause();
                    if (cause instanceof IOException ioException) {
                        throw ioException;
                    }
                    if (cause instanceof RuntimeException runtimeException) {
                        throw runtimeException;
                    }
                    throw new IOException("Could not calculate a file digest", cause);
                }
                progress.accept(index + 1, files.size());
            }
        }

        Map<String, List<FileDigest>> filesByHash = new TreeMap<>();
        for (FileDigest digest : digests) {
            filesByHash.computeIfAbsent(digest.sha256(), ignored -> new ArrayList<>()).add(digest);
        }
        List<List<FileDigest>> duplicates = filesByHash.values().stream()
                .filter(group -> group.size() > 1)
                .sorted(Comparator.comparing(group -> group.getFirst().path().toString()))
                .toList();
        return new ScanReport(digests, duplicates);
    }

    private static List<Path> findFiles(Path root) throws IOException {
        List<Path> files = new ArrayList<>();
        Files.walkFileTree(root, new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attributes) {
                if (attributes.isRegularFile()) {
                    files.add(file);
                }
                return FileVisitResult.CONTINUE;
            }
        });
        files.sort(Comparator.comparing(path -> root.relativize(path).toString()));
        return files;
    }

    private static FileDigest digest(Path root, Path file) throws IOException {
        MessageDigest digest;
        try {
            digest = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is not available", exception);
        }

        try (InputStream input = Files.newInputStream(file)) {
            byte[] buffer = new byte[8192];
            int bytesRead;
            while ((bytesRead = input.read(buffer)) != -1) {
                digest.update(buffer, 0, bytesRead);
            }
        }
        return new FileDigest(root.relativize(file), Files.size(file),
                java.util.HexFormat.of().formatHex(digest.digest()));
    }
}
