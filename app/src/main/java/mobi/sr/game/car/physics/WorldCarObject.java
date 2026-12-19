package mobi.sr.game.car.physics;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import java.util.concurrent.locks.ReentrantLock;
import mobi.sr.game.car.physics.data.WorldCarData;
import mobi.sr.game.car.physics.part.engine.EngineState;
import mobi.sr.game.car.physics.part.engine.TransmissionBlock;
import mobi.sr.game.world.Box2DWorldWorker;
import mobi.sr.game.world.WorldWorker;
import mobi.sr.logic.car.CarConfig;
import mobi.sr.logic.race.behavior.Behavior;

/* JADX INFO: loaded from: classes3.dex */
public class WorldCarObject extends CarObject {
    private boolean created;
    private boolean destroyed;
    private WorldWorker worker;
    private WorldCarData worldCarData = new WorldCarData();
    private Car car;
    private WorldCarObjectControl worldCarControl = new WorldCarObjectControl(this.car, this);

    public WorldCarObject(Box2DWorldWorker worker) {
        this.worker = worker;
    }

    public void setPid(String pid) {
        this.pid = pid;
    }

    @Override // mobi.sr.game.car.physics.CarObject
    public CarObject getWrapped() {
        return this;
    }

    @Override // mobi.sr.game.world.WorldObject
    public CarData getData() {
        return this.worldCarData;
    }

    @Override // mobi.sr.game.world.WorldObject
    public CarControl getControl() {
        return this.worldCarControl;
    }

    @Override // mobi.sr.game.world.WorldObject
    public void update(float step) {
        if (this.car != null) {
            this.car.updatePhysics(step);
            this.car.updatePhysicsParts(step);
            this.car.update(step);
            this.car.fill(this.worldCarData);
        }
    }

    @Override // mobi.sr.game.car.physics.CarObject, com.badlogic.gdx.utils.Disposable
    public void dispose() {
        this.worker.destroyCar(this);
        this.worker = null;
    }

    public void create(Car car) {
        this.car = car;
        this.pid = car.getPid();
        this.worldCarControl.setCar(car);
        update(0.0f);
        this.created = true;
    }

    public void destroy() {
        this.car.dispose();
        this.car = null;
        this.worker = null;
        this.manager = null;
        this.destroyed = true;
    }

    @Override // mobi.sr.game.world.WorldObject
    public boolean isCreated() {
        return this.created;
    }

    @Override // mobi.sr.game.world.WorldObject
    public boolean isDestroyed() {
        return this.destroyed;
    }

    public Car getCar() {
        return this.car;
    }

    public static class WorldCarObjectControl implements CarControl {
        private Car car;
        private WorldCarObject carObject;

        WorldCarObjectControl(Car car, WorldCarObject carObject) {
            this.car = car;
            this.carObject = carObject;
        }

        public WorldCarObjectControl setCar(Car car) {
            this.car = car;
            return this;
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void startEngine() {
            if (this.car != null) {
                this.car.startEngine();
            }
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void stopEngine() {
            if (this.car != null) {
                this.car.stopEngine();
            }
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void shiftUp() {
            if (this.car != null) {
                this.car.shiftUp();
            }
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void shiftDown() {
            if (this.car != null) {
                this.car.shiftDown();
            }
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void accelerate(float pressure) {
            if (this.car != null) {
                this.car.accelerate(pressure);
            }
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void brake(float pressure) {
            if (this.car != null) {
                this.car.brake(pressure);
            }
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void setNeutral() {
            if (this.car != null) {
                this.car.setNeutral();
            }
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void setHeated(boolean heated) {
            if (this.car != null) {
                this.car.setHeated(heated);
            }
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void lockTiresTemp(boolean locked) {
            if (this.car != null) {
                this.car.lockTiresTemp(locked);
            }
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void lockDestroyTires(boolean locked) {
            if (this.car != null) {
                this.car.lockDestroyTires(locked);
            }
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void setClutch(boolean clutch) {
            if (this.car != null) {
                this.car.setClutch(clutch);
            }
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void setHandBraking(boolean handBraking) {
            if (this.car != null) {
                this.car.setHandBraking(handBraking);
            }
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void stop() {
            if (this.car != null) {
                this.car.stop();
            }
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void stopChassis() {
            if (this.car != null) {
                this.car.stopChassis();
            }
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void moveForward() {
            if (this.car != null) {
                this.car.moveForward();
            }
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void moveBackward() {
            if (this.car != null) {
                this.car.moveBackward();
            }
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void translate(Vector2 position) {
            if (this.car != null) {
                ReentrantLock lock = this.carObject.manager.getLock();
                lock.lock();
                try {
                    this.car.translate(position);
                } finally {
                    lock.unlock();
                }
            }
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void setOdometer(int odometer) {
            if (this.car != null) {
                this.car.setOdometer(odometer);
            }
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void setFrontWheelTemperature(float temperature) {
            if (this.car != null) {
                this.car.getFrontWheel().setTemperature(temperature);
            }
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void setFrontWheelTemperatureLocked(boolean temperatureLocked) {
            if (this.car != null) {
                this.car.getFrontWheel().setTemperatureLocked(temperatureLocked);
            }
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void setRearWheelTemperature(float temperature) {
            if (this.car != null) {
                this.car.getRearWheel().setTemperature(temperature);
            }
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void setRearWheelTemperatureLocked(boolean temperatureLocked) {
            if (this.car != null) {
                this.car.getRearWheel().setTemperatureLocked(temperatureLocked);
            }
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void updateConfig(CarConfig config, Vector2 position) {
            if (this.car != null) {
                ReentrantLock lock = this.carObject.manager.getLock();
                lock.lock();
                try {
                    if (position == null || position.isZero()) {
                        this.car.updateConfig(config);
                    } else {
                        this.car.updateConfig(config, position);
                    }
                } finally {
                    lock.unlock();
                }
            }
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void updateBorder(Array<Vector2> carBorder, boolean force) {
            if (this.car != null && this.carObject.manager != null) {
                ReentrantLock lock = this.carObject.manager.getLock();
                lock.lock();
                try {
                    this.car.updateBorder(carBorder, force);
                } finally {
                    lock.unlock();
                }
            }
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void setTransmissionMode(TransmissionBlock.TransmissionMode transmissionMode) {
            if (this.car != null) {
                this.car.setTransmissionMode(transmissionMode);
            }
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void setCurrentGear(int gear) {
            if (this.car != null) {
                this.car.getEngine().getTransmissionBlock().setCurrentGear(gear);
            }
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void changeEngineState(EngineState state) {
            if (this.car != null) {
                this.car.getEngine().changeState(state);
            }
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void postStartedEvent() {
            if (this.car != null) {
                this.car.getEngine().startedEvent();
            }
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void updateBehaviorRpm() {
            if (this.car != null) {
                this.car.updateBehaviorRpm();
            }
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void setBehavior(Behavior behavior) {
            if (this.car != null) {
                this.car.setBehavior(behavior);
            }
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void startBehaviorUpdate() {
            if (this.car != null) {
                this.car.startBehaviorUpdate();
            }
        }

        @Override // mobi.sr.game.car.physics.CarControl
        public void refillStaticData() {
            if (this.car != null) {
                this.car.refillStaticData();
            }
        }
    }
}
