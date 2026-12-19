package mobi.sr.logic.user;

import java.util.List;
import mobi.square.common.exception.GameException;
import mobi.sr.bank.BankPurchaseResult;
import mobi.sr.bank.ExchangeItem;
import mobi.sr.common.errors.Error;
import mobi.sr.common.net.methods.Methods;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.upgrades.CarUpgrade;
import mobi.sr.logic.config.Config;
import mobi.sr.logic.items.IItem;

/* JADX INFO: loaded from: classes3.dex */
public class UserController implements IUserController {
    private final User parent;

    public UserController(User parent) {
        this.parent = parent;
    }

    @Override // mobi.sr.logic.user.IUserController
    public void applyLevelUpAward(LevelUpAward award) throws GameException {
        this.parent.getMoney().deposit(award.getMoney());
        this.parent.getFuel().addFuel(award.getFuel());
        List<CarUpgrade> upgrades = award.getUpgrades();
        for (CarUpgrade carUpgrade : upgrades) {
            this.parent.getInventory().putUpgrade(carUpgrade);
        }
        this.parent.notifyOnLevelUp(award);
    }

    @Override // mobi.sr.logic.user.IUserController
    public void applyBankPurchase(BankPurchaseResult result) throws GameException {
        this.parent.getMoney().deposit(result.getMoney());
        this.parent.getFuel().addFuel(result.getFuel());
        List<CarUpgrade> upgrades = result.getUpgrades();
        for (CarUpgrade carUpgrade : upgrades) {
            this.parent.getInventory().putUpgrade(carUpgrade);
        }
        List<IItem> inventoryItems = result.getItems();
        for (IItem inventoryItem : inventoryItems) {
            this.parent.getInventory().putItem(inventoryItem);
        }
        if (result.getCar() != null) {
            UserCar car = result.getCar();
            this.parent.getGarage().addCar(car);
            this.parent.getGarage().selectCar(car.getId());
        }
        this.parent.getQuests().notifyQuests(this.parent, Methods.inappPurchase.getId(), result.getMoney());
    }

    @Override // mobi.sr.logic.user.IUserController
    public void refuelCar() throws GameException {
        if (!this.parent.getTimersAndCounters().isCanRefuel()) {
            throw new GameException(Error.CANT_REFUEL_CAR);
        }
        int counter = this.parent.getTimersAndCounters().getRefuelCount();
        if (!this.parent.getMoney().checkMoney(Config.REFUEL_COST[counter])) {
            throw new GameException(Error.NOT_ENOUGHT_MONEY);
        }
        this.parent.getMoney().withdraw(Config.REFUEL_COST[counter]);
        this.parent.getFuel().addFuel(100);
        this.parent.getTimersAndCounters().updateRefuelCount(1);
        this.parent.getQuests().notifyQuests(this.parent, Methods.refuel.getId(), new Object[0]);
    }

    @Override // mobi.sr.logic.user.IUserController
    public void exchange(ExchangeItem item) throws GameException {
        if (item == null) {
            throw new GameException(Error.INVALID_PURCHASE);
        }
        if (!this.parent.getMoney().checkMoney(item.getFromMoney())) {
            throw new GameException(Error.NOT_ENOUGHT_MONEY);
        }
        if (!this.parent.getTimersAndCounters().isCounterAvailable(TimersAndCounters.TimerType.EXCHANGE)) {
            throw new GameException(Error.EXCHANGE_LIMIT);
        }
        this.parent.getMoney().withdraw(item.getFromMoney());
        this.parent.getMoney().deposit(item.getToMoney());
        this.parent.getTimersAndCounters().updateCounter(1, TimersAndCounters.TimerType.EXCHANGE);
        this.parent.getQuests().notifyQuests(this.parent, Methods.exchange.getId(), new Object[0]);
    }
}
