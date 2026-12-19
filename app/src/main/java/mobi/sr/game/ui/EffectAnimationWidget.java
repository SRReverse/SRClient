package mobi.sr.game.ui;

import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.utils.Scaling;
import mobi.sr.game.SRGame;
import mobi.sr.game.graphics.SpriteAnimation;
import mobi.sr.game.ui.base.AnimationWidget;
import mobi.sr.game.ui.base.BaseADrawable;

/* JADX INFO: loaded from: classes3.dex */
public class EffectAnimationWidget extends AnimationWidget {
    private EffectImageType effectType;

    public EffectAnimationWidget() {
        init();
    }

    public EffectAnimationWidget(BaseADrawable drawable, Scaling scaling, int align) {
        super(drawable, scaling, align);
        init();
    }

    public EffectAnimationWidget(BaseADrawable drawable, Scaling scaling) {
        super(drawable, scaling);
        init();
    }

    public EffectAnimationWidget(BaseADrawable drawable) {
        super(drawable);
        init();
    }

    public EffectAnimationWidget(Animation<TextureRegion> animation) {
        super(animation);
        init();
    }

    public EffectAnimationWidget(SpriteAnimation animation) {
        super(animation);
        init();
    }

    private void init() {
        this.effectType = EffectImageType.NONE;
    }

    @Override // mobi.sr.game.ui.base.AnimationWidget, com.badlogic.gdx.scenes.scene2d.ui.Widget, com.badlogic.gdx.scenes.scene2d.Actor
    public void draw(Batch batch, float parentAlpha) {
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
        super.draw(batch, parentAlpha);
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
