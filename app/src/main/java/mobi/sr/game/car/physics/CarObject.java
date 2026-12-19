package mobi.sr.game.car.physics;

import mobi.sr.game.world.WorldManager;
import mobi.sr.game.world.WorldObject;

/* JADX INFO: loaded from: classes3.dex */
public abstract class CarObject implements WorldObject<CarData, CarControl> {
    protected WorldManager manager;
    protected String pid = "";

    @Override // mobi.sr.game.world.WorldObject
    public CarObject init(WorldManager manager) {
        this.manager = manager;
        return this;
    }

    public WorldManager getManager() {
        return this.manager;
    }

    public String getPid() {
        return this.pid;
    }

    public CarObject getWrapped() {
        return this;
    }

    public CarObject getLast() {
        CarObject car = this;
        while (car != car.getWrapped()) {
            car = car.getWrapped();
        }
        return car;
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
    }
}
