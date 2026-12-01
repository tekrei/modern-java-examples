package notepad;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MainTest {
    @TempDir
    Path tempDirectory;

    @Test
    void readsAndWritesUtf8Text() throws Exception {
        var file = tempDirectory.resolve("example.txt").toFile();
        Main.writeText(file, "Hello, Java 25!");

        assertEquals("Hello, Java 25!", Main.readText(file));
    }
}
