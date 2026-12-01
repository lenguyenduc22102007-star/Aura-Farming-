package model.crop;

import model.soil.Cell;
import model.weather.Weather;

/**
 * Cây ăn quả (Cam, Táo, Dừa) trồng trong Vườn Cây Ăn Quả mở khóa:
 * - Lớn thành cây trưởng thành, thu hoạch tối đa 3 đợt với sản lượng giảm dần:
 *   + Đợt 1: 10 quả -> về MATURE, chờ 3 ngày ra quả tiếp
 *   + Đợt 2: 8 quả  -> về MATURE, chờ 3 ngày ra quả tiếp
 *   + Đợt 3: 5 quả  -> cây bị hỏng (DEAD), người chơi dùng Cuốc đào bỏ và trồng lại cây mới.
 */
public abstract class PerennialFruitTree extends Crop {

    private static final int[] HARVEST_YIELDS = { 10, 8, 5 };
    public static final int MAX_HARVESTS = HARVEST_YIELDS.length;

    private boolean matureEstablished = false;
    private int regrowDaysCounter = 0;
    private int harvestCount = 0;

    protected PerennialFruitTree(CropData cropData) {
        super(
            cropData,
            new StandardStateManager(100), // Không bị thối rữa (ROTTEN) trên cành
            new DroughtResistanceStressManager(),
            new StandardGrowthManager()
        );
    }

    /** Số quả sẽ nhận được ở lần thu hoạch tiếp theo (Đợt 1: 10, Đợt 2: 8, Đợt 3: 5). */
    public int getNextHarvestYield() {
        if (harvestCount < 0 || harvestCount >= MAX_HARVESTS) return 0;
        return HARVEST_YIELDS[harvestCount];
    }

    public int getHarvestCount() {
        return harvestCount;
    }

    public int getRemainingHarvests() {
        return Math.max(0, MAX_HARVESTS - harvestCount);
    }

    @Override
    public void dailyUpdate(Cell hostCell, Weather weather) {
        if (getCurrentState() == GrowthState.DEAD || getCurrentState() == GrowthState.ROTTEN) {
            return;
        }
        if (matureEstablished && getCurrentState() == GrowthState.MATURE) {
            hostCell.updateMoistureAmount(-cropData.getWaterPerDay());
            regrowDaysCounter++;
            if (regrowDaysCounter >= 3) {
                regrowDaysCounter = 0;
                super.restore(0, 100, GrowthState.HARVEST, encodeSaveMeta());
            }
            return;
        }
        if (getCurrentState() == GrowthState.HARVEST) {
            matureEstablished = true;
            // Giữ quả tươi trên cây không bị hỏng
            super.restore(0, 100, GrowthState.HARVEST, encodeSaveMeta());
            return;
        }
        super.dailyUpdate(hostCell, weather);
        if (getCurrentState() == GrowthState.HARVEST) {
            matureEstablished = true;
            regrowDaysCounter = 0;
        }
    }

    /**
     * Được gọi khi người chơi hái quả:
     * - Lần 1 (10 quả) & Lần 2 (8 quả): lui về MATURE (Giai đoạn 2), đếm 3 ngày ra lứa quả tiếp theo.
     * - Lần 3 (5 quả): cây kiệt sức và chuyển sang DEAD để người chơi dùng Cuốc đào đi trồng lại.
     */
    public int onPerennialHarvested() {
        int yield = getNextHarvestYield();
        harvestCount++;
        if (harvestCount >= MAX_HARVESTS) {
            this.matureEstablished = false;
            this.regrowDaysCounter = 0;
            super.restore(100, 0, GrowthState.DEAD, encodeSaveMeta());
        } else {
            this.matureEstablished = true;
            this.regrowDaysCounter = 0;
            super.restore(0, 75, GrowthState.MATURE, encodeSaveMeta());
        }
        return yield;
    }

    private int encodeSaveMeta() {
        int hc = Math.max(0, Math.min(MAX_HARVESTS, harvestCount));
        int rg = Math.max(0, Math.min(2, regrowDaysCounter));
        return hc * 10 + rg;
    }

    @Override
    public void restore(int stress, int growthProgress, GrowthState state, int daysAtHarvest) {
        int savedHarvests = Math.max(0, Math.min(MAX_HARVESTS, daysAtHarvest / 10));
        int savedRegrow = Math.max(0, Math.min(2, daysAtHarvest % 10));
        if (state == GrowthState.DEAD || state == GrowthState.ROTTEN) {
            this.matureEstablished = false;
            this.regrowDaysCounter = 0;
            this.harvestCount = MAX_HARVESTS;
        } else if (state == GrowthState.MATURE && growthProgress >= 75) {
            this.matureEstablished = true;
            this.harvestCount = Math.max(1, savedHarvests);
            this.regrowDaysCounter = savedRegrow;
        } else if (state == GrowthState.HARVEST) {
            this.matureEstablished = true;
            this.harvestCount = Math.min(MAX_HARVESTS - 1, savedHarvests);
            this.regrowDaysCounter = 0;
        } else {
            this.matureEstablished = false;
            this.harvestCount = savedHarvests;
            this.regrowDaysCounter = 0;
        }
        super.restore(stress, growthProgress, state, daysAtHarvest);
    }

    public boolean isRegrowingFruit() {
        return matureEstablished && getCurrentState() == GrowthState.MATURE;
    }

    public int getDaysUntilNextHarvest() {
        return Math.max(1, 3 - regrowDaysCounter);
    }

    @Override
    public int getDaysAtHarvest() {
        // Đóng gói số đợt đã thu hoạch (hàng chục) và số ngày chờ ra lứa quả tiếp theo (hàng đơn vị) cho SaveManager
        return encodeSaveMeta();
    }
}
