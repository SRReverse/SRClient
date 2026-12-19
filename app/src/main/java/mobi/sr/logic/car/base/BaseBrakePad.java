package mobi.sr.logic.car.base;

import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.upgrades.Upgrade;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.car.upgrades.UpgradeType;

/* JADX INFO: loaded from: classes3.dex */
public class BaseBrakePad extends Upgrade implements ProtoConvertor<Base.BaseBrakePadProto> {
    private float coefficient;

    private BaseBrakePad() {
        this.coefficient = 0.0f;
        setType(UpgradeType.BRAKE_PAD);
    }

    @Override // mobi.sr.logic.car.upgrades.Upgrade
    protected Upgrade getCopy() {
        BaseBrakePad copy = new BaseBrakePad();
        copy.fromProto(toProto());
        return copy;
    }

    public BaseBrakePad(int baseId) {
        super(baseId, UpgradeType.BRAKE_PAD);
        this.coefficient = 0.0f;
    }

    public float getCoefficient() {
        return getGrade().applyUp(this.coefficient);
    }

    public void setCoefficient(float coefficient) {
        this.coefficient = coefficient;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(Base.BaseBrakePadProto proto) {
        reset();
        super.initFromProto(proto.getBase());
        this.coefficient = proto.getCoefficient();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public Base.BaseBrakePadProto toProto() {
        Base.BaseBrakePadProto.Builder builder = Base.BaseBrakePadProto.newBuilder();
        builder.setBase(super.packToProto());
        builder.setCoefficient(this.coefficient);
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
