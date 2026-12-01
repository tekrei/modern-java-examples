package reflector;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClassParserTest {
    @Test
    void readsClassNameAndProperties() {
        assertEquals("java.util.ArrayList", ClassParser.getClassName(java.util.ArrayList.class));
        assertTrue(ClassParser.getListProperties(java.util.ArrayList.class).size() > 0);
    }

    @Test
    void createsInstanceThroughDefaultConstructor() {
        Object instance = ClassParser.createInstance(java.util.ArrayList.class);
        assertTrue(instance instanceof java.util.ArrayList);
    }
}
