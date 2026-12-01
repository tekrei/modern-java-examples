package ds;

import ds.silo.Silo;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SiloTest {
    @Test
    void tracksStoredUnits() {
        Silo silo = new Silo("Test");
        assertEquals("Test:0", silo.toString());
    }
}
