package mobi.sr.logic.inventory;

import mobi.square.common.exception.GameException;
import mobi.sr.common.errors.Error;
import mobi.sr.common.net.methods.Methods;
import mobi.sr.logic.car.upgrades.CarUpgrade;
import mobi.sr.logic.items.IItem;
import mobi.sr.logic.money.Money;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class InventoryController implements IInventoryController {
    static final /* synthetic */ boolean $assertionsDisabled;
    private final User parent;

    static {
        $assertionsDisabled = !InventoryController.class.desiredAssertionStatus();
    }

    public InventoryController(User parent) {
        this.parent = parent;
    }

    @Override // mobi.sr.logic.inventory.IInventoryController
    public void removeUpgrade(long upgradeId) {
        this.parent.getInventory().popUpgrade(upgradeId);
        this.parent.getQuests().notifyQuests(this.parent, Methods.removeUpgrade.getId(), new Object[0]);
    }

    @Override // mobi.sr.logic.inventory.IInventoryController
    public synchronized Money sellUpgrade(long upgradeId) throws GameException {
        Money sellPrice;
        if (!this.parent.getInventory().isHasUpgrade(upgradeId)) {
            throw new GameException(Error.UPGRADE_NOT_FOUND);
        }
        CarUpgrade upgrade = this.parent.getInventory().popUpgrade(upgradeId);
        if (!$assertionsDisabled && upgrade == null) {
            throw new AssertionError();
        }
        sellPrice = upgrade.getSellPrice();
        this.parent.getMoney().deposit(sellPrice);
        this.parent.getQuests().notifyQuests(this.parent, Methods.sellUpgrade.getId(), new Object[0]);
        return sellPrice;
    }

    @Override // mobi.sr.logic.inventory.IInventoryController
    public Money sellUpgrades(long... upgradeId) throws GameException {
        Money resultMoney = Money.newInstance();
        for (long id : upgradeId) {
            resultMoney.deposit(sellUpgrade(id));
        }
        this.parent.getQuests().notifyQuests(this.parent, Methods.sellUpgrades.getId(), new Object[0]);
        return resultMoney;
    }

    @Override // mobi.sr.logic.inventory.IInventoryController
    public synchronized Money sellItem(long itemId, int count) throws GameException {
        Money sellPrice;
        if (!this.parent.getInventory().isItemsEnought(itemId, count)) {
            throw new GameException(Error.NOT_ENOUGHT_ITEMS);
        }
        IItem item = this.parent.getInventory().getItem(itemId);
        if (!$assertionsDisabled && item == null) {
            throw new AssertionError();
        }
        sellPrice = item.getSellPrice(count);
        this.parent.getMoney().deposit(sellPrice);
        this.parent.getInventory().removeItem(itemId, count);
        this.parent.getQuests().notifyQuests(this.parent, Methods.sellItem.getId(), new Object[0]);
        return sellPrice;
    }
}
