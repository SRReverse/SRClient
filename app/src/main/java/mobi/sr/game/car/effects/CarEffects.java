package mobi.sr.game.car.effects;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ObjectMap;
import mobi.sr.game.car.effects.instances.EngineSmoke;
import mobi.sr.game.car.effects.instances.PointSmoke;
import mobi.sr.game.car.effects.instances.Spark;
import mobi.sr.game.car.effects.instances.WheelDirt;
import mobi.sr.game.car.effects.instances.WheelDust;
import mobi.sr.game.car.effects.instances.WheelSmoke;
import mobi.sr.game.car.effects.instances.WheelSnow;
import mobi.sr.game.car.physics.ICar;
import mobi.sr.game.car.physics.part.IChassis;
import mobi.sr.game.car.physics.part.IWheel;
import mobi.sr.game.objects.IDestroyable;

/* JADX INFO: loaded from: classes3.dex */
public class CarEffects implements ICarEffects, IDestroyable {
    private static final int DIRT_SIZE = 80;
    private static final int ENGINE_SMOKE = 40;
    private static final int POINT_SMOKE_SIZE = 5;
    private static final int SPARK_SIZE = 1;
    public static final float STEP = 0.016666668f;
    private static final int WHEEL_DUST_SIZE = 30;
    private static final int WHEEL_SMOKE_SIZE = 40;
    private ICar car;
    private int pointSmokeCount = 0;
    private int wheelSmokeCount = 0;
    private int wheelDustCount = 0;
    private int wheelDirtCount = 0;
    private int sparkCount = 0;
    private int engineSmokeCount = 0;
    private ObjectMap<IEffect, WorldCarEffectData> effectDataMap = new ObjectMap<>();
    private final Array<EffectLifecycleListener> listeners = new Array<>();

    public CarEffects(ICar car) {
        this.car = car;
    }

    public boolean createPointSmoke(IWheel wheel) {
        if (this.pointSmokeCount >= 5) {
            return false;
        }
        this.pointSmokeCount++;
        PointSmoke effect = (PointSmoke) CarEffectsFactory.createPointSmoke();
        effect.init(wheel);
        effect.getPosition().y -= wheel.getTotalWheelRadius();
        addEffect(effect);
        return true;
    }

    @Override // mobi.sr.game.car.effects.ICarEffects
    public boolean createWheelSmoke(IWheel wheel, float initialAlpha) {
        if (this.wheelSmokeCount >= 40) {
            return false;
        }
        this.wheelSmokeCount++;
        WheelSmoke effect = (WheelSmoke) CarEffectsFactory.createWheelSmoke();
        effect.init(wheel, initialAlpha);
        addEffect(effect);
        return true;
    }

    @Override // mobi.sr.game.car.effects.ICarEffects
    public boolean createWheelDust(IWheel wheel) {
        if (this.wheelDustCount >= 30) {
            return false;
        }
        this.wheelDustCount++;
        WheelDust effect = (WheelDust) CarEffectsFactory.createWheelDust();
        effect.init(wheel);
        addEffect(effect);
        return true;
    }

    @Override // mobi.sr.game.car.effects.ICarEffects
    public boolean createWheelDirt(IWheel wheel) {
        if (this.wheelDirtCount >= 80) {
            return false;
        }
        this.wheelDirtCount++;
        WheelDirt effect = (WheelDirt) CarEffectsFactory.createWheelDirt(wheel);
        effect.init(wheel);
        addEffect(effect);
        return true;
    }

    @Override // mobi.sr.game.car.effects.ICarEffects
    public boolean createWheelSnow(IWheel wheel) {
        if (this.wheelDirtCount >= 80) {
            return false;
        }
        this.wheelDirtCount++;
        WheelSnow effect = (WheelSnow) CarEffectsFactory.createWheelSnow(wheel);
        effect.init(wheel);
        addEffect(effect);
        return true;
    }

    @Override // mobi.sr.game.car.effects.ICarEffects
    public boolean createSpark(IChassis chassis, Vector2 point) {
        if (this.sparkCount >= 1) {
            return false;
        }
        this.sparkCount++;
        Spark effect = (Spark) CarEffectsFactory.createSpark();
        effect.init(chassis, point);
        addEffect(effect);
        return true;
    }

    @Override // mobi.sr.game.car.effects.ICarEffects
    public boolean createEngineSmoke(IChassis chassis) {
        if (this.engineSmokeCount >= 40) {
            return false;
        }
        this.engineSmokeCount++;
        EngineSmoke effect = (EngineSmoke) CarEffectsFactory.createEngineSmoke();
        effect.init(chassis);
        addEffect(effect);
        return true;
    }

    @Override // mobi.sr.game.car.effects.ICarEffects
    public ObjectMap<IEffect, WorldCarEffectData> getEffectDataMap() {
        return this.effectDataMap;
    }

    @Override // mobi.sr.game.car.effects.ICarEffects
    public void update(float delta) {
        ObjectMap.Keys<IEffect> keys = this.effectDataMap.keys();
        keys.reset();
        while (keys.hasNext) {
            IEffect effect = keys.next();
            if (effect.isOver()) {
                removeEffect(keys, effect);
            } else {
                effect.update(delta);
                ((EffectBase) effect).fill(this.effectDataMap.get(effect));
            }
        }
    }

    @Override // mobi.sr.game.objects.IDestroyable
    public void destroy(World world) {
        ObjectMap.Keys<IEffect> it = this.effectDataMap.keys().iterator();
        while (it.hasNext()) {
            IEffect effect = it.next();
            effect.destroy(world);
            int lsize = this.listeners.size;
            for (int i = 0; i < lsize; i++) {
                this.listeners.get(i).onRemove(effect);
            }
        }
        this.effectDataMap.clear();
        this.listeners.clear();
    }

    @Override // mobi.sr.game.car.effects.ICarEffects
    public void addListener(EffectLifecycleListener listener) {
        this.listeners.add(listener);
    }

    @Override // mobi.sr.game.car.effects.ICarEffects
    public void removeListener(EffectLifecycleListener listener) {
        this.listeners.removeValue(listener, true);
    }

    private void addEffect(IEffect effect) {
        this.effectDataMap.put(effect, new WorldCarEffectData());
        int lsize = this.listeners.size;
        for (int i = 0; i < lsize; i++) {
            this.listeners.get(i).onCreate(effect);
        }
    }

    private void removeEffect(ObjectMap.Keys<IEffect> iterator, IEffect effect) {
        iterator.remove();
        decrementEffect(effect);
        int lsize = this.listeners.size;
        for (int i = 0; i < lsize; i++) {
            this.listeners.get(i).onRemove(effect);
        }
    }

    private void decrementEffect(IEffect effect) {
        switch (effect.getEffectType()) {
            case SPARK:
                this.sparkCount = notNegative(this.sparkCount - 1);
                break;
            case WHEEL_DIRT:
                this.wheelDirtCount = notNegative(this.wheelDirtCount - 1);
                break;
            case WHEEL_DUST:
                this.wheelDustCount = notNegative(this.wheelDustCount - 1);
                break;
            case POINT_SMOKE:
                this.pointSmokeCount = notNegative(this.pointSmokeCount - 1);
                break;
            case WHEEL_SMOKE:
                this.wheelSmokeCount = notNegative(this.wheelSmokeCount - 1);
                break;
            case ENGINE_SMOKE:
                this.engineSmokeCount = notNegative(this.engineSmokeCount - 1);
                break;
        }
    }

    private int notNegative(int value) {
        return MathUtils.clamp(value, 0, Integer.MAX_VALUE);
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
    }
}
