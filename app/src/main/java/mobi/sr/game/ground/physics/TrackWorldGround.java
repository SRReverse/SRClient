package mobi.sr.game.ground.physics;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.physics.box2d.Body;
import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.ChainShape;
import com.badlogic.gdx.physics.box2d.FixtureDef;
import com.badlogic.gdx.physics.box2d.World;
import mobi.sr.common.enums.TrackType;
import mobi.sr.game.utils.ImprovedNoise;
import mobi.sr.logic.race.track.Track;

/* JADX INFO: loaded from: classes3.dex */
public class TrackWorldGround extends WorldGround<Track> {
    public static final float DISTANCE_STOP = 10.0f;
    public static final float WALL_HEIGHT = 8.0f;
    private Body body;
    private float finishLine;
    private final float start;
    private float stopLine;
    private TrackType trackType;

    public TrackWorldGround(World world, Track info) {
        super(world, info);
        this.start = 6.0f;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // mobi.sr.game.ground.physics.WorldGround
    public void build(Track info) {
        this.trackType = info.getType();
        buildTrack(info);
        ChainShape shape = new ChainShape();
        FixtureDef fixture = new FixtureDef();
        fixture.density = 1.0f;
        fixture.friction = info.getGroundFriction();
        fixture.restitution = 0.0f;
        fixture.shape = shape;
        shape.createChain(getPolyline().toArray());
        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.StaticBody;
        this.body = getWorld().createBody(bodyDef);
        this.body.createFixture(fixture);
        shape.dispose();
        this.body.setUserData(this);
    }

    public float getFinishLine() {
        return this.finishLine;
    }

    public float getStopLine() {
        return this.stopLine;
    }

    @Override // mobi.sr.game.ground.physics.IGround
    public IGround.GroundType getGroundType() {
        return IGround.GroundType.TRACK;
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

    public TrackType getTrackType() {
        return this.trackType;
    }

    private void buildTrack(Track info) {
        ImprovedNoise perlin = new ImprovedNoise();
        perlin.setSeed(0);
        perlin.setFrequency(info.getFrequency());
        perlin.setPersistence(info.getPersistence());
        perlin.setLacunarity(info.getLacunarity());
        perlin.setOctaveCount(info.getOctaveCount());
        float step = info.getGroundStep();
        getClass();
        float distance = info.getDistance();
        float distanceBrake = info.getBrakeDistance();
        this.finishLine = 6.0f + distance;
        this.stopLine = this.finishLine + distanceBrake;
        PointFloatArray polyline = new PointFloatArray(MathUtils.ceil((6.0f + distance) / step) + 20);
        setPolyline(polyline);
        getPolyline().add(-2.0f, 8.0f);
        getPolyline().add(-2.0f, 0.0f);
        getPolyline().add(6.0f, 0.0f);
        float sdistance = step * MathUtils.ceil(30.0f / step);
        for (float x = 6.0f + step; x < 6.0f + sdistance; x += step) {
            float alpha = (x - 6.0f) / sdistance;
            float py = (float) perlin.getValue(x, 0.0d, 0.0d);
            getPolyline().add(x, py * alpha);
        }
        for (float x2 = 6.0f + sdistance; x2 <= (6.0f + distance) - sdistance; x2 += step) {
            getPolyline().add(x2, (float) perlin.getValue(x2, 0.0d, 0.0d));
        }
        for (float x3 = ((6.0f + distance) - sdistance) + step; x3 < 6.0f + distance; x3 += step) {
            float alpha2 = (((x3 - 6.0f) - distance) + sdistance) / sdistance;
            float py2 = (float) perlin.getValue(x3, 0.0d, 0.0d);
            getPolyline().add(x3, (1.0f - alpha2) * py2);
        }
        getPolyline().add(6.0f + distance, 0.0f);
        getPolyline().add(6.0f + distance + distanceBrake, 0.0f);
        getPolyline().add(6.0f + distance + distanceBrake + 10.0f, 0.0f);
        getPolyline().add(6.0f + distance + distanceBrake + 10.0f, 8.0f);
    }
}
