package mobi.sr.game.car.physics;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.utils.Array;
import java.util.Queue;
import mobi.sr.common.proto.compiled.CarDataContainer;
import mobi.sr.game.car.physics.part.IEngine;
import mobi.sr.game.car.physics.part.engine.EngineState;
import mobi.sr.game.car.physics.part.engine.TransmissionBlock;
import mobi.sr.game.world.WorldEvent;
import mobi.sr.game.world.WorldManager;
import mobi.sr.logic.car.CarConfig;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.race.net.CarNetEvent;
import net.engio.mbassy.bus.MBassador;

/* JADX INFO: loaded from: classes3.dex */
public class Car extends BaseCar {
    private int baseId;
    private long carId;
    private String pid;
    private final byte[] sig;
    private static final String TAG = Car.class.getSimpleName();

    public Car(World world, MBassador<WorldEvent> bus, byte[] sig) {
        super(world, bus);
        this.baseId = 0;
        this.carId = 0L;
        this.pid = "";
        this.sig = sig;
    }

    public Car(World world, UserCar userCar) {
        this(world, null, userCar.getSig());
        this.baseId = userCar.getBaseId();
        this.carId = userCar.getId();
    }

    public Car(World world, mobi.sr.logic.car.base.BaseCar baseCar) {
        this(world, null, baseCar.getConfig().getSig());
        this.baseId = baseCar.getBaseId();
    }

    public static ICar loadNet(UserCar userCar, Vector2 position, boolean useCamera, long lobbyId, boolean remote, boolean host) {
        return WorldManager.getInstance().createNetCar(userCar, position, useCamera, lobbyId, remote, host);
    }

    public static ICar load(UserCar userCar, Vector2 position, boolean useCamera) {
        return null;
    }

    public static ICar load(mobi.sr.logic.car.base.BaseCar baseCar, Vector2 position, boolean useCamera) {
        return null;
    }

    @Override // mobi.sr.game.car.physics.ICar
    public ICar getCar() {
        return this;
    }

    @Override // mobi.sr.game.car.physics.ICar
    public String getPid() {
        return this.pid;
    }

    public Car setPid(String pid) {
        this.pid = pid;
        return this;
    }

    @Override // mobi.sr.game.car.physics.BaseCar
    public long getCarId() {
        return this.carId;
    }

    public Car setCarId(long carId) {
        this.carId = carId;
        return this;
    }

    @Override // mobi.sr.game.car.physics.ICar
    public int getBaseId() {
        return this.baseId;
    }

    public Car setBaseId(int baseId) {
        this.baseId = baseId;
        return this;
    }

    @Override // mobi.sr.game.car.physics.BaseCar, mobi.sr.game.car.physics.ICar
    public void updateConfig(CarConfig carConfig) {
        super.updateConfig(carConfig);
    }

    @Override // mobi.sr.game.car.physics.BaseCar, mobi.sr.game.car.physics.ICar
    public void updateConfig(CarConfig carConfig, Vector2 position) {
        super.updateConfig(carConfig, position);
    }

    @Override // mobi.sr.game.car.physics.ICar
    public byte[] getSig() {
        return this.sig;
    }

    @Override // mobi.sr.game.car.physics.ICar
    public void startEngine() {
        getEngine().startEngine();
    }

    @Override // mobi.sr.game.car.physics.ICar
    public void stopEngine() {
        getEngine().stopEngine();
        stopBehaviorUpdate();
    }

    @Override // mobi.sr.game.car.physics.ICar
    public void shiftUp() {
        getEngine().shiftUp();
    }

    @Override // mobi.sr.game.car.physics.ICar
    public void shiftDown() {
        getEngine().shiftDown();
    }

    @Override // mobi.sr.game.car.physics.ICar
    public void accelerate(float pressure) {
        getEngine().accelerate(pressure);
    }

    @Override // mobi.sr.game.car.physics.ICar
    public void brake(float pressure) {
        getFrontBrake().brake(pressure);
        getRearBrake().brake(pressure);
    }

    @Override // mobi.sr.game.car.physics.ICar
    public void setNeutral() {
        getEngine().setNeutral();
    }

    @Override // mobi.sr.game.car.physics.ICar
    public TransmissionBlock.TransmissionMode getTransmissionMode() {
        return getEngine().getTransmissionMode();
    }

    @Override // mobi.sr.game.car.physics.ICar
    public void setTransmissionMode(TransmissionBlock.TransmissionMode mode) {
        getEngine().setTransmissionMode(mode);
    }

    @Override // mobi.sr.game.car.physics.ICar
    public void setHeated(boolean heated) {
        getEngine().getTermostat().setHeated(heated);
    }

    @Override // mobi.sr.game.car.physics.ICar
    public void lockTiresTemp(boolean locked) {
        getFrontWheel().setTemperatureLocked(locked);
        getRearWheel().setTemperatureLocked(locked);
    }

    @Override // mobi.sr.game.car.physics.ICar
    public void lockDestroyTires(boolean locked) {
        getFrontWheel().setDestroyLocked(locked);
        getRearWheel().setDestroyLocked(locked);
    }

    @Override // mobi.sr.game.car.physics.ICar
    public void lockGearsSwitch(boolean lock) {
    }

    @Override // mobi.sr.game.car.physics.ICar
    public boolean isNeutral() {
        return getEngine().isNeutral();
    }

    @Override // mobi.sr.game.car.physics.ICar
    public boolean isClutch() {
        return getEngine().isClutch();
    }

    @Override // mobi.sr.game.car.physics.ICar
    public void setClutch(boolean clutch) {
        getEngine().setClutch(clutch);
    }

    @Override // mobi.sr.game.car.physics.ICar
    public boolean isAccelerate() {
        return getEngine().isAccelerate();
    }

    @Override // mobi.sr.game.car.physics.ICar
    public boolean isHandBraking() {
        return getFrontBrake().isHandBrake() || getRearBrake().isHandBrake();
    }

    @Override // mobi.sr.game.car.physics.ICar
    public void setHandBraking(boolean handBraking) {
        getRearBrake().setHandBrake(handBraking);
    }

    @Override // mobi.sr.game.car.physics.ICar
    public boolean isBraking() {
        return getFrontBrake().isBraking() || getRearBrake().isBraking();
    }

    @Override // mobi.sr.game.car.physics.ICar
    public boolean isTurnedOver() {
        return false;
    }

    @Override // mobi.sr.game.car.physics.ICar
    public int getCurrentGear() {
        return getEngine().getCurrentGear();
    }

    @Override // mobi.sr.game.car.physics.BaseCar, mobi.sr.game.car.physics.ICar
    public int getOdometer() {
        return getOdometer();
    }

    @Override // mobi.sr.game.car.physics.ICar
    public void stop() {
        getChassis().stop();
        setNeutral();
        setHandBraking(true);
    }

    @Override // mobi.sr.game.car.physics.ICar
    public void stopChassis() {
        getChassis().dampSpeed();
    }

    @Override // mobi.sr.game.car.physics.ICar
    public void moveForward() {
        setHandBraking(false);
        getEngine().changeState(EngineState.DRIVE);
        getEngine().getTransmissionBlock().setCurrentGear(1);
        getEngine().accelerate(1.0f);
    }

    @Override // mobi.sr.game.car.physics.ICar
    public void moveBackward() {
        setHandBraking(false);
        getEngine().changeState(EngineState.DRIVE);
        getEngine().getTransmissionBlock().setRear();
        getEngine().accelerate(1.0f);
    }

    @Override // mobi.sr.game.car.physics.ICar
    public void setEngineStateListener(IEngine.EngineStateListener engineStateListener) {
        getEngine().setEngineStateListener(engineStateListener);
    }

    @Override // mobi.sr.game.car.physics.ICar
    public void updateBorder(Array<Vector2> carBorder) {
        getChassis().updateBorder(carBorder);
    }

    @Override // mobi.sr.game.car.physics.ICar
    public void updateBorder(Array<Vector2> carBorder, boolean force) {
        getChassis().updateBorder(carBorder, force);
    }

    @Override // mobi.sr.game.car.physics.ICar
    public Queue<CarNetEvent> getBehaviorQueue() {
        return null;
    }

    @Override // mobi.sr.game.car.physics.ICar
    public Queue<CarNetEvent> getDataQueue() {
        return null;
    }

    @Override // mobi.sr.game.car.physics.ICar
    public Queue<CarDataContainer.CarEffectDataProto> getEffectsCreationQueue() {
        return null;
    }

    @Override // mobi.sr.game.car.physics.ICar
    public void updateBehaviorTimeDelta(long delta) {
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        removeAllObservers();
        destroy();
    }

    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null) {
            return false;
        }
        ICar car = (ICar) o;
        if (car.isDestroyed()) {
            return false;
        }
        return this.pid.equals(car.getPid());
    }

    public int hashCode() {
        return this.pid.hashCode();
    }
}
