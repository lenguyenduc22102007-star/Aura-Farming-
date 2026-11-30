package test;

import controller.lifecyclemanager.SaveManager;
import model.FishingJournal;
import model.game_item.FishSpecies;
import view.river.FishingGame.FishingCallbacks;

import java.nio.file.Path;
import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;

public class FishingJournalSaveTest {
    public static void main(String[] args) throws Exception {
        Path profile = FxFarm.startToolkit();
        try {
            checkRoundTrip(false);
            checkRoundTrip(true);

            Properties legacy = SaveManager.loadFarm().state();
            legacy.keySet().removeIf(key -> key.toString().startsWith("journal."));
            legacy.setProperty("farm.name", "Legacy journal");
            SaveManager.write(legacy);
            if (continueJournal("Legacy journal").totalCaught() != 0) {
                throw new AssertionError("A farm saved before the journal existed should open with an empty journal");
            }
            System.out.println("PASSED: FishingJournalSaveTest");
        } finally {
            FxFarm.finish(profile);
        }
    }

    private static void checkRoundTrip(boolean async) throws Exception {
        String name = async ? "Autosave journal" : "Manual journal";
        FxFarm.onFx(() -> {
            try (FxFarm farm = new FxFarm()) {
                farm.game.startNewFarm(name);
                var view = farm.view();
                if (!async) view.setAutosave(null); // Exercise manual saving independently.
                var fishing = FxFarm.field(view, "fishingGame");
                var catches = (FishingCallbacks) FxFarm.field(fishing, "callbacks");
                catches.onFishCaught(FishSpecies.CA_RO, 32.5, false, 0, 1);
                catches.onFishCaught(FishSpecies.CA_RO, 20.0, false, 0, 1);
                catches.onFishCaught(FishSpecies.CA_CHEP, 25.0, false, 0, 1);
                if (!async) farm.game.saveGame();
                // A completed catch must queue its save before the next JavaFX pulse.
                awaitWrites();
                var saved = SaveManager.loadFarm();
                if (saved == null || !name.equals(saved.name())
                        || !"2".equals(saved.state().getProperty("journal.count"))) {
                    throw new AssertionError("Completed catches missing from " + name + " on disk");
                }
            }
            return null;
        });

        FishingJournal journal = continueJournal(name);
        checkSpecies(journal, FishSpecies.CA_RO, 2, 32.5);
        checkSpecies(journal, FishSpecies.CA_CHEP, 1, 25.0);
    }

    private static void awaitWrites() throws Exception {
        var writerField = SaveManager.class.getDeclaredField("SAVE_EXECUTOR");
        writerField.setAccessible(true);
        var writer = (ExecutorService) writerField.get(null);
        writer.submit(() -> {}).get(10, TimeUnit.SECONDS);
    }

    private static FishingJournal continueJournal(String name) throws Exception {
        return FxFarm.onFx(() -> {
            try (FxFarm fresh = new FxFarm()) {
                fresh.game.continueFarm();
                if (!fresh.game.hasSession() || !fresh.stage.getTitle().endsWith(name)) {
                    throw new AssertionError("Continue failed to open " + name);
                }
                return (FishingJournal) FxFarm.field(fresh.view(), "fishJournal");
            }
        });
    }

    private static void checkSpecies(FishingJournal journal, FishSpecies species, int count, double maxCm) {
        if (journal.getCount(species.name()) != count || journal.getMaxCm(species.name()) != maxCm) {
            throw new AssertionError("Wrong restored stats for " + species + ", expected " + count + " / " + maxCm);
        }
    }
}
