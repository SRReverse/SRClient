package mobi.sr.logic.garage;

import mobi.square.common.exception.GameException;

/* JADX INFO: loaded from: classes3.dex */
public interface IGarageController {
    void removeCar(long j) throws GameException;

    void selectCar(long j) throws GameException;

    int sellCar(long j) throws GameException;
}
