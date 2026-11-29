package test;

import model.livestock.FarmAnimal;

public class FarmAnimalTest {
    public static void main(String[] args) {
        FarmAnimal animal = new FarmAnimal();
        check(!animal.collectProduct(), "hungry animal must not produce");
        check(!animal.advanceDay() && animal.getAgeDays() == 0, "unfed animal must not grow");
        animal.feed();
        check(animal.canCollectProduct(), "starting a pick must leave the product available");
        check(animal.collectProduct(), "first collection should succeed");
        check(!animal.collectProduct(), "second collection on the same day must fail");

        FarmAnimal restored = new FarmAnimal(animal.getAgeDays(), animal.isFed(), animal.hasProducedToday());
        check(!restored.collectProduct(), "reloading must preserve the daily limit");
        check(restored.advanceDay() && restored.getAgeDays() == 1, "fed animal should grow overnight");
        check(!restored.isFed() && !restored.hasProducedToday(), "new day must reset daily state");
        restored.feed();
        check(restored.collectProduct(), "next day should allow a new product");

        FarmAnimal adult = new FarmAnimal(FarmAnimal.MATURITY_DAYS - 1, false, false);
        adult.fastForwardGrowth();
        adult.fastForwardGrowth();
        adult.feed();
        check(adult.getAgeDays() == FarmAnimal.MATURITY_DAYS && adult.isMature(), "demo growth stops at maturity");
        check(!adult.collectProduct(), "mature animals are ready for sale");
        System.out.println("PASSED: FarmAnimalTest");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
