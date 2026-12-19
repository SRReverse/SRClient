package mobi.sr.game.car.physics.part.engine;

import java.util.HashMap;
import java.util.List;
import mobi.sr.game.car.physics.part.IEngine;
import mobi.sr.game.utils.SquareMathUtils;
import mobi.sr.logic.car.base.BaseTransmission;

/* JADX INFO: loaded from: classes3.dex */
public class TransmissionBlock {
    private final IEngine parent;
    private float mainGear = 0.0f;
    private float shiftingSpeed = 0.65f;
    private float shiftTimer = 0.0f;
    private int gearsCount = 0;
    private HashMap<Integer, Float> gearsPoints = new HashMap<>();
    private int currentGear = 0;
    private TransmissionMode mode = TransmissionMode.AUTOMAT;
    private boolean isClutch = false;
    private boolean isFastClutch = false;
    private float clutchSpeed = 1.0f;
    private float clutchTimer = 0.0f;
    private boolean _isShifting = false;

    public TransmissionBlock(IEngine parent) {
        this.parent = parent;
    }

    public void update(float delta) {
        if (this.shiftTimer <= this.shiftingSpeed) {
            this.shiftTimer += delta;
            this._isShifting = true;
            boolean isTurbo = this.parent.getTurboBlock1().getPsi() > 0.0f || this.parent.getTurboBlock2().getPsi() > 0.0f;
            if (isTurbo) {
                this.parent.cutOffEvent();
            }
        } else if (this._isShifting) {
            this._isShifting = false;
            this.parent.shiftFinishEvent();
        }
        this.clutchTimer += 0.5f * delta;
        if (this.clutchTimer > this.clutchSpeed) {
            this.clutchTimer = this.clutchSpeed + 1.0f;
        }
    }

    public void shiftUp() {
        if (!isShifting()) {
            if (this.mode == TransmissionMode.MANUAL && !this.isClutch) {
                this.parent.shiftFailEvent();
                return;
            }
            if (this.currentGear < this.gearsCount) {
                this.currentGear++;
                if (this.currentGear > 1) {
                    switch (this.mode) {
                        case MANUAL:
                            this.shiftTimer = this.shiftingSpeed * 0.4f;
                            this.isFastClutch = true;
                            this.clutchTimer = this.clutchSpeed + 1.0f;
                            break;
                        case SEMIAUTOMAT:
                        case AUTOMAT:
                            this.shiftTimer = 0.0f;
                            break;
                    }
                }
                this.parent.shiftUpEvent();
            }
        }
    }

    public void shiftDown() {
        if (!isShifting() && this.currentGear > -1) {
            this.currentGear--;
            this.shiftTimer = this.shiftingSpeed - 0.2f;
            this.isFastClutch = true;
            this.clutchTimer = this.clutchSpeed + 1.0f;
            this.parent.shiftDownEvent();
        }
    }

    public boolean isShifting() {
        return this._isShifting;
    }

    public float getGearLength(int gearNumber) {
        if (!this.gearsPoints.containsKey(Integer.valueOf(gearNumber))) {
            return 0.0f;
        }
        int sigNum = SquareMathUtils.signum(gearNumber);
        return this.gearsPoints.get(Integer.valueOf(gearNumber)).floatValue() * sigNum * this.mainGear;
    }

    public float getGearLength() {
        return getGearLength(this.currentGear);
    }

    public TransmissionMode getMode() {
        return this.mode;
    }

    public void setMode(TransmissionMode mode) {
        this.mode = mode;
    }

    public boolean isClutch() {
        return this.isClutch;
    }

    public void setClutch(boolean clutch) {
        this.isClutch = clutch;
        if (!clutch) {
            if (!this.isFastClutch) {
                this.clutchTimer = 0.0f;
            } else {
                this.clutchTimer = this.clutchSpeed + 1.0f;
                this.isFastClutch = false;
            }
        }
    }

    public boolean isHalfClutch() {
        return this.clutchTimer <= this.clutchSpeed;
    }

    public void setNeutral() {
        this.currentGear = 0;
    }

    public boolean isNeutral() {
        return this.currentGear == 0;
    }

    public void setRear() {
        this.currentGear = -1;
    }

    public boolean isRear() {
        return this.currentGear == -1;
    }

    public void setGearsPoints(List<BaseTransmission.GearPoint> pointsFromConfig) {
        this.gearsPoints.clear();
        if (!pointsFromConfig.isEmpty()) {
            for (BaseTransmission.GearPoint gearPoint : pointsFromConfig) {
                this.gearsPoints.put(Integer.valueOf(gearPoint.gearNumber), Float.valueOf(gearPoint.gearValue));
            }
        }
    }

    public float getMainGear() {
        return this.mainGear;
    }

    public void setMainGear(float mainGear) {
        this.mainGear = mainGear;
    }

    public float getShiftingSpeed() {
        return this.shiftingSpeed;
    }

    public void setShiftingSpeed(float shiftingSpeed) {
        this.shiftingSpeed = shiftingSpeed;
    }

    public int getGearsCount() {
        return this.gearsCount;
    }

    public void setGearsCount(int gearsCount) {
        this.gearsCount = gearsCount;
    }

    public int getCurrentGear() {
        return this.currentGear;
    }

    public void setCurrentGear(int currentGear) {
        this.currentGear = currentGear;
    }

    public float getClutchTimer() {
        return this.clutchTimer;
    }

    public boolean isTransmissionDamaged() {
        return false;
    }

    public enum TransmissionMode {
        NONE(-1),
        AUTOMAT(0),
        SEMIAUTOMAT(1),
        MANUAL(2);

        private int id;

        TransmissionMode(int id) {
            this.id = 0;
            this.id = id;
        }

        public static TransmissionMode getById(int id) {
            for (TransmissionMode item : values()) {
                if (item.getId() == id) {
                    return item;
                }
            }
            return NONE;
        }

        public int getId() {
            return this.id;
        }
    }
}
