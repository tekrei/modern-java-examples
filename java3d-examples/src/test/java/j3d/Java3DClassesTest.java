package j3d;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class Java3DClassesTest {
    @Test
    void loadsMainJava3DExampleClasses() {
        assertDoesNotThrow(() -> Class.forName("j3d.DisplayFrame"));
        assertDoesNotThrow(() -> Class.forName("j3d.panels.ColoredBoxExample"));
        assertDoesNotThrow(() -> Class.forName("j3d.panels.SphereExample"));
    }
}
