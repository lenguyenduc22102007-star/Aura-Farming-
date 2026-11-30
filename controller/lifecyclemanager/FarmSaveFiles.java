package controller.lifecyclemanager;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.Properties;

/** On-disk save slot and legacy import. SaveManager serializes changes to this slot. */
final class FarmSaveFiles {
    private FarmSaveFiles() {}

    private static Path currentFile() {
        return Paths.get(System.getProperty("user.home"), "OnePieceFarm", "save.json");
    }

    private static Path legacyMarker(Path target) {
        return target.resolveSibling("legacy-import-complete");
    }

    private static void finishLegacyImport(Path target) throws IOException {
        Files.createDirectories(target.getParent());
        Files.write(legacyMarker(target), new byte[0], StandardOpenOption.CREATE, StandardOpenOption.WRITE);
    }

    static Path fileForRead() {
        Path target = currentFile();
        migrateLegacySaveIfNeeded(target);
        return target;
    }

    /** Import an old profile once. A retired farm keeps the marker so reopening the game skips its backups. */
    private static void migrateLegacySaveIfNeeded(Path target) {
        if (Files.exists(target) || Files.exists(legacyMarker(target))) return;
        Path[] legacyCandidates = new Path[] {
            Paths.get(System.getProperty("user.dir"), "save.json"),
            Paths.get(System.getProperty("user.dir"), "savegame.properties"),
            Paths.get(System.getProperty("user.home"), ".smartfarm", "savegame.properties")
        };
        for (Path legacy : legacyCandidates) {
            if (Files.isRegularFile(legacy)) {
                try {
                    Files.createDirectories(target.getParent());
                    Files.copy(legacy, target, StandardCopyOption.REPLACE_EXISTING);
                    finishLegacyImport(target);
                    System.out.println("[SaveManager] Migrated legacy save from " + legacy + " -> " + target);
                    return;
                } catch (IOException e) {
                    System.err.println("[SaveManager] Could not migrate legacy save: " + e);
                }
            }
        }
    }

    static void retire() {
        Path target = currentFile();
        try {
            finishLegacyImport(target);
            Files.deleteIfExists(target);
        } catch (IOException failure) {
            System.err.println("Could not retire farm save at " + target + ": " + failure);
        }
    }

    static boolean write(Properties p) {
        Path target = currentFile();
        Path tmp = target.resolveSibling("savegame.tmp");
        try {
            Files.createDirectories(target.getParent());
            try (OutputStream out = Files.newOutputStream(tmp)) {
                p.store(out, "Smart Farm save");
            }
            Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
            return true;
        } catch (IOException e) {
            System.err.println("Could not save game: " + e);
            return false;
        }
    }
}
