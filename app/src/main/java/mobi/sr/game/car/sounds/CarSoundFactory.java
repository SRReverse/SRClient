package mobi.sr.game.car.sounds;

import mobi.sr.game.ui.viewer.base.CarEntity;

/* JADX INFO: loaded from: classes3.dex */
public class CarSoundFactory {
    public static ICarSound create(int type, CarEntity entity) {
        switch (type) {
            case 0:
                return new CarSoundNormal(entity);
            case 1:
                return new CarSoundMuffler(entity);
            default:
                return new CarSoundDymmy();
        }
    }

    public static ICarSound createDymmy() {
        return new CarSoundDymmy();
    }
}
