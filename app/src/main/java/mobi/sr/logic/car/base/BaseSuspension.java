package mobi.sr.logic.car.base;

import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.upgrades.Upgrade;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.car.upgrades.UpgradeType;

/* JADX INFO: loaded from: classes3.dex */
public class BaseSuspension extends Upgrade implements ProtoConvertor<Base.BaseSuspensionProto> {
    private String cylinderImage;
    private float damping;
    private String pistonImage;

    private BaseSuspension() {
        this.cylinderImage = null;
        this.pistonImage = null;
        this.damping = 0.0f;
        setType(UpgradeType.SUSPENSION);
    }

    @Override // mobi.sr.logic.car.upgrades.Upgrade
    protected Upgrade getCopy() {
        BaseSuspension copy = new BaseSuspension();
        copy.fromProto(toProto());
        return copy;
    }

    public BaseSuspension(int baseId) {
        super(baseId, UpgradeType.SUSPENSION);
        this.cylinderImage = null;
        this.pistonImage = null;
        this.damping = 0.0f;
    }

    public String getCylinderImage() {
        return this.cylinderImage;
    }

    public void setCylinderImage(String cylinderImage) {
        this.cylinderImage = cylinderImage.intern();
    }

    public String getPistonImage() {
        return this.pistonImage;
    }

    public void setPistonImage(String pistonImage) {
        this.pistonImage = pistonImage.intern();
    }

    public float getDamping() {
        return this.damping;
    }

    public void setDamping(float damping) {
        this.damping = damping;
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
    public void fromProto(Base.BaseSuspensionProto proto) {
        reset();
        super.initFromProto(proto.getBase());
        this.damping = proto.getDamping();
        this.cylinderImage = proto.getCylinderImage().intern();
        this.pistonImage = proto.getPistonImage().intern();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public Base.BaseSuspensionProto toProto() {
        Base.BaseSuspensionProto.Builder builder = Base.BaseSuspensionProto.newBuilder();
        builder.setBase(super.packToProto());
        builder.setDamping(this.damping);
        builder.setCylinderImage(this.cylinderImage);
        builder.setPistonImage(this.pistonImage);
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
