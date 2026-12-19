package mobi.sr.logic.car.base;

import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.enums.BrakeType;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.upgrades.Upgrade;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.car.upgrades.UpgradeType;

/* JADX INFO: loaded from: classes3.dex */
public class BaseBrake extends Upgrade implements ProtoConvertor<Base.BaseBrakeProto> {
    private String image;
    private float radius;
    private String supportImage;
    private float supportWidth;
    private BrakeType type;

    private BaseBrake() {
        this.image = null;
        this.supportImage = null;
        this.radius = 0.0f;
        this.supportWidth = 0.0f;
        this.type = BrakeType.BARREL;
        setType(UpgradeType.BRAKE);
    }

    @Override // mobi.sr.logic.car.upgrades.Upgrade
    protected Upgrade getCopy() {
        BaseBrake copy = new BaseBrake();
        copy.fromProto(toProto());
        return copy;
    }

    public BaseBrake(int baseId) {
        super(baseId, UpgradeType.BRAKE);
        this.image = null;
        this.supportImage = null;
        this.radius = 0.0f;
        this.supportWidth = 0.0f;
        this.type = BrakeType.BARREL;
    }

    public String getImage() {
        return this.image;
    }

    public void setImage(String image) {
        this.image = image.intern();
    }

    public String getSupportImage() {
        return this.supportImage;
    }

    public void setSupportImage(String supportImage) {
        this.supportImage = supportImage.intern();
    }

    public float getRadius() {
        return this.radius;
    }

    public void setRadius(float radius) {
        this.radius = radius;
    }

    public BrakeType getBrakeType() {
        return this.type;
    }

    public void setBrakeType(BrakeType type) {
        this.type = type;
    }

    public float getSupportWidth() {
        return this.supportWidth;
    }

    public void setSupportWidth(float supportWidth) {
        this.supportWidth = supportWidth;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(Base.BaseBrakeProto proto) {
        reset();
        super.initFromProto(proto.getBase());
        this.radius = proto.getRadius();
        this.supportWidth = proto.getSupportWidth();
        this.type = BrakeType.valueOf(proto.getType());
        this.image = proto.getImage().intern();
        this.supportImage = proto.getSupportImage().intern();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public Base.BaseBrakeProto toProto() {
        Base.BaseBrakeProto.Builder builder = Base.BaseBrakeProto.newBuilder();
        builder.setBase(super.packToProto());
        builder.setRadius(this.radius);
        builder.setSupportWidth(this.supportWidth);
        builder.setType(this.type.toString());
        builder.setImage(this.image);
        builder.setSupportImage(this.supportImage);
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
