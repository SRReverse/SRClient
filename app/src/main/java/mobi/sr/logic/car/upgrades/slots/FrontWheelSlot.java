package mobi.sr.logic.car.upgrades.slots;

import mobi.sr.logic.car.CarConfig;
import mobi.sr.logic.car.CarVisual;
import mobi.sr.logic.car.base.BasePart;
import mobi.sr.logic.car.upgrades.UpgradeSlot;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.car.upgrades.UpgradeType;

/* JADX INFO: loaded from: classes3.dex */
public class FrontWheelSlot extends UpgradeSlot<BasePart> {
    public FrontWheelSlot(long carId) {
        super(carId, UpgradeType.WHEEL_PART, UpgradeSlotType.FRONT_WHEEL_SLOT);
    }

    @Override // mobi.sr.logic.car.upgrades.UpgradeSlot
    public void updateConfigs(CarConfig carConfig, CarVisual visual) {
        if (!isEmpty() && getBaseUpgrade() != null) {
            visual.FRONT_RIM_INSTALLED = true;
            carConfig.FRONT_RIM_INSTALLED = true;
            carConfig.FRONT_RIM_SIZE = getBaseUpgrade().getRimSize();
            carConfig.FRONT_RIM_RAZVAL = getBaseUpgrade().getRimRazval();
            return;
        }
        visual.FRONT_RIM_INSTALLED = false;
        carConfig.FRONT_RIM_INSTALLED = false;
        carConfig.FRONT_RIM_SIZE = 0.0f;
        carConfig.FRONT_RIM_RAZVAL = 0.0f;
    }
}
