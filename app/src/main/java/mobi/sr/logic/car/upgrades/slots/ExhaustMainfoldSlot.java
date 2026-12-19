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
public class ExhaustMainfoldSlot extends UpgradeSlot<BaseExhaust> {
    public ExhaustMainfoldSlot(long carId) {
        super(carId, UpgradeType.EXHAUST_MAINFOLD, UpgradeSlotType.EXHAUST_MAINFOLD_SLOT);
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
        }
    }
}
