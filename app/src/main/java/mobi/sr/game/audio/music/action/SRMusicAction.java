package mobi.sr.game.audio.music.action;

import com.badlogic.gdx.utils.Pool;
import mobi.sr.game.audio.music.SRMusic;

/* JADX INFO: loaded from: classes3.dex */
public abstract class SRMusicAction implements Pool.Poolable {
    private SRMusic music;
    private Pool pool;

    public abstract boolean act(float f);

    public void restart() {
    }

    public void setMusic(SRMusic music) {
        this.music = music;
        if (music == null && this.pool != null) {
            this.pool.free(this);
            this.pool = null;
        }
    }

    public SRMusic getMusic() {
        return this.music;
    }

    public Pool getPool() {
        return this.pool;
    }

    public void setPool(Pool pool) {
        this.pool = pool;
    }

    @Override // com.badlogic.gdx.utils.Pool.Poolable
    public void reset() {
        this.music = null;
        this.pool = null;
        restart();
    }
}
