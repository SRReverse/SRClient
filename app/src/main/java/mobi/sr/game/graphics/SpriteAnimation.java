package mobi.sr.game.graphics;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Array;

/* JADX INFO: loaded from: classes3.dex */
public class SpriteAnimation {
    private float animationDuration;
    private float frameDuration;
    final Sprite[] keyFrames;
    private int lastFrameNumber;
    private float lastStateTime;
    private Animation.PlayMode playMode;

    public SpriteAnimation(float frameDuration, TextureAtlas atlas, String name) {
        this(frameDuration, atlas.createSprites(name));
    }

    public SpriteAnimation(float frameDuration, Array<? extends Sprite> keyFrames) {
        this.playMode = Animation.PlayMode.NORMAL;
        this.frameDuration = frameDuration;
        this.animationDuration = keyFrames.size * frameDuration;
        this.keyFrames = new Sprite[keyFrames.size];
        int n = keyFrames.size;
        for (int i = 0; i < n; i++) {
            this.keyFrames[i] = keyFrames.get(i);
        }
        this.playMode = Animation.PlayMode.NORMAL;
    }

    public SpriteAnimation(float frameDuration, Array<? extends Sprite> keyFrames, Animation.PlayMode playMode) {
        this.playMode = Animation.PlayMode.NORMAL;
        this.frameDuration = frameDuration;
        this.animationDuration = keyFrames.size * frameDuration;
        this.keyFrames = new Sprite[keyFrames.size];
        int n = keyFrames.size;
        for (int i = 0; i < n; i++) {
            this.keyFrames[i] = keyFrames.get(i);
        }
        this.playMode = playMode;
    }

    public SpriteAnimation(float frameDuration, Sprite... keyFrames) {
        this.playMode = Animation.PlayMode.NORMAL;
        this.frameDuration = frameDuration;
        this.animationDuration = keyFrames.length * frameDuration;
        this.keyFrames = keyFrames;
        this.playMode = Animation.PlayMode.NORMAL;
    }

    public Sprite getKeyFrame(float stateTime, boolean looping) {
        Animation.PlayMode oldPlayMode = this.playMode;
        if (looping && (this.playMode == Animation.PlayMode.NORMAL || this.playMode == Animation.PlayMode.REVERSED)) {
            if (this.playMode == Animation.PlayMode.NORMAL) {
                this.playMode = Animation.PlayMode.LOOP;
            } else {
                this.playMode = Animation.PlayMode.LOOP_REVERSED;
            }
        } else if (!looping && this.playMode != Animation.PlayMode.NORMAL && this.playMode != Animation.PlayMode.REVERSED) {
            if (this.playMode == Animation.PlayMode.LOOP_REVERSED) {
                this.playMode = Animation.PlayMode.REVERSED;
            } else {
                this.playMode = Animation.PlayMode.LOOP;
            }
        }
        Sprite frame = getKeyFrame(stateTime);
        this.playMode = oldPlayMode;
        return frame;
    }

    public Sprite getKeyFrame(float stateTime) {
        int frameNumber = getKeyFrameIndex(stateTime);
        return this.keyFrames[frameNumber];
    }

    public int getKeyFrameIndex(float stateTime) {
        if (this.keyFrames.length == 1) {
            return 0;
        }
        int frameNumber = (int) (stateTime / this.frameDuration);
        switch (this.playMode) {
            case NORMAL:
                frameNumber = Math.min(this.keyFrames.length - 1, frameNumber);
                break;
            case LOOP:
                frameNumber %= this.keyFrames.length;
                break;
            case LOOP_PINGPONG:
                frameNumber %= (this.keyFrames.length * 2) - 2;
                if (frameNumber >= this.keyFrames.length) {
                    frameNumber = (this.keyFrames.length - 2) - (frameNumber - this.keyFrames.length);
                }
                break;
            case LOOP_RANDOM:
                int lastFrameNumber = (int) (this.lastStateTime / this.frameDuration);
                if (lastFrameNumber != frameNumber) {
                    frameNumber = MathUtils.random(this.keyFrames.length - 1);
                } else {
                    frameNumber = this.lastFrameNumber;
                }
                break;
            case REVERSED:
                frameNumber = Math.max((this.keyFrames.length - frameNumber) - 1, 0);
                break;
            case LOOP_REVERSED:
                frameNumber = (this.keyFrames.length - (frameNumber % this.keyFrames.length)) - 1;
                break;
        }
        this.lastFrameNumber = frameNumber;
        this.lastStateTime = stateTime;
        return frameNumber;
    }

    public Sprite[] getKeyFrames() {
        return this.keyFrames;
    }

    public Animation.PlayMode getPlayMode() {
        return this.playMode;
    }

    public void setPlayMode(Animation.PlayMode playMode) {
        this.playMode = playMode;
    }

    public boolean isAnimationFinished(float stateTime) {
        int frameNumber = (int) (stateTime / this.frameDuration);
        return this.keyFrames.length + (-1) < frameNumber;
    }

    public void setFrameDuration(float frameDuration) {
        this.frameDuration = frameDuration;
        this.animationDuration = this.keyFrames.length * frameDuration;
    }

    public float getFrameDuration() {
        return this.frameDuration;
    }

    public float getAnimationDuration() {
        return this.animationDuration;
    }
}
