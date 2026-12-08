package dev.lumenmc.tidyup.logic;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** One-time copy of the config files from the old TidyUp names (tidyup-*.json) to the LumenTidyUp ones. Never deletes the old file. */
public final class ConfigMigration {
    private ConfigMigration() {}

    public static final String[] SUFFIXES = {"client", "server", "locks"};

    /** Copies {@code <oldPrefix>-<s>.json} to {@code <newPrefix>-<s>.json} when the old exists and the new does not. Returns how many files were copied. */
    public static int migrate(Path dir, String oldPrefix, String newPrefix) {
        int n = 0;
        for (String s : SUFFIXES) {
            Path old = dir.resolve(oldPrefix + "-" + s + ".json");
            Path neu = dir.resolve(newPrefix + "-" + s + ".json");
            if (Files.isRegularFile(old) && !Files.exists(neu)) {
                try {
                    Files.copy(old, neu);
                    n++;
                } catch (IOException e) {
                    // best effort: the mod starts with defaults and the old file stays untouched
                }
            }
        }
        return n;
    }
}
