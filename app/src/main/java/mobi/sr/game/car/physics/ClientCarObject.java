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
public class ClientCarObject extends CarObject implements Endpoint.CarNetEventListener {
    private final long carId;
    private Endpoint endpoint;
    private long lastTime;
    private CarObject wrapped;
    private WorldCarData carData = new WorldCarData();
    private ClientCarControl carControl = new ClientCarControl(this);
    private Queue<CarNetEvent> dataQueue = new PriorityBlockingQueue();
    private long startTime = 0;
    private long behaviorTimeDelta = 0;

    public ClientCarObject(long carId, Endpoint endpoint, CarObject wrapped) {
        this.carId = carId;
        this.wrapped = wrapped;
        this.endpoint = endpoint;
        endpoint.addListener(this);
    }

    @Override // mobi.sr.game.car.physics.CarObject
    public String getPid() {
        return this.wrapped != null ? this.wrapped.getPid() : "";
    }

    @Override // mobi.sr.game.car.physics.CarObject
    public CarObject getWrapped() {
        return this.wrapped != null ? this.wrapped : this;
    }

    @Override // mobi.sr.game.world.WorldObject
    public CarData getData() {
        return this.carData;
    }

    @Override // mobi.sr.game.world.WorldObject
    public CarControl getControl() {
        return this.carControl;
    }

    public long getCarId() {
        return this.carId;
    }

    @Override // mobi.sr.game.world.WorldObject
    public void update(float delta) {
        long time = System.currentTimeMillis();
        processCarDataEvents(time);
        if (this.wrapped != null) {
            this.wrapped.update(delta);
        }
    }

    @Override // mobi.sr.game.world.WorldObject
    public boolean isCreated() {
        return this.carData.carStaticData != null && this.carData.carStaticData.getChassis().chassisWidth > 0.0f;
    }

    @Override // mobi.sr.game.world.WorldObject
    public boolean isDestroyed() {
        return this.wrapped != null && this.wrapped.isDestroyed();
    }

    @Override // mobi.sr.game.car.physics.CarObject, com.badlogic.gdx.utils.Disposable
    public void dispose() {
        this.endpoint.removeListener(this);
        this.endpoint = null;
        if (this.wrapped != null) {
            this.wrapped.dispose();
            this.wrapped = null;
        }
    }

    @Override // mobi.sr.lobby.Endpoint.CarNetEventListener
    public void onCarNetEvent(CarNetEvent event) {
        CarEvent.CarEventProto.CarEventType type = event.getType();
        switch (type) {
            case DATA:
                this.dataQueue.offer(event);
                break;
        }
    }

    protected void processCarDataEvents(long time) {
        if (this.dataQueue == null || this.dataQueue.isEmpty()) {
            return;
        }
        while (true) {
            CarNetEvent event = this.dataQueue.peek();
            if (event != null) {
                long current = time - (this.startTime + this.behaviorTimeDelta);
                long timestamp = event.getTimestamp();
                if (timestamp <= current) {
                    CarDataContainer.CarDataProto proto = this.dataQueue.poll().getData(this.carId);
                    if (timestamp >= this.lastTime && proto != null) {
                        this.lastTime = timestamp;
                        this.carData.fromProto(proto);
                    }
                } else {
                    return;
                }
            } else {
                return;
            }
        }
    }

    public static class ClientCarControl implements CarControl {
        private ClientCarObject car;

        public ClientCarControl(ClientCarObject car) {
            this.car = car;
        }

        private void sendCarEvent(CarDataContainer.CarControlProto.CarControlType type, float value) {
            CarNetEvent event = new CarNetEvent().setType(CarEvent.CarEventProto.CarEventType.CONTROL).setTimestamp(System.currentTimeMillis()).setControl(WorldCarControl.of(type).setCarId(this.car.getCarId()).setValue(value));
            this.car.endpoint.send(event);
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void startEngine() {
            sendCarEvent(CarDataContainer.CarControlProto.CarControlType.START_ENGINE, 0.0f);
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void stopEngine() {
            sendCarEvent(CarDataContainer.CarControlProto.CarControlType.STOP_ENGINE, 0.0f);
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void shiftUp() {
            sendCarEvent(CarDataContainer.CarControlProto.CarControlType.SHIFT_UP, 0.0f);
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void shiftDown() {
            sendCarEvent(CarDataContainer.CarControlProto.CarControlType.SHIFT_DOWN, 0.0f);
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void accelerate(float pressure) {
            sendCarEvent(CarDataContainer.CarControlProto.CarControlType.ACCELERATE, pressure);
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void brake(float pressure) {
            sendCarEvent(CarDataContainer.CarControlProto.CarControlType.BRAKE, pressure);
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void setNeutral() {
            sendCarEvent(CarDataContainer.CarControlProto.CarControlType.SET_NEUTRAL, 0.0f);
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void setHeated(boolean heated) {
            sendCarEvent(CarDataContainer.CarControlProto.CarControlType.SET_HEATTED, heated ? 1.0f : 0.0f);
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void lockTiresTemp(boolean locked) {
            sendCarEvent(CarDataContainer.CarControlProto.CarControlType.LOCK_TIRES_TEMP, locked ? 1.0f : 0.0f);
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void lockDestroyTires(boolean locked) {
            sendCarEvent(CarDataContainer.CarControlProto.CarControlType.LOCK_DESTROY_TIRES, locked ? 1.0f : 0.0f);
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void setClutch(boolean clutch) {
            sendCarEvent(CarDataContainer.CarControlProto.CarControlType.SET_CLUTCH, clutch ? 1.0f : 0.0f);
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void setHandBraking(boolean handBraking) {
            sendCarEvent(CarDataContainer.CarControlProto.CarControlType.SET_HAND_BRAKING, handBraking ? 1.0f : 0.0f);
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void stop() {
            sendCarEvent(CarDataContainer.CarControlProto.CarControlType.STOP, 0.0f);
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void stopChassis() {
            sendCarEvent(CarDataContainer.CarControlProto.CarControlType.STOP, 0.0f);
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
            sendCarEvent(CarDataContainer.CarControlProto.CarControlType.SET_TRANSMISSON_MODE, transmissionMode.ordinal());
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
            if (this.car.wrapped != null) {
                this.car.wrapped.getControl().startBehaviorUpdate();
            }
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void refillStaticData() {
            sendCarEvent(CarDataContainer.CarControlProto.CarControlType.REFILL_STATIC_DATA, 0.0f);
        }
    }
}
