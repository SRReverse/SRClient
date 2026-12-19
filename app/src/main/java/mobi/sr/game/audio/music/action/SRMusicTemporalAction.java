package mobi.sr.game.audio.music.action;

import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.utils.Pool;

/* JADX INFO: loaded from: classes3.dex */
public abstract class SRMusicTemporalAction extends SRMusicAction {
    private boolean began;
    private boolean complete;
    private float duration;
    private Interpolation interpolation;
    private boolean reverse;
    private float time;

    protected abstract void update(float f);

    public SRMusicTemporalAction() {
    }

    public SRMusicTemporalAction(float duration) {
        this.duration = duration;
    }

    public SRMusicTemporalAction(float duration, Interpolation interpolation) {
        this.duration = duration;
        this.interpolation = interpolation;
    }

    @Override // mobi.sr.game.audio.music.action.SRMusicAction
    public boolean act(float delta) {
        float percent;
        boolean z = true;
        if (!this.complete) {
            Pool pool = getPool();
            setPool(null);
            try {
                if (!this.began) {
                    begin();
                    this.began = true;
                }
                this.time += delta;
                this.complete = this.time >= this.duration;
                if (this.complete) {
                    percent = 1.0f;
                } else {
                    percent = this.time / this.duration;
                    if (this.interpolation != null) {
                        percent = this.interpolation.apply(percent);
                    }
                }
                if (this.reverse) {
                    percent = 1.0f - percent;
                }
                update(percent);
                if (this.complete) {
                    end();
                }
                z = this.complete;
            } finally {
                setPool(pool);
            }
        }
        return z;
    }

    protected void begin() {
    }

    protected void end() {
    }

    public void finish() {
        this.time = this.duration;
    }

    @Override // mobi.sr.game.audio.music.action.SRMusicAction
    public void restart() {
        this.time = 0.0f;
        this.began = false;
        this.complete = false;
    }

    @Override // mobi.sr.game.audio.music.action.SRMusicAction, com.badlogic.gdx.utils.Pool.Poolable
    public void reset() {
        super.reset();
        this.reverse = false;
        this.interpolation = null;
        this.time = 0.0f;
        this.duration = 0.0f;
        this.began = false;
        this.complete = false;
    }

    public float getTime() {
        return this.time;
    }

    public void setTime(float time) {
        this.time = time;
    }

    public float getDuration() {
        return this.duration;
    }

    public void setDuration(float duration) {
        this.duration = duration;
    }

    public Interpolation getInterpolation() {
        return this.interpolation;
    }

    public void setInterpolation(Interpolation interpolation) {
        this.interpolation = interpolation;
    }

    public boolean isReverse() {
        return this.reverse;
    }

    public void setReverse(boolean reverse) {
        this.reverse = reverse;
    }
}
