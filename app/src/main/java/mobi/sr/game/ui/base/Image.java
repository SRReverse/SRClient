package mobi.sr.game.ui.base;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.SpriteDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Scaling;

/* JADX INFO: loaded from: classes3.dex */
public class Image extends com.badlogic.gdx.scenes.scene2d.ui.Image {
    private ShaderProgram customShader;
    private boolean isCliping;
    private boolean isMinPref;
    private ImageCustomShaderParams shaderParams;

    public interface ImageCustomShaderParams {
        void onSetCustomShader(ShaderProgram shaderProgram);
    }

    public Image() {
        this.customShader = null;
        init();
    }

    public Image(Drawable drawable, Scaling scaling, int align) {
        super(drawable, scaling, align);
        this.customShader = null;
        init();
    }

    public Image(Drawable drawable, Scaling scaling) {
        super(drawable, scaling);
        this.customShader = null;
        init();
    }

    public Image(Drawable drawable) {
        super(drawable);
        this.customShader = null;
        init();
    }

    public Image(NinePatch patch) {
        super(patch);
        this.customShader = null;
        init();
    }

    public Image(Skin skin, String drawableName) {
        super(skin, drawableName);
        this.customShader = null;
        init();
    }

    public Image(Texture texture) {
        super(texture);
        this.customShader = null;
        init();
    }

    public Image(TextureRegion region) {
        super(region);
        this.customShader = null;
        init();
    }

    public Image(Sprite sprite) {
        super(new SpriteDrawable(sprite));
        this.customShader = null;
        init();
    }

    private void init() {
        this.isMinPref = false;
        this.isCliping = false;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Image, com.badlogic.gdx.scenes.scene2d.ui.Widget, com.badlogic.gdx.scenes.scene2d.Actor
    public void draw(Batch batch, float parentAlpha) {
        ShaderProgram lastShader = null;
        if (this.customShader != null) {
            lastShader = batch.getShader();
            batch.setShader(this.customShader);
            if (this.shaderParams != null) {
                this.shaderParams.onSetCustomShader(this.customShader);
            }
        }
        if (this.isCliping) {
            boolean isClip = clipBegin();
            super.draw(batch, parentAlpha);
            if (isClip) {
                batch.flush();
                clipEnd();
            }
        } else {
            super.draw(batch, parentAlpha);
        }
        if (lastShader != null) {
            batch.setShader(lastShader);
        }
    }

    public void setEmpty() {
        setDrawable(null);
    }

    public void setRegion(TextureRegion region) {
        setDrawable(region == null ? null : new TextureRegionDrawable(region));
    }

    public void setPatch(NinePatch patch) {
        setDrawable(patch == null ? null : new NinePatchDrawable(patch));
    }

    public void setTexture(Texture texture) {
        setDrawable(texture == null ? null : new TextureRegionDrawable(new TextureRegion(texture)));
    }

    public void setSprite(Sprite sprite) {
        setDrawable(sprite == null ? null : new SpriteDrawable(sprite));
    }

    public float getAlpha() {
        return getColor().a;
    }

    public void setAlpha(float alpha) {
        getColor().a = alpha;
    }

    public boolean isMinPref() {
        return this.isMinPref;
    }

    public void setMinPref(boolean isMinPref) {
        this.isMinPref = isMinPref;
    }

    public boolean isCliping() {
        return this.isCliping;
    }

    public void setCliping(boolean isCliping) {
        this.isCliping = isCliping;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Image, com.badlogic.gdx.scenes.scene2d.ui.Widget, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getMinWidth() {
        return this.isMinPref ? getPrefWidth() : super.getMinWidth();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Image, com.badlogic.gdx.scenes.scene2d.ui.Widget, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getMinHeight() {
        return this.isMinPref ? getPrefHeight() : super.getMinHeight();
    }

    public ShaderProgram getCustomShader() {
        return this.customShader;
    }

    public void setCustomShader(ShaderProgram customShader) {
        this.customShader = customShader;
    }

    public void setShaderParams(ImageCustomShaderParams shaderParams) {
        this.shaderParams = shaderParams;
    }
}
