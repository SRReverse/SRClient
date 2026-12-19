package mobi.sr.logic.car.upgrades.slots;

import mobi.sr.logic.car.CarConfig;
import mobi.sr.logic.car.CarVisual;
import mobi.sr.logic.car.base.BaseDifferential;
import mobi.sr.logic.car.upgrades.UpgradeSlot;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.car.upgrades.UpgradeType;

/* JADX INFO: loaded from: classes3.dex */
public class DifferentialSlot extends UpgradeSlot<BaseDifferential> {
    public DifferentialSlot(long carId) {
        super(carId, UpgradeType.DIFFERENTIAL, UpgradeSlotType.DIFFERENTIAL_SLOT);
    }

    @Override // mobi.sr.logic.car.upgrades.UpgradeSlot
    public void updateConfigs(CarConfig carConfig, CarVisual visual) {
        if (!isEmpty() && getBaseUpgrade() != null && getBaseUpgrade().isDriveChange()) {
            carConfig.DRIVE_TRACTION = getBaseUpgrade().getDriveTraction();
        }
    }
}
