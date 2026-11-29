package model.livestock;

public final class FarmAnimal {
    public static final int MATURITY_DAYS = 5;

    private int ageDays;
    private boolean fed;
    private boolean producedToday;

    public FarmAnimal() {}

    public FarmAnimal(int ageDays, boolean fed, boolean producedToday) {
        this.ageDays = ageDays;
        this.fed = fed;
        this.producedToday = producedToday;
    }

    public int getAgeDays() { return ageDays; }
    public boolean isFed() { return fed; }
    public boolean hasProducedToday() { return producedToday; }
    public boolean isMature() { return ageDays >= MATURITY_DAYS; }

    public void feed() { fed = true; }

    public boolean canCollectProduct() {
        return fed && !isMature() && !producedToday;
    }

    public boolean collectProduct() {
        if (!canCollectProduct()) return false;
        producedToday = true;
        return true;
    }

    public boolean advanceDay() {
        producedToday = false;
        if (!fed) return false;
        ageDays++;
        fed = false;
        return true;
    }

    public void fastForwardGrowth() {
        if (!isMature()) ageDays++;
    }
}
