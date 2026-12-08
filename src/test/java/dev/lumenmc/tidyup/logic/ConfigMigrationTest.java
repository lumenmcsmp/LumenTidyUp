package dev.lumenmc.tidyup.logic;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ConfigMigrationTest {
    @Test
    void copiesOldFilesOnceAndKeepsThem(@TempDir Path dir) throws Exception {
        Files.writeString(dir.resolve("tidyup-client.json"), "{\"a\":1}");
        Files.writeString(dir.resolve("tidyup-locks.json"), "{\"b\":2}");
        assertEquals(2, ConfigMigration.migrate(dir, "tidyup", "lumentidyup"));
        assertEquals("{\"a\":1}", Files.readString(dir.resolve("lumentidyup-client.json")));
        assertEquals("{\"b\":2}", Files.readString(dir.resolve("lumentidyup-locks.json")));
        assertTrue(Files.exists(dir.resolve("tidyup-client.json")));
        assertFalse(Files.exists(dir.resolve("lumentidyup-server.json")));
        // second run does nothing, even after the new file changed
        Files.writeString(dir.resolve("lumentidyup-client.json"), "changed");
        assertEquals(0, ConfigMigration.migrate(dir, "tidyup", "lumentidyup"));
        assertEquals("changed", Files.readString(dir.resolve("lumentidyup-client.json")));
    }

    @Test
    void neverOverwritesExistingNewFile(@TempDir Path dir) throws Exception {
        Files.writeString(dir.resolve("tidyup-server.json"), "old");
        Files.writeString(dir.resolve("lumentidyup-server.json"), "new");
        assertEquals(0, ConfigMigration.migrate(dir, "tidyup", "lumentidyup"));
        assertEquals("new", Files.readString(dir.resolve("lumentidyup-server.json")));
    }
}
