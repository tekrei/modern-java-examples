package socketcalculator;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
}
