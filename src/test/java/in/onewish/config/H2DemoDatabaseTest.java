package in.onewish.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.DriverManager;
import org.junit.jupiter.api.Test;

class H2DemoDatabaseTest {
    @Test
    void existingSchemaAndSampleSeedSupportDemoDatabaseWorkflows() throws Exception {
        Class.forName("org.h2.Driver");
        try (var connection = DriverManager.getConnection(
                "jdbc:h2:mem:onewish_demo_test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1", "sa", "")) {
            execute(connection, Files.readString(Path.of("database/schema.sql")));
            execute(connection, Files.readString(Path.of("database/seed.sql")));
            try (var statement = connection.createStatement();
                 var result = statement.executeQuery("SELECT (SELECT COUNT(*) FROM categories), (SELECT COUNT(*) FROM menu_items)")) {
                assertTrue(result.next());
                assertEquals(9, result.getInt(1));
                assertEquals(25, result.getInt(2));
            }
            try (var statement = connection.createStatement()) {
                statement.executeUpdate("UPDATE menu_items SET price=199.00 WHERE name='Cappuccino'");
                statement.executeUpdate("INSERT INTO orders(reference,customer_name,phone,fulfilment,status,total) VALUES('OW-0123456789ABCDEF0123456789ABCDEF','Demo Customer','9999999999','pickup','PLACED',199.00)");
                statement.executeUpdate("INSERT INTO order_items(order_id,menu_item_id,item_name,unit_price,quantity) SELECT 1,id,name,price,1 FROM menu_items WHERE name='Cappuccino'");
                statement.executeUpdate("UPDATE orders SET status='READY' WHERE reference='OW-0123456789ABCDEF0123456789ABCDEF'");
                statement.executeUpdate("INSERT INTO contact_messages(name,email,message) VALUES('Demo Customer','demo@example.test','Please call me back.')");
            }
            try (var statement = connection.createStatement();
                 var result = statement.executeQuery("SELECT o.status,oi.quantity,oi.unit_price,(SELECT COUNT(*) FROM contact_messages) FROM orders o JOIN order_items oi ON oi.order_id=o.id WHERE o.reference='OW-0123456789ABCDEF0123456789ABCDEF'")) {
                assertTrue(result.next());
                assertEquals("READY", result.getString(1));
                assertEquals(1, result.getInt(2));
                assertEquals("199.00", result.getBigDecimal(3).toPlainString());
                assertEquals(1, result.getInt(4));
            }
            try (var statement = connection.prepareStatement("SELECT COUNT(*) FROM orders WHERE (?='' OR status=?) AND (? IS NULL OR CAST(created_at AS DATE)=?)")) {
                statement.setString(1, "");
                statement.setString(2, "");
                statement.setDate(3, null);
                statement.setDate(4, null);
                try (var result = statement.executeQuery()) {
                    assertTrue(result.next());
                    assertEquals(1, result.getInt(1));
                }
            }
            try (var statement = connection.prepareStatement("SELECT COUNT(*),COALESCE(SUM(total),0) FROM orders")) {
                try (var result = statement.executeQuery()) {
                    assertTrue(result.next());
                    assertEquals(1, result.getInt(1));
                    assertEquals("199.00", result.getBigDecimal(2).toPlainString());
                }
            }
            try (var statement = connection.prepareStatement("SELECT id,reference,customer_name,status,total,created_at FROM orders WHERE (?='' OR status=?) AND (? IS NULL OR CAST(created_at AS DATE)=?) ORDER BY created_at DESC LIMIT 200")) {
                statement.setString(1, "");
                statement.setString(2, "");
                statement.setDate(3, null);
                statement.setDate(4, null);
                try (var result = statement.executeQuery()) {
                    assertTrue(result.next());
                    assertEquals("OW-0123456789ABCDEF0123456789ABCDEF", result.getString(2));
                    assertTrue(result.getTimestamp(6).toInstant().toString().length() > 0);
                }
            }
        }
    }

    private static void execute(java.sql.Connection connection, String script) throws Exception {
        try (var statement = connection.createStatement()) {
            for (String sql : DatabaseInitializer.statements(script)) statement.execute(sql);
        }
    }
}
