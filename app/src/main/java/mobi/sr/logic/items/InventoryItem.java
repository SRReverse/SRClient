package mobi.sr.logic.items;

import com.google.protobuf.InvalidProtocolBufferException;
import mobi.sr.common.proto.compiled.Item;
import mobi.sr.logic.items.base.BaseItem;
import mobi.sr.logic.money.Money;

/* JADX INFO: loaded from: classes3.dex */
public class InventoryItem implements IItem {
    private int baseId;
    private BaseItem baseItem;
    private int count;
    private long id;
    private ItemType type;

    public static IItem valueOf(byte[] data) {
        if (data == null) {
            return null;
        }
        try {
            Item.ItemProto proto = Item.ItemProto.parseFrom(data);
            return newInstance(proto);
        } catch (InvalidProtocolBufferException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static IItem newInstance(Item.ItemProto proto) {
        IItem instance = new InventoryItem();
        instance.fromProto(proto);
        return instance;
    }

    private InventoryItem() {
        this.id = 0L;
        this.count = 0;
        this.type = ItemType.NONE;
        this.baseId = 0;
        this.baseItem = null;
    }

    public InventoryItem(long id, int baseId, ItemType type) {
        this.id = 0L;
        this.count = 0;
        this.type = ItemType.NONE;
        this.baseId = 0;
        this.baseItem = null;
        this.id = id;
        this.type = type;
        this.baseId = baseId;
    }

    @Override // mobi.sr.logic.items.IItem
    public long getId() {
        return this.id;
    }

    @Override // mobi.sr.logic.items.IItem
    public int getCount() {
        return this.count;
    }

    @Override // mobi.sr.logic.items.IItem
    public void setCount(int count) {
        this.count = count;
    }

    @Override // mobi.sr.logic.items.IItem
    public ItemType getType() {
        return this.type;
    }

    @Override // mobi.sr.logic.items.IItem
    public int getBaseId() {
        return this.baseId;
    }

    @Override // mobi.sr.logic.items.IItem
    public BaseItem getBaseItem() {
        if (this.baseItem == null) {
            this.baseItem = ItemFactory.createItem(getBaseId(), getType());
            if (this.baseItem == null || this.baseItem.getType() != getType()) {
                System.err.println("WARNING: missing item id: " + getBaseId() + " type: " + getType());
            }
        }
        return this.baseItem;
    }

    @Override // mobi.sr.logic.items.IItem
    public Money getSellPrice(int count) {
        if (count < 0) {
            return Money.newInstance();
        }
        Money.MoneyBuilder builder = Money.newBuilder();
        builder.setMoney((getBaseItem().getPrice().getMoney() / 2) * count);
        builder.setGold((getBaseItem().getPrice().getGold() / 2) * count);
        builder.setUpgradePoints((int) (getBaseItem().getPrice().getUpgradePoints() * 0.8f * count));
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(Item.ItemProto proto) {
        reset();
        this.id = proto.getId();
        this.count = proto.getCount();
        this.type = ItemType.valueOf(proto.getType().toString());
        this.baseId = proto.getBaseId();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public Item.ItemProto toProto() {
        Item.ItemProto.Builder builder = Item.ItemProto.newBuilder();
        builder.setId(this.id);
        builder.setCount(this.count);
        builder.setType(mobi.sr.common.proto.compiled.ItemType.ItemTypeProto.valueOf(this.type.toString()));
        builder.setBaseId(this.baseId);
        return builder.build();
    }

    @Override // mobi.sr.logic.items.IItem, mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.count = 0;
        this.baseItem = null;
    }
}
