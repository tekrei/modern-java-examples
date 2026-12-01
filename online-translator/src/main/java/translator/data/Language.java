package translator.data;

public record Language(String description, String language) {
    public String getLanguage() {
        return language();
    }

    public String toString() {
        return description;
    }
}
