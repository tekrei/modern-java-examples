package jdbc;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ParametersTest {
    @Test
    void supportsDefaultAndCustomConnectionLimits() {
        Parameters defaults = new Parameters("org.sqlite.JDBC", "jdbc:sqlite:test.db", "sa", "");
        Parameters custom = new Parameters("org.sqlite.JDBC", "jdbc:sqlite:test.db", "sa", "", 12);

        assertEquals(5, defaults.getMaxConnection());
        assertEquals(12, custom.getMaxConnection());
        assertEquals("jdbc:sqlite:test.db", custom.getUrl());
    }
}
