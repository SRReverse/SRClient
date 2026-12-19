package mobi.sr.game.car.physics;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import java.util.Queue;
import java.util.concurrent.PriorityBlockingQueue;
import mobi.sr.common.proto.compiled.CarDataContainer;
import mobi.sr.common.proto.compiled.CarEvent;
import mobi.sr.game.car.physics.data.WorldCarControl;
import mobi.sr.game.car.physics.data.WorldCarData;
import mobi.sr.game.car.physics.part.engine.EngineState;
import mobi.sr.game.car.physics.part.engine.TransmissionBlock;
import mobi.sr.lobby.Endpoint;
import mobi.sr.logic.car.CarConfig;
import mobi.sr.logic.race.behavior.Behavior;
import mobi.sr.logic.race.net.CarNetEvent;

/* JADX INFO: loaded from: classes3.dex */
public class ServerCarObject extends CarObject implements Endpoint.CarNetEventListener {
    private long carId;
    private Endpoint endpoint;
    private CarObject wrapped;
    private WorldCarData carData = new WorldCarData();
    private ServerCarControl carControl = new ServerCarControl(this);
    private Queue<CarNetEvent> behaviorQueue = new PriorityBlockingQueue();
    private long startTime = 0;
    private long behaviorTimeDelta = 0;

    public ServerCarObject(long carId, Endpoint endpoint, CarObject wrapped) {
        this.carId = carId;
        this.endpoint = endpoint;
        this.wrapped = wrapped;
        this.endpoint.addListener(this);
    }

    @Override // mobi.sr.game.car.physics.CarObject
    public CarObject getWrapped() {
        return this.wrapped != null ? this.wrapped : this;
    }

    @Override // mobi.sr.game.car.physics.CarObject
    public String getPid() {
        return this.wrapped.getPid();
    }

    @Override // mobi.sr.game.world.WorldObject
    public CarData getData() {
        return this.carData;
    }

    @Override // mobi.sr.game.world.WorldObject
    public CarControl getControl() {
        return this.carControl;
    }

    @Override // mobi.sr.game.world.WorldObject
    public void update(float delta) {
        long time = System.currentTimeMillis();
        processBehaviorEvents(time);
        if (this.wrapped != null) {
            this.wrapped.update(delta);
        }
    }

    @Override // mobi.sr.game.world.WorldObject
    public boolean isCreated() {
        return this.wrapped.isCreated();
    }

    @Override // mobi.sr.game.world.WorldObject
    public boolean isDestroyed() {
        return this.wrapped.isDestroyed();
    }

    @Override // mobi.sr.game.car.physics.CarObject, com.badlogic.gdx.utils.Disposable
    public void dispose() {
        this.endpoint.removeListener(this);
        this.endpoint = null;
        this.behaviorQueue.clear();
        this.behaviorQueue = null;
        this.wrapped.dispose();
        this.wrapped = null;
        super.dispose();
    }

    @Override // mobi.sr.lobby.Endpoint.CarNetEventListener
    public void onCarNetEvent(CarNetEvent event) {
        CarEvent.CarEventProto.CarEventType type = event.getType();
        switch (type) {
            case CONTROL:
                if (event.getControl().getCarId() == this.carId) {
                    if (event.getControl().getType().equals(CarDataContainer.CarControlProto.CarControlType.REFILL_STATIC_DATA)) {
                        this.wrapped.getControl().refillStaticData();
                    } else {
                        this.behaviorQueue.offer(event);
                    }
                }
                break;
        }
    }

    protected void processBehaviorEvents(long time) {
        if (this.behaviorQueue == null || this.behaviorQueue.isEmpty()) {
            return;
        }
        while (true) {
            CarNetEvent event = this.behaviorQueue.peek();
            if (event != null) {
                long current = time - (this.startTime + this.behaviorTimeDelta);
                long timestamp = event.getTimestamp();
                if (timestamp <= current) {
                    applyBehaviorEvent(this.behaviorQueue.poll());
                } else {
                    return;
                }
            } else {
                return;
            }
        }
    }

    protected void applyBehaviorEvent(CarNetEvent event) {
        WorldCarControl control = event.getControl();
        float value = control.getValue();
        CarControl car = this.wrapped.getControl();
        switch (control.getType()) {
            case STOP:
                car.stop();
                return;
            case SHIFT_UP:
                car.shiftUp();
                return;
            case SHIFT_DOWN:
                car.shiftDown();
                return;
            case ACCELERATE:
                car.accelerate(value);
                return;
            case BRAKE:
                car.brake(value);
                break;
            case START_ENGINE:
                break;
            case STOP_ENGINE:
                car.stopEngine();
                return;
            case SET_TRANSMISSON_MODE:
                car.setTransmissionMode(TransmissionBlock.TransmissionMode.values()[(int) value]);
                return;
            case SET_CLUTCH:
                car.setClutch(value != 0.0f);
                return;
            case SET_HEATTED:
                car.setHeated(value != 0.0f);
                return;
            case SET_NEUTRAL:
                car.setNeutral();
                return;
            case LOCK_TIRES_TEMP:
                car.lockTiresTemp(value != 0.0f);
                return;
            case SET_HAND_BRAKING:
                car.setHandBraking(value != 0.0f);
                return;
            case MOVE_FORWARD:
                car.moveForward();
                return;
            case MOVE_BACKWARD:
                car.moveBackward();
                return;
            default:
                return;
        }
        car.startEngine();
    }

    public static class ServerCarControl implements CarControl {
        ServerCarObject car;

        public ServerCarControl(ServerCarObject car) {
            this.car = car;
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void startEngine() {
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void stopEngine() {
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void shiftUp() {
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void shiftDown() {
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void accelerate(float pressure) {
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void brake(float pressure) {
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void setNeutral() {
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void setHeated(boolean heated) {
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void lockTiresTemp(boolean locked) {
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void lockDestroyTires(boolean locked) {
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void setClutch(boolean clutch) {
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void setHandBraking(boolean handBraking) {
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void stop() {
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void stopChassis() {
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void moveForward() {
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void moveBackward() {
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void translate(Vector2 position) {
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void setOdometer(int odometer) {
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void setFrontWheelTemperature(float temperature) {
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void setFrontWheelTemperatureLocked(boolean temperatureLocked) {
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void setRearWheelTemperature(float temperature) {
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void setRearWheelTemperatureLocked(boolean temperatureLocked) {
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void updateConfig(CarConfig config, Vector2 position) {
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void updateBorder(Array<Vector2> carBorder, boolean force) {
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void setTransmissionMode(TransmissionBlock.TransmissionMode transmissionMode) {
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void setCurrentGear(int gear) {
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void changeEngineState(EngineState state) {
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void postStartedEvent() {
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void updateBehaviorRpm() {
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void setBehavior(Behavior behavior) {
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void startBehaviorUpdate() {
            this.car.startTime = System.currentTimeMillis();
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void refillStaticData() {
        }
    }
}
