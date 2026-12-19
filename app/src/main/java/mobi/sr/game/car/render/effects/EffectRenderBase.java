package mobi.sr.game.car.render.effects;

import com.badlogic.gdx.graphics.g2d.PolygonBatch;
import com.badlogic.gdx.utils.Pool;
import mobi.sr.game.car.effects.IEffect;
import mobi.sr.game.event.WorldCarEvent;
import mobi.sr.game.ui.viewer.base.WorldViewer;

/* JADX INFO: loaded from: classes3.dex */
public abstract class EffectRenderBase implements Pool.Poolable {
    public static final float AFD = 0.05f;
    private boolean isOver;
    private IEffect physics = null;
    private EffectPool pool = null;
    protected WorldViewer viewer = null;

    public abstract void draw(PolygonBatch polygonBatch);

    public abstract boolean update(float f);

    public void handleCarEvent(WorldCarEvent event) {
    }

    public boolean isPhysics() {
        return this.physics != null;
    }

    public IEffect getPhysics() {
        return this.physics;
    }

    public void setPhysics(IEffect physics) {
        this.physics = physics;
    }

    public boolean isOver() {
        return this.isOver;
    }

    public void setOver() {
        this.isOver = true;
        setPhysics(null);
    }

    public EffectPool getPool() {
        return this.pool;
    }

    public void setPool(EffectPool pool) {
        this.pool = pool;
    }

    public void setViewer(WorldViewer viewer) {
        this.viewer = viewer;
    }

    public WorldViewer getViewer() {
        return this.viewer;
    }

    @Override // com.badlogic.gdx.utils.Pool.Poolable
    public void reset() {
        this.physics = null;
        this.isOver = false;
    }

    protected boolean isExists() {
        return true;
    }

    protected boolean isVisible() {
        return true;
    }
}
