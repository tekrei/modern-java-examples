package socketcalculator;

import org.junit.jupiter.api.Test;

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
    void operationTypeUsesStableWireCode() {
        assertEquals(0, Operation.OperationType.ADD.getWireCode());
        assertEquals(1, Operation.OperationType.MULTIPLY.getWireCode());
        assertEquals(2, Operation.OperationType.DIVIDE.getWireCode());
        assertEquals(3, Operation.OperationType.SUBTRACT.getWireCode());
        assertEquals(Operation.OperationType.ADD, Operation.OperationType.fromWireCode(0));
        assertEquals(Operation.OperationType.MULTIPLY, Operation.OperationType.fromWireCode(1));
        assertEquals(Operation.OperationType.DIVIDE, Operation.OperationType.fromWireCode(2));
        assertEquals(Operation.OperationType.SUBTRACT, Operation.OperationType.fromWireCode(3));
    }

    @Test
    void operationTypeRejectsUnknownWireCode() {
        assertThrows(IllegalArgumentException.class,
                () -> Operation.OperationType.fromWireCode(-1));
        assertThrows(IllegalArgumentException.class,
                () -> Operation.OperationType.fromWireCode(4));
    }
}
