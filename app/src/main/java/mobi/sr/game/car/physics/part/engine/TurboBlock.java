package mobi.sr.game.car.physics.part.engine;

import com.badlogic.gdx.math.Interpolation;
import mobi.sr.game.car.physics.part.IEngine;

/* JADX INFO: loaded from: classes3.dex */
public class TurboBlock {
    private final IEngine parent;
    private boolean isActive = false;
    private float psi = 0.0f;
    private float maxPsi = 0.0f;
    private float startRpm = 0.0f;
    private float antilagPsi = 0.0f;
    private float boost1 = 0.0f;
    private float boost2 = 0.0f;
    private float _maxPsi = 0.0f;
    private float time = 0.0f;
    private float antilagTimer = 0.0f;
    private float ANTILAG_TIME = 1.0f;
    private float accelerateAntilagTimer = 0.0f;
    private float ACCELERATE_ANTILAG_TIME = 0.4f;
    private boolean antilag = false;

    public TurboBlock(IEngine parent) {
        this.parent = parent;
    }

    public void update(float delta, float rpm, boolean isAccelerate) {
        if (this.isActive) {
            if (rpm < this.startRpm) {
                this._maxPsi = Interpolation.linear.apply(0.0f, this.boost1, rpm / this.startRpm);
            } else {
                this._maxPsi = this.boost2;
            }
            if (isAccelerate) {
                if (this.accelerateAntilagTimer < this.ACCELERATE_ANTILAG_TIME) {
                    this.accelerateAntilagTimer += delta;
                    this.parent.antilagEvent();
                    return;
                } else {
                    if (delta >= 1.0f) {
                        this.psi = this._maxPsi;
                    } else {
                        this.psi += (this._maxPsi - this.psi) * delta;
                    }
                    this.antilagTimer = 0.0f;
                    return;
                }
            }
            if (this.antilag && this.psi >= this.antilagPsi && this.antilagTimer < this.ANTILAG_TIME) {
                this.antilagTimer += delta;
                this.parent.antilagEvent();
                this.psi -= delta;
                this.accelerateAntilagTimer = 0.0f;
                return;
            }
            this.psi -= (this.psi * delta) * 2.0f;
            if (this.psi <= 0.0f) {
                this.psi = 0.0f;
            }
            this.accelerateAntilagTimer = this.ACCELERATE_ANTILAG_TIME;
        }
    }

    public boolean isActive() {
        return this.isActive;
    }

    public void setActive(boolean active) {
        this.isActive = active;
    }

    public float getPsi() {
        return this.psi;
    }

    public float getMaxPsi() {
        return this.maxPsi;
    }

    public void setMaxPsi(float maxPsi) {
        this.maxPsi = maxPsi;
        this.boost1 = 0.3f * maxPsi;
        this.boost2 = maxPsi;
        this.antilagPsi = 0.65f * maxPsi;
    }

    public void setStartRpm(float startRpm) {
        this.startRpm = startRpm;
    }

    public void setAntilag(boolean antilag) {
        this.antilag = antilag;
    }
}
