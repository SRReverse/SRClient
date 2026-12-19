package mobi.sr.game.car.physics.part;

import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;
import java.util.HashMap;
import mobi.sr.common.proto.compiled.CarDataContainer;
import mobi.sr.game.car.physics.ICar;
import mobi.sr.game.car.physics.part.engine.DriveState;
import mobi.sr.game.car.physics.part.engine.EngineBlock;
import mobi.sr.game.car.physics.part.engine.EngineState;
import mobi.sr.game.car.physics.part.engine.IEngineState;
import mobi.sr.game.car.physics.part.engine.ManualDriveState;
import mobi.sr.game.car.physics.part.engine.OffState;
import mobi.sr.game.car.physics.part.engine.SemiAutoDriveState;
import mobi.sr.game.car.physics.part.engine.StartingState;
import mobi.sr.game.car.physics.part.engine.TermostatBlock;
import mobi.sr.game.car.physics.part.engine.TransmissionBlock;
import mobi.sr.game.car.physics.part.engine.TurboBlock;
import mobi.sr.game.event.WorldCarEvent;
import mobi.sr.game.world.WorldEvent;
import mobi.sr.logic.car.CarConfig;
import net.engio.mbassy.bus.MBassador;

/* JADX INFO: loaded from: classes3.dex */
public class SimpleEngine extends ACarPart implements IEngine {
    private float DOWN_SPEED;
    private float DOWN_SPEED_BURN_OUT;
    private float DOWN_SPEED_NEUTRAL;
    private float RISE_SPEED;
    private float RISE_SPEED_BURN_OUT;
    private float RISE_SPEED_NEUTRAL;
    private float _torque;
    private float accelerationForce;
    private float airCx;
    private float antilagTimer;
    private float cutoffTimer;
    private EngineBlock engineBlock;
    private IEngine.EngineStateListener engineStateListener;
    private float frontTraction;
    private int greenZone;
    private float maxHp;
    private float maxHpRpm;
    private float rearTraction;
    private int redZone;
    private Vector2 resistanceForce;
    private Vector2 resistanceWheelForce;
    private Tachometr speedometr;
    private IEngineState state;
    private HashMap<EngineState, IEngineState> states;
    private Tachometr tachometr;
    private TermostatBlock termostat;
    private TransmissionBlock transmissionBlock;
    private TurboBlock turboBlock1;
    private TurboBlock turboBlock2;
    private int yellowZone;

    public SimpleEngine(World world, ICar parent, MBassador<WorldEvent> bus) {
        super(world, parent, bus);
        this.frontTraction = 0.0f;
        this.rearTraction = 0.0f;
        this.accelerationForce = 0.0f;
        this.resistanceForce = new Vector2();
        this.resistanceWheelForce = new Vector2();
        this.states = null;
        this.state = null;
        this.tachometr = null;
        this.speedometr = null;
        this.transmissionBlock = null;
        this.engineBlock = null;
        this.turboBlock1 = null;
        this.turboBlock2 = null;
        this.termostat = null;
        this.RISE_SPEED = 4000.0f;
        this.DOWN_SPEED = 1000.0f;
        this.RISE_SPEED_NEUTRAL = 6000.0f;
        this.DOWN_SPEED_NEUTRAL = 5000.0f;
        this.RISE_SPEED_BURN_OUT = 7000.0f;
        this.DOWN_SPEED_BURN_OUT = 6000.0f;
        this.maxHpRpm = 0.0f;
        this.maxHp = 0.0f;
        this.cutoffTimer = 0.0f;
        this.antilagTimer = 0.0f;
        this.airCx = 0.0f;
        this._torque = 0.0f;
        this.yellowZone = -1;
        this.greenZone = -1;
        this.redZone = -1;
    }

    public void init(ICar parent) {
        this.tachometr = new Tachometr(0.1f);
        this.speedometr = new Tachometr(0.1f);
        this.transmissionBlock = new TransmissionBlock(parent.getEngine());
        this.engineBlock = new EngineBlock(parent.getEngine());
        this.turboBlock1 = new TurboBlock(parent.getEngine());
        this.turboBlock2 = new TurboBlock(parent.getEngine());
        this.termostat = new TermostatBlock(parent.getEngine());
        this.states = new HashMap<>();
        this.states.put(EngineState.OFF, new OffState(parent.getEngine()));
        this.states.put(EngineState.STARTING, new StartingState(parent.getEngine()));
        this.states.put(EngineState.DRIVE, new DriveState(parent.getEngine()));
        this.states.put(EngineState.SEMIAUTO, new SemiAutoDriveState(parent.getEngine()));
        this.states.put(EngineState.MANUAL, new ManualDriveState(parent.getEngine()));
        this.state = this.states.get(EngineState.OFF);
    }

    @Override // mobi.sr.game.car.physics.part.ICarPart
    public void updatePhysics(CarConfig config) {
        if (config == null) {
            throw new IllegalArgumentException("config не должен быть null");
        }
        calculate(config);
        setReady(true);
    }

    private void calculate(CarConfig config) {
        float driveTraction = config.DRIVE_TRACTION * 0.01f;
        this.frontTraction = 1.0f - driveTraction;
        this.rearTraction = driveTraction;
        EngineBlock.EngineBlockBuilder builder = EngineBlock.newBuilder(this);
        builder.setHhRpm(800.0f);
        builder.setCutOffRpm(config.CUT_OFF_RPM);
        builder.setCutOffDownRpm(config.CUT_OFF_RPM - 500.0f);
        builder.setAdditionRpm(config.ADDITION_RPM);
        builder.setTorqueBonus(config.TORQUE_BONUS);
        builder.setTorqueLine(config.DYNO_POINTS);
        builder.setVolume(config.ENGINE_VOLUME);
        builder.setIgnitionTiming(config.INGITION_TIMING);
        this.engineBlock = builder.build();
        this.RISE_SPEED_NEUTRAL = config.CUT_OFF_RPM;
        this.DOWN_SPEED_NEUTRAL = config.CUT_OFF_RPM * 0.5f;
        this.RISE_SPEED_BURN_OUT = config.CUT_OFF_RPM * 0.5f;
        this.DOWN_SPEED_BURN_OUT = config.CUT_OFF_RPM * 1.0f;
        if (config.TURBO_INSTALLED_1) {
            this.turboBlock1.setActive(true);
            this.turboBlock1.setMaxPsi(config.TURBO_1_PSI);
            this.turboBlock1.setStartRpm(config.TURBO_1_START_RPM);
            this.turboBlock1.setAntilag(config.ANTI_LAG);
        }
        if (config.TURBO_INSTALLED_2) {
            this.turboBlock2.setActive(true);
            this.turboBlock2.setMaxPsi(config.TURBO_2_PSI);
            this.turboBlock2.setStartRpm(config.TURBO_2_START_RPM);
            this.turboBlock2.setAntilag(config.ANTI_LAG);
        }
        this.transmissionBlock.setGearsCount(config.GEARS);
        this.transmissionBlock.setGearsPoints(config.GEARS_POINTS);
        this.transmissionBlock.setMainGear(config.MAIN_GEAR);
        this.transmissionBlock.setShiftingSpeed(config.SHIFT_SPEED);
        this.maxHpRpm = config.MAX_HP_RPM;
        this.maxHp = config.HP;
        this.airCx = config.CX * 1.225f * config.SQUARE * 0.5f;
        this.yellowZone = config.YELLOW_ZONE;
        this.greenZone = config.GREEN_ZONE;
        this.redZone = config.RED_ZONE;
    }

    @Override // mobi.sr.game.car.physics.part.ICarPart
    public void update(float delta) {
        if (isReady()) {
            this.speedometr.update(delta);
            this.speedometr.setTarget(getParent().getSpeed());
            this.tachometr.update(delta);
            this.tachometr.setTarget(0.0f);
            this.termostat.setStarted(isStarted());
            if (isStarted()) {
                if (getParent().isBroken()) {
                    this.engineBlock.update(delta, false, this.RISE_SPEED_NEUTRAL, this.DOWN_SPEED);
                } else if (this.transmissionBlock.isClutch() || this.transmissionBlock.isNeutral()) {
                    this.engineBlock.update(delta, isAccelerate(), this.RISE_SPEED_NEUTRAL * this.accelerationForce, this.DOWN_SPEED_NEUTRAL);
                } else if (getParent().isBurnOut()) {
                    this.engineBlock.update(delta, isAccelerate(), this.RISE_SPEED_BURN_OUT * this.accelerationForce, this.DOWN_SPEED_BURN_OUT);
                } else {
                    this.engineBlock.update(delta, isAccelerate(), this.RISE_SPEED * this.accelerationForce, this.DOWN_SPEED);
                }
                this.turboBlock1.update(delta, this.tachometr.getCurrent(), isAccelerate() && !isShifting());
                this.turboBlock2.update(delta, this.tachometr.getCurrent(), isAccelerate() && !isShifting());
                this.transmissionBlock.update(delta);
                this.tachometr.setTarget(this.engineBlock.getRpm());
            }
            this.termostat.update(delta, this.tachometr.getCurrent(), this.engineBlock.getCutOffRpm() - this.engineBlock.getAdditionRpm(), this.turboBlock1.getPsi() + this.turboBlock2.getPsi());
            this.cutoffTimer += delta;
            this.antilagTimer += delta;
            if (this.engineBlock.isDamaged() || this.transmissionBlock.isTransmissionDamaged()) {
                getParent().getEffects().createEngineSmoke(getParent().getChassis());
            }
            this._torque = getTorque();
        }
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public void stateUpdate(float delta) {
        if (isReady()) {
            float speed = getParent().getSpeed();
            int sensorContacts = getParent().getChassis().getAeroContacts();
            applyResistanceForce(speed, sensorContacts);
            this.state.update(delta);
        }
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public void startEngine() {
        if (!isStarted() && !(this.state instanceof StartingState)) {
            this.state = this.states.get(EngineState.STARTING);
            getBus().post(new WorldCarEvent(CarDataContainer.WorldEventProto.WorldEventType.ENGINE_START, getParent().getPid())).asynchronously();
        }
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public void stopEngine() {
        if (isStarted()) {
            this.state = this.states.get(EngineState.OFF);
            getBus().post(new WorldCarEvent(CarDataContainer.WorldEventProto.WorldEventType.ENGINE_STOP, getParent().getPid())).asynchronously();
        }
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public void shiftUp() {
        this.transmissionBlock.shiftUp();
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public void shiftDown() {
        this.transmissionBlock.shiftDown();
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public boolean isShifting() {
        return this.transmissionBlock.isShifting();
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public void accelerate(float accelerationForce) {
        this.accelerationForce = accelerationForce;
        this.state.setAccelerationForce(accelerationForce);
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public void setNeutral() {
        this.transmissionBlock.setNeutral();
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public void changeState(EngineState newState) {
        this.state = this.states.get(newState);
        if (this.engineStateListener != null) {
            this.engineStateListener.onStateChanged(newState);
        }
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public void cutOffEvent() {
        if (this.cutoffTimer >= 0.8f) {
            this.cutoffTimer = MathUtils.random() * 0.8f * 0.5f;
            getBus().post(new WorldCarEvent(CarDataContainer.WorldEventProto.WorldEventType.CUTOFF, getParent().getPid())).asynchronously();
        }
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public void startedEvent() {
        getBus().post(new WorldCarEvent(CarDataContainer.WorldEventProto.WorldEventType.ENGINE_STARTED, getParent().getPid())).asynchronously();
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public void shiftUpEvent() {
        getBus().post(new WorldCarEvent(CarDataContainer.WorldEventProto.WorldEventType.SHIFT_UP, getParent().getPid())).asynchronously();
        if (getTransmissionBlock().getCurrentGear() > 1) {
            blowOffEvent();
        }
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public void shiftFinishEvent() {
        getBus().post(new WorldCarEvent(CarDataContainer.WorldEventProto.WorldEventType.SHIFT_FINISH, getParent().getPid())).asynchronously();
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public void shiftDownEvent() {
        getBus().post(new WorldCarEvent(CarDataContainer.WorldEventProto.WorldEventType.SHIFT_DOWN, getParent().getPid())).asynchronously();
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public void shiftFailEvent() {
        getBus().post(new WorldCarEvent(CarDataContainer.WorldEventProto.WorldEventType.SHIFT_FAILED, getParent().getPid())).asynchronously();
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public void blowOffEvent() {
        if (this.turboBlock1.getPsi() > 0.0f || this.turboBlock2.getPsi() > 0.0f) {
            getBus().post(new WorldCarEvent(CarDataContainer.WorldEventProto.WorldEventType.BLOW_OFF, getParent().getPid())).asynchronously();
        }
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public void antilagEvent() {
        if (this.antilagTimer >= 0.2f) {
            getBus().post(new WorldCarEvent(CarDataContainer.WorldEventProto.WorldEventType.ANTILAG, getParent().getPid())).asynchronously();
            this.antilagTimer = MathUtils.random() * 0.2f * 0.5f;
            this.termostat.updateTemp(0.2f);
        }
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public void brokenEvent() {
        getBus().post(new WorldCarEvent(CarDataContainer.WorldEventProto.WorldEventType.BROKEN, getParent().getPid())).asynchronously();
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public float getTorque() {
        float turboPsi = this.turboBlock1.getPsi() + this.turboBlock2.getPsi();
        return this.engineBlock.getTorque(this.tachometr.getCurrent(), turboPsi);
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public float getLastTorque() {
        return this._torque;
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public int getRpm() {
        return this.tachometr.getCurrent();
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public void setRpm(int rpm) {
        this.engineBlock.setRpm(rpm);
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public int getEngineRpm() {
        return (int) this.engineBlock.getRpm();
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public int getIdlingRpm() {
        return (int) this.engineBlock.getHhRpm();
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public int getSpeed() {
        return this.speedometr.getCurrent();
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public float getSpeedFromFrontWheel() {
        IWheel wheel = getParent().getFrontWheel();
        float radius = wheel.getTotalWheelRadius();
        float w = wheel.getAngularVelocity();
        float speed = radius * w;
        return Math.abs(speed);
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public float getSpeedFromRearWheel() {
        IWheel wheel = getParent().getRearWheel();
        float radius = wheel.getTotalWheelRadius();
        float w = wheel.getAngularVelocity();
        float speed = radius * w;
        return Math.abs(speed);
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public float getCutOffRpm() {
        return this.engineBlock.getCutOffRpm();
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public float getCutOffDownRpm() {
        return this.engineBlock.getCutOffDownRpm();
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public float getFrontTraction() {
        return this.frontTraction;
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public float getRearTraction() {
        return this.rearTraction;
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public Tachometr getTachometr() {
        return this.tachometr;
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public EngineBlock getEngineBlock() {
        return this.engineBlock;
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public TransmissionBlock getTransmissionBlock() {
        return this.transmissionBlock;
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public TurboBlock getTurboBlock1() {
        return this.turboBlock1;
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public TurboBlock getTurboBlock2() {
        return this.turboBlock2;
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public TermostatBlock getTermostat() {
        return this.termostat;
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public boolean isAccelerate() {
        return this.accelerationForce > 0.0f;
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public float getAccelerationForce() {
        return this.accelerationForce;
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public void setAccelerationForce(float accelerationForce) {
        this.accelerationForce = accelerationForce;
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public int getCurrentGear() {
        return this.transmissionBlock.getCurrentGear();
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public boolean isStarted() {
        return this.state.isStarted();
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public boolean isNeutral() {
        return this.transmissionBlock.isNeutral();
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public boolean isClutch() {
        return this.transmissionBlock.isClutch();
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public void setClutch(boolean clutch) {
        this.transmissionBlock.setClutch(clutch);
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public boolean isBroken() {
        return this.engineBlock.isDamaged();
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public TransmissionBlock.TransmissionMode getTransmissionMode() {
        return this.transmissionBlock.getMode();
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public void setTransmissionMode(TransmissionBlock.TransmissionMode mode) {
        this.transmissionBlock.setMode(mode);
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public float getMaxHpRpm() {
        return this.maxHpRpm;
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public float getMaxHp() {
        return this.maxHp;
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public void setEngineStateListener(IEngine.EngineStateListener engineStateListener) {
        this.engineStateListener = engineStateListener;
    }

    private void applyResistanceForce(float speed, int sensorContacts) {
        float v = speed * 0.2777f;
        float kx = Interpolation.exp10In.apply(0.1f, 2.5f, 0.01f * v);
        float xForce = (-this.airCx) * v * v * 1.225f * 1.75f * kx;
        float multipler = 1.0f;
        if (sensorContacts <= 0) {
            multipler = 1.8f;
        } else if (sensorContacts == 1) {
            multipler = 1.1f;
        } else if (sensorContacts >= 2) {
            multipler = 0.65f;
        }
        this.resistanceForce.set(xForce * multipler, 0.0f);
        if (getParent().getChassis() != null) {
            getParent().getChassis().applyForceToCenter(this.resistanceForce, false);
        }
    }

    private void applyWheelResistanceForce() {
        if (getParent().getFrontWheel().isOnGround() && getParent().getRearWheel().isOnGround()) {
            this.resistanceWheelForce.set(getParent().getTotalMass() * 0.015f, 0.0f);
            getParent().getChassis().applyForceToCenter(this.resistanceWheelForce, false);
        }
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public int getYellowZone() {
        return this.yellowZone;
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public int getGreenZone() {
        return this.greenZone;
    }

    @Override // mobi.sr.game.car.physics.part.IEngine
    public int getRedZone() {
        return this.redZone;
    }

    @Override // mobi.sr.game.car.physics.part.ICarPart
    public void savePosition() {
    }

    @Override // mobi.sr.game.car.physics.part.ICarPart
    public void restorePosition() {
    }

    @Override // mobi.sr.game.car.physics.part.ICarPart
    public Vector2 getPosition() {
        return null;
    }

    @Override // mobi.sr.game.car.physics.part.ICarPart
    public void translate(Vector2 position) {
    }

    public void destroy(World world) {
        setReady(false);
        this.engineStateListener = null;
    }
}
