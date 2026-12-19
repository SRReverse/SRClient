package mobi.sr.logic.car.upgrades.slots;

import mobi.sr.logic.car.ACar;
import mobi.sr.logic.car.CarConfig;
import mobi.sr.logic.car.CarVisual;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.base.BaseTimingGear;
import mobi.sr.logic.car.upgrades.UpgradeSlot;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.car.upgrades.UpgradeType;

/* JADX INFO: loaded from: classes3.dex */
public class TimingGearSlot extends UpgradeSlot<BaseTimingGear> {
    public TimingGearSlot(long carId) {
        super(carId, UpgradeType.TIMING_GEAR, UpgradeSlotType.TIMING_GEAR_SLOT);
    }

    @Override // mobi.sr.logic.car.upgrades.UpgradeSlot
    protected void updateConfigs(CarConfig config, CarVisual visual) {
        if (!isEmpty() && getBaseUpgrade() != null) {
            config.CAR_MASS_EASER += getWeight();
            config.INGITION_TIMING = (int) getCurrent();
        } else {
            config.INGITION_TIMING = 0;
        }
    }

    @Override // mobi.sr.logic.car.upgrades.UpgradeSlot
    public boolean isLocked(UserCar car) {
        ACar.EngineUpgrade engineUpgrade = car.getEngineUpgrade(ACar.EngineUpgradeType.GEARS);
        return super.isLocked(car) || !engineUpgrade.isMaxLevel();
    }
}
