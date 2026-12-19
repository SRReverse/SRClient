package mobi.sr.game.car.render;

import com.badlogic.gdx.graphics.g2d.PolygonBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import mobi.sr.game.ui.viewer.base.WorldViewer;
import mobi.sr.game.utils.SquareMathUtils;

/* JADX INFO: loaded from: classes3.dex */
public class NeonRender extends BottomEffectRender {
    public static final float PCW = 0.54285717f;

    public NeonRender(WorldViewer viewer, CarRender parent, TextureRegion region) {
        super(viewer, parent, region, 0.54285717f, 0.46f);
    }

    @Override // mobi.sr.game.car.render.BottomEffectRender, mobi.sr.game.car.render.CarPart
    public void draw(PolygonBatch batch) {
        float angle = SquareMathUtils.normalRelativeAngleDegrees(this.parent.getRotation());
        if (angle >= -90.0f && angle <= 90.0f) {
            super.draw(batch, 2.0f, 0.4f, 1.08f);
        }
    }
}
