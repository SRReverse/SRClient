package mobi.sr.game.ground;

import com.badlogic.gdx.assets.loaders.TextureLoader;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.PolygonBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.Manifold;
import com.badlogic.gdx.physics.box2d.WorldManifold;
import java.util.HashMap;
import mobi.square.res.IRequiredAssets;
import mobi.square.res.RequiredAssets;
import mobi.square.res.Resource;
import mobi.sr.game.SRConfig;
import mobi.sr.game.SRGame;
import mobi.sr.game.ground.physics.IGround;
import mobi.sr.game.ground.physics.PointFloatArray;
import mobi.sr.game.ui.viewer.base.Ground;
import mobi.sr.game.ui.viewer.base.GroundBuilder;
import mobi.sr.game.ui.viewer.base.WorldViewer;
import mobi.sr.game.world.WorldManager;
import mobi.sr.logic.world.TimesOfDay;

/* JADX INFO: loaded from: classes3.dex */
public class EnemyGround extends Ground {
    private static final float TEXTURE_GROUND_H = 5.5f;
    private static final float TEXTURE_GROUND_W = 13.098147f;
    private static final float TEXTURE_GROUND_Y = -0.5f;
    private Texture groundTexture;
    private static final HashMap<TimesOfDay, String> TEXTURES_GROUND = new HashMap<>();

    static {
        TEXTURES_GROUND.put(TimesOfDay.MORNING, "images/tracks/enemy_winter_day.ktx");
        TEXTURES_GROUND.put(TimesOfDay.DAY, "images/tracks/enemy_winter_day.ktx");
        TEXTURES_GROUND.put(TimesOfDay.EVENING, "images/tracks/enemy_winter_twilight.ktx");
        TEXTURES_GROUND.put(TimesOfDay.NIGHT, "images/tracks/enemy_winter_night.ktx");
    }

    private EnemyGround(WorldViewer parent, TimesOfDay timesOfDay) {
        super(parent);
        this.groundTexture = SRGame.getInstance().getTexture(TEXTURES_GROUND.get(timesOfDay));
    }

    @Override // mobi.sr.game.ui.viewer.base.Ground
    public IGround attach() {
        return WorldManager.getInstance().createGround(IGround.GroundType.ENEMY, null);
    }

    @Override // mobi.sr.game.ui.viewer.base.Ground
    public void update(float delta) {
    }

    @Override // mobi.sr.game.ui.viewer.base.Ground
    public float getPrefCameraHeight() {
        return TEXTURE_GROUND_H;
    }

    @Override // mobi.sr.game.objects.IObject
    public void startContact(Fixture fixtureContact, WorldManifold mainfold) {
    }

    @Override // mobi.sr.game.objects.IObject
    public void endContact(Fixture fixtureContact, WorldManifold mainfold) {
    }

    @Override // mobi.sr.game.ui.viewer.base.Ground
    public void draw(PolygonBatch batch) {
        drawOnWindowHorizontalTile(batch, this.groundTexture, this.parent.getWorldCamera().getWorldX(), this.parent.getWorldCamera().getWorldWidth(), TEXTURE_GROUND_Y, TEXTURE_GROUND_W, TEXTURE_GROUND_H, 1.0f);
    }

    @Override // mobi.sr.game.ui.viewer.base.Ground, com.badlogic.gdx.utils.Disposable
    public void dispose() {
        super.dispose();
    }

    @Override // mobi.sr.game.ui.viewer.base.Ground
    public float getMinCameraX() {
        return 0.0f;
    }

    @Override // mobi.sr.game.ui.viewer.base.Ground
    public float getMaxCameraX() {
        return 0.0f;
    }

    @Override // mobi.sr.game.ui.viewer.base.Ground
    public float getMinCameraY() {
        return TEXTURE_GROUND_Y;
    }

    @Override // mobi.sr.game.ui.viewer.base.Ground
    public float getMaxCameraY() {
        return 5.0f;
    }

    @Override // mobi.sr.game.ui.viewer.base.Ground
    public PointFloatArray getPolyline() {
        return this.ground.getPolyline();
    }

    public static IRequiredAssets getRequiredAssets(TimesOfDay timesOfDay) {
        if (timesOfDay == null) {
            timesOfDay = TimesOfDay.DAY;
        }
        RequiredAssets assets = new RequiredAssets();
        TextureLoader.TextureParameter parameter = new TextureLoader.TextureParameter();
        parameter.minFilter = SRConfig.FILTER_MIN;
        parameter.magFilter = SRConfig.FILTER_MAG;
        assets.addRequiredAsset(Resource.newAsset(TEXTURES_GROUND.get(timesOfDay), Texture.class, parameter));
        return assets;
    }

    public static class Builder extends GroundBuilder {
        private TimesOfDay timesOfDay = null;

        public TimesOfDay getTimesOfDay() {
            return this.timesOfDay;
        }

        public void setTimesOfDay(TimesOfDay timesOfDay) {
            this.timesOfDay = timesOfDay;
        }

        @Override // mobi.sr.game.ui.viewer.base.GroundBuilder
        protected Ground build(WorldViewer parent) {
            return new EnemyGround(parent, this.timesOfDay);
        }
    }

    @Override // mobi.sr.game.ui.viewer.base.Ground
    public void drawDebug(ShapeRenderer renderer) {
    }

    @Override // mobi.sr.game.objects.IObject
    public void preSlove(Fixture fixtureContact, WorldManifold worldManifold, Manifold oldManifold) {
    }
}
