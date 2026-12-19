package mobi.sr.game.audio.music.action;

/* JADX INFO: loaded from: classes3.dex */
public class SRMusicSetVolumeAction extends SRMusicRunAction {
    private float volume;

    @Override // mobi.sr.game.audio.music.action.SRMusicRunAction
    public void run() {
        if (getMusic() != null) {
            getMusic().setVolume(this.volume);
        }
    }

    public float getVolume() {
        return this.volume;
    }

    public void setVolume(float volume) {
        this.volume = volume;
    }

    @Override // mobi.sr.game.audio.music.action.SRMusicRunAction, mobi.sr.game.audio.music.action.SRMusicAction, com.badlogic.gdx.utils.Pool.Poolable
    public void reset() {
        super.reset();
        this.volume = 0.0f;
    }
}
