package mobi.sr.logic.car.base;

import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.upgrades.Upgrade;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.car.upgrades.UpgradeType;

/* JADX INFO: loaded from: classes3.dex */
public class BaseDisk extends Upgrade implements ProtoConvertor<Base.BaseDiskProto> {
    private String image;
    private float radius;

    private BaseDisk() {
        this.image = null;
        this.radius = 0.0f;
        setType(UpgradeType.DISK);
    }

    @Override // mobi.sr.logic.car.upgrades.Upgrade
    protected Upgrade getCopy() {
        BaseDisk copy = new BaseDisk();
        copy.fromProto(toProto());
        return copy;
    }

    public BaseDisk(int baseId) {
        super(baseId, UpgradeType.DISK);
        this.image = null;
        this.radius = 0.0f;
    }

    public String getImage() {
        return this.image;
    }

    public void setImage(String image) {
        this.image = image.intern();
    }

    public float getRadius() {
        return this.radius;
    }

    public void setRadius(float radius) {
        this.radius = radius;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(Base.BaseDiskProto proto) {
        reset();
        super.initFromProto(proto.getBase());
        this.radius = proto.getRadius();
        this.image = proto.getImage().intern();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public Base.BaseDiskProto toProto() {
        Base.BaseDiskProto.Builder builder = Base.BaseDiskProto.newBuilder();
        builder.setBase(super.packToProto());
        builder.setRadius(this.radius);
        builder.setImage(this.image);
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
    }

    @Override // mobi.sr.logic.car.upgrades.Upgrade
    public boolean checkUpgrade(UserCar car, UpgradeSlotType type) {
        return getRadius() <= ((float) car.getBaseCar().getMaxDiskSize());
    }
}
