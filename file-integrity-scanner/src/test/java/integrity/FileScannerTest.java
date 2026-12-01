package integrity;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FileScannerTest {
    @TempDir
    Path temporaryDirectory;

    @Test
    void findsDuplicateContentsWithoutModifyingFiles() throws Exception {
        Path first = temporaryDirectory.resolve("first.txt");
        Path nestedDirectory = Files.createDirectory(temporaryDirectory.resolve("nested"));
        Path duplicate = nestedDirectory.resolve("copy.txt");
        Path unique = temporaryDirectory.resolve("unique.txt");
        Files.writeString(first, "same content");
        Files.writeString(duplicate, "same content");
        Files.writeString(unique, "different");
        AtomicInteger lastCompleted = new AtomicInteger();

        ScanReport report = new FileScanner(2).scan(temporaryDirectory,
                (completed, total) -> lastCompleted.set(completed));

        assertEquals(3, report.files().size());
        assertEquals(33, report.totalBytes());
        assertEquals(1, report.duplicateGroups().size());
        assertEquals(List.of(Path.of("first.txt"), Path.of("nested", "copy.txt")),
                report.duplicateGroups().getFirst().stream().map(FileDigest::path).toList());
        assertEquals(3, lastCompleted.get());
        assertEquals("same content", Files.readString(first));
        assertEquals("same content", Files.readString(duplicate));
        assertEquals("different", Files.readString(unique));
    }

    @Test
    void reportsEmptyDirectoryAndProgress() throws Exception {
        AtomicInteger completed = new AtomicInteger(-1);
        AtomicInteger total = new AtomicInteger(-1);

        ScanReport report = new FileScanner(1).scan(temporaryDirectory,
                (count, totalFiles) -> {
                    completed.set(count);
                    total.set(totalFiles);
                });

        assertEquals(List.of(), report.files());
        assertEquals(List.of(), report.duplicateGroups());
        assertEquals(0, completed.get());
        assertEquals(0, total.get());
    }

    @Test
    void rejectsPathsThatAreNotDirectories() {
        assertThrows(IOException.class, () -> new FileScanner().scan(temporaryDirectory.resolve("missing")));
    }
}
