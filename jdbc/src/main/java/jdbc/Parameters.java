package jdbc;

public record Parameters(String driver, String url, String user, String password, int maxConnection) {
    public Parameters(String driver, String url, String user, String password) {
        this(driver, url, user, password, 5);
    }

    public String getDriver() {
        return driver();
    }

    public String getUrl() {
        return url();
    }

    public String getUser() {
        return user();
    }

    public String getPassword() {
        return password();
    }

    public int getMaxConnection() {
        return maxConnection();
    }
}