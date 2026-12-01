package features;

public final class ScopedValueExample {
    private static final ScopedValue<String> REQUEST_ID = ScopedValue.newInstance();

    private ScopedValueExample() {
    }

    public static String handleRequest(String requestId) {
        var response = new StringBuilder();
        ScopedValue.where(REQUEST_ID, requestId)
                .run(() -> response.append("Handling request ").append(REQUEST_ID.get()));
        return response.toString();
    }

    public static String currentRequestId() {
        return REQUEST_ID.get();
    }
}
