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
public class NetCountdownHandler implements WorldHandler {
    public static final float COUNTDOWN_TIME = 3.0f;
    public static final float WAIT_TIME = 2.0f;
    private Endpoint endpoint;
    private final String enemyPid;
    private final String playerPid;
    private CarObject playerCar = null;
    private CarObject enemyCar = null;
    private float time = 0.0f;
    private boolean isCountdown = false;

    public NetCountdownHandler(String playerPid, String enemyPid, Endpoint endpoint) {
        this.playerPid = playerPid;
        this.enemyPid = enemyPid;
        this.endpoint = endpoint;
    }

    @Override // mobi.sr.game.world.WorldHandler
    public void create(WorldWorker worker) {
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
        if (!playerDestroyed && this.playerCar.isCreated()) {
            this.playerCar.getControl().stop();
            this.playerCar.getControl().setNeutral();
            this.playerCar.getControl().lockTiresTemp(true);
            this.playerCar.getControl().setHandBraking(true);
        }
        if (!enemyDestroyed && this.enemyCar.isCreated()) {
            this.enemyCar.getControl().stop();
            this.enemyCar.getControl().setNeutral();
            this.enemyCar.getControl().lockTiresTemp(true);
            this.enemyCar.getControl().setHandBraking(true);
        }
        this.time += step;
        if (this.isCountdown) {
            if (this.time >= 3.0f) {
                WorldRaceEvent worldRaceEvent = new WorldRaceEvent(CarDataContainer.WorldEventProto.WorldEventType.GO);
                CarNetEvent event = new CarNetEvent();
                event.setType(CarEvent.CarEventProto.CarEventTypeProto.EVENT);
                event.setEvent(worldRaceEvent);
                this.endpoint.send(event);
                return false;
            }
        } else if (this.time >= 2.0f) {
            this.isCountdown = true;
            this.time = 0.0f;
            WorldRaceEvent worldRaceEvent2 = new WorldRaceEvent(CarDataContainer.WorldEventProto.WorldEventType.START_COUNTDOWN);
            CarNetEvent event2 = new CarNetEvent();
            event2.setType(CarEvent.CarEventProto.CarEventTypeProto.EVENT);
            event2.setEvent(worldRaceEvent2);
            this.endpoint.send(event2);
        }
        return true;
    }

    @Override // mobi.sr.game.world.WorldHandler
    public void onDataReceived(Object data) {
    }

    @Override // mobi.sr.game.world.WorldHandler
    public void destroy() {
        this.playerCar = null;
        this.enemyCar = null;
        this.endpoint = null;
    }
}
