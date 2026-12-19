package mobi.sr.logic.loot.base;

import com.google.protobuf.InvalidProtocolBufferException;
import mobi.square.common.exception.GameException;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.logic.car.upgrades.Upgrade;
import mobi.sr.logic.car.upgrades.UpgradeFactory;
import mobi.sr.logic.car.upgrades.UpgradeType;
import mobi.sr.logic.items.ItemFactory;
import mobi.sr.logic.items.ItemType;
import mobi.sr.logic.items.base.BaseItem;

/* JADX INFO: loaded from: classes3.dex */
public class BaseLoot implements ProtoConvertor<Base.BaseLootProto> {
    private int baseId;
    private float chance;
    private ItemType itemType;
    private int maxCount;
    private UpgradeType upgradeType;

    public static BaseLoot valueOf(byte[] data) throws GameException {
        if (data == null) {
            return null;
        }
        try {
            Base.BaseLootProto proto = Base.BaseLootProto.parseFrom(data);
            return newInstnce(proto);
        } catch (InvalidProtocolBufferException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static BaseLoot newInstnce(Base.BaseLootProto proto) {
        BaseLoot instance = new BaseLoot();
        instance.fromProto(proto);
        return instance;
    }

    private BaseLoot() {
        this.upgradeType = UpgradeType.NONE;
        this.itemType = ItemType.NONE;
        this.baseId = -1;
        this.chance = -1.0f;
        this.maxCount = -1;
    }

    public BaseLoot(int baseId, UpgradeType upgradeType, ItemType itemType, int maxCount) {
        this.upgradeType = UpgradeType.NONE;
        this.itemType = ItemType.NONE;
        this.baseId = -1;
        this.chance = -1.0f;
        this.maxCount = -1;
        this.baseId = baseId;
        this.upgradeType = upgradeType;
        this.itemType = itemType;
        this.maxCount = maxCount;
    }

    public Upgrade getUpgrade() {
        if (UpgradeFactory.isUpgradeExist(this.baseId, this.upgradeType)) {
            return UpgradeFactory.createUpgrade(this.baseId, this.upgradeType);
        }
        return null;
    }

    public BaseItem getBaseItem() {
        if (ItemFactory.isItemExist(this.baseId, this.itemType)) {
            return ItemFactory.createItem(this.baseId, this.itemType);
        }
        return null;
    }

    public int getBaseId() {
        return this.baseId;
    }

    public UpgradeType getUpgradeType() {
        return this.upgradeType;
    }

    public ItemType getItemType() {
        return this.itemType;
    }

    public float getChance() {
        return this.chance;
    }

    public void setChance(float chance) {
        this.chance = chance;
    }

    public void setMaxCount(int maxCount) {
        this.maxCount = maxCount;
    }

    public int getMaxCount() {
        return this.maxCount;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(Base.BaseLootProto proto) {
        reset();
        this.baseId = proto.getBaseId();
        this.upgradeType = UpgradeType.valueOf(proto.getUpgradeType());
        this.itemType = ItemType.valueOf(proto.getItemType());
        this.chance = proto.getChance();
        this.maxCount = proto.getMaxCount();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public Base.BaseLootProto toProto() {
        Base.BaseLootProto.Builder builder = Base.BaseLootProto.newBuilder();
        builder.setBaseId(this.baseId);
        builder.setUpgradeType(this.upgradeType.toString());
        builder.setItemType(this.itemType.toString());
        builder.setChance(this.chance);
        builder.setMaxCount(this.maxCount);
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
    }
}
