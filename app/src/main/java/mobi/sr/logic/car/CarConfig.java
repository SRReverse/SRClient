package mobi.sr.logic.car;

import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import mobi.sr.common.enums.BrakeType;
import mobi.sr.common.enums.SupportAlign;
import mobi.sr.common.utils.Utils;
import mobi.sr.logic.car.base.BaseEngine;
import mobi.sr.logic.car.base.BaseTransmission;
import mobi.sr.logic.dyno.DynoTest;
import mobi.sr.logic.dyno.DynoTestPoint;
import org.apache.commons.lang3.StringUtils;

/* JADX INFO: loaded from: classes3.dex */
public class CarConfig {
    public float CHASSIS_WIDTH = 2700.0f;
    public float ARC_RADIUS = 30.0f;
    public float CAR_MASS = 1400.0f;
    public float CAR_MASS_EASER = 0.0f;
    public float CAR_MASS_DELTA = 1400.0f;
    public float CAR_MASS_DELTA_EASER = 0.0f;
    public float MASS_CLIRENCE = 200.0f;
    public float MASS_BALANCE = 57.0f;
    public float CLIRENCE = -155.0f;
    public float FRONT_CLIRENCE = 0.0f;
    public float REAR_CLIRENCE = 0.0f;
    public float BRAKE_TRACTION = 65.0f;
    public float FRONT_SUSPENSION_FREQUENCY = 9.0f;
    public float FRONT_SUSPENSION_DAMPING = 2.0f;
    public float REAR_SUSPENSION_FREQUENCY = 9.0f;
    public float REAR_SUSPENSION_DAMPING = 2.0f;
    public float DRIVE_TRACTION = 80.0f;
    public float MAIN_GEAR = 3.0f;
    public int GEARS = 7;
    public List<BaseTransmission.GearPoint> GEARS_POINTS = new LinkedList();
    public float SHIFT_SPEED = 0.5f;
    public int HP = 0;
    public int MAX_HP_RPM = 0;
    public List<BaseEngine.DynoPoint> DYNO_POINTS = new LinkedList();
    public float ENGINE_VOLUME = 1.0f;
    public float CUT_OFF_RPM = 5500.0f;
    public float TORQUE_BONUS = 0.0f;
    public boolean TURBO_INSTALLED_1 = false;
    public float TURBO_1_PSI = 0.0f;
    public float TURBO_1_START_RPM = 0.0f;
    public float TURBO_1_END_RPM = 0.0f;
    public boolean TURBO_INSTALLED_2 = false;
    public float TURBO_2_PSI = 0.0f;
    public float TURBO_2_START_RPM = 0.0f;
    public float TURBO_2_END_RPM = 0.0f;
    public float ADDITION_RPM = 0.0f;
    public boolean ANTI_LAG = false;
    public boolean FUEL_CONFIG = false;
    public int INGITION_TIMING = 0;
    public int SOUND_TYPE = 0;
    public float DISK_SIZE = 21.0f;
    public float TIRES_FRICTION = 7.0f;
    public float TIRES_FRICTION_COEFFICIENT = 0.0f;
    public float TIRES_TEMPERATIRE_COEFFICIENT = 0.0f;
    public float TIRES_WIDTH = 245.0f;
    public float TIRES_SIDE = 20.0f;
    public boolean TIRES_INSTALLED = true;
    public Boolean RIM_INSTALLED = false;
    public float RIM_SIZE = 0.0f;
    public float RIM_RAZVAL = 0.0f;
    public float FRONT_DISK_SIZE = 21.0f;
    public float FRONT_TIRES_FRICTION = 7.0f;
    public float FRONT_TIRES_FRICTION_COEFFICIENT = 0.0f;
    public float FRONT_TIRES_TEMPERATIRE_COEFFICIENT = 0.0f;
    public float FRONT_TIRES_WIDTH = 245.0f;
    public float FRONT_TIRES_SIDE = 20.0f;
    public boolean FRONT_TIRES_INSTALLED = true;
    public Boolean FRONT_RIM_INSTALLED = false;
    public float FRONT_RIM_SIZE = 0.0f;
    public float FRONT_RIM_RAZVAL = 0.0f;
    public int FRONT_TIRES_SMOKE = -1;
    public int REAR_TIRES_SMOKE = -1;
    public float FRONT_BREAKE_SIZE = 14.0f;
    public float FRONT_TEMPERATURE_POROG = 2.0f;
    public float FRONT_HEATING = 3.0f;
    public float FRONT_COOLING = 6.0f;
    public float FRONT_SUPPORT_WIDTH = 15.0f;
    public SupportAlign FRONT_SUPPORT_ALIGN = SupportAlign.LEFT;
    public BrakeType FRONT_BRAKE_TYPE = BrakeType.DISK;
    public float FRONT_BRAKE_COEFFICIENT = 1.0f;
    public float REAR_BREAKE_SIZE = 14.0f;
    public float REAR_TEMPERATURE_POROG = 2.0f;
    public float REAR_HEATING = 3.0f;
    public float REAR_COOLING = 6.0f;
    public float REAR_SUPPORT_WIDTH = 15.0f;
    public SupportAlign REAR_SUPPORT_ALIGN = SupportAlign.LEFT;
    public BrakeType REAR_BRAKE_TYPE = BrakeType.DISK;
    public float REAR_BRAKE_COEFFICIENT = 1.0f;
    public float CX = 0.0f;
    public float SQUARE = 0.0f;
    public int YELLOW_ZONE = -1;
    public int GREEN_ZONE = -1;
    public int RED_ZONE = -1;

    public byte[] getSig() {
        StringBuilder sb = new StringBuilder();
        sb.append(roundFloatToSig(this.CAR_MASS));
        sb.append(roundFloatToSig(this.CAR_MASS_EASER));
        sb.append(roundFloatToSig(this.MASS_CLIRENCE));
        sb.append(roundFloatToSig(this.MASS_BALANCE));
        sb.append(roundFloatToSig(this.CLIRENCE));
        sb.append(roundFloatToSig(this.FRONT_CLIRENCE));
        sb.append(roundFloatToSig(this.REAR_CLIRENCE));
        sb.append(roundFloatToSig(this.BRAKE_TRACTION));
        sb.append(roundFloatToSig(this.FRONT_SUSPENSION_FREQUENCY));
        sb.append(roundFloatToSig(this.FRONT_SUSPENSION_DAMPING));
        sb.append(roundFloatToSig(this.REAR_SUSPENSION_FREQUENCY));
        sb.append(roundFloatToSig(this.REAR_SUSPENSION_DAMPING));
        sb.append(roundFloatToSig(this.DRIVE_TRACTION));
        sb.append(roundFloatToSig(this.MAIN_GEAR));
        sb.append(roundFloatToSig(this.SHIFT_SPEED));
        sb.append(roundFloatToSig(this.CUT_OFF_RPM));
        sb.append(roundFloatToSig(this.TORQUE_BONUS));
        sb.append(roundFloatToSig(this.TURBO_1_PSI));
        sb.append(roundFloatToSig(this.TURBO_1_START_RPM));
        sb.append(roundFloatToSig(this.TURBO_1_END_RPM));
        sb.append(roundFloatToSig(this.TURBO_2_PSI));
        sb.append(roundFloatToSig(this.TURBO_2_START_RPM));
        sb.append(roundFloatToSig(this.TURBO_2_END_RPM));
        sb.append(roundFloatToSig(this.ADDITION_RPM));
        sb.append(roundFloatToSig(this.DISK_SIZE));
        sb.append(roundFloatToSig(this.TIRES_SIDE));
        sb.append(roundFloatToSig(this.TIRES_WIDTH));
        sb.append(roundFloatToSig(this.TIRES_FRICTION));
        sb.append(roundFloatToSig(this.TIRES_FRICTION_COEFFICIENT));
        sb.append(roundFloatToSig(this.TIRES_TEMPERATIRE_COEFFICIENT));
        sb.append(roundFloatToSig(this.FRONT_DISK_SIZE));
        sb.append(roundFloatToSig(this.FRONT_TIRES_SIDE));
        sb.append(roundFloatToSig(this.FRONT_TIRES_WIDTH));
        sb.append(roundFloatToSig(this.FRONT_TIRES_FRICTION));
        sb.append(roundFloatToSig(this.FRONT_TIRES_FRICTION_COEFFICIENT));
        sb.append(roundFloatToSig(this.FRONT_TIRES_TEMPERATIRE_COEFFICIENT));
        sb.append(roundFloatToSig(this.CX));
        sb.append(roundFloatToSig(this.SQUARE));
        for (BaseEngine.DynoPoint dyno_point : this.DYNO_POINTS) {
            sb.append(roundFloatToSig(dyno_point.torque));
        }
        byte[] sig = sb.toString().getBytes();
        return sig;
    }

    private double roundFloatToSig(float value) {
        return Math.round(((double) value) * 100.0d);
    }

    public boolean checkSig(byte[] bytes) {
        byte[] sig = getSig();
        if (sig == null || bytes == null) {
            return false;
        }
        return Arrays.equals(sig, bytes);
    }

    public int getMaxHp() {
        int result = 0;
        for (int i = 0; i < this.CUT_OFF_RPM; i += 25) {
            float torq = getTorque(i, getPsi(this.TURBO_2_START_RPM, this.TURBO_2_END_RPM, i, this.TURBO_2_PSI) + getPsi(this.TURBO_1_START_RPM, this.TURBO_1_END_RPM, i, this.TURBO_1_PSI));
            float hp = ((i * torq) / 9549.0f) * 1.36f;
            if (result < hp) {
                result = (int) hp;
                this.MAX_HP_RPM = i;
            }
        }
        return result;
    }

    public float getMaxTorque() {
        float result = 0.0f;
        for (int i = 0; i < this.CUT_OFF_RPM; i += 25) {
            float torq = getTorque(i, getPsi(this.TURBO_2_START_RPM, this.TURBO_2_END_RPM, i, this.TURBO_2_PSI) + getPsi(this.TURBO_1_START_RPM, this.TURBO_1_END_RPM, i, this.TURBO_1_PSI));
            if (result < torq) {
                result = torq;
            }
        }
        return result;
    }

    public static float clamp(float value, float min, float max) {
        if (value < min) {
            return min;
        }
        return value > max ? max : value;
    }

    private float getPsi(float startRpm, float endRpm, float rpm, float maxPsi) {
        if (rpm < startRpm) {
            return maxPsi * 0.3f;
        }
        return maxPsi;
    }

    private float getLinearTorque(float rpm) {
        float rpmDelta = this.CUT_OFF_RPM / (this.DYNO_POINTS.size() - 1);
        BaseEngine.DynoPoint startPoint = null;
        BaseEngine.DynoPoint endPoint = null;
        for (BaseEngine.DynoPoint point : this.DYNO_POINTS) {
            if (rpm == point.rpm * rpmDelta) {
                return point.torque;
            }
            if (!(rpm > point.rpm * rpmDelta)) {
                if (rpm < point.rpm * rpmDelta) {
                    endPoint = point;
                    break;
                }
            } else {
                startPoint = point;
            }
        }
        if (startPoint == null || endPoint == null) {
            System.err.println("RPM out of range: " + rpm + StringUtils.SPACE + rpmDelta);
            return 0.0f;
        }
        float progress = clamp((rpm - (startPoint.rpm * rpmDelta)) / ((endPoint.rpm * rpmDelta) - (startPoint.rpm * rpmDelta)), 0.0f, 1.0f);
        return Utils.lerp(startPoint.torque + this.TORQUE_BONUS, endPoint.torque + this.TORQUE_BONUS, progress);
    }

    public float getTorque(float rpm, float turboPsi) {
        float torque = getLinearTorque(rpm);
        return (1.0f + (0.0689476f * turboPsi)) * torque;
    }

    public float getHp(float rpm, float turboPsi) {
        float torque = getTorque(rpm, turboPsi);
        float hp = ((torque * rpm) / 9549.0f) * 1.36f;
        return hp;
    }

    public float getPsi(int rpm) {
        return getPsi(this.TURBO_2_START_RPM, this.TURBO_2_END_RPM, rpm, this.TURBO_2_PSI) + getPsi(this.TURBO_1_START_RPM, this.TURBO_1_END_RPM, rpm, this.TURBO_1_PSI);
    }

    public DynoTest generateDynoTest() {
        DynoTest test = new DynoTest(0);
        for (int i = 10; i <= this.CUT_OFF_RPM; i = (int) (i + 10.0f)) {
            float boost = getPsi(i);
            float tq = getTorque(i, boost);
            float hp = getHp(i, boost);
            DynoTestPoint tqPoint = new DynoTestPoint(i, tq);
            DynoTestPoint hpPoint = new DynoTestPoint(i, hp);
            test.addTorquePoint(tqPoint);
            test.addHpPoint(hpPoint);
        }
        test.setMaxRpm((int) this.CUT_OFF_RPM);
        return test;
    }

    public float getEnginePowerCoefficient(int startRpm) {
        if (startRpm >= this.CUT_OFF_RPM) {
            return -1.0f;
        }
        float result = 0.0f;
        float boost = getPsi(startRpm);
        float t1 = getTorque(startRpm, boost);
        for (int i = startRpm; i <= this.CUT_OFF_RPM; i = (int) (i + 5.0f)) {
            float boost2 = getPsi(i);
            float t2 = getTorque(i, boost2);
            float square = ((t1 + t2) / 2.0f) * 5.0f;
            result += square;
        }
        return result / this.CAR_MASS;
    }

    public float getEnginePowerCoefficient() {
        int startRpm = 5500;
        if (this.CUT_OFF_RPM - 5500 < 2500.0f) {
            startRpm = ((int) this.CUT_OFF_RPM) - 2500;
        }
        return getEnginePowerCoefficient(startRpm);
    }
}
