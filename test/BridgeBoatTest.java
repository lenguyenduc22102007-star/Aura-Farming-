package test;

import javafx.animation.AnimationTimer;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.SnapshotParameters;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import view.river.BoatEntity;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class BridgeBoatTest {
    public static void main(String[] args) throws Exception {
        Path profile = FxFarm.startToolkit();
        try {
            FxFarm.onFx(() -> {
                try (FxFarm farm = new FxFarm()) {
                    farm.game.startNewFarm("Bridge crossing");
                    var view = farm.view();
                    var boat = (BoatEntity) FxFarm.field(view, "boatEntity");
                    var pane = (Pane) FxFarm.field(view, "entityPane");
                    var bridge = (ImageView) pane.lookup("#bridge");
                    var loop = (AnimationTimer) FxFarm.field(view, "gameLoop");
                    List<Node> moving = new ArrayList<>(boat.getNodes());
                    moving.add((Node) FxFarm.field(view, "playerCharacter"));
                    moving.add((Node) FxFarm.field(view, "luffyToolRig"));

                    // Put the passenger on board before the first simulated frame.
                    var aboard = BoatEntity.class.getDeclaredField("playerAboard");
                    aboard.setAccessible(true);
                    aboard.setBoolean(boat, true);
                    double left = bridge.getLayoutX();
                    double width = bridge.getFitWidth();
                    double halfBoat = BoatEntity.BOAT_WIDTH / 2;
                    double[] centers = {left + width * 0.2, left + width * 0.5, left + width * 0.8,
                            left + width + halfBoat + 10, left + width * 0.8, left + width * 0.5,
                            left + width * 0.2, left - halfBoat - 10};
                    double mapWidth = ((model.soil.FarmMap) FxFarm.field(view, "farmMap")).getWidth() * utils.Constant.CELL_SIZE;
                    for (double center : centers) {
                        double target = center - halfBoat;
                        double dir = Math.signum(target - boat.getBoatX());
                        while ((target - boat.getBoatX()) * dir > 0) {
                            double previousX = boat.getBoatX();
                            boat.rowHorizontal(dir, 1.0 / 60, mapWidth);
                            if (previousX == boat.getBoatX()) throw new AssertionError("Cannot reach the bridge");
                        }
                        loop.handle(System.nanoTime());
                        boolean partial = Math.abs(center - (left + width * 0.5)) > 1;
                        checkPixels(pane, bridge, boat, moving, partial);
                    }
                }
                return null;
            });
            System.out.println("PASSED: BridgeBoatTest");
        } finally {
            FxFarm.finish(profile);
        }
    }

    private static void checkPixels(Pane pane, ImageView bridge, BoatEntity boat,
                                    List<Node> moving, boolean expectExposedHull) {
        // Snapshot in world coordinates, independently of camera scrolling.
        pane.setTranslateX(0);
        pane.setTranslateY(0);
        var options = new SnapshotParameters();
        options.setFill(Color.TRANSPARENT);
        options.setViewport(new Rectangle2D(Math.floor(boat.getBoatX()) - 4, Math.floor(boat.getBoatY()) - 4,
                BoatEntity.BOAT_WIDTH + 8, BoatEntity.BOAT_HEIGHT + 16));
        var surroundings = pane.getChildren().stream().filter(node -> node != bridge && node.isVisible()).toList();
        surroundings.forEach(node -> node.setVisible(false));
        var mask = pane.snapshot(options, null);
        surroundings.forEach(node -> node.setVisible(true));
        var aboard = pane.snapshot(options, null).getPixelReader();
        var visible = moving.stream().filter(Node::isVisible).toList();
        visible.forEach(node -> node.setVisible(false));
        var empty = pane.snapshot(options, null).getPixelReader();
        visible.forEach(node -> node.setVisible(true));

        int deckPixels = 0;
        int exposedPixels = 0;
        var alpha = mask.getPixelReader();
        for (int y = 0; y < mask.getHeight(); y++) {
            for (int x = 0; x < mask.getWidth(); x++) {
                boolean changed = aboard.getArgb(x, y) != empty.getArgb(x, y);
                if ((alpha.getArgb(x, y) >>> 24) == 255) {
                    deckPixels++;
                    if (changed) throw new AssertionError("Boat painted over bridge pixel " + x + "," + y);
                } else if (changed) {
                    exposedPixels++;
                }
            }
        }
        if (!expectExposedHull && deckPixels == 0) throw new AssertionError("Missing deck in center snapshot");
        if (expectExposedHull && exposedPixels == 0) throw new AssertionError("Boat disappeared outside the deck");
    }
}
