package mobi.sr.logic.car.upgrades.slots;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import mobi.sr.logic.car.ACar;
import mobi.sr.logic.car.CarConfig;
import mobi.sr.logic.car.CarVisual;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.base.BaseCamshaft;
import mobi.sr.logic.car.base.BaseEngine;
import mobi.sr.logic.car.upgrades.UpgradeSlot;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.car.upgrades.UpgradeType;

/* JADX INFO: loaded from: classes3.dex */
public class CamshaftSlot extends UpgradeSlot<BaseCamshaft> {
    public CamshaftSlot(long carId) {
        super(carId, UpgradeType.CAMSHAFTS, UpgradeSlotType.CAMSHAFT_SLOT);
    }

    @Override // mobi.sr.logic.car.upgrades.UpgradeSlot
    protected void updateConfigs(CarConfig config, CarVisual visual) {
        if (!isEmpty() && getBaseUpgrade() != null) {
            config.CAR_MASS_EASER += getWeight();
            List<BaseEngine.DynoPoint> points = config.DYNO_POINTS;
            List<BaseEngine.DynoPoint> newPoints = new ArrayList<>();
            for (BaseEngine.DynoPoint point : points) {
                BaseEngine.DynoPoint copyPoint = point.getCopy();
                int index = (int) point.rpm;
                if (getBaseUpgrade().getCamshaftPoints().containsKey(Integer.valueOf(index))) {
                    float torqueDelta = getBaseUpgrade().getCamshaftPoints().get(Integer.valueOf(index)).torque;
                    copyPoint.torque += torqueDelta;
                }
                newPoints.add(copyPoint);
            }
            Collection<BaseCamshaft.CamshaftSwapPoint> swapVals = getBaseUpgrade().getCamshaftSwapPoints().values();
            for (BaseCamshaft.CamshaftSwapPoint swapVal : swapVals) {
                swapPoint(newPoints, swapVal.index1, swapVal.index2);
            }
            config.DYNO_POINTS = newPoints;
            config.ADDITION_RPM = getBaseUpgrade().getRpm() + config.ADDITION_RPM;
            config.CUT_OFF_RPM = getBaseUpgrade().getRpm() + config.CUT_OFF_RPM;
        }
    }

    private void swapPoint(List<BaseEngine.DynoPoint> points, int index1, int index2) {
        if (index1 != index2 && index1 >= 0 && index1 <= points.size() && index2 >= 0 && index2 <= points.size()) {
            float swapTorque1 = points.get(index1).torque;
            float swapTorque2 = points.get(index2).torque;
            points.get(index1).torque = swapTorque2;
            points.get(index2).torque = swapTorque1;
        }
    }

    @Override // mobi.sr.logic.car.upgrades.UpgradeSlot
    public boolean isLocked(UserCar car) {
        ACar.EngineUpgrade engineUpgrade = car.getEngineUpgrade(ACar.EngineUpgradeType.CAMSHAFT);
        return super.isLocked(car) || !engineUpgrade.isMaxLevel();
    }
}
