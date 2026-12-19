package mobi.sr.game.world.handler;

import mobi.sr.game.car.physics.CarObject;
import mobi.sr.game.car.physics.WorldCarObject;
import mobi.sr.game.car.physics.part.IEngine;
import mobi.sr.game.car.physics.part.engine.EngineState;
import mobi.sr.game.event.RaceStartReadyEvent;
import mobi.sr.game.world.WorldEvent;
import mobi.sr.game.world.WorldHandler;
import mobi.sr.game.world.WorldWorker;
import net.engio.mbassy.bus.MBassador;

/* JADX INFO: loaded from: classes3.dex */
public class ReadyRaceHandler implements WorldHandler {
    public static final float AUTOSTART = 15.0f;
    public static final float BACK_POSITION = 0.3f;
    public static final float START_POSITION = 9.0f;
    private MBassador<WorldEvent> bus;
    private WorldCarObject enemyCar;
    private final String enemyPid;
    private boolean enemyReady;
    private WorldCarObject playerCar;
    private final String playerPid;
    private boolean playerReady;
    private WorldWorker worker;
    private boolean startRequested = false;
    private boolean playerStartHandled = false;
    private boolean enemyStartHandled = false;
    private float autostartTimer = 0.0f;

    public ReadyRaceHandler(String playerPid, String enemyPid) {
        this.playerPid = playerPid;
        this.enemyPid = enemyPid;
    }

    @Override // mobi.sr.game.world.WorldHandler
    public void create(WorldWorker worker) {
        this.worker = worker;
        this.bus = worker.getBus();
        this.playerCar = (WorldCarObject) worker.findCarObject(this.playerPid);
        this.enemyCar = (WorldCarObject) worker.findCarObject(this.enemyPid);
        if (this.playerCar != null) {
            this.playerCar.getControl().setHandBraking(true);
            this.playerCar.getControl().setFrontWheelTemperature(0.3f);
            this.playerCar.getControl().setRearWheelTemperature(0.3f);
        }
        if (this.enemyCar != null) {
            this.enemyCar.getControl().setHandBraking(true);
            boolean isTires = this.enemyCar.getData().getStaticData().getFrontWheel().isTires && this.enemyCar.getData().getStaticData().getRearWheel().isTires;
            this.enemyCar.getControl().setHeated(isTires ? false : true);
            this.enemyCar.getControl().setFrontWheelTemperature(0.3f);
            this.enemyCar.getControl().setRearWheelTemperature(0.3f);
        }
        this.autostartTimer = 0.0f;
    }

    @Override // mobi.sr.game.world.WorldHandler
    public boolean update(float step) {
        if (this.playerCar == null || this.playerCar.isDestroyed()) {
            return false;
        }
        if (this.startRequested) {
            if (this.playerCar != null) {
                this.playerCar.getControl().startEngine();
                this.playerCar.getControl().accelerate(1.0f);
                this.playerCar.getControl().setHandBraking(false);
                this.playerCar.getCar().setEngineStateListener(new IEngine.EngineStateListener() { // from class: mobi.sr.game.world.handler.ReadyRaceHandler.1
                    @Override // mobi.sr.game.car.physics.part.IEngine.EngineStateListener
                    public void onStateChanged(EngineState state) {
                        if (!ReadyRaceHandler.this.playerCar.getData().isClutch()) {
                            ReadyRaceHandler.this.playerCar.getControl().setClutch(true);
                            ReadyRaceHandler.this.playerCar.getControl().shiftUp();
                            ReadyRaceHandler.this.playerCar.getControl().setClutch(false);
                        } else {
                            ReadyRaceHandler.this.playerCar.getControl().shiftUp();
                        }
                        ReadyRaceHandler.this.ajustTiresHeat(ReadyRaceHandler.this.playerCar);
                        ReadyRaceHandler.this.playerCar.getCar().setEngineStateListener(null);
                    }
                });
            }
            if (this.enemyCar != null) {
                this.enemyCar.getControl().startEngine();
                this.enemyCar.getCar().setEngineStateListener(new IEngine.EngineStateListener() { // from class: mobi.sr.game.world.handler.ReadyRaceHandler.2
                    @Override // mobi.sr.game.car.physics.part.IEngine.EngineStateListener
                    public void onStateChanged(EngineState state) {
                        ReadyRaceHandler.this.enemyCar.getControl().setHandBraking(false);
                        ReadyRaceHandler.this.enemyCar.getControl().setClutch(true);
                        ReadyRaceHandler.this.enemyCar.getControl().shiftUp();
                        ReadyRaceHandler.this.enemyCar.getControl().setClutch(false);
                        ReadyRaceHandler.this.enemyCar.getControl().brake(1.0f);
                        ReadyRaceHandler.this.enemyCar.getControl().accelerate(1.0f);
                        ReadyRaceHandler.this.ajustTiresHeat(ReadyRaceHandler.this.enemyCar);
                        ReadyRaceHandler.this.enemyCar.getCar().setEngineStateListener(null);
                    }
                });
            }
            this.startRequested = false;
        }
        if (!this.playerStartHandled && this.playerCar.getData().isStarted()) {
            this.playerStartHandled = true;
        }
        if (!this.enemyStartHandled && this.enemyCar != null && this.enemyCar.getData().isStarted()) {
            this.enemyStartHandled = true;
        }
        if (this.playerCar.getData().getRearWheelBodyPosition().x < 0.3f) {
            return false;
        }
        if (this.playerStartHandled) {
            this.autostartTimer += step;
        }
        if (this.autostartTimer >= 15.0f) {
            this.playerReady = true;
            this.enemyReady = true;
            updateCarBeforeStart(this.playerCar);
            updateCarBeforeStart(this.enemyCar);
        }
        if (this.playerCar != null && !this.playerCar.isDestroyed() && !this.playerReady && this.playerCar.getData().getFrontWheelBodyPosition().x >= 9.0f) {
            updateCarBeforeStart(this.playerCar);
            this.playerReady = true;
        }
        if (this.enemyCar != null && !this.enemyCar.isDestroyed() && !this.enemyReady && this.enemyCar.getData().getFrontWheelBodyPosition().x >= 9.0f) {
            updateCarBeforeStart(this.enemyCar);
            this.enemyReady = true;
        }
        if (this.enemyCar != null && this.enemyCar.getData().isBroken()) {
            this.enemyReady = true;
        }
        if (this.enemyCar == null) {
            this.enemyReady = true;
        }
        if (!this.enemyReady) {
            float enemyTiresHeat = Math.max(this.enemyCar.getData().getFrontWheelTemperature(), this.enemyCar.getData().getRearWheelTemperature());
            float heatMax = this.enemyCar.getData().getMaxTiresTemperature();
            if (enemyTiresHeat >= heatMax || this.playerReady) {
                this.enemyCar.getControl().setHandBraking(false);
                this.enemyCar.getControl().brake(0.0f);
                this.enemyCar.getControl().accelerate(0.3f);
            } else {
                this.enemyCar.getControl().setHandBraking(false);
                this.enemyCar.getControl().brake(1.0f);
                this.enemyCar.getControl().accelerate(1.0f);
            }
        }
        boolean ready = this.playerReady && this.enemyReady;
        if (ready) {
            this.worker.setWorldTime(0.0f);
            this.bus.post(new RaceStartReadyEvent(this.playerCar.getData().getCarId())).asynchronously();
        }
        return ready ? false : true;
    }

    private void updateCarBeforeStart(WorldCarObject car) {
        if (car != null && !car.isDestroyed()) {
            car.getControl().setNeutral();
            car.getControl().setHandBraking(true);
            car.getControl().stop();
            car.getControl().lockTiresTemp(true);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void ajustTiresHeat(CarObject carObject) {
        if (carObject.getData().getStaticData().getEngine().rearTraction >= carObject.getData().getStaticData().getEngine().frontTraction) {
            carObject.getControl().setFrontWheelTemperatureLocked(true);
            carObject.getControl().setFrontWheelTemperature(0.1f);
        } else {
            carObject.getControl().setRearWheelTemperatureLocked(true);
            carObject.getControl().setRearWheelTemperature(0.1f);
        }
    }

    @Override // mobi.sr.game.world.WorldHandler
    public void onDataReceived(Object data) {
        if (data != null && (data instanceof Boolean)) {
            this.startRequested = ((Boolean) data).booleanValue();
        }
    }

    @Override // mobi.sr.game.world.WorldHandler
    public void destroy() {
        this.bus = null;
        this.playerCar = null;
        this.enemyCar = null;
    }
}
