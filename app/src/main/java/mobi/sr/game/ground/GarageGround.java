package mobi.sr.game.ground;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.PolygonBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.Manifold;
import com.badlogic.gdx.physics.box2d.WorldManifold;
import com.badlogic.gdx.utils.Array;
import java.util.ArrayList;
import java.util.List;
import mobi.sr.game.SRGame;
import mobi.sr.game.ground.physics.IGround;
import mobi.sr.game.ground.physics.PointFloatArray;
import mobi.sr.game.ui.viewer.base.Ground;
import mobi.sr.game.ui.viewer.base.GroundBuilder;
import mobi.sr.game.ui.viewer.base.WorldViewer;
import mobi.sr.game.world.WorldManager;
import mobi.sr.logic.world.TimesOfDay;

/* JADX INFO: loaded from: classes3.dex */
public class GarageGround extends Ground {
    private static final float OFFSET_Y = -3.9f;
    private static final float TEXTURE_H4 = 2.2375f;
    private static final float TEXTURE_W4 = 3.86f;
    private int _i;
    private int _x;
    private int _y;
    private Array<Texture> groundTextures;
    public static final Vector2 SHOW_CAR_POSITION = new Vector2(7.35f, 0.0f);
    public static final float STOP_CAR_B_POSITION_X = SHOW_CAR_POSITION.x + 0.125f;
    public static final float STOP_CAR_F_POSITION_X = SHOW_CAR_POSITION.x - 0.125f;

    private GarageGround(WorldViewer parent, TimesOfDay timesOfDay) {
        super(parent);
        this.groundTextures = new Array<>(16);
        List<String> list = getTextures(timesOfDay);
        for (String texture : list) {
            this.groundTextures.add(SRGame.getInstance().getTexture(texture));
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    public static List<String> getTextures(TimesOfDay timesOfDay) {
        List<String> result = new ArrayList<>();
        switch (timesOfDay) {
            case DAY:
                result.add("images/garage/day_1.jpg");
                result.add("images/garage/day_2.jpg");
                result.add("images/garage/day_3.jpg");
                result.add("images/garage/day_4.jpg");
                result.add("images/garage/day_5.jpg");
                result.add("images/garage/day_6.jpg");
                result.add("images/garage/day_7.jpg");
                result.add("images/garage/day_8.jpg");
                result.add("images/garage/day_9.jpg");
                result.add("images/garage/day_10.jpg");
                result.add("images/garage/day_11.jpg");
                result.add("images/garage/day_12.jpg");
                result.add("images/garage/day_13.jpg");
                result.add("images/garage/day_14.jpg");
                result.add("images/garage/day_15.jpg");
                result.add("images/garage/day_16.jpg");
                return result;
            case NIGHT:
                result.add("images/garage/night_1.jpg");
                result.add("images/garage/night_2.jpg");
                result.add("images/garage/night_3.jpg");
                result.add("images/garage/night_4.jpg");
                result.add("images/garage/night_5.jpg");
                result.add("images/garage/night_6.jpg");
                result.add("images/garage/night_7.jpg");
                result.add("images/garage/night_8.jpg");
                result.add("images/garage/night_9.jpg");
                result.add("images/garage/night_10.jpg");
                result.add("images/garage/night_11.jpg");
                result.add("images/garage/night_12.jpg");
                result.add("images/garage/night_13.jpg");
                result.add("images/garage/night_14.jpg");
                result.add("images/garage/night_15.jpg");
                result.add("images/garage/night_16.jpg");
                return result;
            case EVENING:
            case MORNING:
                result.add("images/garage/twilight_1.jpg");
                result.add("images/garage/twilight_2.jpg");
                result.add("images/garage/twilight_3.jpg");
                result.add("images/garage/twilight_4.jpg");
                result.add("images/garage/twilight_5.jpg");
                result.add("images/garage/twilight_6.jpg");
                result.add("images/garage/twilight_7.jpg");
                result.add("images/garage/twilight_8.jpg");
                result.add("images/garage/twilight_9.jpg");
                result.add("images/garage/twilight_10.jpg");
                result.add("images/garage/twilight_11.jpg");
                result.add("images/garage/twilight_12.jpg");
                result.add("images/garage/twilight_13.jpg");
                result.add("images/garage/twilight_14.jpg");
                result.add("images/garage/twilight_15.jpg");
                result.add("images/garage/twilight_16.jpg");
                return result;
            default:
                return result;
        }
    }

    @Override // mobi.sr.game.ui.viewer.base.Ground
    public IGround attach() {
        return WorldManager.getInstance().createGround(IGround.GroundType.GARAGE, null);
    }

    @Override // mobi.sr.game.ui.viewer.base.Ground
    public void update(float delta) {
    }

    @Override // mobi.sr.game.ui.viewer.base.Ground
    public float getPrefCameraHeight() {
        return 3.5f;
    }

    @Override // mobi.sr.game.objects.IObject
    public void startContact(Fixture fixtureContact, WorldManifold mainfold) {
    }

    @Override // mobi.sr.game.objects.IObject
    public void endContact(Fixture fixtureContact, WorldManifold mainfold) {
    }

    @Override // mobi.sr.game.ui.viewer.base.Ground
    public void draw(PolygonBatch batch) {
        this._x = 0;
        this._y = 0;
        this._i = 0;
        while (this._i < 16) {
            this._x++;
            if (this._i % 4 == 0) {
                this._x = 0;
                this._y--;
            }
            batch.draw(this.groundTextures.get(this._i), this._x * TEXTURE_W4, 1.11875f + ((this._y * TEXTURE_H4) - OFFSET_Y), TEXTURE_W4, TEXTURE_H4);
            this._i++;
        }
    }

    @Override // mobi.sr.game.ui.viewer.base.Ground, com.badlogic.gdx.utils.Disposable
    public void dispose() {
        super.dispose();
        this.groundTextures.clear();
        this.groundTextures = null;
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
        return -10.0f;
    }

    @Override // mobi.sr.game.ui.viewer.base.Ground
    public float getMaxCameraY() {
        return 10.0f;
    }

    @Override // mobi.sr.game.ui.viewer.base.Ground
    public PointFloatArray getPolyline() {
        return this.ground.getPolyline();
    }

    @Override // mobi.sr.game.ui.viewer.base.Ground
    public void drawDebug(ShapeRenderer renderer) {
    }

    @Override // mobi.sr.game.objects.IObject
    public void preSlove(Fixture fixtureContact, WorldManifold worldManifold, Manifold oldManifold) {
    }

    public static class Builder extends GroundBuilder {
        private TimesOfDay timesOfDay = TimesOfDay.DAY;

        public TimesOfDay getTimesOfDay() {
            return this.timesOfDay;
        }

        public void setTimesOfDay(TimesOfDay timesOfDay) {
            this.timesOfDay = timesOfDay;
        }

        @Override // mobi.sr.game.ui.viewer.base.GroundBuilder
        protected Ground build(WorldViewer parent) {
            return new GarageGround(parent, this.timesOfDay);
        }
    }

    /* JADX INFO: loaded from: classes.dex */
    @Deprecated
    public static class DustRender {
        private float dtime;
        private float height;
        private Texture texture;
        private float time;
        private float width;
        private float x;
        private float y;
        private float ox = 0.0f;
        private float oy = 0.0f;
        private float sx = 0.0f;
        private float sy = 0.0f;
        private float ex = 0.0f;
        private float ey = 0.0f;
        private float radius = 0.25f;
        private float speed = 0.1f;

        public DustRender(Texture texture, float x, float y, float width, float height) {
            this.texture = texture;
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }

        public void update(float delta) {
            this.time += delta;
            float t = this.time / this.dtime;
            if (t > 1.0f) {
                t = 1.0f;
            }
            this.ox = this.sx + ((this.ex - this.sx) * t);
            this.oy = this.sy + ((this.ey - this.sy) * t);
            if (this.time >= this.dtime) {
                this.time = 0.0f;
                this.sx = this.ex;
                this.sy = this.ey;
                float radians = MathUtils.random(0.0f, 6.2831855f);
                float cos = (float) Math.cos(radians);
                float sin = (float) Math.sin(radians);
                this.ex = this.radius * cos;
                this.ey = this.radius * sin;
                float len = Vector2.len(this.ex - this.sx, this.ey - this.sy);
                this.dtime = len / this.speed;
                if (this.dtime <= 0.0f) {
                    this.time = 1.0f;
                    this.dtime = 1.0f;
                }
            }
        }

        public void draw(Batch batch) {
            batch.draw(this.texture, this.ox + this.x, this.oy + this.y, this.width, this.height);
        }

        public float getRadius() {
            return this.radius;
        }

        public void setRadius(float radius) {
            this.radius = radius;
        }

        public float getSpeed() {
            return this.speed;
        }

        public void setSpeed(float speed) {
            this.speed = speed;
        }
    }
}
