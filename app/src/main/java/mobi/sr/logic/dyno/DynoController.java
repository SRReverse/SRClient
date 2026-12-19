package mobi.sr.logic.dyno;

import mobi.square.common.exception.GameException;
import mobi.sr.common.errors.Error;
import mobi.sr.common.net.methods.Methods;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.config.Config;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class DynoController implements IDynoController {
    private final User parent;

    public DynoController(User parent) {
        this.parent = parent;
    }

    @Override // mobi.sr.logic.dyno.IDynoController
    public void startDynoTest(long carId) throws GameException {
        checkCar(carId);
        if (!this.parent.getMoney().checkMoney(Config.MONEY_FOR_DYNO_TEST)) {
            throw new GameException(Error.NOT_ENOUGHT_MONEY);
        }
        this.parent.getMoney().withdraw(Config.MONEY_FOR_DYNO_TEST);
        this.parent.getQuests().notifyQuests(this.parent, Methods.startDynoTest.getId(), new Object[0]);
    }

    @Override // mobi.sr.logic.dyno.IDynoController
    public void saveDynoTest(DynoTest test) throws GameException {
    }

    @Override // mobi.sr.logic.dyno.IDynoController
    public void loadDynoTest(long testId) throws GameException {
    }

    @Override // mobi.sr.logic.dyno.IDynoController
    public void updateDyno(Dyno dyno) throws GameException {
        if (dyno != null) {
            this.parent.setDyno(dyno);
        } else {
            this.parent.getDyno().reset();
        }
    }

    public UserCar checkCar(long carId) throws GameException {
        if (carId <= 0) {
            throw new GameException(Error.INVALID_CAR_ID);
        }
        UserCar result = this.parent.getGarage().getCurrentCar();
        if (result == null || this.parent.getGarage().getCurrentCar().getId() != carId) {
            throw new GameException(Error.INVALID_CAR);
        }
        return result;
    }
}
