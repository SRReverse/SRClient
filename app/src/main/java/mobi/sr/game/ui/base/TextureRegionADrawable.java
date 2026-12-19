package mobi.sr.game.ui.base;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

/* JADX INFO: loaded from: classes3.dex */
public class TextureRegionADrawable extends BaseADrawable implements ITransformADrawable {
    private Animation<TextureRegion> animation;

    public TextureRegionADrawable(Animation<TextureRegion> animation) {
        setAnimation(animation);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.utils.BaseDrawable, com.badlogic.gdx.scenes.scene2d.utils.Drawable
    public void draw(Batch batch, float x, float y, float width, float height) {
        batch.draw(this.animation.getKeyFrames()[0], x, y, width, height);
    }

    @Override // mobi.sr.game.ui.base.IADrawable
    public void draw(Batch batch, float time, Animation.PlayMode playMode, float x, float y, float width, float height) {
        Animation.PlayMode oldPlayMode = this.animation.getPlayMode();
        this.animation.setPlayMode(playMode);
        batch.draw(this.animation.getKeyFrame(time), x, y, width, height);
        this.animation.setPlayMode(oldPlayMode);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.utils.TransformDrawable
    public void draw(Batch batch, float x, float y, float originX, float originY, float width, float height, float scaleX, float scaleY, float rotation) {
        batch.draw(this.animation.getKeyFrames()[0], x, y, originX, originY, width, height, scaleX, scaleY, rotation);
    }

    @Override // mobi.sr.game.ui.base.ITransformADrawable
    public void draw(Batch batch, float time, Animation.PlayMode playMode, float x, float y, float originX, float originY, float width, float height, float scaleX, float scaleY, float rotation) {
        Animation.PlayMode oldPlayMode = this.animation.getPlayMode();
        this.animation.setPlayMode(playMode);
        batch.draw(this.animation.getKeyFrame(time), x, y, originX, originY, width, height, scaleX, scaleY, rotation);
        this.animation.setPlayMode(oldPlayMode);
    }

    public void setAnimation(Animation<TextureRegion> animation) {
        if (animation == null) {
            throw new IllegalArgumentException("animation cannot be null");
        }
        if (animation.getKeyFrames() == null || animation.getKeyFrames().length == 0) {
            throw new IllegalArgumentException("animation must contains frames");
        }
        this.animation = animation;
        TextureRegion region = this.animation.getKeyFrames()[0];
        setMinWidth(region.getRegionWidth());
        setMinHeight(region.getRegionHeight());
    }

    public Animation getAnimation() {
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
