package in.onewish.config;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;

/** Explicit, one-shot database initializer; it is never invoked during app startup. */
public final class DatabaseInitializer {
    private DatabaseInitializer() {}

    public static void main(String[] args) throws Exception {
        if (args.length != 1 || !(args[0].equals("schema") || args[0].equals("seed"))) {
            throw new IllegalArgumentException("Choose exactly one operation: schema or seed.");
        }
        String operation = args[0];
        Path script = scriptPath(operation + ".sql");
        try (Connection connection = Database.connect()) {
            if (operation.equals("seed")) {
                requireEmptyDatabase(connection);
                connection.setAutoCommit(false);
            }
            try (Statement statement = connection.createStatement()) {
                for (String sql : statements(Files.readString(script))) statement.execute(sql);
            } catch (Exception e) {
                if (operation.equals("seed")) connection.rollback();
                throw e;
            }
            if (operation.equals("seed")) connection.commit();
        }
        System.out.println(operation.equals("schema") ? "Schema applied." : "Sample menu seeded.");
    }

    static List<String> statements(String script) {
        return java.util.Arrays.stream(script.split(";"))
                .map(String::trim)
                .filter(sql -> !sql.isEmpty())
                .toList();
    }

    private static void requireEmptyDatabase(Connection connection) throws Exception {
        try (Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT "
                     + "(SELECT COUNT(*) FROM users) + (SELECT COUNT(*) FROM categories) "
                     + "+ (SELECT COUNT(*) FROM menu_items) + (SELECT COUNT(*) FROM orders) "
                     + "+ (SELECT COUNT(*) FROM order_items) + (SELECT COUNT(*) FROM contact_messages)")) {
            result.next();
            if (result.getLong(1) != 0) {
                throw new IllegalStateException("Refusing to seed: the database already has application records.");
            }
        }
    }

    private static Path scriptPath(String fileName) {
        Path local = Path.of("database", fileName);
        if (Files.isRegularFile(local)) return local;
        return Path.of("/opt/onewish/database", fileName);
    }
}
