package mobi.sr.game.world.handler;

import mobi.sr.common.proto.compiled.CarDataContainer;
import mobi.sr.common.proto.compiled.CarEvent;
import mobi.sr.game.car.physics.CarObject;
import mobi.sr.game.event.WorldRaceEvent;
import mobi.sr.game.ground.physics.TrackWorldGround;
import mobi.sr.game.world.WorldHandler;
import mobi.sr.game.world.WorldWorker;
import mobi.sr.lobby.Endpoint;
import mobi.sr.logic.race.net.CarNetEvent;

/* JADX INFO: loaded from: classes3.dex */
public class NetRaceTimerHandler implements WorldHandler {
    private Endpoint endpoint;
    private final String enemyPid;
    private final String playerPid;
    private WorldWorker worker;
    private CarObject playerCar = null;
    private CarObject enemyCar = null;
    private TrackWorldGround ground = null;
    private boolean sentPlayerFinish = false;
    private boolean sentEnemyFinish = false;

    public NetRaceTimerHandler(String playerPid, String enemyPid, Endpoint endpoint) {
        this.endpoint = null;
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
        if (worker.getGround() != null && (worker.getGround() instanceof TrackWorldGround)) {
            this.ground = (TrackWorldGround) worker.getGround();
        }
    }

    @Override // mobi.sr.game.world.WorldHandler
    public boolean update(float step) {
        if (this.ground == null) {
            return false;
        }
        boolean playerDestroyed = this.playerCar == null || this.playerCar.isDestroyed();
        boolean enemyDestroyed = this.enemyCar == null || this.enemyCar.isDestroyed();
        if (playerDestroyed && enemyDestroyed) {
            return false;
        }
        if (playerDestroyed || !this.playerCar.isCreated()) {
            this.sentPlayerFinish = true;
        } else if (this.playerCar.getData().getFrontWheelBodyPosition().x >= this.ground.getFinishLine()) {
            this.playerCar.getControl().setNeutral();
            this.playerCar.getControl().brake(1.0f);
            this.playerCar.getControl().accelerate(0.0f);
            if (!this.sentPlayerFinish) {
                this.sentPlayerFinish = true;
                WorldRaceEvent worldRaceEvent = new WorldRaceEvent(CarDataContainer.WorldEventProto.WorldEventType.FINISH);
                worldRaceEvent.setCarId(this.playerCar.getData().getCarId());
                worldRaceEvent.setValue(this.worker.getWorldTime());
                CarNetEvent event = new CarNetEvent();
                event.setType(CarEvent.CarEventProto.CarEventTypeProto.EVENT);
                event.setEvent(worldRaceEvent);
                this.endpoint.send(event);
            }
        }
        if (enemyDestroyed || !this.enemyCar.isCreated()) {
            this.sentEnemyFinish = true;
        } else if (this.enemyCar.getData().getFrontWheelBodyPosition().x >= this.ground.getFinishLine()) {
            this.enemyCar.getControl().setNeutral();
            this.enemyCar.getControl().brake(1.0f);
            this.enemyCar.getControl().accelerate(0.0f);
            if (!this.sentEnemyFinish) {
                this.sentEnemyFinish = true;
                WorldRaceEvent worldRaceEvent2 = new WorldRaceEvent(CarDataContainer.WorldEventProto.WorldEventType.FINISH);
                worldRaceEvent2.setCarId(this.enemyCar.getData().getCarId());
                worldRaceEvent2.setValue(this.worker.getWorldTime());
                CarNetEvent event2 = new CarNetEvent();
                event2.setType(CarEvent.CarEventProto.CarEventTypeProto.EVENT);
                event2.setEvent(worldRaceEvent2);
                this.endpoint.send(event2);
            }
        }
        return (this.sentPlayerFinish && this.sentEnemyFinish) ? false : true;
    }

    @Override // mobi.sr.game.world.WorldHandler
    public void onDataReceived(Object data) {
    }

    @Override // mobi.sr.game.world.WorldHandler
    public void destroy() {
        this.playerCar = null;
        this.enemyCar = null;
        this.endpoint = null;
        this.worker = null;
    }
}
