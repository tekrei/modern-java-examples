package feedreader;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.io.IOException;
import java.nio.file.Path;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        Path subscriptionsFile = Path.of(System.getProperty("user.home"),
                ".modern-java-examples", "rss-atom-reader", "subscriptions.txt");
        SwingUtilities.invokeLater(() -> {
            try {
                new FeedReaderFrame(new SubscriptionStore(subscriptionsFile),
                        new FeedFetcher(new FeedParser())).setVisible(true);
            } catch (IOException exception) {
                JOptionPane.showMessageDialog(null, "Could not load subscriptions: " + exception.getMessage(),
                        "RSS Reader Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
