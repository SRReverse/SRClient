package mobi.sr.game.ground.physics;

import com.badlogic.gdx.physics.box2d.World;
import mobi.sr.logic.race.track.Track;

/* JADX INFO: loaded from: classes3.dex */
public class WorldGroundFactory {
    private WorldGroundFactory() {
    }

    public static WorldGroundFactory newInstance() {
        WorldGroundFactory instance = new WorldGroundFactory();
        return instance;
    }

    /* JADX WARN: Multi-variable type inference failed */
    public <T> IGround createGround(World world, IGround.GroundType type, T t) {
        switch (type) {
            case GARAGE:
                return new GarageWorldGround(world, null);
            case DYNO:
                return new DynoWorldGround(world, null);
            case ENEMY:
                return new EnemyWorldGround(world, null);
            case TRACK:
                return new TrackWorldGround(world, (Track) t);
            default:
                return null;
        }
    }
}
