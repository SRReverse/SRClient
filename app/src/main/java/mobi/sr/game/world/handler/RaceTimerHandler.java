package mobi.sr.game.world.handler;

import mobi.sr.game.car.physics.CarObject;
import mobi.sr.game.event.RaceTimerEvent;
import mobi.sr.game.ground.physics.TrackWorldGround;
import mobi.sr.game.world.WorldEvent;
import mobi.sr.game.world.WorldHandler;
import mobi.sr.game.world.WorldWorker;
import net.engio.mbassy.bus.MBassador;

/* JADX INFO: loaded from: classes3.dex */
public class RaceTimerHandler implements WorldHandler {
    private MBassador<WorldEvent> bus;
    private CarObject enemyCar;
    private final String enemyPid;
    private CarObject playerCar;
    private String playerPid;
    private WorldWorker worker;
    private boolean sentOver100 = false;
    private boolean sentOver200 = false;
    private boolean sentEnemyFinish = false;

    public RaceTimerHandler(String playerPid, String enemyPid) {
        this.playerPid = playerPid;
        if (playerPid == null) {
            throw new IllegalArgumentException("Can't create RaceTimerHandler with null PID");
        }
        this.enemyPid = enemyPid;
    }

    @Override // mobi.sr.game.world.WorldHandler
    public void create(WorldWorker worker) {
        this.worker = worker;
        this.bus = worker.getBus();
        this.playerCar = worker.findCarObject(this.playerPid);
        this.enemyCar = worker.findCarObject(this.enemyPid);
    }

    @Override // mobi.sr.game.world.WorldHandler
    public boolean update(float step) {
        if (this.worker.getGround() == null || !(this.worker.getGround() instanceof TrackWorldGround) || this.playerCar == null || this.playerCar.isDestroyed()) {
            return false;
        }
        TrackWorldGround ground = (TrackWorldGround) this.worker.getGround();
        float speed = this.playerCar.getData().getSpeed();
        float time = this.worker.getWorldTime();
        if (!this.sentOver100 && speed >= 100.0f) {
            this.sentOver100 = true;
            this.bus.post(new RaceTimerEvent(time, speed, this.playerCar.getPid(), RaceTimerEvent.TimerType.TO_100)).asynchronously();
        } else if (!this.sentOver200 && speed >= 200.0f) {
            this.sentOver200 = true;
            this.bus.post(new RaceTimerEvent(time, speed, this.playerCar.getPid(), RaceTimerEvent.TimerType.TO_200)).asynchronously();
        }
        if (this.enemyCar != null && !this.enemyCar.isDestroyed() && !this.sentEnemyFinish && this.enemyCar.getData().getFrontWheelBodyPosition().x >= ground.getFinishLine()) {
            this.sentEnemyFinish = true;
            this.bus.post(new RaceTimerEvent(time, this.enemyCar.getData().getSpeed(), this.enemyCar.getPid(), RaceTimerEvent.TimerType.FINISH)).asynchronously();
        }
        if (!(this.playerCar.getData().getFrontWheelBodyPosition().x >= ground.getFinishLine())) {
            return true;
        }
        this.bus.post(new RaceTimerEvent(time, speed, this.playerCar.getPid(), RaceTimerEvent.TimerType.FINISH)).asynchronously();
        return false;
    }

    @Override // mobi.sr.game.world.WorldHandler
    public void onDataReceived(Object data) {
    }

    @Override // mobi.sr.game.world.WorldHandler
    public void destroy() {
        this.worker = null;
        this.bus = null;
        this.playerCar = null;
    }
}
