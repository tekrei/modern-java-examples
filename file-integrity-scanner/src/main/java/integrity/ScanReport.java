package integrity;

import java.util.List;

public record ScanReport(List<FileDigest> files, List<List<FileDigest>> duplicateGroups) {
    public ScanReport {
        files = List.copyOf(files);
        duplicateGroups = duplicateGroups.stream().map(List::copyOf).toList();
    }

    public long totalBytes() {
        return files.stream().mapToLong(FileDigest::size).sum();
    }
}
