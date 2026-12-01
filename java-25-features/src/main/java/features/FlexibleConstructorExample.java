package features;

public final class FlexibleConstructorExample extends Account {
    private final int balance;

    public FlexibleConstructorExample(int balance) {
        if (balance < 0) {
            throw new IllegalArgumentException("Balance cannot be negative");
        }
        super("active");
        this.balance = balance;
    }

    public int balance() {
        return balance;
    }

}

class Account {
    private final String status;

    Account(String status) {
        this.status = status;
    }

    public String status() {
        return status;
    }
}
