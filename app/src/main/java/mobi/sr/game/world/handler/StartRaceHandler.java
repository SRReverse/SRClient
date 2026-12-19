package mobi.sr.game.world.handler;

import mobi.sr.game.car.physics.CarObject;
import mobi.sr.game.event.RaceTimerEvent;
import mobi.sr.game.world.WorldEvent;
import mobi.sr.game.world.WorldHandler;
import mobi.sr.game.world.WorldWorker;
import net.engio.mbassy.bus.MBassador;

/* JADX INFO: loaded from: classes3.dex */
public class StartRaceHandler implements WorldHandler {
    private MBassador<WorldEvent> bus;
    private CarObject enemyCar;
    private final String enemyPid;
    private CarObject playerCar;
    private final String playerPid;
    private WorldWorker worker;

    public StartRaceHandler(String playerPid, String enemyPid) {
        this.playerPid = playerPid;
        this.enemyPid = enemyPid;
    }

    @Override // mobi.sr.game.world.WorldHandler
    public void create(WorldWorker worker) {
        this.worker = worker;
        this.bus = worker.getBus();
        this.playerCar = worker.findCarObject(this.playerPid).getLast();
        this.enemyCar = worker.findCarObject(this.enemyPid);
        if (this.enemyCar != null) {
            this.enemyCar = this.enemyCar.getLast();
        }
    }

    @Override // mobi.sr.game.world.WorldHandler
    public boolean update(float step) {
        if (this.playerCar != null && !this.playerCar.isDestroyed()) {
            this.playerCar.getControl().setHandBraking(false);
            this.playerCar.getControl().brake(0.0f);
            this.playerCar.getControl().setNeutral();
            this.playerCar.getControl().setClutch(true);
            this.playerCar.getControl().shiftUp();
            this.playerCar.getControl().setClutch(false);
            this.playerCar.getControl().lockTiresTemp(false);
            if (this.enemyCar != null && !this.enemyCar.isDestroyed()) {
                this.enemyCar.getControl().setHandBraking(false);
                this.enemyCar.getControl().brake(0.0f);
                this.enemyCar.getControl().setNeutral();
                this.enemyCar.getControl().setClutch(true);
                this.enemyCar.getControl().shiftUp();
                this.enemyCar.getControl().setClutch(false);
                this.enemyCar.getControl().accelerate(1.0f);
                this.enemyCar.getControl().startBehaviorUpdate();
                this.enemyCar.getControl().lockTiresTemp(false);
            }
            this.bus.post(new RaceTimerEvent(this.worker.getWorldTime(), 0.0f, this.playerCar.getPid(), RaceTimerEvent.TimerType.START)).asynchronously();
        }
        return false;
    }

    @Override // mobi.sr.game.world.WorldHandler
    public void onDataReceived(Object data) {
    }

    @Override // mobi.sr.game.world.WorldHandler
    public void destroy() {
        this.bus = null;
        this.playerCar = null;
        this.enemyCar = null;
    }
}
