package test;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;
import view.screen_controller.InGameController;
import view.screen_util.GameLauncher;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

/** One instance of the game in a temporary player profile for JavaFX integration tests. */
final class FxFarm implements AutoCloseable {
    final Application app;
    final GameLauncher game;
    private final Stage stage = new Stage();

    FxFarm() throws Exception {
        // Main lives in the unnamed package.
        app = (Application) Class.forName("Main").getConstructor().newInstance();
        game = (GameLauncher) app;
        stage.setOpacity(0);
        app.start(stage);
    }

    InGameController view() throws ReflectiveOperationException {
        return (InGameController) field(app, "ingameView");
    }

    static Object field(Object owner, String name) throws ReflectiveOperationException {
        var field = owner.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(owner);
    }

    static <T> T onFx(Callable<T> action) throws Exception {
        FutureTask<T> task = new FutureTask<>(action);
        Platform.runLater(task);
        return task.get(90, TimeUnit.SECONDS);
    }

    static Path startToolkit() throws Exception {
        Path profile = Files.createTempDirectory("smartfarm-test");
        System.setProperty("user.home", profile.toString());
        System.setProperty("user.dir", profile.toString());
        Platform.startup(() -> Platform.setImplicitExit(false));
        return profile;
    }

    static void finish(Path profile) throws Exception {
        Platform.exit();
        try (var files = Files.walk(profile)) {
            for (Path path : files.sorted(Comparator.reverseOrder()).toList()) Files.delete(path);
        }
    }

    @Override
    public void close() throws Exception {
        // App.stop() saves the session, which would mask a failed autosave in tests.
        if (view() != null) view().stopGameLoop();
        stage.hide();
    }
}
