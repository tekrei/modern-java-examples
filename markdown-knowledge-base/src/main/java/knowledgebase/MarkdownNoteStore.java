package knowledgebase;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;

public final class MarkdownNoteStore {
    private final Path notesDirectory;

    public MarkdownNoteStore(Path notesDirectory) {
        this.notesDirectory = Objects.requireNonNull(notesDirectory).toAbsolutePath().normalize();
    }

    public MarkdownNote create(String title, String markdown) throws IOException {
        return save(UUID.randomUUID().toString(), title, markdown);
    }

    public MarkdownNote save(String id, String title, String markdown) throws IOException {
        String noteId = validateId(id);
        String noteTitle = Objects.requireNonNull(title).strip();
        String noteMarkdown = Objects.requireNonNull(markdown);
        if (noteTitle.isEmpty() || noteTitle.contains("\n") || noteTitle.contains("\r")) {
            throw new IllegalArgumentException("Note title must be a non-empty single line");
        }

        Files.createDirectories(notesDirectory);
        Path notePath = notesDirectory.resolve(noteId + ".md");
        Files.writeString(notePath, "# " + noteTitle + "\n\n" + noteMarkdown, StandardCharsets.UTF_8);
        return read(notePath);
    }

    public List<MarkdownNote> list() throws IOException {
        if (!Files.isDirectory(notesDirectory)) {
            return List.of();
        }

        List<MarkdownNote> notes = new ArrayList<>();
        try (DirectoryStream<Path> paths = Files.newDirectoryStream(notesDirectory, "*.md")) {
            for (Path path : paths) {
                if (Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS)) {
                    notes.add(read(path));
                }
            }
        }
        notes.sort(Comparator.comparing(MarkdownNote::modifiedAt).reversed()
                .thenComparing(MarkdownNote::title, String.CASE_INSENSITIVE_ORDER));
        return List.copyOf(notes);
    }

    public List<MarkdownNote> search(String query) throws IOException {
        String searchTerm = Objects.requireNonNull(query).strip().toLowerCase(Locale.ROOT);
        if (searchTerm.isEmpty()) {
            return list();
        }
        return list().stream()
                .filter(note -> note.title().toLowerCase(Locale.ROOT).contains(searchTerm)
                        || note.markdown().toLowerCase(Locale.ROOT).contains(searchTerm))
                .toList();
    }

    private MarkdownNote read(Path path) throws IOException {
        String content = Files.readString(path, StandardCharsets.UTF_8).replace("\r\n", "\n");
        String id = path.getFileName().toString();
        id = id.substring(0, id.length() - ".md".length());

        String title = id;
        String markdown = content;
        if (content.startsWith("# ")) {
            int lineEnd = content.indexOf('\n');
            if (lineEnd >= 0) {
                title = content.substring(2, lineEnd).strip();
                markdown = content.substring(lineEnd + 1);
                if (markdown.startsWith("\n")) {
                    markdown = markdown.substring(1);
                }
            } else {
                title = content.substring(2).strip();
                markdown = "";
            }
        }

        FileTime modifiedAt = Files.getLastModifiedTime(path, LinkOption.NOFOLLOW_LINKS);
        return new MarkdownNote(id, title, markdown, modifiedAt.toInstant());
    }

    private static String validateId(String id) {
        String noteId = Objects.requireNonNull(id);
        if (!noteId.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")) {
            throw new IllegalArgumentException("Note ID must be a simple file name");
        }
        return noteId;
    }
}
