package mobi.sr.logic.car.base;

import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.upgrades.Upgrade;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.car.upgrades.UpgradeType;

/* JADX INFO: loaded from: classes3.dex */
public class BasePneumo extends Upgrade implements ProtoConvertor<Base.BasePneumoProto> {
    private float clirence;

    private BasePneumo() {
        this.clirence = 0.0f;
        setType(UpgradeType.PNEUMATIC_SUSPENSION);
    }

    @Override // mobi.sr.logic.car.upgrades.Upgrade
    protected Upgrade getCopy() {
        BasePneumo copy = new BasePneumo();
        copy.fromProto(toProto());
        return copy;
    }

    public BasePneumo(int baseId) {
        super(baseId, UpgradeType.PNEUMATIC_SUSPENSION);
        this.clirence = 0.0f;
    }

    public float getClirence() {
        return this.clirence;
    }

    public void setClirence(float clirence) {
        this.clirence = clirence;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(Base.BasePneumoProto proto) {
        reset();
        super.initFromProto(proto.getBase());
        setClirence(proto.getClirence());
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public Base.BasePneumoProto toProto() {
        Base.BasePneumoProto.Builder builder = Base.BasePneumoProto.newBuilder();
        builder.setBase(super.packToProto());
        builder.setClirence(this.clirence);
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
