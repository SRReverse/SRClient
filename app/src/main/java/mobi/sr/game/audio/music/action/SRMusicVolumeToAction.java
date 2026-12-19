package mobi.sr.game.audio.music.action;

/* JADX INFO: loaded from: classes3.dex */
public class SRMusicVolumeToAction extends SRMusicTemporalAction {
    private float endVolume;
    private float startVolume;

    @Override // mobi.sr.game.audio.music.action.SRMusicTemporalAction
    protected void update(float percent) {
        getMusic().setVolume(this.startVolume + ((this.endVolume - this.startVolume) * percent));
    }

    @Override // mobi.sr.game.audio.music.action.SRMusicTemporalAction
    protected void begin() {
        super.begin();
        this.startVolume = getMusic().getVolume();
    }

    @Override // mobi.sr.game.audio.music.action.SRMusicTemporalAction, mobi.sr.game.audio.music.action.SRMusicAction, com.badlogic.gdx.utils.Pool.Poolable
    public void reset() {
        super.reset();
        this.endVolume = 0.0f;
    }

    public float getVolume() {
        return this.endVolume;
    }

    public void setVolume(float volume) {
        this.endVolume = volume;
    }
}
