package test;

import controller.lifecyclemanager.GameManager;
import controller.lifecyclemanager.SaveManager;
import controller.shopmanager.ShopController;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;
import model.game_item.FishSpecies;
import model.player_inventory.Player;
/**
 * Tái hiện lỗi "Sổ Cá mất thành tích sau khi tải lại".
 * <p>
 * Luồng: bắt cùng loài hai lần (32,5 cm rồi 20 cm) + một con loài khác (25 cm)
 * → lưu thường ({@link GameLauncher#saveGame} trôi qua snapshot chung
 * {@code captureSave()} → {@code exportViewState}) → đụng lại tệp Properties
 * → khôi phục vào màn hình mới ({@code importViewState}) → kiểm tra.
 * <p>
 * Trước khi fix: tệp lưu không có khóa {@code journal.*} → kiểm tra thất bại.
 * Sau khi fix: {@code journal.count=2}, CA_RO = 2 lần / kỷ lục 32,5 cm, CA_CHEP
 * độc lập; bản lưu cũ không có {@code journal.count} vẫn mở được với sổ trống.
 */
public class FishingJournalSaveTest {
    public static void main(String[] args) throws Exception {
        Path profile = Files.createTempDirectory("smartfarm-journal-test");
        System.setProperty("user.home", profile.toString());
        Platform.startup(() -> {});
        FutureTask<Void> run = new FutureTask<>(() -> {
            // Điểm vào của game nằm trong package không tên (Main).
            Application app = (Application) Class.forName("Main").getConstructor().newInstance();
            GameLauncher game = (GameLauncher) app;
            Stage stage = new Stage();
            stage.setOpacity(0);
            try {
                app.start(stage);
                game.startNewFarm("Journal test");
                InGameController view = field(game, "ingameView", InGameController.class);
                Map<FishSpecies, Integer> counts = field(view, "fishCaughtCounts", Map.class);
                Map<FishSpecies, Double> maxes = field(view, "fishMaxCm", Map.class);

                // Ghi nhận giống hệt callback onFishCaught của FishingGame.
                record(counts, maxes, FishSpecies.CA_RO, 32.5);
                record(counts, maxes, FishSpecies.CA_RO, 20.0); // nhỏ hơn -> không làm giảm kỷ lục
                record(counts, maxes, FishSpecies.CA_CHEP, 25.0); // loài khác -> thống kê độc lập

                // Lưu thường (cùng cơ chế chụp ảnh chung với lưu tự động qua captureSave()).
                game.saveGame();
                Properties saved = SaveManager.read();
                check(saved != null, "Thiếu tệp lưu");
                check(Objects.equals("2", saved.getProperty("journal.count")), "journal.count phải là 2");
                check(Objects.equals("CA_RO", saved.getProperty("journal.0.species")), "journal.0.species phải là CA_RO");
                check(Objects.equals("2", saved.getProperty("journal.0.count")), "journal.0.count phải là 2");
                check(Objects.equals("32.5", saved.getProperty("journal.0.maxCm")), "journal.0.maxCm phải là 32.5 (giữ kỷ lục, không giảm xuống 20)");
                check(Objects.equals("CA_CHEP", saved.getProperty("journal.1.species")), "journal.1.species phải là CA_CHEP");
                check(Objects.equals("1", saved.getProperty("journal.1.count")), "journal.1.count phải là 1");
                check(Objects.equals("25.0", saved.getProperty("journal.1.maxCm")), "journal.1.maxCm phải là 25.0 (loài độc lập)");

                // Tải lại như màn hình mới: xóa sổ trên màn hiện tại rồi khôi phục từ bản lưu.
                counts.clear();
                maxes.clear();
                view.importViewState(saved);
                check(Objects.equals(Integer.valueOf(2), counts.get(FishSpecies.CA_RO)),
                        "sau tải CA_RO phải là 2 lần");
                check(Objects.equals(Double.valueOf(32.5), maxes.get(FishSpecies.CA_RO)),
                        "sau tải CA_RO kỷ lục phải giữ 32.5 cm");
                check(Objects.equals(Integer.valueOf(1), counts.get(FishSpecies.CA_CHEP)),
                        "sau tải CA_CHEP phải là 1 lần (thống kê độc lập)");
                check(Objects.equals(Double.valueOf(25.0), maxes.get(FishSpecies.CA_CHEP)),
                        "sau tải CA_CHEP kỷ lục phải là 25 cm");

                // Bản lưu cũ chưa có dữ liệu Sổ Cá vẫn mở được, hiển thị sổ trống, không ném ngoại lệ.
                Properties legacy = new Properties();
                legacy.setProperty("version", "1");
                legacy.setProperty("day", "1");
                legacy.setProperty("money", "0");
                view.importViewState(legacy);
                check(counts.isEmpty() && maxes.isEmpty(), "bản lưu cũ phải mở được với sổ cá trống");
            } finally {
                stage.hide();
            }
            return null;
        });
        try {
            Platform.runLater(run);
            run.get(90, TimeUnit.SECONDS);
            System.out.println("PASSED: FishingJournalSaveTest");
        } finally {
            Platform.exit();
            deleteProfile(profile);
        }
    }

import model.soil.FarmMap;
import view.screen_controller.InGameController;
import view.screen_util.GameLauncher;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

    private static void record(Map<FishSpecies, Integer> counts, Map<FishSpecies, Double> maxes,
                               FishSpecies species, double sizeCm) {
        counts.merge(species, 1, Integer::sum);
        double prev = maxes.getOrDefault(species, 0.0);
        if (sizeCm > prev) {
            maxes.put(species, sizeCm);
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    @SuppressWarnings("unchecked")
    private static <T> T field(Object owner, String name, Class<T> type) throws ReflectiveOperationException {
        var f = owner.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return type.cast(f.get(owner));
    }

    private static void deleteProfile(Path profile) {
        try {
            Files.deleteIfExists(profile.resolve("OnePieceFarm/save.json"));
            Files.deleteIfExists(profile.resolve("OnePieceFarm"));
            Files.deleteIfExists(profile);
        } catch (Exception ignored) {
        }
    }
}

