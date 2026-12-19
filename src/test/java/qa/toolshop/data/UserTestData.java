package qa.toolshop.data;

import java.util.HashMap;
import java.util.Map;

import java.util.UUID;

public final class UserTestData {
    public static final String PASSWORD = "Qa!Toolshop#2026";

    private UserTestData () {}

    public static Map<String, Object> newUser() {

        String email = "qa." + UUID.randomUUID().toString().replace("-", "") + "@example.com";

        Map<String, Object> user = new HashMap<>();
        user.put("first_name", "Ivan");
        user.put("last_name", "Ivanov");
        user.put("phone", "0987654321");
        user.put("email", email);
        user.put("password", PASSWORD);
        user.put("dob", "1970-01-01");
        user.put("address", Map.of(
                "street", "Lenina str.",
                "house_number", "12",
                "city", "N. Novgorod",
                "state", "N. Nov. obl.",
                "country", "RU",
                "postal_code", "603003"
                ));

        return user;
    }
}
