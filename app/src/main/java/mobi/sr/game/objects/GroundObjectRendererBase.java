package mobi.sr.game.objects;

import com.badlogic.gdx.graphics.g2d.PolygonBatch;
import mobi.sr.game.ui.viewer.base.WorldViewer;

/* JADX INFO: loaded from: classes3.dex */
public abstract class GroundObjectRendererBase {
    protected WorldViewer viewer;

    public abstract void drawBack(PolygonBatch polygonBatch);

    public abstract void drawFront(PolygonBatch polygonBatch);

    public abstract boolean update(float f);

    public void setViewer(WorldViewer viewer) {
        this.viewer = viewer;
    }

    public WorldViewer getViewer() {
        return this.viewer;
    }
}
