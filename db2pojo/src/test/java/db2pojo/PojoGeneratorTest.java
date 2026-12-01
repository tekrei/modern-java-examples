package db2pojo;

import db2pojo.generator.PojoGenerator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PojoGeneratorTest {
    @Test
    void createsPascalCaseClassName() {
        assertEquals("UserProfile", PojoGenerator.getInstance().getClassName("USER_PROFILE"));
    }
}
