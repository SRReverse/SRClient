package mobi.sr.logic.car.upgrades.slots;

import mobi.sr.logic.car.CarConfig;
import mobi.sr.logic.car.CarVisual;
import mobi.sr.logic.car.base.BaseTurbo2;
import mobi.sr.logic.car.upgrades.UpgradeSlot;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.car.upgrades.UpgradeType;

/* JADX INFO: loaded from: classes3.dex */
public class Turbo2Slot extends UpgradeSlot<BaseTurbo2> {
    public Turbo2Slot(long carId) {
        super(carId, UpgradeType.TURBO_2, UpgradeSlotType.TURBO_2_SLOT);
    }

    @Override // mobi.sr.logic.car.upgrades.UpgradeSlot
    public void updateConfigs(CarConfig carConfig, CarVisual visual) {
        if (!isEmpty() && getBaseUpgrade() != null) {
            carConfig.TURBO_INSTALLED_2 = true;
            carConfig.CAR_MASS_EASER += getWeight();
            carConfig.TURBO_2_PSI = getBaseUpgrade().getPsi();
            carConfig.TURBO_2_START_RPM = getBaseUpgrade().getStartRpm();
            carConfig.TURBO_2_END_RPM = getBaseUpgrade().getEndRpm();
            return;
        }
        carConfig.TURBO_INSTALLED_2 = false;
        carConfig.TURBO_2_PSI = 0.0f;
    }
}
