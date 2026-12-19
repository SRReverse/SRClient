package mobi.sr.logic.garage;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import mobi.square.common.exception.GameException;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.errors.Error;
import mobi.sr.logic.car.UserCar;

/* JADX INFO: loaded from: classes3.dex */
public class Garage implements ProtoConvertor<mobi.sr.common.proto.compiled.Garage.GarageProto> {
    private Map<Long, UserCar> cars;
    private long currentId = 0;

    public Garage() {
        this.cars = null;
        this.cars = new HashMap();
    }

    public UserCar getCurrentCar() {
        return this.cars.get(Long.valueOf(getCurrentCarId()));
    }

    public long getCurrentCarId() {
        return this.currentId;
    }

    public boolean isEmpty() {
        return this.cars.isEmpty();
    }

    public void selectCar(long id) throws GameException {
        if (isEmpty() || !this.cars.containsKey(Long.valueOf(id))) {
            throw new GameException(Error.CAR_NOT_FOUND);
        }
        this.currentId = id;
    }

    public void addCar(UserCar car) throws GameException {
        if (car == null) {
            throw new IllegalArgumentException("car не может быть null");
        }
        if (this.cars.containsKey(Long.valueOf(car.getId()))) {
            throw new GameException(Error.CAR_ALRADY_EXIST);
        }
        this.cars.put(Long.valueOf(car.getId()), car);
    }

    public void removeCar(long carId) throws GameException {
        if (carId == getCurrentCarId()) {
            throw new GameException(Error.CANT_REMOVE_ACTIVE_CAR);
        }
        if (!this.cars.containsKey(Long.valueOf(carId))) {
            throw new GameException(Error.CAR_NOT_FOUND);
        }
        this.cars.remove(Long.valueOf(carId));
    }

    public UserCar getCar(long carId) {
        return this.cars.get(Long.valueOf(carId));
    }

    public Map<Long, UserCar> getCars() {
        return this.cars;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(mobi.sr.common.proto.compiled.Garage.GarageProto proto) {
        reset();
        this.currentId = proto.getCurrentId();
        for (mobi.sr.common.proto.compiled.UserCar.UserCarProto carProto : proto.getCarsList()) {
            UserCar car = new UserCar(carProto.getId(), carProto.getBaseId());
            car.fromProto(carProto);
            this.cars.put(Long.valueOf(car.getId()), car);
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.Garage.GarageProto toProto() {
        mobi.sr.common.proto.compiled.Garage.GarageProto.Builder builder = mobi.sr.common.proto.compiled.Garage.GarageProto.newBuilder();
        builder.setCurrentId(this.currentId);
        Collection<UserCar> list = this.cars.values();
        for (UserCar userCar : list) {
            builder.addCars(userCar.toProto());
        }
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.cars.clear();
    }
}
