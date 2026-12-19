package mobi.sr.logic.car.upgrades.slots;

import mobi.sr.logic.car.CarConfig;
import mobi.sr.logic.car.CarVisual;
import mobi.sr.logic.car.base.BaseBrake;
import mobi.sr.logic.car.upgrades.UpgradeSlot;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.car.upgrades.UpgradeType;

/* JADX INFO: loaded from: classes3.dex */
public class RearBrakeSlot extends UpgradeSlot<BaseBrake> {
    public RearBrakeSlot(long carId) {
        super(carId, UpgradeType.BRAKE, UpgradeSlotType.REAR_BRAKE_SLOT);
    }

    @Override // mobi.sr.logic.car.upgrades.UpgradeSlot
    public void updateConfigs(CarConfig config, CarVisual visual) {
        if (!isEmpty() && getBaseUpgrade() != null) {
            config.REAR_BREAKE_SIZE = getBaseUpgrade().getRadius();
            config.REAR_SUPPORT_WIDTH = getBaseUpgrade().getSupportWidth();
            config.REAR_BRAKE_TYPE = getBaseUpgrade().getBrakeType();
            visual.REAR_BRAKE_IMAGE = getBaseUpgrade().getImage();
            visual.REAR_SUPPORT_IMAGE = getBaseUpgrade().getSupportImage();
        }
    }
}
