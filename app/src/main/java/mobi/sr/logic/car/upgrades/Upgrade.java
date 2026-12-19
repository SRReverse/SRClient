package mobi.sr.logic.car.upgrades;

import mobi.sr.common.proto.compiled.Base;
import mobi.sr.common.proto.compiled.GradeEnum;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.money.Money;

/* JADX INFO: loaded from: classes3.dex */
public abstract class Upgrade {
    private int baseId;
    protected long carId;
    private float control;
    private UpgradeGrade grade;
    private String icon;
    private int level;
    private float max;
    private float min;
    private Money price;
    private int shopIndex;
    private UpgradeType type;
    private float weight;

    public abstract boolean checkUpgrade(UserCar userCar, UpgradeSlotType upgradeSlotType);

    protected abstract Upgrade getCopy();

    protected Upgrade() {
        this.baseId = 0;
        this.weight = 0.0f;
        this.control = 0.0f;
        this.min = 0.0f;
        this.max = 0.0f;
        this.type = UpgradeType.NONE;
        this.grade = UpgradeGrade.WHITE;
        this.price = Money.newInstance();
        this.icon = null;
        this.shopIndex = 0;
        this.level = 0;
        this.carId = -1L;
    }

    public Upgrade(int baseId, UpgradeType type) {
        this.baseId = 0;
        this.weight = 0.0f;
        this.control = 0.0f;
        this.min = 0.0f;
        this.max = 0.0f;
        this.type = UpgradeType.NONE;
        this.grade = UpgradeGrade.WHITE;
        this.price = Money.newInstance();
        this.icon = null;
        this.shopIndex = 0;
        this.level = 0;
        this.carId = -1L;
        this.baseId = baseId;
        this.type = type;
    }

    public Upgrade(int baseId) {
        this(baseId, UpgradeType.NONE);
    }

    public int getBaseId() {
        return this.baseId;
    }

    public void setBaseId(int baseId) {
        this.baseId = baseId;
    }

    public float getWeight() {
        return getGrade().applyPartial(this.weight);
    }

    public void setWeight(float weight) {
        this.weight = weight;
    }

    public float getControl() {
        return getGrade().applyPartial(this.control);
    }

    public void setControl(float control) {
        this.control = control;
    }

    public UpgradeType getType() {
        return this.type;
    }

    public void setType(UpgradeType type) {
        this.type = type;
    }

    public float getMax() {
        return this.max;
    }

    public void setMax(float max) {
        this.max = max;
    }

    public float getMin() {
        return this.min;
    }

    public void setMin(float min) {
        this.min = min;
    }

    public Money getPrice() {
        return this.price;
    }

    public void setPrice(Money price) {
        this.price = price;
    }

    public Money getSellPrice() {
        Money.MoneyBuilder builder = Money.newBuilder();
        builder.setMoney(getPrice().getMoney() / 2);
        builder.setGold(getPrice().getGold() / 2);
        return builder.build();
    }

    public String getIcon() {
        return this.icon;
    }

    public void setIcon(String icon) {
        this.icon = icon.intern();
    }

    public int getShopIndex() {
        return this.shopIndex;
    }

    public void setShopIndex(int shopIndex) {
        this.shopIndex = shopIndex;
    }

    public UpgradeGrade getGrade() {
        return this.grade;
    }

    public void setGrade(UpgradeGrade grade) {
        this.grade = grade;
    }

    public int getLevel() {
        return this.level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public boolean isSels() {
        return getShopIndex() > 0;
    }

    public void setCarId(long carId) {
        this.carId = carId;
    }

    protected void initFromProto(Base.BaseUpgradeProto proto) {
        this.baseId = proto.getBaseId();
        this.weight = proto.getWeight();
        this.control = proto.getControl();
        this.min = proto.getMin();
        this.max = proto.getMax();
        this.grade = UpgradeGrade.valueOf(proto.getGrade().toString());
        this.price.fromProto(proto.getPrice());
        this.icon = proto.getIcon().intern();
        this.shopIndex = proto.getShopIndex();
        this.level = proto.getLevel();
        this.carId = -1L;
    }

    protected Base.BaseUpgradeProto packToProto() {
        Base.BaseUpgradeProto.Builder builder = Base.BaseUpgradeProto.newBuilder();
        builder.setBaseId(this.baseId);
        builder.setWeight(this.weight);
        builder.setControl(this.control);
        builder.setMin(this.min);
        builder.setMax(this.max);
        builder.setGrade(GradeEnum.UpgradeGrade.valueOf(getGrade().toString()));
        builder.setPrice(getPrice().toProto());
        if (getIcon() != null) {
            builder.setIcon(this.icon);
        }
        builder.setShopIndex(this.shopIndex);
        builder.setLevel(this.level);
        return builder.build();
    }
}
