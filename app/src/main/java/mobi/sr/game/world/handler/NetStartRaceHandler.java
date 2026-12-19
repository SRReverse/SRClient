package mobi.sr.game.world.handler;

import mobi.sr.game.car.physics.CarObject;
import mobi.sr.game.world.WorldHandler;
import mobi.sr.game.world.WorldWorker;

/* JADX INFO: loaded from: classes3.dex */
public class NetStartRaceHandler implements WorldHandler {
    private final String enemyPid;
    private final String playerPid;
    private CarObject playerCar = null;
    private CarObject enemyCar = null;

    public NetStartRaceHandler(String playerPid, String enemyPid) {
        this.playerPid = playerPid;
        this.enemyPid = enemyPid;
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
        if (!playerDestroyed || !enemyDestroyed) {
            if (!playerDestroyed && this.playerCar.isCreated()) {
                this.playerCar.getControl().setHandBraking(false);
                this.playerCar.getControl().brake(0.0f);
                this.playerCar.getControl().setNeutral();
                this.playerCar.getControl().setClutch(true);
                this.playerCar.getControl().shiftUp();
                this.playerCar.getControl().setClutch(false);
                this.playerCar.getControl().lockTiresTemp(false);
            }
            if (!enemyDestroyed && this.enemyCar.isCreated()) {
                this.enemyCar.getControl().setHandBraking(false);
                this.enemyCar.getControl().brake(0.0f);
                this.enemyCar.getControl().setNeutral();
                this.enemyCar.getControl().setClutch(true);
                this.enemyCar.getControl().shiftUp();
                this.enemyCar.getControl().setClutch(false);
                this.enemyCar.getControl().lockTiresTemp(false);
            }
        }
        return false;
    }

    @Override // mobi.sr.game.world.WorldHandler
    public void onDataReceived(Object data) {
    }

    @Override // mobi.sr.game.world.WorldHandler
    public void destroy() {
        this.playerCar = null;
        this.enemyCar = null;
    }
}
