package view.screen_controller;

import controller.lifecyclemanager.SaveManager;
import javafx.animation.AnimationTimer;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;
import view.assets.Assets;
import view.fx.SoundHook;
import view.screen_util.GameLauncher;
import view.screen_util.SceneRouter;
import view.screen_util.Screens;

import java.util.ArrayList;
import java.util.List;

/**
 * Hệ thống Main Menu 2 giai đoạn (2 States) chuẩn Pixel Art cho Smart Farm:
 * - Dùng chung nền sạch menu_bg_clean.png (scale cover giữ đúng tỷ lệ, smooth = false)
 *   và bảng logo logo_smart_farm.png (đã tách nền trắng r,g,b > 240 -> Alpha=0 + auto-crop).
 * - Giai đoạn 1 (TITLE_INTRO): Logo lớn nhấp nhô nhẹ ở giữa-trên + nút gỗ "BẮT ĐẦU CHƠI" + dòng nhắc Enter/Space.
 * - Giai đoạn 2 (MAIN_ACTIONS): Logo thu nhỏ (~82%) trượt mượt lên Top-Center (~250ms), phủ tối nhẹ ~20%,
 *   hiển thị cụm 4 nút gỗ pixel art (Chơi mới, Tiếp tục, Cài đặt, Thoát) + nút Quay lại / phím ESC.
 */
public final class MainMenuController {

    public enum MenuState {
        TITLE_INTRO,
        MAIN_ACTIONS
    }

    private static final double REF_W = 1280.0;
    private static final double REF_H = 720.0;
    private static final double TRANSITION_MS = 250.0;
    private static final double LOGO_INTRO_BASE_W = 490.0;
    private static final double LOGO_INTRO_OFFSET_Y = -82.0;
    private static final double LOGO_ACTIONS_SCALE = 0.80;
    private static final double LOGO_ACTIONS_OFFSET_Y = -205.0;

    private static final String FONT_PIXEL = "'Consolas', 'Courier New', monospace";

    @FXML private StackPane rootStack;
    @FXML private Pane bgLayer;
    @FXML private Rectangle dimScrim;
    @FXML private StackPane introLayer;
    @FXML private StackPane actionsLayer;
    @FXML private StackPane logoLayer;
    @FXML private StackPane modalOverlayLayer;
    @FXML private Rectangle transitionCurtain;

    private SceneRouter router;
    private GameLauncher launcher;

    private MenuState currentState = MenuState.TITLE_INTRO;
    private boolean stateAnimating = false;
    private boolean transitionRunning = false;

    private boolean continueEnabled = false;
    private String savedFarmName = "Nông Trại Vui Vẻ";
    private boolean previewUnavailable;
    private int savedDay = 1;
    private int savedMoney = 200;

    // Thành phần nền & logo dùng chung 2 state
    private ImageView bgImageView;
    private Rectangle bgClip;
    private StackPane logoWrapper;
    private ImageView logoImageView;

    // Phần 1: TITLE_INTRO
    private VBox introControlBox;
    private PixelWoodButton btnStartIntro;
    private Label introHintLabel;

    // Phần 2: MAIN_ACTIONS
    private VBox actionsMenuBox;
    private PixelWoodButton btnNewGame;
    private PixelWoodButton btnContinue;
    private PixelWoodButton btnSettings;
    private PixelWoodButton btnExit;
    private PixelWoodButton btnBackToIntro;
    private Label savePreviewTag;
    private final List<PixelWoodButton> actionButtons = new ArrayList<>();
    private int selectedActionIdx = 0;

    // Modal Tạo nông trại mới
    private StackPane createFarmModalCard;
    private TextField farmNameInput;
    private Label overwriteWarnLabel;

    // Animation loop nhẹ nhàng cho bobbing logo & nhấp nháy dòng nhắc
    private AnimationTimer uiAnimTimer;
    private double animSec = 0.0;
    private long lastNanos = 0L;

    @FXML
    private void initialize() {
        rootStack.setFocusTraversable(true);

        // 1. Khởi tạo lớp nền sạch (menu_bg_clean.png) co giãn phủ kín giữ đúng tỷ lệ, smooth = false
        setupBackgroundLayer();

        // 2. Bind kích thước lớp phủ tối & màn chuyển cảnh theo cửa sổ
        dimScrim.widthProperty().bind(rootStack.widthProperty());
        dimScrim.heightProperty().bind(rootStack.heightProperty());
        transitionCurtain.widthProperty().bind(rootStack.widthProperty());
        transitionCurtain.heightProperty().bind(rootStack.heightProperty());

        // 3. Khởi tạo logo dùng chung (logo_smart_farm.png đã khử nền trắng + auto-crop)
        setupSharedLogoLayer();

        // 4. Dựng giao diện Phần 1 (TITLE_INTRO) & Phần 2 (MAIN_ACTIONS)
        buildIntroLayer();
        buildActionsLayer();

        // 5. Dựng modal tạo nông trại mới & gán click ra ngoài để đóng
        modalOverlayLayer.setAlignment(Pos.CENTER);
        modalOverlayLayer.setOnMouseClicked(e -> {
            if (e.getTarget() == modalOverlayLayer) closeModal();
        });
        createFarmModalCard = buildCreateFarmModalCard();

        // 6. Responsive khi cửa sổ thay đổi kích thước
        rootStack.widthProperty().addListener((obs, ov, nv) -> updateResponsiveLayout());
        rootStack.heightProperty().addListener((obs, ov, nv) -> updateResponsiveLayout());
        Platform.runLater(this::updateResponsiveLayout);

        // 7. Hỗ trợ đầy đủ bàn phím (Up/Down/W/S, Enter, Space, ESC)
        rootStack.setOnKeyPressed(this::handleKeyPressed);

        // 8. Tự động phát nhạc nền 8-bit khi Main Menu hiển thị và tắt khi vào game
        rootStack.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                Platform.runLater(rootStack::requestFocus);
                if (rootStack.getParent() != null) {
                    SoundHook.startMenuBgm();
                }
            }
        });
        rootStack.parentProperty().addListener((obs, oldParent, newParent) -> {
            if (newParent != null && rootStack.getScene() != null) {
                transitionRunning = false;
                transitionCurtain.setVisible(false);
                transitionCurtain.setOpacity(0.0);
                SoundHook.startMenuBgm();
                Platform.runLater(rootStack::requestFocus);
            } else if (newParent == null) {
                SoundHook.stopMenuBgm();
            }
        });

        // Bắt đầu mặc định ở Phần 1 (TITLE_INTRO)
        applyStateInstant(MenuState.TITLE_INTRO);
        startUiAnimationLoop();
    }

    // ==================== PUBLIC API (GIỮ NGUYÊN 100% CALLBACK VỚI MAIN.JAVA) ====================

    public void init(SceneRouter router, GameLauncher launcher) {
        this.router = router;
        this.launcher = launcher;
    }

    public void setContinueEnabled(boolean enabled) {
        this.continueEnabled = enabled;
        refreshContinueButtonState();
    }

    public void updateFarmPreview(boolean hasSave, String farmName, int day, int money) {
        this.continueEnabled = hasSave;
        previewUnavailable = hasSave && farmName == null;
        this.savedFarmName = (farmName != null && !farmName.trim().isEmpty()) ? farmName.trim() : "Nông Trại Vui Vẻ";
        this.savedDay = Math.max(1, day);
        this.savedMoney = Math.max(0, money);

        refreshContinueButtonState();
        if (overwriteWarnLabel != null) {
            overwriteWarnLabel.setVisible(hasSave);
            overwriteWarnLabel.setManaged(hasSave);
        }
    }

    /** Chuyển thẳng vào Phần 2 (MAIN_ACTIONS) khi người chơi quay về Main Menu từ trong game. */
    public void showDashboardDirectly() {
        transitionRunning = false;
        transitionCurtain.setVisible(false);
        transitionCurtain.setOpacity(0.0);
        closeModal();
        applyStateInstant(MenuState.MAIN_ACTIONS);
        SoundHook.startMenuBgm();
        Platform.runLater(rootStack::requestFocus);
    }

    // ==================== 1. NỀN SẠCH & LOGO DÙNG CHUNG ====================

    private void setupBackgroundLayer() {
        Image bgImg = Assets.MENU_BG_CLEAN;
        if (bgImg == null) {
            java.net.URL url = getClass().getResource("/view/assets/ui/menu_bg_clean.png");
            if (url != null) {
                bgImg = new Image(url.toExternalForm(), 0, 0, true, false);
            }
        }
        bgImageView = new ImageView(bgImg);
        bgImageView.setSmooth(false);
        bgImageView.setPreserveRatio(false);
        bgImageView.setMouseTransparent(true);

        bgClip = new Rectangle(REF_W, REF_H);
        bgClip.widthProperty().bind(rootStack.widthProperty());
        bgClip.heightProperty().bind(rootStack.heightProperty());
        bgLayer.setClip(bgClip);
        bgLayer.getChildren().setAll(bgImageView);
    }

    private void setupSharedLogoLayer() {
        Image logoImg = Assets.LOGO_SMART_FARM;
        if (logoImg == null) {
            logoImg = Assets.loadSpriteStripWhiteBg("/view/assets/ui/logo_smart_farm.png", -1.0);
        }
        logoImageView = new ImageView(logoImg);
        logoImageView.setSmooth(false);
        logoImageView.setPreserveRatio(true);
        logoImageView.setFitWidth(LOGO_INTRO_BASE_W);

        logoWrapper = new StackPane(logoImageView);
        logoWrapper.setPickOnBounds(false);
        logoWrapper.setMaxSize(StackPane.USE_PREF_SIZE, StackPane.USE_PREF_SIZE);

        logoLayer.setAlignment(Pos.CENTER);
        logoLayer.getChildren().setAll(logoWrapper);
    }

    // ==================== 2. PHẦN 1: KHUNG GIỚI THIỆU (TITLE_INTRO) ====================

    private void buildIntroLayer() {
        btnStartIntro = new PixelWoodButton("BẮT ĐẦU CHƠI", 308, 58, true, () -> {
            if (currentState == MenuState.TITLE_INTRO && !stateAnimating && !transitionRunning) {
                transitionToState(MenuState.MAIN_ACTIONS);
            }
        });
        btnStartIntro.setSelected(true);

        introHintLabel = new Label("Nhấn Bắt Đầu Chơi hoặc Enter / Space");
        introHintLabel.setStyle(
            "-fx-font-family: " + FONT_PIXEL + ";" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #FFF6D6;" +
            "-fx-background-color: rgba(24, 14, 7, 0.72);" +
            "-fx-border-color: #3D1F0C;" +
            "-fx-border-width: 2px;" +
            "-fx-padding: 5 14 5 14;"
        );

        introControlBox = new VBox(14, btnStartIntro, introHintLabel);
        introControlBox.setAlignment(Pos.CENTER);
        introControlBox.setMaxSize(VBox.USE_PREF_SIZE, VBox.USE_PREF_SIZE);
        introControlBox.setTranslateY(170.0);

        introLayer.setAlignment(Pos.CENTER);
        introLayer.getChildren().setAll(introControlBox);
    }

    // ==================== 3. PHẦN 2: KHUNG MENU CHÍNH (MAIN_ACTIONS) ====================

    private void buildActionsLayer() {
        btnNewGame = new PixelWoodButton("CHƠI MỚI", 306, 52, true, this::onStartNew);
        btnContinue = new PixelWoodButton("TIẾP TỤC", 306, 52, false, this::onContinue);
        btnSettings = new PixelWoodButton("CÀI ĐẶT", 306, 52, false, this::openSettingsModal);
        btnExit = new PixelWoodButton("THOÁT", 306, 52, false, this::onQuit);

        actionButtons.clear();
        actionButtons.add(btnNewGame);
        actionButtons.add(btnContinue);
        actionButtons.add(btnSettings);
        actionButtons.add(btnExit);

        // Đồng bộ hover chuột với con trỏ chọn bàn phím
        for (int i = 0; i < actionButtons.size(); i++) {
            final int idx = i;
            actionButtons.get(i).setOnHoverCallback(() -> selectActionIndex(idx, true));
        }

        savePreviewTag = new Label();
        savePreviewTag.setStyle(
            "-fx-font-family: " + FONT_PIXEL + ";" +
            "-fx-font-size: 12.5px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #FDE9B0;" +
            "-fx-background-color: rgba(24, 14, 7, 0.76);" +
            "-fx-border-color: #5C3216;" +
            "-fx-border-width: 2px;" +
            "-fx-padding: 4 12 4 12;"
        );
        savePreviewTag.setVisible(false);
        savePreviewTag.setManaged(false);

        actionsMenuBox = new VBox(11, btnNewGame, btnContinue, btnSettings, btnExit, savePreviewTag);
        actionsMenuBox.setAlignment(Pos.CENTER);
        actionsMenuBox.setMaxSize(VBox.USE_PREF_SIZE, VBox.USE_PREF_SIZE);
        actionsMenuBox.setTranslateY(112.0);

        // Nút mũi tên quay lại nhỏ gọn góc trên-trái để về Phần 1 (TITLE_INTRO)
        btnBackToIntro = new PixelWoodButton("◀ QUAY LẠI", 142, 40, false, () -> {
            if (currentState == MenuState.MAIN_ACTIONS && !stateAnimating && !modalOverlayLayer.isVisible()) {
                transitionToState(MenuState.TITLE_INTRO);
            }
        });
        btnBackToIntro.setShowLeftArrowOnFocus(false);
        StackPane.setAlignment(btnBackToIntro, Pos.TOP_LEFT);
        StackPane.setMargin(btnBackToIntro, new Insets(20, 0, 0, 22));

        actionsLayer.setAlignment(Pos.CENTER);
        actionsLayer.getChildren().setAll(actionsMenuBox, btnBackToIntro);

        refreshContinueButtonState();
        selectActionIndex(0, false);
    }

    private void refreshContinueButtonState() {
        boolean canContinue = continueEnabled || SaveManager.exists();
        if (btnContinue != null) {
            btnContinue.setEnabledState(canContinue);
        }
        if (savePreviewTag != null) {
            if (canContinue) {
                savePreviewTag.setText(previewUnavailable ? "Không thể đọc thông tin nông trại đã lưu."
                        : "Nông trại: " + savedFarmName + "  •  Ngày " + savedDay + "  •  $" + savedMoney);
                savePreviewTag.setVisible(true);
                savePreviewTag.setManaged(true);
            } else {
                savePreviewTag.setVisible(false);
                savePreviewTag.setManaged(false);
            }
        }
        if (selectedActionIdx == 1 && !canContinue) {
            selectActionIndex(0, false);
        }
    }

    // ==================== 4. CHUYỂN TIẾP MƯỢT GIỮA 2 TRẠNG THÁI (~250ms) ====================

    private void applyStateInstant(MenuState state) {
        currentState = state;
        stateAnimating = false;
        double scaleUi = computeUiScale();

        if (state == MenuState.TITLE_INTRO) {
            dimScrim.setVisible(false);
            dimScrim.setOpacity(0.0);

            introLayer.setVisible(true);
            introLayer.setMouseTransparent(false);
            introLayer.setOpacity(1.0);
            introControlBox.setTranslateY(170.0 * scaleUi);

            actionsLayer.setVisible(false);
            actionsLayer.setMouseTransparent(true);
            actionsLayer.setOpacity(0.0);

            logoWrapper.setScaleX(1.0);
            logoWrapper.setScaleY(1.0);
            logoWrapper.setTranslateY(LOGO_INTRO_OFFSET_Y * scaleUi);
        } else {
            dimScrim.setVisible(true);
            dimScrim.setOpacity(1.0);

            introLayer.setVisible(false);
            introLayer.setMouseTransparent(true);
            introLayer.setOpacity(0.0);

            actionsLayer.setVisible(true);
            actionsLayer.setMouseTransparent(false);
            actionsLayer.setOpacity(1.0);
            actionsMenuBox.setTranslateY(112.0 * scaleUi);

            logoWrapper.setScaleX(LOGO_ACTIONS_SCALE);
            logoWrapper.setScaleY(LOGO_ACTIONS_SCALE);
            logoWrapper.setTranslateY(LOGO_ACTIONS_OFFSET_Y * scaleUi);
            selectActionIndex(0, false);
        }
    }

    private void transitionToState(MenuState target) {
        if (stateAnimating || target == currentState) return;
        stateAnimating = true;
        currentState = target;

        double scaleUi = computeUiScale();
        Duration dur = Duration.millis(TRANSITION_MS);
        ParallelTransition pt = new ParallelTransition();

        if (target == MenuState.MAIN_ACTIONS) {
            // Logo thu nhỏ nhẹ (~80%) & trượt lên Top-Center
            ScaleTransition logoScale = new ScaleTransition(dur, logoWrapper);
            logoScale.setToX(LOGO_ACTIONS_SCALE);
            logoScale.setToY(LOGO_ACTIONS_SCALE);
            logoScale.setInterpolator(Interpolator.EASE_BOTH);

            TranslateTransition logoMove = new TranslateTransition(dur, logoWrapper);
            logoMove.setToY(LOGO_ACTIONS_OFFSET_Y * scaleUi);
            logoMove.setInterpolator(Interpolator.EASE_BOTH);

            // Ẩn Phần 1
            introLayer.setMouseTransparent(true);
            FadeTransition introOut = new FadeTransition(Duration.millis(160), introLayer);
            introOut.setToValue(0.0);

            // Hiện lớp phủ tối nhẹ (~20%) & trượt cụm nút Phần 2 lên nhẹ nhàng
            dimScrim.setVisible(true);
            FadeTransition scrimIn = new FadeTransition(dur, dimScrim);
            scrimIn.setToValue(1.0);

            actionsLayer.setVisible(true);
            actionsLayer.setMouseTransparent(false);
            actionsLayer.setOpacity(0.0);
            actionsMenuBox.setTranslateY(134.0 * scaleUi);

            FadeTransition actionsIn = new FadeTransition(dur, actionsLayer);
            actionsIn.setFromValue(0.0);
            actionsIn.setToValue(1.0);

            TranslateTransition actionsMove = new TranslateTransition(dur, actionsMenuBox);
            actionsMove.setToY(112.0 * scaleUi);
            actionsMove.setInterpolator(Interpolator.EASE_OUT);

            pt.getChildren().addAll(logoScale, logoMove, introOut, scrimIn, actionsIn, actionsMove);
            pt.setOnFinished(e -> {
                introLayer.setVisible(false);
                stateAnimating = false;
                selectActionIndex(0, false);
                Platform.runLater(rootStack::requestFocus);
            });
        } else {
            // Quay ngược từ MAIN_ACTIONS về TITLE_INTRO (~250ms)
            ScaleTransition logoScale = new ScaleTransition(dur, logoWrapper);
            logoScale.setToX(1.0);
            logoScale.setToY(1.0);
            logoScale.setInterpolator(Interpolator.EASE_BOTH);

            TranslateTransition logoMove = new TranslateTransition(dur, logoWrapper);
            logoMove.setToY(LOGO_INTRO_OFFSET_Y * scaleUi);
            logoMove.setInterpolator(Interpolator.EASE_BOTH);

            actionsLayer.setMouseTransparent(true);
            FadeTransition actionsOut = new FadeTransition(Duration.millis(160), actionsLayer);
            actionsOut.setToValue(0.0);

            FadeTransition scrimOut = new FadeTransition(dur, dimScrim);
            scrimOut.setToValue(0.0);

            introLayer.setVisible(true);
            introLayer.setMouseTransparent(false);
            introLayer.setOpacity(0.0);
            introControlBox.setTranslateY(188.0 * scaleUi);

            FadeTransition introIn = new FadeTransition(dur, introLayer);
            introIn.setFromValue(0.0);
            introIn.setToValue(1.0);

            TranslateTransition introMove = new TranslateTransition(dur, introControlBox);
            introMove.setToY(170.0 * scaleUi);
            introMove.setInterpolator(Interpolator.EASE_OUT);

            pt.getChildren().addAll(logoScale, logoMove, actionsOut, scrimOut, introIn, introMove);
            pt.setOnFinished(e -> {
                actionsLayer.setVisible(false);
                dimScrim.setVisible(false);
                stateAnimating = false;
                Platform.runLater(rootStack::requestFocus);
            });
        }

        pt.play();
    }

    // ==================== 5. ĐIỀU KHIỂN BÀN PHÍM & RESPONSIVE ====================

    private void handleKeyPressed(javafx.scene.input.KeyEvent e) {
        if (transitionRunning) {
            e.consume();
            return;
        }
        KeyCode code = e.getCode();

        // Khi đang mở hộp thoại phụ (Tạo nông trại / Cài đặt)
        if (modalOverlayLayer.isVisible()) {
            if (code == KeyCode.ESCAPE) {
                e.consume();
                SoundHook.playMenuClick();
                closeModal();
            }
            return;
        }

        if (stateAnimating) {
            e.consume();
            return;
        }

        if (currentState == MenuState.TITLE_INTRO) {
            if (code == KeyCode.ENTER || code == KeyCode.SPACE) {
                e.consume();
                SoundHook.playMenuClick();
                transitionToState(MenuState.MAIN_ACTIONS);
            }
            return;
        }

        // Trạng thái MAIN_ACTIONS
        if (code == KeyCode.UP || code == KeyCode.W) {
            e.consume();
            moveActionSelection(-1);
        } else if (code == KeyCode.DOWN || code == KeyCode.S) {
            e.consume();
            moveActionSelection(1);
        } else if (code == KeyCode.ENTER || code == KeyCode.SPACE) {
            e.consume();
            if (selectedActionIdx >= 0 && selectedActionIdx < actionButtons.size()) {
                PixelWoodButton active = actionButtons.get(selectedActionIdx);
                if (active.isEnabledState()) {
                    active.triggerPressFeedbackAndRun();
                }
            }
        } else if (code == KeyCode.ESCAPE) {
            e.consume();
            SoundHook.playMenuClick();
            transitionToState(MenuState.TITLE_INTRO);
        }
    }

    private void moveActionSelection(int delta) {
        if (actionButtons.isEmpty()) return;
        int n = actionButtons.size();
        int next = selectedActionIdx;
        for (int tries = 0; tries < n; tries++) {
            next = Math.floorMod(next + delta, n);
            if (actionButtons.get(next).isEnabledState()) {
                selectActionIndex(next, true);
                return;
            }
        }
    }

    private void selectActionIndex(int idx, boolean playSfx) {
        if (idx < 0 || idx >= actionButtons.size()) return;
        if (!actionButtons.get(idx).isEnabledState()) return;
        boolean changed = (selectedActionIdx != idx);
        selectedActionIdx = idx;
        for (int i = 0; i < actionButtons.size(); i++) {
            actionButtons.get(i).setSelected(i == selectedActionIdx);
        }
        if (playSfx && changed) {
            SoundHook.playMenuHoverPop();
        }
    }

    private double computeUiScale() {
        double vw = rootStack.getWidth() > 1.0 ? rootStack.getWidth() : REF_W;
        double vh = rootStack.getHeight() > 1.0 ? rootStack.getHeight() : REF_H;
        return Math.max(0.72, Math.min(1.30, Math.min(vw / REF_W, vh / REF_H)));
    }

    private void updateResponsiveLayout() {
        double vw = rootStack.getWidth() > 1.0 ? rootStack.getWidth() : REF_W;
        double vh = rootStack.getHeight() > 1.0 ? rootStack.getHeight() : REF_H;

        // 1. Scale nền menu_bg_clean.png kiểu "cover" phủ kín cửa sổ, giữ đúng tỷ lệ gốc, không méo
        if (bgImageView != null && bgImageView.getImage() != null) {
            double iw = bgImageView.getImage().getWidth();
            double ih = bgImageView.getImage().getHeight();
            if (iw > 0 && ih > 0) {
                double coverScale = Math.max(vw / iw, vh / ih);
                double drawW = Math.ceil(iw * coverScale) + 2.0;
                double drawH = Math.ceil(ih * coverScale) + 2.0;
                bgImageView.setFitWidth(drawW);
                bgImageView.setFitHeight(drawH);
                bgImageView.setLayoutX((vw - drawW) * 0.5);
                bgImageView.setLayoutY((vh - drawH) * 0.5);
            }
        }

        // 2. Căn chỉnh tỷ lệ logo & cụm nút theo kích thước cửa sổ
        double scaleUi = computeUiScale();
        if (logoImageView != null) {
            logoImageView.setFitWidth(LOGO_INTRO_BASE_W * scaleUi);
        }
        if (!stateAnimating) {
            if (logoWrapper != null) {
                logoWrapper.setTranslateY((currentState == MenuState.TITLE_INTRO ? LOGO_INTRO_OFFSET_Y : LOGO_ACTIONS_OFFSET_Y) * scaleUi);
            }
            if (introControlBox != null) {
                introControlBox.setScaleX(scaleUi);
                introControlBox.setScaleY(scaleUi);
                introControlBox.setTranslateY(170.0 * scaleUi);
            }
            if (actionsMenuBox != null) {
                actionsMenuBox.setScaleX(scaleUi);
                actionsMenuBox.setScaleY(scaleUi);
                actionsMenuBox.setTranslateY(112.0 * scaleUi);
            }
        }
    }

    private void startUiAnimationLoop() {
        if (uiAnimTimer != null) uiAnimTimer.stop();
        lastNanos = 0L;
        uiAnimTimer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (rootStack.getScene() == null || rootStack.getParent() == null) return;
                double dt = (lastNanos == 0L) ? 0.016 : Math.min(0.05, (now - lastNanos) / 1_000_000_000.0);
                lastNanos = now;
                animSec += dt;

                // Hiệu ứng logo nhấp nhô nhẹ theo trục Y khi ở màn hình giới thiệu
                if (logoImageView != null) {
                    if (currentState == MenuState.TITLE_INTRO && !stateAnimating) {
                        logoImageView.setTranslateY(Math.sin(animSec * 2.4) * 5.0);
                    } else {
                        logoImageView.setTranslateY(0.0);
                    }
                }

                // Dòng nhắc Enter / Space nhấp nháy êm nhẹ
                if (introHintLabel != null && introLayer.isVisible()) {
                    introHintLabel.setOpacity(0.55 + 0.45 * (0.5 + 0.5 * Math.sin(animSec * 3.4)));
                }
            }
        };
        uiAnimTimer.start();
    }

    // ==================== 6. MODAL TẠO NÔNG TRẠI MỚI & CÀI ĐẶT (PHONG CÁCH GỖ PIXEL SẮC NÉT) ====================

    private StackPane buildCreateFarmModalCard() {
        Label header = makePixelTitleLabel("TẠO NÔNG TRẠI MỚI", 20);

        Label prompt = new Label("Đặt tên cho nông trại mới của bạn:");
        prompt.setStyle("-fx-font-family: " + FONT_PIXEL + "; -fx-font-size: 13.5px; -fx-font-weight: bold; -fx-text-fill: #3D1F0A;");

        farmNameInput = new TextField("Nông Trại Vui Vẻ");
        farmNameInput.setPromptText("Nhập tên nông trại...");
        farmNameInput.setPrefHeight(40);
        farmNameInput.setStyle(
            "-fx-font-family: " + FONT_PIXEL + "; -fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #2B1406;" +
            "-fx-background-color: #FFF9E8; -fx-border-color: #4A240D; -fx-border-width: 3px;" +
            "-fx-background-radius: 0; -fx-border-radius: 0; -fx-padding: 5 10 5 10;"
        );
        farmNameInput.textProperty().addListener((obs, oldV, newV) -> {
            if (newV != null && newV.length() > 26) farmNameInput.setText(newV.substring(0, 26));
        });
        farmNameInput.setOnAction(e -> confirmCreateNewFarm());

        HBox chips = new HBox(8);
        String[] presets = { "Thung Lũng Xanh", "Nông Trại Luffy", "Đồi Hướng Dương" };
        for (String pr : presets) {
            Button chip = new Button(pr);
            chip.setFocusTraversable(false);
            chip.setStyle(
                "-fx-font-family: " + FONT_PIXEL + "; -fx-font-size: 11.5px; -fx-font-weight: bold;" +
                "-fx-text-fill: #3D1F0A; -fx-background-color: #E7CE9F;" +
                "-fx-border-color: #6B3A18; -fx-border-width: 2px;" +
                "-fx-padding: 4 8 4 8; -fx-background-radius: 0; -fx-border-radius: 0; -fx-cursor: hand;"
            );
            chip.setOnAction(e -> {
                SoundHook.playMenuClick();
                farmNameInput.setText(pr);
                farmNameInput.positionCaret(pr.length());
            });
            chips.getChildren().add(chip);
        }

        overwriteWarnLabel = new Label("Lưu ý: Tạo mới sẽ thay thế bản lưu nông trại cũ.");
        overwriteWarnLabel.setStyle("-fx-font-family: " + FONT_PIXEL + "; -fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #A12D16;");
        overwriteWarnLabel.setVisible(false);
        overwriteWarnLabel.setManaged(false);

        VBox parchment = new VBox(10, prompt, farmNameInput, chips, overwriteWarnLabel);
        parchment.setPadding(new Insets(14, 16, 14, 16));
        parchment.setStyle(
            "-fx-background-color: #F4E1BA; -fx-border-color: #4A240D; -fx-border-width: 3px;" +
            "-fx-background-radius: 0; -fx-border-radius: 0;"
        );

        PixelWoodButton btnGo = new PixelWoodButton("BẮT ĐẦU", 184, 44, true, this::confirmCreateNewFarm);
        btnGo.setShowLeftArrowOnFocus(false);
        PixelWoodButton btnCancel = new PixelWoodButton("QUAY LẠI", 146, 44, false, this::closeModal);
        btnCancel.setShowLeftArrowOnFocus(false);

        HBox actions = new HBox(14, btnGo, btnCancel);
        actions.setAlignment(Pos.CENTER);

        VBox inner = new VBox(14, header, parchment, actions);
        inner.setAlignment(Pos.CENTER);
        return buildPixelWoodPanel(inner, 510, 326);
    }

    private void openCreateFarmModal() {
        if (overwriteWarnLabel != null) {
            boolean hasSave = continueEnabled || SaveManager.exists();
            overwriteWarnLabel.setVisible(hasSave);
            overwriteWarnLabel.setManaged(hasSave);
        }
        showModalNode(createFarmModalCard);
        Platform.runLater(() -> {
            farmNameInput.requestFocus();
            farmNameInput.selectAll();
        });
    }

    private void confirmCreateNewFarm() {
        String raw = (farmNameInput != null) ? farmNameInput.getText() : "";
        String chosenName = (raw == null || raw.trim().isEmpty()) ? "Nông Trại Vui Vẻ" : raw.trim();
        closeModal();
        playGateFadeAndRun(() -> {
            if (launcher != null) launcher.startNewFarm(chosenName);
        });
    }

    private void openSettingsModal() {
        Label header = makePixelTitleLabel("CÀI ĐẶT", 20);

        // 1. Thanh chỉnh âm lượng tổng (Master Volume 0%..100%) dạng pixel từng nấc
        Label volTitle = new Label();
        volTitle.setStyle("-fx-font-family: " + FONT_PIXEL + "; -fx-font-size: 13.5px; -fx-font-weight: bold; -fx-text-fill: #3B1E0A;");

        HBox volSegs = new HBox(4);
        volSegs.setAlignment(Pos.CENTER_LEFT);
        Rectangle[] segRects = new Rectangle[10];
        for (int i = 0; i < 10; i++) {
            Rectangle seg = new Rectangle(18, 18);
            seg.setStroke(Color.web("#2E1508"));
            seg.setStrokeWidth(2.0);
            segRects[i] = seg;
            volSegs.getChildren().add(seg);
        }

        Runnable syncVolumeUi = () -> {
            int pct = (int) Math.round(SoundHook.getMasterVolume() * 100.0);
            volTitle.setText("ÂM LƯỢNG TỔNG: " + pct + "%");
            int lit = (int) Math.round(SoundHook.getMasterVolume() * 10.0);
            for (int i = 0; i < 10; i++) {
                segRects[i].setFill(i < lit ? Color.web("#F0B432") : Color.web("#593218"));
            }
        };
        syncVolumeUi.run();

        Button btnVolDown = makeSmallPixelSquareBtn("-", () -> {
            SoundHook.setMasterVolume(Math.max(0.0, Math.round((SoundHook.getMasterVolume() - 0.1) * 10.0) / 10.0));
            syncVolumeUi.run();
            SoundHook.playMenuClick();
        });
        Button btnVolUp = makeSmallPixelSquareBtn("+", () -> {
            SoundHook.setMasterVolume(Math.min(1.0, Math.round((SoundHook.getMasterVolume() + 0.1) * 10.0) / 10.0));
            syncVolumeUi.run();
            SoundHook.playMenuClick();
        });
        HBox volBarRow = new HBox(8, btnVolDown, volSegs, btnVolUp);
        volBarRow.setAlignment(Pos.CENTER_LEFT);

        // 2. Bật / Tắt Nhạc nền 8-bit & Hiệu ứng SFX
        Button bgmBtn = makeSmallPixelToggleBtn();
        Runnable syncBgm = () -> {
            boolean on = SoundHook.isBgmEnabled();
            bgmBtn.setText("NHẠC NỀN 8-BIT: " + (on ? "BẬT" : "TẮT"));
            styleToggleButton(bgmBtn, on);
        };
        syncBgm.run();
        bgmBtn.setOnAction(e -> {
            boolean next = !SoundHook.isBgmEnabled();
            SoundHook.setBgmEnabled(next);
            if (next) SoundHook.startMenuBgm();
            SoundHook.playMenuClick();
            syncBgm.run();
        });

        Button sfxBtn = makeSmallPixelToggleBtn();
        Runnable syncSfx = () -> {
            boolean on = SoundHook.isEnabled();
            sfxBtn.setText("ÂM THANH SFX: " + (on ? "BẬT" : "TẮT"));
            styleToggleButton(sfxBtn, on);
        };
        syncSfx.run();
        sfxBtn.setOnAction(e -> {
            SoundHook.setEnabled(!SoundHook.isEnabled());
            SoundHook.playMenuClick();
            syncSfx.run();
        });

        HBox audioRow = new HBox(10, bgmBtn, sfxBtn);
        audioRow.setAlignment(Pos.CENTER);

        // 3. Chế độ hiển thị: Toàn màn hình / Cửa sổ
        Button displayBtn = makeSmallPixelToggleBtn();
        displayBtn.setPrefWidth(260);
        Runnable syncDisplay = () -> {
            Stage st = (rootStack.getScene() != null && rootStack.getScene().getWindow() instanceof Stage)
                    ? (Stage) rootStack.getScene().getWindow() : null;
            boolean fs = (st != null && st.isFullScreen());
            displayBtn.setText("HIỂN THỊ: " + (fs ? "TOÀN MÀN HÌNH" : "CỬA SỔ"));
            styleToggleButton(displayBtn, fs);
        };
        syncDisplay.run();
        displayBtn.setOnAction(e -> {
            Stage st = (rootStack.getScene() != null && rootStack.getScene().getWindow() instanceof Stage)
                    ? (Stage) rootStack.getScene().getWindow() : null;
            if (st != null) {
                st.setFullScreen(!st.isFullScreen());
                SoundHook.playMenuClick();
                syncDisplay.run();
            }
        });

        Label keysInfo = new Label(
            "PHÍM TẮT MENU: [↑/↓] Chọn nút  •  [Enter/Space] Xác nhận  •  [ESC] Quay lại\n" +
            "TRONG GAME: [WASD] Di chuyển  •  [Space] Cuốc/Tưới/Câu  •  [E] Tương tác  •  [I] Kho"
        );
        keysInfo.setWrapText(true);
        keysInfo.setStyle("-fx-font-family: " + FONT_PIXEL + "; -fx-font-size: 11px; -fx-text-fill: #4A270F; -fx-line-spacing: 3px;");

        VBox parchment = new VBox(11, volTitle, volBarRow, audioRow, displayBtn, keysInfo);
        parchment.setAlignment(Pos.CENTER_LEFT);
        parchment.setPadding(new Insets(14, 16, 14, 16));
        parchment.setStyle(
            "-fx-background-color: #F4E1BA; -fx-border-color: #4A240D; -fx-border-width: 3px;" +
            "-fx-background-radius: 0; -fx-border-radius: 0;"
        );

        PixelWoodButton btnClose = new PixelWoodButton("ĐÓNG", 160, 44, false, this::closeModal);
        btnClose.setShowLeftArrowOnFocus(false);

        VBox inner = new VBox(14, header, parchment, btnClose);
        inner.setAlignment(Pos.CENTER);
        showModalNode(buildPixelWoodPanel(inner, 540, 386));
    }

    private StackPane buildPixelWoodPanel(VBox innerContent, double width, double height) {
        StackPane board = new StackPane();
        board.setPrefSize(width, height);
        board.setMaxSize(width, height);
        board.setStyle(
            "-fx-background-color: #7A421C;" +
            "-fx-border-color: #231107;" +
            "-fx-border-width: 4px;" +
            "-fx-background-radius: 0; -fx-border-radius: 0;"
        );

        // Viền gỗ sáng phía trong sắc nét (không bo tròn, không drop shadow mềm kiểu web)
        Pane frameDecor = new Pane();
        frameDecor.setMouseTransparent(true);
        Rectangle innerBorder = new Rectangle(4, 4, width - 16, height - 16);
        innerBorder.setFill(Color.TRANSPARENT);
        innerBorder.setStroke(Color.web("#A86632"));
        innerBorder.setStrokeWidth(2.0);
        frameDecor.getChildren().add(innerBorder);

        // 4 đinh tán vàng vuông ở 4 góc bảng
        double[][] rivetPos = {
            { 10, 10 }, { width - 26, 10 },
            { 10, height - 26 }, { width - 26, height - 26 }
        };
        for (double[] rp : rivetPos) {
            Rectangle r = new Rectangle(rp[0], rp[1], 8, 8);
            r.setFill(Color.web("#F5C443"));
            r.setStroke(Color.web("#2B1306"));
            r.setStrokeWidth(2.0);
            frameDecor.getChildren().add(r);
        }

        innerContent.setPadding(new Insets(18, 22, 18, 22));
        board.getChildren().addAll(frameDecor, innerContent);
        return board;
    }

    private Label makePixelTitleLabel(String text, int sizePx) {
        Label l = new Label(text);
        l.setStyle(
            "-fx-font-family: " + FONT_PIXEL + ";" +
            "-fx-font-size: " + sizePx + "px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #FFF4CC;"
        );
        return l;
    }

    private Button makeSmallPixelSquareBtn(String text, Runnable action) {
        Button b = new Button(text);
        b.setFocusTraversable(false);
        b.setPrefSize(34, 30);
        b.setStyle(
            "-fx-font-family: " + FONT_PIXEL + "; -fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #FFF5D6;" +
            "-fx-background-color: #844A20; -fx-border-color: #2A1306; -fx-border-width: 2.5px;" +
            "-fx-background-radius: 0; -fx-border-radius: 0; -fx-padding: 0; -fx-cursor: hand;"
        );
        b.setOnAction(e -> action.run());
        return b;
    }

    private Button makeSmallPixelToggleBtn() {
        Button b = new Button();
        b.setFocusTraversable(false);
        b.setPrefSize(222, 36);
        return b;
    }

    private void styleToggleButton(Button b, boolean active) {
        String bg = active ? "#8C5223" : "#4E3A2B";
        String border = active ? "#2A1306" : "#22160E";
        String txt = active ? "#FFF5D6" : "#C9B9A6";
        b.setStyle(
            "-fx-font-family: " + FONT_PIXEL + "; -fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: " + txt + ";" +
            "-fx-background-color: " + bg + "; -fx-border-color: " + border + "; -fx-border-width: 3px;" +
            "-fx-background-radius: 0; -fx-border-radius: 0; -fx-cursor: hand;"
        );
    }

    private void showModalNode(Node content) {
        modalOverlayLayer.getChildren().setAll(content);
        modalOverlayLayer.setMouseTransparent(false);
        modalOverlayLayer.setVisible(true);
        modalOverlayLayer.setOpacity(0.0);
        FadeTransition ft = new FadeTransition(Duration.millis(160), modalOverlayLayer);
        ft.setFromValue(0.0);
        ft.setToValue(1.0);
        ft.play();
    }

    private void closeModal() {
        modalOverlayLayer.setVisible(false);
        modalOverlayLayer.setMouseTransparent(true);
        modalOverlayLayer.setOpacity(0.0);
        Platform.runLater(rootStack::requestFocus);
    }

    // ==================== 7. CHUYỂN CẢNH VÀO GAME & CÁC CALLBACK GỐC ====================

    private void playGateFadeAndRun(Runnable onComplete) {
        if (transitionRunning) return;
        transitionRunning = true;
        SoundHook.stopMenuBgm();
        SoundHook.playWoodGateOpen();

        transitionCurtain.setVisible(true);
        transitionCurtain.setOpacity(0.0);
        transitionCurtain.toFront();

        FadeTransition fadeOut = new FadeTransition(Duration.millis(420), transitionCurtain);
        fadeOut.setFromValue(0.0);
        fadeOut.setToValue(1.0);
        fadeOut.setOnFinished(e -> {
            try {
                if (onComplete != null) onComplete.run();
            } catch (Throwable ex) {
                ex.printStackTrace();
            } finally {
                transitionRunning = false;
                transitionCurtain.setVisible(false);
                transitionCurtain.setOpacity(0.0);
            }
        });
        fadeOut.play();
    }

    @FXML
    private void onContinue() {
        if (launcher != null && !transitionRunning && (continueEnabled || SaveManager.exists())) {
            playGateFadeAndRun(() -> {
                try {
                    launcher.continueFarm();
                } catch (Throwable t) {
                    t.printStackTrace();
                }
            });
        }
    }

    @FXML
    private void onStartNew() {
        openCreateFarmModal();
    }

    @FXML
    private void onHelp() {
        if (router != null) {
            try {
                router.show(Screens.HELP);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @FXML
    private void onQuit() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Thoát Smart Farm");
        alert.setHeaderText("Bạn có chắc muốn thoát trò chơi không?");
        alert.setContentText("Mọi tiến độ chưa lưu sẽ không được giữ lại.");

        if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            SoundHook.stopMenuBgm();
            if (launcher != null) {
                launcher.quit();
            } else {
                Platform.exit();
                System.exit(0);
            }
        }
    }

    // ==================== 8. COMPONENT NÚT GỖ PIXEL ART ĐỒNG BỘ LOGO (4 ĐINH TÁN VÀNG) ====================

    /**
     * Nút gỗ pixel art thật (không bo tròn mềm, không drop-shadow mờ kiểu web):
     * - Viền ngoài tối sắc nét (#231107), cạnh gỗ sáng trên, bóng gỗ dưới, 4 đinh tán vàng vuông 4 góc.
     * - Đầy đủ trạng thái Normal / Hover-Focused (sáng màu + viền vàng nổi bật + mũi tên pixel trái) / Pressed (dịch xuống +2px) / Disabled.
     */
    private static final class PixelWoodButton extends HBox {
        private final StackPane plaque;
        private final Rectangle outerFrame;
        private final Rectangle woodBody;
        private final Rectangle topBevel;
        private final Rectangle botBevel;
        private final Rectangle innerHighlightBorder;
        private final Rectangle[] rivets = new Rectangle[4];
        private final Label shadowLabel;
        private final Label mainLabel;
        private final Polygon leftArrow;

        private final boolean accentPrimary;
        private final Runnable onClick;
        private Runnable onHoverCallback;
        private boolean enabledState = true;
        private boolean hovered = false;
        private boolean selected = false;
        private boolean pressed = false;
        private boolean showLeftArrowOnFocus = true;

        PixelWoodButton(String text, double width, double height, boolean accentPrimary, Runnable onClick) {
            this.accentPrimary = accentPrimary;
            this.onClick = onClick;

            setAlignment(Pos.CENTER);
            setSpacing(10);
            setMaxSize(USE_PREF_SIZE, USE_PREF_SIZE);

            // Mũi tên pixel sắc nét bên trái nút khi hover/focus
            leftArrow = new Polygon(0.0, 0.0, 12.0, 8.0, 0.0, 16.0);
            leftArrow.setFill(Color.web("#FFD85C"));
            leftArrow.setStroke(Color.web("#2B1306"));
            leftArrow.setStrokeWidth(2.0);
            leftArrow.setVisible(false);

            // Đệm cân xứng bên phải để nút luôn nằm đúng giữa trục dọc
            Pane rightSpacer = new Pane();
            rightSpacer.setPrefSize(14, 16);
            rightSpacer.setMinSize(14, 16);
            rightSpacer.setMaxSize(14, 16);

            plaque = new StackPane();
            plaque.setPrefSize(width, height);
            plaque.setMinSize(width, height);
            plaque.setMaxSize(width, height);

            Pane woodLayers = new Pane();
            woodLayers.setPrefSize(width, height);
            woodLayers.setMouseTransparent(true);

            // 1. Khung viền tối pixel 3px sắc nét
            outerFrame = new Rectangle(0, 0, width, height);
            outerFrame.setFill(Color.web("#231107"));

            // 2. Thân ván gỗ nâu ấm
            woodBody = new Rectangle(3, 3, width - 6, height - 6);

            // 3. Gờ gỗ sáng phía trên & gờ gỗ tối phía dưới tạo khối pixel 2D
            topBevel = new Rectangle(3, 3, width - 6, 4);
            botBevel = new Rectangle(3, height - 7, width - 6, 4);

            // 4. Viền sáng nhấn khi hover / focus
            innerHighlightBorder = new Rectangle(4, 4, width - 8, height - 8);
            innerHighlightBorder.setFill(Color.TRANSPARENT);
            innerHighlightBorder.setStrokeWidth(2.0);

            woodLayers.getChildren().addAll(outerFrame, woodBody, topBevel, botBevel, innerHighlightBorder);

            // 5. 4 đinh tán vàng vuông sắc cạnh ở 4 góc
            double rSize = 6.0;
            double pad = 8.0;
            double[][] rCoords = {
                { pad, pad },
                { width - pad - rSize, pad },
                { pad, height - pad - rSize },
                { width - pad - rSize, height - pad - rSize }
            };
            for (int i = 0; i < 4; i++) {
                Rectangle rv = new Rectangle(rCoords[i][0], rCoords[i][1], rSize, rSize);
                rv.setStroke(Color.web("#261106"));
                rv.setStrokeWidth(1.6);
                rivets[i] = rv;
                woodLayers.getChildren().add(rv);
            }

            // 6. Chữ pixel sắc nét với bóng chữ cứng 2px (không blur)
            int fontSize = (height >= 56) ? 20 : (height <= 42 ? 13 : 17);
            shadowLabel = new Label(text);
            shadowLabel.setMouseTransparent(true);
            shadowLabel.setTranslateX(0);
            shadowLabel.setTranslateY(2);
            shadowLabel.setStyle(
                "-fx-font-family: " + FONT_PIXEL + ";" +
                "-fx-font-size: " + fontSize + "px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #2A1205;"
            );

            mainLabel = new Label(text);
            mainLabel.setMouseTransparent(true);
            mainLabel.setStyle(
                "-fx-font-family: " + FONT_PIXEL + ";" +
                "-fx-font-size: " + fontSize + "px;" +
                "-fx-font-weight: bold;"
            );

            plaque.getChildren().addAll(woodLayers, shadowLabel, mainLabel);
            getChildren().addAll(leftArrow, plaque, rightSpacer);

            // Tương tác chuột
            plaque.setOnMouseEntered(e -> {
                if (!enabledState) return;
                hovered = true;
                if (onHoverCallback != null) {
                    onHoverCallback.run();
                } else {
                    SoundHook.playMenuHoverPop();
                }
                refreshVisuals();
            });
            plaque.setOnMouseExited(e -> {
                hovered = false;
                pressed = false;
                refreshVisuals();
            });
            plaque.setOnMousePressed(e -> {
                if (!enabledState) return;
                pressed = true;
                refreshVisuals();
            });
            plaque.setOnMouseReleased(e -> {
                if (!enabledState) return;
                boolean wasPressed = pressed;
                pressed = false;
                refreshVisuals();
                if (wasPressed && plaque.isHover()) {
                    SoundHook.playMenuClick();
                    if (this.onClick != null) this.onClick.run();
                }
            });

            refreshVisuals();
        }

        void setOnHoverCallback(Runnable cb) {
            this.onHoverCallback = cb;
        }

        void setShowLeftArrowOnFocus(boolean show) {
            this.showLeftArrowOnFocus = show;
            if (!show && getChildren().size() == 3) {
                getChildren().setAll(plaque);
            }
            refreshVisuals();
        }

        void setEnabledState(boolean enabled) {
            this.enabledState = enabled;
            if (!enabled) {
                hovered = false;
                pressed = false;
                selected = false;
            }
            refreshVisuals();
        }

        boolean isEnabledState() {
            return enabledState;
        }

        void setSelected(boolean selected) {
            this.selected = enabledState && selected;
            refreshVisuals();
        }

        void triggerPressFeedbackAndRun() {
            if (!enabledState) return;
            pressed = true;
            refreshVisuals();
            SoundHook.playMenuClick();
            javafx.animation.PauseTransition pt = new javafx.animation.PauseTransition(Duration.millis(85));
            pt.setOnFinished(ev -> {
                pressed = false;
                refreshVisuals();
                if (onClick != null) onClick.run();
            });
            pt.play();
        }

        private void refreshVisuals() {
            boolean active = enabledState && (hovered || selected);
            plaque.setCursor(enabledState ? Cursor.HAND : Cursor.DEFAULT);
            plaque.setTranslateY(pressed ? 2.0 : 0.0);

            if (!enabledState) {
                setOpacity(0.52);
                woodBody.setFill(Color.web("#5B4739"));
                topBevel.setFill(Color.web("#6F5A4A"));
                botBevel.setFill(Color.web("#3E2F25"));
                innerHighlightBorder.setStroke(Color.TRANSPARENT);
                for (Rectangle rv : rivets) rv.setFill(Color.web("#9A8B74"));
                mainLabel.setTextFill(Color.web("#BEB2A2"));
                leftArrow.setVisible(false);
                return;
            }

            setOpacity(1.0);
            if (pressed) {
                woodBody.setFill(Color.web(accentPrimary ? "#8D4C1A" : "#703B17"));
                topBevel.setFill(Color.web("#4F260D"));
                botBevel.setFill(Color.web("#A86631"));
                innerHighlightBorder.setStroke(Color.web("#F5C443"));
            } else if (active) {
                woodBody.setFill(Color.web(accentPrimary ? "#B86624" : "#9E5C2A"));
                topBevel.setFill(Color.web(accentPrimary ? "#DF9342" : "#C98549"));
                botBevel.setFill(Color.web("#693514"));
                innerHighlightBorder.setStroke(Color.web("#FFE066"));
            } else {
                woodBody.setFill(Color.web(accentPrimary ? "#9C541E" : "#844A20"));
                topBevel.setFill(Color.web(accentPrimary ? "#C47A36" : "#AD6D38"));
                botBevel.setFill(Color.web("#562B10"));
                innerHighlightBorder.setStroke(Color.TRANSPARENT);
            }

            for (Rectangle rv : rivets) {
                rv.setFill(active ? Color.web("#FFE066") : Color.web("#E6B335"));
            }
            mainLabel.setTextFill(active ? Color.web("#FFFFFF") : Color.web("#FFF3D1"));
            leftArrow.setVisible(showLeftArrowOnFocus && active);
        }
    }
}
