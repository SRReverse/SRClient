package mobi.sr.logic.car.upgrades.slots;

import mobi.sr.logic.car.CarConfig;
import mobi.sr.logic.car.CarVisual;
import mobi.sr.logic.car.base.BaseBrakePad;
import mobi.sr.logic.car.upgrades.UpgradeSlot;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.car.upgrades.UpgradeType;

/* JADX INFO: loaded from: classes3.dex */
public class FrontBrakePadSlot extends UpgradeSlot<BaseBrakePad> {
    public FrontBrakePadSlot(long carId) {
        super(carId, UpgradeType.BRAKE_PAD, UpgradeSlotType.FRONT_BRAKE_PAD_SLOT);
    }

    @Override // mobi.sr.logic.car.upgrades.UpgradeSlot
    public void updateConfigs(CarConfig config, CarVisual visual) {
        if (!isEmpty() && getBaseUpgrade() != null) {
            config.FRONT_BRAKE_COEFFICIENT = getBaseUpgrade().getCoefficient();
        } else {
            config.FRONT_BRAKE_COEFFICIENT = 1.0f;
        }
    }
}
