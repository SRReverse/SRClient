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
public class BaseTimingGear extends Upgrade implements ProtoConvertor<Base.BaseTimingGearProto> {
    private List<String> classes;

    public BaseTimingGear(int baseId) {
        super(baseId, UpgradeType.TIMING_GEAR);
        this.classes = new LinkedList();
    }

    private BaseTimingGear() {
        this.classes = new LinkedList();
        setType(UpgradeType.TIMING_GEAR);
    }

    public List<String> getClasses() {
        return this.classes;
    }

    public void setClasses(List<String> classes) {
        this.classes = classes;
    }

    @Override // mobi.sr.logic.car.upgrades.Upgrade
    protected Upgrade getCopy() {
        BaseTimingGear copy = new BaseTimingGear();
        copy.fromProto(toProto());
        return copy;
    }

    @Override // mobi.sr.logic.car.upgrades.Upgrade
    public boolean checkUpgrade(UserCar car, UpgradeSlotType slotType) {
        return this.classes.isEmpty() || this.classes.contains(car.getCarClass()) || this.carId == car.getId();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(Base.BaseTimingGearProto proto) {
        reset();
        super.initFromProto(proto.getBase());
        ProtocolStringList list = proto.getClassesList();
        for (String carClass : list) {
            this.classes.add(carClass);
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public Base.BaseTimingGearProto toProto() {
        Base.BaseTimingGearProto.Builder builder = Base.BaseTimingGearProto.newBuilder();
        builder.setBase(super.packToProto());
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
