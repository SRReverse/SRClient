package mobi.sr.game.ground.physics;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.ChainShape;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.World;

/* JADX INFO: loaded from: classes3.dex */
public class EnemyWorldGround extends WorldGround<Void> {
    private Body body;

    public EnemyWorldGround(World world, Void info) {
        super(world, info);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // mobi.sr.game.ground.physics.WorldGround
    public void build(Void info) {
        ChainShape shape = new ChainShape();
        shape.createChain(new Vector2[]{new Vector2(-64.0f, 3.0f), new Vector2(-64.0f, 0.0f), new Vector2(64.0f, 0.0f), new Vector2(64.0f, 3.0f)});
        getPolyline().add(-64.0f, 0.0f);
        getPolyline().add(64.0f, 0.0f);
        FixtureDef fixDef = new FixtureDef();
        fixDef.shape = shape;
        fixDef.density = 0.0f;
        fixDef.friction = 50.0f;
        fixDef.restitution = 0.0f;
        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.StaticBody;
        this.body = getWorld().createBody(bodyDef);
        this.body.setUserData(this);
        this.body.createFixture(fixDef);
        shape.dispose();
    }

    @Override // mobi.sr.game.ground.physics.IGround
    public IGround.GroundType getGroundType() {
        return IGround.GroundType.ENEMY;
    }

    @Override // mobi.sr.game.objects.IDestroyable
    public void destroy(World world) {
        if (this.body != null) {
            world.destroyBody(this.body);
            this.body = null;
        }
        if (getPolyline() != null) {
            getPolyline().clear();
        }
    }
}
