package view.ui;

import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.OverrunStyle;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Ellipse;
import model.factory.FactoryManager;
import model.factory.FactoryManager.LineRecipe;
import model.factory.FactoryManager.ProductionLine;
import model.factory.MarketManager;
import model.game_item.AnimalProductItem;
import model.game_item.FactoryProductItem;
import model.game_item.HarvestedCropItem;
import model.game_item.Item;
import model.player_inventory.Player;
import view.assets.Assets;
import view.fx.SoundHook;

import java.net.URL;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

/**
 * Bản đồ nội thất 2D Nhà Máy Sản Xuất (Factory Interior Scene) cho phép điều khiển nhân vật đi lại tự do,
 * tương tác trực tiếp tại Kho Nguyên Liệu, 3 Dây Chuyền Sản Xuất, Kho Thành Phẩm và Cửa Ra Vào:
 * - Dựng bằng TileMap nền đá liền mạch (factory_floor_stone.png, smooth = false) + hệ thống InteractiveStation độc lập.
 * - Có va chạm tường/máy móc, xếp lớp 2.5D (Y-Sorting) giữa nhân vật và máy móc.
 * - Hiệu ứng sống động 60 FPS: nguyên liệu & thành phẩm trượt thật trên băng chuyền theo cấp độ tốc độ,
 *   máy rung nhẹ 1px + hạt hơi nước/tia sáng + thanh tiến trình mini trên đầu máy + chấm chờ nạp trên phễu.
 * - Giữ nguyên 100% logic dữ liệu sản xuất (FactoryManager, MarketManager, chạy ngầm khi rời xưởng).
 */
public class FactoryView extends StackPane {

    private static final double SCENE_W = 1280.0;
    private static final double SCENE_H = 720.0;
    private static final double HUD_H = 44.0;
    private static final double ROOM_W = SCENE_W;
    private static final double ROOM_H = SCENE_H - HUD_H; // 676.0
    private static final double WALL_TOP = 58.0;
    private static final double WALL_SIDE = 36.0;
    private static final double WALL_BOT = 40.0;
    private static final double DOOR_MIN_X = 576.0;
    private static final double DOOR_MAX_X = 704.0;

    private static final double PLAYER_SPEED = 245.0;
    private static final double PLAYER_HIT_W = 28.0;
    private static final double PLAYER_HIT_H = 18.0;
    private static final String FONT_PIXEL = "'Consolas', 'Courier New', monospace";

    private enum StationType {
        EXIT_DOOR,
        RAW_STORAGE,
        LINE_CONTROL,
        OUTPUT_PALLET
    }

    private static final class InteractiveStation {
        final StationType type;
        final int lineIndex; // 0..2 cho LINE_CONTROL, -1 cho trạm khác
        final String promptText;
        final Rectangle2D interactZone;
        final Rectangle2D highlightBox;
        final double anchorX;
        final double anchorY;

        InteractiveStation(StationType type, int lineIndex, String promptText,
                           Rectangle2D interactZone, Rectangle2D highlightBox) {
            this.type = type;
            this.lineIndex = lineIndex;
            this.promptText = promptText;
            this.interactZone = interactZone;
            this.highlightBox = highlightBox;
            this.anchorX = highlightBox.getMinX() + highlightBox.getWidth() * 0.5;
            this.anchorY = highlightBox.getMinY();
        }
    }

    private static final class LineVisual {
        final int lineIndex;
        ImageView hopperView;
        ImageView inBeltView;
        ImageView machineView;
        ImageView outBeltView;
        double machineBaseX;
        double machineBaseY;
        double machineW;
        double machineH;
        double hopperCenterX;
        double hopperTopY;
        double beltY;
        double inBeltStartX, inBeltEndX;
        double outBeltStartX, outBeltEndX;
        double steamTimer = 0.0;

        LineVisual(int lineIndex) {
            this.lineIndex = lineIndex;
        }
    }

    private static final class SteamParticle {
        double x, y, vx, vy, age, maxAge, size;
        boolean spark;

        SteamParticle(double x, double y, double vx, double vy, double maxAge, double size, boolean spark) {
            this.x = x; this.y = y; this.vx = vx; this.vy = vy;
            this.age = 0.0; this.maxAge = maxAge; this.size = size; this.spark = spark;
        }
    }

    private final Player player;
    private final FactoryManager factoryManager;
    private final MarketManager marketManager;
    private final IntConsumer onMoneyEarnedQuestHook;
    private final Consumer<String> onToast;
    private final Runnable onExitFactory;

    // HUD đỉnh màn hình gọn gàng
    private final Label hudHotBanner = new Label();
    private final Label hudBalanceLabel = new Label();
    private final Label hudOutputBadge = new Label();
    private final Label floatingToast = new Label();
    private double toastTimerSec = 0.0;

    // Lớp thế giới nội thất 2D
    private final Pane roomRoot = new Pane();
    private final Canvas floorAndWallCanvas = new Canvas(ROOM_W, ROOM_H);
    private final Pane worldEntityPane = new Pane();
    private final Canvas liveFxCanvas = new Canvas(ROOM_W, ROOM_H); // vật phẩm băng chuyền, thanh tiến trình, khói, highlight
    private final Label interactPromptLabel = new Label();

    // Lớp popup tương tác nhỏ khi bấm [F] hoặc click máy/kho
    private final StackPane popupBackdrop = new StackPane();
    private int openLinePopupIdx = -1; // >=0 nếu đang mở popup điều khiển dây chuyền đó
    private ProgressBar popupLineProgressBar = null;
    private Label popupLineTimerLabel = null;
    private Label popupLineQueueLabel = null;
    private boolean openOutputPopupActive = false;

    // Dữ liệu va chạm, trạm tương tác & 3 dây chuyền
    private final List<Rectangle2D> solidColliders = new ArrayList<>();
    private final List<InteractiveStation> stations = new ArrayList<>();
    private final LineVisual[] lineVisuals = new LineVisual[3];
    private final List<SteamParticle> particles = new ArrayList<>();
    private final Random rng = new Random(77L);

    // Nhân vật Luffy điều khiển trực tiếp trong nhà máy
    private final Pane playerNode = new Pane();
    private final ImageView luffyView = new ImageView();
    private final Map<String, Image[]> luffyIdleByDir = new HashMap<>();
    private final Map<String, Image[]> luffyRunByDir = new HashMap<>();
    private double playerX = 640.0; // tâm chân nhân vật
    private double playerY = 594.0;
    private String facingDir = "up";
    private boolean facingLeft = false;
    private double animTimeSec = 0.0;

    // Input & vòng lặp 60 FPS
    private final Set<KeyCode> pressedKeys = new HashSet<>();
    private InteractiveStation activeNearbyStation = null;
    private AnimationTimer loopTimer;
    private long lastNanos = 0L;
    private double elapsedSec = 0.0;
    private double beltPhase = 0.0;
    private int lastOutputSnapshotHash = -999;

    public FactoryView(Player player,
                       FactoryManager factoryManager,
                       MarketManager marketManager,
                       IntConsumer onMoneyEarnedQuestHook,
                       Consumer<String> onToast,
                       Runnable onExitFactory) {
        this.player = player;
        this.factoryManager = factoryManager;
        this.marketManager = marketManager;
        this.onMoneyEarnedQuestHook = onMoneyEarnedQuestHook;
        this.onToast = onToast;
        this.onExitFactory = onExitFactory;

        setPrefSize(SCENE_W, SCENE_H);
        setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        setAlignment(Pos.CENTER);
        setStyle("-fx-background-color: #16100B;");
        setFocusTraversable(true);

        loadLuffySprites();

        // 1. Khung chính gồm HUD gọn trên đỉnh (44px) + Phòng Nhà Máy 2D (1280x676)
        VBox mainLayout = new VBox(0);
        mainLayout.setPrefSize(SCENE_W, SCENE_H);
        mainLayout.setMinSize(SCENE_W, SCENE_H);
        mainLayout.setMaxSize(SCENE_W, SCENE_H);

        HBox topHud = buildCompactTopHud();
        buildFactoryInteriorRoom();
        mainLayout.getChildren().addAll(topHud, roomRoot);

        // 2. Toast phản hồi nhanh nằm sát đỉnh phòng, không cản trở di chuyển
        floatingToast.setMouseTransparent(true);
        floatingToast.setVisible(false);
        floatingToast.setStyle(
            "-fx-font-family: " + FONT_PIXEL + "; -fx-font-size: 12px; -fx-font-weight: bold;" +
            "-fx-text-fill: #FFFBEB; -fx-background-color: rgba(28, 17, 9, 0.92);" +
            "-fx-border-color: #EAB308; -fx-border-width: 2px; -fx-padding: 6 14 6 14;"
        );
        StackPane.setAlignment(floatingToast, Pos.TOP_CENTER);
        StackPane.setMargin(floatingToast, new Insets(HUD_H + 10, 0, 0, 0));

        // 3. Lớp Popup điều khiển gọn (chỉ hiện khi tương tác Kho / Máy)
        popupBackdrop.setPrefSize(SCENE_W, SCENE_H);
        popupBackdrop.setMaxSize(SCENE_W, SCENE_H);
        popupBackdrop.setStyle("-fx-background-color: rgba(14, 10, 6, 0.58);");
        popupBackdrop.setAlignment(Pos.CENTER);
        popupBackdrop.setVisible(false);
        popupBackdrop.setMouseTransparent(true);
        popupBackdrop.setOnMouseClicked(ev -> {
            if (ev.getTarget() == popupBackdrop) {
                closePopup();
            }
        });

        // Bọc toàn bộ khung 1280x720 trong stageContainer tự động phóng to phủ kín mọi màn hình lớn (Full HD / Maximized)
        StackPane stageContainer = new StackPane(mainLayout, floatingToast, popupBackdrop);
        stageContainer.setPrefSize(SCENE_W, SCENE_H);
        stageContainer.setMinSize(SCENE_W, SCENE_H);
        stageContainer.setMaxSize(SCENE_W, SCENE_H);
        getChildren().add(stageContainer);

        Runnable fitToViewport = () -> {
            double vw = getWidth();
            double vh = getHeight();
            if (vw <= 1.0 || vh <= 1.0) return;
            double sx = vw / SCENE_W;
            double sy = vh / SCENE_H;
            // Phóng đều theo tỉ lệ chuẩn 16:9; nếu sai khác khung hình nhỏ (VD 16:10 / thanh tiêu đề) thì giãn khít 100% không viền đen
            if (Math.max(sx / sy, sy / sx) <= 1.12) {
                stageContainer.setScaleX(sx);
                stageContainer.setScaleY(sy);
            } else {
                double uniform = Math.min(sx, sy);
                stageContainer.setScaleX(uniform);
                stageContainer.setScaleY(uniform);
            }
        };
        widthProperty().addListener((obs, ov, nv) -> fitToViewport.run());
        heightProperty().addListener((obs, ov, nv) -> fitToViewport.run());
        Platform.runLater(fitToViewport);

        setupKeyboardControls();
        refreshTopHud();
        startMainLoop();

        Platform.runLater(this::requestFocus);
    }

    // ==================== 1. HUD GỌN TRÊN ĐỈNH MÀN HÌNH ====================

    private HBox buildCompactTopHud() {
        Label title = new Label("🏭 NHÀ MÁY CHẾ BIẾN");
        lockLabel(title);
        title.setStyle(
            "-fx-font-family: " + FONT_PIXEL + "; -fx-font-size: 14.5px; -fx-font-weight: bold; -fx-text-fill: #FFF4D2;"
        );

        hudHotBanner.setStyle(
            "-fx-font-family: " + FONT_PIXEL + "; -fx-font-size: 11px; -fx-font-weight: bold;" +
            "-fx-text-fill: #7C2D12; -fx-background-color: #FCD34D;" +
            "-fx-border-color: #92400E; -fx-border-width: 2px; -fx-padding: 3 9 3 9;"
        );
        lockLabel(hudHotBanner);

        Label moveHint = new Label("[WASD] Đi lại • [F / Click] Tương tác máy & kho");
        lockLabel(moveHint);
        moveHint.setStyle(
            "-fx-font-family: " + FONT_PIXEL + "; -fx-font-size: 11px; -fx-text-fill: #D6BC96;"
        );

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        hudOutputBadge.setStyle(
            "-fx-font-family: " + FONT_PIXEL + "; -fx-font-size: 11.5px; -fx-font-weight: bold;" +
            "-fx-text-fill: #DCFCE7; -fx-background-color: #1F4E29;" +
            "-fx-border-color: #4ADE80; -fx-border-width: 2px; -fx-padding: 3 9 3 9;"
        );
        lockLabel(hudOutputBadge);

        hudBalanceLabel.setStyle(
            "-fx-font-family: " + FONT_PIXEL + "; -fx-font-size: 13px; -fx-font-weight: bold;" +
            "-fx-text-fill: #FEF3C7; -fx-background-color: #3B200D;" +
            "-fx-border-color: #EAB308; -fx-border-width: 2px; -fx-padding: 3 10 3 10;"
        );
        lockLabel(hudBalanceLabel);

        Button exitBtn = new Button("⬅ Rời Xưởng (ESC)");
        lockButton(exitBtn);
        exitBtn.setPrefHeight(30);
        exitBtn.setStyle(
            "-fx-font-family: " + FONT_PIXEL + "; -fx-font-size: 11.5px; -fx-font-weight: bold;" +
            "-fx-text-fill: #FFFBEB; -fx-background-color: #B9382C;" +
            "-fx-border-color: #4A120C; -fx-border-width: 2px; -fx-padding: 0 11 0 11; -fx-cursor: hand;"
        );
        exitBtn.setOnAction(e -> requestExit());

        HBox bar = new HBox(10, title, hudHotBanner, moveHint, spacer, hudOutputBadge, hudBalanceLabel, exitBtn);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPrefSize(SCENE_W, HUD_H);
        bar.setMinHeight(HUD_H);
        bar.setMaxHeight(HUD_H);
        bar.setPadding(new Insets(4, 14, 4, 14));
        bar.setStyle(
            "-fx-background-color: #4E2D16; -fx-border-color: #241207; -fx-border-width: 0 0 3 0;"
        );
        return bar;
    }

    // ==================== 2. DỰNG BẢN ĐỒ NỘI THẤT 2D NHÀ MÁY ====================

    private void buildFactoryInteriorRoom() {
        roomRoot.setPrefSize(ROOM_W, ROOM_H);
        roomRoot.setMinSize(ROOM_W, ROOM_H);
        roomRoot.setMaxSize(ROOM_W, ROOM_H);

        // Lớp 1: Sàn gạch lát lặp (factory_floor_stone.png, smooth = false) + Tường gỗ & đá bao quanh + Cửa ra vào
        drawRoomTileMapAndWalls();

        // Lớp 2: Các entity tĩnh (Kho, Phễu, Băng chuyền, 3 Máy chế biến, Pallet thành phẩm) + Nhân vật (Y-Sorting)
        worldEntityPane.setPrefSize(ROOM_W, ROOM_H);
        worldEntityPane.setPickOnBounds(false);

        // Lớp 3: Hiệu ứng động (vật phẩm chạy trên băng chuyền, khói/tia sáng, mini progress bar, khung highlight)
        liveFxCanvas.setMouseTransparent(true);

        // Gợi ý tương tác nổi ngay phía trên trạm gần nhân vật
        interactPromptLabel.setMouseTransparent(true);
        interactPromptLabel.setVisible(false);
        interactPromptLabel.setStyle(
            "-fx-font-family: " + FONT_PIXEL + "; -fx-font-size: 11.5px; -fx-font-weight: bold;" +
            "-fx-text-fill: #FFFBEB; -fx-background-color: rgba(34, 18, 8, 0.92);" +
            "-fx-border-color: #FACC15; -fx-border-width: 2px; -fx-padding: 3 9 3 9;"
        );

        setupWallColliders();
        populateStationsAndMachines();
        setupPlayerEntity();

        roomRoot.getChildren().setAll(floorAndWallCanvas, worldEntityPane, liveFxCanvas, interactPromptLabel);
    }

    private void drawRoomTileMapAndWalls() {
        GraphicsContext g = floorAndWallCanvas.getGraphicsContext2D();
        g.setImageSmoothing(false); // Chuẩn pixel art sắc nét, tuyệt đối không làm mờ

        // 1. Lát gạch đá nền toàn bộ xưởng bằng factory_floor_stone.png (macro-tile 128x128 chia ô 64x64)
        Image floorImg = Assets.FACTORY_FLOOR_STONE;
        final int tileSize = 64;
        if (floorImg != null) {
            double iw = floorImg.getWidth();
            double ih = floorImg.getHeight();
            double subW = (iw >= 128) ? iw / 2.0 : iw;
            double subH = (ih >= 128) ? ih / 2.0 : ih;
            int cols = (int) Math.ceil(ROOM_W / tileSize);
            int rows = (int) Math.ceil(ROOM_H / tileSize);
            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    double sx = (iw >= 128 && (c & 1) == 1) ? subW : 0.0;
                    double sy = (ih >= 128 && (r & 1) == 1) ? subH : 0.0;
                    g.drawImage(floorImg, sx, sy, subW, subH, c * tileSize, r * tileSize, tileSize, tileSize);
                }
            }
        } else {
            g.setFill(Color.web("#7A7368"));
            g.fillRect(0, 0, ROOM_W, ROOM_H);
        }

        // 2. Đường vạch phân khu rất nhẹ trên sàn để làm rõ lối đi (Trái: Kho Nguyên Liệu | Giữa: 3 Dây chuyền | Phải: Kho Thành Phẩm)
        g.setFill(Color.rgb(24, 18, 12, 0.16));
        g.fillRect(WALL_SIDE + 6, WALL_TOP + 10, 198, ROOM_H - WALL_TOP - WALL_BOT - 20);
        g.fillRect(ROOM_W - WALL_SIDE - 204, WALL_TOP + 10, 198, ROOM_H - WALL_TOP - WALL_BOT - 20);

        // Nền bệ làm việc nhẹ dưới 3 hàng dây chuyền
        double[] lineCenterYs = { 154.0, 338.0, 522.0 };
        for (double cy : lineCenterYs) {
            g.setFill(Color.rgb(20, 16, 12, 0.22));
            g.fillRect(298, cy - 42, 588, 76);
            g.setStroke(Color.rgb(234, 179, 8, 0.30));
            g.setLineWidth(2.0);
            g.strokeRect(298, cy - 42, 588, 76);
        }

        // Nhãn khu vực sơn trực tiếp trên nền gạch
        g.setFill(Color.rgb(255, 244, 210, 0.72));
        g.fillText("KHO NGUYÊN LIỆU", 78, WALL_TOP + 26);
        g.fillText("KHO THÀNH PHẨM", ROOM_W - WALL_SIDE - 160, WALL_TOP + 26);

        // 3. Tường gỗ trên + chân tường đá (Top Wall)
        g.setFill(Color.web("#332D29"));
        g.fillRect(0, 0, ROOM_W, 12);
        g.setFill(Color.web("#7B4B27"));
        g.fillRect(0, 12, ROOM_W, 30);
        g.setStroke(Color.web("#3E210D"));
        g.setLineWidth(2.0);
        for (double py = 18; py <= 38; py += 10) {
            g.strokeLine(0, py, ROOM_W, py);
        }
        // Cột gỗ chống dọc + quạt thông gió + cửa sổ nan sắt trên tường Bắc
        for (double cx : new double[]{ 40, 290, 640, 990, 1230 }) {
            g.setFill(Color.web("#5B3318"));
            g.fillRect(cx - 8, 12, 16, 46);
            g.setStroke(Color.web("#251206"));
            g.strokeRect(cx - 8, 12, 16, 46);
        }
        for (double fx : new double[]{ 160, 460, 820, 1110 }) {
            g.setFill(Color.web("#474B52"));
            g.fillRect(fx - 16, 16, 32, 22);
            g.setStroke(Color.web("#1E1F24"));
            g.strokeRect(fx - 16, 16, 32, 22);
            g.setStroke(Color.web("#26282E"));
            g.strokeLine(fx - 8, 16, fx - 8, 38);
            g.strokeLine(fx, 16, fx, 38);
            g.strokeLine(fx + 8, 16, fx + 8, 38);
        }
        // Chân tường đá xám sắc nét
        g.setFill(Color.web("#6B6E70"));
        g.fillRect(0, 42, ROOM_W, 16);
        g.setStroke(Color.web("#242220"));
        g.setLineWidth(2.0);
        g.strokeLine(0, 42, ROOM_W, 42);
        g.strokeLine(0, 58, ROOM_W, 58);
        for (double bx = 0; bx < ROOM_W; bx += 32) {
            g.strokeLine(bx, 42, bx, 58);
        }

        // 4. Tường đá + viền gỗ hai bên Trái / Phải
        drawStoneSideWall(g, 0, 0, WALL_SIDE, ROOM_H);
        drawStoneSideWall(g, ROOM_W - WALL_SIDE, 0, WALL_SIDE, ROOM_H);

        // 5. Tường dưới có Cửa Ra Vào mở ở chính giữa (x = DOOR_MIN_X .. DOOR_MAX_X)
        drawStoneBottomWall(g, 0, ROOM_H - WALL_BOT, DOOR_MIN_X, WALL_BOT);
        drawStoneBottomWall(g, DOOR_MAX_X, ROOM_H - WALL_BOT, ROOM_W - DOOR_MAX_X, WALL_BOT);

        // Khung trụ gỗ hai bên cửa & thảm cửa "RA TRANG TRẠI"
        g.setFill(Color.web("#6C3E1D"));
        g.fillRect(DOOR_MIN_X - 12, ROOM_H - WALL_BOT - 8, 16, WALL_BOT + 8);
        g.fillRect(DOOR_MAX_X - 4, ROOM_H - WALL_BOT - 8, 16, WALL_BOT + 8);
        g.setStroke(Color.web("#251206"));
        g.setLineWidth(2.5);
        g.strokeRect(DOOR_MIN_X - 12, ROOM_H - WALL_BOT - 8, 16, WALL_BOT + 8);
        g.strokeRect(DOOR_MAX_X - 4, ROOM_H - WALL_BOT - 8, 16, WALL_BOT + 8);

        g.setFill(Color.web("#B97A42"));
        g.fillRect(DOOR_MIN_X + 10, ROOM_H - WALL_BOT + 4, (DOOR_MAX_X - DOOR_MIN_X) - 20, 30);
        g.setStroke(Color.web("#3D1E0B"));
        g.strokeRect(DOOR_MIN_X + 10, ROOM_H - WALL_BOT + 4, (DOOR_MAX_X - DOOR_MIN_X) - 20, 30);
        g.setFill(Color.web("#2B1406"));
        g.fillText("EXIT [F]", DOOR_MIN_X + 38, ROOM_H - WALL_BOT + 23);
    }

    private void drawStoneSideWall(GraphicsContext g, double x, double y, double w, double h) {
        g.setFill(Color.web("#5B5E61"));
        g.fillRect(x, y, w, h);
        g.setFill(Color.web("#7B4B27"));
        double innerX = (x == 0) ? (x + w - 10) : x;
        g.fillRect(innerX, y + 12, 10, h - 12);
        g.setStroke(Color.web("#221E1C"));
        g.setLineWidth(2.0);
        g.strokeRect(x, y, w, h);
        for (double py = 24; py < h; py += 28) {
            g.strokeLine(x, py, x + w, py);
        }
    }

    private void drawStoneBottomWall(GraphicsContext g, double x, double y, double w, double h) {
        g.setFill(Color.web("#5B5E61"));
        g.fillRect(x, y, w, h);
        g.setFill(Color.web("#7B4B27"));
        g.fillRect(x, y, w, 10);
        g.setStroke(Color.web("#221E1C"));
        g.setLineWidth(2.0);
        g.strokeRect(x, y, w, h);
        for (double px = x + 32; px < x + w; px += 32) {
            g.strokeLine(px, y + 10, px, y + h);
        }
    }

    private void setupWallColliders() {
        solidColliders.clear();
        // Tường trên, trái, phải
        solidColliders.add(new Rectangle2D(0, 0, ROOM_W, WALL_TOP));
        solidColliders.add(new Rectangle2D(0, 0, WALL_SIDE, ROOM_H));
        solidColliders.add(new Rectangle2D(ROOM_W - WALL_SIDE, 0, WALL_SIDE, ROOM_H));
        // Tường dưới chia 2 bên cửa ra vào
        solidColliders.add(new Rectangle2D(0, ROOM_H - WALL_BOT, DOOR_MIN_X, WALL_BOT));
        solidColliders.add(new Rectangle2D(DOOR_MAX_X, ROOM_H - WALL_BOT, ROOM_W - DOOR_MAX_X, WALL_BOT));
        // Chặn đáy cửa để nhân vật đứng trên thảm cửa nhưng không đi tụt ra ngoài biên màn hình
        solidColliders.add(new Rectangle2D(DOOR_MIN_X, ROOM_H - 6, DOOR_MAX_X - DOOR_MIN_X, 20));
    }

    private void populateStationsAndMachines() {
        stations.clear();
        worldEntityPane.getChildren().clear();

        // 1. Trạm Cửa Ra Vào (Giữa tường dưới)
        Rectangle2D doorBox = new Rectangle2D(DOOR_MIN_X - 8, ROOM_H - WALL_BOT - 8, (DOOR_MAX_X - DOOR_MIN_X) + 16, WALL_BOT + 8);
        Rectangle2D doorZone = new Rectangle2D(DOOR_MIN_X - 24, ROOM_H - WALL_BOT - 58, (DOOR_MAX_X - DOOR_MIN_X) + 48, 72);
        stations.add(new InteractiveStation(StationType.EXIT_DOOR, -1, "[F] Rời Xưởng ra Trang Trại", doorZone, doorBox));

        // 2. Cột Trái: 2 Cụm Kho Nguyên Liệu (factory_raw_storage.png — cỡ lớn rõ nét)
        double[] rawYs = { 104.0, 376.0 };
        for (double ry : rawYs) {
            ImageView rv = makeStationSprite(Assets.FACTORY_RAW_STORAGE, 48, ry, 182, 152, ry + 144);
            rv.setCursor(Cursor.HAND);
            rv.setOnMouseClicked(ev -> openRawStoragePopup());
            worldEntityPane.getChildren().add(rv);

            // Hitbox chân đế (chừa phần đỉnh kệ cho hiệu ứng Y-sorting nhân vật đi phía sau)
            solidColliders.add(new Rectangle2D(54, ry + 64, 168, 82));
            Rectangle2D hBox = new Rectangle2D(46, ry, 186, 152);
            Rectangle2D iZone = new Rectangle2D(40, ry - 20, 224, 192);
            stations.add(new InteractiveStation(StationType.RAW_STORAGE, -1, "[F] Kho Nguyên Liệu (Nạp nhanh)", iZone, hBox));
        }

        // 3. Khu Giữa: 3 Hàng Dây Chuyền Sản Xuất (Phễu -> Băng chuyền vào -> Máy chính -> Băng chuyền ra -> Thùng ra lò)
        double[] lineBaseYs = { 190.0, 374.0, 558.0 }; // 3 hàng máy cỡ lớn, hành lang đi lại vẫn rộng thoáng!
        Image[] machineImgs = {
            Assets.FACTORY_MACHINE_BOTTLING,
            Assets.FACTORY_MACHINE_FOOD,
            Assets.FACTORY_MACHINE_MILLING
        };
        String[] linePrompts = {
            "[F] Dây chuyền 1: Ép & Đóng Chai",
            "[F] Dây chuyền 2: Chế Biến Thực Phẩm",
            "[F] Dây chuyền 3: Xay Xát & Tinh Chế"
        };

        for (int i = 0; i < 3; i++) {
            final int lineIdx = i;
            double footY = lineBaseYs[i];
            LineVisual lv = new LineVisual(i);
            lineVisuals[i] = lv;

            // Băng chuyền đầu vào & đầu ra cỡ lớn rõ nét
            double beltH = 50.0;
            double beltY = footY - beltH - 4.0;
            lv.beltY = beltY;

            lv.inBeltStartX = 364.0;
            lv.inBeltEndX = 500.0;
            lv.inBeltView = makeStationSprite(Assets.FACTORY_CONVEYOR, lv.inBeltStartX, beltY, lv.inBeltEndX - lv.inBeltStartX, beltH, footY - 8);
            lv.inBeltView.setPreserveRatio(false);
            lv.inBeltView.setCursor(Cursor.HAND);
            lv.inBeltView.setOnMouseClicked(ev -> openLineControlPopup(lineIdx));

            lv.outBeltStartX = 684.0;
            lv.outBeltEndX = 828.0;
            lv.outBeltView = makeStationSprite(Assets.FACTORY_CONVEYOR, lv.outBeltStartX, beltY, lv.outBeltEndX - lv.outBeltStartX, beltH, footY - 8);
            lv.outBeltView.setPreserveRatio(false);
            lv.outBeltView.setCursor(Cursor.HAND);
            lv.outBeltView.setOnMouseClicked(ev -> openLineControlPopup(lineIdx));

            // Phễu nạp liệu bên trái (factory_hopper.png — cỡ lớn)
            double hopW = 76.0;
            double hopH = 76.0;
            double hopX = 294.0;
            double hopY = footY - hopH - 4.0;
            lv.hopperCenterX = hopX + hopW * 0.5;
            lv.hopperTopY = hopY;
            lv.hopperView = makeStationSprite(Assets.FACTORY_HOPPER, hopX, hopY, hopW, hopH, footY);
            lv.hopperView.setCursor(Cursor.HAND);
            lv.hopperView.setOnMouseClicked(ev -> openLineControlPopup(lineIdx));

            // Máy chế biến chính cỡ lớn ở giữa (mỗi dây chuyền 1 máy riêng!)
            double mW = 198.0;
            double mH = (i == 2) ? 142.0 : 132.0;
            double mX = 492.0;
            double mY = footY - mH + 6.0;
            lv.machineBaseX = mX;
            lv.machineBaseY = mY;
            lv.machineW = mW;
            lv.machineH = mH;
            lv.machineView = makeStationSprite(machineImgs[i], mX, mY, mW, mH, footY + 2);
            lv.machineView.setCursor(Cursor.HAND);
            lv.machineView.setOnMouseClicked(ev -> openLineControlPopup(lineIdx));

            // Thùng gỗ ra lò đầu phải băng chuyền
            double binW = 60.0;
            double binH = 58.0;
            double binX = 824.0;
            double binY = footY - binH - 2.0;
            Image binImg = (Assets.OBJ_WOOD_BLOCK_1 != null) ? Assets.OBJ_WOOD_BLOCK_1 : Assets.FACTORY_OUTPUT_PALLET;
            ImageView binView = makeStationSprite(binImg, binX, binY, binW, binH, footY);
            binView.setCursor(Cursor.HAND);
            binView.setOnMouseClicked(ev -> openOutputPopup());

            worldEntityPane.getChildren().addAll(lv.inBeltView, lv.outBeltView, lv.hopperView, lv.machineView, binView);

            // Hitbox va chạm gọn đúng phần chân đế của cả cụm dây chuyền
            solidColliders.add(new Rectangle2D(hopX + 4, footY - 42, (binX + binW - hopX) - 8, 40));

            // Vùng tương tác rộng rãi bao quanh Phễu + Máy chính
            Rectangle2D lineHighlight = new Rectangle2D(hopX - 4, mY - 4, (mX + mW - hopX) + 8, (footY - mY) + 10);
            Rectangle2D lineInteract = new Rectangle2D(hopX - 36, mY - 22, (binX + binW - hopX) + 56, (footY - mY) + 64);
            stations.add(new InteractiveStation(StationType.LINE_CONTROL, lineIdx, linePrompts[i], lineInteract, lineHighlight));
        }

        // 4. Cột Phải: 3 Cụm Pallet Kho Thành Phẩm (factory_output_pallet.png — cỡ lớn thẳng hàng 3 dây chuyền)
        double[] palletYs = { 76.0, 260.0, 444.0 };
        for (double py : palletYs) {
            double pw = 186.0;
            double ph = 164.0;
            double px = 1042.0;
            ImageView pv = makeStationSprite(Assets.FACTORY_OUTPUT_PALLET, px, py, pw, ph, py + ph - 6);
            pv.setCursor(Cursor.HAND);
            pv.setOnMouseClicked(ev -> openOutputPopup());
            worldEntityPane.getChildren().add(pv);

            solidColliders.add(new Rectangle2D(px + 10, py + 72, pw - 20, 82));
            Rectangle2D pBox = new Rectangle2D(px - 2, py, pw + 4, ph);
            Rectangle2D pZone = new Rectangle2D(px - 44, py - 18, pw + 56, ph + 36);
            stations.add(new InteractiveStation(StationType.OUTPUT_PALLET, -1, "[F] Kho Thành Phẩm (Xuất bán / Cất túi)", pZone, pBox));
        }
    }

    private ImageView makeStationSprite(Image img, double x, double y, double fitW, double fitH, double sortY) {
        ImageView iv = new ImageView(img);
        iv.setSmooth(false);
        iv.setPreserveRatio(true);
        iv.setFitWidth(fitW);
        iv.setFitHeight(fitH);
        iv.setLayoutX(x);
        iv.setLayoutY(y);
        iv.setUserData(sortY);
        return iv;
    }

    // ==================== 3. NHÂN VẬT LUFFY ĐIỀU KHIỂN TRONG NHÀ MÁY ====================

    private void loadLuffySprites() {
        String[] dirs = { "down", "up", "side", "down_right", "up_right" };
        for (String d : dirs) {
            Image[] idle = new Image[2];
            for (int i = 0; i < 2; i++) {
                idle[i] = loadPixel("/view/assets/player/luffy_idle_" + d + "_" + i + ".png");
            }
            if (idle[0] == null) idle[0] = loadPixel("/view/assets/player/luffy_idle_0.png");
            if (idle[1] == null) idle[1] = idle[0];
            luffyIdleByDir.put(d, idle);

            Image[] run = new Image[4];
            for (int i = 0; i < 4; i++) {
                run[i] = loadPixel("/view/assets/player/luffy_run_" + d + "_" + i + ".png");
            }
            if (run[0] == null) run[0] = loadPixel("/view/assets/player/luffy_run_0.png");
            for (int i = 1; i < 4; i++) {
                if (run[i] == null) run[i] = run[0];
            }
            luffyRunByDir.put(d, run);
        }
    }

    private Image loadPixel(String path) {
        URL u = getClass().getResource(path);
        return (u != null) ? new Image(u.toExternalForm(), 0, 0, true, false) : null;
    }

    private void setupPlayerEntity() {
        Ellipse shadow = new Ellipse(40, 80, 18, 6.5);
        shadow.setFill(Color.rgb(18, 14, 10, 0.34));

        luffyView.setFitWidth(80);
        luffyView.setFitHeight(80);
        luffyView.setPreserveRatio(true);
        luffyView.setSmooth(false);
        Image initImg = luffyIdleByDir.get("up")[0];
        if (initImg != null) luffyView.setImage(initImg);

        playerNode.setPrefSize(80, 84);
        playerNode.setMouseTransparent(true);
        playerNode.getChildren().setAll(shadow, luffyView);
        syncPlayerNodeTransform();
        worldEntityPane.getChildren().add(playerNode);
    }

    private void syncPlayerNodeTransform() {
        playerNode.setLayoutX(playerX - 40.0);
        playerNode.setLayoutY(playerY - 78.0);
        playerNode.setUserData(playerY);
        luffyView.setScaleX(facingLeft ? -1.0 : 1.0);
    }

    // ==================== 4. ĐIỀU KHIỂN BÀN PHÍM ====================

    private void setupKeyboardControls() {
        addEventFilter(KeyEvent.KEY_PRESSED, ev -> {
            KeyCode code = ev.getCode();
            if (code == KeyCode.ESCAPE) {
                ev.consume();
                if (popupBackdrop.isVisible()) {
                    closePopup();
                } else {
                    requestExit();
                }
                return;
            }
            if (popupBackdrop.isVisible()) {
                return; // Không di chuyển nhân vật khi đang thao tác popup
            }
            if (code == KeyCode.W || code == KeyCode.A || code == KeyCode.S || code == KeyCode.D
                    || code == KeyCode.UP || code == KeyCode.DOWN || code == KeyCode.LEFT || code == KeyCode.RIGHT) {
                pressedKeys.add(code);
                ev.consume();
            } else if (code == KeyCode.F || code == KeyCode.E || code == KeyCode.SPACE) {
                ev.consume();
                interactWithNearbyStation();
            }
        });

        addEventFilter(KeyEvent.KEY_RELEASED, ev -> pressedKeys.remove(ev.getCode()));
    }

    private void interactWithNearbyStation() {
        if (activeNearbyStation == null) {
            showToast("💡 Hãy đi tới gần Kho Nguyên Liệu, Dây Chuyền, Kho Thành Phẩm hoặc Cửa Ra rồi bấm [F]!", true);
            return;
        }
        SoundHook.playMenuClick();
        switch (activeNearbyStation.type) {
            case EXIT_DOOR:
                requestExit();
                break;
            case RAW_STORAGE:
                openRawStoragePopup();
                break;
            case LINE_CONTROL:
                openLineControlPopup(activeNearbyStation.lineIndex);
                break;
            case OUTPUT_PALLET:
                openOutputPopup();
                break;
        }
    }

    // ==================== 5. VÒNG LẶP 60 FPS (DI CHUYỂN + Y-SORT + BĂNG CHUYỀN SỐNG ĐỘNG) ====================

    private void startMainLoop() {
        lastNanos = 0L;
        loopTimer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (getScene() == null || !isVisible()) return;
                double dt = (lastNanos == 0L) ? 0.016 : Math.min(0.05, Math.max(0.001, (now - lastNanos) / 1_000_000_000.0));
                lastNanos = now;
                elapsedSec += dt;

                // 1. Cập nhật tiến trình sản xuất thời gian thực
                factoryManager.update(dt);
                beltPhase = (beltPhase + dt * 52.0) % 24.0;

                // 2. Cập nhật di chuyển nhân vật + va chạm + Y-sorting
                if (!popupBackdrop.isVisible()) {
                    updatePlayerMovement(dt);
                } else {
                    pressedKeys.clear();
                }
                updateActiveStationProximity();
                sortWorldEntitiesByY();

                // 3. Hiệu ứng máy rung 1px + hạt hơi nước/tia sáng + vẽ băng chuyền & mini progress bar
                updateMachinesAndParticles(dt);
                renderLiveFactoryEffects();

                // 4. Cập nhật popup đang mở & HUD khi kho thành phẩm thay đổi
                updateOpenPopupLiveStats();
                int snapHash = factoryManager.getOutputStorage().hashCode() * 31
                        + factoryManager.getTotalOutputCount()
                        + (player != null ? player.getMoney() * 7 : 0);
                if (snapHash != lastOutputSnapshotHash) {
                    lastOutputSnapshotHash = snapHash;
                    refreshTopHud();
                    if (openOutputPopupActive) {
                        openOutputPopup();
                    }
                }

                // 5. Tự ẩn toast sau vài giây
                if (toastTimerSec > 0.0) {
                    toastTimerSec -= dt;
                    if (toastTimerSec <= 0.0) {
                        floatingToast.setVisible(false);
                    }
                }
            }
        };
        loopTimer.start();
    }

    private void updatePlayerMovement(double dt) {
        double dx = 0.0;
        double dy = 0.0;
        if (pressedKeys.contains(KeyCode.W) || pressedKeys.contains(KeyCode.UP)) dy -= 1.0;
        if (pressedKeys.contains(KeyCode.S) || pressedKeys.contains(KeyCode.DOWN)) dy += 1.0;
        if (pressedKeys.contains(KeyCode.A) || pressedKeys.contains(KeyCode.LEFT)) dx -= 1.0;
        if (pressedKeys.contains(KeyCode.D) || pressedKeys.contains(KeyCode.RIGHT)) dx += 1.0;

        boolean moving = (dx != 0.0 || dy != 0.0);
        if (moving) {
            double len = Math.hypot(dx, dy);
            dx /= len;
            dy /= len;

            // Xác định hướng 8 chiều giống InGameController
            if (dx != 0.0) facingLeft = (dx < 0.0);
            if (dy < -0.35 && Math.abs(dx) > 0.35) facingDir = "up_right";
            else if (dy > 0.35 && Math.abs(dx) > 0.35) facingDir = "down_right";
            else if (dy < -0.35) { facingDir = "up"; facingLeft = false; }
            else if (dy > 0.35) { facingDir = "down"; facingLeft = false; }
            else facingDir = "side";

            // Va chạm tách trục X / Y để trượt mượt dọc tường và máy
            double nextX = playerX + dx * PLAYER_SPEED * dt;
            if (!collidesAt(nextX, playerY)) {
                playerX = nextX;
            }
            double nextY = playerY + dy * PLAYER_SPEED * dt;
            if (!collidesAt(playerX, nextY)) {
                playerY = nextY;
            }
        }

        animTimeSec += dt;
        Image[] frames = moving ? luffyRunByDir.get(facingDir) : luffyIdleByDir.get(facingDir);
        if (frames != null && frames.length > 0) {
            int fIdx = moving ? ((int) (animTimeSec * 9.5) % frames.length) : ((int) (animTimeSec * 2.2) % frames.length);
            if (frames[fIdx] != null) luffyView.setImage(frames[fIdx]);
        }
        syncPlayerNodeTransform();
    }

    private boolean collidesAt(double cx, double cy) {
        Rectangle2D footBox = new Rectangle2D(cx - PLAYER_HIT_W * 0.5, cy - PLAYER_HIT_H, PLAYER_HIT_W, PLAYER_HIT_H);
        for (Rectangle2D solid : solidColliders) {
            if (footBox.intersects(solid)) return true;
        }
        return false;
    }

    private void updateActiveStationProximity() {
        InteractiveStation best = null;
        double bestDistSq = Double.MAX_VALUE;
        for (InteractiveStation st : stations) {
            if (st.interactZone.contains(playerX, playerY)) {
                double dx = playerX - st.anchorX;
                double dy = playerY - (st.highlightBox.getMinY() + st.highlightBox.getHeight() * 0.5);
                double d2 = dx * dx + dy * dy;
                if (d2 < bestDistSq) {
                    bestDistSq = d2;
                    best = st;
                }
            }
        }
        activeNearbyStation = best;

        if (best != null && !popupBackdrop.isVisible()) {
            String labelTxt = best.promptText;
            if (best.type == StationType.OUTPUT_PALLET) {
                int cnt = factoryManager.getTotalOutputCount();
                labelTxt = "[F] Kho Thành Phẩm (" + cnt + " món)";
            } else if (best.type == StationType.LINE_CONTROL) {
                ProductionLine ln = factoryManager.getLines().get(best.lineIndex);
                labelTxt = best.promptText + " (Phễu: " + ln.getQueueSize() + "/" + FactoryManager.MAX_QUEUE_SIZE + ")";
            }
            interactPromptLabel.setText(labelTxt);
            interactPromptLabel.setVisible(true);
            double estW = Math.max(160.0, labelTxt.length() * 7.2 + 22.0);
            double px = Math.max(12.0, Math.min(ROOM_W - estW - 12.0, best.anchorX - estW * 0.5));
            double py = Math.max(8.0, best.anchorY - 34.0 + Math.sin(elapsedSec * 4.5) * 2.5);
            interactPromptLabel.setLayoutX(px);
            interactPromptLabel.setLayoutY(py);
        } else {
            interactPromptLabel.setVisible(false);
        }
    }

    private void sortWorldEntitiesByY() {
        javafx.collections.ObservableList<Node> kids = worldEntityPane.getChildren();
        boolean sorted = true;
        for (int i = 1; i < kids.size(); i++) {
            double yPrev = (kids.get(i - 1).getUserData() instanceof Double) ? (Double) kids.get(i - 1).getUserData() : 0.0;
            double yCurr = (kids.get(i).getUserData() instanceof Double) ? (Double) kids.get(i).getUserData() : 0.0;
            if (yPrev > yCurr) {
                sorted = false;
                break;
            }
        }
        if (!sorted) {
            List<Node> copy = new ArrayList<>(kids);
            copy.sort(Comparator.comparingDouble(n -> (n.getUserData() instanceof Double) ? (Double) n.getUserData() : 0.0));
            kids.setAll(copy);
        }
    }

    private void updateMachinesAndParticles(double dt) {
        List<ProductionLine> lines = factoryManager.getLines();
        for (int i = 0; i < lines.size(); i++) {
            ProductionLine line = lines.get(i);
            LineVisual lv = lineVisuals[i];
            if (lv == null || lv.machineView == null) continue;

            if (line.isRunning()) {
                // Máy đang chạy: rung nhẹ 1px theo nhịp tốc độ
                double shakeX = Math.sin(elapsedSec * (28.0 + line.getSpeedLevel() * 10.0) + i) * 1.1;
                double shakeY = Math.cos(elapsedSec * (22.0 + line.getSpeedLevel() * 8.0) + i) * 0.6;
                lv.machineView.setLayoutX(lv.machineBaseX + shakeX);
                lv.machineView.setLayoutY(lv.machineBaseY + shakeY);

                // Sinh hạt khói hơi nước / tia sáng nhỏ bốc lên từ máy
                lv.steamTimer += dt * line.getSpeedLevel();
                if (lv.steamTimer >= 0.24) {
                    lv.steamTimer = 0.0;
                    boolean spark = rng.nextDouble() < 0.28;
                    double sx = lv.machineBaseX + 32 + rng.nextDouble() * (lv.machineW - 64);
                    double sy = lv.machineBaseY + 14;
                    particles.add(new SteamParticle(
                        sx, sy,
                        (rng.nextDouble() - 0.5) * 16.0,
                        spark ? (-34.0 - rng.nextDouble() * 18.0) : (-22.0 - rng.nextDouble() * 12.0),
                        spark ? 0.55 : 1.05,
                        spark ? 4.0 : (6.0 + rng.nextDouble() * 4.0),
                        spark
                    ));
                }
            } else {
                lv.machineView.setLayoutX(lv.machineBaseX);
                lv.machineView.setLayoutY(lv.machineBaseY);
            }
        }

        Iterator<SteamParticle> it = particles.iterator();
        while (it.hasNext()) {
            SteamParticle p = it.next();
            p.age += dt;
            if (p.age >= p.maxAge) {
                it.remove();
            } else {
                p.x += p.vx * dt;
                p.y += p.vy * dt;
            }
        }
    }

    private void renderLiveFactoryEffects() {
        GraphicsContext g = liveFxCanvas.getGraphicsContext2D();
        g.setImageSmoothing(false);
        g.clearRect(0, 0, ROOM_W, ROOM_H);

        // 1. Khung highlight pixel vàng xung quanh trạm nhân vật đang đứng gần
        if (activeNearbyStation != null && !popupBackdrop.isVisible()) {
            Rectangle2D hb = activeNearbyStation.highlightBox;
            double pulse = 0.65 + 0.35 * Math.sin(elapsedSec * 6.0);
            g.setStroke(Color.rgb(250, 204, 21, pulse));
            g.setLineWidth(3.0);
            g.strokeRect(hb.getMinX(), hb.getMinY(), hb.getWidth(), hb.getHeight());
        }

        // 2. Băng chuyền sống động, vật phẩm trượt thật, mini progress bar & chấm chờ nạp trên từng dây chuyền
        List<ProductionLine> lines = factoryManager.getLines();
        for (int i = 0; i < lines.size(); i++) {
            ProductionLine line = lines.get(i);
            LineVisual lv = lineVisuals[i];
            if (lv == null) continue;

            boolean running = line.isRunning();
            double ratio = line.getProgressRatio();

            // Dấu mũi tên chạy dọc băng tải khi máy hoạt động
            if (running) {
                double shift = (beltPhase * line.getSpeedLevel()) % 24.0;
                g.setFill(Color.rgb(253, 224, 71, 0.72));
                for (double x = lv.inBeltStartX + 8 + shift; x < lv.inBeltEndX - 10; x += 24.0) {
                    g.fillRect(x, lv.beltY + 14, 6, 4);
                }
                for (double x = lv.outBeltStartX + 8 + shift; x < lv.outBeltEndX - 10; x += 24.0) {
                    g.fillRect(x, lv.beltY + 14, 6, 4);
                }

                // Vật phẩm nguyên liệu / thành phẩm trượt thật từ trái sang phải dọc theo băng chuyền
                LineRecipe activeRec = line.findRecipe(line.getActiveRecipeId());
                if (activeRec != null) {
                    if (ratio < 0.50) {
                        double t = ratio / 0.50;
                        double ix = (lv.inBeltStartX + 4) + ((lv.inBeltEndX - 30) - (lv.inBeltStartX + 4)) * t;
                        Image rawIcon = Assets.getShopIcon(activeRec.createInputPrototype());
                        if (rawIcon != null) {
                            g.drawImage(rawIcon, ix, lv.beltY - 2, 28, 28);
                        }
                    } else {
                        double t = (ratio - 0.50) / 0.50;
                        double ox = (lv.outBeltStartX + 4) + ((lv.outBeltEndX - 30) - (lv.outBeltStartX + 4)) * t;
                        Image outIcon = Assets.getShopIcon(activeRec.createOutputProduct());
                        if (outIcon != null) {
                            g.drawImage(outIcon, ox, lv.beltY - 2, 28, 28);
                        }
                    }
                }

                // Mini progress bar + nhãn tốc độ ngay phía trên máy đang chạy
                double barW = 114.0;
                double barH = 10.0;
                double bx = lv.machineBaseX + (lv.machineW - barW) * 0.5;
                double by = lv.machineBaseY - 14.0;
                g.setFill(Color.rgb(22, 16, 12, 0.90));
                g.fillRect(bx - 2, by - 2, barW + 4, barH + 4);
                g.setStroke(Color.web("#FACC15"));
                g.setLineWidth(1.5);
                g.strokeRect(bx - 2, by - 2, barW + 4, barH + 4);
                g.setFill(Color.web("#22C55E"));
                g.fillRect(bx, by, barW * ratio, barH);
            } else {
                // Máy chờ nạp liệu: chấm/icon trạng thái chờ màu cam nhấp nháy phía trên phễu
                double pulse = 0.45 + 0.55 * Math.abs(Math.sin(elapsedSec * 3.2 + i));
                double dx = lv.hopperCenterX - 6;
                double dy = lv.hopperTopY - 16 + Math.sin(elapsedSec * 3.0 + i) * 2.0;
                g.setFill(Color.rgb(34, 18, 8, 0.85));
                g.fillRect(dx - 2, dy - 2, 16, 16);
                g.setFill(Color.rgb(245, 158, 11, pulse));
                g.fillRect(dx + 1, dy + 1, 10, 10);
            }

            // Nhãn nhỏ "Phễu: x/20 • x1" ngay dưới chân phễu
            String qTxt = "x" + line.getSpeedLevel() + " | " + line.getQueueSize() + "/" + FactoryManager.MAX_QUEUE_SIZE;
            g.setFill(Color.rgb(24, 14, 8, 0.84));
            g.fillRect(lv.hopperCenterX - 38, lv.hopperTopY + 72, 76, 16);
            g.setFill(running ? Color.web("#86EFAC") : Color.web("#FDE68A"));
            g.fillText(qTxt, lv.hopperCenterX - 33, lv.hopperTopY + 84);
        }

        // 3. Hạt khói hơi nước & tia sáng bốc lên từ các máy đang chạy
        for (SteamParticle p : particles) {
            double alpha = Math.max(0.0, 1.0 - (p.age / p.maxAge));
            if (p.spark) {
                g.setFill(Color.rgb(253, 224, 71, alpha));
            } else {
                g.setFill(Color.rgb(240, 244, 248, alpha * 0.72));
            }
            g.fillRect(p.x, p.y, p.size, p.size);
        }

        // 4. Huy hiệu số lượng thành phẩm đang sẵn sàng trên Khu Kho Thành Phẩm bên phải
        int outCount = factoryManager.getTotalOutputCount();
        if (outCount > 0) {
            int val = factoryManager.computeTotalOutputValue(marketManager);
            String badge = "📦 " + outCount + " món (+$" + val + ")";
            double bw = Math.max(136, badge.length() * 7.2 + 14);
            double bx = 1137 - bw * 0.5;
            double by = 252 + Math.sin(elapsedSec * 4.0) * 2.0;
            g.setFill(Color.rgb(20, 62, 30, 0.94));
            g.fillRect(bx, by, bw, 22);
            g.setStroke(Color.web("#4ADE80"));
            g.setLineWidth(2.0);
            g.strokeRect(bx, by, bw, 22);
            g.setFill(Color.web("#DCFCE7"));
            g.fillText(badge, bx + 8, by + 15);
        }
    }

    // ==================== 6. CÁC POPUP ĐIỀU KHIỂN GỌN TẠI TỪNG TRẠM ====================

    /** Popup 1: Kho Nguyên Liệu (Cột bên trái) — xem danh sách nguyên liệu & nạp nhanh vào đúng dây chuyền. */
    private void openRawStoragePopup() {
        openLinePopupIdx = -1;
        openOutputPopupActive = false;

        VBox listBox = new VBox(8);
        listBox.setPadding(new Insets(4));
        int shown = 0;

        if (player != null) {
            for (Map.Entry<Item, Integer> e : player.getInventory().getItems().entrySet()) {
                Item it = e.getKey();
                int qty = e.getValue();
                if (qty <= 0) continue;
                boolean rawInput = (it instanceof HarvestedCropItem)
                        || (it instanceof AnimalProductItem && it.getName().equalsIgnoreCase("Fresh Milk"));
                if (!rawInput) continue;
                shown++;

                int targetLineIdx = findMatchingLineIndex(it);
                String targetTag = (targetLineIdx >= 0) ? ("Dây chuyền " + (targetLineIdx + 1)) : "Chưa có máy";

                ImageView iv = Assets.imageView(Assets.getShopIcon(it), 30);
                VBox info = new VBox(2);
                Label nm = new Label(it.getName().replace(" (Crop)", "") + " ×" + qty);
                nm.setStyle("-fx-font-family: " + FONT_PIXEL + "; -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: #3B1F0A;");
                Label sub = new Label("➡ " + targetTag);
                sub.setStyle("-fx-font-family: " + FONT_PIXEL + "; -fx-font-size: 10.5px; -fx-text-fill: #7A4B26;");
                info.getChildren().addAll(nm, sub);
                Region sp = new Region();
                HBox.setHgrow(sp, Priority.ALWAYS);

                HBox row = new HBox(8);
                row.setAlignment(Pos.CENTER_LEFT);
                row.setPadding(new Insets(7, 10, 7, 10));
                row.setStyle("-fx-background-color: #FFFBF0; -fx-border-color: #B4844C; -fx-border-width: 2px;");
                if (iv != null) row.getChildren().add(iv);
                row.getChildren().addAll(info, sp);

                if (targetLineIdx >= 0) {
                    Button b1 = makePixelActionBtn("Nạp +1", "#3B82C4", "#1E4C78", () -> {
                        quickFeedFromRawInventory(it, 1);
                        openRawStoragePopup();
                    });
                    Button bAll = makePixelActionBtn("Nạp Hết", "#D98A1C", "#78480A", () -> {
                        quickFeedFromRawInventory(it, FactoryManager.MAX_QUEUE_SIZE);
                        openRawStoragePopup();
                    });
                    row.getChildren().addAll(b1, bAll);
                }
                listBox.getChildren().add(row);
            }
        }

        if (shown == 0) {
            Label empty = new Label("Túi chưa có Cà chua, Khoai tây, Ngô, Lúa nước, Hướng dương hoặc Sữa bò.\nHãy ra trang trại thu hoạch rồi quay lại nạp vào máy!");
            empty.setWrapText(true);
            empty.setStyle("-fx-font-family: " + FONT_PIXEL + "; -fx-font-size: 12px; -fx-text-fill: #6B4220; -fx-padding: 12;");
            listBox.getChildren().add(empty);
        }

        ScrollPane scroll = new ScrollPane(listBox);
        scroll.setFitToWidth(true);
        scroll.setPrefHeight(310);
        scroll.setStyle("-fx-background: #F3E3C2; -fx-background-color: #F3E3C2; -fx-border-color: #8C582B; -fx-border-width: 2px;");

        showWoodPopup("🌾 KHO NGUYÊN LIỆU — NẠP NHANH VÀO DÂY CHUYỀN", scroll, 560);
    }

    /** Popup 2: Điều khiển riêng từng Dây Chuyền (1 / 2 / 3) — chọn công thức, Nạp +1/+5/Hết, Nâng cấp tốc độ. */
    private void openLineControlPopup(int lineIdx) {
        if (lineIdx < 0 || lineIdx >= factoryManager.getLines().size()) return;
        openLinePopupIdx = lineIdx;
        openOutputPopupActive = false;
        ProductionLine line = factoryManager.getLines().get(lineIdx);

        VBox body = new VBox(10);

        // 1. Trạng thái & Phễu hiện tại
        popupLineQueueLabel = new Label("Phễu: " + line.getQueueSize() + "/" + FactoryManager.MAX_QUEUE_SIZE + "  •  Tốc độ: Cấp " + line.getSpeedLevel() + " (x" + line.getSpeedLevel() + ")");
        popupLineQueueLabel.setStyle("-fx-font-family: " + FONT_PIXEL + "; -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: #3B1F0A;");

        popupLineProgressBar = new ProgressBar(line.isRunning() ? line.getProgressRatio() : 0.0);
        popupLineProgressBar.setPrefWidth(300);
        popupLineProgressBar.setPrefHeight(16);
        popupLineProgressBar.setStyle("-fx-accent: #2E9E44; -fx-control-inner-background: #E2CCA5;");

        popupLineTimerLabel = new Label(line.isRunning()
                ? String.format("Đang chạy • Còn %.1fs", line.getRemainingSec())
                : "Đang chờ nạp nguyên liệu");
        popupLineTimerLabel.setStyle("-fx-font-family: " + FONT_PIXEL + "; -fx-font-size: 11.5px; -fx-font-weight: bold; -fx-text-fill: #6B3E1C;");

        HBox progRow = new HBox(10, popupLineProgressBar, popupLineTimerLabel);
        progRow.setAlignment(Pos.CENTER_LEFT);

        // 2. Chọn công thức chế biến của dây chuyền
        Label recHdr = new Label("CHỌN CÔNG THỨC CHẾ BIẾN:");
        recHdr.setStyle("-fx-font-family: " + FONT_PIXEL + "; -fx-font-size: 11.5px; -fx-font-weight: bold; -fx-text-fill: #5C3214;");

        VBox recipeList = new VBox(6);
        for (LineRecipe rec : line.getRecipes()) {
            boolean sel = rec.getRecipeId().equals(line.getSelectedRecipe().getRecipeId());
            FactoryProductItem outItem = rec.createOutputProduct();
            int haveRaw = factoryManager.countAvailableInput(player, rec);
            boolean isHot = marketManager != null && marketManager.isHotItem(outItem);
            int unitPrice = marketManager != null ? marketManager.getSellUnitPrice(outItem) : outItem.getPrice();

            HBox recRow = new HBox(8);
            recRow.setAlignment(Pos.CENTER_LEFT);
            recRow.setPadding(new Insets(6, 10, 6, 10));
            recRow.setStyle(sel
                ? "-fx-background-color: #E87A24; -fx-border-color: #4A1E05; -fx-border-width: 2.5px; -fx-cursor: hand;"
                : "-fx-background-color: #FFFBF0; -fx-border-color: #B4844C; -fx-border-width: 2px; -fx-cursor: hand;"
            );
            ImageView inIv = Assets.imageView(Assets.getShopIcon(rec.createInputPrototype()), 24);
            ImageView outIv = Assets.imageView(Assets.getShopIcon(outItem), 24);
            Label recLbl = new Label(
                rec.getInputDisplayName() + " (Có: " + haveRaw + ")  ➡  " + outItem.getName()
                + "  [$" + unitPrice + (isHot ? " 🔥 HOT" : "") + "]"
            );
            recLbl.setStyle("-fx-font-family: " + FONT_PIXEL + "; -fx-font-size: 11.5px; -fx-font-weight: bold; -fx-text-fill: "
                    + (sel ? "#FFFBEB;" : "#3B1F0A;"));
            if (inIv != null) recRow.getChildren().add(inIv);
            recRow.getChildren().add(recLbl);
            if (outIv != null) recRow.getChildren().add(outIv);
            recRow.setOnMouseClicked(ev -> {
                line.setSelectedRecipeId(rec.getRecipeId());
                SoundHook.playMenuClick();
                openLineControlPopup(lineIdx);
            });
            recipeList.getChildren().add(recRow);
        }

        // 3. Hàng nút Nạp +1 / +5 / Nạp Hết + Nâng cấp tốc độ
        Button f1 = makePixelActionBtn("Nạp +1", "#3B82C4", "#1E4C78", () -> { handleFeedLine(lineIdx, 1); openLineControlPopup(lineIdx); });
        Button f5 = makePixelActionBtn("Nạp +5", "#2E9E44", "#14532D", () -> { handleFeedLine(lineIdx, 5); openLineControlPopup(lineIdx); });
        Button fAll = makePixelActionBtn("Nạp Hết", "#D98A1C", "#78480A", () -> { handleFeedLine(lineIdx, FactoryManager.MAX_QUEUE_SIZE); openLineControlPopup(lineIdx); });

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        Button upgBtn;
        if (line.getSpeedLevel() >= FactoryManager.MAX_SPEED_LEVEL) {
            upgBtn = makePixelActionBtn("⚡ Cấp 3 TỐI ĐA", "#2E7D32", "#14532D", () -> {});
            upgBtn.setDisable(true);
        } else {
            int cost = line.getUpgradeCost();
            upgBtn = makePixelActionBtn("⚡ Nâng Cấp ($" + cost + ")", "#CA8A04", "#713F12", () -> {
                if (factoryManager.upgradeLineSpeed(player, lineIdx)) {
                    SoundHook.playPickup();
                    showToast("⚡ Đã nâng cấp " + line.getLineTitle() + " lên Cấp " + line.getSpeedLevel() + "!", false);
                    refreshTopHud();
                    openLineControlPopup(lineIdx);
                } else {
                    SoundHook.playMenuClick();
                    showToast("⚠ Không đủ tiền ($" + cost + ") để nâng cấp tốc độ!", true);
                }
            });
            upgBtn.setDisable(player == null || player.getMoney() < cost);
        }

        HBox actionRow = new HBox(8, f1, f5, fAll, sp, upgBtn);
        actionRow.setAlignment(Pos.CENTER_LEFT);

        body.getChildren().addAll(popupLineQueueLabel, progRow, recHdr, recipeList, actionRow);
        showWoodPopup("⚙ " + line.getLineTitle(), body, 600);
    }

    /** Popup 3: Kho Thành Phẩm (Cột bên phải) — Xuất bán tất cả (có Sốt giá) hoặc Cất tất cả vào túi đồ. */
    private void openOutputPopup() {
        openLinePopupIdx = -1;
        openOutputPopupActive = true;

        VBox listBox = new VBox(8);
        listBox.setPadding(new Insets(4));
        Map<String, Integer> outMap = factoryManager.getOutputStorage();
        int count = 0;

        for (Map.Entry<String, Integer> e : outMap.entrySet()) {
            int qty = e.getValue();
            if (qty <= 0) continue;
            FactoryProductItem prod = FactoryProductItem.createById(e.getKey());
            if (prod == null) continue;
            count += qty;

            boolean hot = marketManager != null && marketManager.isHotItem(prod);
            int unitPrice = marketManager != null ? marketManager.getSellUnitPrice(prod) : prod.getPrice();

            HBox row = new HBox(10);
            row.setAlignment(Pos.CENTER_LEFT);
            row.setPadding(new Insets(7, 10, 7, 10));
            row.setStyle(hot
                ? "-fx-background-color: #FEF3C7; -fx-border-color: #EA580C; -fx-border-width: 2.5px;"
                : "-fx-background-color: #FFFBF0; -fx-border-color: #B4844C; -fx-border-width: 2px;"
            );

            ImageView iv = Assets.imageView(Assets.getShopIcon(prod), 30);
            VBox meta = new VBox(2);
            Label nm = new Label(prod.getName() + " ×" + qty);
            nm.setStyle("-fx-font-family: " + FONT_PIXEL + "; -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: #3B1F0A;");
            Label pr = new Label("$" + unitPrice + "/món  •  Tổng: $" + (unitPrice * qty) + (hot ? "  [+50% SỐT GIÁ 🔥]" : ""));
            pr.setStyle("-fx-font-family: " + FONT_PIXEL + "; -fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: "
                    + (hot ? "#C2410C;" : "#15803D;"));
            meta.getChildren().addAll(nm, pr);
            if (iv != null) row.getChildren().add(iv);
            row.getChildren().add(meta);
            listBox.getChildren().add(row);
        }

        if (count == 0) {
            Label empty = new Label("Kho thành phẩm đang trống.\nCác dây chuyền đang hoạt động sẽ tự động đẩy hàng ra đây (kể cả khi bạn rời Xưởng)!");
            empty.setWrapText(true);
            empty.setStyle("-fx-font-family: " + FONT_PIXEL + "; -fx-font-size: 12px; -fx-text-fill: #6B4220; -fx-padding: 12;");
            listBox.getChildren().add(empty);
        }

        ScrollPane scroll = new ScrollPane(listBox);
        scroll.setFitToWidth(true);
        scroll.setPrefHeight(260);
        scroll.setStyle("-fx-background: #F3E3C2; -fx-background-color: #F3E3C2; -fx-border-color: #8C582B; -fx-border-width: 2px;");

        int totalVal = factoryManager.computeTotalOutputValue(marketManager);
        Button sellBtn = makePixelActionBtn("💰 XUẤT BÁN TẤT CẢ (+$" + totalVal + ")", "#2E9E44", "#14532D", () -> {
            int earned = factoryManager.sellAllOutputs(player, marketManager);
            if (earned > 0) {
                SoundHook.playPickup();
                if (onMoneyEarnedQuestHook != null) onMoneyEarnedQuestHook.accept(earned);
                showToast("💰 Xuất bán lô hàng Nhà Máy thành công: +$" + earned + "!", false);
                refreshTopHud();
                openOutputPopup();
            }
        });
        sellBtn.setDisable(totalVal <= 0);
        sellBtn.setPrefHeight(38);

        Button bagBtn = makePixelActionBtn("🎒 Cất tất cả vào túi đồ", "#3B82C4", "#1E4C78", () -> {
            int moved = factoryManager.collectAllToInventory(player);
            if (moved > 0) {
                SoundHook.playPickup();
                showToast("🎒 Đã cất " + moved + " thành phẩm vào túi đồ!", false);
                refreshTopHud();
                openOutputPopup();
            }
        });
        bagBtn.setDisable(count <= 0);
        bagBtn.setPrefHeight(38);

        HBox btnRow = new HBox(12, sellBtn, bagBtn);
        btnRow.setAlignment(Pos.CENTER);

        VBox content = new VBox(10, scroll, btnRow);
        showWoodPopup("📦 KHO THÀNH PHẨM ĐẦU RA", content, 580);
    }

    private void showWoodPopup(String titleText, Node bodyNode, double width) {
        Label header = new Label(titleText);
        header.setStyle("-fx-font-family: " + FONT_PIXEL + "; -fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #FFF6DC;");

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        Button closeX = makePixelActionBtn("✕ ĐÓNG (ESC)", "#B9382C", "#4A120C", this::closePopup);
        HBox topRow = new HBox(10, header, sp, closeX);
        topRow.setAlignment(Pos.CENTER_LEFT);

        VBox innerParchment = new VBox(bodyNode);
        innerParchment.setPadding(new Insets(12));
        innerParchment.setStyle("-fx-background-color: #F6E6C6; -fx-border-color: #4A240D; -fx-border-width: 3px;");

        VBox card = new VBox(10, topRow, innerParchment);
        card.setMaxWidth(width);
        card.setPrefWidth(width);
        card.setMaxHeight(VBox.USE_PREF_SIZE);
        card.setPadding(new Insets(14, 16, 16, 16));
        card.setStyle(
            "-fx-background-color: #78421B; -fx-border-color: #241106; -fx-border-width: 4px;"
        );

        popupBackdrop.getChildren().setAll(card);
        popupBackdrop.setVisible(true);
        popupBackdrop.setMouseTransparent(false);
        pressedKeys.clear();
    }

    private void closePopup() {
        openLinePopupIdx = -1;
        openOutputPopupActive = false;
        popupLineProgressBar = null;
        popupLineTimerLabel = null;
        popupLineQueueLabel = null;
        popupBackdrop.setVisible(false);
        popupBackdrop.setMouseTransparent(true);
        Platform.runLater(this::requestFocus);
    }

    private void updateOpenPopupLiveStats() {
        if (openLinePopupIdx < 0 || !popupBackdrop.isVisible()) return;
        ProductionLine line = factoryManager.getLines().get(openLinePopupIdx);
        if (popupLineProgressBar != null) {
            popupLineProgressBar.setProgress(line.isRunning() ? line.getProgressRatio() : 0.0);
        }
        if (popupLineTimerLabel != null) {
            popupLineTimerLabel.setText(line.isRunning()
                    ? String.format("Đang chạy • Còn %.1fs", line.getRemainingSec())
                    : "Đang chờ nạp nguyên liệu");
        }
        if (popupLineQueueLabel != null) {
            popupLineQueueLabel.setText("Phễu: " + line.getQueueSize() + "/" + FactoryManager.MAX_QUEUE_SIZE
                    + "  •  Tốc độ: Cấp " + line.getSpeedLevel() + " (x" + line.getSpeedLevel() + ")");
        }
    }

    // ==================== 7. LOGIC NẠP LIỆU & CẬP NHẬT HUD ====================

    private int findMatchingLineIndex(Item rawItem) {
        List<ProductionLine> lines = factoryManager.getLines();
        for (int i = 0; i < lines.size(); i++) {
            for (LineRecipe rec : lines.get(i).getRecipes()) {
                if (rec.matchesInventoryItem(rawItem)) return i;
            }
        }
        return -1;
    }

    private void quickFeedFromRawInventory(Item rawItem, int count) {
        List<ProductionLine> lines = factoryManager.getLines();
        for (int i = 0; i < lines.size(); i++) {
            ProductionLine ln = lines.get(i);
            for (LineRecipe rec : ln.getRecipes()) {
                if (rec.matchesInventoryItem(rawItem)) {
                    ln.setSelectedRecipeId(rec.getRecipeId());
                    handleFeedLine(i, count);
                    return;
                }
            }
        }
        showToast("⚠ Nguyên liệu này chưa có dây chuyền chế biến phù hợp.", true);
    }

    private void handleFeedLine(int lineIdx, int count) {
        int added = factoryManager.enqueueInput(player, lineIdx, count);
        ProductionLine ln = factoryManager.getLines().get(lineIdx);
        if (added > 0) {
            SoundHook.playMenuClick();
            showToast("✅ Đã nạp +" + added + " " + ln.getSelectedRecipe().getInputDisplayName() + " vào " + ln.getLineTitle() + "!", false);
            refreshTopHud();
        } else {
            SoundHook.playMenuClick();
            if (ln.getQueueSize() >= FactoryManager.MAX_QUEUE_SIZE) {
                showToast("⚠ Phễu nạp đã đầy tối đa 20 nguyên liệu!", true);
            } else {
                showToast("⚠ Trong túi không có [" + ln.getSelectedRecipe().getInputDisplayName() + "]!", true);
            }
        }
    }

    private void refreshTopHud() {
        if (player != null) {
            hudBalanceLabel.setText("💰 $" + player.getMoney());
        }
        if (marketManager != null) {
            hudHotBanner.setText(marketManager.getMorningBannerText());
        }
        int outCnt = factoryManager.getTotalOutputCount();
        hudOutputBadge.setText("📦 Ra lò: " + outCnt + " món");
    }

    private void showToast(String msg, boolean isError) {
        floatingToast.setText(msg);
        floatingToast.setStyle(isError
            ? "-fx-font-family: " + FONT_PIXEL + "; -fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #FEE2E2; -fx-background-color: rgba(127, 29, 29, 0.94); -fx-border-color: #F87171; -fx-border-width: 2px; -fx-padding: 6 14 6 14;"
            : "-fx-font-family: " + FONT_PIXEL + "; -fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #DCFCE7; -fx-background-color: rgba(20, 83, 45, 0.94); -fx-border-color: #4ADE80; -fx-border-width: 2px; -fx-padding: 6 14 6 14;"
        );
        floatingToast.setVisible(true);
        toastTimerSec = 3.2;
        if (onToast != null) onToast.accept(msg);
    }

    private Button makePixelActionBtn(String text, String fillHex, String borderHex, Runnable action) {
        Button b = new Button(text);
        lockButton(b);
        b.setPrefHeight(30);
        b.setStyle(
            "-fx-font-family: " + FONT_PIXEL + "; -fx-font-size: 11.5px; -fx-font-weight: bold;" +
            "-fx-text-fill: #FFFBEB; -fx-background-color: " + fillHex + ";" +
            "-fx-border-color: " + borderHex + "; -fx-border-width: 2.5px;" +
            "-fx-padding: 2 10 2 10; -fx-background-radius: 0; -fx-border-radius: 0; -fx-cursor: hand;"
        );
        b.setOnAction(e -> action.run());
        return b;
    }

    private static void lockButton(Button b) {
        b.setFocusTraversable(false);
        b.setMinWidth(Region.USE_PREF_SIZE);
        b.setTextOverrun(OverrunStyle.CLIP);
    }

    private static void lockLabel(Label l) {
        l.setMinWidth(Region.USE_PREF_SIZE);
        l.setTextOverrun(OverrunStyle.CLIP);
    }

    public void requestExit() {
        if (loopTimer != null) {
            loopTimer.stop();
        }
        pressedKeys.clear();
        SoundHook.playMenuClick();
        if (onExitFactory != null) {
            onExitFactory.run();
        }
    }
}
