package mobi.sr.logic.car.upgrades;

/* JADX INFO: loaded from: classes3.dex */
public enum UpgradeGrade {
    WHITE(1.0f, 0.0f, 1.0f, 10, "GREEN", 0),
    GREEN(2.0f, 0.1f, 0.9f, 30, "BLUE", 15),
    BLUE(3.0f, 0.2f, 0.8f, 40, "VIOLET", 105),
    VIOLET(4.0f, 0.3f, 0.6f, 60, "YELLOW", 345),
    YELLOW(5.0f, 0.4f, 0.4f, 80, "ORANGE", 1065),
    ORANGE(6.0f, 0.5f, 0.2f, 100, "RED", 2985),
    RED(7.0f, 0.6f, 0.0f, 0, null, 5985);

    private final int blueprintsNeed;
    private final float chance;
    private final float index;
    private final float multipler;
    private final String nextGrade;
    private final int upgradePointsSellCost;

    UpgradeGrade(float index, float value, float chance, int blueprints, String nextGrade, int upgradePointsSellCost) {
        this.index = index;
        this.multipler = value;
        this.chance = chance;
        this.blueprintsNeed = blueprints;
        this.nextGrade = nextGrade;
        this.upgradePointsSellCost = upgradePointsSellCost;
    }

    public float getMultipler() {
        return this.multipler;
    }

    public float getChance() {
        return this.chance;
    }

    public int getBlueprintsNeed() {
        return this.blueprintsNeed;
    }

    public int getUpgradePointsSellCost() {
        return this.upgradePointsSellCost;
    }

    public UpgradeGrade getNextGrade() {
        if (this.nextGrade != null) {
            return valueOf(this.nextGrade);
        }
        return null;
    }

    public boolean isHasNext() {
        return getNextGrade() != null;
    }

    public float applyUp(float value) {
        return (getMultipler() * value) + value;
    }

    public float applyDown(float value) {
        float mod = Math.abs(getMultipler() * value);
        return value - mod;
    }

    public float applyPartial(float maxValue) {
        float size = values().length;
        float part = maxValue / size;
        return this.index * part;
    }

    public float getIndex() {
        return this.index;
    }
}
