package mobi.sr.game.ui.base;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import mobi.sr.game.graphics.SpriteAnimation;

/* JADX INFO: loaded from: classes3.dex */
public class SpriteADrawable extends BaseADrawable implements ITransformADrawable {
    private SpriteAnimation animation;

    public SpriteADrawable(SpriteAnimation animation) {
        setAnimation(animation);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.utils.BaseDrawable, com.badlogic.gdx.scenes.scene2d.utils.Drawable
    public void draw(Batch batch, float x, float y, float width, float height) {
        draw(batch, this.animation.getKeyFrames()[0], x, y, width, height);
    }

    @Override // mobi.sr.game.ui.base.IADrawable
    public void draw(Batch batch, float time, Animation.PlayMode playMode, float x, float y, float width, float height) {
        Animation.PlayMode oldPlayMode = this.animation.getPlayMode();
        this.animation.setPlayMode(playMode);
        draw(batch, this.animation.getKeyFrame(time), x, y, width, height);
        this.animation.setPlayMode(oldPlayMode);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.utils.TransformDrawable
    public void draw(Batch batch, float x, float y, float originX, float originY, float width, float height, float scaleX, float scaleY, float rotation) {
        draw(batch, this.animation.getKeyFrames()[0], x, y, originX, originY, width, height, scaleX, scaleY, rotation);
    }

    @Override // mobi.sr.game.ui.base.ITransformADrawable
    public void draw(Batch batch, float time, Animation.PlayMode playMode, float x, float y, float originX, float originY, float width, float height, float scaleX, float scaleY, float rotation) {
        Animation.PlayMode oldPlayMode = this.animation.getPlayMode();
        this.animation.setPlayMode(playMode);
        draw(batch, this.animation.getKeyFrame(time), x, y, originX, originY, width, height, scaleX, scaleY, rotation);
        this.animation.setPlayMode(oldPlayMode);
    }

    public void draw(Batch batch, Sprite sprite, float x, float y, float width, float height) {
        Color spriteColor = sprite.getColor();
        float batchColor = batch.getPackedColor();
        sprite.setColor(batch.getColor().mul(spriteColor));
        sprite.setRotation(0.0f);
        sprite.setScale(1.0f, 1.0f);
        sprite.setBounds(x, y, width, height);
        sprite.draw(batch);
        sprite.setColor(spriteColor);
        batch.setColor(batchColor);
    }

    public void draw(Batch batch, Sprite sprite, float x, float y, float originX, float originY, float width, float height, float scaleX, float scaleY, float rotation) {
        Color spriteColor = sprite.getColor();
        float batchColor = batch.getPackedColor();
        sprite.setColor(batch.getColor().mul(spriteColor));
        sprite.setOrigin(originX, originY);
        sprite.setRotation(rotation);
        sprite.setScale(scaleX, scaleY);
        sprite.setBounds(x, y, width, height);
        sprite.draw(batch);
        sprite.setColor(spriteColor);
        batch.setColor(batchColor);
    }

    public void setAnimation(SpriteAnimation animation) {
        if (animation == null) {
            throw new IllegalArgumentException("animation cannot be null");
        }
        if (animation.getKeyFrames() == null || animation.getKeyFrames().length == 0) {
            throw new IllegalArgumentException("animation must contains frames");
        }
        this.animation = animation;
        Sprite sprite = this.animation.getKeyFrames()[0];
        setMinWidth(sprite.getWidth());
        setMinHeight(sprite.getHeight());
    }

    public SpriteAnimation getAnimation() {
        return this.animation;
    }

    @Override // mobi.sr.game.ui.base.IADrawable
    public float getDuration() {
        return this.animation.getAnimationDuration();
    }

    @Override // mobi.sr.game.ui.base.IADrawable
    public float getFrameDuration() {
        return this.animation.getFrameDuration();
    }
}
