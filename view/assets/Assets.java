package view.assets;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import model.crop.Crop;
import model.crop.GrowthState;
import model.game_item.Item;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class Assets {
    // TOOL ICONS
    public static Image HOE_ICON;
    public static Image WATER_ICON;
    public static Image WATER_HOTBAR_ICON; // chỉ dùng cho ô bình tưới trên thanh công cụ
    public static Image SEED_ICON;
    public static Image HAND_ICON;
    public static Image FERTILIZER_ICON;
    public static Image BAG_ICON;

    // WEATHER ICONS
    public static Image SUN_ICON;
    public static Image RAIN_ICON;
    public static Image DRY_ICON;

    // PEST
    public static Image BEETLE_ICON;

    // CROP STATE
    public static Image SEED_STATE;
    public static Image SEEDLING_STATE;
    public static Image MATURE_STATE;
    public static Image DEAD_STATE;
    public static Image ROTTEN_STATE;

    // 4-STAGE PIXEL CROP SPRITES (48x48, smooth = false: 0=Mầm, 1=Cây con, 2=Cây lớn/Nụ, 3=Chín 100%)
    public static Image[] TOMATO_STAGES;
    public static Image[] SUNFLOWER_STAGES;
    public static Image[] POTATO_STAGES;
    public static Image[] CORN_STAGES;
    public static Image[] RICE_STAGES;
    public static Image[] ORANGE_STAGES;
    public static Image[] APPLE_STAGES;
    public static Image[] COCONUT_STAGES;
    public static Image[] APPLE_TREE_STAGES = new Image[4];
    public static Image[] ORANGE_TREE_STAGES = new Image[4];
    public static Image[] COCONUT_TREE_STAGES = new Image[4];

    // SHOP ITEM ICONS
    private static final Map<String, Image> SHOP_ICONS = new HashMap<>();

    // OBJECTS (BẢN ĐỒ VÀ CÔNG TRÌNH)
    public static Image GRASS_TILE;
    public static Image PATH_TILE;
    public static Image TILE_GRASS_BASE;
    public static Image TILE_GRASS_DETAIL;
    public static Image TILE_STONE_PATH;
    public static Image TILE_ROAD_EARTH;
    private static Image[][] TILE_GRASS_BASE_QUAD;
    private static Image[][] TILE_GRASS_DETAIL_QUAD;
    private static Image[][] TILE_STONE_PATH_QUAD;
    private static Image[][] TILE_ROAD_EARTH_QUAD;
    private static final Map<Long, Image> ROAD_AUTOTILE_CACHE = new HashMap<>();
    public static Image WATER_TILE;
    public static Image PLAYER_IMAGE;

    public static Image[] FLAG_FRAMES;
    public static Image[] CAMPFIRE_FRAMES;
    public static Image CAMPFIRE_EXTINGUISHED;

    // FARM PROPS (Load sắc nét smooth=false từ /view/assets/props/)
    public static Image FARM_GATE;
    public static Image FARM_GATE_SIDE;
    public static Image FARM_GATE_SIDE_BACK;
    public static Image FARM_GATE_SIDE_FRONT;
    public static Image FARM_PLOT;
    public static Image FENCE_WOOD;
    public static Image LANTERN_POST;
    public static Image LANTERN_POST_LEFT;
    public static Image LANTERN_POST_DOWN;
    public static Image GARDEN_ROCK;
    public static Image WILDFLOWERS;
    public static Image POOL_WATER;
    public static Image POOL_CHAIR;
    public static Image POOL_UMBRELLA;
    public static Image PALM_TREE;
    public static Image PROP_CHICKEN_COOP;
    public static Image PROP_STRAW_NEST;
    public static Image PROP_MUD_PUDDLE;
    public static Image PROP_WOOD_TROUGH;
    public static Image PROP_HAY_BALE;
    public static Image PROP_WATER_TROUGH;
    public static Image SIGN_CHICKEN;
    public static Image SIGN_PIG;
    public static Image SIGN_COW;

    // 18 OBJECT ĐỒ HỌA MỚI (/view/assets/objects_new/, tự động khử nền trắng #FFFFFF + auto-crop bằng PixelReader/PixelWriter)
    public static Image OBJ_ROCK_LARGE_ROUND;
    public static Image OBJ_ROCK_TALL_OVAL;
    public static Image OBJ_SIGNPOST_WOOD_RIGHT;
    public static Image OBJ_BUSH_GREEN;
    public static Image OBJ_ROCK_FLAT_ANGULAR;
    public static Image OBJ_PLANTER_PUMPKINS;
    public static Image OBJ_WOOD_BLOCK_1;
    public static Image OBJ_WOOD_BLOCK_2;
    public static Image OBJ_POST_IRON_HOOK;
    public static Image OBJ_WOOD_PLANK_ANGLED;
    public static Image OBJ_WATER_TROUGH_WOOD;
    public static Image OBJ_TOOL_HAMMER_RUSTIC;
    public static Image OBJ_TOOL_SHOVEL_IRON;
    public static Image OBJ_ROCK_SMALL_ROUND;
    public static Image OBJ_TREE_STUMP;
    public static Image OBJ_FALLEN_LOG_DIAGONAL;
    public static Image OBJ_FALLEN_LOG_HORIZONTAL;
    public static Image OBJ_CAMPFIRE_PIT_UNLIT;
    public static Image OBJ_SIGNPOST_WOOD_LEFT;
    public static Image MINE_ENTRANCE;
    public static Image MINE_CAVE_MAP;
    public static Image ORE_ROCK_IMAGE;
    public static Image MINE_STONE_SLAB_WIDE;
    public static Image MINE_STONE_SLAB_PEBBLES;
    public static Image MINE_STONE_FLAGS_1;
    public static Image MINE_STONE_FLAGS_2;
    public static Image MINE_STONE_FLAGS_3;
    public static Image MINE_STONE_FLAGS_4;
    public static Image MINE_STONE_PEBBLES;
    public static Image MINE_STONE_CRACKED_DARK;
    public static Image MINE_STONE_MOUND_LOW;
    public static Image MINE_STONE_SCATTER;
    public static Image MINE_CART;

    // UI MENU CHÍNH PIXEL ART (/view/assets/ui/)
    public static Image MENU_BG_CLEAN;
    public static Image LOGO_SMART_FARM;

    // FACTORY INTERIOR SCENE ASSETS (/view/assets/factory/)
    public static Image FACTORY_FLOOR_STONE;
    public static Image FACTORY_HOPPER;
    public static Image FACTORY_CONVEYOR;
    public static Image FACTORY_MACHINE_BOTTLING;
    public static Image FACTORY_MACHINE_FOOD;
    public static Image FACTORY_MACHINE_MILLING;
    public static Image FACTORY_RAW_STORAGE;
    public static Image FACTORY_OUTPUT_PALLET;

    // RIVER & FISHING ASSETS
    public static Image BOAT_IMG;
    public static Image FISH_ICON;
    public static Image EGG_ICON;
    public static Image MILK_ICON;
    public static Image TRUFFLE_ICON;

    // COOKED FOOD ICONS (Món ăn nấu tại đống lửa trại)
    public static Image FOOD_EGG_ICON;
    public static Image FOOD_PORK_ICON;
    public static Image FOOD_STEAK_ICON;
    public static Image FOOD_HOTPOT_ICON;
    public static Image FOOD_FRIED_FISH_ICON;

    // FORAGING ICONS (Vật phẩm tự nhiên quanh khu trại: Củi khô, Nấm dại, Thảo mộc)
    public static Image FIREWOOD_ICON;
    public static Image WILD_MUSHROOM_ICON;
    public static Image HERB_ICON;
    public static Image AXE_ICON;
    public static Image STUMP_IMAGE;

    // ICON BÌNH TƯỚI NHẮC NHỞ MÀU XANH DƯƠNG SẮC NÉT (24x24 nổi trên ô cây thiếu nước)
    public static Image WATER_NEED_ICON;

    // 3 TRẠNG THÁI MÀU ĐẤT RÕ RỆT: Chưa cuốc (vàng cát phẳng) -> Đã cuốc khô (nâu rãnh cày) -> Đã cuốc ướt (nâu đậm ẩm)
    public static Image UNPLOWED_BED_TILE;
    public static Image TILLED_DRY_TILE;
    public static Image TILLED_WET_TILE;

    // 6 ẢNH NPC BỂ BƠI & BOT ĐI DẠO (108x108 chuẩn tỉ lệ Luffy 94px, Chopper 64px, smooth = false)
    public static Image NPC_NAMI;
    public static Image NPC_HANCOCK;
    public static Image NPC_ZORO;
    public static Image NPC_SANJI;
    public static Image NPC_CHOPPER;
    public static Image NPC_USOPP;

    public static Image[] NPC_NAMI_IDLE, NPC_NAMI_WALK;
    public static Image[] NPC_HANCOCK_IDLE, NPC_HANCOCK_WALK;
    public static Image[] NPC_ZORO_IDLE, NPC_ZORO_WALK;
    public static Image[] NPC_SANJI_IDLE, NPC_SANJI_WALK;
    public static Image[] NPC_CHOPPER_IDLE, NPC_CHOPPER_WALK;
    public static Image[] NPC_USOPP_IDLE, NPC_USOPP_WALK;

    // PLAYER ACTION SPRITE FRAMES (72x72 side/action + 108x108 8-direction run/idle, smooth = false)
    public static Image LUFFY_SUNBATHE;
    public static Image[] LUFFY_HOE_FRAMES;
    public static Image[] LUFFY_HOE_RUN_FRAMES;
    public static Image[] LUFFY_AXE_FRAMES;
    public static Image[] LUFFY_WATER_FRAMES;
    public static Image[] LUFFY_WATER_RUN_FRAMES;
    public static Image[] LUFFY_PICK_LOW;
    public static Image[] LUFFY_PICK_HIGH;
    public static Map<String, Image[]> LUFFY_HOE_RUN_BY_DIR;
    public static Map<String, Image> LUFFY_HOE_IDLE_BY_DIR;
    public static Map<String, Image[]> LUFFY_WATER_RUN_BY_DIR;
    public static Map<String, Image> LUFFY_WATER_IDLE_BY_DIR;

    // LOAD ALL ASSETS
    public static void load() {
        System.out.println("Loading assets...");

        // TOOLS (Load sắc nét pixel-art với smooth=false, phóng nguyên 64x64 không bị nhòe)
        HOE_ICON = safeLoadPixelImage("/view/assets/tools/hoe.png", 64, 64);
        WATER_ICON = safeLoadPixelImage("/view/assets/tools/watering_can.png", 64, 64);
        WATER_HOTBAR_ICON = safeLoadPixelImage("/view/assets/tools/watering_can_hotbar.png", 64, 64);
        SEED_ICON = safeLoadPixelImage("/view/assets/tools/seed.png", 64, 64);
        HAND_ICON = safeLoadPixelImage("/view/assets/tools/hand.png", 64, 64);
        FERTILIZER_ICON = safeLoadPixelImage("/view/assets/tools/fertilizer.png", 64, 64);
        BAG_ICON = safeLoadPixelImage("/view/assets/tools/bag.png", 64, 64);

        // WEATHER
        SUN_ICON = safeLoadPixelImage("/view/assets/weather/sun.png", 64, 64);
        RAIN_ICON = safeLoadPixelImage("/view/assets/weather/rain.png", 64, 64);
        DRY_ICON = safeLoadPixelImage("/view/assets/weather/dry.png", 64, 64);

        // SHOP
        loadShopIcon("corn");
        loadShopIcon("standard_fertilizer");
        loadShopIcon("potato");
        loadShopIcon("sunflower");
        loadShopIcon("tomato");
        loadShopIcon("water_rice");
        loadShopIcon("baby_chicken");
        loadShopIcon("baby_pig");
        loadShopIcon("baby_cow");
        loadShopIcon("animal_feed");

        // PEST
        BEETLE_ICON = safeLoadImage("/view/assets/pest/beetle.png");

        // SEED STATE
        SEED_STATE      = safeLoadImage("/view/assets/crop_state/seed.png");
        SEEDLING_STATE  = safeLoadImage("/view/assets/crop_state/seedling.png");
        MATURE_STATE    = safeLoadImage("/view/assets/crop_state/mature.png");
        DEAD_STATE      = safeLoadImage("/view/assets/crop_state/dead.png");
        ROTTEN_STATE    = safeLoadImage("/view/assets/crop_state/rotten.png");

        // 4-STAGE CROP SPRITES (smooth = false, phóng sắc nét từ 48x48)
        TOMATO_STAGES    = loadCropStages("tomato");
        SUNFLOWER_STAGES = loadCropStages("sunflower");
        POTATO_STAGES    = loadCropStages("potato");
        CORN_STAGES      = loadCropStages("corn");
        RICE_STAGES      = loadCropStages("rice");

        // TILES & BUILDINGS
        // Bộ 4 tile nền pixel-art mới (/view/assets/tiles_new/, macro-tile 128x128 chia 2x2 ô 64x64 sắc nét smooth=false)
        int macroSize = utils.Constant.CELL_SIZE * 2;
        TILE_GRASS_BASE   = safeLoadPixelImage("/view/assets/tiles_new/tile_grass_base.png",   macroSize, macroSize);
        TILE_GRASS_DETAIL = safeLoadPixelImage("/view/assets/tiles_new/tile_grass_detail.png", macroSize, macroSize);
        TILE_STONE_PATH   = safeLoadPixelImage("/view/assets/tiles_new/tile_stone_path.png",   macroSize, macroSize);
        TILE_ROAD_EARTH   = safeLoadPixelImage("/view/assets/tiles_new/tile_road_earth.png",   macroSize, macroSize);
        TILE_GRASS_BASE_QUAD   = sliceMacroTile2x2(TILE_GRASS_BASE,   utils.Constant.CELL_SIZE);
        TILE_GRASS_DETAIL_QUAD = sliceMacroTile2x2(TILE_GRASS_DETAIL, utils.Constant.CELL_SIZE);
        TILE_STONE_PATH_QUAD   = sliceMacroTile2x2(TILE_STONE_PATH,   utils.Constant.CELL_SIZE);
        TILE_ROAD_EARTH_QUAD   = sliceMacroTile2x2(TILE_ROAD_EARTH,   utils.Constant.CELL_SIZE);
        ROAD_AUTOTILE_CACHE.clear();
        GRASS_TILE = (TILE_GRASS_BASE_QUAD != null) ? TILE_GRASS_BASE_QUAD[0][0] : safeLoadImage("/view/assets/grass_tile.png");
        PATH_TILE  = (TILE_STONE_PATH_QUAD != null) ? TILE_STONE_PATH_QUAD[0][0] : safeLoadImage("/view/assets/path_tile.png");
        PLAYER_IMAGE = safeLoadImage("/view/assets/player.jpg");

        // RIVER & FISHING (Ưu tiên boat.png nếu có, kế tiếp river/boat_full.png, cuối cùng fallback pixel art)
        BOAT_IMG = loadBoatImageWithFallback();
        FISH_ICON = createPixelFishIcon();
        EGG_ICON = createPixelEggIcon();
        MILK_ICON = createPixelMilkIcon();
        TRUFFLE_ICON = createPixelTruffleIcon();
        SHOP_ICONS.put("river_fish", FISH_ICON);
        SHOP_ICONS.put("fresh_egg", EGG_ICON);
        SHOP_ICONS.put("fresh_milk", MILK_ICON);
        SHOP_ICONS.put("farm_truffle", TRUFFLE_ICON);

        FOOD_EGG_ICON = createPixelFriedEggIcon();
        FOOD_PORK_ICON = createPixelGrilledPorkIcon();
        FOOD_STEAK_ICON = createPixelMilkSteakIcon();
        FOOD_HOTPOT_ICON = createPixelHotpotIcon();
        FOOD_FRIED_FISH_ICON = safeLoadPixelImage("/view/assets/shop/fried_fish.png", 64, 64);
        WATER_NEED_ICON = createPixelWaterNeedIcon();
        UNPLOWED_BED_TILE = createUnplowedBedTile();
        TILLED_DRY_TILE = createTilledSoilTile(false);
        TILLED_WET_TILE = createTilledSoilTile(true);
        SHOP_ICONS.put(model.game_item.CookedFoodItem.ID_EGG_FRY, FOOD_EGG_ICON);
        SHOP_ICONS.put(model.game_item.CookedFoodItem.ID_PORK_GRILL, FOOD_PORK_ICON);
        SHOP_ICONS.put(model.game_item.CookedFoodItem.ID_MILK_STEAK, FOOD_STEAK_ICON);
        SHOP_ICONS.put(model.game_item.CookedFoodItem.ID_FARM_HOTPOT, FOOD_HOTPOT_ICON);
        SHOP_ICONS.put(model.game_item.CookedFoodItem.ID_FRIED_FISH_COMMON, FOOD_FRIED_FISH_ICON);
        SHOP_ICONS.put(model.game_item.CookedFoodItem.ID_FRIED_FISH_RARE, FOOD_FRIED_FISH_ICON);
        SHOP_ICONS.put(model.game_item.CookedFoodItem.ID_FRIED_FISH_EPIC, FOOD_FRIED_FISH_ICON);

        FIREWOOD_ICON = createPixelFirewoodIcon();
        WILD_MUSHROOM_ICON = createPixelWildMushroomIcon();
        HERB_ICON = createPixelHerbIcon();
        AXE_ICON = createPixelAxeIcon();
        STUMP_IMAGE = safeLoadImage("/view/assets/tiled/objects/stump.png");
        if (STUMP_IMAGE == null) {
            STUMP_IMAGE = safeLoadImage("/view/assets/tiled/objects/goccay_tile.png");
        }
        SHOP_ICONS.put(model.game_item.ForageItem.ID_FIREWOOD, FIREWOOD_ICON);
        SHOP_ICONS.put(model.game_item.ForageItem.ID_WILD_MUSHROOM, WILD_MUSHROOM_ICON);
        SHOP_ICONS.put(model.game_item.ForageItem.ID_HERB, HERB_ICON);

        // FACTORY PRODUCTS, ORES, AUTO SPRINKLER & PERENNIAL ORCHARD FRUITS
        SHOP_ICONS.put(model.game_item.FactoryProductItem.ID_TOMATO_JUICE,   createBottleIcon(Color.rgb(228, 52, 46), Color.rgb(255, 126, 112)));
        SHOP_ICONS.put(model.game_item.FactoryProductItem.ID_POTATO_SNACK,   createSnackBagIcon(Color.rgb(242, 184, 48), Color.rgb(214, 58, 42)));
        SHOP_ICONS.put(model.game_item.FactoryProductItem.ID_BUTTER_POPCORN, createPopcornBoxIcon());
        SHOP_ICONS.put(model.game_item.FactoryProductItem.ID_CANNED_CHEESE,  createCheeseWheelIcon());
        SHOP_ICONS.put(model.game_item.FactoryProductItem.ID_PACKED_RICE,    createRiceSackIcon());
        SHOP_ICONS.put(model.game_item.FactoryProductItem.ID_SUNFLOWER_OIL,  createBottleIcon(Color.rgb(246, 198, 44), Color.rgb(255, 238, 132)));

        SHOP_ICONS.put(model.game_item.OreItem.ID_COPPER_ORE, createOreIcon(Color.rgb(214, 114, 56), Color.rgb(252, 172, 114)));
        SHOP_ICONS.put(model.game_item.OreItem.ID_IRON_ORE,   createOreIcon(Color.rgb(156, 170, 188), Color.rgb(226, 236, 248)));
        SHOP_ICONS.put(model.game_item.OreItem.ID_GOLD_ORE,   createOreIcon(Color.rgb(245, 192, 42), Color.rgb(255, 242, 138)));
        SHOP_ICONS.put(model.game_item.OreItem.ID_GEMSTONE,   createGemIcon());
        SHOP_ICONS.put("auto_sprinkler", createSprinklerIcon());

        Image orangeIcon  = createRoundFruitIcon(Color.rgb(248, 136, 28), Color.rgb(255, 194, 88));
        Image appleIcon   = createRoundFruitIcon(Color.rgb(224, 44, 44),  Color.rgb(255, 132, 132));
        Image coconutIcon = createRoundFruitIcon(Color.rgb(132, 82, 42),  Color.rgb(186, 132, 78));
        SHOP_ICONS.put("orange",  orangeIcon);
        SHOP_ICONS.put("apple",   appleIcon);
        SHOP_ICONS.put("coconut", coconutIcon);

        APPLE_TREE_STAGES   = loadFruitTreeStagesFromSheet(
                new String[] { "/view/assets/props/sheet_apple_tree.png", "sheet_apple_tree.png", "apple_tree_0.png" },
                "/view/assets/props/apple_tree_");
        ORANGE_TREE_STAGES  = loadFruitTreeStagesFromSheet(
                new String[] { "/view/assets/props/sheet_orange_tree.png", "sheet_orange_tree.png", "orange_tree_0.png" },
                "/view/assets/props/apple_tree_");
        COCONUT_TREE_STAGES = loadFruitTreeStagesFromSheet(
                new String[] { "/view/assets/props/sheet_coconut_tree.png", "sheet_coconut_tree.png", "coconut_tree_0.png" },
                "/view/assets/props/apple_tree_");
        APPLE_STAGES   = APPLE_TREE_STAGES;
        ORANGE_STAGES  = ORANGE_TREE_STAGES;
        COCONUT_STAGES = COCONUT_TREE_STAGES;

        // NPC POOL & ROAMING BOTS (108x108 chuẩn tỉ lệ Luffy + đủ frame Idle cử động thở & Walk 4 frame vung tay sải chân, smooth = false)
        NPC_NAMI    = safeLoadPixelImage("/view/assets/npcs/nami.png", 108, 108);
        NPC_HANCOCK = safeLoadPixelImage("/view/assets/npcs/hancock.png", 108, 108);
        NPC_ZORO    = safeLoadPixelImage("/view/assets/npcs/zoro.png", 108, 108);
        NPC_SANJI   = safeLoadPixelImage("/view/assets/npcs/sanji.png", 108, 108);
        NPC_CHOPPER = safeLoadPixelImage("/view/assets/npcs/chopper.png", 108, 108);
        NPC_USOPP   = safeLoadPixelImage("/view/assets/npcs/usopp.png", 108, 108);

        NPC_NAMI_IDLE    = loadNpcFrames("nami", "idle", 2, NPC_NAMI);
        NPC_NAMI_WALK    = loadNpcFrames("nami", "walk", 4, NPC_NAMI);
        NPC_HANCOCK_IDLE = loadNpcFrames("hancock", "idle", 2, NPC_HANCOCK);
        NPC_HANCOCK_WALK = loadNpcFrames("hancock", "walk", 4, NPC_HANCOCK);
        NPC_ZORO_IDLE    = loadNpcFrames("zoro", "idle", 2, NPC_ZORO);
        NPC_ZORO_WALK    = loadNpcFrames("zoro", "walk", 4, NPC_ZORO);
        NPC_SANJI_IDLE   = loadNpcFrames("sanji", "idle", 2, NPC_SANJI);
        NPC_SANJI_WALK   = loadNpcFrames("sanji", "walk", 4, NPC_SANJI);
        NPC_CHOPPER_IDLE = loadNpcFrames("chopper", "idle", 2, NPC_CHOPPER);
        NPC_CHOPPER_WALK = loadNpcFrames("chopper", "walk", 4, NPC_CHOPPER);
        NPC_USOPP_IDLE   = loadNpcFrames("usopp", "idle", 2, NPC_USOPP);
        NPC_USOPP_WALK   = loadNpcFrames("usopp", "walk", 4, NPC_USOPP);

        // PLAYER ACTION & RUN FRAMES (Cuốc đứng/bổ 4 frame, chạy cầm cuốc 4 frame, tưới 3 frame, chạy cầm bình 4 frame; smooth = false)
        LUFFY_SUNBATHE = safeLoadPixelImage("/view/assets/player/luffy_sunbathe.png", 39, 88);
        LUFFY_HOE_FRAMES = new Image[4];
        LUFFY_HOE_RUN_FRAMES = new Image[4];
        LUFFY_AXE_FRAMES = new Image[4];
        for (int i = 0; i < 4; i++) {
            LUFFY_HOE_FRAMES[i] = safeLoadPixelImage("/view/assets/player_actions/luffy_hoe_" + i + ".png", 144, 144);
            LUFFY_HOE_RUN_FRAMES[i] = safeLoadPixelImage("/view/assets/player_actions/luffy_hoe_run_" + i + ".png", 144, 144);
            LUFFY_AXE_FRAMES[i] = safeLoadPixelImage("/view/assets/player_actions/luffy_axe_" + i + ".png", 144, 144);
        }
        LUFFY_WATER_FRAMES = new Image[3];
        for (int i = 0; i < 3; i++) {
            LUFFY_WATER_FRAMES[i] = safeLoadPixelImage("/view/assets/player_actions/luffy_water_" + i + ".png", 144, 144);
        }
        LUFFY_WATER_RUN_FRAMES = new Image[4];
        for (int i = 0; i < 4; i++) {
            LUFFY_WATER_RUN_FRAMES[i] = safeLoadPixelImage("/view/assets/player_actions/luffy_water_run_" + i + ".png", 144, 144);
        }
        LUFFY_PICK_LOW = new Image[4];
        LUFFY_PICK_HIGH = new Image[4];
        for (int i = 0; i < 4; i++) {
            LUFFY_PICK_LOW[i]  = safeLoadPixelImage("/view/assets/player/luffy_pick_low_" + i + ".png", 0, 0);
            LUFFY_PICK_HIGH[i] = safeLoadPixelImage("/view/assets/player/luffy_pick_high_" + i + ".png", 0, 0);
        }

        // ANIMATED MAP PROPS (Cờ bay theo gió 6 frame 48x64 & Lửa trại cháy bập bùng 6 frame 48x48, smooth=false)
        FLAG_FRAMES = new Image[6];
        CAMPFIRE_FRAMES = new Image[6];
        for (int i = 0; i < 6; i++) {
            FLAG_FRAMES[i] = safeLoadPixelImage("/view/assets/props/flag_" + i + ".png", 48, 64);
            CAMPFIRE_FRAMES[i] = safeLoadPixelImage("/view/assets/props/campfire_" + i + ".png", 48, 48);
        }
        CAMPFIRE_EXTINGUISHED = safeLoadPixelImage("/view/assets/props/campfire_extinguished.png", 96, 96);

        FARM_GATE            = safeLoadPixelImage("/view/assets/props/farm_gate.png",            144, 118);
        FARM_GATE_SIDE       = safeLoadPixelImage("/view/assets/props/farm_gate_side.png",        80, 300);
        FARM_GATE_SIDE_BACK  = safeLoadPixelImage("/view/assets/props/farm_gate_side_back.png",   80, 300);
        FARM_GATE_SIDE_FRONT = safeLoadPixelImage("/view/assets/props/farm_gate_side_front.png",  80, 300);
        FARM_PLOT    = safeLoadPixelImage("/view/assets/props/farm_plot.png",     96,  96);
        FENCE_WOOD   = safeLoadPixelImage("/view/assets/props/fence_wood.png",    48,  48);
        LANTERN_POST      = safeLoadPixelImage("/view/assets/props/lantern_post.png",      48,  72);
        LANTERN_POST_LEFT = safeLoadPixelImage("/view/assets/props/lantern_post_left.png", 48,  72);
        LANTERN_POST_DOWN = safeLoadPixelImage("/view/assets/props/lantern_post_down.png", 48,  72);
        GARDEN_ROCK   = safeLoadPixelImage("/view/assets/props/garden_rock.png",   48,  48);
        WILDFLOWERS   = safeLoadPixelImage("/view/assets/props/wildflowers.png",   48,  48);
        POOL_WATER    = safeLoadPixelImage("/view/assets/props/pool_water.png",   168, 238);
        POOL_CHAIR    = safeLoadPixelImage("/view/assets/props/pool_chair.png",    52,  72);
        POOL_UMBRELLA = safeLoadPixelImage("/view/assets/props/pool_umbrella.png", 72,  72);
        PALM_TREE     = safeLoadPixelImage("/view/assets/props/palm_tree.png",     96, 120);
        PROP_CHICKEN_COOP = safeLoadPixelImage("/view/assets/props/prop_chicken_coop.png", 0, 0);
        PROP_STRAW_NEST   = safeLoadPixelImage("/view/assets/props/prop_straw_nest.png",   0, 0);
        PROP_MUD_PUDDLE   = safeLoadPixelImage("/view/assets/props/prop_mud_puddle.png",   0, 0);
        PROP_WOOD_TROUGH  = safeLoadPixelImage("/view/assets/props/prop_wood_trough.png",  0, 0);
        PROP_HAY_BALE     = safeLoadPixelImage("/view/assets/props/prop_hay_bale.png",     0, 0);
        PROP_WATER_TROUGH = safeLoadPixelImage("/view/assets/props/prop_water_trough.png", 0, 0);
        SIGN_CHICKEN      = safeLoadPixelImage("/view/assets/props/sign_chicken.png",      0, 0);
        SIGN_PIG          = safeLoadPixelImage("/view/assets/props/sign_pig.png",          0, 0);
        SIGN_COW          = safeLoadPixelImage("/view/assets/props/sign_cow.png",          0, 0);

        // Load 19 object đồ họa mới (khử nền trắng r,g,b > 240 -> Alpha=0 + auto-crop + viền tiếp đất 2D pixel phẳng)
        OBJ_ROCK_LARGE_ROUND      = loadSpriteStripWhiteBg("/view/assets/objects_new/rock_large_round.png",      0.0);
        OBJ_ROCK_TALL_OVAL        = loadSpriteStripWhiteBg("/view/assets/objects_new/rock_tall_oval.png",        0.0);
        OBJ_SIGNPOST_WOOD_RIGHT   = loadSpriteStripWhiteBg("/view/assets/objects_new/signpost_wood_right.png",   0.72);
        OBJ_BUSH_GREEN            = loadSpriteStripWhiteBg("/view/assets/objects_new/bush_green.png",            0.0);
        OBJ_ROCK_FLAT_ANGULAR     = loadSpriteStripWhiteBg("/view/assets/objects_new/rock_flat_angular.png",     0.0);
        OBJ_PLANTER_PUMPKINS      = loadSpriteStripWhiteBg("/view/assets/objects_new/planter_pumpkins.png",      0.0);
        Image[] woodPair          = loadSplitPairStripWhiteBg("/view/assets/objects_new/wood_blocks_pair.png");
        OBJ_WOOD_BLOCK_1          = (woodPair != null && woodPair.length > 0) ? woodPair[0] : null;
        OBJ_WOOD_BLOCK_2          = (woodPair != null && woodPair.length > 1) ? woodPair[1] : null;
        OBJ_POST_IRON_HOOK        = loadSpriteStripWhiteBg("/view/assets/objects_new/post_iron_hook.png",        0.0);
        OBJ_WOOD_PLANK_ANGLED     = loadSpriteStripWhiteBg("/view/assets/objects_new/wood_plank_angled.png",     0.0);
        OBJ_WATER_TROUGH_WOOD     = loadSpriteStripWhiteBg("/view/assets/objects_new/water_trough_wood.png",     0.0);
        OBJ_TOOL_HAMMER_RUSTIC    = loadSpriteStripWhiteBg("/view/assets/objects_new/tool_hammer_rustic.png",    0.0);
        OBJ_TOOL_SHOVEL_IRON      = loadSpriteStripWhiteBg("/view/assets/objects_new/tool_shovel_iron.png",      0.0);
        OBJ_ROCK_SMALL_ROUND      = loadSpriteStripWhiteBg("/view/assets/objects_new/rock_small_round.png",      0.0);
        OBJ_TREE_STUMP            = loadSpriteStripWhiteBg("/view/assets/objects_new/tree_stump.png",            0.0);
        OBJ_FALLEN_LOG_DIAGONAL   = loadSpriteStripWhiteBg("/view/assets/objects_new/fallen_log_diagonal.png",   0.0);
        OBJ_FALLEN_LOG_HORIZONTAL = loadSpriteStripWhiteBg("/view/assets/objects_new/fallen_log_horizontal.png", 0.0);
        OBJ_CAMPFIRE_PIT_UNLIT    = loadSpriteStripWhiteBg("/view/assets/objects_new/campfire_pit_unlit.png",    0.0);
        OBJ_SIGNPOST_WOOD_LEFT    = loadSpriteStripWhiteBg("/view/assets/objects_new/signpost_wood_left.png",    0.72);
        MENU_BG_CLEAN             = safeLoadPixelImage("/view/assets/ui/menu_bg_clean.png", 0, 0);
        LOGO_SMART_FARM           = loadSpriteStripWhiteBg("/view/assets/ui/logo_smart_farm.png", -1.0);
        // Bộ 8 tài nguyên Nhà Máy Sản Xuất 2D (/view/assets/factory/, nền gạch 128x128 smooth=false + 7 object tách nền trắng & auto-crop)
        FACTORY_FLOOR_STONE       = safeLoadPixelImage("/view/assets/factory/factory_floor_stone.png", 128, 128);
        FACTORY_HOPPER            = loadSpriteStripWhiteBg("/view/assets/factory/factory_hopper.png", -1.0);
        FACTORY_CONVEYOR          = loadSpriteStripWhiteBg("/view/assets/factory/factory_conveyor_tile.png", -1.0);
        FACTORY_MACHINE_BOTTLING  = loadSpriteStripWhiteBg("/view/assets/factory/factory_machine_bottling.png", -1.0);
        FACTORY_MACHINE_FOOD      = loadSpriteStripWhiteBg("/view/assets/factory/factory_machine_food.png", -1.0);
        FACTORY_MACHINE_MILLING   = loadSpriteStripWhiteBg("/view/assets/factory/factory_machine_milling.png", -1.0);
        FACTORY_RAW_STORAGE       = loadSpriteStripOuterWhiteBg("/view/assets/factory/factory_raw_storage.png");
        FACTORY_OUTPUT_PALLET     = loadSpriteStripWhiteBg("/view/assets/factory/factory_output_pallet.png", -1.0);
        MINE_ENTRANCE             = safeLoadPixelImage("/view/assets/objects_new/mine_entrance.png", 0, 0);
        MINE_CAVE_MAP             = safeLoadPixelImage("/view/assets/mine_cave_map.png", 0, 0);
        ORE_ROCK_IMAGE            = safeLoadPixelImage("/view/assets/tiled/objects/ore_rock.png", 0, 0);
        MINE_STONE_SLAB_WIDE      = safeLoadPixelImage("/view/assets/objects_new/mine_stone_slab_wide.png", 0, 0);
        MINE_STONE_SLAB_PEBBLES   = safeLoadPixelImage("/view/assets/objects_new/mine_stone_slab_pebbles.png", 0, 0);
        MINE_STONE_FLAGS_1        = safeLoadPixelImage("/view/assets/objects_new/mine_stone_flags_1.png", 0, 0);
        MINE_STONE_FLAGS_2        = safeLoadPixelImage("/view/assets/objects_new/mine_stone_flags_2.png", 0, 0);
        MINE_STONE_FLAGS_3        = safeLoadPixelImage("/view/assets/objects_new/mine_stone_flags_3.png", 0, 0);
        MINE_STONE_FLAGS_4        = safeLoadPixelImage("/view/assets/objects_new/mine_stone_flags_4.png", 0, 0);
        MINE_STONE_PEBBLES        = safeLoadPixelImage("/view/assets/objects_new/mine_stone_pebbles.png", 0, 0);
        MINE_STONE_CRACKED_DARK   = safeLoadPixelImage("/view/assets/objects_new/mine_stone_cracked_dark.png", 0, 0);
        MINE_STONE_MOUND_LOW      = safeLoadPixelImage("/view/assets/objects_new/mine_stone_mound_low.png", 0, 0);
        MINE_STONE_SCATTER        = safeLoadPixelImage("/view/assets/objects_new/mine_stone_scatter.png", 0, 0);
        MINE_CART                 = safeLoadPixelImage("/view/assets/objects_new/mine_cart.png", 0, 0);
        if (OBJ_TREE_STUMP != null) {
            STUMP_IMAGE = OBJ_TREE_STUMP; // Đồng bộ gốc cây mới cho cả cây vừa bị chặt
        }

        // 8-DIRECTION TOOL RUN & IDLE MAPS (side dùng sheet 72x72 gốc; down/up/down_right/up_right dùng sprite 108x108)
        LUFFY_HOE_RUN_BY_DIR = new HashMap<>();
        LUFFY_HOE_IDLE_BY_DIR = new HashMap<>();
        LUFFY_WATER_RUN_BY_DIR = new HashMap<>();
        LUFFY_WATER_IDLE_BY_DIR = new HashMap<>();

        LUFFY_HOE_RUN_BY_DIR.put("side", LUFFY_HOE_RUN_FRAMES);
        LUFFY_HOE_IDLE_BY_DIR.put("side", LUFFY_HOE_FRAMES[0]);
        LUFFY_WATER_RUN_BY_DIR.put("side", LUFFY_WATER_RUN_FRAMES);
        LUFFY_WATER_IDLE_BY_DIR.put("side", LUFFY_WATER_FRAMES[0]);

        String[] toolDirs = {"down", "up", "down_right", "up_right"};
        for (String dir : toolDirs) {
            Image[] hoeDirRun = new Image[4];
            Image[] waterDirRun = new Image[4];
            for (int i = 0; i < 4; i++) {
                hoeDirRun[i] = safeLoadPixelImage("/view/assets/player_actions/luffy_hoe_run_" + dir + "_" + i + ".png", 108, 108);
                waterDirRun[i] = safeLoadPixelImage("/view/assets/player_actions/luffy_water_run_" + dir + "_" + i + ".png", 108, 108);
            }
            LUFFY_HOE_RUN_BY_DIR.put(dir, hoeDirRun);
            LUFFY_HOE_IDLE_BY_DIR.put(dir, safeLoadPixelImage("/view/assets/player_actions/luffy_hoe_idle_" + dir + ".png", 108, 108));
            LUFFY_WATER_RUN_BY_DIR.put(dir, waterDirRun);
            LUFFY_WATER_IDLE_BY_DIR.put(dir, safeLoadPixelImage("/view/assets/player_actions/luffy_water_idle_" + dir + ".png", 108, 108));
        }

        System.out.println("Assets loaded successfully.");
    }

    /**
     * Load ảnh thuyền từ /view/assets/boat.png -> /view/assets/river/boat_full.png.
     * Nếu không tìm thấy file thì tự vẽ ảnh pixel-art thuyền gỗ dự phòng để không bao giờ gây NullPointerException.
     */
    private static Image loadBoatImageWithFallback() {
        String[] candidates = {
            "/view/assets/boat.png",
            "/view/assets/river/boat.png",
            "/view/assets/river/boat_full.png"
        };
        for (String path : candidates) {
            InputStream stream = Assets.class.getResourceAsStream(path);
            if (stream != null) {
                return new Image(stream);
            }
        }
        return createFallbackPixelBoat();
    }

    private static Image createFallbackPixelBoat() {
        int w = 96, h = 84;
        WritableImage img = new WritableImage(w, h);
        PixelWriter pw = img.getPixelWriter();
        Color outline = Color.rgb(46, 26, 18);
        Color woodHi  = Color.rgb(214, 158, 96);
        Color woodMd  = Color.rgb(164, 102, 54);
        Color woodLo  = Color.rgb(112, 64, 34);
        Color sailW   = Color.rgb(245, 248, 255);
        Color sailSh  = Color.rgb(196, 210, 236);

        // Cột buồm (x=36..41, y=8..54)
        for (int y = 8; y <= 54; y++) {
            for (int x = 36; x <= 41; x++) {
                pw.setColor(x, y, (x == 36 || x == 41 || y == 8) ? outline : (x <= 38 ? woodHi : woodMd));
            }
        }
        // Cánh buồm trắng hơi căng gió (x=42..66, y=14..46)
        for (int y = 14; y <= 46; y++) {
            double t = (y - 14.0) / 32.0;
            int bulge = (int) Math.round(Math.sin(t * Math.PI) * 18);
            int rightX = 46 + bulge;
            int leftX = 42 + (int) Math.round(Math.sin(t * Math.PI) * 4);
            for (int x = leftX; x <= rightX; x++) {
                boolean border = (y == 14 || y == 46 || x == leftX || x == rightX);
                pw.setColor(x, y, border ? outline : (y > 35 ? sailSh : sailW));
            }
        }
        // Thân thuyền gỗ (y=52..78)
        for (int y = 52; y <= 78; y++) {
            int insetL = (y > 68) ? (y - 68) : 0;
            int insetR = (y > 62) ? (y - 62) : 0;
            int x1 = 10 + insetL;
            int x2 = 86 - insetR;
            for (int x = x1; x <= x2; x++) {
                boolean border = (y == 52 || y == 78 || x == x1 || x == x2);
                Color c = border ? outline : (y <= 55 ? woodHi : (((y - 52) % 6 == 0) ? woodLo : woodMd));
                pw.setColor(x, y, c);
            }
        }
        return img;
    }

    /** Vẽ icon cá sông pixel-art sắc nét cho hành trang & hiệu ứng cá nhảy khi câu trúng. */
    private static Image createPixelFishIcon() {
        String[] art = {
            "................",
            "......oooo......",
            "....ooBBBBoo....",
            "...oBBLLLLBBo...",
            ".ooBBLWKBLLBBo..",
            "oBBBBBKKLLLLBBo.",
            "oBBBBBBBBLLLBo..",
            ".ooBBBBBBLLBo...",
            "...oBBLLLLBo....",
            "....ooBBBBoo....",
            "......oooo......",
            "................"
        };
        int scale = 3;
        int h = art.length;
        int w = art[0].length();
        WritableImage img = new WritableImage(w * scale, h * scale);
        PixelWriter pw = img.getPixelWriter();
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                char ch = art[y].charAt(x);
                Color c = null;
                if (ch == 'o') c = Color.rgb(24, 42, 62);
                else if (ch == 'B') c = Color.rgb(66, 154, 214);
                else if (ch == 'L') c = Color.rgb(162, 224, 250);
                else if (ch == 'W') c = Color.rgb(248, 252, 255);
                else if (ch == 'K') c = Color.rgb(20, 26, 36);
                if (c != null) {
                    for (int dy = 0; dy < scale; dy++) {
                        for (int dx = 0; dx < scale; dx++) {
                            pw.setColor(x * scale + dx, y * scale + dy, c);
                        }
                    }
                }
            }
        }
        return img;
    }

    private static Image createPixelEggIcon() {
        return renderPixelPattern(new String[] {
            "....oooo....",
            "...oWWWWo...",
            "..oWWLLWWo..",
            "..oWLLLLWo..",
            ".oWWLLLLWWo.",
            ".oWWLLLLSSo.",
            ".oWWWLLSSSo.",
            "..oWWSSSSo..",
            "...ooSSoo...",
            ".....oo....."
        }, 3, ch -> {
            if (ch == 'o') return Color.rgb(66, 46, 32);
            if (ch == 'W') return Color.rgb(255, 250, 238);
            if (ch == 'L') return Color.rgb(246, 232, 206);
            if (ch == 'S') return Color.rgb(218, 194, 158);
            return null;
        });
    }

    private static Image createPixelMilkIcon() {
        return renderPixelPattern(new String[] {
            "....oooo....",
            "....oRRo....",
            "....oooo....",
            "...oWWWWo...",
            "..oWWLLWWo..",
            "..oWBBBBWo..",
            "..oWBBBBWo..",
            "..oWWLLWWo..",
            "..oWWSSSSo..",
            "...oooooo..."
        }, 3, ch -> {
            if (ch == 'o') return Color.rgb(42, 48, 66);
            if (ch == 'R') return Color.rgb(220, 74, 68);
            if (ch == 'W') return Color.rgb(248, 252, 255);
            if (ch == 'L') return Color.rgb(214, 234, 248);
            if (ch == 'B') return Color.rgb(92, 168, 224);
            if (ch == 'S') return Color.rgb(176, 206, 228);
            return null;
        });
    }

    private static Image createPixelTruffleIcon() {
        return renderPixelPattern(new String[] {
            "....oooo....",
            "..ooBBBBoo..",
            ".oBBLLBBBBo.",
            ".oBLLBBBBSo.",
            "oBBBBBSSSSBo",
            "oBBBBSSSSBBo",
            ".oBBBSSSSBo.",
            "..ooSSSSoo..",
            "....oooo...."
        }, 3, ch -> {
            if (ch == 'o') return Color.rgb(36, 24, 18);
            if (ch == 'B') return Color.rgb(112, 74, 48);
            if (ch == 'L') return Color.rgb(164, 118, 80);
            if (ch == 'S') return Color.rgb(74, 46, 30);
            return null;
        });
    }

    private static Image createPixelFriedEggIcon() {
        return renderPixelPattern(new String[] {
            "....oooo....",
            "..ooWWWWoo..",
            ".oWWYYYYWWo.",
            "oWWYYLLYYWWo",
            "oWWYYYYYYWWo",
            "oWWWYYYYWWSo",
            ".oWWWWWWWSo.",
            "..ooSSSSoo..",
            "....oooo...."
        }, 3, ch -> {
            if (ch == 'o') return Color.rgb(54, 34, 20);
            if (ch == 'W') return Color.rgb(255, 252, 242);
            if (ch == 'S') return Color.rgb(220, 208, 186);
            if (ch == 'Y') return Color.rgb(255, 192, 34);
            if (ch == 'L') return Color.rgb(255, 236, 134);
            return null;
        });
    }

    private static Image createPixelGrilledPorkIcon() {
        return renderPixelPattern(new String[] {
            "...oooooo...",
            "..oBBBBBBoo.",
            ".oBMMKMMBMBo",
            "oBMMKMMKMMBo",
            "oBMMMMMMMMBo",
            "oBMMKMMKMMSo",
            ".oBBMMMMSSo.",
            "..ooSSSSoo..",
            "....oooo...."
        }, 3, ch -> {
            if (ch == 'o') return Color.rgb(42, 22, 14);
            if (ch == 'B') return Color.rgb(156, 76, 36);
            if (ch == 'M') return Color.rgb(214, 114, 62);
            if (ch == 'K') return Color.rgb(78, 34, 18);
            if (ch == 'S') return Color.rgb(116, 52, 26);
            return null;
        });
    }

    private static Image createPixelMilkSteakIcon() {
        return renderPixelPattern(new String[] {
            ".ooo....ooo.",
            "oWWWo..oBBBo",
            "oWLLo.oBMMBo",
            "oWLLo.oBMKBo",
            "oWWWo.oBMMBo",
            "oSSSo..oSSo.",
            ".ooo....oo..",
            "oooooooooooo",
            ".oooooooooo."
        }, 3, ch -> {
            if (ch == 'o') return Color.rgb(44, 28, 22);
            if (ch == 'W') return Color.rgb(250, 252, 255);
            if (ch == 'L') return Color.rgb(208, 230, 246);
            if (ch == 'B') return Color.rgb(122, 54, 30);
            if (ch == 'M') return Color.rgb(186, 86, 48);
            if (ch == 'K') return Color.rgb(232, 152, 92);
            if (ch == 'S') return Color.rgb(154, 162, 174);
            return null;
        });
    }

    private static Image createPixelHotpotIcon() {
        return renderPixelPattern(new String[] {
            "...w...w....",
            "....w...w...",
            "..oooooooo..",
            ".oRRGYYGRRo.",
            "ooRRRRRRRRoo",
            "oPPDDDDDDPPo",
            ".oPDDDDDDPo.",
            "..oDDDDDDo..",
            "...oooooo..."
        }, 3, ch -> {
            if (ch == 'o') return Color.rgb(34, 24, 22);
            if (ch == 'w') return Color.rgb(245, 242, 234);
            if (ch == 'R') return Color.rgb(232, 82, 42);
            if (ch == 'Y') return Color.rgb(255, 206, 62);
            if (ch == 'G') return Color.rgb(104, 198, 72);
            if (ch == 'P') return Color.rgb(92, 86, 98);
            if (ch == 'D') return Color.rgb(62, 56, 68);
            return null;
        });
    }

    /** Icon Củi khô pixel-art (bó củi buộc dây thừng vàng, sắc nét 36x36). */
    private static Image createPixelFirewoodIcon() {
        return renderPixelPattern(new String[] {
            "............",
            "...oooo.....",
            "..oLLBBo....",
            ".oBMBBBBo...",
            ".oBBYMBBBoo.",
            "ooBBYMMBBLLo",
            "oLLBYMBBMBBo",
            "oBMMYBBBBBBo",
            ".oBBYMMBBBo.",
            "..ooYooooo..",
            "............",
            "............"
        }, 3, ch -> {
            if (ch == 'o') return Color.rgb(42, 22, 12);
            if (ch == 'B') return Color.rgb(122, 70, 34);
            if (ch == 'M') return Color.rgb(162, 98, 48);
            if (ch == 'L') return Color.rgb(218, 174, 114);
            if (ch == 'Y') return Color.rgb(236, 188, 72);
            return null;
        });
    }

    /** Icon Nấm dại pixel-art (mũ đỏ chấm kem trắng, cuống trắng ngà). */
    private static Image createPixelWildMushroomIcon() {
        return renderPixelPattern(new String[] {
            "....oooo....",
            "..ooRRRRoo..",
            ".oRWRRRWRRo.",
            "oRRRRWRRRRRo",
            "oRRWRRRRWRRo",
            "ooRRRRRRRRoo",
            "..oooooooo..",
            "...oCCCCo...",
            "...oCWCCo...",
            "...oCCCCo...",
            "..ooCCCCoo..",
            "..oooooooo.."
        }, 3, ch -> {
            if (ch == 'o') return Color.rgb(46, 20, 16);
            if (ch == 'R') return Color.rgb(216, 56, 44);
            if (ch == 'W') return Color.rgb(255, 248, 228);
            if (ch == 'C') return Color.rgb(236, 218, 182);
            return null;
        });
    }

    /** Icon Thảo mộc pixel-art (nhánh lá xanh tươi điểm hoa vàng nhỏ). */
    private static Image createPixelHerbIcon() {
        return renderPixelPattern(new String[] {
            "......oo....",
            "....ooGYo...",
            "...oGGLLo...",
            "..oGLGGo.oo.",
            ".ooGGGo.oGLo",
            "oGLLGo.oGGLo",
            ".ooGGo.oGGo.",
            "...oGooGGo..",
            "....oGGoo...",
            "....oSGo....",
            "...oSSo.....",
            "...ooo......"
        }, 3, ch -> {
            if (ch == 'o') return Color.rgb(20, 54, 24);
            if (ch == 'G') return Color.rgb(54, 164, 62);
            if (ch == 'L') return Color.rgb(138, 226, 98);
            if (ch == 'S') return Color.rgb(74, 128, 48);
            if (ch == 'Y') return Color.rgb(255, 222, 86);
            return null;
        });
    }

    /** Icon Rìu chặt cây pixel-art sắc nét (lưỡi thép sáng + cán gỗ nâu ấm, 48x48). */
    private static Image createPixelAxeIcon() {
        return renderPixelPattern(new String[] {
            "......oooo......",
            ".....oSSLLo.....",
            "....oSSLLLLo....",
            "...oSSDDLLLo....",
            "...oSSDBBLLo....",
            "....ooDBBSo.....",
            "......oBBo......",
            ".....oBMBoo.....",
            "....oBMBo.......",
            "...oBMBo........",
            "..oBMBo.........",
            ".oBMBo..........",
            ".oBBo...........",
            "..oo............",
            "................",
            "................"
        }, 3, ch -> {
            if (ch == 'o') return Color.rgb(34, 24, 18);
            if (ch == 'L') return Color.rgb(232, 242, 250);
            if (ch == 'S') return Color.rgb(162, 178, 194);
            if (ch == 'D') return Color.rgb(98, 112, 128);
            if (ch == 'B') return Color.rgb(138, 82, 40);
            if (ch == 'M') return Color.rgb(186, 118, 62);
            return null;
        });
    }

    private static Image createBottleIcon(Color main, Color hi) {
        return renderPixelPattern(new String[] {
            "....oooo....",
            "....oCCo....",
            "....oooo....",
            "...oMMMMo...",
            "..oMHHMMMo..",
            "..oMHMMMMo..",
            "..oMMMMMMo..",
            "..oWWWWWWo..",
            "..oMMMMMMo..",
            "..oMMMMMMo..",
            "...oooooo...",
            "............"
        }, 3, ch -> {
            if (ch == 'o') return Color.rgb(32, 22, 18);
            if (ch == 'C') return Color.rgb(214, 168, 96);
            if (ch == 'M') return main;
            if (ch == 'H') return hi;
            if (ch == 'W') return Color.rgb(252, 248, 236);
            return null;
        });
    }

    private static Image createSnackBagIcon(Color bagCol, Color stripeCol) {
        return renderPixelPattern(new String[] {
            ".oooooooooo.",
            ".oSSSSSSSSo.",
            "..oBBBBBBBo.",
            "..oBBWWBBBo.",
            "..oBWWWWBBo.",
            "..oBBWWBBBo.",
            "..oSSSSSSSSo",
            "..oBBBBBBBo.",
            ".oSSSSSSSSo.",
            ".oooooooooo.",
            "............",
            "............"
        }, 3, ch -> {
            if (ch == 'o') return Color.rgb(34, 22, 16);
            if (ch == 'B') return bagCol;
            if (ch == 'S') return stripeCol;
            if (ch == 'W') return Color.rgb(255, 248, 212);
            return null;
        });
    }

    private static Image createPopcornBoxIcon() {
        return renderPixelPattern(new String[] {
            "..oo.oo.oo..",
            ".oYYoYYoYYo.",
            "oYYYYYYYYYYo",
            ".oooooooooo.",
            ".oRWRWRWRWo.",
            ".oRWRWRWRWo.",
            "..oRWRWRWo..",
            "..oRWRWRWo..",
            "..oRWRWRWo..",
            "...oooooo...",
            "............",
            "............"
        }, 3, ch -> {
            if (ch == 'o') return Color.rgb(38, 20, 14);
            if (ch == 'Y') return Color.rgb(255, 224, 92);
            if (ch == 'R') return Color.rgb(220, 48, 42);
            if (ch == 'W') return Color.rgb(252, 248, 240);
            return null;
        });
    }

    private static Image createCheeseWheelIcon() {
        return renderPixelPattern(new String[] {
            "............",
            "...oooooo...",
            ".ooLLLLLLoo.",
            "oLLLLLLLLLLo",
            "oooooooooooo",
            "oYYDYYYYDYYo",
            "oYYYYYYYYYYo",
            "oYYYYDYYYYYo",
            ".oooooooooo.",
            "............",
            "............",
            "............"
        }, 3, ch -> {
            if (ch == 'o') return Color.rgb(44, 28, 12);
            if (ch == 'L') return Color.rgb(255, 236, 124);
            if (ch == 'Y') return Color.rgb(245, 192, 42);
            if (ch == 'D') return Color.rgb(198, 136, 22);
            return null;
        });
    }

    private static Image createRiceSackIcon() {
        return renderPixelPattern(new String[] {
            "...oooooo...",
            "..oLLLLLLo..",
            "...oRRRRo...",
            "..oSSSSSSo..",
            ".oSSGGGGSSo.",
            ".oSSGGGGSSo.",
            ".oSSSSSSSSo.",
            ".oSSSSSSSSo.",
            "..oooooooo..",
            "............",
            "............",
            "............"
        }, 3, ch -> {
            if (ch == 'o') return Color.rgb(42, 28, 16);
            if (ch == 'L') return Color.rgb(236, 214, 172);
            if (ch == 'S') return Color.rgb(212, 184, 136);
            if (ch == 'R') return Color.rgb(206, 48, 42);
            if (ch == 'G') return Color.rgb(86, 172, 68);
            return null;
        });
    }

    private static Image createOreIcon(Color ore, Color shine) {
        return renderPixelPattern(new String[] {
            "............",
            "...oooooo...",
            "..oRRRRRRo..",
            ".oRROSHRRRo.",
            "oRRROOORRRRo",
            "oRROSHRRRRRo",
            "oRRRRROORRRo",
            ".oRRRRRRRRo.",
            "..oooooooo..",
            "............",
            "............",
            "............"
        }, 3, ch -> {
            if (ch == 'o') return Color.rgb(28, 30, 36);
            if (ch == 'R') return Color.rgb(104, 112, 124);
            if (ch == 'O') return ore;
            if (ch == 'S' || ch == 'H') return shine;
            return null;
        });
    }

    private static Image createGemIcon() {
        return renderPixelPattern(new String[] {
            "............",
            "...oooooo...",
            "..oCCCCCCo..",
            ".oCWWCCCCCo.",
            "oCCWCCCCCCCo",
            ".oCCCCCCCCo.",
            "..oCCCCCCo..",
            "...oCCCCo...",
            "....oooo....",
            "............",
            "............",
            "............"
        }, 3, ch -> {
            if (ch == 'o') return Color.rgb(18, 42, 68);
            if (ch == 'C') return Color.rgb(56, 198, 252);
            if (ch == 'W') return Color.rgb(224, 250, 255);
            return null;
        });
    }

    private static Image createSprinklerIcon() {
        return renderPixelPattern(new String[] {
            "............",
            ".oooooooooo.",
            "oBBBBWWBBBBo",
            ".ooooYYoooo.",
            "....oYYo....",
            "....oYYo....",
            "....oYYo....",
            "..ooSSSSoo..",
            ".oSSSSSSSSo.",
            ".oooooooooo.",
            "............",
            "............"
        }, 3, ch -> {
            if (ch == 'o') return Color.rgb(24, 32, 42);
            if (ch == 'B') return Color.rgb(56, 189, 248);
            if (ch == 'W') return Color.rgb(224, 242, 254);
            if (ch == 'Y') return Color.rgb(250, 204, 21);
            if (ch == 'S') return Color.rgb(100, 116, 139);
            return null;
        });
    }

    private static Image createRoundFruitIcon(Color body, Color hi) {
        return renderPixelPattern(new String[] {
            ".....oo.....",
            "....oGGo....",
            "...oooooo...",
            "..oBBHHBBo..",
            ".oBBHBBBBBo.",
            ".oBBBBBBBBo.",
            ".oBBBBBBBBo.",
            "..oBBBBBBo..",
            "...oooooo...",
            "............",
            "............",
            "............"
        }, 3, ch -> {
            if (ch == 'o') return Color.rgb(38, 22, 14);
            if (ch == 'G') return Color.rgb(74, 182, 62);
            if (ch == 'B') return body;
            if (ch == 'H') return hi;
            return null;
        });
    }

    /** 4 giai đoạn cây ăn quả lâu năm (Mầm -> Cây non -> Cây tán lá lớn -> Cây sai trĩu quả). */
    private static Image[] createFruitTreeStages(Color fruitColor) {
        Image s0 = renderPixelPattern(new String[] {
            "................",
            "................",
            "................",
            ".......oo.......",
            "......oGGo......",
            ".....oGGLLo.....",
            "......oTTo......",
            "......oTTo......",
            ".....ooTToo.....",
            "................"
        }, 4, ch -> {
            if (ch == 'o') return Color.rgb(24, 42, 20);
            if (ch == 'G') return Color.rgb(62, 168, 56);
            if (ch == 'L') return Color.rgb(132, 224, 92);
            if (ch == 'T') return Color.rgb(132, 82, 40);
            return null;
        });
        Image s1 = renderPixelPattern(new String[] {
            "................",
            ".....oooooo.....",
            "....oGGLLGGo....",
            "...oGLLLLGGGo...",
            "....oGGGGGGo....",
            "......oTTo......",
            "......oTTo......",
            "......oTTo......",
            ".....ooTToo.....",
            "................"
        }, 4, ch -> {
            if (ch == 'o') return Color.rgb(24, 42, 20);
            if (ch == 'G') return Color.rgb(54, 158, 52);
            if (ch == 'L') return Color.rgb(122, 214, 84);
            if (ch == 'T') return Color.rgb(132, 82, 40);
            return null;
        });
        Image s2 = renderPixelPattern(new String[] {
            "....oooooooo....",
            "..ooGGLLLLGGoo..",
            ".oGGLLLLLLLLGGo.",
            ".oGLLLLGGLLLLGo.",
            "..oGGGGGGGGGGoo.",
            "....ooTTTTTo....",
            "......oTTTo.....",
            "......oTTTo.....",
            ".....ooTTToo....",
            "................"
        }, 4, ch -> {
            if (ch == 'o') return Color.rgb(22, 40, 18);
            if (ch == 'G') return Color.rgb(46, 148, 48);
            if (ch == 'L') return Color.rgb(106, 204, 76);
            if (ch == 'T') return Color.rgb(128, 76, 36);
            return null;
        });
        Image s3 = renderPixelPattern(new String[] {
            "....oooooooo....",
            "..ooGFFLLLGGoo..",
            ".oGGLFFLLLFFGGo.",
            ".oGLLGGGGFFLLGo.",
            "..oGGFFGGGGGGoo.",
            "....ooTTTTTo....",
            "......oTTTo.....",
            "......oTTTo.....",
            ".....ooTTToo....",
            "................"
        }, 4, ch -> {
            if (ch == 'o') return Color.rgb(22, 40, 18);
            if (ch == 'G') return Color.rgb(46, 148, 48);
            if (ch == 'L') return Color.rgb(106, 204, 76);
            if (ch == 'T') return Color.rgb(128, 76, 36);
            if (ch == 'F') return fruitColor;
            return null;
        });
        return new Image[] { s0, s1, s2, s3 };
    }

    /** Icon bình tưới nước pixel màu xanh dương nổi bật (24x24) để nhắc người chơi tưới cây. */
    private static Image createPixelWaterNeedIcon() {
        return renderPixelPattern(new String[] {
            "....oooo....",
            "...oBBBB....",
            "..oB...oo.oo",
            ".oBoooooooLo",
            ".oBBLBBBBBo.",
            ".oBBLLBBBo..",
            ".oBBLBBBBBo.",
            ".oBBBBBBBDo.",
            "..oooooooo..",
            "...........W",
            "..........WW",
            "...........W"
        }, 2, ch -> {
            if (ch == 'o') return Color.rgb(18, 48, 86);
            if (ch == 'B') return Color.rgb(46, 172, 255);
            if (ch == 'L') return Color.rgb(168, 232, 255);
            if (ch == 'D') return Color.rgb(24, 118, 206);
            if (ch == 'W') return Color.rgb(122, 224, 255);
            return null;
        });
    }

    /** Ô đất luống chưa cuốc (UNTILLED): đất tơi ấm tự nhiên, có hạt đất & độ sâu nhẹ, khớp khung luống viền đất nhô. */
    private static Image createUnplowedBedTile() {
        return renderPixelPattern(new String[] {
            "dLLLLdLLLLdLLLLd",
            "LLsLLLLLLdLLLLsL",
            "LLLLLdLLLLLLsLLL",
            "LdLLLLLLsLLLLdLL",
            "LLLLsLLLLLLdLLLL",
            "LLdLLLLdLLLLLLsL",
            "LLLLLLsLLLLdLLLL",
            "dLLsLLLLLLsLLLdL",
            "LLLLLLdLLLLLLLLL",
            "LLdLLLLLLsLLdLLL",
            "LLLLsLLLLLLLLsLL",
            "LsLLLLdLLLLdLLLL",
            "LLLLLLLLsLLLLLLd",
            "LLdLLsLLLLLLsLLL",
            "LLLLLLLLdLLLLdLL",
            "dLLsLLLLLLdLLLLd"
        }, 4, ch -> {
            if (ch == 'L') return Color.rgb(168, 118, 72);
            if (ch == 's') return Color.rgb(186, 136, 86);
            if (ch == 'd') return Color.rgb(138, 90, 50);
            return null;
        });
    }

    /**
     * Ô đất ĐÃ CUỐC (TILLED) tơi xốp giàu dinh dưỡng, rãnh cày tự nhiên:
     * - wet=false (Khô): đất mùn nâu sẫm ấm, hạt đất tơi nổi rõ.
     * - wet=true  (Ướt): đất ẩm đen nâu sâu (~30% tối hơn), bóng ẩm rõ rệt.
     */
    private static Image createTilledSoilTile(boolean wet) {
        Color ridge  = wet ? Color.rgb(86, 48, 22)  : Color.rgb(126, 74, 36);
        Color mid    = wet ? Color.rgb(70, 38, 16)  : Color.rgb(106, 60, 28);
        Color furrow = wet ? Color.rgb(48, 24, 10)  : Color.rgb(78, 42, 18);
        Color speck  = wet ? Color.rgb(104, 62, 32) : Color.rgb(148, 92, 48);

        return renderPixelPattern(new String[] {
            "MRRRsRRRRMRRsRRM",
            "MMMMMMMMMMMMMMMM",
            "MFFFFFFFFFFFFFFM",
            "RRsRRRRRRRRRsRRR",
            "MMMMMMsMMMMMMMMM",
            "FFFFFFFFFFFFFFFF",
            "RRRRRsRRRRRsRRRR",
            "MMMMMMMMMMsMMMMM",
            "FFFFFFFFFFFFFFFF",
            "RRRsRRRRRRRRRRsR",
            "MMMsMMMMMMMMMMMM",
            "FFFFFFFFFFFFFFFF",
            "RRRRRRRsRRRRRsRR",
            "MMMMMMMMMMMMMMMM",
            "MFFFFFFFFFFFFFFM",
            "MRRsRRRRMRRRsRRM"
        }, 4, ch -> {
            if (ch == 'R') return ridge;
            if (ch == 'M') return mid;
            if (ch == 'F') return furrow;
            if (ch == 's') return speck;
            return null;
        });
    }

    private static Image renderPixelPattern(String[] art, int scale, java.util.function.Function<Character, Color> palette) {
        int h = art.length;
        int w = art[0].length();
        WritableImage img = new WritableImage(w * scale, h * scale);
        PixelWriter pw = img.getPixelWriter();
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                Color c = palette.apply(art[y].charAt(x));
                if (c != null) {
                    for (int dy = 0; dy < scale; dy++) {
                        for (int dx = 0; dx < scale; dx++) {
                            pw.setColor(x * scale + dx, y * scale + dy, c);
                        }
                    }
                }
            }
        }
        return img;
    }

    // HÀM LOAD ẢNH PIXEL SẮC NÉT (smooth = false -> giữ cạnh pixel rõ ràng, không bao giờ mờ nhòe)
    private static Image safeLoadPixelImage(String path, double width, double height) {
        java.net.URL url = Assets.class.getResource(path);
        if (url == null) {
            System.err.println("LỖI MẤT FILE: Không tìm thấy ảnh tại -> " + path);
            return null;
        }
        return new Image(url.toExternalForm(), width, height, true, false);
    }

    /** Cắt ảnh macro-tile 128x128 thành lưới 2x2 các ô 64x64 mượt mà không lặp ô đơn. */
    private static Image[][] sliceMacroTile2x2(Image macro, int tileSize) {
        if (macro == null || macro.getPixelReader() == null) return null;
        int mw = (int) macro.getWidth();
        int mh = (int) macro.getHeight();
        if (mw < tileSize * 2 || mh < tileSize * 2) {
            return new Image[][] { { macro, macro }, { macro, macro } };
        }
        javafx.scene.image.PixelReader pr = macro.getPixelReader();
        Image[][] quads = new Image[2][2];
        for (int qr = 0; qr < 2; qr++) {
            for (int qc = 0; qc < 2; qc++) {
                WritableImage sub = new WritableImage(tileSize, tileSize);
                PixelWriter pw = sub.getPixelWriter();
                int ox = qc * tileSize;
                int oy = qr * tileSize;
                for (int y = 0; y < tileSize; y++) {
                    for (int x = 0; x < tileSize; x++) {
                        pw.setArgb(x, y, pr.getArgb(ox + x, oy + y));
                    }
                }
                quads[qr][qc] = sub;
            }
        }
        return quads;
    }

    /** Chọn tile cỏ tự nhiên theo hash cố định (col, row): ~20% cỏ hoa/bụi nhỏ, ~80% cỏ cơ bản (dùng macro-tile 2x2). */
    public static Image getGrassTileFor(int col, int row) {
        boolean isDetail = Math.floorMod(col * 31 + row * 17, 100) < 20;
        int qr = row & 1;
        int qc = col & 1;
        if (isDetail && TILE_GRASS_DETAIL_QUAD != null) return TILE_GRASS_DETAIL_QUAD[qr][qc];
        if (TILE_GRASS_BASE_QUAD != null) return TILE_GRASS_BASE_QUAD[qr][qc];
        if (isDetail && TILE_GRASS_DETAIL != null) return TILE_GRASS_DETAIL;
        if (TILE_GRASS_BASE != null) return TILE_GRASS_BASE;
        return GRASS_TILE;
    }

    /** Kiểm tra một gid TMX có thuộc mạng lưới đường đi (PATH) hay không. */
    public static boolean isRoadGid(int gid) {
        return (gid >= 5 && gid <= 10) || (gid >= 13 && gid <= 22);
    }

    /** Quy hoạch đường chính lát đá (Stone path) vs đường nhánh/lối nông thôn đất nện (Earth road). */
    public static boolean isMainStoneRoad(int row, int col, int gid) {
        if (!isRoadGid(gid)) return false;
        // 1) Đại lộ ngang chính trước nhà chính / cối xay gió / cửa hàng (hàng 12..14)
        if (row >= 12 && row <= 14) return true;
        // 2) Đại lộ Bắc - Nam trung tâm thẳng tắp qua cầu (cột 17..20)
        if (col >= 17 && col <= 20) return true;
        // 3) Các quảng trường đối xứng: Ngã tư trung tâm (11..15), Hai đầu cầu (29..39), Ngã tư Nam (43..46)
        if (col >= 16 && col <= 21 && ((row >= 11 && row <= 15) || (row >= 29 && row <= 39) || (row >= 43 && row <= 46))) return true;
        // 4) Đại lộ khu Nam nối Hồ bơi & Casino (hàng 44..45, cột 3..36)
        if (row >= 44 && row <= 45 && col >= 3 && col <= 36) return true;
        // Còn lại: lối rừng Tây-Bắc (7..8), lối trại Đông-Bắc (24..25), sân cổng ruộng (15..16), lối nhà dưới (15..16),
        // đại lộ đất chuồng thú & nhà kho (22..23 & hàng 22..23 cột 22..37), cổng vườn cây ăn quả (9..10), lối hầm mỏ (24..26) -> Đường đất nện!
        return false;
    }

    // Biên dạng răng cưa pixel-art 2px (4..10px) để viền cỏ ôm tự nhiên vào mép đường lát đá & đường đất (thuần 2D pixel, không blur)
    private static final int[] ROAD_GRASS_EDGE_PROFILE = {
        6,6,8,8,6,6,4,4,6,6,8,8,10,10,8,8,6,6,4,4,6,6,8,8,6,6,4,4,6,6,8,8,
        8,8,6,6,4,4,6,6,8,8,6,6,4,4,6,6,10,10,8,8,6,6,4,4,6,6,8,8,6,6,6,6
    };

    /**
     * Sinh & cache tile đường 64x64 (lát đá hoặc đất nện) có bo mép cỏ pixel-art 2D tự nhiên theo 8 ô lân cận
     * và chuyển tiếp mềm tại giao lộ đường đá <-> đường đất.
     */
    public static Image getAutotiledRoadTile(
            int col, int row, boolean useStone,
            boolean grassN, boolean grassS, boolean grassW, boolean grassE,
            boolean grassNW, boolean grassNE, boolean grassSW, boolean grassSE,
            boolean otherRoadN, boolean otherRoadS, boolean otherRoadW, boolean otherRoadE) {
        int qr = row & 1;
        int qc = col & 1;
        Image baseImg = useStone
                ? (TILE_STONE_PATH_QUAD != null ? TILE_STONE_PATH_QUAD[qr][qc] : TILE_STONE_PATH)
                : (TILE_ROAD_EARTH_QUAD != null ? TILE_ROAD_EARTH_QUAD[qr][qc] : TILE_ROAD_EARTH);
        if (baseImg == null || baseImg.getPixelReader() == null) return baseImg;

        boolean hasEdge = grassN || grassS || grassW || grassE
                || grassNW || grassNE || grassSW || grassSE
                || otherRoadN || otherRoadS || otherRoadW || otherRoadE;
        if (!hasEdge) {
            return baseImg;
        }

        boolean detailGrass = Math.floorMod(col * 31 + row * 17, 100) < 20;
        long mask = 0L;
        if (useStone)    mask |= 1L << 0;
        if (detailGrass) mask |= 1L << 1;
        mask |= ((long) qr) << 2;
        mask |= ((long) qc) << 3;
        if (grassN)      mask |= 1L << 4;
        if (grassS)      mask |= 1L << 5;
        if (grassW)      mask |= 1L << 6;
        if (grassE)      mask |= 1L << 7;
        if (grassNW)     mask |= 1L << 8;
        if (grassNE)     mask |= 1L << 9;
        if (grassSW)     mask |= 1L << 10;
        if (grassSE)     mask |= 1L << 11;
        if (otherRoadN)  mask |= 1L << 12;
        if (otherRoadS)  mask |= 1L << 13;
        if (otherRoadW)  mask |= 1L << 14;
        if (otherRoadE)  mask |= 1L << 15;

        Image cached = ROAD_AUTOTILE_CACHE.get(mask);
        if (cached != null) return cached;

        Image grassImg = getGrassTileFor(col, row);
        Image otherImg = useStone
                ? (TILE_ROAD_EARTH_QUAD != null ? TILE_ROAD_EARTH_QUAD[qr][qc] : TILE_ROAD_EARTH)
                : (TILE_STONE_PATH_QUAD != null ? TILE_STONE_PATH_QUAD[qr][qc] : TILE_STONE_PATH);
        if (grassImg == null || grassImg.getPixelReader() == null) return baseImg;

        int s = utils.Constant.CELL_SIZE;
        javafx.scene.image.PixelReader bp = baseImg.getPixelReader();
        javafx.scene.image.PixelReader gp = grassImg.getPixelReader();
        javafx.scene.image.PixelReader op = (otherImg != null) ? otherImg.getPixelReader() : null;
        WritableImage out = new WritableImage(s, s);
        PixelWriter pw = out.getPixelWriter();

        int curbR = useStone ? 82  : 126;
        int curbG = useStone ? 68  : 102;
        int curbB = useStone ? 52  : 70;
        int pOffX = (qc == 1) ? 13 : 0;
        int pOffY = (qr == 1) ? 19 : 0;

        for (int y = 0; y < s; y++) {
            for (int x = 0; x < s; x++) {
                boolean inGrass = false;
                boolean isCurb = false;
                if (grassN) {
                    int d = ROAD_GRASS_EDGE_PROFILE[(x + pOffX) & 63];
                    if (y < d) inGrass = true;
                    else if (y < d + 2) isCurb = true;
                }
                if (grassS) {
                    int d = ROAD_GRASS_EDGE_PROFILE[(x + pOffX + 11) & 63];
                    if (y >= s - d) inGrass = true;
                    else if (y >= s - d - 2) isCurb = true;
                }
                if (grassW) {
                    int d = ROAD_GRASS_EDGE_PROFILE[(y + pOffY) & 63];
                    if (x < d) inGrass = true;
                    else if (x < d + 2) isCurb = true;
                }
                if (grassE) {
                    int d = ROAD_GRASS_EDGE_PROFILE[(y + pOffY + 11) & 63];
                    if (x >= s - d) inGrass = true;
                    else if (x >= s - d - 2) isCurb = true;
                }
                // Bo tròn góc ngoài pixel-art khi 2 cạnh kề đều là cỏ
                if (grassN && grassW && x < 18 && y < 18 && ((18 - x) * (18 - x) + (18 - y) * (18 - y) > 196)) inGrass = true;
                if (grassN && grassE && x >= s - 18 && y < 18 && ((x - (s - 19)) * (x - (s - 19)) + (18 - y) * (18 - y) > 196)) inGrass = true;
                if (grassS && grassW && x < 18 && y >= s - 18 && ((18 - x) * (18 - x) + (y - (s - 19)) * (y - (s - 19)) > 196)) inGrass = true;
                if (grassS && grassE && x >= s - 18 && y >= s - 18 && ((x - (s - 19)) * (x - (s - 19)) + (y - (s - 19)) * (y - (s - 19)) > 196)) inGrass = true;

                // Bo nhẹ góc trong tại các ngã ba / ngã tư
                if (grassNW && (x * x + y * y < 64)) inGrass = true;
                if (grassNE && ((s - 1 - x) * (s - 1 - x) + y * y < 64)) inGrass = true;
                if (grassSW && (x * x + (s - 1 - y) * (s - 1 - y) < 64)) inGrass = true;
                if (grassSE && ((s - 1 - x) * (s - 1 - x) + (s - 1 - y) * (s - 1 - y) < 64)) inGrass = true;

                if (inGrass) {
                    pw.setArgb(x, y, gp.getArgb(x, y));
                } else {
                    // Chuyển tiếp răng cưa tự nhiên giữa đường lát đá chính <-> đường đất nhánh
                    boolean useOther = false;
                    if (op != null && !useStone) {
                        if (otherRoadN && y < (ROAD_GRASS_EDGE_PROFILE[(x + pOffX + 5) & 63] / 2 + 2)) useOther = true;
                        if (otherRoadS && y >= s - (ROAD_GRASS_EDGE_PROFILE[(x + pOffX + 9) & 63] / 2 + 2)) useOther = true;
                        if (otherRoadW && x < (ROAD_GRASS_EDGE_PROFILE[(y + pOffY + 5) & 63] / 2 + 2)) useOther = true;
                        if (otherRoadE && x >= s - (ROAD_GRASS_EDGE_PROFILE[(y + pOffY + 9) & 63] / 2 + 2)) useOther = true;
                    }
                    int argb = useOther ? op.getArgb(x, y) : bp.getArgb(x, y);
                    if (isCurb) {
                        int br = (argb >>> 16) & 0xFF;
                        int bg = (argb >>> 8) & 0xFF;
                        int bb = argb & 0xFF;
                        int nr = (br * 2 + curbR) / 3;
                        int ng = (bg * 2 + curbG) / 3;
                        int nb = (bb * 2 + curbB) / 3;
                        argb = 0xFF000000 | (nr << 16) | (ng << 8) | nb;
                    }
                    pw.setArgb(x, y, argb);
                }
            }
        }
        ROAD_AUTOTILE_CACHE.put(mask, out);
        return out;
    }

    /** Trả về ảnh mới đã tách nền trắng + auto-crop cho các object TMX cần thay thế (null nếu giữ sprite cũ). */
    public static Image getNewObjectOverride(String objName) {
        if (objName == null || objName.isEmpty()) return null;
        String k = objName.toLowerCase();
        switch (k) {
            case "rock_large":     return OBJ_ROCK_LARGE_ROUND;
            case "rock_small":     return OBJ_ROCK_TALL_OVAL;
            case "signpost_right": return OBJ_SIGNPOST_WOOD_RIGHT;
            case "bush1":
            case "bush2":
            case "bush3":
            case "bush4":
            case "bush5":
            case "bush6":          return OBJ_BUSH_GREEN;
            case "rock_cracked":
            case "rock_flat":      return OBJ_ROCK_FLAT_ANGULAR;
            case "garden_bed_v":   return OBJ_PLANTER_PUMPKINS;
            case "crate1":         return OBJ_WOOD_BLOCK_1;
            case "crate2":
            case "crate3":         return OBJ_WOOD_BLOCK_2;
            case "farm_hoe":       return OBJ_POST_IRON_HOOK;
            case "wood_plank":     return OBJ_WOOD_PLANK_ANGLED;
            case "water_trough":   return OBJ_WATER_TROUGH_WOOD;
            case "farm_rake":      return OBJ_TOOL_HAMMER_RUSTIC;
            case "farm_shovel":    return OBJ_TOOL_SHOVEL_IRON;
            case "pebble1":
            case "pebble2":        return OBJ_ROCK_SMALL_ROUND;
            case "stump":          return OBJ_TREE_STUMP;
            case "log_diag":       return OBJ_FALLEN_LOG_DIAGONAL;
            case "log":            return OBJ_FALLEN_LOG_HORIZONTAL;
            case "campfire_off":   return OBJ_CAMPFIRE_PIT_UNLIT;
            case "signpost_left":  return OBJ_SIGNPOST_WOOD_LEFT;
            case "mine_entrance":            return MINE_ENTRANCE;
            case "mine_ground_slab_wide":    return MINE_STONE_SLAB_WIDE;
            case "mine_ground_slab_pebbles": return MINE_STONE_SLAB_PEBBLES;
            case "mine_ground_flags_1":      return MINE_STONE_FLAGS_1;
            case "mine_ground_flags_2":      return MINE_STONE_FLAGS_2;
            case "mine_ground_flags_3":      return MINE_STONE_FLAGS_3;
            case "mine_ground_flags_4":      return MINE_STONE_FLAGS_4;
            case "mine_ground_pebbles":      return MINE_STONE_PEBBLES;
            case "mine_ground_cracked_dark": return MINE_STONE_CRACKED_DARK;
            case "mine_ground_scatter":      return MINE_STONE_SCATTER;
            case "mine_decor_mound_low":     return MINE_STONE_MOUND_LOW;
            case "mine_cart":                return MINE_CART;
            default:                         return null;
        }
    }

    /** Load PNG nền trắng, lọc toàn bộ pixel trắng/gần trắng (r,g,b > 240) sang trong suốt (0x00000000) và auto-crop sát viền. */
    public static Image loadSpriteStripWhiteBg(String path) {
        return loadSpriteStripWhiteBg(path, 0.0);
    }

    /** Load PNG nền trắng, khử nền + auto-crop + thêm viền pixel 2D phẳng sát cạnh đáy (groundThresholdRatio: 0.0 = toàn bộ đáy, 0.72 = chỉ chân cọc đứng). */
    public static Image loadSpriteStripWhiteBg(String path, double groundThresholdRatio) {
        Image raw = safeLoadPixelImage(path, 0, 0);
        if (raw == null || raw.getPixelReader() == null) return null;
        int w = (int) raw.getWidth();
        int h = (int) raw.getHeight();
        return stripWhiteBgAndCrop(raw.getPixelReader(), 0, 0, w, h, groundThresholdRatio);
    }

    /** Load PNG nền trắng chỉ flood-fill tách nền từ 4 mép ngoài (giữ nguyên chi tiết trắng bên trong như chai sữa) + auto-crop. */
    public static Image loadSpriteStripOuterWhiteBg(String path) {
        Image raw = safeLoadPixelImage(path, 0, 0);
        if (raw == null || raw.getPixelReader() == null) return null;
        int w = (int) raw.getWidth();
        int h = (int) raw.getHeight();
        javafx.scene.image.PixelReader reader = raw.getPixelReader();
        int[] pixels = new int[w * h];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                pixels[y * w + x] = reader.getArgb(x, y);
            }
        }
        boolean[] visited = new boolean[w * h];
        int[] queue = new int[w * h];
        int qHead = 0, qTail = 0;
        for (int x = 0; x < w; x++) {
            int t = x, b = (h - 1) * w + x;
            if (isNearWhiteArgb(pixels[t], 222)) { visited[t] = true; queue[qTail++] = t; }
            if (!visited[b] && isNearWhiteArgb(pixels[b], 222)) { visited[b] = true; queue[qTail++] = b; }
        }
        for (int y = 0; y < h; y++) {
            int l = y * w, r = y * w + (w - 1);
            if (!visited[l] && isNearWhiteArgb(pixels[l], 222)) { visited[l] = true; queue[qTail++] = l; }
            if (!visited[r] && isNearWhiteArgb(pixels[r], 222)) { visited[r] = true; queue[qTail++] = r; }
        }
        while (qHead < qTail) {
            int idx = queue[qHead++];
            pixels[idx] = 0x00000000;
            int cx = idx % w, cy = idx / w;
            if (cx > 0 && !visited[idx - 1] && isNearWhiteArgb(pixels[idx - 1], 222)) { visited[idx - 1] = true; queue[qTail++] = idx - 1; }
            if (cx + 1 < w && !visited[idx + 1] && isNearWhiteArgb(pixels[idx + 1], 222)) { visited[idx + 1] = true; queue[qTail++] = idx + 1; }
            if (cy > 0 && !visited[idx - w] && isNearWhiteArgb(pixels[idx - w], 222)) { visited[idx - w] = true; queue[qTail++] = idx - w; }
            if (cy + 1 < h && !visited[idx + w] && isNearWhiteArgb(pixels[idx + w], 222)) { visited[idx + w] = true; queue[qTail++] = idx + w; }
        }
        int minX = w, minY = h, maxX = -1, maxY = -1;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                if ((pixels[y * w + x] >>> 24) != 0) {
                    if (x < minX) minX = x;
                    if (x > maxX) maxX = x;
                    if (y < minY) minY = y;
                    if (y > maxY) maxY = y;
                }
            }
        }
        if (maxX < minX || maxY < minY) return null;
        int cw = maxX - minX + 1, ch = maxY - minY + 1;
        WritableImage out = new WritableImage(cw, ch);
        PixelWriter pw = out.getPixelWriter();
        for (int y = 0; y < ch; y++) {
            for (int x = 0; x < cw; x++) {
                pw.setArgb(x, y, pixels[(minY + y) * w + (minX + x)]);
            }
        }
        return out;
    }

    /** Tự động cắt đôi ảnh cặp thùng gỗ (trái / phải), khử nền trắng & auto-crop độc lập từng sprite. */
    public static Image[] loadSplitPairStripWhiteBg(String path) {
        Image raw = safeLoadPixelImage(path, 0, 0);
        if (raw == null || raw.getPixelReader() == null) return null;
        int w = (int) raw.getWidth();
        int h = (int) raw.getHeight();
        int midX = w / 2;
        Image left  = stripWhiteBgAndCrop(raw.getPixelReader(), 0, 0, midX, h, 0.0);
        Image right = stripWhiteBgAndCrop(raw.getPixelReader(), midX, 0, w - midX, h, 0.0);
        return new Image[] { left, right };
    }

    private static boolean isNearWhiteArgb(int argb, int threshold) {
        int a = (argb >>> 24) & 0xFF;
        if (a == 0) return true;
        int r = (argb >>> 16) & 0xFF;
        int g = (argb >>> 8) & 0xFF;
        int b = argb & 0xFF;
        return r > threshold && g > threshold && b > threshold;
    }

    private static Image stripWhiteBgAndCrop(javafx.scene.image.PixelReader reader, int startX, int startY, int w, int h, double groundThresholdRatio) {
        if (reader == null || w <= 0 || h <= 0) return null;
        int[] pixels = new int[w * h];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                int argb = reader.getArgb(startX + x, startY + y);
                // Bước 1: lọc trực tiếp các pixel trắng & gần trắng (r,g,b > 240) thành trong suốt hoàn toàn
                pixels[y * w + x] = isNearWhiteArgb(argb, 240) ? 0x00000000 : argb;
            }
        }
        // Bước 2: flood-fill từ 4 mép ảnh để khử thêm viền trắng mờ (r,g,b > 222) quanh rìa object
        boolean[] visited = new boolean[w * h];
        int[] queue = new int[w * h];
        int qHead = 0, qTail = 0;
        for (int x = 0; x < w; x++) {
            int topIdx = x;
            int botIdx = (h - 1) * w + x;
            if (isNearWhiteArgb(pixels[topIdx], 222)) { visited[topIdx] = true; queue[qTail++] = topIdx; }
            if (!visited[botIdx] && isNearWhiteArgb(pixels[botIdx], 222)) { visited[botIdx] = true; queue[qTail++] = botIdx; }
        }
        for (int y = 0; y < h; y++) {
            int lIdx = y * w;
            int rIdx = y * w + (w - 1);
            if (!visited[lIdx] && isNearWhiteArgb(pixels[lIdx], 222)) { visited[lIdx] = true; queue[qTail++] = lIdx; }
            if (!visited[rIdx] && isNearWhiteArgb(pixels[rIdx], 222)) { visited[rIdx] = true; queue[qTail++] = rIdx; }
        }
        while (qHead < qTail) {
            int idx = queue[qHead++];
            pixels[idx] = 0x00000000;
            int cx = idx % w;
            int cy = idx / w;
            if (cx > 0) {
                int n = idx - 1;
                if (!visited[n] && isNearWhiteArgb(pixels[n], 222)) { visited[n] = true; queue[qTail++] = n; }
            }
            if (cx + 1 < w) {
                int n = idx + 1;
                if (!visited[n] && isNearWhiteArgb(pixels[n], 222)) { visited[n] = true; queue[qTail++] = n; }
            }
            if (cy > 0) {
                int n = idx - w;
                if (!visited[n] && isNearWhiteArgb(pixels[n], 222)) { visited[n] = true; queue[qTail++] = n; }
            }
            if (cy + 1 < h) {
                int n = idx + w;
                if (!visited[n] && isNearWhiteArgb(pixels[n], 222)) { visited[n] = true; queue[qTail++] = n; }
            }
        }
        // Bước 3: Auto-crop sát bounding box các pixel không trong suốt
        int minX = w, minY = h, maxX = -1, maxY = -1;
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                if ((pixels[y * w + x] >>> 24) != 0) {
                    if (x < minX) minX = x;
                    if (x > maxX) maxX = x;
                    if (y < minY) minY = y;
                    if (y > maxY) maxY = y;
                }
            }
        }
        if (maxX < minX || maxY < minY) return null;
        int cw = maxX - minX + 1;
        int ch = maxY - minY + 1;
        // Bước 4: Thêm viền tiếp đất 2D pixel phẳng (bỏ qua nếu groundThresholdRatio < 0, ví dụ logo UI)
        boolean addGroundSeam = groundThresholdRatio >= 0.0;
        int padB = addGroundSeam ? Math.max(4, Math.min(8, ch / 24)) : 0;
        WritableImage out = new WritableImage(cw, ch + padB);
        PixelWriter pw = out.getPixelWriter();
        for (int y = 0; y < ch; y++) {
            for (int x = 0; x < cw; x++) {
                pw.setArgb(x, y, pixels[(minY + y) * w + (minX + x)]);
            }
        }
        if (!addGroundSeam) {
            return out;
        }
        int minGroundY = (int) Math.floor(ch * Math.max(0.0, Math.min(0.95, groundThresholdRatio)));
        int halfPad = Math.max(1, padB / 2);
        final int contactInnerArgb = 0x5E121E0C; // Viền pixel 2D phẳng sát đáy (tối nhẹ theo nền cỏ/đất)
        final int contactOuterArgb = 0x2C121E0C; // Bước mờ 1px cuối cho mịn cạnh 2D
        for (int x = 2; x < cw - 2; x++) {
            int botY = -1;
            for (int y = ch - 1; y >= 0; y--) {
                if ((pixels[(minY + y) * w + (minX + x)] >>> 24) != 0) {
                    botY = y;
                    break;
                }
            }
            if (botY >= minGroundY) {
                for (int dy = 1; dy <= padB; dy++) {
                    int ny = botY + dy;
                    if (ny >= ch + padB) break;
                    // Chỉ tô vào ô trong suốt ngay dưới cạnh đáy
                    if (ny < ch && (pixels[(minY + ny) * w + (minX + x)] >>> 24) != 0) break;
                    pw.setArgb(x, ny, (dy <= halfPad) ? contactInnerArgb : contactOuterArgb);
                }
            }
        }
        return out;
    }

    // HÀM LOAD ẢNH AN TOÀN (Sẽ báo chính xác file nào bị thiếu)
    private static Image safeLoadImage(String path) {
        InputStream stream = Assets.class.getResourceAsStream(path);
        if (stream == null) {
            System.err.println("LỖI MẤT FILE: Không tìm thấy ảnh tại -> " + path);
            return null; // Trả về null để game không văng, giúp bạn xem được Terminal
        }
        return new Image(stream);
    }

    private static void loadShopIcon(String name) {
        SHOP_ICONS.put(name.toLowerCase(), safeLoadPixelImage("/view/assets/shop/" + name + ".png", 64, 64));
    }

    public static Image getShopIcon(String key) {
        return SHOP_ICONS.get(key);
    }
    
    public static Image getShopIcon(Item item) {
        String key = ItemAssetRegistry.getKey(item);
        Image icon = getShopIcon(key);
        if (icon != null) {
            return icon;
        }
        if (item instanceof model.game_item.AnimalFeedItem) {
            return SEED_ICON != null ? SEED_ICON : FERTILIZER_ICON;
        }
        if (item instanceof model.game_item.Seed) {
            return SEED_ICON;
        }
        return null;
    }

    // LOAD IMAGE (Hàm cũ)
    private static Image loadImage(String path) {
        return new Image(Assets.class.getResourceAsStream(path));
    }

    private static Image[] loadNpcFrames(String npcPrefix, String kind, int count, Image fallback) {
        Image[] arr = new Image[count];
        for (int i = 0; i < count; i++) {
            Image loaded = safeLoadPixelImage("/view/assets/npcs/" + npcPrefix + "_" + kind + "_" + i + ".png", 108, 108);
            arr[i] = (loaded != null) ? loaded : fallback;
        }
        return arr;
    }

    private static Image[] loadCropStages(String cropPrefix) {
        Image[] arr = new Image[4];
        for (int i = 0; i < 4; i++) {
            arr[i] = safeLoadPixelImage("/view/assets/crops/" + cropPrefix + "_" + i + ".png", 96, 96);
        }
        return arr;
    }

    /**
     * Đọc trực tiếp Sprite Sheet 4 giai đoạn Cây Ăn Quả (nền magenta #FF00FF hoặc trong suốt, smooth = false),
     * khử nền magenta + viền hồng + watermark góc dưới phải, tự tách chuẩn 4 giai đoạn (0..3) và crop sát từng cây.
     */
    private static Image[] loadFruitTreeStagesFromSheet(String[] candidateFileNames, String fallbackPrefix) {
        Image sheet = null;
        for (String name : candidateFileNames) {
            if (name == null || name.isEmpty()) continue;
            // 1. Thử nạp từ classpath (hỗ trợ cả đường dẫn resource '/view/assets/...' lẫn tên file gốc)
            try {
                String resPath = name.startsWith("/") ? name : ("/" + name);
                java.net.URL url = Assets.class.getResource(resPath);
                if (url != null) {
                    Image img = new Image(url.toExternalForm(), 688, 384, true, false);
                    if (!img.isError() && img.getWidth() >= 32 && img.getHeight() >= 16) {
                        sheet = img;
                        break;
                    }
                }
            } catch (Exception ignored) {}
            // 2. Thử nạp trực tiếp từ filesystem (khi chạy dev chưa sync resource)
            try {
                String relPath = name.startsWith("/") ? name.substring(1) : name;
                java.io.File f = new java.io.File(relPath);
                if (f.isFile()) {
                    Image img = new Image(f.toURI().toString(), 688, 384, true, false);
                    if (!img.isError() && img.getWidth() >= 32 && img.getHeight() >= 16) {
                        sheet = img;
                        break;
                    }
                }
            } catch (Exception ignored) {}
        }

        if (sheet != null && sheet.getPixelReader() != null) {
            Image[] sliced = sliceFourFruitTreeStages(sheet);
            if (sliced != null) return sliced;
        }

        // Fallback an toàn nếu thiếu file sheet
        Image[] fb = new Image[4];
        for (int i = 0; i < 4; i++) {
            fb[i] = safeLoadPixelImage(fallbackPrefix + i + ".png", 128, 128);
        }
        return fb;
    }

    private static boolean isMagentaChromaKey(int argb) {
        int a = (argb >>> 24) & 0xFF;
        if (a <= 20) return true;
        int r = (argb >>> 16) & 0xFF;
        int g = (argb >>> 8) & 0xFF;
        int b = argb & 0xFF;
        return (r > 165 && b > 165 && g < 115 && (r - g) > 85 && (b - g) > 85);
    }

    private static Image[] sliceFourFruitTreeStages(Image sheet) {
        int w = (int) sheet.getWidth();
        int h = (int) sheet.getHeight();
        if (w < 16 || h < 16) return null;
        javafx.scene.image.PixelReader pr = sheet.getPixelReader();

        int[] pixels = new int[w * h];
        boolean[] fg = new boolean[w * h];
        int wmCutX = w - Math.max(24, w / 14);
        int wmCutY = h - Math.max(24, h / 9);

        for (int y = 0; y < h; y++) {
            int rowOff = y * w;
            for (int x = 0; x < w; x++) {
                int argb = pr.getArgb(x, y);
                if (x >= wmCutX && y >= wmCutY) {
                    pixels[rowOff + x] = 0;
                    continue;
                }
                if (isMagentaChromaKey(argb)) {
                    pixels[rowOff + x] = 0;
                } else {
                    pixels[rowOff + x] = argb;
                    fg[rowOff + x] = true;
                }
            }
        }

        // Khử nhẹ viền hồng (1px anti-alias halo) tiếp giáp nền magenta
        for (int y = 1; y < h - 1; y++) {
            int rowOff = y * w;
            for (int x = 1; x < w - 1; x++) {
                int idx = rowOff + x;
                if (!fg[idx]) continue;
                if (!fg[idx - 1] || !fg[idx + 1] || !fg[idx - w] || !fg[idx + w]) {
                    int argb = pixels[idx];
                    int r = (argb >>> 16) & 0xFF;
                    int g = (argb >>> 8) & 0xFF;
                    int b = argb & 0xFF;
                    if (r > 130 && b > 130 && (r - g) > 45 && (b - g) > 45) {
                        pixels[idx] = 0;
                        fg[idx] = false;
                    }
                }
            }
        }

        // Tách 4 cây bằng BFS 4-láng giềng (xử lý hoàn hảo cả trường hợp tán lá hơi chồng theo trục X như cây dừa)
        int[] compId = new int[w * h];
        int[] queue = new int[w * h];
        java.util.List<int[]> comps = new java.util.ArrayList<>(); // {id, minX, minY, maxX, maxY, count}
        int nextId = 1;
        for (int y = 0; y < h; y++) {
            int rowOff = y * w;
            for (int x = 0; x < w; x++) {
                int start = rowOff + x;
                if (!fg[start] || compId[start] != 0) continue;
                int id = nextId++;
                int head = 0, tail = 0;
                queue[tail++] = start;
                compId[start] = id;
                int minX = x, maxX = x, minY = y, maxY = y, count = 0;
                while (head < tail) {
                    int cur = queue[head++];
                    int cx = cur % w;
                    int cy = cur / w;
                    count++;
                    if (cx < minX) minX = cx;
                    if (cx > maxX) maxX = cx;
                    if (cy < minY) minY = cy;
                    if (cy > maxY) maxY = cy;
                    if (cx + 1 < w) {
                        int n = cur + 1;
                        if (fg[n] && compId[n] == 0) { compId[n] = id; queue[tail++] = n; }
                    }
                    if (cx - 1 >= 0) {
                        int n = cur - 1;
                        if (fg[n] && compId[n] == 0) { compId[n] = id; queue[tail++] = n; }
                    }
                    if (cy + 1 < h) {
                        int n = cur + w;
                        if (fg[n] && compId[n] == 0) { compId[n] = id; queue[tail++] = n; }
                    }
                    if (cy - 1 >= 0) {
                        int n = cur - w;
                        if (fg[n] && compId[n] == 0) { compId[n] = id; queue[tail++] = n; }
                    }
                }
                if (count >= 30) {
                    comps.add(new int[] { id, minX, minY, maxX, maxY, count });
                }
            }
        }

        if (comps.size() >= 4) {
            // Giữ 4 cụm lớn nhất (4 giai đoạn cây), sắp xếp từ trái sang phải (0 -> 3)
            comps.sort((a, b) -> Integer.compare(b[5], a[5]));
            java.util.List<int[]> top4 = new java.util.ArrayList<>(comps.subList(0, 4));
            top4.sort((a, b) -> Integer.compare(a[1], b[1]));
            Image[] out = new Image[4];
            for (int i = 0; i < 4; i++) {
                int[] c = top4.get(i);
                int id = c[0], minX = c[1], minY = c[2], maxX = c[3], maxY = c[4];
                int cw = maxX - minX + 1;
                int ch = maxY - minY + 1;
                WritableImage wi = new WritableImage(cw, ch);
                PixelWriter pw = wi.getPixelWriter();
                for (int yy = 0; yy < ch; yy++) {
                    int srcRow = (minY + yy) * w;
                    for (int xx = 0; xx < cw; xx++) {
                        int srcIdx = srcRow + (minX + xx);
                        if (compId[srcIdx] == id) {
                            pw.setArgb(xx, yy, pixels[srcIdx]);
                        }
                    }
                }
                out[i] = wi;
            }
            return out;
        }

        // Fallback: cắt đều 4 phần bằng nhau theo chiều ngang và auto-crop từng phần
        Image[] out = new Image[4];
        int sliceW = w / 4;
        for (int i = 0; i < 4; i++) {
            int sx0 = i * sliceW;
            int sx1 = (i == 3) ? w : (i + 1) * sliceW;
            int minX = sx1, maxX = sx0 - 1, minY = h, maxY = -1;
            for (int y = 0; y < h; y++) {
                int rowOff = y * w;
                for (int x = sx0; x < sx1; x++) {
                    if (fg[rowOff + x]) {
                        if (x < minX) minX = x;
                        if (x > maxX) maxX = x;
                        if (y < minY) minY = y;
                        if (y > maxY) maxY = y;
                    }
                }
            }
            if (maxX < minX || maxY < minY) {
                minX = sx0; maxX = sx1 - 1; minY = 0; maxY = h - 1;
            }
            int cw = maxX - minX + 1;
            int ch = maxY - minY + 1;
            WritableImage wi = new WritableImage(cw, ch);
            PixelWriter pw = wi.getPixelWriter();
            for (int yy = 0; yy < ch; yy++) {
                int srcRow = (minY + yy) * w;
                for (int xx = 0; xx < cw; xx++) {
                    pw.setArgb(xx, yy, pixels[srcRow + minX + xx]);
                }
            }
            out[i] = wi;
        }
        return out;
    }

    private static final java.util.Map<Image, Double> BASE_ANCHOR_X_CACHE = new java.util.IdentityHashMap<>();

    /**
     * Tính tỷ lệ tâm gốc cây theo trục X (0.0 .. 1.0) dựa trên 12% chiều cao đáy của sprite.
     * Giúp cây thân thẳng (Táo/Cam ≈ 0.48) lẫn cây thân cong nghiêng (Dừa ≈ 0.86) đều cắm gốc chính xác vào tâm ô đất.
     */
    public static double getSpriteBaseAnchorXRatio(Image img) {
        if (img == null) return 0.5;
        Double cached = BASE_ANCHOR_X_CACHE.get(img);
        if (cached != null) return cached;

        double ratio = 0.5;
        javafx.scene.image.PixelReader pr = img.getPixelReader();
        int w = (int) img.getWidth();
        int h = (int) img.getHeight();
        if (pr != null && w > 0 && h > 0) {
            int yStart = Math.max(0, h - Math.max(3, (int) Math.round(h * 0.12)));
            int minX = w;
            int maxX = -1;
            for (int y = yStart; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    int a = (pr.getArgb(x, y) >>> 24) & 0xFF;
                    if (a > 20) {
                        if (x < minX) minX = x;
                        if (x > maxX) maxX = x;
                    }
                }
            }
            if (maxX >= minX) {
                ratio = ((minX + maxX) * 0.5) / (double) w;
            }
        }
        BASE_ANCHOR_X_CACHE.put(img, ratio);
        return ratio;
    }

    public static int getCropStageIndex(Crop crop) {
        if (crop == null) return 0;
        GrowthState state = crop.getCurrentState();
        int pct = crop.getCurrentGrowthProgress();
        if (state == GrowthState.HARVEST || pct >= 100) {
            return 3; // Giai đoạn 3: Cây trưởng thành sai quả chín
        } else if (pct >= 60) {
            return 2; // Giai đoạn 2: Cây trưởng thành ra hoa (chưa quả)
        } else if (pct >= 25) {
            return 1; // Giai đoạn 1: Cây nhỡ
        } else {
            return 0; // Giai đoạn 0: Mầm non
        }
    }

    public static Image getCropSprite(Crop crop) {
        if (crop == null) return null;

        GrowthState state = crop.getCurrentState();
        if (state == GrowthState.DEAD) return DEAD_STATE;
        if (state == GrowthState.ROTTEN) return ROTTEN_STATE;

        String cropKey = CropAssetRegistry.getKey(crop);
        Image[] stages = null;
        if ("tomato".equals(cropKey))         stages = TOMATO_STAGES;
        else if ("sunflower".equals(cropKey)) stages = SUNFLOWER_STAGES;
        else if ("potato".equals(cropKey))    stages = POTATO_STAGES;
        else if ("corn".equals(cropKey))      stages = CORN_STAGES;
        else if ("water_rice".equals(cropKey)) stages = RICE_STAGES;
        else if ("orange".equals(cropKey))     stages = ORANGE_TREE_STAGES;
        else if ("apple".equals(cropKey))      stages = APPLE_TREE_STAGES;
        else if ("coconut".equals(cropKey))    stages = COCONUT_TREE_STAGES;

        if (stages != null) {
            int stageIdx = getCropStageIndex(crop);
            if (stages[stageIdx] != null) {
                return stages[stageIdx];
            }
        }

        switch (state) {
            case SEED:     return SEED_STATE;
            case SEEDLING: return SEEDLING_STATE;
            case MATURE:   return MATURE_STATE;
            case HARVEST:  return getShopIcon(cropKey);
            default:       return null;
        }
    }

    // CREATE IMAGE VIEW
    public static ImageView imageView(Image image, double size) {
        // Nếu ảnh null (bị lỗi thiếu file), hệ thống không tạo View để tránh lỗi
        if (image == null) {
            return new ImageView();
        }
        ImageView view = new ImageView(image);
        view.setFitWidth(size);
        view.setFitHeight(size);
        view.setPreserveRatio(true);
        view.setSmooth(false);
        return view;
    }
}