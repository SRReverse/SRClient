package mobi.sr.logic.car.upgrades.slots;

import mobi.sr.logic.car.CarConfig;
import mobi.sr.logic.car.CarVisual;
import mobi.sr.logic.car.base.BasePart;
import mobi.sr.logic.car.upgrades.UpgradeSlot;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.car.upgrades.UpgradeType;

/* JADX INFO: loaded from: classes3.dex */
public class FrameSlot extends UpgradeSlot<BasePart> {
    public FrameSlot(long carId) {
        super(carId, UpgradeType.FRAME_PART, UpgradeSlotType.FRAME_SLOT);
    }

    @Override // mobi.sr.logic.car.upgrades.UpgradeSlot
    public void updateConfigs(CarConfig carConfig, CarVisual visual) {
        if (!isEmpty() && getBaseUpgrade() != null) {
            carConfig.CAR_MASS_DELTA_EASER = getBaseUpgrade().getWeightDelta() + carConfig.CAR_MASS_DELTA_EASER;
        }
    }
}
