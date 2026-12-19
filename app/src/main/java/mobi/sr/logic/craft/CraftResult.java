package mobi.sr.logic.craft;

import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.Craft;
import mobi.sr.logic.car.upgrades.CarUpgrade;

/* JADX INFO: loaded from: classes3.dex */
public class CraftResult implements ProtoConvertor<Craft.CraftResultProto> {
    private boolean success = false;
    private long carId = 0;
    private long upgradeId = 0;
    private long blueprintId = 0;
    private long toolsId = 0;
    private CarUpgrade upgrade = null;

    public boolean isSuccess() {
        return this.success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public long getCarId() {
        return this.carId;
    }

    public void setCarId(long carId) {
        this.carId = carId;
    }

    public long getUpgradeId() {
        return this.upgradeId;
    }

    public void setUpgradeId(long upgradeId) {
        this.upgradeId = upgradeId;
    }

    public long getBlueprintId() {
        return this.blueprintId;
    }

    public void setBlueprintId(long blueprintId) {
        this.blueprintId = blueprintId;
    }

    public long getToolsId() {
        return this.toolsId;
    }

    public void setToolsId(long toolsId) {
        this.toolsId = toolsId;
    }

    public CarUpgrade getUpgrade() {
        return this.upgrade;
    }

    public void setUpgrade(CarUpgrade upgrade) {
        this.upgrade = upgrade;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(Craft.CraftResultProto proto) {
        reset();
        this.success = proto.getSuccess();
        this.carId = proto.getCarId();
        this.upgradeId = proto.getUpgradeId();
        this.blueprintId = proto.getBlueprintId();
        this.toolsId = proto.getToolsId();
        if (proto.hasUpgrade()) {
            this.upgrade = CarUpgrade.newInstance(proto.getUpgrade());
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public Craft.CraftResultProto toProto() {
        Craft.CraftResultProto.Builder builder = Craft.CraftResultProto.newBuilder();
        builder.setSuccess(this.success);
        builder.setCarId(this.carId);
        builder.setUpgradeId(this.upgradeId);
        builder.setBlueprintId(this.blueprintId);
        builder.setToolsId(this.toolsId);
        if (this.upgrade != null) {
            builder.setUpgrade(this.upgrade.toProto());
        }
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.success = false;
        this.upgrade = null;
    }
}
