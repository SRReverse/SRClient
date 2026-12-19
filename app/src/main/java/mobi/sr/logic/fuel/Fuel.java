package mobi.sr.logic.fuel;

import mobi.square.common.exception.GameException;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.errors.Error;
import org.joda.time.DateTimeUtils;

/* JADX INFO: loaded from: classes3.dex */
public class Fuel implements ProtoConvertor<mobi.sr.common.proto.compiled.Fuel.FuelProto> {
    private int addition = 0;
    private int fuelTime = 0;
    private int fuel = 0;

    public int getFuel() {
        updateFuel();
        return this.fuel + this.addition;
    }

    public void addFuel(int value) {
        updateFuel();
        if (value < 0) {
            throw new IllegalArgumentException("Value должно быть >= 0: " + value);
        }
        this.fuel += value;
        if (this.fuel > getMaxFuel()) {
            this.addition += this.fuel - getMaxFuel();
            this.fuel = getMaxFuel();
        }
    }

    public boolean isFuelLamp() {
        return getFuel() <= 5;
    }

    public int withdrawFuel(int value) throws GameException {
        if (value < 0) {
            throw new IllegalArgumentException("Value должно быть >= 0: " + value);
        }
        if (!isFuelEnought(value)) {
            throw new GameException(Error.NOT_ENOUGHT_FUEL);
        }
        int totalFuel = getFuel();
        int remainTotalFuel = totalFuel - value;
        this.fuel = 0;
        this.addition = 0;
        if (remainTotalFuel > getMaxFuel()) {
            this.addition = remainTotalFuel - getMaxFuel();
            this.fuel = getMaxFuel();
        } else {
            this.fuel = remainTotalFuel;
        }
        return this.fuel;
    }

    public boolean isFuelEnought(int value) {
        if (value < 0) {
            throw new IllegalArgumentException("Value должно быть >= 0: " + value);
        }
        return getFuel() >= value;
    }

    public int getMaxFuel() {
        return 75;
    }

    public int getFuelTime() {
        return this.fuelTime;
    }

    private void updateFuel() {
        int currentTime = (int) (DateTimeUtils.currentTimeMillis() / 1000);
        int deltaTime = currentTime - getFuelTime();
        int fuelToRestore = deltaTime / 180;
        int elapsedTime = deltaTime % 180;
        if (fuelToRestore > 0) {
            this.fuel += fuelToRestore;
            this.fuelTime = currentTime + elapsedTime;
        }
        if (this.fuel > getMaxFuel()) {
            this.fuel = getMaxFuel();
            this.fuelTime = currentTime;
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(mobi.sr.common.proto.compiled.Fuel.FuelProto proto) {
        reset();
        this.addition = proto.getAddition();
        this.fuelTime = proto.getFuelTime();
        this.fuel = proto.getFuel();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.Fuel.FuelProto toProto() {
        mobi.sr.common.proto.compiled.Fuel.FuelProto.Builder builder = mobi.sr.common.proto.compiled.Fuel.FuelProto.newBuilder();
        builder.setAddition(this.addition);
        builder.setFuelTime(this.fuelTime);
        builder.setFuel(this.fuel);
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
    }
}
