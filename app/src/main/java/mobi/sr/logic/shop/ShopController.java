package mobi.sr.logic.shop;

import java.util.Collection;
import mobi.square.common.exception.GameException;
import mobi.sr.common.errors.Error;
import mobi.sr.common.net.methods.Methods;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.base.BaseCar;
import mobi.sr.logic.car.upgrades.Upgrade;
import mobi.sr.logic.car.upgrades.UpgradeFactory;
import mobi.sr.logic.car.upgrades.UpgradeType;
import mobi.sr.logic.database.CarDatabase;
import mobi.sr.logic.items.ItemFactory;
import mobi.sr.logic.items.ItemType;
import mobi.sr.logic.items.base.BaseItem;
import mobi.sr.logic.money.Money;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class ShopController implements IShopController {
    private final User parent;

    public ShopController(User parent) {
        this.parent = parent;
    }

    @Override // mobi.sr.logic.shop.IShopController
    public void buyCar(int carId, int color) throws GameException {
        BaseCar carToBuy = CarDatabase.get(carId);
        if (carToBuy == null) {
            throw new GameException(Error.CAR_NOT_FOUND);
        }
        if (this.parent.getLevel() < carToBuy.getLevel()) {
            throw new GameException(Error.USER_LEVEL_TOO_SMALL);
        }
        Money price = carToBuy.getPrice();
        if (!this.parent.getMoney().checkMoney(price)) {
            throw new GameException(Error.NOT_ENOUGHT_MONEY);
        }
        Collection<UserCar> carList = this.parent.getGarage().getCars().values();
        for (UserCar userCar : carList) {
            if (userCar.getBaseId() == carId) {
                throw new GameException(Error.CAR_ALRADY_BUYED);
            }
        }
        this.parent.getMoney().withdraw(price);
        this.parent.getQuests().notifyQuests(this.parent, Methods.buyCar.getId(), new Object[0]);
    }

    @Override // mobi.sr.logic.shop.IShopController
    public void buyUpgrade(int baseId, UpgradeType upgradeType) throws GameException {
        Upgrade upgrade = UpgradeFactory.createUpgrade(baseId, upgradeType);
        Money userMoney = this.parent.getMoney();
        if (upgrade == null) {
            throw new GameException(Error.UPGRADE_NOT_FOUND);
        }
        if (!upgrade.isSels()) {
            throw new GameException(Error.UPGRADE_NOT_SELS);
        }
        if (!this.parent.getMoney().checkMoney(upgrade.getPrice())) {
            throw new GameException(Error.NOT_ENOUGHT_MONEY);
        }
        if (this.parent.getLevel() < upgrade.getLevel()) {
            throw new GameException(Error.USER_LEVEL_TOO_SMALL);
        }
        userMoney.withdraw(upgrade.getPrice());
        this.parent.getQuests().notifyQuests(this.parent, Methods.buyUpgrade.getId(), new Object[0]);
    }

    @Override // mobi.sr.logic.shop.IShopController
    public void buyItem(int baseId, int count, ItemType itemType) throws GameException {
        BaseItem item = ItemFactory.createItem(baseId, itemType);
        Money userMoney = this.parent.getMoney();
        if (item == null) {
            throw new GameException(Error.ITEM_NOT_FOUND);
        }
        if (!item.isSels()) {
            throw new GameException(Error.UPGRADE_NOT_SELS);
        }
        Money price = item.getPrice().multiple(count);
        if (!this.parent.getMoney().checkMoney(price)) {
            throw new GameException(Error.NOT_ENOUGHT_MONEY);
        }
        userMoney.withdraw(price);
        this.parent.getQuests().notifyQuests(this.parent, Methods.buyItem.getId(), new Object[0]);
    }
}
