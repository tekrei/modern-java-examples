package browser;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.InputStream;
import java.io.IOException;

class Database {
    private static Database instance;

    private Statement stat;

    private Database() {
        try {
            Class.forName("org.sqlite.JDBC");
            Path databasePath = copyDatabaseToUserDirectory();
            Connection conn = DriverManager.getConnection("jdbc:sqlite:" + databasePath);
            stat = conn.createStatement();
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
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
        ResultSet rs = stat.executeQuery("SELECT * FROM kategori");
        ArrayList<String> al = new ArrayList<>();
        while (rs.next()) {
            al.add(rs.getString("kategori"));
        }
        rs.close();
        return al;
    }

    ArrayList<Site> getSiteler(int kategori) throws Exception {
        ResultSet rs = stat
                .executeQuery("SELECT * FROM siteler WHERE kategori="
                        + kategori);
        ArrayList<Site> al = new ArrayList<>();
        while (rs.next()) {
            al.add(new Site(rs.getString("isim"), rs.getString("url")));
        }
        rs.close();
        return al;
    }

    void siteEkle(Site site, int kategori) throws Exception {
        stat
                .executeUpdate("INSERT INTO siteler (isim, url, kategori) values ('"
                        + site.isim() + "','" + site.url() + "'," + kategori + ")");
    }

    void siteSil(String url) throws Exception {
        stat.executeUpdate("DELETE FROM siteler WHERE url='" + url + "'");
    }

    record Site(String isim, String url) {
        @Override
        public String toString() {
            return isim;
        }
    }
}
