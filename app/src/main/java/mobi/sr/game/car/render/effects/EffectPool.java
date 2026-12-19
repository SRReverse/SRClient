package mobi.sr.game.car.render.effects;

import com.badlogic.gdx.utils.ObjectMap;
import com.badlogic.gdx.utils.Pool;
import com.badlogic.gdx.utils.ReflectionPool;

/* JADX INFO: loaded from: classes3.dex */
public class EffectPool {
    private final ObjectMap<Class, Pool> typePools = new ObjectMap<>();

    public <T> Pool<T> get(Class<T> type, int max) {
        Pool<T> pool = this.typePools.get(type);
        if (pool == null) {
            Pool pool2 = new ReflectionPool(type, 4, max);
            this.typePools.put(type, pool2);
            return pool2;
        }
        return pool;
    }

    private <T> Pool<T> get(Class<T> type) {
        return get(type, 100);
    }

    public <T extends EffectRenderBase> T obtain(Class<T> type) {
        T t = (T) get(type).obtain();
        t.setPool(this);
        return t;
    }

    public void free(EffectRenderBase object) {
        if (object == null) {
            throw new IllegalArgumentException("Object cannot be null.");
        }
        Pool pool = this.typePools.get(object.getClass());
        if (pool != null) {
            pool.free(object);
        }
    }
}
