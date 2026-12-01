package browser;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.InputStream;
import java.io.IOException;
import java.util.Objects;

class Database implements AutoCloseable {
    private static Database instance;

    private final Connection connection;

    private Database() {
        this(openConnection());
    }

    Database(Connection connection) {
        this.connection = Objects.requireNonNull(connection);
    }

    private static Connection openConnection() {
        try {
            Path databasePath = copyDatabaseToUserDirectory();
            return DriverManager.getConnection("jdbc:sqlite:" + databasePath);
        } catch (IOException | SQLException e) {
            throw new IllegalStateException("Unable to initialize browser database", e);
        }
    }

    private static Path copyDatabaseToUserDirectory() throws IOException {
        Path dataDirectory = Path.of(System.getProperty("user.home"), ".modern-java-examples");
        Files.createDirectories(dataDirectory);
        Path databasePath = dataDirectory.resolve("sites.db");
        if (Files.exists(databasePath)) {
            return databasePath;
        }
        try (InputStream resource = Database.class.getResourceAsStream("/sites.db")) {
            if (resource == null) {
                throw new IOException("Missing SimpleBrowser database resource");
            }
            Files.copy(resource, databasePath);
        }
        return databasePath;
    }

    static Database getInstance() {
        if (instance == null)
            instance = new Database();
        return instance;
    }

    ArrayList<String> getKategoriler() throws Exception {
        ArrayList<String> al = new ArrayList<>();
        try (var statement = connection.createStatement();
             ResultSet rs = statement.executeQuery("SELECT kategori FROM kategori")) {
            while (rs.next()) {
                al.add(rs.getString("kategori"));
            }
        }
        return al;
    }

    ArrayList<Site> getSiteler(int kategori) throws Exception {
        ArrayList<Site> al = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT isim, url FROM siteler WHERE kategori = ?")) {
            statement.setInt(1, kategori);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    al.add(new Site(rs.getString("isim"), rs.getString("url")));
                }
            }
        }
        return al;
    }

    void siteEkle(Site site, int kategori) throws Exception {
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO siteler (isim, url, kategori) VALUES (?, ?, ?)")) {
            statement.setString(1, site.isim());
            statement.setString(2, site.url());
            statement.setInt(3, kategori);
            statement.executeUpdate();
        }
    }

    void siteSil(String url) throws Exception {
        try (PreparedStatement statement = connection.prepareStatement("DELETE FROM siteler WHERE url = ?")) {
            statement.setString(1, url);
            statement.executeUpdate();
        }
    }

    @Override
    public void close() throws SQLException {
        connection.close();
    }

    record Site(String isim, String url) {
        @Override
        public String toString() {
            return isim;
        }
    }
}
