package mobi.sr.logic.car.upgrades.slots;

import mobi.sr.logic.car.CarConfig;
import mobi.sr.logic.car.CarVisual;
import mobi.sr.logic.car.base.BaseEngine;
import mobi.sr.logic.car.upgrades.UpgradeSlot;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.car.upgrades.UpgradeType;

/* JADX INFO: loaded from: classes3.dex */
public class EngineSlot extends UpgradeSlot<BaseEngine> {
    public EngineSlot(long carId) {
        super(carId, UpgradeType.ENGINE, UpgradeSlotType.ENGINE_SLOT);
    }

    @Override // mobi.sr.logic.car.upgrades.UpgradeSlot
    public void updateConfigs(CarConfig carConfig, CarVisual visual) {
        if (!isEmpty() && getBaseUpgrade() != null) {
            carConfig.DYNO_POINTS = getBaseUpgrade().getDynoPoints();
            carConfig.CUT_OFF_RPM = getBaseUpgrade().getCutOffRpm();
            carConfig.ENGINE_VOLUME = getBaseUpgrade().getVolume();
            carConfig.HP = carConfig.getMaxHp();
        }
    }
}
