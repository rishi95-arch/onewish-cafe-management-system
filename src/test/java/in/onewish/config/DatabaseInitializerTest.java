package in.onewish.config;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class DatabaseInitializerTest {
    @Test
    void splitsDatabaseScriptsOnStatementTerminators() {
        assertEquals(2, DatabaseInitializer.statements("CREATE TABLE a (id INT); INSERT INTO a VALUES (1); ").size());
    }

    @Test
    void rejectsUnsupportedOperationsBeforeAccessingDatabase() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> DatabaseInitializer.main(new String[]{"drop"}));
        assertTrue(error.getMessage().contains("schema or seed"));
    }
}
