package mobi.sr.logic.car.base;

import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.upgrades.Upgrade;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.car.upgrades.UpgradeType;

/* JADX INFO: loaded from: classes3.dex */
public class BaseTires extends Upgrade implements ProtoConvertor<Base.BaseTiresProto> {
    private int color;
    private float friction;
    private float frictionCoefficient;
    private String image;
    private float radius;
    private float side;
    private float temperatureCoefficient;
    private float width;

    private BaseTires() {
        this.image = null;
        this.radius = 0.0f;
        this.width = 0.0f;
        this.side = 0.0f;
        this.friction = 0.0f;
        this.frictionCoefficient = 0.0f;
        this.temperatureCoefficient = 0.0f;
        this.color = 0;
        setType(UpgradeType.TIRES);
    }

    @Override // mobi.sr.logic.car.upgrades.Upgrade
    protected Upgrade getCopy() {
        BaseTires copy = new BaseTires();
        copy.fromProto(toProto());
        return copy;
    }

    public BaseTires(int baseId) {
        super(baseId, UpgradeType.TIRES);
        this.image = null;
        this.radius = 0.0f;
        this.width = 0.0f;
        this.side = 0.0f;
        this.friction = 0.0f;
        this.frictionCoefficient = 0.0f;
        this.temperatureCoefficient = 0.0f;
        this.color = 0;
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

    public float getWidth() {
        return this.width;
    }

    public void setWidth(float width) {
        this.width = width;
    }

    public float getSide() {
        return this.side;
    }

    public void setSide(float side) {
        this.side = side;
    }

    public float getFriction() {
        return getGrade().applyUp(this.friction);
    }

    public void setFriction(float friction) {
        this.friction = friction;
    }

    public float getFrictionCoefficient() {
        return getGrade().applyUp(this.frictionCoefficient);
    }

    public void setFrictionCoefficient(float frictionCoefficient) {
        this.frictionCoefficient = frictionCoefficient;
    }

    public float getTemperatureCoefficient() {
        return this.temperatureCoefficient;
    }

    public void setTemperatureCoefficient(float temperatureCoefficient) {
        this.temperatureCoefficient = temperatureCoefficient;
    }

    public int getColor() {
        return this.color;
    }

    public void setColor(int color) {
        this.color = color;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(Base.BaseTiresProto proto) {
        reset();
        super.initFromProto(proto.getBase());
        this.radius = proto.getRadius();
        this.width = proto.getWidth();
        this.side = proto.getSide();
        this.friction = proto.getFriction();
        this.frictionCoefficient = proto.getFrictionCoefficient();
        this.temperatureCoefficient = proto.getTemperatureCoefficient();
        this.image = proto.getImage().intern();
        this.color = proto.getColor();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public Base.BaseTiresProto toProto() {
        Base.BaseTiresProto.Builder builder = Base.BaseTiresProto.newBuilder();
        builder.setBase(super.packToProto());
        builder.setRadius(this.radius);
        builder.setWidth(this.width);
        builder.setSide(this.side);
        builder.setFriction(this.friction);
        builder.setFrictionCoefficient(this.frictionCoefficient);
        builder.setTemperatureCoefficient(this.temperatureCoefficient);
        builder.setImage(this.image);
        builder.setColor(this.color);
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
    }

    @Override // mobi.sr.logic.car.upgrades.Upgrade
    public boolean checkUpgrade(UserCar car, UpgradeSlotType type) {
        float diskRadius = 0.0f;
        if (type == UpgradeSlotType.TIRES_SLOT) {
            if (car.getDiskSlot().isEmpty()) {
                diskRadius = car.getConfig().DISK_SIZE;
            } else {
                diskRadius = car.getDiskSlot().getBaseUpgrade().getRadius();
            }
        }
        if (type == UpgradeSlotType.FRONT_TIRES_SLOT) {
            if (car.getFrontDiskSlot().isEmpty()) {
                diskRadius = car.getConfig().FRONT_DISK_SIZE;
            } else {
                diskRadius = car.getFrontDiskSlot().getBaseUpgrade().getRadius();
            }
        }
        if (diskRadius != getRadius()) {
            return false;
        }
        float inchW = getWidth() * 0.04f;
        float inchH = getSide() * inchW * 0.01f;
        float tiresR = getRadius() + inchH;
        return !(tiresR > car.getBaseCar().getArcRadius());
    }
}
