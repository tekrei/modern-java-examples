package knowledgebase;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MarkdownNoteStoreTest {
    @TempDir
    Path notesDirectory;

    @Test
    void createsAndSearchesMarkdownNotesByTitleAndBody() throws IOException {
        var store = new MarkdownNoteStore(notesDirectory);
        var created = store.create("Java Notes", "Virtual threads simplify concurrent tasks.");

        assertTrue(created.id().matches("[0-9a-f-]{36}"));
        assertEquals("Java Notes", created.title());
        assertNotNull(created.modifiedAt());
        assertEquals(List.of(created), store.search("VIRTUAL THREADS"));
        assertEquals(List.of(created), store.search("java notes"));
        assertEquals(List.of(created), store.list());
    }

    @Test
    void updatesExistingNoteWithoutChangingItsId() throws IOException {
        var store = new MarkdownNoteStore(notesDirectory);
        var created = store.create("Draft", "Initial content");

        var updated = store.save(created.id(), "Final note", "Reviewed content");

        assertEquals(created.id(), updated.id());
        assertEquals("Final note", updated.title());
        assertEquals("Reviewed content", updated.markdown());
        assertTrue(store.search("initial").isEmpty());
        assertEquals(List.of(updated), store.search("reviewed"));
    }

    @Test
    void rejectsBlankTitlesAndUnsafeIds() throws IOException {
        var store = new MarkdownNoteStore(notesDirectory);

        assertThrows(IllegalArgumentException.class, () -> store.create("  ", "body"));
        assertThrows(IllegalArgumentException.class, () -> store.save("../outside", "Title", "body"));
        assertFalse(store.list().iterator().hasNext());
    }
}
