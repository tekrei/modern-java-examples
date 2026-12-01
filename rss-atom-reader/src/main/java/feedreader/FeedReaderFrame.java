package feedreader;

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
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.io.IOException;
import java.net.URI;
import java.util.Objects;

public final class FeedReaderFrame extends JFrame {
    private final SubscriptionStore subscriptionStore;
    private final FeedFetcher feedFetcher;
    private final DefaultListModel<URI> subscriptionsModel = new DefaultListModel<>();
    private final DefaultListModel<FeedItem> itemsModel = new DefaultListModel<>();
    private final JList<URI> subscriptionsList = new JList<>(subscriptionsModel);
    private final JList<FeedItem> itemsList = new JList<>(itemsModel);
    private final JLabel feedTitle = new JLabel("Select a feed");
    private final JLabel status = new JLabel("Add an RSS or Atom feed to get started.");
    private final JLabel itemDate = new JLabel(" ");
    private final JTextArea summary = new JTextArea();

    public FeedReaderFrame(SubscriptionStore subscriptionStore, FeedFetcher feedFetcher) throws IOException {
        super("RSS and Atom Reader");
        this.subscriptionStore = Objects.requireNonNull(subscriptionStore);
        this.feedFetcher = Objects.requireNonNull(feedFetcher);
        buildInterface();
        loadSubscriptions();
    }

    private void buildInterface() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(780, 520));
        setSize(1_000, 700);
        setLocationByPlatform(true);

        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel feedActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        JButton addFeed = new JButton("Add");
        JButton removeFeed = new JButton("Remove");
        JButton refreshFeed = new JButton("Refresh");
        addFeed.addActionListener(event -> addSubscription());
        removeFeed.addActionListener(event -> removeSubscription());
        refreshFeed.addActionListener(event -> refreshSelectedFeed());
        feedActions.add(addFeed);
        feedActions.add(removeFeed);
        feedActions.add(refreshFeed);

        subscriptionsList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        subscriptionsList.addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                refreshSelectedFeed();
            }
        });
        itemsList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        itemsList.addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting() && itemsList.getSelectedValue() != null) {
                showItem(itemsList.getSelectedValue());
            }
        });

        JPanel feedPanel = new JPanel(new BorderLayout(5, 5));
        feedPanel.add(feedActions, BorderLayout.NORTH);
        feedPanel.add(new JScrollPane(subscriptionsList), BorderLayout.CENTER);

        JPanel itemPanel = new JPanel(new BorderLayout(5, 5));
        itemPanel.add(new JScrollPane(itemsList), BorderLayout.CENTER);

        JPanel detailPanel = new JPanel(new BorderLayout(5, 5));
        detailPanel.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 0));
        detailPanel.add(feedTitle, BorderLayout.NORTH);
        summary.setEditable(false);
        summary.setLineWrap(true);
        summary.setWrapStyleWord(true);
        detailPanel.add(new JScrollPane(summary), BorderLayout.CENTER);
        JPanel detailFooter = new JPanel(new BorderLayout(5, 5));
        JButton openArticle = new JButton("Open article");
        openArticle.addActionListener(event -> openSelectedArticle());
        detailFooter.add(itemDate, BorderLayout.CENTER);
        detailFooter.add(openArticle, BorderLayout.EAST);
        detailPanel.add(detailFooter, BorderLayout.SOUTH);

        JSplitPane articleSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, itemPanel, detailPanel);
        articleSplit.setResizeWeight(0.45);
        JSplitPane mainSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, feedPanel, articleSplit);
        mainSplit.setResizeWeight(0.24);

        root.add(mainSplit, BorderLayout.CENTER);
        root.add(status, BorderLayout.SOUTH);
        setContentPane(root);
    }

    private void loadSubscriptions() throws IOException {
        for (URI subscription : subscriptionStore.list()) {
            subscriptionsModel.addElement(subscription);
        }
    }

    private void addSubscription() {
        String address = JOptionPane.showInputDialog(this, "RSS or Atom feed URL:", "Add Feed",
                JOptionPane.PLAIN_MESSAGE);
        if (address == null || address.isBlank()) {
            return;
        }
        try {
            URI subscription = SubscriptionStore.validateUri(address);
            subscriptionStore.subscribe(subscription.toString());
            if (!subscriptionsModel.contains(subscription)) {
                subscriptionsModel.addElement(subscription);
            }
            subscriptionsList.setSelectedValue(subscription, true);
        } catch (IOException | IllegalArgumentException exception) {
            showError("Could not add feed", exception);
        }
    }

    private void removeSubscription() {
        URI selected = subscriptionsList.getSelectedValue();
        if (selected == null) {
            return;
        }
        try {
            subscriptionStore.unsubscribe(selected);
            subscriptionsModel.removeElement(selected);
            itemsModel.clear();
            feedTitle.setText("Select a feed");
            summary.setText("");
            itemDate.setText(" ");
            status.setText("Feed removed.");
        } catch (IOException exception) {
            showError("Could not remove feed", exception);
        }
    }

    private void refreshSelectedFeed() {
        URI selected = subscriptionsList.getSelectedValue();
        if (selected == null) {
            return;
        }
        status.setText("Loading " + selected + " ...");
        Thread.startVirtualThread(() -> {
            try {
                Feed feed = feedFetcher.fetch(selected);
                SwingUtilities.invokeLater(() -> displayFeed(selected, feed));
            } catch (IOException exception) {
                SwingUtilities.invokeLater(() -> {
                    if (selected.equals(subscriptionsList.getSelectedValue())) {
                        status.setText("Feed could not be loaded.");
                        showError("Could not refresh feed", exception);
                    }
                });
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                SwingUtilities.invokeLater(() -> {
                    if (selected.equals(subscriptionsList.getSelectedValue())) {
                        status.setText("Feed refresh was interrupted.");
                    }
                });
            }
        });
    }

    private void displayFeed(URI address, Feed feed) {
        if (!address.equals(subscriptionsList.getSelectedValue())) {
            return;
        }
        itemsModel.clear();
        for (FeedItem item : feed.items()) {
            itemsModel.addElement(item);
        }
        feedTitle.setText(feed.title());
        status.setText(feed.items().size() + " articles from " + address);
        if (itemsModel.isEmpty()) {
            summary.setText("");
            itemDate.setText(" ");
        } else {
            itemsList.setSelectedIndex(0);
        }
    }

    private void showItem(FeedItem item) {
        feedTitle.setText(item.title());
        summary.setText(item.summary());
        itemDate.setText(item.published());
    }

    private void openSelectedArticle() {
        FeedItem item = itemsList.getSelectedValue();
        if (item == null || item.link().isBlank()) {
            return;
        }
        try {
            URI link = SubscriptionStore.validateUri(item.link());
            if (!Desktop.isDesktopSupported()) {
                throw new IOException("Opening web links is not supported on this system");
            }
            Desktop.getDesktop().browse(link);
        } catch (IOException | IllegalArgumentException exception) {
            showError("Could not open article", exception);
        }
    }

    private void showError(String action, Exception exception) {
        JOptionPane.showMessageDialog(this, action + ": " + exception.getMessage(),
                "RSS Reader Error", JOptionPane.ERROR_MESSAGE);
    }
}
