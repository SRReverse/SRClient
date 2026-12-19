package mobi.sr.logic.car.upgrades.slots;

import mobi.sr.logic.car.CarConfig;
import mobi.sr.logic.car.CarVisual;
import mobi.sr.logic.car.base.BaseIntake;
import mobi.sr.logic.car.upgrades.UpgradeSlot;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.car.upgrades.UpgradeType;

/* JADX INFO: loaded from: classes3.dex */
public class IntercoolerSlot extends UpgradeSlot<BaseIntake> {
    public IntercoolerSlot(long carId) {
        super(carId, UpgradeType.INTERCOOLER, UpgradeSlotType.INTERCOOLER_SLOT);
    }

    @Override // mobi.sr.logic.car.upgrades.UpgradeSlot
    protected void updateConfigs(CarConfig config, CarVisual visual) {
        if (!isEmpty() && getBaseUpgrade() != null) {
            config.CAR_MASS_EASER += getWeight();
            float boostBonus = getBaseUpgrade().getBoostMultipler();
            if (config.TURBO_INSTALLED_1 && config.TURBO_INSTALLED_2) {
                boostBonus *= 0.5f;
            }
            if (config.TURBO_INSTALLED_1) {
                config.TURBO_1_PSI += boostBonus;
                config.TURBO_1_START_RPM = getBaseUpgrade().getStartRpm() + config.TURBO_1_START_RPM;
            }
            if (config.TURBO_INSTALLED_2) {
                config.TURBO_2_PSI += boostBonus;
                config.TURBO_2_START_RPM = getBaseUpgrade().getStartRpm() + config.TURBO_2_START_RPM;
            }
            visual.INTERCOOLER_IMAGE = getBaseUpgrade().getImage();
            return;
        }
        visual.INTERCOOLER_IMAGE = "";
    }
}
