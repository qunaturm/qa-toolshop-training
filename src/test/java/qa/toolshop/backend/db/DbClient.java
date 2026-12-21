package qa.toolshop.backend.db;

import qa.toolshop.config.TestConfig;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DbClient {

    private DbClient () { }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                TestConfig.dbUrl(),
                TestConfig.dbUser(),
                TestConfig.dbPassword()
        );
    }
}
