package mobi.sr.game.ui.viewer.base;

import com.badlogic.gdx.graphics.g2d.PolygonBatch;
import mobi.sr.game.objects.GroundObjectRendererBase;
import mobi.sr.game.objects.IObject;

/* JADX INFO: loaded from: classes3.dex */
public class GroundObjectEntity {
    private IObject object;
    private GroundObjectRendererBase renderer;

    public GroundObjectEntity(IObject object, GroundObjectRendererBase renderer) {
        this.object = object;
        this.renderer = renderer;
    }

    public void update(float delta) {
        this.renderer.update(delta);
    }

    public void drawBack(PolygonBatch batch) {
        this.renderer.drawBack(batch);
    }

    public void drawFront(PolygonBatch batch) {
        this.renderer.drawFront(batch);
    }

    public GroundObjectRendererBase getRenderer() {
        return this.renderer;
    }

    public IObject getObject() {
        return this.object;
    }
}
