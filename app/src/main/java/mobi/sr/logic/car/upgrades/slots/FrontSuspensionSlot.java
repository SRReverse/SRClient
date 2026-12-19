package mobi.sr.logic.car.upgrades.slots;

import mobi.sr.logic.car.CarConfig;
import mobi.sr.logic.car.CarVisual;
import mobi.sr.logic.car.base.BaseSuspension;
import mobi.sr.logic.car.upgrades.UpgradeSlot;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.car.upgrades.UpgradeType;

/* JADX INFO: loaded from: classes3.dex */
public class FrontSuspensionSlot extends UpgradeSlot<BaseSuspension> {
    public FrontSuspensionSlot(long carId) {
        super(carId, UpgradeType.SUSPENSION, UpgradeSlotType.FRONT_SUSPENSION_SLOT);
    }

    @Override // mobi.sr.logic.car.upgrades.UpgradeSlot
    public void updateConfigs(CarConfig config, CarVisual visual) {
        if (!isEmpty() && getBaseUpgrade() != null) {
            config.FRONT_SUSPENSION_DAMPING = getBaseUpgrade().getDamping() + getCurrent();
            visual.FRONT_SUSPENSION_IMAGE = getBaseUpgrade().getCylinderImage();
            visual.FRONT_SUSPENSION_PISTON_IMAGE = getBaseUpgrade().getPistonImage();
        }
    }
}
