package mobi.sr.logic.car.upgrades.slots;

import java.util.LinkedList;
import java.util.List;
import mobi.sr.logic.car.CarConfig;
import mobi.sr.logic.car.CarVisual;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.base.BaseTuning;
import mobi.sr.logic.car.upgrades.CarUpgrade;
import mobi.sr.logic.car.upgrades.UpgradeSlot;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.car.upgrades.UpgradeType;

/* JADX INFO: loaded from: classes3.dex */
public class SpoilerSlot extends UpgradeSlot<BaseTuning> {
    public SpoilerSlot(long carId) {
        super(carId, UpgradeType.SPOILER, UpgradeSlotType.SPOILER_SLOT);
    }

    @Override // mobi.sr.logic.car.upgrades.UpgradeSlot
    public void updateConfigs(CarConfig config, CarVisual visual) {
        if (!isEmpty() && getBaseUpgrade() != null) {
            visual.SPOILER_PAINTING = getBaseUpgrade().isPainting();
            visual.SPOILER_NAME = getBaseUpgrade().getImage();
        }
    }

    @Override // mobi.sr.logic.car.upgrades.UpgradeSlot
    public List<CarUpgrade> installUpgrade(CarUpgrade upgrade, UserCar car) {
        LinkedList<CarUpgrade> result = new LinkedList<>();
        if (upgrade != null) {
            if (checkUpgrade(upgrade) && (upgrade.getBaseUpgrade() instanceof BaseTuning)) {
                BaseTuning installed = (BaseTuning) upgrade.getBaseUpgrade();
                if (!installed.isUniversal() && installed.getBaseCarId() != car.getBaseId()) {
                    result.add(upgrade);
                } else {
                    CarUpgrade uninstalledUpgrade = super.installUpgrade(upgrade);
                    if (uninstalledUpgrade != null) {
                        result.add(uninstalledUpgrade);
                    }
                }
            } else {
                result.add(upgrade);
            }
        }
        return result;
    }
}
