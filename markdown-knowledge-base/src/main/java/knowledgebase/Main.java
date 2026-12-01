package knowledgebase;

import javax.swing.SwingUtilities;
import java.nio.file.Path;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        Path notesDirectory = Path.of(System.getProperty("user.home"),
                ".modern-java-examples", "knowledge-base");
        SwingUtilities.invokeLater(() ->
                new KnowledgeBaseFrame(new MarkdownNoteStore(notesDirectory)).setVisible(true));
    }
}
