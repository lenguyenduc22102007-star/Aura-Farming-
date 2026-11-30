package test;

import controller.lifecyclemanager.GameManager;
import controller.lifecyclemanager.SaveManager;
import controller.shopmanager.ShopController;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import model.game_item.AnimalProductItem;
import model.player_inventory.Player;
import model.soil.FarmMap;
import view.fx.DroppedItemSystem;
import view.screen_controller.InGameController;
import view.screen_util.GameLauncher;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

public class SaveRoundTripTest {
    public static void main(String[] args) throws Exception {
        Path profile = Files.createTempDirectory("smartfarm-save-test");
        System.setProperty("user.home", profile.toString());
        Platform.startup(() -> {});
        FutureTask<Void> run = new FutureTask<>(() -> {
            // The game's entry point lives in Java's unnamed package.
            Application app = (Application) Class.forName("Main").getConstructor().newInstance();
            GameLauncher game = (GameLauncher) app;
            Stage stage = new Stage();
            stage.setOpacity(0);
            try {
                app.start(stage);
                game.startNewFarm("Save test");
                InGameController view = field(game, "ingameView", InGameController.class);
                DroppedItemSystem drops = field(view, "droppedItemSystem", DroppedItemSystem.class);
                AnimalProductItem milk = AnimalProductItem.forAnimalType(1);

                drops.spawnDrop(milk, null, 40, 40, 1);
                game.saveGame();
                checkMilk(SaveManager.read(), milk, 1);
                game.saveGame();
                checkMilk(SaveManager.read(), milk, 1);

                drops.spawnDrop(milk, null, 40, 40, 1);
                app.getClass().getMethod("saveGameAsync").invoke(app);
                long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
                Properties saved;
                do {
                    saved = SaveManager.read();
                    if (saved != null && saved.containsValue(milk.getName() + "|2|" + milk.getPrice())) break;
                    Thread.sleep(20);
                } while (System.nanoTime() < deadline);
                checkMilk(saved, milk, 2);
                checkAnimalSave(view, game, ",true", true);
                checkAnimalSave(view, game, ",false", false);
                checkAnimalSave(view, game, "", false); // legacy five-field record
                checkManualSaveRetry(game, profile);
            } finally {
                stage.hide();
            }
            return null;
        });
        try {
            Platform.runLater(run);
            run.get(90, TimeUnit.SECONDS);
            System.out.println("PASSED: SaveRoundTripTest");
        } finally {
            Platform.exit();
            Files.deleteIfExists(profile.resolve("OnePieceFarm/save.json"));
            Files.deleteIfExists(profile.resolve("OnePieceFarm"));
            Files.deleteIfExists(profile);
        }
    }

    private static void checkManualSaveRetry(GameLauncher game, Path profile) throws Exception {
        var pause = field(game, "pauseController", view.screen_controller.PauseController.class);
        Button save = field(pause, "btnSaveGame", Button.class);
        Label feedback = field(pause, "saveFeedbackLabel", Label.class);
        Player player = field(game, "player", Player.class);
        Properties previous = SaveManager.read();
        player.addMoney(37);

        Path blocked = Files.createDirectory(profile.resolve("OnePieceFarm/savegame.tmp"));
        try {
            save.fire();
            if (!feedback.getText().contains("Chưa lưu được") || !previous.equals(SaveManager.read())) {
                throw new AssertionError("A failed save should warn the player and preserve the old save");
            }
        } finally {
            Files.delete(blocked);
        }
        save.fire();
        if (!feedback.getText().contains("Đã lưu") || SaveManager.loadFarm().money() != player.getMoney()) {
            throw new AssertionError("Retry should save the current balance and confirm success");
        }
    }

    private static void checkAnimalSave(InGameController view, GameLauncher game, String flag, boolean expected) {
        Properties saved = SaveManager.read();
        saved.setProperty("animal.count", "1");
        saved.setProperty("animal.0", "1,400,400,2,true" + flag);
        view.importViewState(saved);
        game.saveGame();
        String[] fields = SaveManager.read().getProperty("animal.0").split(",");
        if (fields.length != 6 || !"2".equals(fields[3]) || !"true".equals(fields[4])
                || !Boolean.toString(expected).equals(fields[5])) {
            throw new AssertionError("Unexpected restored animal: " + String.join(",", fields));
        }
    }

    private static void checkMilk(Properties saved, AnimalProductItem milk, int expected) {
        if (saved == null) throw new AssertionError("Missing save");
        Player restored = new Player();
        GameManager gm = GameManager.getInstance();
        SaveManager.applyModel(saved, gm, restored, new FarmMap(1, 1), new ShopController(restored, gm));
        int actual = restored.getInventory().getItemCount(milk);
        if (actual != expected) throw new AssertionError("Expected " + expected + " milk, got " + actual);
    }

    private static <T> T field(Object owner, String name, Class<T> type) throws ReflectiveOperationException {
        var field = owner.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return type.cast(field.get(owner));
    }
}
