package mobi.sr.logic.car.upgrades.slots;

import java.util.LinkedList;
import java.util.List;
import mobi.sr.logic.car.CarConfig;
import mobi.sr.logic.car.CarVisual;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.base.BaseDisk;
import mobi.sr.logic.car.upgrades.CarUpgrade;
import mobi.sr.logic.car.upgrades.UpgradeSlot;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.car.upgrades.UpgradeType;

/* JADX INFO: loaded from: classes3.dex */
public class DiskSlot extends UpgradeSlot<BaseDisk> {
    public DiskSlot(long carId) {
        super(carId, UpgradeType.DISK, UpgradeSlotType.DISK_SLOT);
    }

    @Override // mobi.sr.logic.car.upgrades.UpgradeSlot
    public void updateConfigs(CarConfig config, CarVisual visual) {
        if (!isEmpty() && getBaseUpgrade() != null) {
            config.DISK_SIZE = getBaseUpgrade().getRadius();
            visual.DISK_IMAGE = getBaseUpgrade().getImage();
        }
    }

    @Override // mobi.sr.logic.car.upgrades.UpgradeSlot
    public List<CarUpgrade> installUpgrade(CarUpgrade upgrade, UserCar car) {
        LinkedList<CarUpgrade> result = new LinkedList<>();
        if (upgrade != null) {
            if (checkUpgrade(upgrade) && (upgrade.getBaseUpgrade() instanceof BaseDisk)) {
                BaseDisk installed = (BaseDisk) upgrade.getBaseUpgrade();
                if (installed.getRadius() > car.getBaseCar().getArcRadius()) {
                    result.add(upgrade);
                } else {
                    if (!car.getTiresSlot().isEmpty() && car.getTiresSlot().getBaseUpgrade().getRadius() != installed.getRadius()) {
                        result.addAll(car.getTiresSlot().uninstallUpgrade(car));
                    }
                    CarUpgrade uninstalledDisk = super.installUpgrade(upgrade);
                    if (uninstalledDisk != null) {
                        result.add(uninstalledDisk);
                    }
                }
            } else {
                result.add(upgrade);
            }
        }
        return result;
    }

    @Override // mobi.sr.logic.car.upgrades.UpgradeSlot
    public List<CarUpgrade> uninstallUpgrade(UserCar car) {
        List<CarUpgrade> result = super.uninstallUpgrade(car);
        car.updateConfig();
        if (!car.getTiresSlot().isEmpty() && car.getTiresSlot().getBaseUpgrade().getRadius() != car.getConfig().DISK_SIZE) {
            result.addAll(car.getTiresSlot().uninstallUpgrade(car));
        }
        return result;
    }
}
