package mobi.sr.game.audio.sound;

import com.badlogic.gdx.audio.Sound;

/* JADX INFO: loaded from: classes3.dex */
public class SRSoundMock extends SRSound {
    private static final SoundMock SOUND_MOCK = new SoundMock();

    public SRSoundMock(String name) {
        super(SOUND_MOCK, name);
    }

    private static final class SoundMock implements Sound {
        private SoundMock() {
        }

        @Override // com.badlogic.gdx.audio.Sound
        public long play() {
            return 0L;
        }

        @Override // com.badlogic.gdx.audio.Sound
        public long play(float volume) {
            return 0L;
        }

        @Override // com.badlogic.gdx.audio.Sound
        public long play(float volume, float pitch, float pan) {
            return 0L;
        }

        @Override // com.badlogic.gdx.audio.Sound
        public long loop() {
            return 0L;
        }

        @Override // com.badlogic.gdx.audio.Sound
        public long loop(float volume) {
            return 0L;
        }

        @Override // com.badlogic.gdx.audio.Sound
        public long loop(float volume, float pitch, float pan) {
            return 0L;
        }

        @Override // com.badlogic.gdx.audio.Sound
        public void stop() {
        }

        @Override // com.badlogic.gdx.audio.Sound
        public void pause() {
        }

        @Override // com.badlogic.gdx.audio.Sound
        public void resume() {
        }

        @Override // com.badlogic.gdx.audio.Sound, com.badlogic.gdx.utils.Disposable
        public void dispose() {
        }

        @Override // com.badlogic.gdx.audio.Sound
        public void stop(long soundId) {
        }

        @Override // com.badlogic.gdx.audio.Sound
        public void pause(long soundId) {
        }

        @Override // com.badlogic.gdx.audio.Sound
        public void resume(long soundId) {
        }

        @Override // com.badlogic.gdx.audio.Sound
        public void setLooping(long soundId, boolean looping) {
        }

        @Override // com.badlogic.gdx.audio.Sound
        public void setPitch(long soundId, float pitch) {
        }

        @Override // com.badlogic.gdx.audio.Sound
        public void setVolume(long soundId, float volume) {
        }

        @Override // com.badlogic.gdx.audio.Sound
        public void setPan(long soundId, float pan, float volume) {
        }
    }
}
