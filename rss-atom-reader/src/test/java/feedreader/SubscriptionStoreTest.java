package feedreader;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SubscriptionStoreTest {
    @TempDir
    Path temporaryDirectory;

    @Test
    void persistsUniqueHttpSubscriptionsAndRemovesThem() throws IOException {
        var store = new SubscriptionStore(temporaryDirectory.resolve("config/subscriptions.txt"));
        String address = "https://example.com/feed.xml";

        store.subscribe(address);
        store.subscribe(address);
        assertEquals(List.of(URI.create(address)), store.list());

        store.unsubscribe(URI.create(address));
        assertEquals(List.of(), store.list());
    }

    @Test
    void acceptsOnlyAbsoluteHttpAndHttpsAddresses() {
        assertThrows(IllegalArgumentException.class, () -> SubscriptionStore.validateUri("file:///tmp/feed.xml"));
        assertThrows(IllegalArgumentException.class, () -> SubscriptionStore.validateUri("/feeds/latest.xml"));
    }
}
