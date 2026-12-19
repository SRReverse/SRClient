package mobi.sr.logic.car.upgrades.slots;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mobi.sr.logic.car.CarConfig;
import mobi.sr.logic.car.CarVisual;
import mobi.sr.logic.car.base.BaseTransmission;
import mobi.sr.logic.car.upgrades.UpgradeSlot;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.car.upgrades.UpgradeType;

/* JADX INFO: loaded from: classes3.dex */
public class TransmissionSlot extends UpgradeSlot<BaseTransmission> {
    private Map<Integer, Float> settings;

    public TransmissionSlot(long carId) {
        super(carId, UpgradeType.TRANSMISSION, UpgradeSlotType.TRANSMISSION_SLOT);
        this.settings = null;
        this.settings = new HashMap();
    }

    public void setTransmissionSettings(Map<Integer, Float> settings) {
        this.settings = settings;
    }

    @Override // mobi.sr.logic.car.upgrades.UpgradeSlot
    public void updateConfigs(CarConfig carConfig, CarVisual visual) {
        if (!isEmpty() && getBaseUpgrade() != null) {
            carConfig.GEARS = getBaseUpgrade().getGears().size() - 2;
            carConfig.GEARS_POINTS.clear();
            List<BaseTransmission.GearPoint> baseGearsList = getBaseUpgrade().getGears();
            for (BaseTransmission.GearPoint gearPoint : baseGearsList) {
                carConfig.GEARS_POINTS.add(new BaseTransmission.GearPoint(gearPoint.gearNumber, gearPoint.gearValue));
            }
            carConfig.MAIN_GEAR = getBaseUpgrade().getMainGear();
            carConfig.SHIFT_SPEED = getBaseUpgrade().getShiftSpeed();
            if (this.settings != null) {
                for (BaseTransmission.GearPoint point : carConfig.GEARS_POINTS) {
                    if (this.settings.containsKey(Integer.valueOf(point.gearNumber))) {
                        point.gearValue = this.settings.get(Integer.valueOf(point.gearNumber)).floatValue();
                    }
                }
            }
        }
    }
}
