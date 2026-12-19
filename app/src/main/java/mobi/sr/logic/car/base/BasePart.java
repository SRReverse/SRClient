package mobi.sr.logic.car.base;

import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.upgrades.Upgrade;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.car.upgrades.UpgradeType;

/* JADX INFO: loaded from: classes3.dex */
public class BasePart extends Upgrade implements ProtoConvertor<Base.BasePartsProto> {
    float rimRazval;
    float rimSize;
    float weightDelta;

    public BasePart(int baseId) {
        super(baseId);
        this.rimSize = 0.0f;
        this.rimRazval = 0.0f;
        this.weightDelta = 0.0f;
    }

    private BasePart() {
        this.rimSize = 0.0f;
        this.rimRazval = 0.0f;
        this.weightDelta = 0.0f;
    }

    @Override // mobi.sr.logic.car.upgrades.Upgrade
    protected Upgrade getCopy() {
        BasePart copy = new BasePart();
        copy.fromProto(toProto());
        return copy;
    }

    public BasePart(int baseId, UpgradeType type) {
        super(baseId, type);
        this.rimSize = 0.0f;
        this.rimRazval = 0.0f;
        this.weightDelta = 0.0f;
    }

    public float getRimSize() {
        return this.rimSize;
    }

    public void setRimSize(float rimSize) {
        this.rimSize = rimSize;
    }

    public float getRimRazval() {
        return this.rimRazval;
    }

    public void setRimRazval(float rimRazval) {
        this.rimRazval = rimRazval;
    }

    public float getWeightDelta() {
        return getGrade().applyPartial(this.weightDelta);
    }

    public void setWeightDelta(float weightDelta) {
        this.weightDelta = weightDelta;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(Base.BasePartsProto proto) {
        reset();
        super.initFromProto(proto.getBase());
        setType(UpgradeType.valueOf(proto.getType()));
        this.rimSize = proto.getRimSize();
        this.rimRazval = proto.getRimRazval();
        this.weightDelta = proto.getWeightDelta();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public Base.BasePartsProto toProto() {
        Base.BasePartsProto.Builder builder = Base.BasePartsProto.newBuilder();
        builder.setBase(super.packToProto());
        builder.setType(getType().toString());
        builder.setRimSize(this.rimSize);
        builder.setRimRazval(this.rimRazval);
        builder.setWeightDelta(this.weightDelta);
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
