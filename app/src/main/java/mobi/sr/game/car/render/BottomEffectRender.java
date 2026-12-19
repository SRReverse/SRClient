package mobi.sr.game.car.render;

import com.badlogic.gdx.graphics.g2d.PolygonBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import mobi.sr.game.ground.physics.PointFloatArray;
import mobi.sr.game.statistics.Statistics;
import mobi.sr.game.ui.viewer.base.Ground;
import mobi.sr.game.ui.viewer.base.WorldViewer;

/* JADX INFO: loaded from: classes3.dex */
public abstract class BottomEffectRender implements CarPart {
    private float chassisWidth;
    private float height;
    protected final CarRender parent;
    private final float pcw;
    private TextureRegion region;
    private float sourceHeight;
    private float sourceWidth;
    protected final WorldViewer viewer;
    private float width;
    private float yFactor;
    private boolean entityCreated = false;

    public BottomEffectRender(WorldViewer viewer, CarRender parent, TextureRegion region, float pcw, float yFactor) {
        this.viewer = viewer;
        this.parent = parent;
        this.region = region;
        this.sourceWidth = region.getRegionWidth();
        this.sourceHeight = region.getRegionHeight();
        this.chassisWidth = parent.getChassisWidth();
        this.pcw = pcw;
        float ppm = (this.sourceWidth * pcw) / this.chassisWidth;
        this.width = this.sourceWidth / ppm;
        this.height = this.sourceHeight / ppm;
        this.yFactor = yFactor;
    }

    @Override // mobi.sr.game.car.render.CarPart
    public void draw(PolygonBatch batch) {
        draw(batch, 4.0f, 0.8f, 1.02f);
    }

    public void draw(PolygonBatch batch, boolean isYAplha) {
        draw(batch, 4.0f, isYAplha ? 0.8f : 5.0f, 1.02f);
    }

    public void draw(PolygonBatch batch, float scaleHeight, float alphaHeight, float maxScale) {
        PointFloatArray polyline;
        int count;
        if (this.parent.getEntity().isCreated() ^ this.entityCreated) {
            this.entityCreated = true;
            this.chassisWidth = this.parent.getChassisWidth();
            float ppm = (this.sourceWidth * this.pcw) / this.chassisWidth;
            this.width = this.sourceWidth / ppm;
            this.height = this.sourceHeight / ppm;
        }
        Ground ground = this.viewer.getGround();
        if (ground != null && (polyline = ground.getPolyline()) != null && (count = polyline.getPointCount()) >= 2) {
            float[] line = polyline.items;
            float centerX = this.parent.getX();
            float centerY = this.parent.getY();
            float trackCenterY = 0.0f;
            float x0 = line[0];
            float y0 = line[1];
            float xl = line[(count * 2) - 2];
            float yl = line[(count * 2) - 1];
            if (centerX <= x0) {
                trackCenterY = y0;
            } else if (centerX >= xl) {
                trackCenterY = yl;
            } else {
                for (int i = 0; i < count - 1; i++) {
                    float x1 = line[i * 2];
                    float x2 = line[(i * 2) + 2];
                    if (centerX >= x1 && centerX <= x2) {
                        float yi = line[(i * 2) + 1];
                        float yi1 = line[(i * 2) + 3];
                        trackCenterY = yi + ((yi1 - yi) * ((centerX - x1) / (x2 - x1)));
                        break;
                    }
                }
            }
            float d = centerY - trackCenterY;
            float scale = MathUtils.clamp(maxScale - (d / scaleHeight), 0.125f, maxScale);
            float alpha = Interpolation.circleIn.apply(1.0f, 0.0f, d / alphaHeight);
            float alpha2 = MathUtils.clamp(alpha, 0.0f, 1.0f);
            float width = this.width;
            float height = this.height;
            float width2 = width * Math.abs((float) Math.cos(0.017453292f * this.parent.getRotation())) * scale;
            float height2 = height * scale;
            float x = centerX - (0.5f * width2);
            float y = (-height2) * this.yFactor;
            batch.setColor(1.0f, 1.0f, 1.0f, alpha2);
            try {
                if (!batch.isDrawing()) {
                    batch.begin();
                }
                Ground.drawOnLine(batch, polyline, this.region, x, y, width2, height2);
            } catch (Exception e) {
                e.printStackTrace();
                Statistics.onError(e);
            }
        }
    }
}
