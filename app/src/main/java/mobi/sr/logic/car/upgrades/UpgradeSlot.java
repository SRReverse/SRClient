package mobi.sr.logic.car.upgrades;

import java.util.LinkedList;
import java.util.List;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.UpgradeEnum;
import mobi.sr.common.proto.compiled.UserCar;
import mobi.sr.logic.car.CarConfig;
import mobi.sr.logic.car.CarVisual;
import mobi.sr.logic.money.Money;

/* JADX INFO: loaded from: classes3.dex */
public abstract class UpgradeSlot<E> implements ProtoConvertor<UserCar.UpgradeSlotProto> {
    static final /* synthetic */ boolean $assertionsDisabled;
    private long carId;
    private UpgradeSlotType slot;
    private UpgradeType type;
    private CarUpgrade upgrade = null;

    protected abstract void updateConfigs(CarConfig carConfig, CarVisual carVisual);

    static {
        $assertionsDisabled = !UpgradeSlot.class.desiredAssertionStatus();
    }

    protected UpgradeSlot(long carId, UpgradeType type, UpgradeSlotType slot) {
        this.carId = 0L;
        this.type = UpgradeType.NONE;
        this.slot = UpgradeSlotType.NONE;
        this.carId = carId;
        this.type = type;
        this.slot = slot;
    }

    public long getCarId() {
        return this.carId;
    }

    public UpgradeType getType() {
        return this.type;
    }

    public UpgradeSlotType getSlot() {
        return this.slot;
    }

    public CarUpgrade getUpgrade() {
        return this.upgrade;
    }

    public E getBaseUpgrade() {
        if (isEmpty()) {
            return null;
        }
        return (E) getUpgrade().getBaseUpgrade();
    }

    public void update(CarConfig config, CarVisual visual) {
        config.CAR_MASS_EASER += getWeight();
        config.TIRES_FRICTION += getControl() * 0.05f;
        config.FRONT_TIRES_FRICTION += getControl() * 0.05f;
        updateConfigs(config, visual);
    }

    protected CarUpgrade installUpgrade(CarUpgrade upgrade) {
        if (checkUpgrade(upgrade)) {
            CarUpgrade uninstalled = null;
            if (getUpgrade() != null) {
                uninstalled = getUpgrade();
            }
            this.upgrade = upgrade;
            this.upgrade.unpack(getCarId());
            return uninstalled;
        }
        return upgrade;
    }

    protected boolean checkUpgrade(CarUpgrade upgrade) {
        if (upgrade.getType() != getType()) {
            return false;
        }
        return upgrade.isPacked() || upgrade.getCarId() == getCarId();
    }

    public List<CarUpgrade> installUpgrade(CarUpgrade upgrade, mobi.sr.logic.car.UserCar car) {
        List<CarUpgrade> result = new LinkedList<>();
        if (isLocked(car)) {
            result.add(upgrade);
        } else {
            CarUpgrade removedUpgrade = installUpgrade(upgrade);
            if (removedUpgrade != null) {
                result.add(removedUpgrade);
            }
        }
        return result;
    }

    public List<CarUpgrade> uninstallUpgrade(mobi.sr.logic.car.UserCar car) {
        List<CarUpgrade> result = new LinkedList<>();
        CarUpgrade uninstalled = getUpgrade();
        result.add(uninstalled);
        this.upgrade = null;
        return result;
    }

    public boolean isLocked(mobi.sr.logic.car.UserCar car) {
        return false;
    }

    public void checkWrongUpgrades(mobi.sr.logic.car.UserCar car) {
        if (this.upgrade != null && this.upgrade.getBaseUpgrade() == null) {
            System.err.println("UPDATE SLOT: uninstall wrong upgrade ID:" + this.upgrade.getBaseId());
            uninstallUpgrade(car);
        }
    }

    public boolean isEmpty() {
        return this.upgrade == null || this.upgrade.getBaseUpgrade() == null;
    }

    public float getWeight() {
        if (isEmpty()) {
            return 0.0f;
        }
        return getUpgrade().getBaseUpgrade().getWeight();
    }

    public float getControl() {
        if (isEmpty()) {
            return 0.0f;
        }
        return getUpgrade().getBaseUpgrade().getControl();
    }

    public float getCurrent() {
        if (isEmpty()) {
            return 0.0f;
        }
        return getUpgrade().getCurrent();
    }

    public Money getUpgradeSellPrice() {
        return isEmpty() ? Money.EMPTY : getUpgrade().getSellPrice();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(UserCar.UpgradeSlotProto proto) {
        reset();
        if (proto.getCarId() != 0) {
            this.carId = proto.getCarId();
            if (proto.hasUpgrade()) {
                CarUpgrade upgrade = CarUpgrade.newInstance(proto.getUpgrade());
                CarUpgrade result = installUpgrade(upgrade);
                if (!$assertionsDisabled && result != null) {
                    throw new AssertionError("В слоте есть улучшение");
                }
            }
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public UserCar.UpgradeSlotProto toProto() {
        UserCar.UpgradeSlotProto.Builder builder = UserCar.UpgradeSlotProto.newBuilder();
        builder.setCarId(this.carId);
        builder.setType(UpgradeEnum.UpgradeType.valueOf(getType().toString()));
        if (!isEmpty()) {
            builder.setUpgrade(this.upgrade.toProto());
        }
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.upgrade = null;
    }
}
