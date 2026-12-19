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
public class NeonDiskSlot extends UpgradeSlot<BaseTuning> {
    public NeonDiskSlot(long carId) {
        super(carId, UpgradeType.NEON_DISK, UpgradeSlotType.NEON_DISK_SLOT);
    }

    @Override // mobi.sr.logic.car.upgrades.UpgradeSlot
    public void updateConfigs(CarConfig carConfig, CarVisual visual) {
        if (!isEmpty() && getBaseUpgrade() != null) {
            visual.NEON_DISK_INSTALLED = true;
            visual.NEON_DISK_NAME = getBaseUpgrade().getImage();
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
