package mobi.sr.game.car.physics;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.locks.ReentrantLock;
import mobi.sr.common.proto.compiled.CarDataContainer;
import mobi.sr.game.car.effects.WorldCarEffectData;
import mobi.sr.game.car.physics.data.WorldCarControl;
import mobi.sr.game.car.physics.data.WorldCarData;
import mobi.sr.game.car.physics.part.engine.EngineState;
import mobi.sr.game.car.physics.part.engine.TransmissionBlock;
import mobi.sr.game.event.WorldCarEvent;
import mobi.sr.game.world.WorldEvent;
import mobi.sr.game.world.WorldManager;
import mobi.sr.logic.car.CarConfig;
import mobi.sr.logic.race.behavior.Behavior;
import net.engio.mbassy.bus.MBassador;
import net.engio.mbassy.listener.Handler;

/* JADX INFO: loaded from: classes.dex */
public class LocalCarObject extends CarObject {
    public static final float INTERPOLATION_COEFFICIENT = 0.41250002f;
    private MBassador destBus;
    private volatile boolean disposed;
    private MBassador<WorldEvent> sourceBus;
    private CarObject wrapped;
    private float interpolationTimer = 0.0f;
    private float interpolation = 1.0f;
    private Queue<WorldEvent> eventQueue = new ConcurrentLinkedQueue();
    private Queue<WorldCarControl> controlQueue = new ConcurrentLinkedQueue();
    private boolean staticUpdated = false;
    private WorldCarData worldCarData = new WorldCarData();
    private LocalCarControl localCarControl = new LocalCarControl(this);

    public LocalCarObject(MBassador<WorldEvent> sourceBus, MBassador destBus, CarObject carObject) {
        this.wrapped = carObject;
        this.sourceBus = sourceBus;
        this.destBus = destBus;
        this.pid = this.wrapped.pid;
        if (sourceBus != null) {
            sourceBus.subscribe(this);
        }
    }

    @Override // mobi.sr.game.car.physics.CarObject
    public CarObject getWrapped() {
        return this.wrapped != null ? this.wrapped : this;
    }

    @Override // mobi.sr.game.world.WorldObject
    public CarData getData() {
        return this.worldCarData;
    }

    @Override // mobi.sr.game.world.WorldObject
    public CarControl getControl() {
        return this.localCarControl;
    }

    @Override // mobi.sr.game.world.WorldObject
    public void update(float delta) {
        ReentrantLock lock = WorldManager.getInstance().getLock();
        lock.lock();
        try {
            this.interpolationTimer += delta;
            if (this.interpolationTimer > 1.0f) {
                this.interpolation = 0.41250002f;
            } else {
                this.interpolationTimer += delta;
            }
            copy(this.wrapped.getData());
            for (WorldEvent event : this.wrapped.getData().getEvents()) {
                this.eventQueue.offer(event);
            }
            this.wrapped.getData().getEvents().clear();
            fireEvents();
            processControlEvents();
        } finally {
            lock.unlock();
        }
    }

    @Override // mobi.sr.game.car.physics.CarObject
    public String getPid() {
        return this.wrapped.getPid();
    }

    @Override // mobi.sr.game.world.WorldObject
    public boolean isCreated() {
        return this.wrapped.isCreated() && this.worldCarData.carStaticData != null && this.worldCarData.carStaticData.getChassis().chassisWidth > 0.0f;
    }

    @Override // mobi.sr.game.world.WorldObject
    public boolean isDestroyed() {
        return this.wrapped.isDestroyed();
    }

    @Handler
    public void handleWorldEvent(WorldCarEvent event) {
        if (!getPid().isEmpty() && event.getPid().equals(getPid())) {
            this.eventQueue.offer(event);
        }
    }

    @Override // mobi.sr.game.car.physics.CarObject, com.badlogic.gdx.utils.Disposable
    public void dispose() {
        if (!this.disposed) {
            this.disposed = true;
            if (this.sourceBus != null) {
                this.sourceBus.unsubscribe(this);
            }
            this.eventQueue.clear();
            this.manager.destroyCar(this.wrapped);
            this.wrapped = null;
            this.sourceBus = null;
            this.destBus = null;
        }
    }

    private void setStaticUpdated(boolean staticUpdated) {
        this.staticUpdated = staticUpdated;
        this.interpolation = 1.0f;
        this.interpolationTimer = 0.0f;
    }

    private void fireEvents() {
        while (this.eventQueue.peek() != null) {
            WorldEvent event = this.eventQueue.poll();
            this.destBus.post(event).asynchronously();
        }
    }

    private void copy(CarData carData) {
        if (!this.staticUpdated && this.wrapped.isCreated()) {
            this.worldCarData.carStaticData = CarStaticData.newInstance(carData.getStaticData().toProto());
            this.staticUpdated = true;
        }
        this.worldCarData.carId = carData.getCarId();
        interpolate(this.worldCarData.frontBrakeBodyPosition, carData.getFrontBrakeBodyPosition());
        this.worldCarData.frontBrakeBodyRotation = carData.getFrontBrakeBodyRotation();
        interpolate(this.worldCarData.frontBrakeSupportBodyPosition, carData.getFrontBrakeSupportBodyPosition());
        this.worldCarData.frontBrakeSupportBodyRotation = carData.getFrontBrakeSupportBodyRotation();
        interpolate(this.worldCarData.rearBrakeBodyPosition, carData.getRearBrakeBodyPosition());
        this.worldCarData.rearBrakeBodyRotation = carData.getRearBrakeBodyRotation();
        interpolate(this.worldCarData.rearBrakeSupportBodyPosition, carData.getRearBrakeSupportBodyPosition());
        this.worldCarData.rearBrakeSupportBodyRotation = carData.getRearBrakeSupportBodyRotation();
        interpolate(this.worldCarData.chassisBodyPosition, carData.getChassisBodyPosition());
        interpolate(this.worldCarData.chassisBodyOrientation, carData.getChassisBodyOrientation());
        interpolate(this.worldCarData.chassisLinearVelocity, carData.getChassisLinearVelocity());
        this.worldCarData.chassisAngularVelocity = carData.getChassisAngularVelocity();
        this.worldCarData.chassisBodyRotation = carData.getChassisBodyRotation();
        this.worldCarData.chassisSpeed = carData.getChassisSpeed();
        interpolate(this.worldCarData.frontSuspensionCylinderPosition, carData.getFrontSuspensionCylinderPosition());
        interpolate(this.worldCarData.frontSuspensionPistonPosition, carData.getFrontSuspensionPistonPosition());
        interpolate(this.worldCarData.frontSuspensionHubPosition, carData.getFrontSuspensionHubPosition());
        this.worldCarData.frontSuspensionCylinderRotation = carData.getFrontSuspensionCylinderRotation();
        this.worldCarData.frontSuspensionPistonRotation = carData.getFrontSuspensionPistonRotation();
        this.worldCarData.frontSuspensionHubRotation = carData.getFrontSuspensionHubRotation();
        interpolate(this.worldCarData.rearSuspensionCylinderPosition, carData.getRearSuspensionCylinderPosition());
        interpolate(this.worldCarData.rearSuspensionPistonPosition, carData.getRearSuspensionPistonPosition());
        interpolate(this.worldCarData.rearSuspensionHubPosition, carData.getRearSuspensionHubPosition());
        this.worldCarData.rearSuspensionCylinderRotation = carData.getRearSuspensionCylinderRotation();
        this.worldCarData.rearSuspensionPistonRotation = carData.getRearSuspensionPistonRotation();
        this.worldCarData.rearSuspensionHubRotation = carData.getRearSuspensionHubRotation();
        interpolate(this.worldCarData.frontWheelBodyPosition, carData.getFrontWheelBodyPosition());
        interpolate(this.worldCarData.frontWheelLinearVelocity, carData.getFrontWheelLinearVelocity());
        this.worldCarData.frontWheelAngularVelocity = carData.getFrontWheelAngularVelocity();
        this.worldCarData.frontWheelBodyRotation = carData.getFrontWheelBodyRotation();
        this.worldCarData.frontWheelDiskAlpha = carData.getFrontWheelDiskAlpha();
        this.worldCarData.frontWheelBlurAlpha = carData.getFrontWheelBlurAlpha();
        this.worldCarData.frontWheelSmokeAlpha = carData.getFrontWheelSmokeAlpha();
        interpolate(this.worldCarData.rearWheelBodyPosition, carData.getRearWheelBodyPosition());
        interpolate(this.worldCarData.rearWheelLinearVelocity, carData.getRearWheelLinearVelocity());
        this.worldCarData.rearWheelAngularVelocity = carData.getRearWheelAngularVelocity();
        this.worldCarData.rearWheelBodyRotation = carData.getRearWheelBodyRotation();
        this.worldCarData.rearWheelDiskAlpha = carData.getRearWheelDiskAlpha();
        this.worldCarData.rearWheelBlurAlpha = carData.getRearWheelBlurAlpha();
        this.worldCarData.rearWheelSmokeAlpha = carData.getRearWheelSmokeAlpha();
        interpolate(this.worldCarData.cameraPosition, carData.getCameraPosition());
        this.worldCarData.frontWheelTemperature = carData.getFrontWheelTemperature();
        this.worldCarData.rearWheelTemperature = carData.getRearWheelTemperature();
        this.worldCarData.engineTemperature = carData.getEngineTemperature();
        this.worldCarData.frontBrakeTemperature = carData.getFrontBrakeTemperature();
        this.worldCarData.rearBrakeTemperature = carData.getRearBrakeTemperature();
        this.worldCarData.acceleration = carData.getAcceleration();
        this.worldCarData.clutch = carData.isClutch();
        this.worldCarData.neutral = carData.isNeutral();
        this.worldCarData.accelerate = carData.isAccelerate();
        this.worldCarData.frontHandBraking = carData.isFrontHandBraking();
        this.worldCarData.frontBraking = carData.isFrontBraking();
        this.worldCarData.rearHandBraking = carData.isRearHandBraking();
        this.worldCarData.rearBraking = carData.isRearBraking();
        this.worldCarData.broken = carData.isBroken();
        this.worldCarData.frontWheelBroken = carData.isFrontWheelBroken();
        this.worldCarData.rearWheelBroken = carData.isRearWheelBroken();
        this.worldCarData.frontWheelTiresDestroyed = carData.isFrontWheelTiresDestroyed();
        this.worldCarData.rearWheelTiresDestroyed = carData.isRearWheelTiresDestroyed();
        this.worldCarData.turnedOver = carData.isTurnedOver();
        this.worldCarData.destroyed = carData.isDestroyed();
        this.worldCarData.burnOut = carData.isBurnOut();
        this.worldCarData.frontWheelBurnOut = carData.isFrontWheelBurnOut();
        this.worldCarData.rearWheelBurnOut = carData.isRearWheelBurnOut();
        this.worldCarData.currentGear = carData.getCurrentGear();
        this.worldCarData.cutOff = carData.isCutOff();
        this.worldCarData.damaged = carData.isDamaged();
        this.worldCarData.overheated = carData.isOverheated();
        this.worldCarData.shifting = carData.isShifting();
        this.worldCarData.rpm = carData.getRpm();
        this.worldCarData.engineRpm = carData.getEngineRpm();
        this.worldCarData.speed = carData.getSpeed();
        this.worldCarData.turboPsi1 = carData.getTurboPsi1();
        this.worldCarData.turboPsi2 = carData.getTurboPsi2();
        this.worldCarData.speedFromFrontWheel = carData.getSpeedFromFrontWheel();
        this.worldCarData.speedFromRearWheel = carData.getSpeedFromRearWheel();
        this.worldCarData.frontWheelSliping = carData.isFrontWheelSliping();
        this.worldCarData.rearWheelSliping = carData.isRearWheelSliping();
        this.worldCarData.esp = carData.isEsp();
        this.worldCarData.engineStarted = carData.isStarted();
        this.worldCarData.lastTorque = carData.getLastTorque();
        this.worldCarData.onRollers = carData.isOnRollers();
        this.worldCarData.currentGearLength = carData.getCurrentGearLength();
        this.worldCarData.onGround = carData.isOnGround();
        this.worldCarData.maxTiresTemperature = carData.getMaxTiresTemperature();
        this.worldCarData.effects.clear();
        this.worldCarData.effects.addAll(carData.getEffects());
        Vector2 delta = new Vector2(carData.getChassisBodyPosition().x - this.worldCarData.chassisBodyPosition.x, carData.getChassisBodyPosition().y - this.worldCarData.chassisBodyPosition.y);
        for (WorldCarEffectData effectData : this.worldCarData.effects) {
            effectData.position.sub(delta);
        }
    }

    private Vector2 interpolate(Vector2 from, Vector2 to) {
        from.x += (to.x - from.x) * this.interpolation;
        from.y += (to.y - from.y) * this.interpolation;
        return from;
    }

    private float interpolate(float from, float to) {
        return from + ((to - from) * this.interpolation);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void processControlEvents() {
        if (isCreated()) {
            while (this.controlQueue.peek() != null) {
                WorldCarControl control = this.controlQueue.poll();
                applyControlEvent(control);
            }
        }
    }

    private void applyControlEvent(WorldCarControl control) {
        CarDataContainer.CarControlProto.CarControlType type = control.getType();
        CarControl cc = this.wrapped.getControl();
        switch (type) {
            case STOP:
                cc.stop();
                break;
            case BRAKE:
                cc.brake(control.getValue());
                break;
            case SHIFT_UP:
                cc.shiftUp();
                break;
            case SHIFT_DOWN:
                cc.shiftDown();
                break;
            case TRANSLATE:
                cc.translate(control.getPosition());
                break;
            case ACCELERATE:
                cc.accelerate(control.getValue());
                break;
            case SET_CLUTCH:
                cc.setClutch(control.isValue());
                break;
            case SET_HEATTED:
                cc.setHeated(control.isValue());
                break;
            case SET_NEUTRAL:
                cc.setNeutral();
                break;
            case STOP_ENGINE:
                cc.stopEngine();
                break;
            case MOVE_FORWARD:
                cc.moveForward();
                break;
            case SET_BEHAVIOR:
                cc.setBehavior(control.getBehavior());
                break;
            case SET_ODOMETER:
                cc.setOdometer((int) control.getValue());
                break;
            case START_ENGINE:
                cc.startEngine();
                break;
            case MOVE_BACKWARD:
                cc.moveBackward();
                break;
            case UPDATE_BORDER:
                cc.updateBorder(control.getPoints(), control.isForce());
                break;
            case UPDATE_CONFIG:
                cc.updateConfig(control.getConfig(), control.getPosition());
                setStaticUpdated(false);
                break;
            case LOCK_TIRES_TEMP:
                cc.lockTiresTemp(control.isValue());
                break;
            case LOCK_DESTROY_TIRES:
                cc.lockDestroyTires(control.isValue());
                break;
            case SET_CURRENT_GEAR:
                cc.setCurrentGear((int) control.getValue());
                break;
            case SET_HAND_BRAKING:
                cc.setHandBraking(control.isValue());
                break;
            case POST_STARTED_EVENT:
                cc.postStartedEvent();
                break;
            case CHANGE_ENGINE_STATE:
                cc.changeEngineState(EngineState.values()[(int) control.getValue()]);
                break;
            case UPDATE_BEHAVIOR_RPM:
                cc.updateBehaviorRpm();
                break;
            case SET_TRANSMISSON_MODE:
                cc.setTransmissionMode(TransmissionBlock.TransmissionMode.values()[(int) control.getValue()]);
                break;
            case START_BEHAVIOR_UPDATE:
                cc.startBehaviorUpdate();
                break;
            case SET_REAR_WHEEL_TEMPERATURE:
                cc.setRearWheelTemperature(control.getValue());
                break;
            case SET_FRONT_WHEEL_TEMPERATURE:
                cc.setFrontWheelTemperature(control.getValue());
                break;
            case SET_REAR_WHEEL_TEMPERATURE_LOCKED:
                cc.setRearWheelTemperatureLocked(control.isValue());
                break;
            case SET_FRONT_WHEEL_TEMPERATURE_LOCKED:
                cc.setFrontWheelTemperatureLocked(control.isValue());
                break;
        }
    }

    /* JADX INFO: loaded from: classes3.dex */
    public static class LocalCarControl implements CarControl {
        private LocalCarObject carObject;

        LocalCarControl(LocalCarObject carObject) {
            this.carObject = carObject;
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void startEngine() {
            this.carObject.controlQueue.offer(WorldCarControl.of(CarDataContainer.CarControlProto.CarControlType.START_ENGINE));
            this.carObject.processControlEvents();
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void stopEngine() {
            this.carObject.controlQueue.offer(WorldCarControl.of(CarDataContainer.CarControlProto.CarControlType.STOP_ENGINE));
            this.carObject.processControlEvents();
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void shiftUp() {
            this.carObject.controlQueue.offer(WorldCarControl.of(CarDataContainer.CarControlProto.CarControlType.SHIFT_UP));
            this.carObject.processControlEvents();
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void shiftDown() {
            this.carObject.controlQueue.offer(WorldCarControl.of(CarDataContainer.CarControlProto.CarControlType.SHIFT_DOWN));
            this.carObject.processControlEvents();
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void accelerate(float pressure) {
            this.carObject.controlQueue.offer(WorldCarControl.of(CarDataContainer.CarControlProto.CarControlType.ACCELERATE).setValue(pressure));
            this.carObject.processControlEvents();
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void brake(float pressure) {
            this.carObject.controlQueue.offer(WorldCarControl.of(CarDataContainer.CarControlProto.CarControlType.BRAKE).setValue(pressure));
            this.carObject.processControlEvents();
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void setNeutral() {
            this.carObject.controlQueue.offer(WorldCarControl.of(CarDataContainer.CarControlProto.CarControlType.SET_NEUTRAL));
            this.carObject.processControlEvents();
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void setHeated(boolean heated) {
            this.carObject.controlQueue.offer(WorldCarControl.of(CarDataContainer.CarControlProto.CarControlType.SET_HEATTED).setValue(heated));
            this.carObject.processControlEvents();
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void lockTiresTemp(boolean locked) {
            this.carObject.controlQueue.offer(WorldCarControl.of(CarDataContainer.CarControlProto.CarControlType.LOCK_TIRES_TEMP).setValue(locked));
            this.carObject.processControlEvents();
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void lockDestroyTires(boolean locked) {
            this.carObject.controlQueue.offer(WorldCarControl.of(CarDataContainer.CarControlProto.CarControlType.LOCK_DESTROY_TIRES).setValue(locked));
            this.carObject.processControlEvents();
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void setClutch(boolean clutch) {
            this.carObject.controlQueue.offer(WorldCarControl.of(CarDataContainer.CarControlProto.CarControlType.SET_CLUTCH).setValue(clutch));
            this.carObject.processControlEvents();
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void setHandBraking(boolean handBraking) {
            this.carObject.controlQueue.offer(WorldCarControl.of(CarDataContainer.CarControlProto.CarControlType.SET_HAND_BRAKING).setValue(handBraking));
            this.carObject.processControlEvents();
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void stop() {
            this.carObject.controlQueue.offer(WorldCarControl.of(CarDataContainer.CarControlProto.CarControlType.STOP));
            this.carObject.processControlEvents();
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void stopChassis() {
            this.carObject.controlQueue.offer(WorldCarControl.of(CarDataContainer.CarControlProto.CarControlType.STOP));
            this.carObject.processControlEvents();
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void moveForward() {
            this.carObject.controlQueue.offer(WorldCarControl.of(CarDataContainer.CarControlProto.CarControlType.MOVE_FORWARD));
            this.carObject.processControlEvents();
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void moveBackward() {
            this.carObject.controlQueue.offer(WorldCarControl.of(CarDataContainer.CarControlProto.CarControlType.MOVE_BACKWARD));
            this.carObject.processControlEvents();
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void translate(Vector2 position) {
            this.carObject.controlQueue.offer(WorldCarControl.of(CarDataContainer.CarControlProto.CarControlType.TRANSLATE).setPosition(position.cpy()));
            this.carObject.processControlEvents();
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void setOdometer(int odometer) {
            this.carObject.controlQueue.offer(WorldCarControl.of(CarDataContainer.CarControlProto.CarControlType.SET_ODOMETER).setValue(odometer));
            this.carObject.processControlEvents();
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void setFrontWheelTemperature(float temperature) {
            this.carObject.controlQueue.offer(WorldCarControl.of(CarDataContainer.CarControlProto.CarControlType.SET_FRONT_WHEEL_TEMPERATURE).setValue(temperature));
            this.carObject.processControlEvents();
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void setFrontWheelTemperatureLocked(boolean temperatureLocked) {
            this.carObject.controlQueue.offer(WorldCarControl.of(CarDataContainer.CarControlProto.CarControlType.SET_FRONT_WHEEL_TEMPERATURE_LOCKED).setValue(temperatureLocked));
            this.carObject.processControlEvents();
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void setRearWheelTemperature(float temperature) {
            this.carObject.controlQueue.offer(WorldCarControl.of(CarDataContainer.CarControlProto.CarControlType.SET_REAR_WHEEL_TEMPERATURE).setValue(temperature));
            this.carObject.processControlEvents();
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void setRearWheelTemperatureLocked(boolean temperatureLocked) {
            this.carObject.controlQueue.offer(WorldCarControl.of(CarDataContainer.CarControlProto.CarControlType.SET_REAR_WHEEL_TEMPERATURE_LOCKED).setValue(temperatureLocked));
            this.carObject.processControlEvents();
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void updateConfig(CarConfig config, Vector2 position) {
            if (position == null) {
                position = Vector2.Zero;
            }
            this.carObject.controlQueue.offer(WorldCarControl.of(CarDataContainer.CarControlProto.CarControlType.UPDATE_CONFIG).setConfig(config).setPosition(position.cpy()));
            this.carObject.processControlEvents();
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void updateBorder(Array<Vector2> carBorder, boolean force) {
            this.carObject.controlQueue.offer(WorldCarControl.of(CarDataContainer.CarControlProto.CarControlType.UPDATE_BORDER).setPoints(carBorder).setForce(force));
            this.carObject.processControlEvents();
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void setTransmissionMode(TransmissionBlock.TransmissionMode transmissionMode) {
            this.carObject.controlQueue.offer(WorldCarControl.of(CarDataContainer.CarControlProto.CarControlType.SET_TRANSMISSON_MODE).setValue(transmissionMode));
            this.carObject.processControlEvents();
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void setCurrentGear(int gear) {
            this.carObject.controlQueue.offer(WorldCarControl.of(CarDataContainer.CarControlProto.CarControlType.SET_CURRENT_GEAR).setValue(gear));
            this.carObject.processControlEvents();
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void changeEngineState(EngineState state) {
            this.carObject.controlQueue.offer(WorldCarControl.of(CarDataContainer.CarControlProto.CarControlType.CHANGE_ENGINE_STATE).setValue(state));
            this.carObject.processControlEvents();
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void postStartedEvent() {
            this.carObject.controlQueue.offer(WorldCarControl.of(CarDataContainer.CarControlProto.CarControlType.POST_STARTED_EVENT));
            this.carObject.processControlEvents();
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void updateBehaviorRpm() {
            this.carObject.controlQueue.offer(WorldCarControl.of(CarDataContainer.CarControlProto.CarControlType.UPDATE_BEHAVIOR_RPM));
            this.carObject.processControlEvents();
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void setBehavior(Behavior behavior) {
            this.carObject.controlQueue.offer(WorldCarControl.of(CarDataContainer.CarControlProto.CarControlType.SET_BEHAVIOR).setBehavior(behavior));
            this.carObject.processControlEvents();
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void startBehaviorUpdate() {
            if (this.carObject.wrapped != null) {
                this.carObject.wrapped.getControl().startBehaviorUpdate();
            }
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void refillStaticData() {
            if (this.carObject.wrapped != null) {
                this.carObject.wrapped.getControl().refillStaticData();
            }
        }
    }
}
