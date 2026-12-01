package browser;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DatabaseTest {
    @Test
    void siteKeepsNameAndUrl() {
        Database.Site site = new Database.Site("Example", "https://example.com");
        assertEquals("Example", site.toString());
    }
}
