package mobi.sr.logic.car.base;

import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.upgrades.Upgrade;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.car.upgrades.UpgradeType;

/* JADX INFO: loaded from: classes3.dex */
public class BaseSpring extends Upgrade implements ProtoConvertor<Base.BaseSpringProto> {
    private float frequency;
    private String image;

    private BaseSpring() {
        this.image = null;
        this.frequency = 0.0f;
        setType(UpgradeType.SPRING);
    }

    @Override // mobi.sr.logic.car.upgrades.Upgrade
    protected Upgrade getCopy() {
        BaseSpring copy = new BaseSpring();
        copy.fromProto(toProto());
        return copy;
    }

    public BaseSpring(int baseId) {
        super(baseId, UpgradeType.SPRING);
        this.image = null;
        this.frequency = 0.0f;
    }

    public String getImage() {
        return this.image;
    }

    public void setImage(String image) {
        this.image = image.intern();
    }

    public float getFrequency() {
        return this.frequency;
    }

    public void setFrequency(float frequency) {
        this.frequency = frequency;
    }

    @Override // mobi.sr.logic.car.upgrades.Upgrade
    public float getMin() {
        float value = super.getMin();
        if (value < 0.0f) {
            return 0.0f;
        }
        return value;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(Base.BaseSpringProto proto) {
        reset();
        super.initFromProto(proto.getBase());
        this.frequency = proto.getFrequency();
        this.image = proto.getImage().intern();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public Base.BaseSpringProto toProto() {
        Base.BaseSpringProto.Builder builder = Base.BaseSpringProto.newBuilder();
        builder.setBase(super.packToProto());
        builder.setFrequency(this.frequency);
        builder.setImage(this.image);
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
    }

    @Override // mobi.sr.logic.car.upgrades.Upgrade
    public boolean checkUpgrade(UserCar car, UpgradeSlotType type) {
        return true;
    }
}
