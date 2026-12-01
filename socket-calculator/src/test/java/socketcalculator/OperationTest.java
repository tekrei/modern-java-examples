package socketcalculator;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InvalidClassException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OperationTest {
    @Test
    void storesOperationAndComputedResult() {
        Operation operation = new Operation(Operation.OperationType.ADD, 7, 5);
        operation.setResult(12);

        assertEquals(Operation.OperationType.ADD, operation.getOperationType());
        assertEquals(7, operation.getNumber1());
        assertEquals(5, operation.getNumber2());
        assertEquals(12f, operation.getResult());
    }

    @Test
    void inputFilterAllowsCalculatorOperations() throws Exception {
        Operation expected = new Operation(Operation.OperationType.ADD, 7, 5);
        var bytes = serialize(expected);

        try (var input = filteredInput(bytes)) {
            Operation actual = (Operation) input.readObject();
            assertEquals(expected.getOperationType(), actual.getOperationType());
        }
    }

    @Test
    void inputFilterRejectsOtherSerializedClasses() throws Exception {
        var bytes = serialize(new DisallowedPayload());

        try (var input = filteredInput(bytes)) {
            assertThrows(InvalidClassException.class, input::readObject);
        }
    }

    private static byte[] serialize(Serializable value) throws Exception {
        var bytes = new ByteArrayOutputStream();
        try (var output = new ObjectOutputStream(bytes)) {
            output.writeObject(value);
        }
        return bytes.toByteArray();
    }

    private static ObjectInputStream filteredInput(byte[] bytes) throws Exception {
        var input = new ObjectInputStream(new ByteArrayInputStream(bytes));
        input.setObjectInputFilter(OperationInputFilter.INSTANCE);
        return input;
    }

    private static final class DisallowedPayload implements Serializable {
        private static final long serialVersionUID = 1L;
    }
}
