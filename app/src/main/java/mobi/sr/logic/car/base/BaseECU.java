package mobi.sr.logic.car.base;

import com.google.protobuf.ProtocolStringList;
import java.util.LinkedList;
import java.util.List;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.upgrades.Upgrade;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.car.upgrades.UpgradeType;

/* JADX INFO: loaded from: classes3.dex */
public class BaseECU extends Upgrade implements ProtoConvertor<Base.BaseECUProto> {
    private boolean antilag;
    private List<String> classes;
    private boolean fuelConfig;
    private float rpm;

    public BaseECU(int baseId) {
        super(baseId, UpgradeType.ECU);
        this.classes = new LinkedList();
        this.antilag = false;
        this.fuelConfig = false;
        this.rpm = 0.0f;
    }

    private BaseECU() {
        this.classes = new LinkedList();
        this.antilag = false;
        this.fuelConfig = false;
        this.rpm = 0.0f;
        setType(UpgradeType.ECU);
    }

    @Override // mobi.sr.logic.car.upgrades.Upgrade
    protected Upgrade getCopy() {
        BaseECU copy = new BaseECU();
        copy.fromProto(toProto());
        return copy;
    }

    public List<String> getClasses() {
        return this.classes;
    }

    public void setClasses(List<String> classes) {
        this.classes = classes;
    }

    public boolean isAntilag() {
        return this.antilag;
    }

    public void setAntilag(boolean antilag) {
        this.antilag = antilag;
    }

    public boolean isFuelConfig() {
        return this.fuelConfig;
    }

    public void setFuelConfig(boolean fuelConfig) {
        this.fuelConfig = fuelConfig;
    }

    public float getRpm() {
        return getGrade().applyPartial(this.rpm);
    }

    public void setRpm(float rpm) {
        this.rpm = rpm;
    }

    @Override // mobi.sr.logic.car.upgrades.Upgrade
    public boolean checkUpgrade(UserCar car, UpgradeSlotType slotType) {
        return this.classes.isEmpty() || this.classes.contains(car.getCarClass()) || this.carId == car.getId();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(Base.BaseECUProto proto) {
        reset();
        super.initFromProto(proto.getBase());
        ProtocolStringList list = proto.getClassesList();
        for (String carClass : list) {
            this.classes.add(carClass);
        }
        this.antilag = proto.getAntilag();
        this.fuelConfig = proto.getFuelConfig();
        this.rpm = proto.getRpm();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public Base.BaseECUProto toProto() {
        Base.BaseECUProto.Builder builder = Base.BaseECUProto.newBuilder();
        builder.setBase(super.packToProto());
        for (String carClass : this.classes) {
            builder.addClasses(carClass);
        }
        builder.setAntilag(this.antilag);
        builder.setFuelConfig(this.fuelConfig);
        builder.setRpm(this.rpm);
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.classes.clear();
        this.antilag = false;
        this.fuelConfig = false;
        this.rpm = 0.0f;
    }
}
