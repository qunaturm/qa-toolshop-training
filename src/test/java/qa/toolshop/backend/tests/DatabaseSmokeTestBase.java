package qa.toolshop.backend.tests;

import org.testng.annotations.Test;
import qa.toolshop.backend.LocalApiTestBase;
import qa.toolshop.backend.db.DbClient;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import static org.assertj.core.api.Assertions.assertThat;

public class DatabaseSmokeTestBase extends LocalApiTestBase {

    @Test
    public void DatabaseIsAccessible() throws Exception {
        try (Connection connection = DbClient.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT COUNT(*) FROM products")) {
            assertThat(resultSet.next()).isTrue();
            assertThat(resultSet.getInt(1)).isPositive();
        }
    }
}
