package mobi.sr.logic.car.upgrades.slots;

import java.util.ArrayList;
import java.util.List;
import mobi.sr.logic.car.CarConfig;
import mobi.sr.logic.car.CarVisual;
import mobi.sr.logic.car.base.BaseEngine;
import mobi.sr.logic.car.base.BaseExhaust;
import mobi.sr.logic.car.upgrades.UpgradeSlot;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.car.upgrades.UpgradeType;

/* JADX INFO: loaded from: classes3.dex */
public class ExhaustMufflerSlot extends UpgradeSlot<BaseExhaust> {
    public ExhaustMufflerSlot(long carId) {
        super(carId, UpgradeType.EXHAUST_MUFFLER, UpgradeSlotType.EXHAUST_MUFFLER_SLOT);
    }

    @Override // mobi.sr.logic.car.upgrades.UpgradeSlot
    protected void updateConfigs(CarConfig config, CarVisual visual) {
        if (!isEmpty() && getBaseUpgrade() != null) {
            config.CAR_MASS_EASER += getWeight();
            config.TORQUE_BONUS = getBaseUpgrade().getTorque() + config.TORQUE_BONUS;
            List<BaseEngine.DynoPoint> points = config.DYNO_POINTS;
            List<BaseEngine.DynoPoint> newPoints = new ArrayList<>();
            int index = 0;
            for (BaseEngine.DynoPoint point : points) {
                BaseEngine.DynoPoint copyPoint = point.getCopy();
                if (getBaseUpgrade().getExhaustPoints().containsKey(Integer.valueOf(index))) {
                    float torqueDelta = getBaseUpgrade().getExhaustPoints().get(Integer.valueOf(index)).torque;
                    copyPoint.torque += torqueDelta;
                }
                newPoints.add(copyPoint);
                index++;
            }
            config.DYNO_POINTS = newPoints;
            config.SOUND_TYPE = getBaseUpgrade().getSoundType();
            visual.MUFFLER_IMAGE = getBaseUpgrade().getImage();
            return;
        }
        config.SOUND_TYPE = 0;
        visual.MUFFLER_IMAGE = "muffler_id1";
    }
}
