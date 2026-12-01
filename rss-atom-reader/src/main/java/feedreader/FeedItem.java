package feedreader;

import java.util.Objects;

public record FeedItem(String title, String link, String published, String summary) {
    public FeedItem {
        Objects.requireNonNull(title);
        Objects.requireNonNull(link);
        Objects.requireNonNull(published);
        Objects.requireNonNull(summary);
    }

    @Override
    public String toString() {
        return title;
    }
}
