package mobi.sr.logic.car.base;

import java.util.ArrayList;
import java.util.List;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.upgrades.Upgrade;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.car.upgrades.UpgradeType;

/* JADX INFO: loaded from: classes3.dex */
public class BaseTransmission extends Upgrade implements ProtoConvertor<Base.BaseTransmissionProto> {
    private List<GearPoint> gears;
    private float mainGear;
    private float shiftSpeed;

    private BaseTransmission() {
        this.mainGear = 0.0f;
        this.shiftSpeed = 0.0f;
        this.gears = new ArrayList();
        setType(UpgradeType.TRANSMISSION);
    }

    @Override // mobi.sr.logic.car.upgrades.Upgrade
    protected Upgrade getCopy() {
        BaseTransmission copy = new BaseTransmission();
        copy.fromProto(toProto());
        return copy;
    }

    public BaseTransmission(int baseId) {
        super(baseId, UpgradeType.TRANSMISSION);
        this.mainGear = 0.0f;
        this.shiftSpeed = 0.0f;
        this.gears = new ArrayList();
    }

    public List<GearPoint> getGears() {
        return this.gears;
    }

    public void setGears(List<GearPoint> gears) {
        this.gears = gears;
    }

    public int getGearsCount() {
        return this.gears.size() - 2;
    }

    public float getMainGear() {
        return this.mainGear;
    }

    public void setMainGear(float mainGear) {
        this.mainGear = mainGear;
    }

    public float getShiftSpeed() {
        return getGrade().applyDown(this.shiftSpeed);
    }

    public void setShiftSpeed(float shiftSpeed) {
        this.shiftSpeed = shiftSpeed;
    }

    @Override // mobi.sr.logic.car.upgrades.Upgrade
    public boolean checkUpgrade(UserCar car, UpgradeSlotType type) {
        return true;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(Base.BaseTransmissionProto proto) {
        reset();
        super.initFromProto(proto.getBase());
        List<Base.BaseTransmissionProto.GearPointProto> gearsList = proto.getGearsList();
        for (Base.BaseTransmissionProto.GearPointProto gearPointProto : gearsList) {
            this.gears.add(new GearPoint(gearPointProto.getGearNumber(), gearPointProto.getGearValue()));
        }
        this.mainGear = proto.getMainGear();
        this.shiftSpeed = proto.getShiftSpeed();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public Base.BaseTransmissionProto toProto() {
        Base.BaseTransmissionProto.Builder builder = Base.BaseTransmissionProto.newBuilder();
        builder.setBase(super.packToProto());
        for (GearPoint gear : this.gears) {
            Base.BaseTransmissionProto.GearPointProto.Builder gearBuilder = Base.BaseTransmissionProto.GearPointProto.newBuilder();
            gearBuilder.setGearNumber(gear.gearNumber);
            gearBuilder.setGearValue(gear.gearValue);
            builder.addGears(gearBuilder.build());
        }
        builder.setMainGear(this.mainGear);
        builder.setShiftSpeed(this.shiftSpeed);
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.gears.clear();
    }

    public static class GearPoint {
        public int gearNumber;
        public float gearValue;

        public GearPoint(int gearNumber, float gearValue) {
            this.gearNumber = 0;
            this.gearValue = 0.0f;
            this.gearNumber = gearNumber;
            this.gearValue = gearValue;
        }
    }
}
