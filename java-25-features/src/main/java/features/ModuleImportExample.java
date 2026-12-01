package features;

import module java.base;

public final class ModuleImportExample {
    private ModuleImportExample() {
    }

    public static String summary() {
        var features = List.of("module imports", "Scoped Values", "flexible constructor bodies");
        return "Java 25 stable features: " + String.join(", ", features);
    }

    public static void main(String[] args) {
        System.out.println(summary());
    }
}
