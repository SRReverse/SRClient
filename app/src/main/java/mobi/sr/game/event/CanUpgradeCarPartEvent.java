package mobi.sr.game.event;

import mobi.sr.logic.car.UserCar;

/* JADX INFO: loaded from: classes3.dex */
public class CanUpgradeCarPartEvent {
    private final UserCar car;

    public CanUpgradeCarPartEvent(UserCar car) {
        this.car = car;
    }

    public UserCar getCar() {
        return this.car;
    }

    public String toString() {
        return "CanUpgradeCarPartEvent{car=" + this.car + '}';
    }
}
