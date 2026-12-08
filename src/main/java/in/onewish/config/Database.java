package in.onewish.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Map;

public final class Database {
    private Database() {}
    public static Connection connect() throws SQLException {
        if (Boolean.parseBoolean(System.getenv().getOrDefault("DEMO_MODE", "false"))) {
            try {
                Class.forName("org.h2.Driver");
            } catch (ClassNotFoundException e) {
                throw new SQLException("Embedded demo database is not available.", e);
            }
            return DriverManager.getConnection(
                    "jdbc:h2:mem:onewish;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1", "sa", "");
        }
        DatabaseSettings settings = DatabaseSettings.from(System.getenv());
        // Tomcat's webapp classloader can load JDBC providers after DriverManager's
        // initial service scan; explicitly initialize Connector/J in that case.
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC driver is not available.", e);
        }
        return DriverManager.getConnection(settings.url(), settings.user(), settings.password());
    }
}
