package mobi.sr.game.audio.music;

import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.utils.Array;
import mobi.sr.game.SRGame;
import mobi.sr.game.audio.music.action.SRMusicAction;

/* JADX INFO: loaded from: classes3.dex */
public class SRMusic implements Music {
    private Array<SRMusicAction> actions;
    private final Music music;
    private final String name;
    private float volume;
    private static final String TAG = SRMusic.class.getSimpleName();

    public SRMusic(Music music, String name) {
        if (music == null) {
            throw new IllegalArgumentException("music cannot be null");
        }
        this.music = music;
        this.name = name;
        this.volume = 1.0f;
        this.actions = new Array<>();
    }

    public void act(float delta) {
        Array<SRMusicAction> actions = this.actions;
        if (actions.size > 0) {
            int i = 0;
            while (i < actions.size) {
                SRMusicAction action = actions.get(i);
                if (action.act(delta) && i < actions.size) {
                    SRMusicAction current = actions.get(i);
                    int actionIndex = current == action ? i : actions.indexOf(action, true);
                    if (actionIndex != -1) {
                        actions.removeIndex(actionIndex);
                        action.setMusic(null);
                        i--;
                    }
                }
                i++;
            }
        }
    }

    public void addAction(SRMusicAction action) {
        action.setMusic(this);
        this.actions.add(action);
    }

    public void removeAction(SRMusicAction action) {
        if (this.actions.removeValue(action, true)) {
            action.setMusic(null);
        }
    }

    public Array<SRMusicAction> getActions() {
        return this.actions;
    }

    public boolean hasActions() {
        return this.actions.size > 0;
    }

    public void clearActions() {
        for (int i = this.actions.size - 1; i >= 0; i--) {
            this.actions.get(i).setMusic(null);
        }
        this.actions.clear();
    }

    public Music getMusic() {
        return this.music;
    }

    @Override // com.badlogic.gdx.audio.Music
    public void play() {
        debug("play");
        if (SRGame.getInstance().isEnableMusic()) {
            float gameVolume = SRGame.getInstance().getMusicVolume();
            this.music.setVolume(gameVolume);
            this.music.play();
        }
    }

    @Override // com.badlogic.gdx.audio.Music
    public void pause() {
        debug("pause");
        this.music.pause();
    }

    @Override // com.badlogic.gdx.audio.Music
    public void stop() {
        debug("stop");
        this.music.stop();
    }

    private void debug(String action) {
    }

    private void debug(String action, float value) {
    }

    public String getName() {
        return this.name;
    }

    @Override // com.badlogic.gdx.audio.Music
    public boolean isPlaying() {
        return this.music.isPlaying();
    }

    @Override // com.badlogic.gdx.audio.Music
    public void setLooping(boolean isLooping) {
        this.music.setLooping(isLooping);
    }

    @Override // com.badlogic.gdx.audio.Music
    public boolean isLooping() {
        return this.music.isLooping();
    }

    @Override // com.badlogic.gdx.audio.Music
    public void setVolume(float volume) {
        float gameVolume = SRGame.getInstance().getMusicVolume();
        this.volume = volume;
        this.music.setVolume(gameVolume * volume);
    }

    @Override // com.badlogic.gdx.audio.Music
    public float getVolume() {
        return this.volume;
    }

    @Override // com.badlogic.gdx.audio.Music
    public void setPan(float pan, float volume) {
        float gameVolume = SRGame.getInstance().getMusicVolume();
        this.volume = volume;
        this.music.setPan(pan, gameVolume * volume);
    }

    @Override // com.badlogic.gdx.audio.Music
    public void setPosition(float position) {
        this.music.setPosition(position);
    }

    @Override // com.badlogic.gdx.audio.Music
    public float getPosition() {
        return this.music.getPosition();
    }

    @Override // com.badlogic.gdx.audio.Music, com.badlogic.gdx.utils.Disposable
    public void dispose() {
        this.music.dispose();
        clearActions();
    }

    @Override // com.badlogic.gdx.audio.Music
    public void setOnCompletionListener(Music.OnCompletionListener listener) {
        this.music.setOnCompletionListener(listener);
    }

    public void updateVolume() {
        float gameVolume = SRGame.getInstance().getMusicVolume();
        this.music.setVolume(this.volume * gameVolume);
    }
}
