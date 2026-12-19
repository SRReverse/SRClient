package mobi.sr.logic.car.upgrades.slots;

import mobi.sr.logic.car.CarConfig;
import mobi.sr.logic.car.CarVisual;
import mobi.sr.logic.car.base.BaseSpring;
import mobi.sr.logic.car.upgrades.UpgradeSlot;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.car.upgrades.UpgradeType;

/* JADX INFO: loaded from: classes3.dex */
public class FrontSpringSlot extends UpgradeSlot<BaseSpring> {
    public FrontSpringSlot(long carId) {
        super(carId, UpgradeType.SPRING, UpgradeSlotType.FRONT_SPRING_SLOT);
    }

    @Override // mobi.sr.logic.car.upgrades.UpgradeSlot
    public void updateConfigs(CarConfig config, CarVisual visual) {
        if (!isEmpty() && getBaseUpgrade() != null) {
            if (getCurrent() != 0.0f) {
                config.FRONT_SUSPENSION_FREQUENCY = getCurrent();
            } else {
                config.FRONT_SUSPENSION_FREQUENCY = getBaseUpgrade().getFrequency();
            }
            visual.FRONT_SUSPENSION_SPRING_IMAGE = getBaseUpgrade().getImage();
        }
    }
}
