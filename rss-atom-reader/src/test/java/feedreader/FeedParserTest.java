package feedreader;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FeedParserTest {
    private final FeedParser parser = new FeedParser();

    @Test
    void parsesRssTitlesLinksAndDescriptions() throws IOException {
        String xml = """
                <?xml version="1.0" encoding="UTF-8"?>
                <rss version="2.0"><channel>
                  <title>Example RSS</title>
                  <item><title>First article</title><link>https://example.com/1</link>
                    <pubDate>Mon, 01 Dec 2025 12:00:00 GMT</pubDate><description>Summary</description></item>
                </channel></rss>
                """;

        Feed feed = parser.parse(input(xml));

        assertEquals("Example RSS", feed.title());
        assertEquals(1, feed.items().size());
        assertEquals("First article", feed.items().getFirst().title());
        assertEquals("https://example.com/1", feed.items().getFirst().link());
        assertEquals("Summary", feed.items().getFirst().summary());
    }

    @Test
    void parsesAtomNamespaceAndPrefersAlternateLink() throws IOException {
        String xml = """
                <?xml version="1.0" encoding="UTF-8"?>
                <feed xmlns="http://www.w3.org/2005/Atom">
                  <title>Example Atom</title>
                  <entry><title>Second article</title>
                    <link rel="self" href="https://example.com/feed/2"/>
                    <link rel="alternate" href="https://example.com/article/2"/>
                    <updated>2025-12-01T12:00:00Z</updated><summary>Atom summary</summary>
                  </entry>
                </feed>
                """;

        Feed feed = parser.parse(input(xml));

        assertEquals("Example Atom", feed.title());
        assertEquals(1, feed.items().size());
        assertEquals("https://example.com/article/2", feed.items().getFirst().link());
        assertEquals("2025-12-01T12:00:00Z", feed.items().getFirst().published());
    }

    @Test
    void rejectsXmlWithDoctypeDeclarations() {
        String xml = """
                <!DOCTYPE rss [<!ENTITY xxe SYSTEM "file:///etc/passwd">]>
                <rss version="2.0"><channel><title>&xxe;</title></channel></rss>
                """;

        assertThrows(IOException.class, () -> parser.parse(input(xml)));
    }

    private static ByteArrayInputStream input(String xml) {
        return new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));
    }
}
