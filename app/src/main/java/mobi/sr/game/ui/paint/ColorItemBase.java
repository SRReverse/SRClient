package mobi.sr.game.ui.paint;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import mobi.sr.game.graphics.GradientTextureRegionDrawable;
import mobi.sr.game.ui.base.Image;
import mobi.sr.logic.car.base.BaseColor;

/* JADX INFO: loaded from: classes3.dex */
public class ColorItemBase extends Image {
    private BaseColor baseColor;
    private GradientTextureRegionDrawable drawable;

    private ColorItemBase(TextureAtlas atlas) {
        this.drawable = new GradientTextureRegionDrawable(atlas.findRegion("color_item_base"));
        setDrawable(this.drawable);
        this.baseColor = null;
    }

    public static ColorItemBase newInstance(TextureAtlas atlas) {
        ColorItemBase instance = new ColorItemBase(atlas);
        return instance;
    }

    public BaseColor getBaseColor() {
        return this.baseColor;
    }

    public void setBaseColor(BaseColor baseColor) {
        this.baseColor = baseColor;
        this.drawable.setBaseColor(baseColor);
    }
}
