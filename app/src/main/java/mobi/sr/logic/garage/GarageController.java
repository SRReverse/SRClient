package mobi.sr.logic.garage;

import mobi.square.common.exception.GameException;
import mobi.sr.common.errors.Error;
import mobi.sr.common.net.methods.Methods;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.money.Money;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class GarageController implements IGarageController {
    private final User parent;

    public GarageController(User parent) {
        this.parent = parent;
    }

    @Override // mobi.sr.logic.garage.IGarageController
    public void selectCar(long carId) throws GameException {
        if (this.parent.getGarage().getCars().containsKey(Long.valueOf(carId))) {
            this.parent.getGarage().selectCar(carId);
            this.parent.getQuests().notifyQuests(this.parent, Methods.selectCar.getId(), new Object[0]);
            return;
        }
        throw new GameException(Error.CAR_NOT_FOUND);
    }

    @Override // mobi.sr.logic.garage.IGarageController
    public void removeCar(long carId) throws GameException {
        if (this.parent.getGarage().getCurrentCarId() == carId) {
            throw new GameException(Error.CANT_REMOVE_ACTIVE_CAR);
        }
        this.parent.getGarage().removeCar(carId);
        this.parent.getInventory().removeUpdrades(carId);
        this.parent.getQuests().notifyQuests(this.parent, Methods.removeCar.getId(), new Object[0]);
    }

    @Override // mobi.sr.logic.garage.IGarageController
    public int sellCar(long carId) throws GameException {
        if (this.parent.getGarage().getCurrentCarId() == carId) {
            throw new GameException(Error.CANT_SELL_ACTIVE_CAR);
        }
        UserCar carToSell = this.parent.getGarage().getCar(carId);
        if (carToSell == null) {
            throw new GameException(Error.CAR_NOT_FOUND);
        }
        int baseCarId = carToSell.getBaseId();
        Money sellPrice = carToSell.getSellPrice();
        this.parent.getGarage().removeCar(carId);
        this.parent.getMoney().deposit(sellPrice);
        this.parent.getQuests().notifyQuests(this.parent, Methods.sellCar.getId(), new Object[0]);
        return baseCarId;
    }
}
