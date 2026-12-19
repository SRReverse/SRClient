package mobi.sr.logic.car.upgrades.slots;

import mobi.sr.logic.car.CarConfig;
import mobi.sr.logic.car.CarVisual;
import mobi.sr.logic.car.base.BasePneumo;
import mobi.sr.logic.car.upgrades.UpgradeSlot;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.car.upgrades.UpgradeType;

/* JADX INFO: loaded from: classes3.dex */
public class PneumoSlot extends UpgradeSlot<BasePneumo> {
    public PneumoSlot(long carId) {
        super(carId, UpgradeType.PNEUMATIC_SUSPENSION, UpgradeSlotType.PNEUMO_SLOT);
    }

    @Override // mobi.sr.logic.car.upgrades.UpgradeSlot
    public void updateConfigs(CarConfig config, CarVisual visual) {
        if (isEmpty() || getBaseUpgrade() == null) {
            return;
        }
        if (getCurrent() != 0.0f) {
            config.CLIRENCE = getCurrent();
        } else {
            config.CLIRENCE = getBaseUpgrade().getClirence();
        }
    }
}
