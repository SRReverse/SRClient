package mobi.sr.logic.car.base;

import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.upgrades.Upgrade;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.car.upgrades.UpgradeType;

/* JADX INFO: loaded from: classes3.dex */
public class BaseTurbo1 extends Upgrade implements ProtoConvertor<Base.BaseTurbo1Proto> {
    private float endRpm;
    private float psi;
    private float startRpm;

    private BaseTurbo1() {
        this.psi = 0.0f;
        this.startRpm = 0.0f;
        this.endRpm = 0.0f;
        setType(UpgradeType.TURBO_1);
    }

    @Override // mobi.sr.logic.car.upgrades.Upgrade
    protected Upgrade getCopy() {
        BaseTurbo1 copy = new BaseTurbo1();
        copy.fromProto(toProto());
        return copy;
    }

    public BaseTurbo1(int baseId) {
        super(baseId, UpgradeType.TURBO_1);
        this.psi = 0.0f;
        this.startRpm = 0.0f;
        this.endRpm = 0.0f;
    }

    public float getPsi() {
        return this.psi;
    }

    public void setPsi(float psi) {
        this.psi = psi;
    }

    public float getStartRpm() {
        return this.startRpm;
    }

    public void setStartRpm(float startRpm) {
        this.startRpm = startRpm;
    }

    public float getEndRpm() {
        return this.endRpm;
    }

    public void setEndRpm(float endRpm) {
        this.endRpm = endRpm;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(Base.BaseTurbo1Proto proto) {
        reset();
        super.initFromProto(proto.getBase());
        this.psi = proto.getPsi();
        this.startRpm = proto.getStartRpm();
        this.endRpm = proto.getEndRpm();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public Base.BaseTurbo1Proto toProto() {
        Base.BaseTurbo1Proto.Builder builder = Base.BaseTurbo1Proto.newBuilder();
        builder.setBase(super.packToProto());
        builder.setPsi(this.psi);
        builder.setStartRpm(this.startRpm);
        builder.setEndRpm(this.endRpm);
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
