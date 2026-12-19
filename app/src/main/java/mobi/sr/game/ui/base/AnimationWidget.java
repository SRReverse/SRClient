package mobi.sr.game.ui.base;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.ui.Widget;
import com.badlogic.gdx.utils.Scaling;
import mobi.sr.game.graphics.SpriteAnimation;

/* JADX INFO: loaded from: classes3.dex */
public class AnimationWidget extends Widget {
    private IADrawable drawable;
    private float imageHeight;
    private float imageWidth;
    private float imageX;
    private float imageY;
    private boolean isMinPref;
    private boolean isPlay;
    private Animation.PlayMode playMode;
    private Scaling scaling;
    private float time;
    private int align = 1;

    public AnimationWidget() {
        init(null, Scaling.stretch, 1);
    }

    public AnimationWidget(BaseADrawable drawable, Scaling scaling, int align) {
        init(drawable, scaling, align);
    }

    public AnimationWidget(BaseADrawable drawable, Scaling scaling) {
        init(drawable, scaling, 1);
    }

    public AnimationWidget(BaseADrawable drawable) {
        init(drawable, Scaling.stretch, 1);
    }

    public AnimationWidget(Animation<TextureRegion> animation) {
        init(new TextureRegionADrawable(animation), Scaling.stretch, 1);
    }

    public AnimationWidget(SpriteAnimation animation) {
        init(new SpriteADrawable(animation), Scaling.stretch, 1);
    }

    private void init(BaseADrawable drawable, Scaling scaling, int align) {
        setDrawable(drawable);
        this.scaling = scaling;
        this.align = align;
        setSize(getPrefWidth(), getPrefHeight());
        this.isMinPref = false;
    }

    public void setEmpty() {
        setDrawable(null);
    }

    public void setAnimation(Animation<TextureRegion> animation) {
        setDrawable(animation == null ? null : new TextureRegionADrawable(animation));
    }

    public void setSprite(SpriteAnimation animation) {
        setDrawable(animation == null ? null : new SpriteADrawable(animation));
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

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Widget, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getMinWidth() {
        if (this.isMinPref) {
            return getPrefWidth();
        }
        return 0.0f;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Widget, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getMinHeight() {
        if (this.isMinPref) {
            return getPrefHeight();
        }
        return 0.0f;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        super.act(delta);
        if (this.isPlay) {
            this.time += delta;
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Widget, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        if (this.drawable != null) {
            float regionWidth = this.drawable.getMinWidth();
            float regionHeight = this.drawable.getMinHeight();
            float width = getWidth();
            float height = getHeight();
            Vector2 size = this.scaling.apply(regionWidth, regionHeight, width, height);
            this.imageWidth = size.x;
            this.imageHeight = size.y;
            if ((this.align & 8) != 0) {
                this.imageX = 0.0f;
            } else if ((this.align & 16) != 0) {
                this.imageX = (int) (width - this.imageWidth);
            } else {
                this.imageX = (int) ((width / 2.0f) - (this.imageWidth / 2.0f));
            }
            if ((this.align & 2) != 0) {
                this.imageY = (int) (height - this.imageHeight);
            } else if ((this.align & 4) != 0) {
                this.imageY = 0.0f;
            } else {
                this.imageY = (int) ((height / 2.0f) - (this.imageHeight / 2.0f));
            }
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Widget, com.badlogic.gdx.scenes.scene2d.Actor
    public void draw(Batch batch, float parentAlpha) {
        validate();
        Color color = getColor();
        batch.setColor(color.r, color.g, color.b, color.a * parentAlpha);
        float x = getX();
        float y = getY();
        float scaleX = getScaleX();
        float scaleY = getScaleY();
        if (this.drawable instanceof ITransformADrawable) {
            float rotation = getRotation();
            if (scaleX != 1.0f || scaleY != 1.0f || rotation != 0.0f) {
                ((ITransformADrawable) this.drawable).draw(batch, this.time, this.playMode, x + this.imageX, y + this.imageY, getOriginX() - this.imageX, getOriginY() - this.imageY, this.imageWidth, this.imageHeight, scaleX, scaleY, rotation);
                return;
            }
        }
        if (this.drawable != null) {
            this.drawable.draw(batch, this.time, this.playMode, x + this.imageX, y + this.imageY, this.imageWidth * scaleX, this.imageHeight * scaleY);
        }
    }

    public void setDrawable(IADrawable drawable) {
        if (this.drawable != drawable) {
            if (drawable == null || getPrefWidth() != drawable.getMinWidth() || getPrefHeight() != drawable.getMinHeight()) {
                invalidateHierarchy();
            }
            this.drawable = drawable;
            this.time = 0.0f;
            this.playMode = Animation.PlayMode.NORMAL;
            this.isPlay = false;
        }
    }

    public IADrawable getDrawable() {
        return this.drawable;
    }

    public void setScaling(Scaling scaling) {
        if (scaling == null) {
            throw new IllegalArgumentException("scaling cannot be null.");
        }
        this.scaling = scaling;
    }

    public void setAlign(int align) {
        this.align = align;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Widget, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        if (this.drawable != null) {
            return this.drawable.getMinWidth();
        }
        return 0.0f;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Widget, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        if (this.drawable != null) {
            return this.drawable.getMinHeight();
        }
        return 0.0f;
    }

    public float getImageX() {
        return this.imageX;
    }

    public float getImageY() {
        return this.imageY;
    }

    public float getImageWidth() {
        return this.imageWidth;
    }

    public float getImageHeight() {
        return this.imageHeight;
    }

    public Animation.PlayMode getPlayMode() {
        return this.playMode;
    }

    public void setPlayMode(Animation.PlayMode playMode) {
        this.playMode = playMode;
    }

    public void play() {
        this.isPlay = true;
    }

    public void replay() {
        stop();
        play();
    }

    public void stop() {
        this.isPlay = false;
        this.time = 0.0f;
    }

    public void pause() {
        this.isPlay = false;
    }

    public boolean isPlay() {
        return this.isPlay;
    }

    public boolean isFinished() {
        return this.time >= getDuration();
    }

    public float getFrameDuration() {
        if (this.drawable != null) {
            return this.drawable.getFrameDuration();
        }
        return 0.0f;
    }

    public float getDuration() {
        if (this.drawable != null) {
            return this.drawable.getDuration();
        }
        return 0.0f;
    }

    public float getTime() {
        return this.time;
    }

    public void setTime(float time) {
        this.time = time;
    }

    public static class PlayAction extends Action {
        @Override // com.badlogic.gdx.scenes.scene2d.Action
        public boolean act(float delta) {
            ((AnimationWidget) this.target).play();
            return true;
        }
    }

    public static class ReplayAction extends Action {
        @Override // com.badlogic.gdx.scenes.scene2d.Action
        public boolean act(float delta) {
            ((AnimationWidget) this.target).replay();
            return true;
        }
    }

    public static class PauseAction extends Action {
        @Override // com.badlogic.gdx.scenes.scene2d.Action
        public boolean act(float delta) {
            ((AnimationWidget) this.target).pause();
            return true;
        }
    }

    public static class StopAction extends Action {
        @Override // com.badlogic.gdx.scenes.scene2d.Action
        public boolean act(float delta) {
            ((AnimationWidget) this.target).stop();
            return true;
        }
    }
}
