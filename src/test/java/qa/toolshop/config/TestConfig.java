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
}
