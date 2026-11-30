package test;

import controller.lifecyclemanager.GameManager;
import controller.lifecyclemanager.SaveManager;
import javafx.animation.AnimationTimer;
import view.screen_controller.InGameController;
import view.screen_util.SceneRouter;

import java.nio.file.Path;
import java.util.Properties;

public class IndoorClockTest {
    public static void main(String[] args) throws Exception {
        Path profile = FxFarm.startToolkit();
        try {
            FxFarm.onFx(() -> {
                checkRoom("openCasinoOverlay");
                checkRoom("enterFactoryWithFade");
                return null;
            });
            System.out.println("PASSED: IndoorClockTest");
        } finally {
            FxFarm.finish(profile);
        }
    }

    private static void checkRoom(String enterRoom) throws Exception {
        Properties save = new Properties();
        save.setProperty("version", "1");
        save.setProperty("day", "4");
        save.setProperty("view.clock24h", "true");
        save.setProperty("view.elapsed", "599999"); // One millisecond before midnight.
        SaveManager.write(save);

        try (FxFarm farm = new FxFarm()) {
            farm.game.continueFarm();
            InGameController view = farm.view();
            AnimationTimer loop = (AnimationTimer) FxFarm.field(view, "gameLoop");
            GameManager session = GameManager.getInstance();

            // All three pulses run in one FX event, so no real pulse can interleave.
            long now = System.nanoTime();
            invoke(view, "togglePause");
            loop.handle(now);
            if (session.getCurrentDay() != 4 || elapsed(view) != 599999) {
                throw new AssertionError("Pause advanced the farm clock");
            }
            invoke(view, "togglePause");
            invoke(view, enterRoom);
            if (!((SceneRouter) FxFarm.field(view, "router")).hasOverlay()) {
                throw new AssertionError("Room did not open: " + enterRoom);
            }
            loop.handle(now + 20_000_000L);
            if (session.getCurrentDay() != 5 || elapsed(view) != 19) {
                throw new AssertionError("Midnight did not advance exactly once inside " + enterRoom);
            }
            loop.handle(now + 40_000_000L);
            if (session.getCurrentDay() != 5 || elapsed(view) != 39) {
                throw new AssertionError("Farm clock did not keep its normal pace inside " + enterRoom);
            }
            invoke(view, "togglePause"); // Exit the room through its own close handler.
        }
    }

    private static long elapsed(InGameController view) throws Exception {
        return (long) FxFarm.field(view, "elapsedTimeInDay");
    }

    private static void invoke(InGameController view, String methodName) throws Exception {
        var method = InGameController.class.getDeclaredMethod(methodName);
        method.setAccessible(true);
        method.invoke(view);
    }
}
