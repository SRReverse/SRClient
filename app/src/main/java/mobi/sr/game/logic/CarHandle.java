package mobi.sr.game.logic;

import java.util.ArrayList;
import java.util.List;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.base.BaseCar;

/* JADX INFO: loaded from: classes3.dex */
public class CarHandle {
    private BaseCar baseCar;
    private UserCar userCar;

    public CarHandle() {
        this.userCar = null;
        this.baseCar = null;
    }

    public CarHandle(UserCar userCar) {
        setUserCar(userCar);
    }

    public CarHandle(BaseCar baseCar) {
        setBaseCar(baseCar);
    }

    public boolean isUserCar() {
        return this.userCar != null;
    }

    public UserCar getUserCar() {
        return this.userCar;
    }

    public void setUserCar(UserCar userCar) {
        this.userCar = userCar;
        this.baseCar = userCar != null ? userCar.getBaseCar() : null;
    }

    public BaseCar getBaseCar() {
        return this.baseCar;
    }

    public void setBaseCar(BaseCar baseCar) {
        this.userCar = null;
        this.baseCar = baseCar;
    }

    public static List<CarHandle> fromUserCarList(List<UserCar> list) {
        if (list == null) {
            return null;
        }
        ArrayList<CarHandle> handles = new ArrayList<>(list.size());
        for (UserCar userCar : list) {
            handles.add(new CarHandle(userCar));
        }
        return handles;
    }

    public static List<CarHandle> fromBaseCarList(List<BaseCar> list) {
        if (list == null) {
            return null;
        }
        ArrayList<CarHandle> handles = new ArrayList<>(list.size());
        for (BaseCar baseCar : list) {
            handles.add(new CarHandle(baseCar));
        }
        return handles;
    }
}
