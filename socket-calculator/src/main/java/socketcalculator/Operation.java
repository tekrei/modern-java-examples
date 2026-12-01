package socketcalculator;

/**
 * This class is used to transfer data over socket, hence it should be
 * represented as primitive fields in the socket protocol.
 */
class Operation {
    private final OperationType operationType;
    private final int number1;
    private final int number2;
    private float result;

    Operation(OperationType operation, int number1, int number2) {
        super();
        this.operationType = operation;
        this.number1 = number1;
        this.number2 = number2;
    }

    float getResult() {
        return result;
    }

    void setResult(float result) {
        this.result = result;
    }

    OperationType getOperationType() {
        return operationType;
    }

    int getNumber1() {
        return number1;
    }

    int getNumber2() {
        return number2;
    }

    enum OperationType {
        ADD(0), MULTIPLY(1), DIVIDE(2), SUBTRACT(3);

        private final int wireCode;

        OperationType(int wireCode) {
            this.wireCode = wireCode;
        }

        int getWireCode() {
            return wireCode;
        }

        static OperationType fromWireCode(int wireCode) {
            for (OperationType operationType : values()) {
                if (operationType.wireCode == wireCode) {
                    return operationType;
                }
            }
            throw new IllegalArgumentException("Invalid operation code: " + wireCode);
        }
    }
}
