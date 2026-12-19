package mobi.sr.game.world.handler;

import com.badlogic.gdx.math.Interpolation;
import mobi.sr.game.car.physics.ICar;
import mobi.sr.game.ground.physics.TrackWorldGround;
import mobi.sr.game.world.WorldHandler;
import mobi.sr.game.world.WorldWorker;

/* JADX INFO: loaded from: classes.dex */
@Deprecated
public class NetRaceSlowMotionHandler implements WorldHandler {
    public static final float END_POSITION = 4.0f;
    public static final float MAX_DISTANCE = 5.0f;
    public static final float START_POSITION = -6.0f;
    private ICar enemyCar;
    private final long enemyCarId;
    private String enemyPid;
    private final long lobbyId;
    private ICar playerCar;
    private final long playerCarId;
    private String playerPid;
    private WorldWorker worker;
    private boolean started = false;

    public NetRaceSlowMotionHandler(long lobbyId, String playerPid, String enemyPid, long playerCarId, long enemyCarId) {
        this.lobbyId = lobbyId;
        this.playerPid = playerPid;
        this.enemyPid = enemyPid;
        this.playerCarId = playerCarId;
        this.enemyCarId = enemyCarId;
    }

    @Override // mobi.sr.game.world.WorldHandler
    public void create(WorldWorker worker) {
        this.worker = worker;
    }

    @Override // mobi.sr.game.world.WorldHandler
    public boolean update(float step) {
        if (this.worker.getGround() != null && (this.worker.getGround() instanceof TrackWorldGround) && this.playerCar != null && !this.playerCar.isDestroyed() && this.enemyCar != null && !this.enemyCar.isDestroyed()) {
            TrackWorldGround ground = (TrackWorldGround) this.worker.getGround();
            float finish = ground.getFinishLine();
            float speedFactor = this.playerCar.getSpeed() / 100.0f;
            float pos = this.playerCar.getFrontWheel().getPosition().x;
            float enemyPos = this.enemyCar.getFrontWheel().getPosition().x;
            float from = finish + ((-6.0f) * speedFactor);
            float to = finish + (4.0f * speedFactor);
            float delta = Math.abs(pos - enemyPos);
            if (delta > 5.0f && !this.started) {
                return true;
            }
            if (pos >= from && pos < finish) {
                float k = (pos - from) / (finish - from);
                this.worker.setTimeScale(Interpolation.pow2Out.apply(1.0f, 0.04f, k));
                if (!this.started) {
                    this.started = true;
                }
            }
            if (pos > finish && pos < to) {
                float k2 = (pos - finish) / (to - finish);
                this.worker.setTimeScale(Interpolation.pow2In.apply(0.04f, 1.0f, k2));
            }
            if (pos >= to) {
                this.worker.setTimeScale(1.0f);
                if (this.started) {
                    this.started = false;
                }
                return false;
            }
            return true;
        }
        return false;
    }

    @Override // mobi.sr.game.world.WorldHandler
    public void onDataReceived(Object data) {
    }

    @Override // mobi.sr.game.world.WorldHandler
    public void destroy() {
        this.worker = null;
        this.playerCar = null;
        this.enemyCar = null;
    }
}
