package mobi.sr.game.car.physics.data;

import com.badlogic.gdx.math.Vector2;
import java.util.ArrayList;
import java.util.List;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.CarDataContainer;
import mobi.sr.game.car.effects.CarEffectData;
import mobi.sr.game.car.effects.WorldCarEffectData;
import mobi.sr.game.car.physics.CarData;
import mobi.sr.game.car.physics.CarStaticData;
import mobi.sr.game.world.WorldEvent;

/* JADX INFO: loaded from: classes3.dex */
public class WorldCarData implements ProtoConvertor<CarDataContainer.CarDataProto>, CarData {
    public boolean accelerate;
    public float acceleration;
    public boolean broken;
    public boolean burnOut;
    public long carId;
    public float chassisAngularVelocity;
    public float chassisBodyRotation;
    public float chassisSpeed;
    public boolean clutch;
    public int currentGear;
    public float currentGearLength;
    public boolean cutOff;
    public boolean damaged;
    public boolean destroyed;
    public int engineRpm;
    public boolean engineStarted;
    public float engineTemperature;
    public boolean esp;
    public float frontBrakeBodyRotation;
    public float frontBrakeSupportBodyRotation;
    public float frontBrakeTemperature;
    public boolean frontBraking;
    public boolean frontHandBraking;
    public float frontSuspensionCylinderRotation;
    public float frontSuspensionHubRotation;
    public float frontSuspensionPistonRotation;
    public float frontWheelAngularVelocity;
    public float frontWheelBlurAlpha;
    public float frontWheelBodyRotation;
    public boolean frontWheelBroken;
    public boolean frontWheelBurnOut;
    public float frontWheelDiskAlpha;
    public boolean frontWheelSliping;
    public float frontWheelSmokeAlpha;
    public float frontWheelTemperature;
    public boolean frontWheelTiresDestroyed;
    public float lastTorque;
    public float maxTiresTemperature;
    public boolean neutral;
    public boolean onGround;
    public boolean onRollers;
    public boolean overheated;
    public float rearBrakeBodyRotation;
    public float rearBrakeSupportBodyRotation;
    public float rearBrakeTemperature;
    public boolean rearBraking;
    public boolean rearHandBraking;
    public float rearSuspensionCylinderRotation;
    public float rearSuspensionHubRotation;
    public float rearSuspensionPistonRotation;
    public float rearWheelAngularVelocity;
    public float rearWheelBlurAlpha;
    public float rearWheelBodyRotation;
    public boolean rearWheelBroken;
    public boolean rearWheelBurnOut;
    public float rearWheelDiskAlpha;
    public boolean rearWheelSliping;
    public float rearWheelSmokeAlpha;
    public float rearWheelTemperature;
    public boolean rearWheelTiresDestroyed;
    public int rpm;
    public boolean shifting;
    public int speed;
    public float speedFromFrontWheel;
    public float speedFromRearWheel;
    public float turboPsi1;
    public float turboPsi2;
    public boolean turnedOver;
    public static final Vector2 EMPTY_VECTOR = Vector2.Zero.cpy();
    public Vector2 frontBrakeBodyPosition = EMPTY_VECTOR.cpy();
    public Vector2 frontBrakeSupportBodyPosition = EMPTY_VECTOR.cpy();
    public Vector2 rearBrakeBodyPosition = EMPTY_VECTOR.cpy();
    public Vector2 rearBrakeSupportBodyPosition = EMPTY_VECTOR.cpy();
    public Vector2 chassisBodyPosition = EMPTY_VECTOR.cpy();
    public Vector2 chassisBodyOrientation = EMPTY_VECTOR.cpy();
    public Vector2 chassisLinearVelocity = EMPTY_VECTOR.cpy();
    public Vector2 frontSuspensionCylinderPosition = EMPTY_VECTOR.cpy();
    public Vector2 frontSuspensionPistonPosition = EMPTY_VECTOR.cpy();
    public Vector2 frontSuspensionHubPosition = EMPTY_VECTOR.cpy();
    public Vector2 rearSuspensionCylinderPosition = EMPTY_VECTOR.cpy();
    public Vector2 rearSuspensionPistonPosition = EMPTY_VECTOR.cpy();
    public Vector2 rearSuspensionHubPosition = EMPTY_VECTOR.cpy();
    public Vector2 frontWheelBodyPosition = EMPTY_VECTOR.cpy();
    public Vector2 frontWheelLinearVelocity = EMPTY_VECTOR.cpy();
    public Vector2 rearWheelBodyPosition = EMPTY_VECTOR.cpy();
    public Vector2 rearWheelLinearVelocity = EMPTY_VECTOR.cpy();
    public Vector2 cameraPosition = EMPTY_VECTOR.cpy();
    public CarStaticData carStaticData = new CarStaticData();
    public List<WorldCarEffectData> effects = new ArrayList();
    public List<WorldEvent> events = new ArrayList();

    public static WorldCarData newInstance(CarDataContainer.CarDataProto proto) {
        WorldCarData instance = new WorldCarData();
        instance.fromProto(proto);
        return instance;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public CarStaticData getStaticData() {
        return this.carStaticData;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public long getCarId() {
        return this.carId;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public Vector2 getFrontBrakeBodyPosition() {
        return this.frontBrakeBodyPosition;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public float getFrontBrakeBodyRotation() {
        return this.frontBrakeBodyRotation;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public Vector2 getFrontBrakeSupportBodyPosition() {
        return this.frontBrakeSupportBodyPosition;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public float getFrontBrakeSupportBodyRotation() {
        return this.frontBrakeSupportBodyRotation;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public Vector2 getRearBrakeBodyPosition() {
        return this.rearBrakeBodyPosition;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public float getRearBrakeBodyRotation() {
        return this.rearBrakeBodyRotation;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public Vector2 getRearBrakeSupportBodyPosition() {
        return this.rearBrakeSupportBodyPosition;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public float getRearBrakeSupportBodyRotation() {
        return this.rearBrakeSupportBodyRotation;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public Vector2 getChassisBodyPosition() {
        return this.chassisBodyPosition;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public Vector2 getChassisBodyOrientation() {
        return this.chassisBodyOrientation;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public Vector2 getChassisLinearVelocity() {
        return this.chassisLinearVelocity;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public float getChassisAngularVelocity() {
        return this.chassisAngularVelocity;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public float getChassisBodyRotation() {
        return this.chassisBodyRotation;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public float getChassisSpeed() {
        return this.chassisSpeed;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public Vector2 getFrontSuspensionCylinderPosition() {
        return this.frontSuspensionCylinderPosition;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public Vector2 getFrontSuspensionPistonPosition() {
        return this.frontSuspensionPistonPosition;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public Vector2 getFrontSuspensionHubPosition() {
        return this.frontSuspensionHubPosition;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public float getFrontSuspensionCylinderRotation() {
        return this.frontSuspensionCylinderRotation;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public float getFrontSuspensionPistonRotation() {
        return this.frontSuspensionPistonRotation;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public float getFrontSuspensionHubRotation() {
        return this.frontSuspensionHubRotation;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public Vector2 getRearSuspensionCylinderPosition() {
        return this.rearSuspensionCylinderPosition;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public Vector2 getRearSuspensionPistonPosition() {
        return this.rearSuspensionPistonPosition;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public Vector2 getRearSuspensionHubPosition() {
        return this.rearSuspensionHubPosition;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public float getRearSuspensionCylinderRotation() {
        return this.rearSuspensionCylinderRotation;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public float getRearSuspensionPistonRotation() {
        return this.rearSuspensionPistonRotation;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public float getRearSuspensionHubRotation() {
        return this.rearSuspensionHubRotation;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public Vector2 getFrontWheelBodyPosition() {
        return this.frontWheelBodyPosition;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public Vector2 getFrontWheelLinearVelocity() {
        return this.frontWheelLinearVelocity;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public float getFrontWheelAngularVelocity() {
        return this.frontWheelAngularVelocity;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public float getFrontWheelBodyRotation() {
        return this.frontWheelBodyRotation;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public float getFrontWheelDiskAlpha() {
        return this.frontWheelDiskAlpha;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public float getFrontWheelBlurAlpha() {
        return this.frontWheelBlurAlpha;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public float getFrontWheelSmokeAlpha() {
        return this.frontWheelSmokeAlpha;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public Vector2 getRearWheelBodyPosition() {
        return this.rearWheelBodyPosition;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public Vector2 getRearWheelLinearVelocity() {
        return this.rearWheelLinearVelocity;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public float getRearWheelAngularVelocity() {
        return this.rearWheelAngularVelocity;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public float getRearWheelBodyRotation() {
        return this.rearWheelBodyRotation;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public float getRearWheelDiskAlpha() {
        return this.rearWheelDiskAlpha;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public float getRearWheelBlurAlpha() {
        return this.rearWheelBlurAlpha;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public float getRearWheelSmokeAlpha() {
        return this.rearWheelSmokeAlpha;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public Vector2 getCameraPosition() {
        return this.cameraPosition;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public float getFrontWheelTemperature() {
        return this.frontWheelTemperature;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public float getRearWheelTemperature() {
        return this.rearWheelTemperature;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public float getEngineTemperature() {
        return this.engineTemperature;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public float getFrontBrakeTemperature() {
        return this.frontBrakeTemperature;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public float getRearBrakeTemperature() {
        return this.rearBrakeTemperature;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public float getAcceleration() {
        return this.acceleration;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public boolean isClutch() {
        return this.clutch;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public boolean isNeutral() {
        return this.neutral;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public boolean isAccelerate() {
        return this.accelerate;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public boolean isFrontHandBraking() {
        return this.frontHandBraking;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public boolean isFrontBraking() {
        return this.frontBraking;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public boolean isRearHandBraking() {
        return this.rearHandBraking;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public boolean isRearBraking() {
        return this.rearBraking;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public boolean isBroken() {
        return this.broken;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public boolean isFrontWheelBroken() {
        return this.frontWheelBroken;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public boolean isRearWheelBroken() {
        return this.rearWheelBroken;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public boolean isFrontWheelTiresDestroyed() {
        return this.frontWheelTiresDestroyed;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public boolean isRearWheelTiresDestroyed() {
        return this.rearWheelTiresDestroyed;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public boolean isTurnedOver() {
        return this.turnedOver;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public boolean isDestroyed() {
        return this.destroyed;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public boolean isBurnOut() {
        return this.burnOut;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public boolean isFrontWheelBurnOut() {
        return this.frontWheelBurnOut;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public boolean isRearWheelBurnOut() {
        return this.rearWheelBurnOut;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public int getCurrentGear() {
        return this.currentGear;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public boolean isCutOff() {
        return this.cutOff;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public boolean isDamaged() {
        return this.damaged;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public boolean isOverheated() {
        return this.overheated;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public boolean isShifting() {
        return this.shifting;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public int getRpm() {
        return this.rpm;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public int getEngineRpm() {
        return this.engineRpm;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public int getSpeed() {
        return this.speed;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public float getTurboPsi1() {
        return this.turboPsi1;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public float getTurboPsi2() {
        return this.turboPsi2;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public List<CarEffectData> getEffects() {
        return this.effects;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public List<WorldEvent> getEvents() {
        return this.events;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public float getSpeedFromFrontWheel() {
        return this.speedFromFrontWheel;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public float getSpeedFromRearWheel() {
        return this.speedFromRearWheel;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public boolean isFrontWheelSliping() {
        return this.frontWheelSliping;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public boolean isRearWheelSliping() {
        return this.rearWheelSliping;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public boolean isEsp() {
        return this.esp;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public boolean isStarted() {
        return this.engineStarted;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public float getLastTorque() {
        return this.lastTorque;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public boolean isOnRollers() {
        return this.onRollers;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public float getCurrentGearLength() {
        return this.currentGearLength;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public boolean isOnGround() {
        return this.onGround;
    }

    @Override // mobi.sr.game.car.physics.CarData
    public float getMaxTiresTemperature() {
        return this.maxTiresTemperature;
    }

    public WorldCarData copy(WorldCarData data) {
        this.carId = data.carId;
        this.frontBrakeBodyPosition.set(data.frontBrakeBodyPosition);
        this.frontBrakeBodyRotation = data.frontBrakeBodyRotation;
        this.frontBrakeSupportBodyPosition.set(data.frontBrakeSupportBodyPosition);
        this.frontBrakeSupportBodyRotation = data.frontBrakeSupportBodyRotation;
        this.rearBrakeBodyPosition.set(data.rearBrakeBodyPosition);
        this.rearBrakeBodyRotation = data.rearBrakeBodyRotation;
        this.rearBrakeSupportBodyPosition.set(data.rearBrakeSupportBodyPosition);
        this.rearBrakeSupportBodyRotation = data.rearBrakeSupportBodyRotation;
        this.chassisBodyPosition.set(data.chassisBodyPosition);
        this.chassisBodyOrientation.set(data.chassisBodyOrientation);
        this.chassisLinearVelocity.set(data.chassisLinearVelocity);
        this.chassisAngularVelocity = data.chassisAngularVelocity;
        this.chassisBodyRotation = data.chassisBodyRotation;
        this.chassisSpeed = data.chassisSpeed;
        this.frontSuspensionCylinderPosition.set(data.frontSuspensionCylinderPosition);
        this.frontSuspensionPistonPosition.set(data.frontSuspensionPistonPosition);
        this.frontSuspensionHubPosition.set(data.frontSuspensionHubPosition);
        this.frontSuspensionCylinderRotation = data.frontSuspensionCylinderRotation;
        this.frontSuspensionPistonRotation = data.frontSuspensionPistonRotation;
        this.frontSuspensionHubRotation = data.frontSuspensionHubRotation;
        this.rearSuspensionCylinderPosition.set(data.rearSuspensionCylinderPosition);
        this.rearSuspensionPistonPosition.set(data.rearSuspensionPistonPosition);
        this.rearSuspensionHubPosition.set(data.rearSuspensionHubPosition);
        this.rearSuspensionCylinderRotation = data.rearSuspensionCylinderRotation;
        this.rearSuspensionPistonRotation = data.rearSuspensionPistonRotation;
        this.rearSuspensionHubRotation = data.rearSuspensionHubRotation;
        this.frontWheelBodyPosition.set(data.frontWheelBodyPosition);
        this.frontWheelLinearVelocity.set(data.frontWheelLinearVelocity);
        this.frontWheelAngularVelocity = data.frontWheelAngularVelocity;
        this.frontWheelBodyRotation = data.frontWheelBodyRotation;
        this.frontWheelDiskAlpha = data.frontWheelDiskAlpha;
        this.frontWheelBlurAlpha = data.frontWheelBlurAlpha;
        this.frontWheelSmokeAlpha = data.frontWheelSmokeAlpha;
        this.rearWheelBodyPosition.set(data.rearWheelBodyPosition);
        this.rearWheelLinearVelocity.set(data.rearWheelLinearVelocity);
        this.rearWheelAngularVelocity = data.rearWheelAngularVelocity;
        this.rearWheelBodyRotation = data.rearWheelBodyRotation;
        this.rearWheelDiskAlpha = data.rearWheelDiskAlpha;
        this.rearWheelBlurAlpha = data.rearWheelBlurAlpha;
        this.rearWheelSmokeAlpha = data.rearWheelSmokeAlpha;
        this.cameraPosition.set(data.cameraPosition);
        this.frontWheelTemperature = data.frontWheelTemperature;
        this.rearWheelTemperature = data.rearWheelTemperature;
        this.engineTemperature = data.engineTemperature;
        this.frontBrakeTemperature = data.frontBrakeTemperature;
        this.rearBrakeTemperature = data.rearBrakeTemperature;
        this.acceleration = data.acceleration;
        this.clutch = data.clutch;
        this.neutral = data.neutral;
        this.accelerate = data.accelerate;
        this.frontHandBraking = data.frontHandBraking;
        this.frontBraking = data.frontBraking;
        this.rearHandBraking = data.rearHandBraking;
        this.rearBraking = data.rearBraking;
        this.broken = data.broken;
        this.frontWheelBroken = data.frontWheelBroken;
        this.rearWheelBroken = data.rearWheelBroken;
        this.frontWheelTiresDestroyed = data.frontWheelTiresDestroyed;
        this.rearWheelTiresDestroyed = data.rearWheelTiresDestroyed;
        this.turnedOver = data.turnedOver;
        this.destroyed = data.destroyed;
        this.burnOut = data.burnOut;
        this.frontWheelBurnOut = data.frontWheelBurnOut;
        this.rearWheelBurnOut = data.rearWheelBurnOut;
        this.currentGear = data.currentGear;
        this.cutOff = data.cutOff;
        this.damaged = data.damaged;
        this.overheated = data.overheated;
        this.shifting = data.shifting;
        this.rpm = data.rpm;
        this.engineRpm = data.engineRpm;
        this.speed = data.speed;
        this.turboPsi1 = data.turboPsi1;
        this.turboPsi2 = data.turboPsi2;
        this.effects.clear();
        this.effects.addAll(data.effects);
        this.speedFromFrontWheel = data.speedFromFrontWheel;
        this.speedFromRearWheel = data.speedFromRearWheel;
        this.frontWheelSliping = data.frontWheelSliping;
        this.rearWheelSliping = data.rearWheelSliping;
        this.esp = data.esp;
        this.engineStarted = data.engineStarted;
        this.lastTorque = data.lastTorque;
        this.onRollers = data.onRollers;
        this.currentGearLength = data.currentGearLength;
        this.onGround = data.onGround;
        this.maxTiresTemperature = data.maxTiresTemperature;
        return this;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(CarDataContainer.CarDataProto proto) {
        this.carId = proto.getCarId();
        if (proto.hasCarStaticData()) {
            this.carStaticData = CarStaticData.newInstance(proto.getCarStaticData());
        }
        this.frontBrakeBodyPosition.set(proto.getFrontBrakeBodyPositionX(), proto.getFrontBrakeBodyPositionY());
        this.frontBrakeBodyRotation = proto.getFrontBrakeBodyRotation();
        this.frontBrakeSupportBodyPosition.set(proto.getFrontBrakeSupportBodyPositionX(), proto.getFrontBrakeSupportBodyPositionY());
        this.frontBrakeSupportBodyRotation = proto.getFrontBrakeSupportBodyRotation();
        this.rearBrakeBodyPosition.set(proto.getRearBrakeBodyPositionX(), proto.getRearBrakeBodyPositionY());
        this.rearBrakeBodyRotation = proto.getRearBrakeBodyRotation();
        this.rearBrakeSupportBodyPosition.set(proto.getRearBrakeSupportBodyPositionX(), proto.getRearBrakeSupportBodyPositionY());
        this.rearBrakeSupportBodyRotation = proto.getRearBrakeSupportBodyRotation();
        this.chassisBodyPosition.set(proto.getChassisBodyPositionX(), proto.getChassisBodyPositionY());
        this.chassisBodyOrientation.set(proto.getChassisBodyOrientationX(), proto.getChassisBodyOrientationY());
        this.chassisLinearVelocity.set(proto.getChassisLinearVelocityX(), proto.getChassisLinearVelocityY());
        this.chassisAngularVelocity = proto.getChassisAngularVelocity();
        this.chassisBodyRotation = proto.getChassisBodyRotation();
        this.chassisSpeed = proto.getChassisSpeed();
        this.frontSuspensionCylinderPosition.set(proto.getFrontSuspensionCylinderBodyPositionX(), proto.getFrontSuspensionCylinderBodyPositionY());
        this.frontSuspensionPistonPosition.set(proto.getFrontSuspensionPistonBodyPositionX(), proto.getFrontSuspensionPistonBodyPositionY());
        this.frontSuspensionHubPosition.set(proto.getFrontSuspensionHubBodyPositionX(), proto.getFrontSuspensionHubBodyPositionY());
        this.frontSuspensionCylinderRotation = proto.getFrontSuspensionCylinderBodyRotation();
        this.frontSuspensionPistonRotation = proto.getFrontSuspensionPistonBodyRotation();
        this.frontSuspensionHubRotation = proto.getFrontSuspensionHubBodyRotation();
        this.rearSuspensionCylinderPosition.set(proto.getRearSuspensionCylinderBodyPositionX(), proto.getRearSuspensionCylinderBodyPositionY());
        this.rearSuspensionPistonPosition.set(proto.getRearSuspensionPistonBodyPositionX(), proto.getRearSuspensionPistonBodyPositionY());
        this.rearSuspensionHubPosition.set(proto.getRearSuspensionHubBodyPositionX(), proto.getRearSuspensionHubBodyPositionY());
        this.rearSuspensionCylinderRotation = proto.getRearSuspensionCylinderBodyRotation();
        this.rearSuspensionPistonRotation = proto.getRearSuspensionPistonBodyRotation();
        this.rearSuspensionHubRotation = proto.getRearSuspensionHubBodyRotation();
        this.frontWheelBodyPosition.set(proto.getFrontWheelBodyPositionX(), proto.getFrontWheelBodyPositionY());
        this.frontWheelLinearVelocity.set(proto.getFrontWheelLinearVelocityX(), proto.getFrontWheelLinearVelocityY());
        this.frontWheelAngularVelocity = proto.getFrontWheelAngularVelocity();
        this.frontWheelBodyRotation = proto.getFrontWheelBodyRotation();
        this.frontWheelDiskAlpha = proto.getFrontWheelDiskAlpha();
        this.frontWheelBlurAlpha = proto.getFrontWheelBlurAlpha();
        this.frontWheelSmokeAlpha = proto.getFrontWheelSmokeAlpha();
        this.rearWheelBodyPosition.set(proto.getRearWheelBodyPositionX(), proto.getRearWheelBodyPositionY());
        this.rearWheelLinearVelocity.set(proto.getRearWheelLinearVelocityX(), proto.getRearWheelLinearVelocityY());
        this.rearWheelAngularVelocity = proto.getRearWheelAngularVelocity();
        this.rearWheelBodyRotation = proto.getRearWheelBodyRotation();
        this.rearWheelDiskAlpha = proto.getRearWheelDiskAlpha();
        this.rearWheelBlurAlpha = proto.getRearWheelBlurAlpha();
        this.rearWheelSmokeAlpha = proto.getRearWheelSmokeAlpha();
        this.cameraPosition.set(proto.getCameraBodyPositionX(), proto.getCameraBodyPositionY());
        this.frontWheelTemperature = proto.getFrontWheelTemperature();
        this.rearWheelTemperature = proto.getRearWheelTemperature();
        this.engineTemperature = proto.getEngineTemperature();
        this.frontBrakeTemperature = proto.getFrontBrakeTemperature();
        this.rearBrakeTemperature = proto.getRearBrakeTemperature();
        this.acceleration = proto.getAcceleration();
        this.clutch = proto.getClutch();
        this.neutral = proto.getNeutral();
        this.accelerate = proto.getAccelerate();
        this.frontHandBraking = proto.getFrontHandBraking();
        this.frontBraking = proto.getFrontBraking();
        this.rearHandBraking = proto.getRearHandBraking();
        this.rearBraking = proto.getRearBraking();
        this.broken = proto.getBroken();
        this.frontWheelBroken = proto.getFrontWheelBroken();
        this.rearWheelBroken = proto.getRearWheelBroken();
        this.frontWheelTiresDestroyed = proto.getFrontWheelTiresDestroyed();
        this.rearWheelTiresDestroyed = proto.getRearWheelTiresDestroyed();
        this.turnedOver = proto.getTurnedOver();
        this.destroyed = proto.getDestroyed();
        this.burnOut = proto.getBurnOut();
        this.frontWheelBurnOut = proto.getFrontWheelBurnOut();
        this.rearWheelBurnOut = proto.getRearWheelBurnOut();
        this.currentGear = proto.getCurrentGear();
        this.cutOff = proto.getCutOff();
        this.damaged = proto.getDamaged();
        this.overheated = proto.getOverheated();
        this.shifting = proto.getShifting();
        this.rpm = proto.getRpm();
        this.engineRpm = proto.getEngineRpm();
        this.speed = proto.getSpeed();
        this.turboPsi1 = proto.getTurboPsi1();
        this.turboPsi2 = proto.getTurboPsi2();
        this.speedFromFrontWheel = proto.getSpeedFromFrontWheel();
        this.speedFromRearWheel = proto.getSpeedFromRearWheel();
        this.frontWheelSliping = proto.getFrontWheelSliping();
        this.rearWheelSliping = proto.getRearWheelSliping();
        this.esp = proto.getEsp();
        this.engineStarted = proto.getEngineStarted();
        this.lastTorque = proto.getLastTorque();
        this.onRollers = proto.getOnRollers();
        this.currentGearLength = proto.getCurrentGearLength();
        this.onGround = proto.getOnGround();
        this.maxTiresTemperature = proto.getMaxTiresTemperature();
        this.effects.clear();
        for (CarDataContainer.CarEffectDataProto effectDataProto : proto.getEffectsList()) {
            this.effects.add(WorldCarEffectData.newInstance(effectDataProto));
        }
        this.events.clear();
        for (CarDataContainer.WorldEventProto eventProto : proto.getEventsList()) {
            this.events.add(WorldEvent.newInstance(eventProto));
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public CarDataContainer.CarDataProto toProto() {
        CarDataContainer.CarDataProto.Builder builder = CarDataContainer.CarDataProto.newBuilder();
        builder.setCarId(this.carId);
        if (this.frontBrakeBodyPosition.x != 0.0f) {
            builder.setFrontBrakeBodyPositionX(this.frontBrakeBodyPosition.x);
        }
        if (this.frontBrakeBodyPosition.y != 0.0f) {
            builder.setFrontBrakeBodyPositionY(this.frontBrakeBodyPosition.y);
        }
        if (this.frontBrakeSupportBodyPosition.x != 0.0f) {
            builder.setFrontBrakeSupportBodyPositionX(this.frontBrakeSupportBodyPosition.x);
        }
        if (this.frontBrakeSupportBodyPosition.y != 0.0f) {
            builder.setFrontBrakeSupportBodyPositionY(this.frontBrakeSupportBodyPosition.y);
        }
        if (this.rearBrakeBodyPosition.x != 0.0f) {
            builder.setRearBrakeBodyPositionX(this.rearBrakeBodyPosition.x);
        }
        if (this.rearBrakeBodyPosition.y != 0.0f) {
            builder.setRearBrakeBodyPositionY(this.rearBrakeBodyPosition.y);
        }
        if (this.rearBrakeSupportBodyPosition.x != 0.0f) {
            builder.setRearBrakeSupportBodyPositionX(this.rearBrakeSupportBodyPosition.x);
        }
        if (this.rearBrakeSupportBodyPosition.y != 0.0f) {
            builder.setRearBrakeSupportBodyPositionY(this.rearBrakeSupportBodyPosition.y);
        }
        if (this.chassisBodyPosition.x != 0.0f) {
            builder.setChassisBodyPositionX(this.chassisBodyPosition.x);
        }
        if (this.chassisBodyPosition.y != 0.0f) {
            builder.setChassisBodyPositionY(this.chassisBodyPosition.y);
        }
        if (this.chassisBodyOrientation.x != 0.0f) {
            builder.setChassisBodyOrientationX(this.chassisBodyOrientation.x);
        }
        if (this.chassisBodyOrientation.y != 0.0f) {
            builder.setChassisBodyOrientationY(this.chassisBodyOrientation.y);
        }
        if (this.chassisLinearVelocity.x != 0.0f) {
            builder.setChassisLinearVelocityX(this.chassisLinearVelocity.x);
        }
        if (this.chassisLinearVelocity.y != 0.0f) {
            builder.setChassisLinearVelocityY(this.chassisLinearVelocity.y);
        }
        if (this.frontSuspensionCylinderPosition.x != 0.0f) {
            builder.setFrontSuspensionCylinderBodyPositionX(this.frontSuspensionCylinderPosition.x);
        }
        if (this.frontSuspensionCylinderPosition.y != 0.0f) {
            builder.setFrontSuspensionCylinderBodyPositionY(this.frontSuspensionCylinderPosition.y);
        }
        if (this.frontSuspensionPistonPosition.x != 0.0f) {
            builder.setFrontSuspensionPistonBodyPositionX(this.frontSuspensionPistonPosition.x);
        }
        if (this.frontSuspensionPistonPosition.y != 0.0f) {
            builder.setFrontSuspensionPistonBodyPositionY(this.frontSuspensionPistonPosition.y);
        }
        if (this.frontSuspensionHubPosition.x != 0.0f) {
            builder.setFrontSuspensionHubBodyPositionX(this.frontSuspensionHubPosition.x);
        }
        if (this.frontSuspensionHubPosition.y != 0.0f) {
            builder.setFrontSuspensionHubBodyPositionY(this.frontSuspensionHubPosition.y);
        }
        if (this.rearSuspensionCylinderPosition.x != 0.0f) {
            builder.setRearSuspensionCylinderBodyPositionX(this.rearSuspensionCylinderPosition.x);
        }
        if (this.rearSuspensionCylinderPosition.y != 0.0f) {
            builder.setRearSuspensionCylinderBodyPositionY(this.rearSuspensionCylinderPosition.y);
        }
        if (this.rearSuspensionPistonPosition.x != 0.0f) {
            builder.setRearSuspensionPistonBodyPositionX(this.rearSuspensionPistonPosition.x);
        }
        if (this.rearSuspensionPistonPosition.y != 0.0f) {
            builder.setRearSuspensionPistonBodyPositionY(this.rearSuspensionPistonPosition.y);
        }
        if (this.rearSuspensionHubPosition.x != 0.0f) {
            builder.setRearSuspensionHubBodyPositionX(this.rearSuspensionHubPosition.x);
        }
        if (this.rearSuspensionHubPosition.y != 0.0f) {
            builder.setRearSuspensionHubBodyPositionY(this.rearSuspensionHubPosition.y);
        }
        if (this.frontWheelBodyPosition.x != 0.0f) {
            builder.setFrontWheelBodyPositionX(this.frontWheelBodyPosition.x);
        }
        if (this.frontWheelBodyPosition.y != 0.0f) {
            builder.setFrontWheelBodyPositionY(this.frontWheelBodyPosition.y);
        }
        if (this.frontWheelLinearVelocity.x != 0.0f) {
            builder.setFrontWheelLinearVelocityX(this.frontWheelLinearVelocity.x);
        }
        if (this.frontWheelLinearVelocity.y != 0.0f) {
            builder.setFrontWheelLinearVelocityY(this.frontWheelLinearVelocity.y);
        }
        if (this.rearWheelBodyPosition.x != 0.0f) {
            builder.setRearWheelBodyPositionX(this.rearWheelBodyPosition.x);
        }
        if (this.rearWheelBodyPosition.y != 0.0f) {
            builder.setRearWheelBodyPositionY(this.rearWheelBodyPosition.y);
        }
        if (this.rearWheelLinearVelocity.x != 0.0f) {
            builder.setRearWheelLinearVelocityX(this.rearWheelLinearVelocity.x);
        }
        if (this.rearWheelLinearVelocity.y != 0.0f) {
            builder.setRearWheelLinearVelocityY(this.rearWheelLinearVelocity.y);
        }
        if (this.cameraPosition.x != 0.0f) {
            builder.setCameraBodyPositionX(this.cameraPosition.x);
        }
        if (this.cameraPosition.y != 0.0f) {
            builder.setCameraBodyPositionY(this.cameraPosition.y);
        }
        if (this.currentGear != 0) {
            builder.setCurrentGear(this.currentGear);
        }
        if (this.turboPsi1 != 0.0f) {
            builder.setTurboPsi1(this.turboPsi1);
        }
        if (this.turboPsi2 != 0.0f) {
            builder.setTurboPsi2(this.turboPsi2);
        }
        if (this.frontWheelAngularVelocity != 0.0f) {
            builder.setFrontWheelAngularVelocity(this.frontWheelAngularVelocity);
        }
        if (this.rearWheelAngularVelocity != 0.0f) {
            builder.setRearWheelAngularVelocity(this.rearWheelAngularVelocity);
        }
        if (this.rpm != 0) {
            builder.setRpm(this.rpm);
        }
        if (this.engineRpm != 0) {
            builder.setEngineRpm(this.engineRpm);
        }
        if (this.acceleration != 0.0f) {
            builder.setAcceleration(this.acceleration);
        }
        if (this.frontBrakeTemperature != 0.0f) {
            builder.setFrontBrakeTemperature(this.frontBrakeTemperature);
        }
        if (this.rearBrakeTemperature != 0.0f) {
            builder.setRearBrakeTemperature(this.rearBrakeTemperature);
        }
        if (this.engineTemperature != 0.0f) {
            builder.setEngineTemperature(this.engineTemperature);
        }
        if (this.frontWheelTemperature != 0.0f) {
            builder.setFrontWheelTemperature(this.frontWheelTemperature);
        }
        if (this.rearWheelTemperature != 0.0f) {
            builder.setRearWheelTemperature(this.rearWheelTemperature);
        }
        if (this.frontWheelDiskAlpha != 0.0f) {
            builder.setFrontWheelDiskAlpha(this.frontWheelDiskAlpha);
        }
        if (this.rearWheelDiskAlpha != 0.0f) {
            builder.setRearWheelDiskAlpha(this.rearWheelDiskAlpha);
        }
        if (this.frontWheelBlurAlpha != 0.0f) {
            builder.setFrontWheelBlurAlpha(this.frontWheelBlurAlpha);
        }
        if (this.rearWheelBlurAlpha != 0.0f) {
            builder.setRearWheelBlurAlpha(this.rearWheelBlurAlpha);
        }
        if (this.frontWheelSmokeAlpha != 0.0f) {
            builder.setFrontWheelSmokeAlpha(this.frontWheelSmokeAlpha);
        }
        if (this.rearWheelSmokeAlpha != 0.0f) {
            builder.setRearWheelSmokeAlpha(this.rearWheelSmokeAlpha);
        }
        if (this.rearWheelBodyRotation != 0.0f) {
            builder.setRearWheelBodyRotation(this.rearWheelBodyRotation);
        }
        if (this.frontWheelBodyRotation != 0.0f) {
            builder.setFrontWheelBodyRotation(this.frontWheelBodyRotation);
        }
        if (this.frontSuspensionPistonRotation != 0.0f) {
            builder.setFrontSuspensionPistonBodyRotation(this.frontSuspensionPistonRotation);
        }
        if (this.rearSuspensionPistonRotation != 0.0f) {
            builder.setRearSuspensionPistonBodyRotation(this.rearSuspensionPistonRotation);
        }
        if (this.frontSuspensionHubRotation != 0.0f) {
            builder.setFrontSuspensionHubBodyRotation(this.frontSuspensionHubRotation);
        }
        if (this.rearSuspensionHubRotation != 0.0f) {
            builder.setRearSuspensionHubBodyRotation(this.rearSuspensionHubRotation);
        }
        if (this.frontSuspensionCylinderRotation != 0.0f) {
            builder.setFrontSuspensionCylinderBodyRotation(this.frontSuspensionCylinderRotation);
        }
        if (this.rearSuspensionCylinderRotation != 0.0f) {
            builder.setRearSuspensionCylinderBodyRotation(this.rearSuspensionCylinderRotation);
        }
        if (this.frontBrakeSupportBodyRotation != 0.0f) {
            builder.setFrontBrakeSupportBodyRotation(this.frontBrakeSupportBodyRotation);
        }
        if (this.rearBrakeSupportBodyRotation != 0.0f) {
            builder.setRearBrakeSupportBodyRotation(this.rearBrakeSupportBodyRotation);
        }
        if (this.frontBrakeBodyRotation != 0.0f) {
            builder.setFrontBrakeBodyRotation(this.frontBrakeBodyRotation);
        }
        if (this.rearBrakeBodyRotation != 0.0f) {
            builder.setRearBrakeBodyRotation(this.rearBrakeBodyRotation);
        }
        if (this.chassisBodyRotation != 0.0f) {
            builder.setChassisBodyRotation(this.chassisBodyRotation);
        }
        if (this.chassisAngularVelocity != 0.0f) {
            builder.setChassisAngularVelocity(this.chassisAngularVelocity);
        }
        if (this.chassisSpeed != 0.0f) {
            builder.setChassisSpeed(this.chassisSpeed);
        }
        if (this.speed != 0) {
            builder.setSpeed(this.speed);
        }
        if (this.lastTorque != 0.0f) {
            builder.setLastTorque(this.lastTorque);
        }
        if (this.clutch) {
            builder.setClutch(true);
        }
        if (this.neutral) {
            builder.setNeutral(true);
        }
        if (this.accelerate) {
            builder.setAccelerate(true);
        }
        if (this.frontBraking) {
            builder.setFrontBraking(true);
        }
        if (this.frontHandBraking) {
            builder.setFrontHandBraking(true);
        }
        if (this.rearBraking) {
            builder.setRearBraking(true);
        }
        if (this.broken) {
            builder.setBroken(true);
        }
        if (this.frontWheelBroken) {
            builder.setFrontWheelBroken(true);
        }
        if (this.rearWheelBroken) {
            builder.setRearWheelBroken(true);
        }
        if (this.frontWheelTiresDestroyed) {
            builder.setFrontWheelTiresDestroyed(true);
        }
        if (this.rearWheelTiresDestroyed) {
            builder.setRearWheelTiresDestroyed(true);
        }
        if (this.turnedOver) {
            builder.setTurnedOver(true);
        }
        if (this.destroyed) {
            builder.setDestroyed(true);
        }
        if (this.burnOut) {
            builder.setBurnOut(true);
        }
        if (this.frontWheelBurnOut) {
            builder.setFrontWheelBurnOut(true);
        }
        if (this.rearWheelBurnOut) {
            builder.setRearWheelBurnOut(true);
        }
        if (this.cutOff) {
            builder.setCutOff(true);
        }
        if (this.damaged) {
            builder.setDamaged(true);
        }
        if (this.overheated) {
            builder.setOverheated(true);
        }
        if (this.shifting) {
            builder.setShifting(true);
        }
        if (this.frontWheelSliping) {
            builder.setFrontWheelSliping(true);
        }
        if (this.rearWheelSliping) {
            builder.setRearWheelSliping(true);
        }
        if (this.esp) {
            builder.setEsp(true);
        }
        if (this.engineStarted) {
            builder.setEngineStarted(true);
        }
        if (this.onRollers) {
            builder.setOnRollers(true);
        }
        if (this.onGround) {
            builder.setOnGround(true);
        }
        if (this.speedFromFrontWheel != 0.0f) {
            builder.setSpeedFromFrontWheel(this.speedFromFrontWheel);
        }
        if (this.speedFromRearWheel != 0.0f) {
            builder.setSpeedFromRearWheel(this.speedFromRearWheel);
        }
        if (this.currentGearLength != 0.0f) {
            builder.setCurrentGearLength(this.currentGearLength);
        }
        if (this.maxTiresTemperature != 0.0f) {
            builder.setMaxTiresTemperature(this.maxTiresTemperature);
        }
        for (WorldCarEffectData effectData : this.effects) {
            builder.addEffects(effectData.toProto());
        }
        for (WorldEvent event : this.events) {
            builder.addEvents(event.toProto());
        }
        if (this.carStaticData != null) {
            builder.setCarStaticData(this.carStaticData.toProto());
        }
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
    }
}
