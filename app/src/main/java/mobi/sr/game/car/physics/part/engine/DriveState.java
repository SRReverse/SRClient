package mobi.sr.game.car.physics.part.engine;

import com.badlogic.gdx.math.MathUtils;
import mobi.sr.game.car.physics.ICar;
import mobi.sr.game.car.physics.part.IEngine;

/* JADX INFO: loaded from: classes3.dex */
public class DriveState implements IEngineState {
    float _engineRpm;
    float _frontTorque;
    float _frontWheelRpm;
    float _gearLength;
    boolean _isAccelerate;
    float _omega;
    final ICar _parent;
    float _rearTorque;
    float _rearWheelRpm;
    float _torque;
    float _wheelRpm;
    private final IEngine engine;
    private final TransmissionBlock transmission;

    public DriveState(IEngine engine) {
        this.engine = engine;
        this._parent = engine.getParent();
        this.transmission = engine.getTransmissionBlock();
    }

    @Override // mobi.sr.game.car.physics.part.engine.IEngineState
    public void update(float delta) {
        if (this.engine.isAccelerate() && !this.engine.isShifting()) {
            this._gearLength = this.transmission.getGearLength();
            this._torque = this.engine.getLastTorque();
            this._frontTorque = this._torque * this._gearLength * this.engine.getFrontTraction();
            this._rearTorque = this._torque * this._gearLength * this.engine.getRearTraction();
            this._parent.getFrontWheel().applyTorque(-this._frontTorque);
            this._parent.getRearWheel().applyTorque(-this._rearTorque);
        }
        updateRpms(delta);
        updateGear();
    }

    private void updateRpms(float delta) {
        if (!this.engine.isClutch() && !this.engine.isNeutral()) {
            this._engineRpm = this.engine.getEngineBlock().getRpm();
            this._gearLength = this.transmission.getGearLength();
            this._frontWheelRpm = Math.abs(this._parent.getFrontWheel().getAngularVelocity() * this._gearLength) * 9.54f;
            this._rearWheelRpm = Math.abs(this._parent.getRearWheel().getAngularVelocity() * this._gearLength) * 9.54f;
            this._wheelRpm = Math.max(this._frontWheelRpm, this._rearWheelRpm);
            this._isAccelerate = this.engine.isAccelerate() && !this.engine.isShifting();
            if (this._parent.isBurnOut() && this._engineRpm >= 2000.0f) {
                this._omega = this._engineRpm / (this._gearLength * 9.54f);
                if (this.engine.getParent().getFrontWheel().isBurnOut()) {
                    this.engine.getParent().getFrontWheel().applyAngularVelocity(-this._omega);
                }
                if (this.engine.getParent().getRearWheel().isBurnOut()) {
                    this.engine.getParent().getRearWheel().applyAngularVelocity(-this._omega);
                    return;
                }
                return;
            }
            if (!this._isAccelerate) {
                if (this._wheelRpm > this._engineRpm) {
                    this._omega = this._engineRpm / (this._gearLength * 9.54f);
                    if (this._frontWheelRpm > this._engineRpm && this.engine.getFrontTraction() != 0.0f) {
                        this._parent.getFrontWheel().applyAngularVelocity(-this._omega);
                    }
                    if (this._rearWheelRpm > this._engineRpm && this.engine.getRearTraction() != 0.0f) {
                        this._parent.getRearWheel().applyAngularVelocity(-this._omega);
                        return;
                    }
                    return;
                }
                this.engine.getEngineBlock().setRpm(this._wheelRpm);
                return;
            }
            if (this._wheelRpm < this._engineRpm) {
                if (this._wheelRpm < this._engineRpm * 0.5f) {
                    this.engine.getEngineBlock().setRpm(MathUtils.lerp(this._engineRpm, this._wheelRpm, delta));
                    return;
                } else {
                    this.engine.getEngineBlock().setRpm(this._wheelRpm);
                    return;
                }
            }
            this._omega = this._engineRpm / (this._gearLength * 9.54f);
            if (this._frontWheelRpm > this._engineRpm && this.engine.getFrontTraction() != 0.0f) {
                this._parent.getFrontWheel().applyAngularVelocity(-this._omega);
            }
            if (this._rearWheelRpm > this._engineRpm && this.engine.getRearTraction() != 0.0f) {
                this._parent.getRearWheel().applyAngularVelocity(-this._omega);
            }
        }
    }

    private void updateGear() {
        if (this.engine.getRpm() >= this.engine.getMaxHpRpm()) {
            float gearLenght = this.transmission.getGearLength();
            float gearSpeed = ((this.engine.getMaxHpRpm() * 0.1f) / gearLenght) * this._parent.getFrontWheel().getTotalWheelRadius() * 3.6f;
            if (this._parent.getSpeed() >= gearSpeed && this._parent.getAcceleration() <= 1.5f) {
                this.engine.shiftUp();
                return;
            }
            return;
        }
        if (this.engine.getRpm() < 1500 && this.transmission.getCurrentGear() > 1) {
            this.engine.shiftDown();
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
