package mobi.sr.logic.items.base;

import mobi.sr.common.proto.compiled.Base;
import mobi.sr.logic.items.ItemType;
import mobi.sr.logic.money.Money;

/* JADX INFO: loaded from: classes3.dex */
public abstract class BaseItem {
    private int baseId;
    private Money price;
    private ItemType type;
    private String icon = null;
    private int shopIndex = 0;

    public BaseItem(int baseId, ItemType type) {
        this.baseId = 0;
        this.type = ItemType.NONE;
        this.price = null;
        this.baseId = baseId;
        this.type = type;
        this.price = Money.newInstance();
    }

    public int getBaseId() {
        return this.baseId;
    }

    public void setBaseId(int baseId) {
        this.baseId = baseId;
    }

    public ItemType getType() {
        return this.type;
    }

    public void setType(ItemType type) {
        this.type = type;
    }

    public Money getPrice() {
        return this.price;
    }

    public void setPrice(Money price) {
        this.price = price;
    }

    public String getIcon() {
        return this.icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public int getShopIndex() {
        return this.shopIndex;
    }

    public void setShopIndex(int shopIndex) {
        this.shopIndex = shopIndex;
    }

    public boolean isSels() {
        return this.shopIndex > 0;
    }

    public void initFromProto(Base.BaseItemProto proto) {
        reset();
        this.baseId = proto.getBaseId();
        this.type = ItemType.valueOf(proto.getType().toString());
        this.price.fromProto(proto.getPrice());
        this.icon = proto.getIcon();
        this.shopIndex = proto.getShopIndex();
    }

    public Base.BaseItemProto packToProto() {
        Base.BaseItemProto.Builder builder = Base.BaseItemProto.newBuilder();
        builder.setBaseId(this.baseId);
        builder.setType(mobi.sr.common.proto.compiled.ItemTypeOuterClass.ItemType.valueOf(this.type.toString()));
        builder.setPrice(this.price.toProto());
        builder.setIcon(this.icon);
        builder.setShopIndex(this.shopIndex);
        return builder.build();
    }

    public void reset() {
        this.price = Money.newInstance();
    }
}
