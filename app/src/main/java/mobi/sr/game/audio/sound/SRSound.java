package mobi.sr.game.audio.sound;

import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.utils.LongMap;
import com.badlogic.gdx.utils.Pool;
import mobi.sr.game.SRGame;

/* JADX INFO: loaded from: classes3.dex */
public class SRSound implements Sound {
    private final LongMap<SRSoundVolume> looping;
    private final String name;
    private final Sound sound;
    private static final String TAG = SRSound.class.getSimpleName();
    private static final Pool<SRSoundVolume> POOL = new Pool<SRSoundVolume>() { // from class: mobi.sr.game.audio.sound.SRSound.1
        /* JADX INFO: Access modifiers changed from: protected */
        @Override // com.badlogic.gdx.utils.Pool
        public SRSoundVolume newObject() {
            return new SRSoundVolume();
        }
    };

    public SRSound(Sound sound, String name) {
        if (sound == null) {
            throw new IllegalArgumentException("sound cannot be null");
        }
        this.sound = sound;
        this.name = name;
        this.looping = new LongMap<>();
    }

    @Override // com.badlogic.gdx.audio.Sound
    public long play() {
        debug("play");
        if (!SRGame.getInstance().isEnableSound()) {
            return -1L;
        }
        float gameVolume = SRGame.getInstance().getSoundVolume();
        return this.sound.play(gameVolume);
    }

    @Override // com.badlogic.gdx.audio.Sound
    public long play(float volume) {
        debug("play");
        if (!SRGame.getInstance().isEnableSound()) {
            return -1L;
        }
        float gameVolume = SRGame.getInstance().getSoundVolume();
        return this.sound.play(gameVolume * volume);
    }

    @Override // com.badlogic.gdx.audio.Sound
    public long play(float volume, float pitch, float pan) {
        debug("play");
        if (!SRGame.getInstance().isEnableSound()) {
            return -1L;
        }
        float gameVolume = SRGame.getInstance().getSoundVolume();
        return this.sound.play(gameVolume * volume, pitch, pan);
    }

    @Override // com.badlogic.gdx.audio.Sound
    public long loop() {
        debug("loop");
        if (!SRGame.getInstance().isEnableSound()) {
            return -1L;
        }
        float gameVolume = SRGame.getInstance().getSoundVolume();
        long id = this.sound.loop(gameVolume);
        if (id != -1) {
            SRSoundVolume params = POOL.obtain();
            params.id = id;
            params.volume = 1.0f;
            this.looping.put(id, params);
            return id;
        }
        return id;
    }

    @Override // com.badlogic.gdx.audio.Sound
    public long loop(float volume) {
        debug("loop");
        if (!SRGame.getInstance().isEnableSound()) {
            return -1L;
        }
        float gameVolume = SRGame.getInstance().getSoundVolume();
        long id = this.sound.loop(gameVolume * volume);
        if (id != -1) {
            SRSoundVolume params = POOL.obtain();
            params.id = id;
            params.volume = volume;
            this.looping.put(id, params);
            return id;
        }
        return id;
    }

    @Override // com.badlogic.gdx.audio.Sound
    public long loop(float volume, float pitch, float pan) {
        debug("loop");
        if (!SRGame.getInstance().isEnableSound()) {
            return -1L;
        }
        float gameVolume = SRGame.getInstance().getSoundVolume();
        long id = this.sound.loop(gameVolume * volume, pitch, pan);
        if (id != -1) {
            SRSoundVolume params = POOL.obtain();
            params.id = id;
            params.volume = volume;
            this.looping.put(id, params);
            return id;
        }
        return id;
    }

    @Override // com.badlogic.gdx.audio.Sound
    public void stop() {
        debug("stop");
        this.sound.stop();
        LongMap.Values<SRSoundVolume> values = this.looping.values();
        while (values.hasNext) {
            SRSoundVolume params = values.next();
            POOL.free(params);
        }
        this.looping.clear();
    }

    @Override // com.badlogic.gdx.audio.Sound
    public void pause() {
        debug("pause");
        this.sound.pause();
    }

    @Override // com.badlogic.gdx.audio.Sound
    public void resume() {
        debug("resume");
        this.sound.resume();
    }

    @Override // com.badlogic.gdx.audio.Sound, com.badlogic.gdx.utils.Disposable
    public void dispose() {
        debug("dispose");
        this.sound.stop();
        this.sound.dispose();
    }

    @Override // com.badlogic.gdx.audio.Sound
    public void stop(long soundId) {
        debug("stop");
        this.sound.stop(soundId);
        SRSoundVolume params = this.looping.remove(soundId);
        if (params != null) {
            POOL.free(params);
        }
    }

    @Override // com.badlogic.gdx.audio.Sound
    public void pause(long soundId) {
        debug("pause");
        this.sound.pause(soundId);
    }

    @Override // com.badlogic.gdx.audio.Sound
    public void resume(long soundId) {
        debug("resume");
        this.sound.resume(soundId);
    }

    private void debug(String action) {
    }

    public String getName() {
        return this.name;
    }

    @Override // com.badlogic.gdx.audio.Sound
    public void setLooping(long soundId, boolean looping) {
        try {
            this.sound.setLooping(soundId, looping);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override // com.badlogic.gdx.audio.Sound
    public void setPitch(long soundId, float pitch) {
        try {
            this.sound.setPitch(soundId, pitch);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override // com.badlogic.gdx.audio.Sound
    public void setVolume(long soundId, float volume) {
        float gameVolume = SRGame.getInstance().getSoundVolume();
        SRSoundVolume params = this.looping.get(soundId);
        if (params != null) {
            params.volume = volume;
        }
        try {
            this.sound.setVolume(soundId, gameVolume * volume);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override // com.badlogic.gdx.audio.Sound
    public void setPan(long soundId, float pan, float volume) {
        float gameVolume = SRGame.getInstance().getSoundVolume();
        SRSoundVolume params = this.looping.get(soundId);
        if (params != null) {
            params.volume = volume;
        }
        try {
            this.sound.setPan(soundId, pan, gameVolume * volume);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void updateVolume() {
        float gameValue = SRGame.getInstance().getSoundVolume();
        LongMap.Values<SRSoundVolume> values = this.looping.values();
        while (values.hasNext) {
            SRSoundVolume params = values.next();
            setVolume(params.id, params.volume * gameValue);
        }
    }

    private static class SRSoundVolume {
        public long id;
        public float volume;

        private SRSoundVolume() {
        }
    }
}
