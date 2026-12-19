package mobi.sr.logic.car.base;

import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.upgrades.Upgrade;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.car.upgrades.UpgradeType;

/* JADX INFO: loaded from: classes3.dex */
public class BaseTurbo2 extends Upgrade implements ProtoConvertor<Base.BaseTurbo2Proto> {
    private float endRpm;
    private float psi;
    private float startRpm;

    private BaseTurbo2() {
        this.psi = 0.0f;
        this.startRpm = 0.0f;
        this.endRpm = 0.0f;
        setType(UpgradeType.TURBO_2);
    }

    @Override // mobi.sr.logic.car.upgrades.Upgrade
    protected Upgrade getCopy() {
        BaseTurbo2 copy = new BaseTurbo2();
        copy.fromProto(toProto());
        return copy;
    }

    public BaseTurbo2(int baseId) {
        super(baseId, UpgradeType.TURBO_2);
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
    public void fromProto(Base.BaseTurbo2Proto proto) {
        reset();
        super.initFromProto(proto.getBase());
        this.psi = proto.getPsi();
        this.startRpm = proto.getStartRpm();
        this.endRpm = proto.getEndRpm();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public Base.BaseTurbo2Proto toProto() {
        Base.BaseTurbo2Proto.Builder builder = Base.BaseTurbo2Proto.newBuilder();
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
