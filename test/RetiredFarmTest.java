package test;

import controller.lifecyclemanager.SaveManager;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;

public class RetiredFarmTest {
    public static void main(String[] args) throws Exception {
        Path profile = Files.createTempDirectory("smartfarm-retired-test");
        System.setProperty("user.home", profile.toString());
        System.setProperty("user.dir", Files.createDirectory(profile.resolve("project")).toString());
        try {
            if (args.length == 0 || args[0].equals("legacy")) checkLegacySave(profile);
            if (args.length == 0 || args[0].equals("autosave")) checkPendingAutosave();
            System.out.println("PASSED: RetiredFarmTest");
        } finally {
            try (var files = Files.walk(profile)) {
                for (Path path : files.sorted(Comparator.reverseOrder()).toList()) Files.delete(path);
            }
        }
    }

    private static void checkLegacySave(Path profile) throws Exception {
        Path project = Path.of(System.getProperty("user.dir"));
        Path oldHome = Files.createDirectory(profile.resolve(".smartfarm"));
        List<Path> originals = List.of(project.resolve("save.json"),
                project.resolve("savegame.properties"), oldHome.resolve("savegame.properties"));
        String original = "version=1\nfarm.name=Legacy\n";
        for (Path file : originals) Files.writeString(file, original);
        check("Legacy".equals(SaveManager.loadFarm().name()), "first launch should import the old farm");
        SaveManager.delete();
        check(!SaveManager.exists() && SaveManager.loadFarm() == null, "legacy farm reappeared after deletion");
        for (Path file : originals) check(original.equals(Files.readString(file)), "legacy backup changed");
        SaveManager.write(snapshot("New farm"));
        check("New farm".equals(SaveManager.loadFarm().name()), "new farm should save after deletion");
        SaveManager.delete();
        check(SaveManager.loadFarm() == null, "second deletion restored a legacy farm");
    }

    private static void checkPendingAutosave() throws Exception {
        // Hold the single writer so the old snapshot is guaranteed to run after deletion.
        var field = SaveManager.class.getDeclaredField("SAVE_EXECUTOR");
        field.setAccessible(true);
        ExecutorService writer = (ExecutorService) field.get(null);
        CountDownLatch release = new CountDownLatch(1);
        var gate = writer.submit(() -> release.await(10, TimeUnit.SECONDS));
        try {
            SaveManager.write(snapshot("Before loss"));
            SaveManager.writeAsync(snapshot("Queued before loss"));
            SaveManager.delete();
        } finally {
            release.countDown();
        }
        check(gate.get(10, TimeUnit.SECONDS), "writer gate timed out");
        writer.submit(() -> {}).get(10, TimeUnit.SECONDS);
        check(!SaveManager.exists() && SaveManager.loadFarm() == null, "queued save revived a retired farm");
        SaveManager.writeAsync(snapshot("Next farm"));
        writer.submit(() -> {}).get(10, TimeUnit.SECONDS);
        check("Next farm".equals(SaveManager.loadFarm().name()), "new farm autosave should work");
    }

    private static Properties snapshot(String name) {
        Properties data = new Properties();
        data.setProperty("version", "1");
        data.setProperty("farm.name", name);
        return data;
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
