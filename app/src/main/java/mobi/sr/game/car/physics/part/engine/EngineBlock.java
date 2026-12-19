package mobi.sr.game.car.physics.part.engine;

import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Array;
import java.util.List;
import mobi.sr.game.car.physics.part.IEngine;
import mobi.sr.logic.car.base.BaseEngine;

/* JADX INFO: loaded from: classes3.dex */
public class EngineBlock {
    private static final float CUT_OFF_TIME = 0.1f;
    private float additionRpm;
    private float cutOffDownRpm;
    private float cutOffRpm;
    private float hhRpm;
    private final IEngine parent;
    private float torqueBonus = 0.0f;
    private float volume = 0.0f;
    private int ignitionTiming = 0;
    private int activePhase = 0;
    private float rpm = 0.0f;
    private float cutOffTimer = 1000.0f;
    private boolean isDamaged = false;
    private boolean isOverheated = false;
    private float torque1 = 0.0f;
    private float torque2 = 0.0f;
    private float rpmDelta = 0.0f;
    private BaseEngine.DynoPoint startPoint = null;
    private BaseEngine.DynoPoint endPoint = null;
    private float lastTorque = 0.0f;
    private int lastRpm = 0;
    private float lastTurboPsi = 0.0f;
    private int _torqueListSize = 0;
    private Array<BaseEngine.DynoPoint> torqueLine = new Array<>();

    public EngineBlock(IEngine parent) {
        this.parent = parent;
    }

    public static EngineBlockBuilder newBuilder(IEngine parent) {
        return new EngineBlockBuilder(parent);
    }

    public void updateParams() {
        this._torqueListSize = this.torqueLine.size;
        this.rpmDelta = this.cutOffRpm / (this._torqueListSize - 1);
        if (this.ignitionTiming > 0) {
            for (int i = 0; i < this._torqueListSize; i++) {
                if (i == this.ignitionTiming - 1 || i == this.ignitionTiming) {
                    this.torqueLine.get(i).torque *= 1.2f;
                } else if (i == this.ignitionTiming - 2 || i == this.ignitionTiming + 1) {
                    this.torqueLine.get(i).torque *= 1.1f;
                } else {
                    this.torqueLine.get(i).torque *= 0.85f;
                }
            }
        }
        this.activePhase = MathUtils.clamp(this.activePhase, 0, 3);
        if (this.activePhase > 0) {
            int point4 = this.activePhase * 4;
            int point3 = point4 - 1;
            int point2 = point4 - 2;
            int point1 = point4 - 3;
            for (int i2 = 0; i2 < this._torqueListSize; i2++) {
                if (i2 == point1 || i2 == point4) {
                    this.torqueLine.get(i2).torque *= 1.1f;
                } else if (i2 == point2 || i2 == point3) {
                    this.torqueLine.get(i2).torque *= 1.25f;
                } else {
                    BaseEngine.DynoPoint dynoPoint = this.torqueLine.get(i2);
                    dynoPoint.torque = (float) (((double) dynoPoint.torque) * 0.9d);
                }
            }
        }
    }

    public void update(float delta, boolean accelerate, float riseSpeed, float downSpeed) {
        if (this.rpm >= this.cutOffRpm) {
            this.cutOffTimer = 0.0f;
        }
        if (accelerate) {
            this.rpm += riseSpeed * delta;
            if (this.rpm > this.cutOffRpm) {
                this.rpm = this.cutOffRpm;
            }
        } else {
            this.rpm -= downSpeed * delta;
            if (this.rpm <= this.hhRpm) {
                this.rpm = this.hhRpm;
            }
        }
        if (isCutOff()) {
            this.rpm = this.cutOffDownRpm;
            this.cutOffTimer += delta;
            this.parent.cutOffEvent();
        }
    }

    public boolean isCutOff() {
        return this.cutOffTimer <= 0.1f;
    }

    public boolean isDamaged() {
        return this.isDamaged;
    }

    public void setDamaged(boolean damaged) {
        this.isDamaged = damaged;
        this.parent.brokenEvent();
    }

    public boolean isOverheated() {
        return this.isOverheated;
    }

    public void setOverheated(boolean overheated) {
        this.isOverheated = overheated;
    }

    public float getRpm() {
        return this.rpm;
    }

    public void setRpm(float rpm) {
        this.rpm = MathUtils.clamp(rpm, this.hhRpm, this.cutOffRpm);
    }

    public float getHhRpm() {
        return this.hhRpm;
    }

    public float getCutOffRpm() {
        return this.cutOffRpm;
    }

    public float getAdditionRpm() {
        return this.additionRpm;
    }

    public float getCutOffDownRpm() {
        return this.cutOffDownRpm;
    }

    public float getTorque(float rpm) {
        this.startPoint = null;
        this.endPoint = null;
        for (int i = 0; i < this._torqueListSize; i++) {
            BaseEngine.DynoPoint point = this.torqueLine.get(i);
            if (rpm == point.rpm * this.rpmDelta) {
                return point.torque;
            }
            if (!(rpm > point.rpm * this.rpmDelta)) {
                if (rpm < point.rpm * this.rpmDelta) {
                    this.endPoint = point;
                    break;
                }
            } else {
                this.startPoint = point;
            }
        }
        if (this.startPoint == null || this.endPoint == null) {
            System.err.println("RPM out of range: " + rpm);
            return 0.0f;
        }
        float progress = MathUtils.clamp((rpm - (this.startPoint.rpm * this.rpmDelta)) / ((this.endPoint.rpm * this.rpmDelta) - (this.startPoint.rpm * this.rpmDelta)), 0.0f, 1.0f);
        this.torque1 = this.startPoint.torque > 0.0f ? this.startPoint.torque + this.torqueBonus : 0.0f;
        this.torque2 = this.endPoint.torque > 0.0f ? this.endPoint.torque + this.torqueBonus : 0.0f;
        if (this.isDamaged) {
            this.torque1 *= 0.3f;
            this.torque2 *= 0.3f;
        } else if (this.isOverheated) {
            this.torque1 *= 0.8f;
            this.torque2 *= 0.8f;
        }
        if (this.parent.getTransmissionBlock().isTransmissionDamaged()) {
            this.torque1 *= 0.3f;
            this.torque2 *= 0.3f;
        }
        if (this.torque1 == 0.0f) {
            return Interpolation.pow3Out.apply(this.torque1, this.torque2, progress);
        }
        if (this.torque2 == 0.0f) {
            return Interpolation.pow3In.apply(this.torque1, this.torque2, progress);
        }
        return Interpolation.linear.apply(this.torque1, this.torque2, progress);
    }

    public float getTorque(int rpm, float turboPsi) {
        if (rpm != this.lastRpm || turboPsi != this.lastTurboPsi) {
            this.lastRpm = rpm;
            this.lastTurboPsi = turboPsi;
            this.lastTorque = getTorque(rpm) * (1.0f + (0.0689476f * turboPsi));
        }
        return this.lastTorque;
    }

    public static class EngineBlockBuilder {
        private EngineBlock block;

        private EngineBlockBuilder(IEngine parent) {
            this.block = null;
            this.block = new EngineBlock(parent);
        }

        public void setHhRpm(float hhRpm) {
            this.block.hhRpm = hhRpm;
        }

        public void setCutOffRpm(float cutOffRpm) {
            this.block.cutOffRpm = cutOffRpm;
        }

        public void setCutOffDownRpm(float cutOffDownRpm) {
            this.block.cutOffDownRpm = cutOffDownRpm;
        }

        public void setTorqueBonus(float torqueBonus) {
            this.block.torqueBonus = torqueBonus;
        }

        public void setTorqueLine(List<BaseEngine.DynoPoint> torqueLine) {
            this.block.torqueLine.clear();
            for (BaseEngine.DynoPoint dynoPoint : torqueLine) {
                this.block.torqueLine.add(dynoPoint.getCopy());
            }
        }

        public void setVolume(float volume) {
            this.block.volume = volume;
        }

        public void setIgnitionTiming(int ignitionTiming) {
            this.block.ignitionTiming = ignitionTiming;
        }

        public void setActivePhase(int activePhase) {
            this.block.activePhase = activePhase;
        }

        public void setAdditionRpm(float additionRpm) {
            this.block.additionRpm = additionRpm;
        }

        public EngineBlock build() {
            this.block.updateParams();
            return this.block;
        }
    }
}
