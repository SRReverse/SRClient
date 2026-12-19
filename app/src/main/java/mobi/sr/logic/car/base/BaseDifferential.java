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
public class BaseDifferential extends Upgrade implements ProtoConvertor<Base.BaseDifferentialProto> {
    private List<String> classes;
    private boolean driveChange;
    private float driveTraction;

    private BaseDifferential() {
        this.driveTraction = 0.0f;
        this.driveChange = false;
        this.classes = new LinkedList();
        setType(UpgradeType.DIFFERENTIAL);
    }

    @Override // mobi.sr.logic.car.upgrades.Upgrade
    protected Upgrade getCopy() {
        BaseDifferential copy = new BaseDifferential();
        copy.fromProto(toProto());
        return copy;
    }

    public BaseDifferential(int baseId) {
        super(baseId, UpgradeType.DIFFERENTIAL);
        this.driveTraction = 0.0f;
        this.driveChange = false;
        this.classes = new LinkedList();
    }

    public float getDriveTraction() {
        return this.driveTraction;
    }

    public void setDriveTraction(float driveTraction) {
        this.driveTraction = driveTraction;
    }

    public boolean isDriveChange() {
        return this.driveChange;
    }

    public void setDriveChange(boolean driveChange) {
        this.driveChange = driveChange;
    }

    public List<String> getClasses() {
        return this.classes;
    }

    public void setClasses(List<String> classes) {
        this.classes = classes;
    }

    @Override // mobi.sr.logic.car.upgrades.Upgrade
    public boolean checkUpgrade(UserCar car, UpgradeSlotType type) {
        return this.classes.isEmpty() || this.classes.contains(car.getCarClass()) || this.carId == car.getId();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(Base.BaseDifferentialProto proto) {
        reset();
        super.initFromProto(proto.getBase());
        this.driveTraction = proto.getDriveTraction();
        this.driveChange = proto.getDriveChange();
        ProtocolStringList list = proto.getClassesList();
        for (String carClass : list) {
            this.classes.add(carClass);
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public Base.BaseDifferentialProto toProto() {
        Base.BaseDifferentialProto.Builder builder = Base.BaseDifferentialProto.newBuilder();
        builder.setBase(super.packToProto());
        builder.setDriveTraction(this.driveTraction);
        builder.setDriveChange(this.driveChange);
        for (String carClass : this.classes) {
            builder.addClasses(carClass);
        }
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.classes.clear();
        this.carId = -1L;
    }
}
