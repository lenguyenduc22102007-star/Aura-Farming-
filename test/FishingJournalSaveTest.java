package test;

import controller.lifecyclemanager.SaveManager;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;
import model.game_item.FishSpecies;
import view.screen_controller.InGameController;
import view.screen_util.GameLauncher;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Properties;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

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
                model.FishingJournal journal = field(view, "fishJournal", model.FishingJournal.class);

                // Ghi nhận giống hệt callback onFishCaught của FishingGame.
                journal.recordCatch(FishSpecies.CA_RO.name(), 32.5);
                journal.recordCatch(FishSpecies.CA_RO.name(), 20.0); // nhỏ hơn -> không làm giảm kỷ lục
                journal.recordCatch(FishSpecies.CA_CHEP.name(), 25.0); // loài khác -> thống kê độc lập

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

                // Tải lại như màn hình mới: khôi phục từ bản lưu vào sổ cá hiện tại.
                view.importViewState(saved);
                check(Objects.equals(Integer.valueOf(2), journal.getCount("CA_RO")),
                        "sau tải CA_RO phải là 2 lần");
                check(Objects.equals(Double.valueOf(32.5), journal.getMaxCm("CA_RO")),
                        "sau tải CA_RO kỷ lục phải giữ 32.5 cm");
                check(Objects.equals(Integer.valueOf(1), journal.getCount("CA_CHEP")),
                        "sau tải CA_CHEP phải là 1 lần (thống kê độc lập)");
                check(Objects.equals(Double.valueOf(25.0), journal.getMaxCm("CA_CHEP")),
                        "sau tải CA_CHEP kỷ lục phải là 25 cm");

                // Bản lưu cũ chưa có dữ liệu Sổ Cá vẫn mở được, hiển thị sổ trống, không ném ngoại lệ.
                Properties legacy = new Properties();
                legacy.setProperty("version", "1");
                legacy.setProperty("day", "1");
                legacy.setProperty("money", "0");
                view.importViewState(legacy);
                check(journal.getCount("CA_RO") == 0, "bản lưu cũ phải mở được với sổ cá trống");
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
