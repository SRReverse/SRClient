package mobi.sr.logic.car.upgrades.slots;

import mobi.sr.logic.car.CarConfig;
import mobi.sr.logic.car.CarVisual;
import mobi.sr.logic.car.base.BaseBrake;
import mobi.sr.logic.car.upgrades.UpgradeSlot;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.car.upgrades.UpgradeType;

/* JADX INFO: loaded from: classes3.dex */
public class FrontBrakeSlot extends UpgradeSlot<BaseBrake> {
    public FrontBrakeSlot(long carId) {
        super(carId, UpgradeType.BRAKE, UpgradeSlotType.FRONT_BRAKE_SLOT);
    }

    @Override // mobi.sr.logic.car.upgrades.UpgradeSlot
    public void updateConfigs(CarConfig config, CarVisual visual) {
        if (!isEmpty() && getBaseUpgrade() != null) {
            config.FRONT_BREAKE_SIZE = getBaseUpgrade().getRadius();
            config.FRONT_SUPPORT_WIDTH = getBaseUpgrade().getSupportWidth();
            config.FRONT_BRAKE_TYPE = getBaseUpgrade().getBrakeType();
            visual.FRONT_BRAKE_IMAGE = getBaseUpgrade().getImage();
            visual.FRONT_SUPPORT_IMAGE = getBaseUpgrade().getSupportImage();
        }
    }
}
