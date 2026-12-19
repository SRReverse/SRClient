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
public class BaseIntake extends Upgrade implements ProtoConvertor<Base.BaseIntakeProto> {
    private float boostMultipler;
    private List<String> classes;
    private String image;
    private float startRpm;

    public BaseIntake(int baseId) {
        super(baseId);
        this.boostMultipler = 1.0f;
        this.startRpm = 0.0f;
        this.image = null;
        this.classes = new LinkedList();
    }

    private BaseIntake() {
        this.boostMultipler = 1.0f;
        this.startRpm = 0.0f;
        this.image = null;
        this.classes = new LinkedList();
    }

    public float getBoostMultipler() {
        return getGrade().applyPartial(this.boostMultipler);
    }

    public void setBoostMultipler(float boostMultipler) {
        this.boostMultipler = boostMultipler;
    }

    public float getStartRpm() {
        return getGrade().applyPartial(this.startRpm);
    }

    public void setStartRpm(float startRpm) {
        this.startRpm = startRpm;
    }

    public String getImage() {
        return this.image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public List<String> getClasses() {
        return this.classes;
    }

    public void setClasses(List<String> classes) {
        this.classes = classes;
    }

    @Override // mobi.sr.logic.car.upgrades.Upgrade
    protected Upgrade getCopy() {
        BaseIntake copy = new BaseIntake();
        copy.fromProto(toProto());
        return copy;
    }

    @Override // mobi.sr.logic.car.upgrades.Upgrade
    public boolean checkUpgrade(UserCar car, UpgradeSlotType slotType) {
        return this.classes.isEmpty() || this.classes.contains(car.getCarClass()) || this.carId == car.getId();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(Base.BaseIntakeProto proto) {
        reset();
        super.initFromProto(proto.getBase());
        setType(UpgradeType.valueOf(proto.getType()));
        this.boostMultipler = proto.getBoostMultipler();
        this.startRpm = proto.getStartRpm();
        if (proto.hasImage()) {
            this.image = proto.getImage();
        }
        ProtocolStringList list = proto.getClassesList();
        for (String carClass : list) {
            this.classes.add(carClass);
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public Base.BaseIntakeProto toProto() {
        Base.BaseIntakeProto.Builder builder = Base.BaseIntakeProto.newBuilder();
        builder.setBase(super.packToProto());
        builder.setType(getType().toString());
        builder.setBoostMultipler(this.boostMultipler);
        builder.setStartRpm(this.startRpm);
        if (this.image != null) {
            builder.setImage(this.image);
        }
        for (String carClass : this.classes) {
            builder.addClasses(carClass);
        }
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.boostMultipler = 1.0f;
        this.startRpm = 0.0f;
        this.image = null;
        this.classes.clear();
        this.carId = -1L;
    }
}
