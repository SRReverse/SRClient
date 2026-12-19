package mobi.sr.game.car.physics.part;

import com.badlogic.gdx.physics.box2d.World;
import mobi.sr.game.car.physics.ICar;
import mobi.sr.game.utils.observer.Observable;
import mobi.sr.game.world.WorldEvent;
import net.engio.mbassy.bus.MBassador;

/* JADX INFO: loaded from: classes3.dex */
public abstract class ACarPart extends Observable implements ICarPart {
    private MBassador<WorldEvent> bus;
    private ICar parent;
    private World world;
    private boolean isReady = false;
    private boolean onlyCalculation = false;

    public ACarPart(World world, ICar parent, MBassador<WorldEvent> bus) {
        this.world = null;
        this.parent = null;
        this.world = world;
        this.parent = parent;
        this.bus = bus;
    }

    @Override // mobi.sr.game.car.physics.part.ICarPart
    public MBassador<WorldEvent> getBus() {
        return this.bus;
    }

    @Override // mobi.sr.game.car.physics.part.ICarPart
    public ICar getParent() {
        return this.parent;
    }

    public World getWorld() {
        return this.world;
    }

    @Override // mobi.sr.game.car.physics.part.ICarPart
    public boolean isReady() {
        return this.isReady;
    }

    @Override // mobi.sr.game.car.physics.part.ICarPart
    public void setReady(boolean isReady) {
        this.isReady = isReady;
    }
}
