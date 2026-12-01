package feedreader;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Objects;

public final class FeedFetcher {
    private final HttpClient httpClient;
    private final FeedParser parser;

    public FeedFetcher(FeedParser parser) {
        this.parser = Objects.requireNonNull(parser);
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(5))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
    }

    public Feed fetch(URI address) throws IOException, InterruptedException {
        URI feedAddress = SubscriptionStore.validateUri(Objects.requireNonNull(address).toString());
        HttpRequest request = HttpRequest.newBuilder(feedAddress)
                .timeout(Duration.ofSeconds(15))
                .header("Accept", "application/atom+xml, application/rss+xml, application/xml, text/xml")
                .header("User-Agent", "ModernJavaExamples-RSS-Reader")
                .GET()
                .build();

        HttpResponse<InputStream> response = httpClient.send(request, HttpResponse.BodyHandlers.ofInputStream());
        try (InputStream body = response.body()) {
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new IOException("Feed request returned HTTP " + response.statusCode());
            }
            return parser.parse(body);
        }
    }
}
