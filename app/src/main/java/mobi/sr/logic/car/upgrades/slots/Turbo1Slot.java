package mobi.sr.logic.car.upgrades.slots;

import mobi.sr.logic.car.CarConfig;
import mobi.sr.logic.car.CarVisual;
import mobi.sr.logic.car.base.BaseTurbo1;
import mobi.sr.logic.car.upgrades.UpgradeSlot;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.car.upgrades.UpgradeType;

/* JADX INFO: loaded from: classes3.dex */
public class Turbo1Slot extends UpgradeSlot<BaseTurbo1> {
    public Turbo1Slot(long carId) {
        super(carId, UpgradeType.TURBO_1, UpgradeSlotType.TURBO_1_SLOT);
    }

    @Override // mobi.sr.logic.car.upgrades.UpgradeSlot
    public void updateConfigs(CarConfig carConfig, CarVisual visual) {
        if (!isEmpty() && getBaseUpgrade() != null) {
            carConfig.TURBO_INSTALLED_1 = true;
            carConfig.CAR_MASS_EASER += getWeight();
            carConfig.TURBO_1_PSI = getBaseUpgrade().getPsi();
            carConfig.TURBO_1_START_RPM = getBaseUpgrade().getStartRpm();
            carConfig.TURBO_1_END_RPM = getBaseUpgrade().getEndRpm();
            return;
        }
        carConfig.TURBO_INSTALLED_1 = false;
        carConfig.TURBO_1_PSI = 0.0f;
    }
}
