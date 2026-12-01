package browser;

import org.junit.jupiter.api.Test;

import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DatabaseTest {
    @Test
    void managesSitesUsingAnIsolatedSqliteDatabase() throws Exception {
        try (var database = createDatabase()) {
            assertEquals(java.util.List.of("Bookmarks"), database.getKategoriler());

            var site = new Database.Site("O'Brien", "https://example.com/?q=one");
            database.siteEkle(site, 1);
            assertEquals(java.util.List.of(site), database.getSiteler(1));

            database.siteSil(site.url());
            assertTrue(database.getSiteler(1).isEmpty());
        }
    }

    private Database createDatabase() throws SQLException {
        var connection = DriverManager.getConnection("jdbc:sqlite::memory:");
        try {
            try (Statement statement = connection.createStatement()) {
                statement.executeUpdate("CREATE TABLE kategori (kategori TEXT)");
                statement.executeUpdate("INSERT INTO kategori (kategori) VALUES ('Bookmarks')");
                statement.executeUpdate("CREATE TABLE siteler (isim TEXT, url TEXT, kategori INTEGER)");
            }
        } catch (SQLException exception) {
            connection.close();
            throw exception;
        }
        return new Database(connection);
    }
}
