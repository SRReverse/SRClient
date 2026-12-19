package mobi.sr.game.car.sounds;

import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Disposable;
import mobi.sr.game.SRConfig;
import mobi.sr.game.SRGame;
import mobi.sr.game.audio.sound.SRSound;

/* JADX INFO: loaded from: classes3.dex */
public class SoundTurbo implements Disposable {
    private SRSound soundTurbo;
    private long turboId = -1;
    private boolean playing = false;
    private float _volTurbo = 0.0f;
    private float _pitchTurbo = 0.0f;

    public void initialize() {
        this.soundTurbo = SRGame.getInstance().getSound("sounds/car/turbo" + (SRConfig.IOS ? ".wav" : ".ogg"));
    }

    public void update(float alpha, float psiAlpha, float volumeMod, boolean accelerate, boolean slowMotion) {
        this._pitchTurbo = MathUtils.lerp(0.5f, 1.0f, alpha);
        this._volTurbo = Interpolation.linear.apply(1.0f, 0.0f, alpha) * volumeMod;
        if (slowMotion) {
            this._volTurbo = 0.0f;
        }
        if (psiAlpha > 0.0f && accelerate) {
            this.soundTurbo.setVolume(this.turboId, this._volTurbo * psiAlpha);
            this.soundTurbo.setPitch(this.turboId, this._pitchTurbo);
        } else {
            this.soundTurbo.setVolume(this.turboId, 0.0f);
        }
    }

    public void play() {
        if (!this.playing) {
            this.playing = true;
            if (this.soundTurbo != null) {
                this.turboId = this.soundTurbo.loop(0.0f);
            }
        }
    }

    public void stop() {
        this.playing = false;
        if (this.soundTurbo != null) {
            this.soundTurbo.stop();
        }
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        stop();
    }
}
