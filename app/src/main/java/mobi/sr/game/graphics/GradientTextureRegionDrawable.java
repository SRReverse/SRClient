package mobi.sr.game.graphics;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.StageBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import java.util.List;
import mobi.sr.logic.car.base.BaseColor;

/* JADX INFO: loaded from: classes3.dex */
public class GradientTextureRegionDrawable extends TextureRegionDrawable {
    private BaseColor baseColor;
    private static final TextureRegion REGION = new TextureRegion();
    private static final Color COLOR_A = new Color();
    private static final Color COLOR_B = new Color();

    public GradientTextureRegionDrawable() {
    }

    public GradientTextureRegionDrawable(TextureRegion region) {
        this(region, (BaseColor) null);
    }

    public GradientTextureRegionDrawable(TextureRegion region, BaseColor baseColor) {
        super(region);
        this.baseColor = baseColor;
    }

    public GradientTextureRegionDrawable(TextureRegionDrawable drawable, BaseColor baseColor) {
        super(drawable);
        this.baseColor = baseColor;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable, com.badlogic.gdx.scenes.scene2d.utils.BaseDrawable, com.badlogic.gdx.scenes.scene2d.utils.Drawable
    public void draw(Batch batch, float x, float y, float width, float height) {
        if (this.baseColor != null || (this.baseColor.getColors().size() >= 2 && (batch instanceof StageBatch))) {
            drawGradient((StageBatch) batch, x, y, width, height);
        } else {
            super.draw(batch, x, y, width, height);
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable, com.badlogic.gdx.scenes.scene2d.utils.TransformDrawable
    public void draw(Batch batch, float x, float y, float originX, float originY, float width, float height, float scaleX, float scaleY, float rotation) {
        if (this.baseColor != null || (this.baseColor.getColors().size() >= 2 && (batch instanceof StageBatch))) {
            drawGradient((StageBatch) batch, x, y, width, height);
        } else {
            super.draw(batch, x, y, originX, originY, width, height, scaleX, scaleY, rotation);
        }
    }

    private void drawGradient(StageBatch batch, float x, float y, float width, float height) {
        List<BaseColor.ColorItem> colors = this.baseColor.getColors();
        int count = colors.size() - 1;
        for (int i = 0; i < count; i++) {
            BaseColor.ColorItem cc = colors.get(i);
            BaseColor.ColorItem nc = colors.get(i + 1);
            float a1 = cc.getDelta();
            float a2 = nc.getDelta();
            float da = a2 - a1;
            float segmentHeight = height * da;
            float segmentY = y + (height * a1);
            REGION.setRegion(getRegion());
            float v1 = REGION.getV();
            float v2 = REGION.getV2();
            float dv = Math.abs(REGION.getV2() - REGION.getV());
            if (dv != 0.0f) {
                if (v1 < v2) {
                    REGION.setRegion(REGION.getU(), v2 - (dv * a2), REGION.getU2(), v2 - (dv * a1));
                } else {
                    REGION.setRegion(REGION.getU(), (dv * a2) + v2, REGION.getU2(), (dv * a1) + v2);
                }
                COLOR_A.set(cc.getColor());
                COLOR_B.set(nc.getColor());
                batch.draw(REGION, x, segmentY, width, segmentHeight, COLOR_A, COLOR_B, false);
            }
        }
    }

    public BaseColor getBaseColor() {
        return this.baseColor;
    }

    public void setBaseColor(BaseColor baseColor) {
        this.baseColor = baseColor;
    }
}
