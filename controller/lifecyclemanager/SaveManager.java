package controller.lifecyclemanager;

import controller.shopmanager.ItemManager;
import controller.shopmanager.ShopController;
import model.crop.Corn;
import model.crop.Crop;
import model.crop.GrowthState;
import model.crop.Potato;
import model.crop.Sunflower;
import model.crop.Tomato;
import model.crop.WaterRice;
import model.game_item.HarvestedCropItem;
import model.game_item.Item;
import model.player_inventory.Player;
import model.soil.Beetle;
import model.soil.Cell;
import model.soil.CellState;
import model.soil.FarmMap;
import model.weather.Weather;
import model.weather.WeatherType;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Persists a running game to disk so it can be resumed with "Continue" even
 * after the application was closed. Model state is handled here; view-only
 * state (player position, animals...) is added to the same Properties by the
 * view layer.
 */
public final class SaveManager {

    private static final String VERSION = "1";
    private static final AtomicLong SAVE_SEQ = new AtomicLong(0L);
    private static final ExecutorService SAVE_EXECUTOR = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "SmartFarm-SaveIO");
        t.setDaemon(true);
        return t;
    });

    private SaveManager() {}

    private static Path currentFile() {
        return Paths.get(System.getProperty("user.home"), "OnePieceFarm", "save.json");
    }

    private static Path legacyMarker(Path target) {
        return target.resolveSibling("legacy-import-complete");
    }

    private static void finishLegacyImport(Path target) throws IOException {
        Files.createDirectories(target.getParent());
        Files.write(legacyMarker(target), new byte[0], StandardOpenOption.CREATE, StandardOpenOption.WRITE);
    }

    private static synchronized Path fileForRead() {
        Path target = currentFile();
        migrateLegacySaveIfNeeded(target);
        return target;
    }

    /**
     * Nếu chưa có file save trong %USERPROFILE%/OnePieceFarm/save.json nhưng tồn tại file save cũ
     * ở thư mục gốc project hoặc thư mục ~/.smartfarm cũ, tự động copy sang để giữ nguyên tiến độ chơi.
     */
    private static void migrateLegacySaveIfNeeded(Path target) {
        if (Files.exists(target) || Files.exists(legacyMarker(target))) return;
        Path[] legacyCandidates = new Path[] {
            Paths.get(System.getProperty("user.dir"), "save.json"),
            Paths.get(System.getProperty("user.dir"), "savegame.properties"),
            Paths.get(System.getProperty("user.home"), ".smartfarm", "savegame.properties")
        };
        for (Path legacy : legacyCandidates) {
            if (Files.isRegularFile(legacy)) {
                try {
                    Files.createDirectories(target.getParent());
                    Files.copy(legacy, target, StandardCopyOption.REPLACE_EXISTING);
                    finishLegacyImport(target);
                    System.out.println("[SaveManager] Migrated legacy save from " + legacy + " -> " + target);
                    return;
                } catch (IOException e) {
                    System.err.println("[SaveManager] Could not migrate legacy save: " + e);
                }
            }
        }
    }

    public static boolean exists() {
        return Files.isRegularFile(fileForRead());
    }

    public static synchronized void delete() {
        // Queued snapshots from this farm must be stale before the file is removed.
        SAVE_SEQ.incrementAndGet();
        Path target = currentFile();
        try {
            finishLegacyImport(target);
            Files.deleteIfExists(target);
        } catch (IOException failure) {
            System.err.println("Could not retire farm save at " + target + ": " + failure);
        }
    }

    // ---------------------------------------------------------------- write
    /** Collect the model state into p. */
    public static void captureModel(Properties p, GameManager gm, Player player, FarmMap map) {
        captureModel(p, gm, player, map, null);
    }

    /** Collect the model state (including custom farm name) into p. */
    public static void captureModel(Properties p, GameManager gm, Player player, FarmMap map, String farmName) {
        p.setProperty("version", VERSION);
        if (farmName != null && !farmName.trim().isEmpty()) {
            p.setProperty("farm.name", farmName.trim());
        }
        p.setProperty("day", Integer.toString(gm.getCurrentDay()));
        p.setProperty("weather", gm.getCurrentWeather().getType().name());
        p.setProperty("money", Integer.toString(player.getMoney()));
        p.setProperty("player.hunger", Double.toString(player.getHunger()));
        p.setProperty("player.thirst", Double.toString(player.getThirst()));
        if (player.getQuestManager() != null) {
            p.setProperty("quest.currentQuestIndex", Integer.toString(player.getQuestManager().getCurrentQuestIndex()));
            p.setProperty("quest.currentQuestProgress", Integer.toString(player.getQuestManager().getCurrentQuestProgress()));
        }
        p.setProperty("map.width", Integer.toString(map.getWidth()));
        p.setProperty("map.height", Integer.toString(map.getHeight()));

        int i = 0;
        for (Map.Entry<Item, Integer> e : player.getInventory().getItems().entrySet()) {
            p.setProperty("inv." + i++, e.getKey().getName() + "|" + e.getValue() + "|" + e.getKey().getPrice());
        }
        p.setProperty("inv.count", Integer.toString(i));

        for (int r = 0; r < map.getHeight(); r++) {
            for (int c = 0; c < map.getWidth(); c++) {
                Cell cell = map.getCell(r, c);
                StringBuilder sb = new StringBuilder();
                sb.append(cell.getCellState().name()).append(',')
                  .append(cell.getNutrientLevel()).append(',')
                  .append(cell.getMoistureLevel()).append(',')
                  .append(cell.getSunlightLevel()).append(',')
                  .append(cell.getPest() != null ? 1 : 0).append(',');
                Crop crop = cell.getCrop();
                if (crop == null) {
                    sb.append("-");
                } else {
                    sb.append(crop.getName()).append(',')
                      .append(crop.getCurrentStress()).append(',')
                      .append(crop.getCurrentGrowthProgress()).append(',')
                      .append(crop.getCurrentState().name()).append(',')
                      .append(crop.getDaysAtHarvest());
                }
                p.setProperty("cell." + r + "." + c, sb.toString());
            }
        }
    }

    public static void write(Properties p) {
        if (p == null) return;
        long seq = SAVE_SEQ.incrementAndGet();
        writeInternal(p, seq);
    }

    private static synchronized void writeInternal(Properties p, long seq) {
        // Nếu đã có bản lưu mới hơn được tạo sau snapshot này, bỏ qua bản cũ để không bao giờ ghi đè lùi dữ liệu
        if (seq < SAVE_SEQ.get()) return;
        Path target = currentFile();
        Path tmp = target.resolveSibling("savegame.tmp");
        try {
            Files.createDirectories(target.getParent());
            try (OutputStream out = Files.newOutputStream(tmp)) {
                p.store(out, "Smart Farm save");
            }
            Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            System.err.println("Could not save game: " + e);
        }
    }

    /** Ghi file save trên luồng nền riêng để không bao giờ gây khựng khung hình khi đang chơi. */
    public static void writeAsync(Properties p) {
        if (p == null) return;
        long seq = SAVE_SEQ.incrementAndGet();
        SAVE_EXECUTOR.submit(() -> writeInternal(p, seq));
    }

    // ----------------------------------------------------------------- read
    public record LoadedFarm(Properties state, String name, int day, int money) {}

    /** Return null only when the save file is missing. */
    public static LoadedFarm loadFarm() throws IOException {
        Properties data = new Properties();
        try (InputStream in = Files.newInputStream(fileForRead())) {
            data.load(in);
        } catch (java.nio.file.NoSuchFileException missing) {
            return null;
        } catch (IllegalArgumentException malformed) {
            throw new IOException("Tệp lưu có dữ liệu không hợp lệ.", malformed);
        }
        if (!VERSION.equals(data.getProperty("version"))) {
            throw new IOException("Phiên bản tệp lưu không được hỗ trợ.");
        }
        try {
            int day = Integer.parseInt(data.getProperty("day", "1"));
            int money = Integer.parseInt(data.getProperty("money", Integer.toString(utils.Constant.START_MONEY)));
            return new LoadedFarm(data, readFarmName(data), day, money);
        } catch (NumberFormatException malformed) {
            throw new IOException("Ngày hoặc số tiền trong tệp lưu không hợp lệ.", malformed);
        }
    }

    public static Properties read() {
        try {
            LoadedFarm farm = loadFarm();
            return farm == null ? null : farm.state();
        } catch (IOException unreadable) {
            return null;
        }
    }

    public static String readFarmName(Properties p) {
        if (p == null) return "Nông Trại Vui Vẻ";
        String n = p.getProperty("farm.name", "").trim();
        return n.isEmpty() ? "Nông Trại Vui Vẻ" : n;
    }

    /** Apply the model part of a save onto freshly-built session objects. */
    public static void applyModel(Properties p, GameManager gm, Player player, FarmMap map, ShopController shop) {
        gm.setCurrentDay(Integer.parseInt(p.getProperty("day", "1")));
        gm.setCurrentWeather(Weather.of(WeatherType.valueOf(p.getProperty("weather", "SUNNY"))));

        int money = Integer.parseInt(p.getProperty("money", "0"));
        if (money > player.getMoney()) player.addMoney(money - player.getMoney());
        else if (money < player.getMoney()) player.deductMoney(player.getMoney() - money);
        player.setHunger(Double.parseDouble(p.getProperty("player.hunger", "100.0")));
        player.setThirst(Double.parseDouble(p.getProperty("player.thirst", "100.0")));
        if (player.getQuestManager() != null) {
            int qIdx = Integer.parseInt(p.getProperty("quest.currentQuestIndex", "1"));
            int qProg = Integer.parseInt(p.getProperty("quest.currentQuestProgress", "0"));
            player.getQuestManager().restoreState(qIdx, qProg);
        }

        int invCount = Integer.parseInt(p.getProperty("inv.count", "0"));
        for (int i = 0; i < invCount; i++) {
            String[] f = p.getProperty("inv." + i).split("\\|");
            Item item = createItem(f[0], Integer.parseInt(f[2]), shop);
            if (item != null) player.getInventory().addItem(item, Integer.parseInt(f[1]));
        }

        for (int r = 0; r < map.getHeight(); r++) {
            for (int c = 0; c < map.getWidth(); c++) {
                String raw = p.getProperty("cell." + r + "." + c);
                if (raw == null) continue;
                String[] f = raw.split(",");
                Cell cell = map.getCell(r, c);
                cell.setLevels(Integer.parseInt(f[1]), Integer.parseInt(f[2]), Integer.parseInt(f[3]));
                // Bảo vệ lối đi cỏ xanh giữa các luống 2x2: chỉ khôi phục trạng thái TILLED & cây trồng trên đúng ô đất DIRT
                if (cell.getTerrain() != model.soil.TerrainType.DIRT) {
                    cell.changeState(CellState.UNTILLED);
                    continue;
                }
                cell.changeState(CellState.valueOf(f[0]));
                if (f[4].equals("1")) cell.spawnPest(new Beetle());
                if (!f[5].equals("-")) {
                    Crop crop = createCrop(f[5]);
                    if (crop != null) {
                        crop.restore(Integer.parseInt(f[6]), Integer.parseInt(f[7]),
                                GrowthState.valueOf(f[8]), Integer.parseInt(f[9]));
                        // plantCrop requires a tilled cell; force the saved state around it
                        CellState saved = cell.getCellState();
                        cell.changeState(CellState.TILLED);
                        cell.plantCrop(crop);
                        cell.changeState(saved);
                    }
                }
            }
        }
    }

    private static Item createItem(String name, int price, ShopController shop) {
        if (name.endsWith(" (Crop)")) {
            return new HarvestedCropItem(name.substring(0, name.length() - " (Crop)".length()), price);
        }
        if (model.game_item.FishItem.DEFAULT_NAME.equalsIgnoreCase(name)
                || model.game_item.FishSpecies.findByDisplayName(name) != null) {
            return new model.game_item.FishItem(name, price);
        }
        if ("Fresh Egg".equalsIgnoreCase(name) || "Fresh Milk".equalsIgnoreCase(name) || "Farm Truffle".equalsIgnoreCase(name)) {
            return new model.game_item.AnimalProductItem(name, price);
        }
        model.game_item.CookedFoodItem cooked = model.game_item.CookedFoodItem.findByName(name);
        if (cooked != null) {
            return cooked;
        }
        model.game_item.ForageItem forage = model.game_item.ForageItem.findByName(name);
        if (forage != null) {
            return forage;
        }
        model.game_item.FactoryProductItem facProd = model.game_item.FactoryProductItem.findByName(name);
        if (facProd != null) {
            return facProd;
        }
        model.game_item.OreItem ore = model.game_item.OreItem.findByName(name);
        if (ore != null) {
            return ore;
        }
        if (model.game_item.AutoSprinklerItem.ITEM_NAME.equalsIgnoreCase(name)) {
            return new model.game_item.AutoSprinklerItem();
        }
        for (ItemManager entry : shop.getCatalog()) {
            Item proto = entry.create();
            if (proto != null && proto.getName().equals(name)) return proto;
        }
        return null;
    }

    /** Lưu trạng thái các cây gỗ đã chặt (hoặc bị chặt dở) và số ngày mọc lại vào Properties. */
    public static void saveTreeStates(Properties p, Map<String, int[]> treeStates) {
        if (p == null || treeStates == null) return;
        int idx = 0;
        for (Map.Entry<String, int[]> e : treeStates.entrySet()) {
            int[] st = e.getValue();
            if (st == null || st.length < 3) continue;
            // Format: key|hp|regrowDays|chopped(1/0)
            p.setProperty("tree." + (idx++), e.getKey() + "|" + st[0] + "|" + st[1] + "|" + st[2]);
        }
        p.setProperty("tree.count", Integer.toString(idx));
    }

    /** Đọc lại trạng thái cây đã chặt & số ngày mọc lại từ Properties (key -> [hp, regrowDays, chopped]). */
    public static Map<String, int[]> loadTreeStates(Properties p) {
        Map<String, int[]> out = new java.util.LinkedHashMap<>();
        if (p == null) return out;
        int count = Integer.parseInt(p.getProperty("tree.count", "0"));
        for (int i = 0; i < count; i++) {
            String raw = p.getProperty("tree." + i);
            if (raw == null || raw.isEmpty()) continue;
            String[] parts = raw.split("\\|");
            if (parts.length >= 4) {
                try {
                    out.put(parts[0], new int[] {
                        Integer.parseInt(parts[1]),
                        Integer.parseInt(parts[2]),
                        Integer.parseInt(parts[3])
                    });
                } catch (NumberFormatException ignored) {}
            }
        }
        return out;
    }

    private static Crop createCrop(String name) {
        switch (name) {
            case "Corn":      return new Corn();
            case "Potato":    return new Potato();
            case "Sunflower": return new Sunflower();
            case "Tomato":     return new Tomato();
            case "Water Rice": return new WaterRice();
            case "Orange":     return new model.crop.OrangeTree();
            case "Apple":      return new model.crop.AppleTree();
            case "Coconut":    return new model.crop.CoconutTree();
            default:           return null;
        }
    }
}
