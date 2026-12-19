package mobi.sr.game.car.effects;

import com.badlogic.gdx.math.Vector2;
import mobi.sr.common.proto.compiled.CarDataContainer;

/* JADX INFO: loaded from: classes3.dex */
public interface CarEffectData {
    float getDensity();

    Vector2 getPosition();

    float getRotation();

    float getSize();

    int getSmokeColor();

    float getTemperature();

    float getTime();

    float getTimeLife();

    CarDataContainer.CarEffectDataProto.CarEffectType getType();

    boolean isTop();
}
