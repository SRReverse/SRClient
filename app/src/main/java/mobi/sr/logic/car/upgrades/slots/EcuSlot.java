package mobi.sr.logic.car.upgrades.slots;

import mobi.sr.logic.car.ACar;
import mobi.sr.logic.car.CarConfig;
import mobi.sr.logic.car.CarVisual;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.base.BaseECU;
import mobi.sr.logic.car.upgrades.UpgradeSlot;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.car.upgrades.UpgradeType;

/* JADX INFO: loaded from: classes3.dex */
public class EcuSlot extends UpgradeSlot<BaseECU> {
    public EcuSlot(long carId) {
        super(carId, UpgradeType.ECU, UpgradeSlotType.ECU_SLOT);
    }

    @Override // mobi.sr.logic.car.upgrades.UpgradeSlot
    protected void updateConfigs(CarConfig config, CarVisual visual) {
        if (!isEmpty() && getBaseUpgrade() != null) {
            config.CAR_MASS_EASER += getWeight();
            config.ANTI_LAG = getBaseUpgrade().isAntilag();
            config.FUEL_CONFIG = getBaseUpgrade().isFuelConfig();
            config.ADDITION_RPM = getBaseUpgrade().getRpm() + config.ADDITION_RPM;
            config.CUT_OFF_RPM = getBaseUpgrade().getRpm() + config.CUT_OFF_RPM;
            return;
        }
        config.ANTI_LAG = false;
        config.FUEL_CONFIG = false;
    }

    @Override // mobi.sr.logic.car.upgrades.UpgradeSlot
    public boolean isLocked(UserCar car) {
        ACar.EngineUpgrade engineUpgrade = car.getEngineUpgrade(ACar.EngineUpgradeType.EXHAUST);
        return super.isLocked(car) || !engineUpgrade.isMaxLevel();
    }
}
