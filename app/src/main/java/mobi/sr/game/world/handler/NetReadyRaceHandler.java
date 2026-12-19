package mobi.sr.game.world.handler;

import mobi.sr.common.proto.compiled.CarDataContainer;
import mobi.sr.common.proto.compiled.CarEvent;
import mobi.sr.game.car.physics.CarObject;
import mobi.sr.game.event.WorldRaceEvent;
import mobi.sr.game.world.WorldHandler;
import mobi.sr.game.world.WorldWorker;
import mobi.sr.lobby.Endpoint;
import mobi.sr.logic.race.net.CarNetEvent;

/* JADX INFO: loaded from: classes3.dex */
public class NetReadyRaceHandler implements WorldHandler {
    public static final float BACK_POSITION = 0.3f;
    public static final float START_POSITION = 9.0f;
    private Endpoint endpoint;
    private final String enemyPid;
    private final String playerPid;
    private WorldWorker worker;
    private CarObject playerCar = null;
    private CarObject enemyCar = null;
    private boolean playerReady = false;
    private boolean enemyReady = false;

    public NetReadyRaceHandler(String playerPid, String enemyPid, Endpoint endpoint) {
        this.playerPid = playerPid;
        this.enemyPid = enemyPid;
        this.endpoint = endpoint;
    }

    @Override // mobi.sr.game.world.WorldHandler
    public void create(WorldWorker worker) {
        this.worker = worker;
        this.playerCar = worker.findCarObject(this.playerPid);
        this.enemyCar = worker.findCarObject(this.enemyPid);
        if (this.playerCar != null) {
            this.playerCar = this.playerCar.getLast();
        }
        if (this.enemyCar != null) {
            this.enemyCar = this.enemyCar.getLast();
        }
    }

    @Override // mobi.sr.game.world.WorldHandler
    public boolean update(float step) {
        boolean playerDestroyed = this.playerCar == null || this.playerCar.isDestroyed();
        boolean enemyDestroyed = this.enemyCar == null || this.enemyCar.isDestroyed();
        if (playerDestroyed && enemyDestroyed) {
            return false;
        }
        if (playerDestroyed || !this.playerCar.isCreated()) {
            if (playerDestroyed) {
                this.playerReady = true;
            }
        } else if (this.playerCar.getData().getFrontWheelBodyPosition().x >= 9.0f) {
            this.playerCar.getControl().stop();
            this.playerCar.getControl().setNeutral();
            this.playerCar.getControl().lockTiresTemp(true);
            this.playerCar.getControl().setHandBraking(true);
            if (!this.playerReady) {
                this.playerReady = true;
                WorldRaceEvent worldRaceEvent = new WorldRaceEvent(CarDataContainer.WorldEventProto.WorldEventType.READY_TO_START);
                worldRaceEvent.setCarId(this.playerCar.getData().getCarId());
                CarNetEvent event = new CarNetEvent();
                event.setType(CarEvent.CarEventProto.CarEventTypeProto.EVENT);
                event.setEvent(worldRaceEvent);
                this.endpoint.send(event);
            }
        } else if (this.playerCar.getData().getRearWheelBodyPosition().x <= 0.3f) {
            this.playerCar.getControl().setNeutral();
            this.playerCar.getControl().setHandBraking(true);
            if (!this.playerReady) {
                this.playerReady = true;
                WorldRaceEvent worldRaceEvent2 = new WorldRaceEvent(CarDataContainer.WorldEventProto.WorldEventType.DISQUALIFIED);
                worldRaceEvent2.setCarId(this.playerCar.getData().getCarId());
                CarNetEvent event2 = new CarNetEvent();
                event2.setType(CarEvent.CarEventProto.CarEventTypeProto.EVENT);
                event2.setEvent(worldRaceEvent2);
                this.endpoint.send(event2);
            }
        }
        if (enemyDestroyed || !this.enemyCar.isCreated()) {
            if (enemyDestroyed) {
                this.enemyReady = true;
            }
        } else if (this.enemyCar.getData().getFrontWheelBodyPosition().x >= 9.0f) {
            this.enemyCar.getControl().stop();
            this.enemyCar.getControl().setNeutral();
            this.enemyCar.getControl().lockTiresTemp(true);
            this.enemyCar.getControl().setHandBraking(true);
            if (!this.enemyReady) {
                this.enemyReady = true;
                WorldRaceEvent worldRaceEvent3 = new WorldRaceEvent(CarDataContainer.WorldEventProto.WorldEventType.READY_TO_START);
                worldRaceEvent3.setCarId(this.enemyCar.getData().getCarId());
                CarNetEvent event3 = new CarNetEvent();
                event3.setType(CarEvent.CarEventProto.CarEventTypeProto.EVENT);
                event3.setEvent(worldRaceEvent3);
                this.endpoint.send(event3);
            }
        } else if (this.enemyCar.getData().getRearWheelBodyPosition().x <= 0.3f) {
            this.enemyCar.getControl().setNeutral();
            this.enemyCar.getControl().setHandBraking(true);
            if (!this.enemyReady) {
                this.enemyReady = true;
                WorldRaceEvent worldRaceEvent4 = new WorldRaceEvent(CarDataContainer.WorldEventProto.WorldEventType.DISQUALIFIED);
                worldRaceEvent4.setCarId(this.enemyCar.getData().getCarId());
                CarNetEvent event4 = new CarNetEvent();
                event4.setType(CarEvent.CarEventProto.CarEventTypeProto.EVENT);
                event4.setEvent(worldRaceEvent4);
                this.endpoint.send(event4);
            }
        }
        if (this.playerReady && this.enemyReady) {
            this.worker.setWorldTime(0.0f);
        }
        return (this.playerReady && this.enemyReady) ? false : true;
    }

    @Override // mobi.sr.game.world.WorldHandler
    public void onDataReceived(Object data) {
        if (data == null || (data instanceof Boolean)) {
        }
    }

    @Override // mobi.sr.game.world.WorldHandler
    public void destroy() {
        this.playerCar = null;
        this.enemyCar = null;
        this.endpoint = null;
    }
}
