package mobi.sr.game.car.effects;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ObjectMap;
import com.badlogic.gdx.utils.SnapshotArray;
import mobi.sr.common.proto.compiled.CarDataContainer;
import mobi.sr.game.car.physics.part.IChassis;
import mobi.sr.game.car.physics.part.IWheel;

/* JADX INFO: loaded from: classes.dex */
@Deprecated
public class CarEffectsFacade implements ICarEffects {
    private ICarEffects carEffects;
    private final EffectLifecycleListenerWrapper wrapper;
    private final SnapshotArray<EffectLifecycleListener> listeners = new SnapshotArray<>(EffectLifecycleListener.class);
    private final Array<EffectProxy> effectProxies = new Array<>();

    public CarEffectsFacade(ICarEffects carEffects) {
        this.carEffects = carEffects;
        this.wrapper = new EffectLifecycleListenerWrapper(carEffects.getEffectDataMap());
        this.carEffects.addListener(this.wrapper);
    }

    @Override // mobi.sr.game.car.effects.ICarEffects
    public void addListener(EffectLifecycleListener listener) {
        this.listeners.add(listener);
    }

    @Override // mobi.sr.game.car.effects.ICarEffects
    public void removeListener(EffectLifecycleListener listener) {
        this.listeners.removeValue(listener, true);
    }

    @Override // mobi.sr.game.car.effects.ICarEffects
    public boolean createWheelSmoke(IWheel wheel, float initialAlpha) {
        return this.carEffects.createWheelSmoke(wheel, initialAlpha);
    }

    @Override // mobi.sr.game.car.effects.ICarEffects
    public boolean createWheelDust(IWheel wheel) {
        return this.carEffects.createWheelDust(wheel);
    }

    @Override // mobi.sr.game.car.effects.ICarEffects
    public boolean createWheelDirt(IWheel wheel) {
        return this.carEffects.createWheelDirt(wheel);
    }

    @Override // mobi.sr.game.car.effects.ICarEffects
    public boolean createWheelSnow(IWheel wheel) {
        return this.carEffects.createWheelSnow(wheel);
    }

    @Override // mobi.sr.game.car.effects.ICarEffects
    public boolean createSpark(IChassis chassis, Vector2 point) {
        return this.carEffects.createSpark(chassis, point);
    }

    @Override // mobi.sr.game.car.effects.ICarEffects
    public boolean createEngineSmoke(IChassis chassis) {
        return this.carEffects.createEngineSmoke(chassis);
    }

    @Override // mobi.sr.game.car.effects.ICarEffects
    public ObjectMap<IEffect, WorldCarEffectData> getEffectDataMap() {
        return null;
    }

    @Override // mobi.sr.game.car.effects.ICarEffects
    public void update(float delta) {
        for (EffectProxy proxy : this.effectProxies) {
            proxy.update(delta);
        }
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        this.listeners.clear();
        this.effectProxies.clear();
    }

    /* JADX INFO: loaded from: classes3.dex */
    private class EffectLifecycleListenerWrapper implements EffectLifecycleListener {
        private final ObjectMap<IEffect, WorldCarEffectData> effectDataMap;

        private EffectLifecycleListenerWrapper(ObjectMap<IEffect, WorldCarEffectData> effectDataMap) {
            this.effectDataMap = effectDataMap;
        }

        @Override // mobi.sr.game.car.effects.EffectLifecycleListener
        public void onCreate(IEffect effect) {
            EffectLifecycleListener[] elements = (EffectLifecycleListener[]) CarEffectsFacade.this.listeners.begin();
            int lsize = CarEffectsFacade.this.listeners.size;
            for (int i = 0; i < lsize; i++) {
                EffectProxy proxy = CarEffectsFacade.this.new EffectProxy(effect, this.effectDataMap.get(effect));
                CarEffectsFacade.this.effectProxies.add(proxy);
                elements[i].onCreate(proxy);
            }
            CarEffectsFacade.this.listeners.end();
        }

        @Override // mobi.sr.game.car.effects.EffectLifecycleListener
        public void onRemove(IEffect effect) {
            EffectLifecycleListener[] elements = (EffectLifecycleListener[]) CarEffectsFacade.this.listeners.begin();
            int lsize = CarEffectsFacade.this.listeners.size;
            for (int i = 0; i < lsize; i++) {
                for (EffectProxy proxy : CarEffectsFacade.this.effectProxies) {
                    if (proxy.getOrigin().equals(effect)) {
                        elements[i].onRemove(effect);
                        CarEffectsFacade.this.effectProxies.removeValue(proxy, true);
                        break;
                    }
                }
            }
            CarEffectsFacade.this.listeners.end();
        }
    }

    /* JADX INFO: loaded from: classes3.dex */
    private class EffectProxy implements IEffect {
        private IEffect effect;
        private WorldCarEffectData srcData;
        private WorldCarEffectData dstData = new WorldCarEffectData();

        public EffectProxy(IEffect effect, WorldCarEffectData srcData) {
            this.effect = effect;
            this.srcData = srcData;
        }

        IEffect getOrigin() {
            return this.effect;
        }

        @Override // mobi.sr.game.car.effects.IEffect
        public void update(float delta) {
            this.dstData.copy(this.srcData);
        }

        @Override // mobi.sr.game.car.effects.IEffect
        public Vector2 getPosition() {
            return this.dstData.position;
        }

        @Override // mobi.sr.game.car.effects.IEffect
        public float getRotation() {
            return this.dstData.rotation;
        }

        @Override // mobi.sr.game.car.effects.IEffect
        public void setOver() {
            this.effect.setOver();
        }

        @Override // mobi.sr.game.car.effects.IEffect
        public boolean isOver() {
            return this.effect.isOver();
        }

        @Override // mobi.sr.game.car.effects.IEffect
        public void destroy(World world) {
        }

        @Override // mobi.sr.game.car.effects.IEffect
        public CarDataContainer.CarEffectDataProto.CarEffectType getEffectType() {
            return this.effect.getEffectType();
        }

        @Override // mobi.sr.game.car.effects.IEffect
        public float getTime() {
            return this.dstData.time;
        }

        @Override // mobi.sr.game.car.effects.IEffect
        public float getTimeLife() {
            return this.dstData.timeLife;
        }

        @Override // mobi.sr.game.car.effects.IEffect
        public float getSize() {
            return this.dstData.size;
        }

        @Override // mobi.sr.game.car.effects.IEffect
        public float getDensity() {
            return this.dstData.density;
        }

        @Override // mobi.sr.game.car.effects.IEffect
        public float getTemperature() {
            return this.dstData.temperature;
        }

        @Override // mobi.sr.game.car.effects.IEffect
        public boolean isTop() {
            return this.dstData.isTop;
        }

        @Override // mobi.sr.game.car.effects.IEffect
        public int getSmokeColor() {
            return this.dstData.smokeColor;
        }
    }
}
