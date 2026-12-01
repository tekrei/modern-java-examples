package knowledgebase;

import java.time.Instant;
import java.util.Objects;

public record MarkdownNote(String id, String title, String markdown, Instant modifiedAt) {
    public MarkdownNote {
        Objects.requireNonNull(id);
        Objects.requireNonNull(title);
        Objects.requireNonNull(markdown);
        Objects.requireNonNull(modifiedAt);
    }

    @Override
    public String toString() {
        return title;
    }
}
