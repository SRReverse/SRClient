package mobi.sr.game.ui;

import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Scaling;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.Image;

/* JADX INFO: loaded from: classes3.dex */
public class EffectImage extends Image {
    private EffectImageType effectType;

    public EffectImage() {
        init();
    }

    public EffectImage(Drawable drawable, Scaling scaling, int align) {
        super(drawable, scaling, align);
        init();
    }

    public EffectImage(Drawable drawable, Scaling scaling) {
        super(drawable, scaling);
        init();
    }

    public EffectImage(Drawable drawable) {
        super(drawable);
        init();
    }

    public EffectImage(NinePatch patch) {
        super(patch);
        init();
    }

    public EffectImage(Skin skin, String drawableName) {
        super(skin, drawableName);
        init();
    }

    public EffectImage(Texture texture) {
        super(texture);
        init();
    }

    public EffectImage(TextureRegion region) {
        super(region);
        init();
    }

    public EffectImage(Sprite sprite) {
        super(sprite);
        init();
    }

    private void init() {
        this.effectType = EffectImageType.NONE;
    }

    @Override // mobi.sr.game.ui.base.Image, com.badlogic.gdx.scenes.scene2d.ui.Image, com.badlogic.gdx.scenes.scene2d.ui.Widget, com.badlogic.gdx.scenes.scene2d.Actor
    public void draw(Batch batch, float parentAlpha) {
        if (isVisible()) {
            if (this.effectType == EffectImageType.SCREEN) {
                int lastBlendSrcFunc = batch.getBlendSrcFunc();
                int lastBlendDstFunc = batch.getBlendDstFunc();
                ShaderProgram lastShader = batch.getShader();
                batch.setBlendFunction(GL20.GL_ONE_MINUS_DST_COLOR, 1);
                batch.setShader(SRGame.getInstance().getShaderScreen());
                super.draw(batch, parentAlpha);
                batch.setBlendFunction(lastBlendSrcFunc, lastBlendDstFunc);
                batch.setShader(lastShader);
                return;
            }
            if (this.effectType == EffectImageType.LINEAR_DODGE) {
                int lastBlendSrcFunc2 = batch.getBlendSrcFunc();
                int lastBlendDstFunc2 = batch.getBlendDstFunc();
                batch.setBlendFunction(GL20.GL_SRC_ALPHA, 1);
                super.draw(batch, parentAlpha);
                batch.setBlendFunction(lastBlendSrcFunc2, lastBlendDstFunc2);
                return;
            }
            super.draw(batch, parentAlpha);
        }
    }

    public EffectImageType getEffectType() {
        return this.effectType;
    }

    public void setEffectType(EffectImageType effectType) {
        if (effectType == null) {
            effectType = EffectImageType.NONE;
        }
        this.effectType = effectType;
    }
}
