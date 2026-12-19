package mobi.sr.logic.items.base;

import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.common.proto.compiled.GradeEnum;
import mobi.sr.common.proto.compiled.UpgradeEnum;
import mobi.sr.logic.car.upgrades.UpgradeGrade;
import mobi.sr.logic.car.upgrades.UpgradeType;
import mobi.sr.logic.items.ItemType;

/* JADX INFO: loaded from: classes3.dex */
public class BaseBlueprint extends BaseItem implements ProtoConvertor<Base.BaseBlueprintProto> {
    private UpgradeGrade grade;
    private UpgradeType upgradeType;

    public BaseBlueprint(int baseId) {
        super(baseId, ItemType.BLUEPRINT);
        this.upgradeType = UpgradeType.NONE;
        this.grade = UpgradeGrade.WHITE;
    }

    public UpgradeType getUpgradeType() {
        return this.upgradeType;
    }

    public void setUpgradeType(UpgradeType upgradeType) {
        this.upgradeType = upgradeType;
    }

    public UpgradeGrade getGrade() {
        return this.grade;
    }

    public void setGrade(UpgradeGrade grade) {
        this.grade = grade;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(Base.BaseBlueprintProto proto) {
        super.initFromProto(proto.getBase());
        this.upgradeType = UpgradeType.valueOf(proto.getUpgradeType().toString());
        this.grade = UpgradeGrade.valueOf(proto.getGrade().toString());
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public Base.BaseBlueprintProto toProto() {
        Base.BaseBlueprintProto.Builder builder = Base.BaseBlueprintProto.newBuilder();
        builder.setBase(super.packToProto());
        builder.setUpgradeType(UpgradeEnum.UpgradeType.valueOf(this.upgradeType.toString()));
        builder.setGrade(GradeEnum.UpgradeGrade.valueOf(this.grade.toString()));
        return builder.build();
    }
}
