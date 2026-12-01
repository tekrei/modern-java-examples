package integrity;

import java.nio.file.Path;
import java.util.Objects;

public record FileDigest(Path path, long size, String sha256) {
    public FileDigest {
        Objects.requireNonNull(path);
        Objects.requireNonNull(sha256);
    }
}
