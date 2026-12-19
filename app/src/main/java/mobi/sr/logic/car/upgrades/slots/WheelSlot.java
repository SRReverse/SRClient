package mobi.sr.logic.car.upgrades.slots;

import mobi.sr.logic.car.CarConfig;
import mobi.sr.logic.car.CarVisual;
import mobi.sr.logic.car.base.BasePart;
import mobi.sr.logic.car.upgrades.UpgradeSlot;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.car.upgrades.UpgradeType;

/* JADX INFO: loaded from: classes3.dex */
public class WheelSlot extends UpgradeSlot<BasePart> {
    public WheelSlot(long carId) {
        super(carId, UpgradeType.WHEEL_PART, UpgradeSlotType.WHEEL_SLOT);
    }

    @Override // mobi.sr.logic.car.upgrades.UpgradeSlot
    public void updateConfigs(CarConfig carConfig, CarVisual visual) {
        if (!isEmpty() && getBaseUpgrade() != null) {
            visual.RIM_INSTALLED = true;
            carConfig.RIM_INSTALLED = true;
            carConfig.RIM_SIZE = getBaseUpgrade().getRimSize();
            carConfig.RIM_RAZVAL = getBaseUpgrade().getRimRazval();
            return;
        }
        visual.RIM_INSTALLED = false;
        carConfig.RIM_INSTALLED = false;
        carConfig.RIM_SIZE = 0.0f;
        carConfig.RIM_RAZVAL = 0.0f;
    }
}
