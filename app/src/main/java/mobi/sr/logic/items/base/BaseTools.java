package mobi.sr.logic.items.base;

import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.logic.items.ItemType;

/* JADX INFO: loaded from: classes3.dex */
public class BaseTools extends BaseItem implements ProtoConvertor<Base.BaseToolsProto> {
    private float bonus;

    public BaseTools(int baseId) {
        super(baseId, ItemType.TOOLS);
        this.bonus = 0.0f;
    }

    public float getBonus() {
        return this.bonus;
    }

    public void setBonus(float bonus) {
        this.bonus = bonus;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(Base.BaseToolsProto proto) {
        super.initFromProto(proto.getBase());
        this.bonus = proto.getBonus();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public Base.BaseToolsProto toProto() {
        Base.BaseToolsProto.Builder builder = Base.BaseToolsProto.newBuilder();
        builder.setBase(super.packToProto());
        builder.setBonus(this.bonus);
        return builder.build();
    }
}
