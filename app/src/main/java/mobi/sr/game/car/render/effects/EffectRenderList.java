package mobi.sr.game.car.render.effects;

import com.badlogic.gdx.graphics.g2d.PolygonBatch;
import com.badlogic.gdx.utils.DelayedRemovalArray;
import com.badlogic.gdx.utils.Disposable;
import mobi.sr.game.car.effects.IEffect;
import mobi.sr.game.event.WorldCarEvent;

/* JADX INFO: loaded from: classes3.dex */
public class EffectRenderList implements Disposable {
    private final DelayedRemovalArray<EffectRenderBase> effects = new DelayedRemovalArray<>();

    public void add(EffectRenderBase effect) {
        if (effect == null) {
            throw new IllegalArgumentException("effect cannot be null");
        }
        this.effects.add(effect);
    }

    public void remove(EffectRenderBase effect) {
        if (effect == null) {
            throw new IllegalArgumentException("effect cannot be null");
        }
        boolean removed = this.effects.removeValue(effect, true);
        if (!removed) {
            EffectPool pool = effect.getPool();
            if (pool != null) {
                pool.free(effect);
            }
            throw new IllegalArgumentException("effect not found!");
        }
    }

    public void clear() {
        this.effects.clear();
    }

    public void overAllEffects() {
        for (EffectRenderBase effect : this.effects) {
            effect.setOver();
        }
    }

    public void update(float delta) {
        this.effects.begin();
        int size = this.effects.size;
        for (int i = 0; i < size; i++) {
            EffectRenderBase effect = this.effects.get(i);
            if (effect.isOver() || !effect.update(delta)) {
                this.effects.removeIndex(i);
                EffectPool pool = effect.getPool();
                if (pool != null) {
                    pool.free(effect);
                }
            }
        }
        this.effects.end();
    }

    public void draw(PolygonBatch batch) {
        int size = this.effects.size;
        for (int i = 0; i < size; i++) {
            this.effects.get(i).draw(batch);
        }
    }

    public void handleCarEvent(WorldCarEvent event) {
        int size = this.effects.size;
        for (int i = 0; i < size; i++) {
            this.effects.get(i).handleCarEvent(event);
        }
    }

    public boolean onRemovePhysics(IEffect effect) {
        boolean result = false;
        this.effects.begin();
        int size = this.effects.size;
        for (int i = 0; i < size; i++) {
            EffectRenderBase e = this.effects.get(i);
            if (e.isPhysics() && e.getPhysics() == effect) {
                this.effects.removeIndex(i);
                EffectPool pool = e.getPool();
                if (pool != null) {
                    pool.free(e);
                }
                result = true;
                break;
            }
        }
        this.effects.end();
        return result;
    }

    public int getSize() {
        return this.effects.size;
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        overAllEffects();
        clear();
    }
}
