package mobi.sr.game.car.physics.part.engine;

import com.badlogic.gdx.math.Interpolation;
import mobi.sr.game.car.physics.part.IEngine;

/* JADX INFO: loaded from: classes3.dex */
public class ManualDriveState implements IEngineState {
    private final IEngine engine;
    private final TransmissionBlock transmission;
    private boolean afterClutch = false;
    private float lastEngineRpm = 0.0f;

    public ManualDriveState(IEngine engine) {
        this.engine = engine;
        this.transmission = engine.getTransmissionBlock();
    }

    @Override // mobi.sr.game.car.physics.part.engine.IEngineState
    public void update(float delta) {
        if (this.engine.isAccelerate() && !this.engine.isShifting()) {
            float gearLenght = this.transmission.getGearLength();
            float torque = this.engine.getLastTorque();
            float frontTorque = torque * gearLenght * this.engine.getFrontTraction();
            float rearTorque = torque * gearLenght * this.engine.getRearTraction();
            if (!this.transmission.isNeutral() && !this.transmission.isClutch()) {
                this.engine.getParent().getFrontWheel().applyTorque(-frontTorque);
                this.engine.getParent().getRearWheel().applyTorque(-rearTorque);
            }
        }
        updateRpms(delta);
    }

    private void updateRpms(float delta) {
        if (!this.engine.isNeutral()) {
            if (this.engine.isClutch()) {
                this.afterClutch = true;
                return;
            }
            float engineRpm = this.engine.getEngineBlock().getRpm();
            float gearLenght = this.transmission.getGearLength();
            float frontWheelRpm = Math.abs(this.engine.getParent().getFrontWheel().getAngularVelocity() * gearLenght) * 9.54f;
            float rearWheelRpm = Math.abs(this.engine.getParent().getRearWheel().getAngularVelocity() * gearLenght) * 9.54f;
            float wheelRpm = Math.max(frontWheelRpm, rearWheelRpm);
            boolean isAccelerate = this.engine.isAccelerate() && !this.engine.isShifting();
            if (this.engine.getParent().isBurnOut() && engineRpm >= 2000.0f) {
                float omega = engineRpm / (9.54f * gearLenght);
                if (this.engine.getParent().getFrontWheel().isBurnOut()) {
                    this.engine.getParent().getFrontWheel().applyAngularVelocity(-omega);
                }
                if (this.engine.getParent().getRearWheel().isBurnOut()) {
                    this.engine.getParent().getRearWheel().applyAngularVelocity(-omega);
                    return;
                }
                return;
            }
            if (!isAccelerate) {
                if (this.afterClutch) {
                    this.engine.getEngineBlock().setRpm(wheelRpm);
                    this.afterClutch = false;
                }
                if (wheelRpm > engineRpm) {
                    float omega2 = engineRpm / (9.54f * gearLenght);
                    if (frontWheelRpm > engineRpm && this.engine.getFrontTraction() != 0.0f) {
                        this.engine.getParent().getFrontWheel().applyAngularVelocity(-omega2);
                    }
                    if (rearWheelRpm > engineRpm && this.engine.getRearTraction() != 0.0f) {
                        this.engine.getParent().getRearWheel().applyAngularVelocity(-omega2);
                        return;
                    }
                    return;
                }
                this.engine.getEngineBlock().setRpm(wheelRpm);
                return;
            }
            if (wheelRpm < engineRpm) {
                if (this.engine.getTransmissionBlock().isHalfClutch()) {
                    this.lastEngineRpm = Math.min(engineRpm, this.engine.getEngineBlock().getCutOffDownRpm() - 300.0f);
                    this.engine.getEngineBlock().setRpm(Interpolation.exp5In.apply(this.lastEngineRpm, wheelRpm, this.engine.getTransmissionBlock().getClutchTimer()));
                    return;
                } else {
                    this.engine.getEngineBlock().setRpm(wheelRpm);
                    return;
                }
            }
            float omega3 = engineRpm / (9.54f * gearLenght);
            if (frontWheelRpm > engineRpm && this.engine.getFrontTraction() != 0.0f) {
                this.engine.getParent().getFrontWheel().applyAngularVelocity(-omega3);
            }
            if (rearWheelRpm > engineRpm && this.engine.getRearTraction() != 0.0f) {
                this.engine.getParent().getRearWheel().applyAngularVelocity(-omega3);
            }
        }
    }

    @Override // mobi.sr.game.car.physics.part.engine.IEngineState
    public boolean isStarted() {
        return true;
    }

    @Override // mobi.sr.game.car.physics.part.engine.IEngineState
    public void setAccelerationForce(float acceleration) {
    }
}
