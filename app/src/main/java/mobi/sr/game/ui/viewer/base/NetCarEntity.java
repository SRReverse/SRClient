package mobi.sr.game.ui.viewer.base;

import com.badlogic.gdx.math.Vector2;
import mobi.sr.game.car.physics.Car;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.race.net.CarNetEvent;
import mobi.sr.logic.world.TimesOfDay;

/* JADX INFO: loaded from: classes.dex */
@Deprecated
public class NetCarEntity extends CarEntity {
    private float elapsedTime;
    private boolean host;
    private long lobbyId;
    private boolean remote;
    private boolean timeSynced;

    public NetCarEntity(WorldViewer parent, UserCar userCar, Vector2 position, TimesOfDay timesOfDay, float z, boolean enableHeadlight, boolean useCamera, long lobbyId, boolean host) {
        this(parent, userCar, position, timesOfDay, z, enableHeadlight, useCamera, lobbyId, host, false);
    }

    public NetCarEntity(WorldViewer parent, UserCar userCar, Vector2 position, TimesOfDay timesOfDay, float z, boolean enableHeadlight, boolean useCamera, long lobbyId, boolean host, boolean remote) {
        this.remote = false;
        this.host = false;
        this.timeSynced = false;
        this.lobbyId = 0L;
        if (parent == null) {
            throw new IllegalArgumentException("patent cannot be null");
        }
        this.parent = parent;
        this.userCar = userCar;
        this.remote = remote;
        this.lobbyId = lobbyId;
        this.host = host;
        Car.loadNet(userCar, position, useCamera, lobbyId, remote, host);
        initialize(null, timesOfDay, z, enableHeadlight);
    }

    public boolean isRemote() {
        return this.remote;
    }

    public float getElapsedTime() {
        return this.elapsedTime;
    }

    public void onCarNetEvent(CarNetEvent event) {
    }

    @Override // mobi.sr.game.ui.viewer.base.CarEntity, com.badlogic.gdx.utils.Disposable
    public void dispose() {
        super.dispose();
    }
}
