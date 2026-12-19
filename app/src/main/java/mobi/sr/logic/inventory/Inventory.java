package mobi.sr.logic.inventory;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import mobi.square.common.exception.GameException;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.errors.Error;
import mobi.sr.common.proto.compiled.Item;
import mobi.sr.logic.car.upgrades.CarUpgrade;
import mobi.sr.logic.car.upgrades.UpgradeType;
import mobi.sr.logic.items.IItem;
import mobi.sr.logic.items.InventoryItem;
import mobi.sr.logic.items.ItemType;

/* JADX INFO: loaded from: classes3.dex */
public class Inventory implements ProtoConvertor<mobi.sr.common.proto.compiled.Inventory.InventoryProto> {
    static final /* synthetic */ boolean $assertionsDisabled;
    private Map<Long, CarUpgrade> upgrades = new HashMap();
    private Map<Long, IItem> items = new HashMap();

    static {
        $assertionsDisabled = !Inventory.class.desiredAssertionStatus();
    }

    public void putUpgrade(CarUpgrade upgrade) throws GameException {
        if (upgrade == null) {
            throw new IllegalArgumentException("upgrade не может быть null");
        }
        if (this.upgrades.containsKey(Long.valueOf(upgrade.getId()))) {
            throw new GameException(Error.UPGRADE_ALRADY_IN_INVENTORY);
        }
        this.upgrades.put(Long.valueOf(upgrade.getId()), upgrade);
    }

    public CarUpgrade popUpgrade(long upgradeId) {
        return this.upgrades.remove(Long.valueOf(upgradeId));
    }

    public boolean isHasUpgrade(long upgradeId) {
        return this.upgrades.containsKey(Long.valueOf(upgradeId));
    }

    public List<CarUpgrade> getUpgrades(UpgradeType type) {
        if (!$assertionsDisabled && this.upgrades == null) {
            throw new AssertionError();
        }
        List<CarUpgrade> result = new ArrayList<>();
        Collection<CarUpgrade> values = this.upgrades.values();
        for (CarUpgrade carUpgrade : values) {
            if (carUpgrade.getType() == type && carUpgrade.getBaseUpgrade() != null) {
                result.add(carUpgrade);
            }
        }
        return result;
    }

    public List<CarUpgrade> getUpgrades(UpgradeType type, long carId) {
        if (!$assertionsDisabled && this.upgrades == null) {
            throw new AssertionError();
        }
        List<CarUpgrade> result = new ArrayList<>();
        Collection<CarUpgrade> values = this.upgrades.values();
        for (CarUpgrade carUpgrade : values) {
            if (carUpgrade.getType() == type && (carUpgrade.isPacked() || carUpgrade.getCarId() == carId)) {
                result.add(carUpgrade);
            }
        }
        return result;
    }

    public List<CarUpgrade> getUpgrades(long carId, boolean showPacked) {
        if (!$assertionsDisabled && this.upgrades == null) {
            throw new AssertionError();
        }
        List<CarUpgrade> result = new ArrayList<>();
        Collection<CarUpgrade> values = this.upgrades.values();
        for (CarUpgrade carUpgrade : values) {
            if ((carUpgrade.isPacked() && showPacked) || carUpgrade.getCarId() == carId) {
                result.add(carUpgrade);
            }
        }
        return result;
    }

    public List<CarUpgrade> getUpgrades() {
        return new ArrayList(this.upgrades.values());
    }

    public synchronized void removeUpdrades(long carId) {
        Iterator<CarUpgrade> iterator = this.upgrades.values().iterator();
        while (iterator.hasNext()) {
            CarUpgrade carUpgrade = iterator.next();
            if (carUpgrade.getCarId() == carId) {
                iterator.remove();
            }
        }
    }

    public void putItem(IItem item) throws GameException {
        if (item == null) {
            throw new IllegalArgumentException("item не может быть null");
        }
        if (item.getCount() <= 0) {
            throw new GameException(Error.INVALID_ITEM_COUNT);
        }
        if (this.items.containsKey(Long.valueOf(item.getId()))) {
            throw new GameException(Error.ITEM_ALRADY_IN_INVENTORY);
        }
        IItem inventoryItem = getItem(item.getBaseId(), item.getType());
        if (inventoryItem != null) {
            int count = inventoryItem.getCount() + item.getCount();
            if (count >= 999) {
                count = 999;
            }
            inventoryItem.setCount(count);
            return;
        }
        this.items.put(Long.valueOf(item.getId()), item);
    }

    public void removeItem(int baseId, ItemType type, int count) throws GameException {
        IItem item = getItem(baseId, type);
        if (item == null) {
            throw new GameException(Error.ITEM_NOT_FOUND);
        }
        removeItem(item.getId(), count);
    }

    public void removeItem(long itemId) throws GameException {
        IItem result = this.items.remove(Long.valueOf(itemId));
        if (result == null) {
            throw new GameException(Error.ITEM_NOT_FOUND);
        }
    }

    public void removeItem(long itemId, int count) throws GameException {
        if (this.items.containsKey(Long.valueOf(itemId))) {
            IItem item = this.items.get(Long.valueOf(itemId));
            int c = item.getCount();
            if (c < count) {
                throw new GameException(Error.NOT_ENOUGHT_ITEMS);
            }
            int c2 = c - count;
            if (c2 == 0) {
                removeItem(item.getId());
                return;
            } else {
                item.setCount(c2);
                return;
            }
        }
        throw new GameException(Error.ITEM_NOT_FOUND);
    }

    public IItem getItem(long itemId) {
        return this.items.get(Long.valueOf(itemId));
    }

    public IItem getItem(long itemId, ItemType type) {
        IItem item = getItem(itemId);
        if (item == null || item.getType() != type) {
            return null;
        }
        return item;
    }

    public IItem getItem(int baseId, ItemType type) {
        for (IItem item : this.items.values()) {
            if (item.getType() == type && item.getBaseItem() != null && item.getBaseId() == baseId) {
                return item;
            }
        }
        return null;
    }

    public List<IItem> getItems(ItemType type) {
        List<IItem> result = new ArrayList<>();
        for (IItem item : this.items.values()) {
            if (item.getType() == type && item.getBaseItem() != null) {
                result.add(item);
            }
        }
        return result;
    }

    public List<IItem> getItems() {
        return new ArrayList(this.items.values());
    }

    public boolean isItemsEnought(int baseId, ItemType type, int count) {
        IItem item = getItem(baseId, type);
        return item != null && item.getCount() >= count;
    }

    public boolean isItemsEnought(long itemId, int count) {
        IItem item = getItem(itemId);
        return item != null && item.getCount() >= count;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(mobi.sr.common.proto.compiled.Inventory.InventoryProto proto) {
        reset();
        List<mobi.sr.common.proto.compiled.CarUpgrade.CarUpgradeProto> upgradeList = proto.getUpgradesList();
        for (mobi.sr.common.proto.compiled.CarUpgrade.CarUpgradeProto carUpgradeProto : upgradeList) {
            CarUpgrade upgrade = CarUpgrade.newInstance(carUpgradeProto);
            this.upgrades.put(Long.valueOf(upgrade.getId()), upgrade);
        }
        List<Item.ItemProto> itemsList = proto.getItemsList();
        for (Item.ItemProto itemProto : itemsList) {
            IItem inventoryItem = InventoryItem.newInstance(itemProto);
            this.items.put(Long.valueOf(inventoryItem.getId()), inventoryItem);
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.Inventory.InventoryProto toProto() {
        mobi.sr.common.proto.compiled.Inventory.InventoryProto.Builder builder = mobi.sr.common.proto.compiled.Inventory.InventoryProto.newBuilder();
        Collection<CarUpgrade> upgradeList = this.upgrades.values();
        for (CarUpgrade carUpgrade : upgradeList) {
            builder.addUpgrades(carUpgrade.toProto());
        }
        Collection<IItem> itemList = this.items.values();
        for (IItem item : itemList) {
            builder.addItems(item.toProto());
        }
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.upgrades.clear();
        this.items.clear();
    }
}
