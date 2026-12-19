package mobi.sr.logic.loot;

import java.util.LinkedList;
import java.util.List;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.common.proto.compiled.Loot;
import mobi.sr.logic.car.upgrades.UpgradeType;
import mobi.sr.logic.items.ItemType;
import mobi.sr.logic.loot.base.BaseLoot;
import org.apache.commons.lang3.StringUtils;

/* JADX INFO: loaded from: classes3.dex */
public class LootList implements ProtoConvertor<Loot.LootListProto> {
    private int id;
    private List<BaseLoot> lootList;

    public LootList(int id) {
        this.id = -1;
        this.lootList = null;
        this.id = id;
        this.lootList = new LinkedList();
    }

    public void addLootItem(int baseId, String type, float chance, int maxCount) {
        UpgradeType upgradType = UpgradeType.NONE;
        UpgradeType[] upgradeVals = UpgradeType.values();
        for (UpgradeType _type : upgradeVals) {
            if (_type.toString().equals(type)) {
                upgradType = _type;
            }
        }
        ItemType itemType = ItemType.NONE;
        ItemType[] itemVals = ItemType.values();
        for (ItemType _type2 : itemVals) {
            if (_type2.toString().equals(type)) {
                itemType = _type2;
            }
        }
        if (upgradType == UpgradeType.NONE && itemType == ItemType.NONE) {
            System.err.println("[Загрузчик лута] Предмет с (Тип, ИД) (" + baseId + StringUtils.SPACE + type + ") не найден в файле или был удален из загружаемых");
            return;
        }
        BaseLoot item = new BaseLoot(baseId, upgradType, itemType, maxCount);
        if (item.getUpgrade() == null && item.getBaseItem() == null) {
            System.err.println("[Загрузчик лута] Предмет с (Тип, ИД) (" + baseId + StringUtils.SPACE + type + ") не найден в файле или был удален из загружаемых");
        } else {
            item.setChance(chance);
            this.lootList.add(item);
        }
    }

    public int getId() {
        return this.id;
    }

    public List<BaseLoot> getList() {
        return this.lootList;
    }

    public boolean isEmpty() {
        return this.lootList.isEmpty();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(Loot.LootListProto proto) {
        reset();
        this.id = proto.getId();
        List<Base.BaseLootProto> list = proto.getLootList();
        for (Base.BaseLootProto baseLootProto : list) {
            BaseLoot item = BaseLoot.newInstnce(baseLootProto);
            if (item != null) {
                this.lootList.add(item);
            }
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public Loot.LootListProto toProto() {
        Loot.LootListProto.Builder builder = Loot.LootListProto.newBuilder();
        builder.setId(this.id);
        for (BaseLoot baseLoot : this.lootList) {
            builder.addLoot(baseLoot.toProto());
        }
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.lootList.clear();
    }
}
