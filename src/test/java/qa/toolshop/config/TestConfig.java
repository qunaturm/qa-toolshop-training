package qa.toolshop.config;

public final class TestConfig {
    private TestConfig() {    }

    public static String apiBaseUrl() {
        String url = System.getenv("API_BASE_URL");
        if (url == null || url.isBlank()) {
            url = "https://api.practicesoftwaretesting.com";
        }
        return url;
    }

    public static String apiLocalUrl() {
        return getEnvOrDefault("LOCAL_API_URL", "http://localhost:8091");
    }

    public static String uiBaseUrl() {
        return getEnvOrDefault("UI_BASE_URL", "https://practicesoftwaretesting.com");
    }

    public static String dbUrl() {
        return getEnvOrDefault("DB_URL", "jdbc:mysql://localhost:3306/toolshop");
    }

    public static String dbUser() {
        return getEnvOrDefault("DB_USER", "root");
    }

    public static String dbPassword() {
        return getEnvOrDefault("DB_PASSWORD", "root");
    }

    private static String getEnvOrDefault(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? fallback : value;
    }
}
