package mobi.sr.logic.car.upgrades;

import com.google.protobuf.InvalidProtocolBufferException;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.GradeEnum;
import mobi.sr.common.proto.compiled.UpgradeEnum;
import mobi.sr.logic.money.Money;

/* JADX INFO: loaded from: classes3.dex */
public class CarUpgrade implements ProtoConvertor<mobi.sr.common.proto.compiled.CarUpgrade.CarUpgradeProto> {
    private int baseId;
    private Upgrade baseUpgrade;
    private long carId;
    private float current;
    private UpgradeGrade grade;
    private long id;
    private boolean isPacked;
    private UpgradeType type;

    private CarUpgrade() {
        this.id = 0L;
        this.carId = 0L;
        this.current = 0.0f;
        this.isPacked = true;
        this.baseId = 0;
        this.type = UpgradeType.NONE;
        this.baseUpgrade = null;
        this.grade = UpgradeGrade.WHITE;
    }

    public static CarUpgrade valueOf(byte[] bytes) {
        if (bytes == null) {
            return null;
        }
        try {
            return newInstance(mobi.sr.common.proto.compiled.CarUpgrade.CarUpgradeProto.parseFrom(bytes));
        } catch (InvalidProtocolBufferException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static CarUpgrade newInstance(mobi.sr.common.proto.compiled.CarUpgrade.CarUpgradeProto proto) {
        CarUpgrade instance = new CarUpgrade();
        instance.fromProto(proto);
        return instance;
    }

    public CarUpgrade(long id, int baseId, UpgradeType type) {
        this.id = 0L;
        this.carId = 0L;
        this.current = 0.0f;
        this.isPacked = true;
        this.baseId = 0;
        this.type = UpgradeType.NONE;
        this.baseUpgrade = null;
        this.grade = UpgradeGrade.WHITE;
        this.id = id;
        this.baseId = baseId;
        this.type = type;
    }

    public CarUpgrade getCopy() {
        CarUpgrade copy = new CarUpgrade();
        copy.fromProto(toProto());
        return copy;
    }

    public CarUpgrade getNetxGradeCopy() {
        CarUpgrade copy = getCopy();
        if (getGrade().isHasNext()) {
            copy.updateGrade(getGrade().getNextGrade());
        }
        return copy;
    }

    public long getId() {
        return this.id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getCarId() {
        return this.carId;
    }

    public void setCarId(long carId) {
        this.carId = carId;
    }

    float getCurrent() {
        if (this.current > getBaseUpgrade().getMax()) {
            this.current = getBaseUpgrade().getMax();
        } else if (this.current < getBaseUpgrade().getMin()) {
            this.current = getBaseUpgrade().getMin();
        }
        return this.current;
    }

    public boolean isCanCofig() {
        return Math.abs(getBaseUpgrade().getMax() - getBaseUpgrade().getMin()) != 0.0f;
    }

    public void setCurrent(float current) {
        this.current = current;
    }

    public int getBaseId() {
        return this.baseId;
    }

    public void setBaseId(int baseId) {
        this.baseId = baseId;
    }

    public UpgradeType getType() {
        return this.type;
    }

    public void setType(UpgradeType type) {
        this.type = type;
    }

    public Upgrade getBaseUpgrade() {
        if (this.baseUpgrade == null) {
            if (UpgradeFactory.isUpgradeExist(getBaseId(), getType())) {
                this.baseUpgrade = UpgradeFactory.createUpgrade(getBaseId(), getType()).getCopy();
                if (getGrade().getIndex() < this.baseUpgrade.getGrade().getIndex()) {
                    setGrade(this.baseUpgrade.getGrade());
                }
                this.baseUpgrade.setGrade(getGrade());
                this.baseUpgrade.setCarId(getCarId());
            } else {
                System.err.println("WARNING: missing upgrade id: " + getBaseId() + " type: " + getType());
            }
        }
        return this.baseUpgrade;
    }

    public boolean isPacked() {
        return this.isPacked;
    }

    public void unpack(long carId) {
        this.isPacked = false;
        setCarId(carId);
    }

    public UpgradeGrade getGrade() {
        return this.grade;
    }

    public void setGrade(UpgradeGrade grade) {
        this.grade = grade;
    }

    public void updateGrade(UpgradeGrade grade) {
        setGrade(grade);
        if (getBaseUpgrade() != null) {
            getBaseUpgrade().setGrade(grade);
        }
    }

    public void repack() {
        this.isPacked = true;
        setCarId(0L);
    }

    public Money getSellPrice() {
        Money sellPrice = getBaseUpgrade().getSellPrice();
        Money.MoneyBuilder mb = Money.newBuilder();
        mb.setUpgradePoints(getGrade().getUpgradePointsSellCost());
        sellPrice.deposit(mb.build());
        return sellPrice;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(mobi.sr.common.proto.compiled.CarUpgrade.CarUpgradeProto proto) {
        reset();
        this.id = proto.getId();
        this.carId = proto.getCarId();
        this.current = proto.getCurrent();
        this.isPacked = proto.getIsPacked();
        this.baseId = proto.getBaseId();
        this.type = UpgradeType.valueOf(proto.getType().toString());
        this.grade = UpgradeGrade.valueOf(proto.getGrade().toString());
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.CarUpgrade.CarUpgradeProto toProto() {
        mobi.sr.common.proto.compiled.CarUpgrade.CarUpgradeProto.Builder builder = mobi.sr.common.proto.compiled.CarUpgrade.CarUpgradeProto.newBuilder();
        builder.setId(this.id);
        builder.setCarId(this.carId);
        builder.setCurrent(this.current);
        builder.setIsPacked(this.isPacked);
        builder.setBaseId(this.baseId);
        builder.setType(UpgradeEnum.UpgradeType.valueOf(this.type.toString()));
        builder.setGrade(GradeEnum.UpgradeGrade.valueOf(this.grade.toString()));
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
    }

    public String toString() {
        StringBuilder builder = new StringBuilder();
        builder.append("{");
        builder.append("id: ").append(this.id).append(", ");
        builder.append("baseId: ").append(this.baseId).append(", ");
        builder.append("type: ").append(this.type);
        builder.append("}");
        return builder.toString();
    }
}
