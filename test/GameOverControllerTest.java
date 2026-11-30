package test;

import controller.lifecyclemanager.BankruptcyCondition;
import controller.lifecyclemanager.GameManager;
import controller.lifecyclemanager.GameOverCondition;
import controller.lifecyclemanager.GameOverController;
import controller.lifecyclemanager.GameStatus;
import controller.lifecyclemanager.SaveManager;
import controller.shopmanager.ShopController;
import model.game_item.TomatoSeed;
import model.player_inventory.Player;
import model.soil.Cell;
import model.soil.FarmMap;
import model.soil.TerrainType;

import java.util.List;
import java.util.Properties;

public class GameOverControllerTest {
    private static void check(boolean pass, String msg) {
        if (!pass) {
            throw new AssertionError(msg);
        }
    }

    public static void run() {
        // Bankruptcy Condition (LOST)
        BankruptcyCondition broke = new BankruptcyCondition(10);

        check(broke.evaluate(new Player(), new FarmMap(), 1) == GameStatus.RUNNING,
                "a player who can afford a seed is not bankrupt");

        Player noMoney = new Player();
        noMoney.deductMoney(noMoney.getMoney()); // -> 0
        check(broke.evaluate(noMoney, new FarmMap(), 1) == GameStatus.LOST,
                "broke + no seeds + empty farm must LOSE");

        Player noMoneyButSeed = new Player();
        noMoneyButSeed.deductMoney(noMoneyButSeed.getMoney());
        noMoneyButSeed.getInventory().addItem(new TomatoSeed(), 1);
        check(broke.evaluate(noMoneyButSeed, new FarmMap(), 1) == GameStatus.RUNNING,
                "owning a seed is still a way back");

        Player noMoneyLivingCrop = new Player();
        noMoneyLivingCrop.deductMoney(noMoneyLivingCrop.getMoney());
        FarmMap mapWithCrop = new FarmMap();
        Cell c = mapWithCrop.getCell(0, 0);
        c.setTerrain(TerrainType.DIRT);
        check(c.till(), "test soil should till");
        check(c.plantCrop(new TomatoSeed().createCrop()), "test seed should plant");
        check(broke.evaluate(noMoneyLivingCrop, mapWithCrop, 1) == GameStatus.RUNNING,
                "a living crop can still be harvested for income");

        // GameOverController integration
        GameManager gm = GameManager.getInstance();

        gm.reset();
        final GameStatus[] firedLose = {null};
        Player loser = new Player();
        loser.deductMoney(loser.getMoney());
        new GameOverController(gm, new FarmMap(), loser,
                List.of(new BankruptcyCondition(10)), s -> firedLose[0] = s, 1);
        gm.advanceDay();
        check(firedLose[0] == null, "loss must be delayed during the grace period");
        gm.advanceDay();
        check(firedLose[0] == GameStatus.LOST, "loss should be announced after the grace period");
        check(gm.getStatus() == GameStatus.LOST, "GameManager status should be LOST");

        int dayAtLoss = gm.getCurrentDay();
        gm.advanceDay();
        check(gm.getCurrentDay() == dayAtLoss, "advanceDay must be a no-op after the run ends");

        gm.reset();
        final GameStatus[] firedNow = {null};
        Player loser0 = new Player();
        loser0.deductMoney(loser0.getMoney());
        new GameOverController(gm, new FarmMap(), loser0,
                List.of(new BankruptcyCondition(10)), s -> firedNow[0] = s, 0);
        gm.advanceDay();
        check(firedNow[0] == GameStatus.LOST, "graceDays=0 should lose immediately");
    }

    private static void checkGracePeriodAcrossSave() {
        GameManager gm = GameManager.getInstance();
        gm.reset();
        FarmMap map = new FarmMap(1, 1);
        Player player = new Player();
        player.deductMoney(player.getMoney());
        List<GameOverCondition> conditions = List.of(new BankruptcyCondition(10));
        new GameOverController(gm, map, player, conditions, ignored -> {}, 2);

        gm.advanceDay();
        gm.advanceDay();
        check(gm.getStatus() == GameStatus.RUNNING, "two days are allowed before bankruptcy");
        Properties save = new Properties();
        SaveManager.captureModel(save, gm, player, map);
        gm.advanceDay();
        check(gm.getStatus() == GameStatus.LOST, "uninterrupted farm should lose on the third day");
        int dayOfLoss = gm.getCurrentDay();

        resumeFarm(save, conditions);
        check(gm.getStatus() == GameStatus.RUNNING, "resuming should not itself count as another day");
        gm.advanceDay();
        check(gm.getStatus() == GameStatus.LOST && gm.getCurrentDay() == dayOfLoss,
                "resumed farm must lose on the same day as the uninterrupted farm");

        Player resumed = resumeFarm(save, conditions);
        resumed.addMoney(10);
        gm.advanceDay();
        resumed.deductMoney(10);
        gm.advanceDay();
        gm.advanceDay();
        check(gm.getStatus() == GameStatus.RUNNING, "recovering for one day must reset the streak");
        gm.advanceDay();
        check(gm.getStatus() == GameStatus.LOST, "a new three-day streak should lose");

        save.remove("bankruptcy.consecutiveDays");
        resumeFarm(save, conditions);
        gm.advanceDay();
        gm.advanceDay();
        check(gm.getStatus() == GameStatus.RUNNING, "legacy saves should start with a full grace period");
        gm.advanceDay();
        check(gm.getStatus() == GameStatus.LOST, "legacy saves must still enforce bankruptcy");

        gm.reset();
        new GameOverController(gm, map, player, conditions, ignored -> {}, 2);
        gm.advanceDay();
        check(gm.getStatus() == GameStatus.RUNNING, "a new farm must not inherit the previous streak");
    }

    private static Player resumeFarm(Properties save, List<GameOverCondition> conditions) {
        GameManager gm = GameManager.getInstance();
        gm.reset();
        Player player = new Player();
        FarmMap map = new FarmMap(1, 1);
        new GameOverController(gm, map, player, conditions, ignored -> {}, 2);
        SaveManager.applyModel(save, gm, player, map, new ShopController(player, gm));
        return player;
    }

    public static void main(String[] args) {
        run();
        checkGracePeriodAcrossSave();
        System.out.println("PASSED: GameOverControllerTest");
    }
}
