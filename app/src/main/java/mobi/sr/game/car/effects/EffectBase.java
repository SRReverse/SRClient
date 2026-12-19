package mobi.sr.game.car.effects;

import com.badlogic.gdx.math.Vector2;
import mobi.sr.common.proto.compiled.CarDataContainer;

/* JADX INFO: loaded from: classes3.dex */
public abstract class EffectBase implements IEffect {
    private CarDataContainer.CarEffectDataProto.CarEffectType effectType;

    public EffectBase(CarDataContainer.CarEffectDataProto.CarEffectType effectType) {
        this.effectType = effectType;
    }

    @Override // mobi.sr.game.car.effects.IEffect
    public final CarDataContainer.CarEffectDataProto.CarEffectType getEffectType() {
        return this.effectType;
    }

    @Override // mobi.sr.game.car.effects.IEffect
    public float getRotation() {
        return 0.0f;
    }

    @Override // mobi.sr.game.car.effects.IEffect
    public float getDensity() {
        return 0.0f;
    }

    @Override // mobi.sr.game.car.effects.IEffect
    public float getSize() {
        return 0.0f;
    }

    @Override // mobi.sr.game.car.effects.IEffect
    public Vector2 getPosition() {
        return Vector2.Zero.cpy();
    }

    @Override // mobi.sr.game.car.effects.IEffect
    public float getTime() {
        return 0.0f;
    }

    @Override // mobi.sr.game.car.effects.IEffect
    public float getTimeLife() {
        return 0.0f;
    }

    @Override // mobi.sr.game.car.effects.IEffect
    public float getTemperature() {
        return 0.0f;
    }

    @Override // mobi.sr.game.car.effects.IEffect
    public boolean isTop() {
        return false;
    }

    @Override // mobi.sr.game.car.effects.IEffect
    public int getSmokeColor() {
        return 0;
    }

    public void fill(WorldCarEffectData data) {
        data.type = getEffectType();
        data.rotation = getRotation();
        data.density = getDensity();
        data.size = getSize();
        data.position.set(getPosition());
        data.time = getTime();
        data.timeLife = getTimeLife();
        data.temperature = getTemperature();
        data.isTop = isTop();
        data.smokeColor = getSmokeColor();
    }
}
