package mobi.sr.logic.car.base;

import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.upgrades.Upgrade;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.car.upgrades.UpgradeType;

/* JADX INFO: loaded from: classes3.dex */
public class BaseTuning extends Upgrade implements ProtoConvertor<Base.BaseTuningProto> {
    private int baseCarId;
    private String image;
    private boolean isPainting;
    private boolean isShowIntercooler;
    private float tuningClirence;

    private BaseTuning() {
        this.image = null;
        this.baseCarId = -1;
        this.isPainting = false;
        this.isShowIntercooler = false;
        this.tuningClirence = 0.0f;
    }

    @Override // mobi.sr.logic.car.upgrades.Upgrade
    protected Upgrade getCopy() {
        BaseTuning copy = new BaseTuning();
        copy.fromProto(toProto());
        return copy;
    }

    public BaseTuning(int baseId) {
        super(baseId);
        this.image = null;
        this.baseCarId = -1;
        this.isPainting = false;
        this.isShowIntercooler = false;
        this.tuningClirence = 0.0f;
    }

    public BaseTuning(int baseId, UpgradeType type) {
        super(baseId, type);
        this.image = null;
        this.baseCarId = -1;
        this.isPainting = false;
        this.isShowIntercooler = false;
        this.tuningClirence = 0.0f;
    }

    public String getImage() {
        return this.image;
    }

    public void setImage(String image) {
        this.image = image.intern();
    }

    public int getBaseCarId() {
        return this.baseCarId;
    }

    public void setBaseCarId(int baseCarId) {
        this.baseCarId = baseCarId;
    }

    public boolean isUniversal() {
        return getBaseCarId() == -1;
    }

    public boolean isPainting() {
        return this.isPainting;
    }

    public void setPainting(boolean isPainting) {
        this.isPainting = isPainting;
    }

    public boolean isShowIntercooler() {
        return this.isShowIntercooler;
    }

    public void setShowIntercooler(boolean showIntercooler) {
        this.isShowIntercooler = showIntercooler;
    }

    public float getTuningClirence() {
        return this.tuningClirence;
    }

    public void setTuningClirence(float tuningClirence) {
        this.tuningClirence = tuningClirence;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(Base.BaseTuningProto proto) {
        reset();
        super.initFromProto(proto.getBase());
        this.baseCarId = proto.getBaseCarId();
        this.image = proto.getImage().intern();
        setType(UpgradeType.valueOf(proto.getType()));
        this.isPainting = proto.getIsPainting();
        this.tuningClirence = proto.getTuningClirence();
        this.isShowIntercooler = proto.getIsShowIntercooler();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public Base.BaseTuningProto toProto() {
        Base.BaseTuningProto.Builder builder = Base.BaseTuningProto.newBuilder();
        builder.setBase(super.packToProto());
        builder.setBaseCarId(this.baseCarId);
        builder.setImage(this.image);
        builder.setType(getType().toString());
        builder.setIsPainting(this.isPainting);
        builder.setTuningClirence(this.tuningClirence);
        builder.setIsShowIntercooler(this.isShowIntercooler);
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.image = null;
        this.baseCarId = -1;
        this.isShowIntercooler = false;
    }

    @Override // mobi.sr.logic.car.upgrades.Upgrade
    public boolean checkUpgrade(UserCar car, UpgradeSlotType type) {
        int baseCarId = getBaseCarId();
        return baseCarId == -1 || baseCarId == car.getBaseId();
    }
}
