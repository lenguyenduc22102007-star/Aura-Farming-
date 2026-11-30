package test;

import controller.lifecyclemanager.SaveManager;
import javafx.animation.AnimationTimer;
import view.screen_controller.InGameController;

import java.nio.file.Path;
import java.util.Properties;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

public class FarmSessionLifecycleTest {
    private record FrameTimes(double first, double second) {}

    public static void main(String[] args) throws Exception {
        Path profile = FxFarm.startToolkit();
        try {
            FxFarm farm = FxFarm.onFx(FxFarm::new);
            try {
                Properties saved = new Properties();
                saved.setProperty("version", "1");
                saved.setProperty("view.clock24h", "true");
                saved.setProperty("view.elapsed", "327000");
                SaveManager.write(saved);
                InGameController first = FxFarm.onFx(() -> {
                    farm.game.continueFarm();
                    InGameController view = farm.view();
                    farm.game.returnToMainMenu();
                    farm.game.continueFarm();
                    if (farm.view() != view || (long) FxFarm.field(view, "elapsedTimeInDay") != 327000L) {
                        throw new AssertionError("Continue should keep the saved clock and the same session");
                    }
                    return view;
                });
                awaitFrames();
                FrameTimes before = FxFarm.onFx(() -> {
                    double oldTime = animationTime(first);
                    if (oldTime <= 0) throw new AssertionError("Farm A never started");
                    farm.game.startNewFarm("Farm B");
                    InGameController second = farm.view();
                    double newTime = animationTime(second);
                    return new FrameTimes(oldTime, newTime);
                });
                awaitFrames();
                FxFarm.onFx(() -> {
                    if (animationTime(first) != before.first()) throw new AssertionError("Farm A still ticks");
                    if (animationTime(farm.view()) <= before.second()) throw new AssertionError("Farm B never started");
                    return null;
                });
            } finally {
                FxFarm.onFx(() -> { farm.close(); return null; });
            }
            System.out.println("PASSED: FarmSessionLifecycleTest");
        } finally {
            FxFarm.finish(profile);
        }
    }

    private static double animationTime(InGameController view) throws Exception {
        return (double) FxFarm.field(view, "animTimeSec");
    }

    private static void awaitFrames() throws Exception {
        CompletableFuture<Void> frames = new CompletableFuture<>();
        FxFarm.onFx(() -> {
            new AnimationTimer() {
                int count;
                @Override
                public void handle(long now) {
                    if (++count == 3) {
                        stop();
                        frames.complete(null);
                    }
                }
            }.start();
            return null;
        });
        frames.get(30, TimeUnit.SECONDS);
    }
}
