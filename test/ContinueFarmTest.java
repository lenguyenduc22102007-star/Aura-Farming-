package test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.control.DialogPane;
import javafx.stage.Stage;
import javafx.stage.Window;
import view.screen_util.GameLauncher;

public class ContinueFarmTest {
    public static void main(String[] args) throws Exception {
        Path profile = Files.createTempDirectory("smartfarm-continue-test");
        System.setProperty("user.home", profile.toString());
        System.setProperty("user.dir", profile.toString());
        Path save = Files.createDirectory(profile.resolve("OnePieceFarm")).resolve("save.json");
        Platform.startup(() -> {});
        Platform.setImplicitExit(false);
        FutureTask<Void> cases = new FutureTask<>(() -> {
            for (String contents : List.of("version=2", "version=1\nday=?",
                    "version=1\nmoney=oops", "version=1\nweather=UNKNOWN", "version=1\nfarm.name=\\uQQQQ")) {
                byte[] original = contents.getBytes(StandardCharsets.US_ASCII);
                Files.write(save, original);
                Application app = (Application) Class.forName("Main").getConstructor().newInstance();
                Stage stage = new Stage();
                stage.setOpacity(0);
                try {
                    app.start(stage);
                    GameLauncher game = (GameLauncher) app;
                    AtomicBoolean warned = new AtomicBoolean();
                    Platform.runLater(() -> {
                        for (Window window : List.copyOf(Window.getWindows())) {
                            if (window.getScene().getRoot() instanceof DialogPane) {
                                warned.set(true);
                                window.hide();
                            }
                        }
                    });
                    game.continueFarm();
                    game.saveGame();
                    if (game.hasSession() || !Arrays.equals(original, Files.readAllBytes(save))) {
                        throw new AssertionError("Continue replaced or opened a rejected save: " + contents);
                    }
                    if (!warned.get()) throw new AssertionError("Missing load error for " + contents);
                } finally {
                    stage.hide();
                }
            }
            Files.writeString(save, "version=1\nfarm.name=Test Farm\nday=4\nmoney=71\n");
            Application app = (Application) Class.forName("Main").getConstructor().newInstance();
            Stage stage = new Stage();
            stage.setOpacity(0);
            try {
                app.start(stage);
                GameLauncher game = (GameLauncher) app;
                game.continueFarm();
                if (!game.hasSession() || !stage.getTitle().contains("Test Farm")) {
                    throw new AssertionError("A supported save should resume");
                }
            } finally {
                stage.hide();
            }
            return null;
        });
        try {
            Platform.runLater(cases);
            cases.get(90, TimeUnit.SECONDS);
            System.out.println("PASSED: ContinueFarmTest");
        } finally {
            Platform.exit();
            Files.deleteIfExists(save);
            Files.deleteIfExists(save.getParent());
            Files.deleteIfExists(profile);
        }
    }
}
