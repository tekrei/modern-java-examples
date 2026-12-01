package features;

import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class Java25FeaturesTest {
    @Test
    void moduleImportExampleProducesStableSummary() {
        assertEquals(
                "Java 25 stable features: module imports, Scoped Values, flexible constructor bodies",
                ModuleImportExample.summary()
        );
    }

    @Test
    void scopedValueIsBoundOnlyDuringRequestHandling() {
        assertEquals("Handling request request-42", ScopedValueExample.handleRequest("request-42"));
        assertThrows(NoSuchElementException.class, ScopedValueExample::currentRequestId);
    }

    @Test
    void flexibleConstructorValidatesBeforeCallingSuper() {
        var account = new FlexibleConstructorExample(250);
        assertEquals(250, account.balance());
        assertEquals("active", account.status());
        assertThrows(IllegalArgumentException.class, () -> new FlexibleConstructorExample(-1));
    }
}
