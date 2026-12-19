package mobi.sr.logic.police;

import java.util.Arrays;
import mobi.square.common.exception.GameException;
import mobi.sr.common.errors.Error;
import mobi.sr.common.net.methods.Methods;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.config.Config;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class PoliceController implements IPoliceController {
    private final User parent;

    public PoliceController(User parent) {
        this.parent = parent;
    }

    @Override // mobi.sr.logic.police.IPoliceController
    public void registerCar(long carId, int region) throws GameException {
        UserCar car = this.parent.getGarage().getCar(carId);
        if (car == null) {
            throw new GameException(Error.CAR_NOT_FOUND);
        }
        if (!car.getNumber().isTransit()) {
            throw new GameException(Error.CAR_ALRADY_REGISTERED);
        }
        if (Arrays.binarySearch(Police.getRegions(), region) < 0) {
            throw new GameException(Error.INVALID_REGION_NUMBER);
        }
        this.parent.getQuests().notifyQuests(this.parent, Methods.registerCar.getId(), new Object[0]);
    }

    @Override // mobi.sr.logic.police.IPoliceController
    public void unregisterCar(long carId) throws GameException {
        UserCar car = this.parent.getGarage().getCar(carId);
        if (car == null) {
            throw new GameException(Error.CAR_NOT_FOUND);
        }
        if (car.getNumber().isTransit()) {
            throw new GameException(Error.CAR_NOT_REGISTERED);
        }
        this.parent.getQuests().notifyQuests(this.parent, Methods.unregisterCar.getId(), new Object[0]);
    }

    @Override // mobi.sr.logic.police.IPoliceController
    public void getNumbersShop(int region) throws GameException {
        if (Arrays.binarySearch(Police.getRegions(), region) < 0) {
            throw new GameException(Error.INVALID_REGION_NUMBER);
        }
        this.parent.getQuests().notifyQuests(this.parent, Methods.getNumbersShop.getId(), new Object[0]);
    }

    @Override // mobi.sr.logic.police.IPoliceController
    public void buyNumber(long carId, int number, int region) throws GameException {
        UserCar car = this.parent.getGarage().getCar(carId);
        if (car == null) {
            throw new GameException(Error.CAR_NOT_FOUND);
        }
        if (Arrays.binarySearch(Police.getRegions(), region) < 0) {
            throw new GameException(Error.INVALID_REGION_NUMBER);
        }
        if (!this.parent.getMoney().checkMoney(Config.SHOP_NUMBERS_COST)) {
            throw new GameException(Error.NOT_ENOUGHT_MONEY);
        }
        this.parent.getQuests().notifyQuests(this.parent, Methods.buyNumber.getId(), new Object[0]);
    }

    @Override // mobi.sr.logic.police.IPoliceController
    public void swapNumbers(long fromCarId, long toCarId) throws GameException {
        UserCar car_1 = this.parent.getGarage().getCar(fromCarId);
        UserCar car_2 = this.parent.getGarage().getCar(toCarId);
        if (car_1 == null || car_2 == null) {
            throw new GameException(Error.CAR_NOT_FOUND);
        }
        if (car_1.getNumber().isTransit() && car_2.getNumber().isTransit()) {
            throw new GameException(Error.CAR_NOT_REGISTERED);
        }
        int number1 = car_1.getNumber().getNumberValue();
        int region1 = car_1.getNumber().getRegionValue();
        boolean transit1 = car_1.getNumber().isTransit();
        int number2 = car_2.getNumber().getNumberValue();
        int region2 = car_2.getNumber().getRegionValue();
        boolean transit2 = car_2.getNumber().isTransit();
        car_1.getNumber().register(number2, region2);
        car_2.getNumber().register(number1, region1);
        if (transit1) {
            car_2.getNumber().unregister();
        }
        if (transit2) {
            car_1.getNumber().unregister();
        }
        this.parent.getQuests().notifyQuests(this.parent, Methods.swapNumbers.getId(), new Object[0]);
    }
}
