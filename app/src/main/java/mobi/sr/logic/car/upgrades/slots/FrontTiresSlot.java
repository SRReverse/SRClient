package mobi.sr.logic.car.upgrades.slots;

import java.util.LinkedList;
import java.util.List;
import mobi.sr.logic.car.CarConfig;
import mobi.sr.logic.car.CarVisual;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.base.BaseTires;
import mobi.sr.logic.car.upgrades.CarUpgrade;
import mobi.sr.logic.car.upgrades.UpgradeSlot;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.car.upgrades.UpgradeType;

/* JADX INFO: loaded from: classes3.dex */
public class FrontTiresSlot extends UpgradeSlot<BaseTires> {
    public FrontTiresSlot(long carId) {
        super(carId, UpgradeType.TIRES, UpgradeSlotType.FRONT_TIRES_SLOT);
    }

    @Override // mobi.sr.logic.car.upgrades.UpgradeSlot
    public void updateConfigs(CarConfig config, CarVisual visual) {
        if (!isEmpty() && getBaseUpgrade() != null) {
            config.FRONT_TIRES_WIDTH = getBaseUpgrade().getWidth();
            config.FRONT_TIRES_SIDE = getBaseUpgrade().getSide();
            config.FRONT_TIRES_FRICTION = getBaseUpgrade().getFriction();
            config.FRONT_TIRES_FRICTION_COEFFICIENT = getBaseUpgrade().getFrictionCoefficient();
            config.FRONT_TIRES_TEMPERATIRE_COEFFICIENT = getBaseUpgrade().getTemperatureCoefficient();
            config.FRONT_TIRES_SMOKE = getBaseUpgrade().getColor();
            visual.FRONT_TIRES_IMAGE = getBaseUpgrade().getImage();
        }
    }

    @Override // mobi.sr.logic.car.upgrades.UpgradeSlot
    public List<CarUpgrade> installUpgrade(CarUpgrade upgrade, UserCar car) {
        float diskRadius;
        LinkedList<CarUpgrade> result = new LinkedList<>();
        if (upgrade != null) {
            if (checkUpgrade(upgrade) && (upgrade.getBaseUpgrade() instanceof BaseTires)) {
                BaseTires installed = (BaseTires) upgrade.getBaseUpgrade();
                if (car.getFrontDiskSlot().isEmpty()) {
                    diskRadius = car.getConfig().FRONT_DISK_SIZE;
                } else {
                    diskRadius = car.getFrontDiskSlot().getBaseUpgrade().getRadius();
                }
                if (diskRadius != installed.getRadius()) {
                    result.add(upgrade);
                } else {
                    float inchW = installed.getWidth() * 0.04f;
                    float inchH = installed.getSide() * inchW * 0.01f;
                    float tiresR = installed.getRadius() + inchH;
                    if (tiresR > car.getBaseCar().getArcRadius()) {
                        result.add(upgrade);
                    } else {
                        CarUpgrade uninstalledTires = super.installUpgrade(upgrade);
                        if (uninstalledTires != null) {
                            result.add(uninstalledTires);
                        }
                    }
                }
            } else {
                result.add(upgrade);
            }
        }
        return result;
    }

    @Override // mobi.sr.logic.car.upgrades.UpgradeSlot
    public void checkWrongUpgrades(UserCar car) {
        float diskRadius;
        super.checkWrongUpgrades(car);
        if (getBaseUpgrade() != null && (getBaseUpgrade() instanceof BaseTires)) {
            BaseTires installed = getBaseUpgrade();
            if (car.getFrontDiskSlot().isEmpty()) {
                diskRadius = car.getConfig().FRONT_DISK_SIZE;
            } else {
                diskRadius = car.getFrontDiskSlot().getBaseUpgrade().getRadius();
            }
            if (diskRadius != installed.getRadius()) {
                uninstallUpgrade(car);
                return;
            }
            float inchW = installed.getWidth() * 0.04f;
            float inchH = installed.getSide() * inchW * 0.01f;
            float tiresR = installed.getRadius() + inchH;
            if (tiresR > car.getBaseCar().getArcRadius()) {
                uninstallUpgrade(car);
                return;
            }
            return;
        }
        uninstallUpgrade(car);
    }
}
