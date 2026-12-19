package mobi.sr.game.car.physics.part.engine;

import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import mobi.sr.game.car.physics.part.IEngine;

/* JADX INFO: loaded from: classes3.dex */
public class TermostatBlock {
    private final IEngine engine;
    private static float MAX_TEMP = 160.0f;
    private static float OVERHEATED_TEMP = 150.0f;
    private static float AVERAGE_TEMP = 90.0f;
    private static float MIN_TEMP = 0.0f;
    private static float HEATING_RATIO = 1.6f;
    private static float COOLING_RATIO = 1.1f;
    private float temp = 0.0f;
    private boolean isStarted = false;
    private boolean isHeated = true;
    private boolean isManualMode = false;

    public TermostatBlock(IEngine engine) {
        this.engine = engine;
    }

    public void update(float delta, float rpm, float maxRpm, float psi) {
        if (this.isStarted && this.isHeated) {
            if (!this.isManualMode && this.temp < AVERAGE_TEMP) {
                this.temp += 15.0f * delta;
                return;
            }
            if (!this.isManualMode) {
                float psiFactor = psi * 0.75f;
                this.temp += Interpolation.exp10In.apply(0.0f, HEATING_RATIO + psiFactor, rpm / maxRpm) * delta;
                this.temp -= (COOLING_RATIO + (0.3f * psiFactor)) * delta;
            }
            if (this.temp > OVERHEATED_TEMP) {
                this.engine.getEngineBlock().setOverheated(true);
            } else {
                this.engine.getEngineBlock().setOverheated(false);
            }
            if (this.temp >= MAX_TEMP) {
                this.engine.getEngineBlock().setDamaged(true);
            }
            if (!this.isManualMode) {
                this.temp = MathUtils.clamp(this.temp, AVERAGE_TEMP, MAX_TEMP);
            }
        } else if (!this.isManualMode) {
            this.temp -= COOLING_RATIO * delta;
        }
        if (!(this.temp < MIN_TEMP) || this.isManualMode) {
            return;
        }
        this.temp = MIN_TEMP;
    }

    public void updateTemp(float gradus) {
        if (!this.isManualMode) {
            this.temp += gradus;
        }
    }

    public void setStarted(boolean started) {
        this.isStarted = started;
    }

    public float getTemperature() {
        return this.temp;
    }

    public TermostatBlock setTemperature(float temp) {
        this.temp = temp;
        this.isManualMode = true;
        return this;
    }

    public float getMaxTemperature() {
        return MAX_TEMP;
    }

    public void setHeated(boolean heated) {
        this.isHeated = heated;
    }
}
