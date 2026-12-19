package mobi.sr.game.car.physics;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.utils.ObjectMap;
import java.util.List;
import mobi.sr.game.car.effects.CarEffects;
import mobi.sr.game.car.effects.WorldCarEffectData;
import mobi.sr.game.car.physics.data.WorldCarData;
import mobi.sr.game.car.physics.part.Brake;
import mobi.sr.game.car.physics.part.Camera;
import mobi.sr.game.car.physics.part.Chassis;
import mobi.sr.game.car.physics.part.FrontBrake;
import mobi.sr.game.car.physics.part.FrontSuspension;
import mobi.sr.game.car.physics.part.FrontWheel;
import mobi.sr.game.car.physics.part.IBrake;
import mobi.sr.game.car.physics.part.ICamera;
import mobi.sr.game.car.physics.part.IChassis;
import mobi.sr.game.car.physics.part.IEngine;
import mobi.sr.game.car.physics.part.ISuspension;
import mobi.sr.game.car.physics.part.IWheel;
import mobi.sr.game.car.physics.part.RearBrake;
import mobi.sr.game.car.physics.part.RearSuspension;
import mobi.sr.game.car.physics.part.RearWheel;
import mobi.sr.game.car.physics.part.SimpleEngine;
import mobi.sr.game.car.physics.part.Suspension;
import mobi.sr.game.car.physics.part.Wheel;
import mobi.sr.game.car.physics.part.engine.TransmissionBlock;
import mobi.sr.game.utils.observer.Observable;
import mobi.sr.game.world.WorldEvent;
import mobi.sr.logic.car.CarConfig;
import mobi.sr.logic.race.behavior.Behavior;
import mobi.sr.logic.race.behavior.RaceEvent;
import net.engio.mbassy.bus.MBassador;

/* JADX INFO: loaded from: classes3.dex */
public abstract class BaseCar extends Observable implements ICar {
    private static final float ACCELERATION_UPDATE_DELAY = 0.05f;
    private float _speed;
    private float accelerationTimer;
    private Behavior behavior;
    private float behaviorTime;
    private boolean burnOut;
    private MBassador<WorldEvent> bus;
    private Camera camera;
    private CarStaticData carStaticData;
    private Chassis chassis;
    private boolean destroyed;
    private float effectDelta;
    private CarEffects effects;
    private SimpleEngine engine;
    private Brake frontBrake;
    private Suspension frontSuspension;
    private Wheel frontWheel;
    private float lastA;
    private float lastSpeed;
    private int odometer;
    private float odometerPosition;
    private Brake rearBrake;
    private Suspension rearSuspension;
    private Wheel rearWheel;
    private boolean staticFilled;
    private boolean updateBehavior;
    private World world;

    public abstract long getCarId();

    protected BaseCar(World world, MBassador<WorldEvent> bus) {
        this.world = null;
        this.chassis = null;
        this.frontWheel = null;
        this.rearWheel = null;
        this.frontBrake = null;
        this.rearBrake = null;
        this.frontSuspension = null;
        this.rearSuspension = null;
        this.engine = null;
        this.camera = null;
        this.odometer = 0;
        this.odometerPosition = 0.0f;
        this.effects = null;
        this.lastSpeed = 0.0f;
        this.lastA = 0.0f;
        this.accelerationTimer = 0.0f;
        this.burnOut = false;
        this._speed = 0.0f;
        this.updateBehavior = false;
        this.behaviorTime = 0.0f;
        this.effectDelta = 0.0f;
        this.behavior = null;
        this.destroyed = false;
        this.staticFilled = false;
        this.carStaticData = new CarStaticData();
        this.world = world;
        this.bus = bus;
    }

    protected BaseCar(World world) {
        this(world, null);
    }

    public MBassador<WorldEvent> getBus() {
        return this.bus;
    }

    @Override // mobi.sr.game.car.physics.ICar
    public void build(ICar car) {
        this.effects = new CarEffects(car);
        this.chassis = new Chassis(this.world, car, this.bus);
        this.frontWheel = new FrontWheel(this.world, car, this.bus);
        this.rearWheel = new RearWheel(this.world, car, this.bus);
        this.frontBrake = new FrontBrake(this.world, car, this.bus);
        this.rearBrake = new RearBrake(this.world, car, this.bus);
        this.frontSuspension = new FrontSuspension(this.world, car, this.bus);
        this.rearSuspension = new RearSuspension(this.world, car, this.bus);
        this.engine = new SimpleEngine(this.world, car, this.bus);
        this.camera = new Camera(this.world, car, this.bus);
        this.engine.init(car);
    }

    @Override // mobi.sr.game.car.physics.ICar
    public void updateConfig(CarConfig config) {
        this.chassis.savePosition();
        this.frontWheel.savePosition();
        this.rearWheel.savePosition();
        this.frontBrake.savePosition();
        this.rearBrake.savePosition();
        this.frontSuspension.savePosition();
        this.rearSuspension.savePosition();
        this.camera.savePosition();
        destroy();
        this.chassis.updatePhysics(config);
        this.frontWheel.updatePhysics(config);
        this.rearWheel.updatePhysics(config);
        this.frontBrake.updatePhysics(config);
        this.rearBrake.updatePhysics(config);
        this.frontSuspension.updatePhysics(config);
        this.rearSuspension.updatePhysics(config);
        this.engine.updatePhysics(config);
        this.camera.updatePhysics(config);
        this.destroyed = false;
        this.chassis.restorePosition();
        this.frontWheel.restorePosition();
        this.rearWheel.restorePosition();
        this.frontBrake.restorePosition();
        this.rearBrake.restorePosition();
        this.frontSuspension.restorePosition();
        this.rearSuspension.restorePosition();
        this.camera.restorePosition();
        this.odometerPosition = getChassis().getPosition().x;
        fillStaticData();
    }

    @Override // mobi.sr.game.car.physics.ICar
    public void updateConfig(CarConfig config, Vector2 position) {
        destroy();
        this.chassis.updatePhysics(config);
        this.frontWheel.updatePhysics(config);
        this.rearWheel.updatePhysics(config);
        this.frontBrake.updatePhysics(config);
        this.rearBrake.updatePhysics(config);
        this.frontSuspension.updatePhysics(config);
        this.rearSuspension.updatePhysics(config);
        this.engine.updatePhysics(config);
        this.camera.updatePhysics(config);
        this.destroyed = false;
        this.frontWheel.updateBrakeForces();
        this.rearWheel.updateBrakeForces();
        translate(position);
        this.odometerPosition = getChassis().getPosition().x;
        fillStaticData();
    }

    @Override // mobi.sr.game.car.physics.ICar
    public void refillStaticData() {
        this.staticFilled = false;
    }

    private void fillStaticData() {
        this.carStaticData.getChassis().chassisWidth = this.chassis.getChassisWidth();
        this.carStaticData.getFrontWheel().diskSize = this.frontWheel.getDiskSize();
        this.carStaticData.getFrontWheel().diskRadius = this.frontWheel.getDiskRadius();
        this.carStaticData.getFrontWheel().tiresHeight = this.frontWheel.getTiresHeight();
        this.carStaticData.getFrontWheel().rimSize = this.frontWheel.getRimSize();
        this.carStaticData.getFrontWheel().razval = this.frontWheel.getRazval();
        this.carStaticData.getFrontWheel().totalWheelRadius = this.frontWheel.getTotalWheelRadius();
        this.carStaticData.getFrontWheel().isTires = this.frontWheel.isTires();
        this.carStaticData.getRearWheel().diskSize = this.rearWheel.getDiskSize();
        this.carStaticData.getRearWheel().diskRadius = this.rearWheel.getDiskRadius();
        this.carStaticData.getRearWheel().tiresHeight = this.rearWheel.getTiresHeight();
        this.carStaticData.getRearWheel().rimSize = this.rearWheel.getRimSize();
        this.carStaticData.getRearWheel().razval = this.rearWheel.getRazval();
        this.carStaticData.getRearWheel().totalWheelRadius = this.rearWheel.getTotalWheelRadius();
        this.carStaticData.getRearWheel().isTires = this.rearWheel.isTires();
        this.carStaticData.getFrontSuspension().cylinderWidth = this.frontSuspension.getCylinderWidth();
        this.carStaticData.getFrontSuspension().cylinderHeight = this.frontSuspension.getCylinderHeight();
        this.carStaticData.getFrontSuspension().pistonWidth = this.frontSuspension.getPistonWidth();
        this.carStaticData.getFrontSuspension().pistonHeight = this.frontSuspension.getPistonHeight();
        this.carStaticData.getFrontSuspension().hubRadius = this.frontSuspension.getHubRadius();
        this.carStaticData.getRearSuspension().cylinderWidth = this.rearSuspension.getCylinderWidth();
        this.carStaticData.getRearSuspension().cylinderHeight = this.rearSuspension.getCylinderHeight();
        this.carStaticData.getRearSuspension().pistonWidth = this.rearSuspension.getPistonWidth();
        this.carStaticData.getRearSuspension().pistonHeight = this.rearSuspension.getPistonHeight();
        this.carStaticData.getRearSuspension().hubRadius = this.rearSuspension.getHubRadius();
        this.carStaticData.getFrontBrake().brakeRadius = this.frontBrake.getBrakeRadius();
        this.carStaticData.getFrontBrake().supportWidth = this.frontBrake.getSupportWidth();
        this.carStaticData.getFrontBrake().brakeType = this.frontBrake.getBrakeType();
        this.carStaticData.getFrontBrake().supportAlign = this.frontBrake.getSupportAlign();
        this.carStaticData.getRearBrake().brakeRadius = this.rearBrake.getBrakeRadius();
        this.carStaticData.getRearBrake().supportWidth = this.rearBrake.getSupportWidth();
        this.carStaticData.getRearBrake().brakeType = this.rearBrake.getBrakeType();
        this.carStaticData.getRearBrake().supportAlign = this.rearBrake.getSupportAlign();
        this.carStaticData.getEngine().turboActive_1 = this.engine.getTurboBlock1().isActive();
        this.carStaticData.getEngine().turboActive_2 = this.engine.getTurboBlock2().isActive();
        this.carStaticData.getEngine().cutOffDownRpm = this.engine.getCutOffDownRpm();
        this.carStaticData.getEngine().cutOffRpm = this.engine.getCutOffRpm();
        this.carStaticData.getEngine().maxPsi_1 = this.engine.getTurboBlock1().getMaxPsi();
        this.carStaticData.getEngine().maxPsi_2 = this.engine.getTurboBlock2().getMaxPsi();
        this.carStaticData.getEngine().idleRpm = this.engine.getIdlingRpm();
        this.carStaticData.getEngine().maxHp = this.engine.getMaxHp();
        this.carStaticData.getEngine().maxTemperature = this.engine.getTermostat().getMaxTemperature();
        this.carStaticData.getEngine().gearsCount = this.engine.getTransmissionBlock().getGearsCount();
        this.carStaticData.getEngine().yellowZone = this.engine.getYellowZone();
        this.carStaticData.getEngine().greenZone = this.engine.getGreenZone();
        this.carStaticData.getEngine().redZone = this.engine.getRedZone();
        this.carStaticData.getEngine().frontTraction = this.engine.getFrontTraction();
        this.carStaticData.getEngine().rearTraction = this.engine.getRearTraction();
        refillStaticData();
    }

    public void destroy() {
        this.destroyed = true;
        this.effects.destroy(getWorld());
        this.frontSuspension.destroy(getWorld());
        this.frontBrake.destroy(getWorld());
        this.frontWheel.destroy(getWorld());
        this.rearSuspension.destroy(getWorld());
        this.rearBrake.destroy(getWorld());
        this.rearWheel.destroy(getWorld());
        this.camera.destroy(getWorld());
        this.chassis.destroy(getWorld());
        this.engine.destroy(getWorld());
    }

    @Override // mobi.sr.game.car.physics.ICar
    public boolean isDestroyed() {
        return this.destroyed;
    }

    @Override // mobi.sr.game.car.physics.ICar
    public Vector2 getPosition() {
        return this.chassis.getPosition();
    }

    private void updateAcceleration(float delta) {
        this.accelerationTimer += delta;
        float speedX = this.chassis.getLinearVelocity().x;
        float acc = (speedX - this.lastSpeed) / delta;
        this.lastA = acc;
        this.lastSpeed = speedX;
        if (this.accelerationTimer >= 0.05f) {
            this.accelerationTimer = 0.0f;
            this._speed = getPhysicsSpeed();
        }
    }

    @Override // mobi.sr.game.car.physics.ICar
    public float getAcceleration() {
        return this.lastA;
    }

    @Override // mobi.sr.game.car.physics.ICar
    public Vector2 getLinearVelocity() {
        return this.chassis.getLinearVelocity();
    }

    @Override // mobi.sr.game.car.physics.ICar
    public float getAngularVelocity() {
        return this.chassis.getAngularVelocity();
    }

    @Override // mobi.sr.game.car.physics.ICar
    public float getRotation() {
        return this.chassis.getRotation();
    }

    @Override // mobi.sr.game.car.physics.ICar
    public float getSpeed() {
        return this._speed;
    }

    @Override // mobi.sr.game.car.physics.ICar
    public CarEffects getEffects() {
        return this.effects;
    }

    @Override // mobi.sr.game.car.physics.ICar
    public void update(float delta) {
        this.frontWheel.getEffects().update(delta);
        this.rearWheel.getEffects().update(delta);
        updateOdometer();
        this.effects.update(delta);
        updateBurnOutMode();
        if (isBroken()) {
            brake(1.0f);
        }
    }

    @Override // mobi.sr.game.car.physics.ICar
    public void updateEvents(long time) {
    }

    @Override // mobi.sr.game.car.physics.ICar
    public float getPhysicsSpeed() {
        return this.chassis.getChassisSpeed();
    }

    @Override // mobi.sr.game.car.physics.ICar
    public void updatePhysics(float delta) {
        this.engine.stateUpdate(delta);
    }

    @Override // mobi.sr.game.car.physics.ICar
    public void updatePhysicsParts(float delta) {
        this.chassis.update(delta);
        this.frontWheel.update(delta);
        this.rearWheel.update(delta);
        this.frontSuspension.update(delta);
        this.rearSuspension.update(delta);
        this.frontBrake.update(delta);
        this.rearBrake.update(delta);
        this.engine.update(delta);
        updateAcceleration(delta);
        this.camera.update(delta);
        if (this.updateBehavior && this.behavior != null) {
            this.behaviorTime += delta;
            checkBehavior(this.behaviorTime, delta);
        }
    }

    @Override // mobi.sr.game.car.physics.ICar
    public void translate(Vector2 position) {
        float offset = Math.max(this.frontWheel.getTotalWheelRadius(), this.rearWheel.getTotalWheelRadius()) + 0.05f;
        Vector2 position2 = position.cpy().add(0.0f, offset);
        this.chassis.translate(position2);
        this.frontWheel.translate(position2);
        this.rearWheel.translate(position2);
        this.frontSuspension.translate(position2);
        this.rearSuspension.translate(position2);
        this.frontBrake.translate(position2);
        this.rearBrake.translate(position2);
        this.camera.translate(position2);
    }

    @Override // mobi.sr.game.car.physics.ICar
    public void updateOdometer() {
        if (this.frontWheel.isRotating() || this.rearWheel.isRotating()) {
            float distance = Math.abs(this.chassis.getPosition().x - this.odometerPosition);
            if (distance > 1.0f) {
                this.odometer++;
                this.odometerPosition = this.chassis.getPosition().x;
            }
        }
    }

    @Override // mobi.sr.game.car.physics.ICar
    public void updateBurnOutMode() {
        if (isBraking() && isAccelerate() && getCurrentGear() == 1 && getSpeed() <= 10.0f) {
            this.burnOut = true;
        }
        if (!isBraking()) {
            this.burnOut = false;
        }
        if (this.burnOut) {
            if (getEngine().getRearTraction() >= getEngine().getFrontTraction()) {
                getRearWheel().burnOutMode(true);
                getFrontWheel().setBurnOutTorqueLock(true);
            } else {
                getFrontWheel().burnOutMode(true);
                getRearWheel().setBurnOutTorqueLock(true);
            }
            getChassis().dampSpeed();
            return;
        }
        getFrontWheel().burnOutMode(false);
        getRearWheel().burnOutMode(false);
        getFrontWheel().setBurnOutTorqueLock(false);
        getRearWheel().setBurnOutTorqueLock(false);
    }

    @Override // mobi.sr.game.car.physics.ICar
    public void checkBehavior(float time, float delta) {
        List<RaceEvent> events = this.behavior.checkEvent(time);
        if (events != null && !events.isEmpty()) {
            for (RaceEvent event : events) {
                applyEvent(event);
            }
        }
    }

    private void applyEvent(RaceEvent event) {
        switch (event) {
            case GAS_DOWN:
                accelerate(1.0f);
                break;
            case GAS_UP:
                accelerate(0.0f);
                break;
            case BRAKE_DOWN:
                brake(1.0f);
                break;
            case BRAKE_UP:
                brake(0.0f);
                break;
            case CLUTCH_DOWN:
                setClutch(true);
                break;
            case CLUTCH_UP:
                setClutch(false);
                break;
            case SHIFT_DOWN:
                shiftDown();
                break;
            case SHIFT_UP:
                shiftUp();
                break;
        }
    }

    public World getWorld() {
        return this.world;
    }

    @Override // mobi.sr.game.car.physics.ICar
    public IChassis getChassis() {
        return this.chassis;
    }

    @Override // mobi.sr.game.car.physics.ICar
    public IWheel getFrontWheel() {
        return this.frontWheel;
    }

    @Override // mobi.sr.game.car.physics.ICar
    public IWheel getRearWheel() {
        return this.rearWheel;
    }

    @Override // mobi.sr.game.car.physics.ICar
    public IEngine getEngine() {
        return this.engine;
    }

    @Override // mobi.sr.game.car.physics.ICar
    public ISuspension getFrontSuspension() {
        return this.frontSuspension;
    }

    @Override // mobi.sr.game.car.physics.ICar
    public ISuspension getRearSuspension() {
        return this.rearSuspension;
    }

    @Override // mobi.sr.game.car.physics.ICar
    public IBrake getFrontBrake() {
        return this.frontBrake;
    }

    @Override // mobi.sr.game.car.physics.ICar
    public IBrake getRearBrake() {
        return this.rearBrake;
    }

    @Override // mobi.sr.game.car.physics.ICar
    public ICamera getCamera() {
        return this.camera;
    }

    @Override // mobi.sr.game.car.physics.ICar
    public float getTotalMass() {
        return this.chassis.getMass() + this.frontWheel.getMass() + this.rearWheel.getMass();
    }

    @Override // mobi.sr.game.car.physics.ICar
    public boolean isBroken() {
        return getFrontWheel().isBroken() || getRearWheel().isBroken() || getEngine().isBroken();
    }

    @Override // mobi.sr.game.car.physics.ICar
    public int getOdometer() {
        return this.odometer;
    }

    @Override // mobi.sr.game.car.physics.ICar
    public void setOdometer(int odometer) {
        this.odometer = odometer;
    }

    @Override // mobi.sr.game.car.physics.ICar
    public boolean isBurnOut() {
        return this.burnOut;
    }

    @Override // mobi.sr.game.car.physics.ICar
    public void setBehavior(Behavior behavior) {
        if (behavior == null) {
            this.behavior = null;
            setTransmissionMode(TransmissionBlock.TransmissionMode.AUTOMAT);
        } else {
            this.behavior = behavior.getCopy();
            setTransmissionMode(TransmissionBlock.TransmissionMode.getById(this.behavior.getTransmissionType()));
        }
        this.updateBehavior = false;
        this.behaviorTime = 0.0f;
    }

    @Override // mobi.sr.game.car.physics.ICar
    public void startBehaviorUpdate() {
        this.updateBehavior = true;
        this.behaviorTime = 0.0f;
        if (this.behavior != null) {
            if (getEngine().getRearTraction() >= getEngine().getFrontTraction()) {
                getRearWheel().setTemperature(this.behavior.getTiresHeat());
            } else {
                getFrontWheel().setTemperature(this.behavior.getTiresHeat());
            }
            if (this.behavior.getFrontTiresHeat() > 0.0f || this.behavior.getRearTiresHeat() > 0.0f) {
                getFrontWheel().setTemperature(this.behavior.getFrontTiresHeat());
                getRearWheel().setTemperature(this.behavior.getRearTiresHeat());
            }
            if (this.behavior.getStartRpm() > 0) {
                getEngine().setRpm(this.behavior.getStartRpm());
            }
        }
    }

    @Override // mobi.sr.game.car.physics.ICar
    public void updateBehaviorRpm() {
        if (this.behavior != null && this.behavior.getStartRpm() > 0) {
            getEngine().setRpm(this.behavior.getStartRpm());
        }
    }

    @Override // mobi.sr.game.car.physics.ICar
    public void stopBehaviorUpdate() {
        this.updateBehavior = false;
        this.behaviorTime = 0.0f;
    }

    @Override // mobi.sr.game.car.physics.ICar
    public float getMaxTiresTemperature() {
        if (this.behavior == null) {
            return 0.2f;
        }
        return this.behavior.getTiresHeat();
    }

    public void fill(WorldCarData carData) {
        carData.carId = getCarId();
        if (!this.staticFilled) {
            carData.carStaticData = this.carStaticData;
            this.staticFilled = true;
        }
        carData.chassisBodyPosition = notNullVector(this.chassis.getPosition());
        carData.chassisBodyOrientation = notNullVector(this.chassis.getOrientation());
        carData.chassisBodyRotation = this.chassis.getRotation();
        carData.chassisAngularVelocity = this.chassis.getAngularVelocity();
        carData.chassisLinearVelocity = this.chassis.getLinearVelocity();
        carData.chassisSpeed = this.chassis.getChassisSpeed();
        carData.frontWheelBodyPosition = notNullVector(this.frontWheel.getPosition());
        carData.frontWheelBodyRotation = this.frontWheel.getRotation();
        carData.frontWheelAngularVelocity = this.frontWheel.getAngularVelocity();
        carData.frontWheelLinearVelocity = this.frontWheel.getLinearVelocity();
        carData.frontWheelDiskAlpha = this.frontWheel.getDiskAlpha();
        carData.frontWheelBlurAlpha = this.frontWheel.getBlurAlpha();
        carData.frontWheelSmokeAlpha = this.frontWheel.getSmokeAlpha();
        carData.rearWheelBodyPosition = notNullVector(this.rearWheel.getPosition());
        carData.rearWheelBodyRotation = this.rearWheel.getRotation();
        carData.rearWheelAngularVelocity = this.rearWheel.getAngularVelocity();
        carData.rearWheelLinearVelocity = this.rearWheel.getLinearVelocity();
        carData.rearWheelDiskAlpha = this.rearWheel.getDiskAlpha();
        carData.rearWheelBlurAlpha = this.rearWheel.getBlurAlpha();
        carData.rearWheelSmokeAlpha = this.rearWheel.getSmokeAlpha();
        carData.frontBrakeBodyPosition = notNullVector(this.frontBrake.getPosition());
        carData.frontBrakeBodyRotation = this.frontBrake.getRotation();
        carData.frontBrakeSupportBodyPosition = notNullVector(this.frontBrake.getSupportPosition());
        carData.frontBrakeSupportBodyRotation = this.frontBrake.getSupportRotation();
        carData.rearBrakeBodyPosition = notNullVector(this.rearBrake.getPosition());
        carData.rearBrakeBodyRotation = this.rearBrake.getRotation();
        carData.rearBrakeSupportBodyPosition = notNullVector(this.rearBrake.getSupportPosition());
        carData.rearBrakeSupportBodyRotation = this.rearBrake.getSupportRotation();
        carData.frontSuspensionHubPosition = notNullVector(this.frontSuspension.getHubPosition());
        carData.frontSuspensionPistonPosition = notNullVector(this.frontSuspension.getPistonPosition());
        carData.frontSuspensionCylinderPosition = notNullVector(this.frontSuspension.getCylinderPosition());
        carData.frontSuspensionHubRotation = this.frontSuspension.getHubRotation();
        carData.frontSuspensionPistonRotation = this.frontSuspension.getPistonRotation();
        carData.frontSuspensionCylinderRotation = this.frontSuspension.getCylinderRotation();
        carData.rearSuspensionHubPosition = notNullVector(this.rearSuspension.getHubPosition());
        carData.rearSuspensionPistonPosition = notNullVector(this.rearSuspension.getPistonPosition());
        carData.rearSuspensionCylinderPosition = notNullVector(this.rearSuspension.getCylinderPosition());
        carData.rearSuspensionHubRotation = this.rearSuspension.getHubRotation();
        carData.rearSuspensionPistonRotation = this.rearSuspension.getPistonRotation();
        carData.rearSuspensionCylinderRotation = this.rearSuspension.getCylinderRotation();
        carData.cameraPosition = notNullVector(this.camera.getPosition());
        carData.frontWheelTemperature = this.frontWheel.getTemperature();
        carData.rearWheelTemperature = this.rearWheel.getTemperature();
        carData.engineTemperature = this.engine.getTermostat().getTemperature();
        carData.frontBrakeTemperature = this.frontBrake.getTemperature();
        carData.rearBrakeTemperature = this.rearBrake.getTemperature();
        carData.acceleration = getAcceleration();
        carData.clutch = isClutch();
        carData.neutral = isNeutral();
        carData.accelerate = isAccelerate();
        carData.frontHandBraking = this.frontBrake.isHandBrake();
        carData.frontBraking = this.frontBrake.isBraking();
        carData.rearHandBraking = this.rearBrake.isHandBrake();
        carData.rearBraking = this.rearBrake.isBraking();
        carData.broken = this.engine.isBroken();
        carData.frontWheelBroken = this.frontWheel.isBroken();
        carData.rearWheelBroken = this.rearWheel.isBroken();
        carData.frontWheelTiresDestroyed = this.frontWheel.isTiresDestroyed();
        carData.rearWheelTiresDestroyed = this.rearWheel.isTiresDestroyed();
        carData.turnedOver = isTurnedOver();
        carData.destroyed = isDestroyed();
        carData.burnOut = isBurnOut();
        carData.frontWheelBurnOut = this.frontWheel.isBurnOut();
        carData.rearWheelBurnOut = this.rearWheel.isBurnOut();
        carData.currentGear = getCurrentGear();
        carData.cutOff = this.engine.getEngineBlock().isCutOff();
        carData.damaged = this.engine.getEngineBlock().isDamaged();
        carData.overheated = this.engine.getEngineBlock().isOverheated();
        carData.shifting = this.engine.getTransmissionBlock().isShifting();
        carData.rpm = this.engine.getRpm();
        carData.engineRpm = this.engine.getEngineRpm();
        carData.speed = this.engine.getSpeed();
        carData.turboPsi1 = this.engine.getTurboBlock1().getPsi();
        carData.turboPsi2 = this.engine.getTurboBlock2().getPsi();
        carData.speedFromFrontWheel = this.engine.getSpeedFromFrontWheel();
        carData.speedFromRearWheel = this.engine.getSpeedFromRearWheel();
        carData.frontWheelSliping = this.frontWheel.isSliping();
        carData.rearWheelSliping = this.rearWheel.isSliping();
        carData.esp = this.frontWheel.isEsp() || this.rearWheel.isEsp();
        carData.engineStarted = this.engine.isStarted();
        carData.lastTorque = this.engine.getLastTorque();
        carData.onRollers = this.frontWheel.isOnRollers() && this.rearWheel.isOnRollers();
        carData.currentGearLength = this.engine.getTransmissionBlock().getGearLength(this.engine.getCurrentGear());
        carData.onGround = this.frontWheel.isOnGround() && this.rearWheel.isOnGround();
        carData.maxTiresTemperature = getMaxTiresTemperature();
        carData.effects.clear();
        ObjectMap.Values<WorldCarEffectData> it = getEffects().getEffectDataMap().values().iterator();
        while (it.hasNext()) {
            WorldCarEffectData effectData = it.next();
            carData.effects.add(effectData.copy());
        }
    }

    private Vector2 notNullVector(Vector2 src) {
        return src == null ? Vector2.Zero.cpy() : src;
    }

    @Override // mobi.sr.game.car.physics.ICar
    public WorldCarData getCarDataSource() {
        return null;
    }
}
