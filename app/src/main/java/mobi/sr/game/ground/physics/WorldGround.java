package mobi.sr.game.ground.physics;

import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.Manifold;
import com.badlogic.gdx.physics.box2d.World;
import com.badlogic.gdx.physics.box2d.WorldManifold;
import mobi.sr.game.objects.ObjectType;

/* JADX INFO: loaded from: classes3.dex */
public abstract class WorldGround<T> implements IGround {
    private World world;
    private PointFloatArray polyline = new PointFloatArray();

    protected abstract void build(T t);

    public WorldGround(World world, T info) {
        this.world = world;
        build(info);
    }

    public World getWorld() {
        return this.world;
    }

    @Override // mobi.sr.game.ground.physics.IGround
    public PointFloatArray getPolyline() {
        return this.polyline;
    }

    public WorldGround setPolyline(PointFloatArray polyline) {
        this.polyline = polyline;
        return this;
    }

    @Override // mobi.sr.game.objects.IObject
    public void startContact(Fixture fixtureContact, WorldManifold manifold) {
    }

    @Override // mobi.sr.game.objects.IObject
    public void endContact(Fixture fixtureContact, WorldManifold manifold) {
    }

    @Override // mobi.sr.game.objects.IObject
    public void preSlove(Fixture fixtureContact, WorldManifold worldManifold, Manifold oldManifold) {
    }

    @Override // mobi.sr.game.objects.IObject
    public ObjectType getType() {
        return ObjectType.GROUND;
    }
}
