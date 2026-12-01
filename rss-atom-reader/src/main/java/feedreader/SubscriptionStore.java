package feedreader;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

public final class SubscriptionStore {
    private final Path subscriptionsFile;

    public SubscriptionStore(Path subscriptionsFile) {
        this.subscriptionsFile = Objects.requireNonNull(subscriptionsFile).toAbsolutePath().normalize();
    }

    public List<URI> list() throws IOException {
        if (!Files.exists(subscriptionsFile)) {
            return List.of();
        }
        List<URI> subscriptions = new ArrayList<>();
        for (String line : Files.readAllLines(subscriptionsFile, StandardCharsets.UTF_8)) {
            if (!line.isBlank()) {
                try {
                    subscriptions.add(validateUri(line));
                } catch (IllegalArgumentException exception) {
                    throw new IOException("Invalid subscription stored in " + subscriptionsFile, exception);
                }
            }
        }
        return List.copyOf(new LinkedHashSet<>(subscriptions));
    }

    public void subscribe(String address) throws IOException {
        URI uri = validateUri(address);
        Set<URI> subscriptions = new LinkedHashSet<>(list());
        if (subscriptions.add(uri)) {
            write(subscriptions);
        }
    }

    public void unsubscribe(URI address) throws IOException {
        URI uri = validateUri(Objects.requireNonNull(address).toString());
        Set<URI> subscriptions = new LinkedHashSet<>(list());
        if (subscriptions.remove(uri)) {
            write(subscriptions);
        }
    }

    public static URI validateUri(String address) {
        URI uri = URI.create(Objects.requireNonNull(address).strip()).normalize();
        String scheme = uri.getScheme();
        if (uri.getHost() == null || scheme == null
                || !(scheme.toLowerCase(Locale.ROOT).equals("http")
                || scheme.toLowerCase(Locale.ROOT).equals("https"))) {
            throw new IllegalArgumentException("Feed address must be an absolute HTTP or HTTPS URL");
        }
        return uri;
    }

    private void write(Set<URI> subscriptions) throws IOException {
        Path parent = subscriptionsFile.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        List<String> addresses = subscriptions.stream().map(URI::toASCIIString).toList();
        Files.write(subscriptionsFile, addresses, StandardCharsets.UTF_8);
    }
}
