package feedreader;

import java.util.List;
import java.util.Objects;

public record Feed(String title, List<FeedItem> items) {
    public Feed {
        Objects.requireNonNull(title);
        items = List.copyOf(items);
    }
}
