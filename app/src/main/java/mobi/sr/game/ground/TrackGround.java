package mobi.sr.game.ground;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.PolygonBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.physics.box2d.Fixture;
import com.badlogic.gdx.physics.box2d.Manifold;
import com.badlogic.gdx.physics.box2d.WorldManifold;
import com.badlogic.gdx.utils.Array;
import mobi.sr.common.enums.TrackType;
import mobi.sr.game.SRGame;
import mobi.sr.game.graphics.GameTexture;
import mobi.sr.game.ground.physics.IGround;
import mobi.sr.game.ground.physics.PointFloatArray;
import mobi.sr.game.res.SRAtlasNames;
import mobi.sr.game.ui.viewer.base.Ground;
import mobi.sr.game.ui.viewer.base.GroundBuilder;
import mobi.sr.game.ui.viewer.base.WorldViewer;
import mobi.sr.game.world.WorldManager;
import mobi.sr.logic.race.track.Track;

/* JADX INFO: loaded from: classes3.dex */
public class TrackGround extends Ground {
    public static final float BACK_POSITION = 0.3f;
    public static final float DISTANCE_MIN = 100.0f;
    public static final float START_POSITION = 9.0f;
    private TextureRegion backLine;
    private float backLineHeight;
    private float backLineWidth;
    private Array<BackgroundTexture> backgrounds;
    private float cameraX;
    private float distance;
    private float distanceBrake;
    private float distanceStop;
    private TextureRegion finishLine;
    private float finishLineHeight;
    private float finishLineWidth;
    private float finishLineX;
    private float finishLineY;
    private GameTexture groundTexture;
    ShaderProgram lastShader;
    private VertexFloatArray polygonVertices;
    private int segmentCount;
    private int segmentIndex;
    ShaderProgram shaderAjpg;
    private float start;
    private TextureRegion startLine;
    private float startLineHeight;
    private float startLineWidth;
    private TrackType trackType;
    private static final String TAG = TrackGround.class.getSimpleName();

    private TrackGround(WorldViewer parent) {
        super(parent);
        this.trackType = TrackType.ASPHALT;
        this.cameraX = 0.0f;
        this.segmentIndex = 0;
        this.segmentCount = 1;
        this.shaderAjpg = SRGame.getInstance().getShaderAjpg();
    }

    @Override // mobi.sr.game.ui.viewer.base.Ground
    public void update(float delta) {
    }

    private void computeBounds() {
        float x1 = this.parent.getWorldCamera().getWorldX();
        float x2 = this.parent.getWorldCamera().getWorldRight();
        int segmentsFull = this.polygonVertices.getPointCount() / 4;
        float cx1 = this.polygonVertices.getX(this.segmentIndex * 4);
        if (cx1 < x1) {
            for (int nextSegmentIndex = this.segmentIndex + 1; nextSegmentIndex < segmentsFull; nextSegmentIndex++) {
                float tx = this.polygonVertices.getX(nextSegmentIndex * 4);
                if (!(tx <= x1)) {
                    break;
                }
                this.segmentIndex = nextSegmentIndex;
            }
        } else if (cx1 > x1) {
            for (int nextSegmentIndex2 = this.segmentIndex - 1; nextSegmentIndex2 >= 0; nextSegmentIndex2--) {
                float tx2 = this.polygonVertices.getX(nextSegmentIndex2 * 4);
                this.segmentIndex = nextSegmentIndex2;
                if (tx2 <= x1) {
                    break;
                }
            }
        }
        this.segmentCount = 1;
        while (this.segmentCount < segmentsFull - this.segmentIndex) {
            int lastSegmentIndex = (this.segmentIndex + this.segmentCount) - 1;
            float tx3 = this.polygonVertices.getX((lastSegmentIndex * 4) + 3);
            if (!(tx3 > x2)) {
                this.segmentCount++;
            } else {
                return;
            }
        }
    }

    @Override // mobi.sr.game.ui.viewer.base.Ground
    public void draw(PolygonBatch batch) {
        computeBounds();
        batch.setColor(Color.WHITE);
        this.cameraX = this.parent.getWorldCamera().getWorldX();
        float cameraW = this.parent.getWorldCamera().getWorldWidth();
        this.lastShader = batch.getShader();
        int size = this.backgrounds.size;
        for (int i = 0; i < size; i++) {
            BackgroundTexture background = this.backgrounds.get(i);
            if (background.isAjpg()) {
                batch.setShader(this.shaderAjpg);
                drawOnWindowHorizontalTile(batch, background.getTexture(), this.parent.getWorldCamera().getWorldX(), this.parent.getWorldCamera().getWorldWidth(), background.getWorldOffsetTop() + (this.parent.getWorldCamera().getWorldTop() - background.getWorldHeight()), background.getWorldWidth(), background.getWorldHeight(), background.getWorldOffsetXFactor());
                batch.setShader(this.lastShader);
            } else {
                drawOnWindowHorizontalTile(batch, background.getTexture(), this.parent.getWorldCamera().getWorldX(), this.parent.getWorldCamera().getWorldWidth(), background.getWorldOffsetTop() + (this.parent.getWorldCamera().getWorldTop() - background.getWorldHeight()), background.getWorldWidth(), background.getWorldHeight(), background.getWorldOffsetXFactor());
            }
        }
        if (this.groundTexture.isAjpg()) {
            batch.setShader(this.shaderAjpg);
            batch.draw(this.groundTexture.getTexture(), this.polygonVertices.items, this.segmentIndex * 20, this.segmentCount * 20);
            batch.setShader(this.lastShader);
        } else {
            batch.draw(this.groundTexture.getTexture(), this.polygonVertices.items, this.segmentIndex * 20, this.segmentCount * 20);
        }
        if (this.cameraX <= cameraW) {
            batch.draw(this.backLine, 0.3f, this.finishLineY, this.backLineWidth, this.backLineHeight);
            batch.draw(this.startLine, 9.0f, this.finishLineY, this.startLineWidth, this.startLineHeight);
        } else if (this.finishLineX + this.finishLineWidth >= this.cameraX && this.finishLineX <= this.cameraX + cameraW) {
            batch.draw(this.finishLine, this.finishLineX, this.finishLineY, this.finishLineWidth, this.finishLineHeight);
        }
    }

    @Override // mobi.sr.game.ui.viewer.base.Ground
    public void drawDebug(ShapeRenderer renderer) {
        float x1 = this.parent.getWorldCamera().getWorldX();
        float x2 = this.parent.getWorldCamera().getWorldRight();
        float[] v = this.polygonVertices.items;
        int count = this.polygonVertices.size / 20;
        renderer.setColor(Color.PINK);
        for (int i = 0; i < count; i++) {
            int vertex = i * 20;
            int v1 = vertex + 5;
            int v2 = vertex + 10;
            int v3 = vertex + 15;
            if (!(v[vertex] > x2) && !(v[v3] < x1)) {
                renderer.line(v[vertex], v[vertex + 1], v[v1], v[v1 + 1]);
                renderer.line(v[v1], v[v1 + 1], v[v2], v[v2 + 1]);
                renderer.line(v[v2], v[v2 + 1], v[v3], v[v3 + 1]);
                renderer.line(v[v3], v[v3 + 1], v[vertex], v[vertex + 1]);
                renderer.line(v[v1], v[v1 + 1], v[v3], v[v3 + 1]);
            }
        }
        renderer.setColor(Color.RED);
        renderer.circle(this.start, 0.0f, 0.25f, 16);
        renderer.circle(this.start + this.distance, 0.0f, 0.25f, 16);
        renderer.circle(this.start + this.distance + this.distanceBrake, 0.0f, 0.25f, 16);
    }

    @Override // mobi.sr.game.objects.IObject
    public void startContact(Fixture fixtureContact, WorldManifold mainfold) {
    }

    @Override // mobi.sr.game.objects.IObject
    public void endContact(Fixture fixtureContact, WorldManifold mainfold) {
    }

    @Override // mobi.sr.game.objects.IObject
    public void preSlove(Fixture fixtureContact, WorldManifold worldManifold, Manifold oldManifold) {
    }

    @Override // mobi.sr.game.ui.viewer.base.Ground, com.badlogic.gdx.utils.Disposable
    public void dispose() {
        super.dispose();
        this.polygonVertices.clear();
        this.polygonVertices = null;
    }

    @Override // mobi.sr.game.ui.viewer.base.Ground
    public float getPrefCameraHeight() {
        return 7.0f;
    }

    @Override // mobi.sr.game.ui.viewer.base.Ground
    public float getMinCameraX() {
        return 0.0f;
    }

    @Override // mobi.sr.game.ui.viewer.base.Ground
    public float getMaxCameraX() {
        return this.start + this.distance + this.distanceBrake + this.distanceStop;
    }

    @Override // mobi.sr.game.ui.viewer.base.Ground
    public float getMinCameraY() {
        return 0.0f;
    }

    @Override // mobi.sr.game.ui.viewer.base.Ground
    public float getMaxCameraY() {
        return 0.0f;
    }

    @Override // mobi.sr.game.ui.viewer.base.Ground
    public PointFloatArray getPolyline() {
        return this.ground.getPolyline();
    }

    public float getStart() {
        return this.start;
    }

    public float getDistance() {
        return this.distance;
    }

    public float getFinishLine() {
        return this.start + this.distance;
    }

    public float getStopLine() {
        return this.start + this.distance + this.distanceBrake;
    }

    public TrackType getTrackType() {
        return this.trackType;
    }

    public static class BackgroundTexture extends GameTexture {
        private float worldOffsetTop;
        private float worldOffsetXFactor;

        public float getWorldOffsetTop() {
            return this.worldOffsetTop;
        }

        public void setWorldOffsetTop(float worldOffsetTop) {
            this.worldOffsetTop = worldOffsetTop;
        }

        public float getWorldOffsetXFactor() {
            return this.worldOffsetXFactor;
        }

        public void setWorldOffsetXFactor(float worldOffsetXFactor) {
            this.worldOffsetXFactor = worldOffsetXFactor;
        }
    }

    public static class Builder extends GroundBuilder {
        private Array<BackgroundTexture> backgrounds;
        private float finishLineY1;
        private float finishLineY2;
        private IGround ground;
        private GameTexture groundTexture;
        private float groundY;
        private VertexFloatArray polygonVertices;
        private Track track;
        private float start = 6.0f;
        private float distanceStop = 10.0f;

        public void setTrack(TrackGroundInfo track) {
            this.track = track.getTrack();
            if (track.isGroundExists()) {
                String fileNameGround = track.getFileNameGround();
                GameTexture ground = new GameTexture();
                ground.setTexture(SRGame.getInstance().getTexture(fileNameGround));
                ground.setAjpg(fileNameGround.toLowerCase().endsWith(".a.jpg"));
                ground.setWorldWidth(this.track.getGroundWidth());
                ground.setWorldHeight(this.track.getGroundHeight());
                this.groundTexture = ground;
                this.groundY = this.track.getGroundOffset();
            } else {
                this.groundTexture = null;
            }
            this.finishLineY1 = this.track.getFinishLineY1();
            this.finishLineY2 = this.track.getFinishLineY2();
            this.backgrounds = new Array<>();
            int size = track.getBackgroundsSize();
            for (int i = 0; i < size; i++) {
                TrackGroundInfo.BackgroundInfo info = track.getBackground(i);
                String fileName = info.getFileName();
                BackgroundTexture background = new BackgroundTexture();
                background.setTexture(SRGame.getInstance().getTexture(fileName));
                background.setAjpg(fileName.toLowerCase().endsWith(".a.jpg"));
                background.setWorldWidth(info.getWorldWidth());
                background.setWorldHeight(info.getWorldHeight());
                background.setWorldOffsetTop(info.getWorldOffsetTop());
                background.setWorldOffsetXFactor(info.getWorldOffsetXFactor());
                this.backgrounds.add(background);
            }
        }

        private void checkParams() {
            if (this.track.getDistance() <= 0.0f) {
                throw new IllegalStateException("length must be > 0");
            }
            if (this.groundTexture == null) {
                throw new IllegalStateException("groundTexture cannot be null");
            }
        }

        @Override // mobi.sr.game.ui.viewer.base.GroundBuilder
        protected Ground build(WorldViewer parent) {
            long time1 = System.nanoTime();
            checkParams();
            this.ground = WorldManager.getInstance().createGround(IGround.GroundType.TRACK, this.track);
            buildVertices();
            TrackGround instance = new TrackGround(parent);
            instance.setGround(this.ground);
            TextureAtlas atlasRace = SRGame.getInstance().getAtlas(SRAtlasNames.RACE);
            TextureRegion finishLine = atlasRace.findRegion("finish_line");
            instance.finishLine = finishLine;
            instance.finishLineX = this.start + this.track.getDistance();
            System.out.println("track.getDistance() = " + this.track.getDistance());
            System.out.println("instance.finishLineX = " + instance.finishLineX);
            instance.finishLineY = this.finishLineY1 - this.groundY;
            instance.finishLineHeight = this.finishLineY2 - this.finishLineY1;
            instance.finishLineWidth = instance.finishLineHeight * (finishLine.getRegionWidth() / finishLine.getRegionHeight());
            TextureRegion startLine = atlasRace.findRegion("start_line");
            instance.startLine = startLine;
            instance.startLineHeight = this.finishLineY2 - this.finishLineY1;
            instance.startLineWidth = instance.startLineHeight * (startLine.getRegionWidth() / startLine.getRegionHeight());
            TextureRegion backLine = atlasRace.findRegion("back_line");
            instance.backLine = backLine;
            instance.backLineHeight = this.finishLineY2 - this.finishLineY1;
            instance.backLineWidth = instance.backLineHeight * (backLine.getRegionWidth() / backLine.getRegionHeight());
            instance.groundTexture = this.groundTexture;
            instance.backgrounds = this.backgrounds;
            instance.start = this.start;
            instance.distance = this.track.getDistance();
            instance.distanceBrake = this.track.getBrakeDistance();
            instance.distanceStop = this.distanceStop;
            instance.polygonVertices = this.polygonVertices;
            instance.trackType = this.track.getType();
            long time2 = System.nanoTime();
            Gdx.app.debug(TrackGround.TAG, String.format("buildTime: %d ms (%d ns)", Long.valueOf((time2 - time1) / 1000000), Long.valueOf(time2 - time1)));
            return instance;
        }

        private void buildVertices() {
            this.polygonVertices = new VertexFloatArray();
            float trackY = this.groundY;
            float textureWidth = this.groundTexture.getWorldWidth();
            float textureHeight = this.groundTexture.getWorldHeight();
            int count = this.ground.getPolyline().getPointCount() - 2;
            float tx = 0.0f;
            float wx = 0.0f;
            PointFloatArray p = this.ground.getPolyline();
            VertexFloatArray v = this.polygonVertices;
            float[] pv = p.items;
            for (int i = 1; i <= count; i++) {
                float px1 = pv[i * 2];
                float px2 = pv[(i * 2) + 2];
                float py1 = pv[(i * 2) + 1];
                float py2 = pv[(i * 2) + 3];
                do {
                    float dx = px2 - wx;
                    float rtx = textureWidth - tx;
                    if (dx >= rtx) {
                        float wy = py1 + (((py2 - py1) * (wx - px1)) / (px2 - px1));
                        float y1 = wy - trackY;
                        float y2 = y1 + textureHeight;
                        v.add(wx, y1, tx / textureWidth, 1.0f);
                        v.add(wx, y2, tx / textureWidth, 0.0f);
                        wx += rtx;
                        float tx2 = tx + rtx;
                        float wy2 = py1 + (((py2 - py1) * (wx - px1)) / (px2 - px1));
                        float y3 = wy2 - trackY;
                        float y4 = y3 + textureHeight;
                        v.add(wx, y4, tx2 / textureWidth, 0.0f);
                        v.add(wx, y3, tx2 / textureWidth, 1.0f);
                        tx = 0.0f;
                    } else {
                        float wy3 = py1 + (((py2 - py1) * (wx - px1)) / (px2 - px1));
                        float y5 = wy3 - trackY;
                        float y6 = y5 + textureHeight;
                        v.add(wx, y5, tx / textureWidth, 1.0f);
                        v.add(wx, y6, tx / textureWidth, 0.0f);
                        wx += dx;
                        tx += dx;
                        float y7 = py2 - trackY;
                        float y8 = y7 + textureHeight;
                        v.add(px2, y8, tx / textureWidth, 0.0f);
                        v.add(px2, y7, tx / textureWidth, 1.0f);
                    }
                } while (wx < px2);
            }
        }
    }
}
