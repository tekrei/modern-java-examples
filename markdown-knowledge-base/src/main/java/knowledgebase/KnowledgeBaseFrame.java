package knowledgebase;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.IOException;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public final class KnowledgeBaseFrame extends JFrame {
    private static final DateTimeFormatter MODIFIED_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(ZoneId.systemDefault());

    private final MarkdownNoteStore store;
    private final DefaultListModel<MarkdownNote> notesModel = new DefaultListModel<>();
    private final JList<MarkdownNote> notesList = new JList<>(notesModel);
    private final JTextField searchField = new JTextField();
    private final JTextField titleField = new JTextField();
    private final JTextArea markdownArea = new JTextArea();
    private final JLabel metadataLabel = new JLabel(" ");
    private String selectedId;

    public KnowledgeBaseFrame(MarkdownNoteStore store) {
        super("Markdown Knowledge Base");
        this.store = Objects.requireNonNull(store);
        buildInterface();
        refreshNotes();
    }

    private void buildInterface() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(760, 500));
        setSize(980, 680);
        setLocationByPlatform(true);

        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel searchPanel = new JPanel(new BorderLayout(6, 0));
        searchPanel.add(new JLabel("Search"), BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);

        notesList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        notesList.addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && notesList.getSelectedValue() != null) {
                loadNote(notesList.getSelectedValue());
            }
        });
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) {
                refreshNotes();
            }

            @Override
            public void removeUpdate(DocumentEvent event) {
                refreshNotes();
            }

            @Override
            public void changedUpdate(DocumentEvent event) {
                refreshNotes();
            }
        });

        JPanel editor = new JPanel(new BorderLayout(6, 6));
        JPanel titlePanel = new JPanel(new GridLayout(2, 1, 0, 4));
        titlePanel.add(new JLabel("Title"));
        titlePanel.add(titleField);
        markdownArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        markdownArea.setLineWrap(true);
        markdownArea.setWrapStyleWord(true);
        editor.add(titlePanel, BorderLayout.NORTH);
        editor.add(new JScrollPane(markdownArea), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        JButton newButton = new JButton("New note");
        JButton saveButton = new JButton("Save note");
        newButton.addActionListener(event -> startNewNote());
        saveButton.addActionListener(event -> saveCurrentNote());
        actions.add(newButton);
        actions.add(saveButton);
        actions.add(metadataLabel);
        editor.add(actions, BorderLayout.SOUTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                new JScrollPane(notesList), editor);
        splitPane.setResizeWeight(0.28);
        root.add(searchPanel, BorderLayout.NORTH);
        root.add(splitPane, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void refreshNotes() {
        try {
            notesModel.clear();
            for (MarkdownNote note : store.search(searchField.getText())) {
                notesModel.addElement(note);
            }
        } catch (IOException exception) {
            showError("Could not load notes", exception);
        }
    }

    private void loadNote(MarkdownNote note) {
        selectedId = note.id();
        titleField.setText(note.title());
        markdownArea.setText(note.markdown());
        metadataLabel.setText("Modified " + MODIFIED_FORMAT.format(note.modifiedAt()));
    }

    private void startNewNote() {
        selectedId = null;
        notesList.clearSelection();
        titleField.setText("");
        markdownArea.setText("");
        metadataLabel.setText("New note");
        titleField.requestFocusInWindow();
    }

    private void saveCurrentNote() {
        try {
            MarkdownNote note = selectedId == null
                    ? store.create(titleField.getText(), markdownArea.getText())
                    : store.save(selectedId, titleField.getText(), markdownArea.getText());
            selectedId = note.id();
            metadataLabel.setText("Modified " + MODIFIED_FORMAT.format(note.modifiedAt()));
            refreshNotes();
            for (int index = 0; index < notesModel.size(); index++) {
                if (notesModel.get(index).id().equals(selectedId)) {
                    notesList.setSelectedIndex(index);
                    break;
                }
            }
        } catch (IOException | IllegalArgumentException exception) {
            showError("Could not save note", exception);
        }
    }

    private void showError(String action, Exception exception) {
        JOptionPane.showMessageDialog(this, action + ": " + exception.getMessage(),
                "Knowledge Base Error", JOptionPane.ERROR_MESSAGE);
    }
}
