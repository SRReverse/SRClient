package mobi.sr.game.car.sounds;

import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Disposable;
import mobi.sr.game.SRConfig;
import mobi.sr.game.SRGame;
import mobi.sr.game.audio.sound.SRSound;

/* JADX INFO: loaded from: classes3.dex */
public class SoundTires implements Disposable {
    private SRSound soundTires;
    private long tiresId = -1;
    private boolean playing = false;
    private float _volTires = 0.0f;
    private float soundDelta = 0.0f;

    public void initialize() {
        this.soundTires = SRGame.getInstance().getSound("sounds/car/tires" + (SRConfig.IOS ? ".wav" : ".ogg"));
    }

    public void update(int tiresCounter, float delta, float volumeMod, boolean isBurnout, boolean slowMotion) {
        if (tiresCounter > 0 && !isBurnout) {
            this.soundDelta += 2.0f * delta;
        } else {
            this.soundDelta -= 4.0f * delta;
        }
        this.soundDelta = MathUtils.clamp(this.soundDelta, 0.0f, 1.0f);
        this._volTires = Interpolation.pow2In.apply(0.0f, 0.6f, this.soundDelta);
        if (slowMotion) {
            this._volTires = 0.0f;
        }
        this.soundTires.setVolume(this.tiresId, this._volTires * volumeMod);
    }

    public void play() {
        if (!this.playing) {
            this.playing = true;
            if (this.soundTires != null) {
                this.tiresId = this.soundTires.loop(0.0f);
            }
        }
    }

    public void stop() {
        this.playing = false;
        if (this.soundTires != null) {
            this.soundTires.stop();
        }
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        stop();
    }
}
