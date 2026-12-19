package mobi.sr.game.car.effects;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;
import mobi.sr.common.proto.compiled.CarDataContainer;

/* JADX INFO: loaded from: classes3.dex */
public interface IEffect {
    void destroy(World world);

    float getDensity();

    CarDataContainer.CarEffectDataProto.CarEffectType getEffectType();

    Vector2 getPosition();

    float getRotation();

    float getSize();

    int getSmokeColor();

    float getTemperature();

    float getTime();

    float getTimeLife();

    boolean isOver();

    boolean isTop();

    void setOver();

    void update(float f);
}
