package integrity;

import java.io.IOException;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.List;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("Usage: file-integrity-scanner <directory>");
            System.exit(2);
        }

        try {
            ScanReport report = new FileScanner().scan(Path.of(args[0]), (completed, total) -> {
                if (completed == total || completed % 100 == 0) {
                    System.err.printf("\rScanned %d of %d files", completed, total);
                    if (completed == total) {
                        System.err.println();
                    }
                }
            });
            printReport(report);
        } catch (IOException | InvalidPathException exception) {
            System.err.println("Scan failed: " + exception.getMessage());
            System.exit(1);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            System.err.println("Scan was interrupted.");
            System.exit(130);
        }
    }

    private static void printReport(ScanReport report) {
        System.out.printf("Scanned %d files (%d bytes).%n", report.files().size(), report.totalBytes());
        if (report.duplicateGroups().isEmpty()) {
            System.out.println("No duplicate files found.");
            return;
        }
        for (List<FileDigest> group : report.duplicateGroups()) {
            System.out.printf("Duplicate content (SHA-256 %s):%n", group.getFirst().sha256());
            for (FileDigest file : group) {
                System.out.printf("  %s (%d bytes)%n", file.path(), file.size());
            }
        }
    }
}
