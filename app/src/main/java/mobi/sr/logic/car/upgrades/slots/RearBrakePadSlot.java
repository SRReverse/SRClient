package mobi.sr.logic.car.upgrades.slots;

import mobi.sr.logic.car.CarConfig;
import mobi.sr.logic.car.CarVisual;
import mobi.sr.logic.car.base.BaseBrakePad;
import mobi.sr.logic.car.upgrades.UpgradeSlot;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.car.upgrades.UpgradeType;

/* JADX INFO: loaded from: classes3.dex */
public class RearBrakePadSlot extends UpgradeSlot<BaseBrakePad> {
    public RearBrakePadSlot(long carId) {
        super(carId, UpgradeType.BRAKE_PAD, UpgradeSlotType.REAR_BRAKE_PAD_SLOT);
    }

    @Override // mobi.sr.logic.car.upgrades.UpgradeSlot
    public void updateConfigs(CarConfig config, CarVisual visual) {
        if (!isEmpty() && getBaseUpgrade() != null) {
            config.REAR_BRAKE_COEFFICIENT = getBaseUpgrade().getCoefficient();
        } else {
            config.REAR_BRAKE_COEFFICIENT = 1.0f;
        }
    }
}
