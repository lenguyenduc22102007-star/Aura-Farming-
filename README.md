# Aura Farming (Smart Farm / One Piece Farm)

Game mô phỏng nông trại & sinh tồn 2D pixel-art bằng **Java** và **JavaFX** cho đồ án Lập trình hướng đối tượng. Người chơi cải tạo đất, trồng trọt và chăm cây ăn quả, chăn nuôi, câu cá trên sông, khai khoáng hầm mỏ, nấu ăn, vận hành nhà máy chế biến, giao lưu với các NPC và tham gia lễ hội qua nhiều ngày.

<p align="center">
  <img src="docs/media/main_menu.png" alt="Màn hình chính Smart Farm" width="820" />
</p>

## Hình ảnh & Demo trong game

| Nông trại & Trồng trọt (`FarmZone`) | Mini-game Casino — Aviator (Crash) |
| :---: | :---: |
| ![Gameplay nông trại](docs/media/gameplay.gif) | ![Casino Aviator](docs/media/aviator.gif) |

<p align="center">
  <img src="docs/media/gamebook.png" alt="Sổ Quản Lý Nông Trại 5 Tab" width="760" />
  <br />
  <em>Sổ Quản Lý Nông Trại 5 Tab (Kho Đồ • Cửa Hàng • Nhiệm Vụ • Sổ Cá • Cài Đặt)</em>
</p>

---

## Hướng dẫn chạy game

Môi trường chuẩn của dự án dùng **JDK 26 x64** (biên dịch `--release 21`) và **JavaFX 27** đi kèm sẵn tại `lib/javafx`. Bạn có thể chạy game theo một trong các cách sau:

### Cách 1: Chạy nhanh bằng `run.bat` (Windows — Khuyên dùng)
Đặt biến môi trường `JAVA_HOME` trỏ tới thư mục JDK 26 trên máy rồi chạy script:

```powershell
$env:JAVA_HOME = 'D:\Downloads\oracleJdk-26'
.\run.bat
```

Script sẽ tự động kiểm tra JDK, biên dịch mã nguồn vào `out/local`, đồng bộ tài nguyên trong `view/` và khởi chạy `Main`. (Nếu đã đặt sẵn `JAVA_HOME` hoặc `PATH` hệ thống là JDK 26, chỉ cần nhấp đúp `run.bat`).

### Cách 2: Chạy trực tiếp trong VS Code
1. Mở thư mục dự án trong VS Code (đã có sẵn cấu hình `.vscode/launch.json` và `.vscode/settings.json`).
2. Đảm bảo Java Runtime của VS Code đang trỏ tới **JDK 26**.
3. Mở panel **Run and Debug** (`Ctrl + Shift + D`), chọn cấu hình **`Run JavaFX Project`** rồi nhấn **`F5`** (hoặc chạy trực tiếp `Main.java`).

### Cách 3: Biên dịch và chạy thủ công bằng dòng lệnh
```powershell
javac --release 21 --module-path lib\javafx\lib --add-modules javafx.controls,javafx.fxml -encoding UTF-8 -d out\local Main.java Launcher.java (Get-ChildItem controller,model,view,utils,exception -Recurse -Filter *.java).FullName
robocopy view out\local\view /E /XF *.java
java --module-path lib\javafx\lib --add-modules javafx.controls,javafx.fxml --enable-native-access=javafx.graphics -cp out\local Main
```

### Cách 4: Đóng gói và chạy file `.exe` độc lập (`build_exe.bat`)
```powershell
$env:JAVA_HOME = 'D:\Downloads\oracleJdk-26'
.\build_exe.bat
```
Script dùng `jpackage` (với entry point `Launcher` và `game_icon.ico`) để xuất ứng dụng độc lập tại `release\OnePieceFarm\OnePieceFarm.exe`. Sau khi build xong, bạn có thể nhấp đúp trực tiếp file `.exe` để chơi.

---

## Tính năng chính

- **Trồng trọt & Vườn Cây Ăn Quả (`FarmZone` & `Orchard`)**:
  - 5 loại cây trồng ngắn ngày: **Cà chua, Hướng dương, Khoai tây, Ngô, Lúa nước** (4 giai đoạn sinh trưởng), chịu tác động của độ ẩm, dinh dưỡng, ánh nắng, sâu bệnh (`Beetle`) và 3 kiểu thời tiết (`SUNNY`, `RAINY`, `DROUGHT`).
  - Cây cuốc (`Hoe`) chỉ tương tác trên ô đất trồng (`TerrainType.DIRT`) trong vùng `FarmZone` (hoặc khu vườn cây ăn quả khi đã mở khóa).
  - **Vườn Cây Ăn Quả (`Orchard`)**: mở khóa với giá `$3.000`, trồng cây lâu năm (**Cam, Táo, Dừa**) cho thu hoạch tối đa 3 đợt (`10 → 8 → 5` quả) trước khi cần trồng lại.
  - **Vòi Tưới Tự Động (`AutoSprinkler`)**: chế tạo từ `2 Quặng Sắt + 1 Quặng Vàng` tại đe rèn (`mine_anvil`) hoặc Sổ Quản Lý, đặt bằng phím `V` để tự tưới 8 ô xung quanh mỗi sáng.
- **Chăn nuôi 3 chuồng (`AnimalZone`)**:
  - Nuôi **Gà, Bò, Lợn** từ con non (trưởng thành sau `5` ngày khi được cho ăn), bổ sung thức ăn qua máng ăn (`FeedTrough`) hoặc túi thức ăn, thu hoạch **Trứng, Sữa tươi, Nấm Truffle** hoặc bán thú trưởng thành.
- **Sinh tồn & Nấu ăn kiểu Minecraft**:
  - Quản lý chỉ số **Đói (`hunger`)** và **Khát (`thirst`)**; uống nước tại bờ sông (`R`), ăn nhanh món đã nấu (`Q`), tắm nắng/nghỉ ngơi tại hồ bơi hoặc ngủ tại nhà để qua ngày.
  - Chặt cây bằng Rìu (`Axe`) hoặc nhặt **Củi khô, Nấm dại, Thảo mộc** quanh khu trại; ngồi cạnh bếp lửa (`C` ngồi / `U` đứng dậy) rồi bấm `E` để nấu 5 công thức trên lưới ghép `3x3` (`CookingRecipeManager`).
- **Sông, Thuyền & Câu cá (`view/river`)**:
  - Lên/xuống thuyền (`E`), chèo thuyền trên sông (`A`/`D`), câu cá 3 pha (*Nhấp mồi giả → Cắn thật `!` → Kéo cá*) với 8 loài trong `FishSpecies` (`Cá Rô`, `Cá Chép`, `Cá Chép Vàng`, `Lươn Mưa`, `Cá Trê Điện`, `Cá Đèn Lồng`, `Cổ Vật Đáy Sông`, `Cá Vương Miện`) và lưu kỷ lục chiều dài trong `FishingJournal`.
- **Khu Khai Khoáng & Hầm Mỏ (`view/mine`)**:
  - Vào cửa hầm mỏ (`E`) hoặc đập đá mỏ bằng Cuốc (`Hoe`) để thu **Quặng Đồng, Quặng Sắt, Quặng Vàng, Đá Quý**.
- **Nhà Máy Chế Biến & Thị Trường Sốt Giá (`model/factory`)**:
  - 3 dây chuyền sản xuất chạy ngầm theo thời gian thực (`Nước Ép Cà Chua`, `Snack Khoai Tây`, `Bỏng Ngô Bơ`, `Phô Mai Đóng Hộp`, `Gạo Trắng Đóng Bao`, `Dầu Hướng Dương`).
  - **Hot Market**: mỗi ngày mới tăng giá bán `+50%` cho 1 nông sản/thành phẩm và 1 loài cá.
- **Sòng Bạc Mini-Game (`CasinoOverlay` & `AviatorView`)**:
  - 4 trò chơi giải trí: **Blackjack 21**, **High-Low**, **Slot Machine 3 cuộn** (Jackpot x15) và **Aviator (Crash)** dùng thuật toán `HMAC-SHA256` (RTP 97%).
- **6 NPC, Chuỗi 1000 Nhiệm Vụ & Lễ Hội 7 Ngày**:
  - 6 NPC (**Nami, Hancock, Zoro, Sanji, Chopper, Usopp**) với độ thân mật `0..5` tim, tặng quà (`G`) và mở khóa đặc quyền khi đạt `>= 3` tim.
  - Chuỗi 1000 nhiệm vụ tự động (`QuestManager`) và Lễ hội định kỳ mỗi 7 ngày (`FestivalManager`: ngày 7, 21... *Giải Thi Câu Cá*; ngày 14, 28... *Đêm Pháo Hoa Tại Bể Bơi*).
- **Sổ Quản Lý 5 Tab (`GameBookOverlay`) & Hệ thống Lưu Game**:
  - Phím `TAB` mở Sổ Quản Lý gồm 5 tab: *Kho Đồ, Cửa Hàng, Nhiệm Vụ, Sổ Cá, Cài Đặt & Phím Tắt*.
  - Chu kỳ ngày dài `600_000 ms` (24 giờ trong game, bắt đầu từ `06:00`). Tiến trình tự động lưu và được nạp lại qua nút Continue tại `%USERPROFILE%\OnePieceFarm\save.json` (định dạng Java Properties, hỗ trợ import bản lưu cũ).

---

## Điều khiển & Phím tắt

| Phím | Chức năng |
| :--- | :--- |
| `W / A / S / D` hoặc `▲ ▼ ◄ ►` | Di chuyển nhân vật / Chèo thuyền trái-phải trên sông |
| `1` – `7` | Chọn nhanh công cụ: Hạt giống (`1`), Cuốc (`2`), Rìu (`3`), Bình tưới (`4`), Tay (`5`), Phân bón (`6`), Túi thức ăn (`7`) |
| `SPACE` / `J` hoặc Click chuột | Cuốc đất, chặt cây, đập đá, gieo hạt, tưới cây, thu hoạch, quăng cần & kéo cá |
| `E` | Tương tác gần nhất (Ngủ, Mở bàn nấu ăn khi đã ngồi, Nhặt củi/nấm, Lên/xuống thuyền, Hồ bơi, Casino, Nhà máy, Hầm mỏ, Đe rèn, Mở khóa Vườn cây ăn quả, Nói chuyện NPC) |
| `C` / `U` | Ngồi xuống bếp lửa (`C`) / Đứng dậy khỏi bếp lửa (`U`) |
| `Q` / `R` | Ăn nhanh món đã nấu (`Q`) / Uống nước bên bờ sông (`R`) |
| `G` | Tặng quà cho NPC đứng gần / Mở nhanh Sổ Cá |
| `V` | Đặt Vòi Tưới Tự Động (`AutoSprinkler`) tại vị trí đang đứng |
| `TAB` | Mở / Đóng Sổ Quản Lý 5 Tab (bấm `1`–`5` để chuyển tab khi đang mở sổ) |
| `I` | Mở màn hình Kho Đồ |
| `ESC` | Mở Menu Tạm Dừng (Tiếp tục, Lưu Game, Cài Đặt, Về Menu Chính) |
| `N` / `F` / `P` / `T` | Phím demo hỗ trợ test nhanh: Qua ngày (`N`), Tua nhanh cây & thú (`F`, đồng thời là phím kéo cá trên thuyền), Thả sâu (`P`), Cuốc toàn bản đồ (`T`) |

---

## Cấu trúc mã nguồn

```text
├── Main.java / Launcher.java        # Điểm khởi chạy JavaFX & wrapper đóng gói jpackage
├── controller/
│   ├── actionmanager/               # Chiến lược công cụ (ToolStrategy: Hoe, Axe, WateringCan, SeedBag, Hand, FertilizerBag, FeedBag)
│   ├── democontroller/              # Hỗ trợ phím demo/test nhanh
│   ├── environmentcontroller/       # Sinh thời tiết & sâu bệnh theo ngày
│   ├── farmcontroller/              # Cập nhật sinh trưởng cây trồng theo ngày
│   ├── lifecyclemanager/            # GameManager, DayObserver, GameOverController, SaveManager, FarmSaveFiles
│   └── shopmanager/                 # ShopController & danh mục vật phẩm
├── model/
│   ├── cooking/                     # Công thức nấu ăn 3x3 (CookingRecipeManager)
│   ├── crop/                        # Cây ngắn ngày & cây ăn quả lâu năm (PerennialFruitTree)
│   ├── factory/                     # 3 dây chuyền nhà máy & Hot Market (FactoryManager, MarketManager)
│   ├── festival/                    # Lễ hội định kỳ mỗi 7 ngày (FestivalManager)
│   ├── game_item/                   # Hạt giống, phân bón, cá, khoáng sản, món ăn, thành phẩm, vật nuôi
│   ├── livestock/                   # Vòng đời vật nuôi (FarmAnimal)
│   ├── player_inventory/            # Player (tiền, Đói/Khát, hành trang) & Inventory
│   ├── quest/                       # Chuỗi 1000 nhiệm vụ (Quest, QuestManager)
│   ├── soil/                        # Bản đồ FarmMap, Cell, CellState, TerrainType, Pest
│   ├── weather/                     # Thời tiết Sunny, Rainy, Drought
│   └── FishingJournal.java          # Lưu số lượng & kỷ lục chiều dài cá đã câu
├── view/
│   ├── assets/                      # Sprite, tile, Tiled map (level1.tmx), Assets.java
│   ├── css/ & fxml/                 # Giao diện FXML & stylesheet
│   ├── fx/                          # Particle, dropped items, hiệu ứng âm thanh (SoundHook)
│   ├── mine/                        # Khu khai khoáng mini & AutoSprinkler (MineManager)
│   ├── npc/                         # 6 NPC di chuyển, tặng quà & đặc quyền (NpcManager)
│   ├── river/                       # Dòng chảy, bóng cá, thuyền & minigame câu cá
│   ├── screen_controller/           # Controller màn hình (InGameController, MainMenuController, ...)
│   ├── screen_util/                 # SceneRouter, TiledMap loader, NpcDialog
│   └── ui/                          # GameBookOverlay, CasinoOverlay, AviatorView, FactoryView, CookingCraftView, ...
├── utils/Constant.java              # Hằng số cân bằng mô phỏng
├── exception/                       # SmartFarmException, InvalidActionException
└── test/                            # Bộ unit test, save/load test & màn hình chạy thử (GameTest, FxFarm)
```

---

## Kiểm thử

```powershell
.\run_tests.bat
```

Lệnh trên gọi `run.bat --test` để build và chạy lần lượt 17 bộ test tự động (`DemoControllerTest`, `EnvironmentControllerTest`, `FarmControllerTest`, `GameManagerTest`, `GameOverControllerTest`, `PlayerControllerTest`, `ShopControllerTest`, `ToolStrategyTest`, `FarmAnimalTest`, `SaveRoundTripTest`, `FishingJournalSaveTest`, `FishingJournalTest`, `ContinueFarmTest`, `FarmSessionLifecycleTest`, `IndoorClockTest`, `BridgeBoatTest`, `RetiredFarmTest`). Các test JavaFX cần chạy trong phiên Windows có giao diện và dùng thư mục tạm riêng. `GameTest` và `FxFarm` là các màn hình chạy thử tương tác, tách riêng khỏi bộ test tự động.

---

## Kiến trúc công cụ & Vòng đời ngày

```mermaid
classDiagram
    PlayerController --> ToolStrategy : chọn công cụ
    ToolStrategy <|.. Hoe
    ToolStrategy <|.. Axe
    ToolStrategy <|.. WateringCan
    ToolStrategy <|.. SeedBag
    ToolStrategy <|.. Hand
    ToolStrategy <|.. FertilizerBag
    ToolStrategy <|.. FeedBag
    ToolStrategy ..> Cell : executeOnTarget
    Cell --> "0..1" Crop : cây đang trồng
    Crop <|-- WaterRice
    Crop <|-- PerennialFruitTree
    GameManager --> "*" DayObserver : dayEnded
    DayObserver <|.. FarmController
    DayObserver <|.. EnvironmentController
    DayObserver <|.. GameOverController
```

Khi người chơi sử dụng công cụ lên ô đất, `PlayerController` gọi `executeOnTarget(cell)` trên `ToolStrategy` hiện tại. Khi kết thúc ngày (`GameManager.advanceDay()`), các `DayObserver` cập nhật sinh trưởng cây trồng (bao gồm chu kỳ ra quả nhiều đợt của `PerennialFruitTree`), sinh thời tiết/sâu bệnh mới và kiểm tra điều kiện kết thúc game (`BankruptcyCondition`).
