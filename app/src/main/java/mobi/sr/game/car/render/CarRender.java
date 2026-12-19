package mobi.sr.game.car.render;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.ExtendedBatch;
import com.badlogic.gdx.graphics.g2d.HSL;
import com.badlogic.gdx.graphics.g2d.PolygonBatch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.IntArray;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import mobi.square.common.net.Pack;
import mobi.square.graphics.GLUtils;
import mobi.square.net.GdxPackListener;
import mobi.sr.game.SRGame;
import mobi.sr.game.car.effects.IEffect;
import mobi.sr.game.car.light.ILight;
import mobi.sr.game.car.light.LightFactory;
import mobi.sr.game.car.physics.CarControl;
import mobi.sr.game.car.physics.CarData;
import mobi.sr.game.car.render.effects.EffectRenderBase;
import mobi.sr.game.car.render.effects.ExhaustGasEffect;
import mobi.sr.game.event.WorldCarEvent;
import mobi.sr.game.graphics.CarAtlas;
import mobi.sr.game.graphics.MultiTextureBatch;
import mobi.sr.game.logic.GameController;
import mobi.sr.game.res.AssetCache;
import mobi.sr.game.res.SRAtlasNames;
import mobi.sr.game.ui.IDaypartStyle;
import mobi.sr.game.ui.ITimesOfDay;
import mobi.sr.game.ui.utils.FrameBufferManager;
import mobi.sr.game.ui.viewer.base.CarEntity;
import mobi.sr.game.ui.viewer.base.WorldViewer;
import mobi.sr.game.utils.SRUtils;
import mobi.sr.game.utils.content.FileSystemUtils;
import mobi.sr.logic.car.CarVisual;
import mobi.sr.logic.car.base.BaseColor;
import mobi.sr.logic.car.base.BaseDecal;
import mobi.sr.logic.car.paint.Decal;
import mobi.sr.logic.car.paint.Paint;
import mobi.sr.logic.world.TimesOfDay;
import net.engio.mbassy.listener.Handler;

/* JADX INFO: loaded from: classes.dex */
public class CarRender implements Disposable, IDaypartStyle, ITimesOfDay {
    static final BaseColor BASE_COLOR;
    static final Color COLOR_A1;
    static final Color COLOR_A2;
    static final Color COLOR_B1;
    static final Color COLOR_B2;
    static final int DIRTY = 1;
    static final int MAX_HEIGHT = 328;
    static final int MAX_WIDTH = 800;
    static final int NO_DIRTY = 0;
    static final Matrix4 PROJECTION;
    static final TextureRegion REGION_CAR;
    static final TextureRegion REGION_DECAL;
    static final TextureRegion REGION_DRAW;
    static final Matrix4 TRANSFORM;
    static final Vector2 VEC2;
    private AssetCache.Asset<CarAtlas> assetCar;
    private HashMap<String, AssetCache.Asset<Texture>> assetDecals;
    private FrameBuffer buffer;
    private CarControl carControl;
    private CarData carData;
    private Array<DecalInfo> decals;
    private int dirty;
    private Vector2 driver;
    private EffectRenderer effectRenderer;
    private boolean enableHeadlight;
    private final CarEntity entity;
    private boolean entityCreated;
    private ExhaustGasEffect exhaustGasEffect;
    private BrakeRender frontBrake;
    private RimSpriteRenderer frontRimRender;
    private SuspensionRender frontSuspension;
    private Vector2 frontWheel;
    private WheelSpriteRenderer frontWheelRender;
    private Vector2 headlight;
    private float height;
    private Vector2 hintHp;
    private Vector2 hintWeight;
    private Vector2 intercooler;
    private ILight light;
    private Vector2 muffler;
    private NeonRender neonDown;
    private NeonRender neonUp;
    private Vector2 origin;
    private Paint paint;
    private BrakeRender rearBrake;
    private RimSpriteRenderer rearRimRender;
    private SuspensionRender rearSuspension;
    private Vector2 rearWheel;
    private WheelSpriteRenderer rearWheelRender;
    private ShadowRender shadow;
    private boolean showBackWheel;
    private Sprite spriteArcs;
    private Sprite spriteArcsShadow;
    private Sprite spriteHeadlight;
    private Sprite spriteMuffler;
    private Sprite spriteRearLightsStop;
    private TimesOfDay timesOfDay;
    private Vector2 vectmp;
    private final WorldViewer viewer;
    private CarVisual visual;
    private float width;
    private static final String TAG = CarRender.class.getSimpleName();
    static final OrthographicCamera CAMERA = new OrthographicCamera(800.0f, 328.0f);
    private IntArray requests = new IntArray();
    private Sprite spriteCar = null;

    static {
        CAMERA.position.set(800.0f * 0.5f, 328.0f * 0.5f, 0.0f);
        CAMERA.update();
        PROJECTION = new Matrix4();
        TRANSFORM = new Matrix4();
        REGION_CAR = new TextureRegion();
        REGION_DECAL = new TextureRegion();
        REGION_DRAW = new TextureRegion();
        COLOR_A1 = new Color();
        COLOR_A2 = new Color();
        COLOR_B1 = new Color();
        COLOR_B2 = new Color();
        VEC2 = new Vector2();
        BASE_COLOR = new BaseColor(1);
        BASE_COLOR.setColors(Arrays.asList(BaseColor.ColorItem.newInstance(-16776961, 0.0f), BaseColor.ColorItem.newInstance(16711935, 0.5f), BaseColor.ColorItem.newInstance(65535, 1.0f)));
    }

    public CarRender(CarEntity parent, CarVisual visual, Paint paint, boolean enableHeadlight, boolean showBackWheel) {
        this.buffer = null;
        this.showBackWheel = true;
        if (parent == null) {
            throw new IllegalArgumentException("parent cannot be null");
        }
        this.viewer = parent.getViewer();
        this.entity = parent;
        this.requests.clear();
        this.carData = parent.getCarData();
        this.carControl = parent.getCarControl();
        this.entityCreated = parent.isCreated();
        this.dirty = 1;
        try {
            this.buffer = SRGame.getInstance().newFrameBuffer(Pixmap.Format.RGBA8888, MAX_WIDTH, MAX_HEIGHT);
        } catch (Exception e) {
            e.printStackTrace();
            this.buffer = null;
        }
        this.width = 0.0f;
        this.height = 0.0f;
        this.origin = new Vector2();
        this.muffler = new Vector2();
        this.rearWheel = new Vector2();
        this.frontWheel = new Vector2();
        this.headlight = new Vector2();
        this.driver = new Vector2();
        this.hintWeight = new Vector2();
        this.hintHp = new Vector2();
        this.intercooler = new Vector2();
        this.vectmp = new Vector2();
        this.assetDecals = new HashMap<>();
        this.decals = new Array<>();
        this.neonUp = null;
        this.neonDown = null;
        this.shadow = null;
        updatePaint(visual, paint);
        this.effectRenderer = new EffectRenderer();
        this.exhaustGasEffect = new ExhaustGasEffect();
        this.exhaustGasEffect.setViewer(parent.getViewer());
        this.exhaustGasEffect.setCarRender(this);
        this.enableHeadlight = enableHeadlight;
        this.showBackWheel = showBackWheel;
        SRGame.getInstance().getGlobalBus().subscribe(this);
    }

    private static void drawByInvMask(MultiTextureBatch batch, Texture mask, Sprite sprite) {
        int regionOffsetX = 0;
        int regionOffsetY = 0;
        int regionWidth = sprite.getRegionWidth();
        int regionHeight = sprite.getRegionHeight();
        if (sprite instanceof TextureAtlas.AtlasSprite) {
            TextureAtlas.AtlasSprite as = (TextureAtlas.AtlasSprite) sprite;
            TextureAtlas.AtlasRegion region = as.getAtlasRegion();
            regionOffsetX = (int) region.offsetX;
            regionOffsetY = (int) region.offsetY;
        }
        TextureRegion subMask = new TextureRegion(mask, regionOffsetX, regionOffsetY, regionWidth, regionHeight);
        subMask.flip(false, true);
        TextureRegion subRegion = new TextureRegion(sprite);
        batch.draw(subMask, subRegion, regionOffsetX, regionOffsetY, regionWidth, regionHeight);
    }

    static void drawAtlasRegion(Batch batch, TextureAtlas.AtlasRegion region) {
        if (batch == null) {
            throw new IllegalArgumentException("batch cannot be null");
        }
        if (region == null) {
            throw new IllegalArgumentException("sprite cannot be null");
        }
        float x = region.offsetX;
        float y = region.offsetY;
        float width = region.packedWidth;
        float height = region.packedHeight;
        batch.draw(region, x, y, width, height);
    }

    static void drawAtlasRegion(ExtendedBatch batch, TextureAtlas.AtlasRegion region, BaseColor baseColor, boolean fullFill) {
        drawAtlasRegion(batch, region, baseColor, fullFill, TimesOfDay.DAY);
    }

    static void drawAtlasRegion(ExtendedBatch batch, TextureAtlas.AtlasRegion region, BaseColor baseColor, boolean fullFill, TimesOfDay timesOfDay) {
        float roy;
        float ry1;
        float ry2;
        float fillHeight;
        if (batch == null) {
            throw new IllegalArgumentException("batch cannot be null");
        }
        if (region == null) {
            throw new IllegalArgumentException("region cannot be null");
        }
        if (baseColor == null) {
            throw new IllegalArgumentException("baseColor cannot be null");
        }
        List<BaseColor.ColorItem> colors = baseColor.getColors();
        float offsetX = region.offsetX;
        float offsetY = region.offsetY;
        float width = region.packedWidth;
        float height = region.packedHeight;
        float f = region.originalWidth;
        float originalHeight = region.originalHeight;
        TextureRegion r = REGION_DRAW;
        if (fullFill) {
            roy = offsetY;
            ry1 = 0.0f;
            ry2 = height;
            fillHeight = height;
        } else {
            roy = 0.0f;
            ry1 = offsetY;
            ry2 = offsetY + height;
            fillHeight = originalHeight;
        }
        int count = colors.size() - 1;
        for (int i = 0; i < count; i++) {
            BaseColor.ColorItem cc = colors.get(i);
            BaseColor.ColorItem nc = colors.get(i + 1);
            float y1 = fillHeight * cc.getDelta();
            float y2 = fillHeight * nc.getDelta();
            float dy = y2 - y1;
            if (!(dy <= 0.0f) && y2 >= ry1 && y1 <= ry2) {
                float fy1 = y1 < ry1 ? ry1 : y1;
                float fy2 = y2 > ry2 ? ry2 : y2;
                float a1 = (fy1 - y1) / dy;
                float a2 = 1.0f - ((y2 - fy2) / dy);
                r.setRegion(region);
                float av1 = (fy1 - ry1) / height;
                float av2 = (fy2 - ry1) / height;
                float v1 = r.getV();
                float v2 = r.getV2();
                float dv = Math.abs(r.getV2() - r.getV());
                if (dv != 0.0f) {
                    if (v1 < v2) {
                        r.setRegion(r.getU(), v2 - (dv * av2), r.getU2(), v2 - (dv * av1));
                    } else {
                        r.setRegion(r.getU(), (dv * av2) + v2, r.getU2(), (dv * av1) + v2);
                    }
                    COLOR_A1.set(cc.getColor());
                    COLOR_B1.set(nc.getColor());
                    COLOR_A1.set(ajustColor(COLOR_A1, timesOfDay));
                    COLOR_B1.set(ajustColor(COLOR_B1, timesOfDay));
                    GLUtils.lerp(COLOR_A2, COLOR_A1, COLOR_B1, a1);
                    GLUtils.lerp(COLOR_B2, COLOR_A1, COLOR_B1, a2);
                    batch.draw(r, offsetX, roy + fy1, width, fy2 - fy1, COLOR_A2, COLOR_B2, false);
                }
            }
        }
    }

    private static Color ajustColor(Color color, TimesOfDay timesOfDay) {
        HSL hsl = new HSL(color);
        switch (timesOfDay) {
            case EVENING:
                hsl.s *= 0.9f;
                hsl.l *= 0.95f;
                break;
            case MORNING:
                hsl.s *= 0.83f;
                break;
            case NIGHT:
                hsl.s *= 0.8f;
                hsl.l *= 0.81f;
                break;
        }
        return hsl.toRGB();
    }

    static void ajustDecalShader(DecalBatch decalBatch, TimesOfDay timesOfDay) {
        switch (timesOfDay) {
            case EVENING:
                decalBatch.getShader().setUniformf("u_H".intern(), 0.0f);
                decalBatch.getShader().setUniformf("u_S".intern(), 0.9f);
                decalBatch.getShader().setUniformf("u_L".intern(), 0.95f);
                break;
            case MORNING:
                decalBatch.getShader().setUniformf("u_H".intern(), 0.0f);
                decalBatch.getShader().setUniformf("u_S".intern(), 0.83f);
                decalBatch.getShader().setUniformf("u_L".intern(), 1.0f);
                break;
            case NIGHT:
                decalBatch.getShader().setUniformf("u_H".intern(), 0.0f);
                decalBatch.getShader().setUniformf("u_S".intern(), 0.8f);
                decalBatch.getShader().setUniformf("u_L".intern(), 0.81f);
                break;
            case DAY:
                decalBatch.getShader().setUniformf("u_H".intern(), 0.0f);
                decalBatch.getShader().setUniformf("u_S".intern(), 1.0f);
                decalBatch.getShader().setUniformf("u_L".intern(), 1.0f);
                break;
        }
    }

    static String resolve(String img) {
        return SRUtils.fixImageName(img);
    }

    static String aresolve(String img) {
        if (img == null) {
            return null;
        }
        return img.replaceAll("/|\\\\", "_");
    }

    private void setupMatrix(PolygonBatch batch, DecalBatch decalBatch) {
        Camera camera = CAMERA;
        PROJECTION.set(batch.getProjectionMatrix());
        TRANSFORM.set(batch.getTransformMatrix());
        batch.setProjectionMatrix(camera.projection);
        batch.setTransformMatrix(camera.view);
        batch.setColor(Color.WHITE);
        decalBatch.setProjectionMatrix(camera.projection);
        decalBatch.setTransformMatrix(camera.view);
    }

    private void restoreMatrix(PolygonBatch batch, DecalBatch decalBatch) {
        batch.setProjectionMatrix(PROJECTION);
        batch.setTransformMatrix(TRANSFORM);
        decalBatch.setProjectionMatrix(PROJECTION);
        decalBatch.setTransformMatrix(TRANSFORM);
    }

    private void createCarSprite(PolygonBatch batch, DecalBatch decalBatch) {
        if (this.buffer != null) {
            CarVisual visual = this.visual;
            Paint paint = this.paint;
            FrameBufferManager fboManager = SRGame.getInstance().getFboManager();
            TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
            TextureAtlas atlasUpgrade = SRGame.getInstance().getAtlasUpgrade();
            CarAtlas atlas = this.assetCar.getAsset();
            TextureAtlas.AtlasRegion base = atlas.findRegion("base");
            if (base != null) {
                int rwidth = base.originalWidth;
                int rheight = base.originalHeight;
                boolean rearBumperPainting = this.visual.REAR_BUMPER_PAINTING;
                boolean centerBumperPainting = this.visual.CENTER_BUMPER_PAINTING;
                boolean frontBumperPainting = this.visual.FRONT_BUMPER_PAINTING;
                boolean spoilerPainting = this.visual.SPOILER_PAINTING;
                Sprite backDetails = atlas.createSprite("back_details");
                Sprite glassTint = atlas.createSprite("glass_tint");
                TextureAtlas.AtlasRegion glassTintBase = atlas.findRegion("glass_tint_base");
                Sprite light = atlas.createSprite("light");
                Sprite shadow = atlas.createSprite("shadow");
                Sprite details = atlas.createSprite("details");
                Sprite parkingLightsOff = atlas.createSprite("parking_lights_off");
                Sprite rearLightsOff = atlas.createSprite("rear_lights_off");
                Sprite frontLightsOff = atlas.createSprite("front_lights_off");
                TextureAtlas.AtlasRegion rearBumper = atlas.findRegion(visual.REAR_BUMPER_NAME);
                Sprite rearBumperLight = atlas.createSprite(visual.REAR_BUMPER_NAME.concat("_light"));
                Sprite rearBumperShadow = atlas.createSprite(visual.REAR_BUMPER_NAME.concat("_shadow"));
                TextureAtlas.AtlasRegion rearBumperMask = atlas.findRegion(visual.REAR_BUMPER_NAME.concat("_mask"));
                TextureAtlas.AtlasRegion centerBumper = atlas.findRegion(visual.CENTER_BUMPER_NAME);
                Sprite centerBumperLight = atlas.createSprite(visual.CENTER_BUMPER_NAME.concat("_light"));
                Sprite centerBumperShadow = atlas.createSprite(visual.CENTER_BUMPER_NAME.concat("_shadow"));
                TextureAtlas.AtlasRegion centerBumperMask = atlas.findRegion(visual.CENTER_BUMPER_NAME.concat("_mask"));
                TextureAtlas.AtlasRegion frontBumper = atlas.findRegion(visual.FRONT_BUMPER_NAME);
                Sprite frontBumperLight = atlas.createSprite(visual.FRONT_BUMPER_NAME.concat("_light"));
                Sprite frontBumperShadow = atlas.createSprite(visual.FRONT_BUMPER_NAME.concat("_shadow"));
                TextureAtlas.AtlasRegion frontBumperMask = atlas.findRegion(visual.FRONT_BUMPER_NAME.concat("_mask"));
                TextureAtlas.AtlasRegion spoiler = atlas.findRegion(visual.SPOILER_NAME);
                Sprite spoilerLight = atlas.createSprite(visual.SPOILER_NAME.concat("_light"));
                Sprite spoilerShadow = atlas.createSprite(visual.SPOILER_NAME.concat("_shadow"));
                batch.end();
                batch.pushBlendFunc();
                batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA, 1);
                setupMatrix(batch, decalBatch);
                FrameBuffer mask = SRGame.getInstance().getFrameBuffer1024x512();
                try {
                    FrameBuffer bf = SRGame.getInstance().newFrameBuffer(Pixmap.Format.RGBA8888, MAX_WIDTH, MAX_HEIGHT);
                    fboManager.begin(bf);
                    GLUtils.glClear();
                    batch.begin();
                    if (rearBumperMask != null) {
                        drawAtlasRegion(batch, rearBumperMask);
                    }
                    if (centerBumperMask != null) {
                        drawAtlasRegion(batch, centerBumperMask);
                    }
                    if (frontBumperMask != null) {
                        drawAtlasRegion(batch, frontBumperMask);
                    }
                    batch.end();
                    fboManager.end();
                    fboManager.begin(this.buffer);
                    GLUtils.glClear();
                    batch.begin();
                    drawAtlasRegion(batch, base, paint.getCarColor(), false, this.timesOfDay);
                    if (spoiler != null && spoilerPainting) {
                        drawAtlasRegion(batch, spoiler, paint.getCarColor(), false, this.timesOfDay);
                    }
                    if (rearBumper != null && rearBumperPainting) {
                        drawAtlasRegion(batch, rearBumper, paint.getRearBumperColor(), false, this.timesOfDay);
                    }
                    if (centerBumper != null && centerBumperPainting) {
                        drawAtlasRegion(batch, centerBumper, paint.getCenterBumperColor(), false, this.timesOfDay);
                    }
                    if (frontBumper != null && frontBumperPainting) {
                        drawAtlasRegion(batch, frontBumper, paint.getFrontBumperColor(), false, this.timesOfDay);
                    }
                    batch.end();
                    fboManager.end();
                    this.spriteCar = new Sprite(this.buffer.getColorBufferTexture(), 0, 0, rwidth, rheight);
                    this.spriteCar.flip(false, true);
                    this.spriteCar.setSize(this.width, this.height);
                    this.spriteCar.setOrigin(this.origin.x, this.origin.y);
                    fboManager.begin(mask);
                    GLUtils.glClear();
                    MultiTextureBatch mTextureBatch = SRGame.getInstance().getMultiTextureBatch();
                    mTextureBatch.setProjectionMatrix(batch.getProjectionMatrix());
                    mTextureBatch.setTransformMatrix(batch.getTransformMatrix());
                    mTextureBatch.setShader(SRGame.getInstance().getShaderInvMask());
                    mTextureBatch.pushBlendFunc();
                    mTextureBatch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA, 1);
                    mTextureBatch.begin();
                    mTextureBatch.setColor(Color.WHITE);
                    drawByInvMask(mTextureBatch, bf.getColorBufferTexture(), this.spriteCar);
                    mTextureBatch.end();
                    mTextureBatch.popBlendFunc();
                    fboManager.end();
                    SRGame.getInstance().disposeFrameBuffer(bf);
                    fboManager.begin(this.buffer);
                    GLUtils.glClear();
                    batch.begin();
                    Sprite cabin = atlas.createSprite("cabin");
                    Sprite arcsShadow = atlas.createSprite("arcs_shadow");
                    Sprite spriteDriver = atlasCommon.createSprite("driver");
                    Sprite spriteIntercooler = atlasUpgrade.createSprite(visual.INTERCOOLER_IMAGE);
                    if (cabin != null) {
                        cabin.draw(batch);
                    }
                    if (spriteDriver != null) {
                        float cppm = rwidth / atlas.getInfo().getWorldWidth();
                        spriteDriver.setSize(0.75f * cppm, 0.75f * cppm);
                        spriteDriver.setOrigin(spriteDriver.getWidth() * 0.5f, 0.0f);
                        float origX = this.origin.x * cppm;
                        float origY = this.origin.y * cppm;
                        spriteDriver.setPosition(((this.driver.x * cppm) - spriteDriver.getOriginX()) + origX, (this.driver.y * cppm) + origY);
                        spriteDriver.draw(batch);
                    }
                    if (arcsShadow != null) {
                        arcsShadow.draw(batch);
                    }
                    if (backDetails != null) {
                        backDetails.draw(batch);
                    }
                    if (spriteIntercooler != null && visual.INTERCOOLER_SHOW.booleanValue()) {
                        float cppm2 = rwidth / atlas.getInfo().getWorldWidth();
                        spriteIntercooler.setSize((spriteIntercooler.getWidth() / 250.0f) * cppm2, (spriteIntercooler.getHeight() / 250.0f) * cppm2);
                        float origX2 = this.origin.x * cppm2;
                        float origY2 = this.origin.y * cppm2;
                        spriteIntercooler.setPosition(((this.intercooler.x * cppm2) + origX2) - (spriteIntercooler.getWidth() * 0.5f), ((this.intercooler.y * cppm2) + origY2) - (spriteIntercooler.getHeight() * 0.5f));
                        spriteIntercooler.draw(batch);
                    }
                    batch.pushBlendFunc();
                    batch.setBlendFunction(GL20.GL_SRC_ALPHA, 1, GL20.GL_ONE_MINUS_SRC_ALPHA, 1);
                    if (glassTintBase != null) {
                        drawAtlasRegion(batch, glassTintBase, paint.getTintingColor(), true, this.timesOfDay);
                    }
                    if (glassTint != null) {
                        glassTint.draw(batch);
                    }
                    batch.popBlendFunc();
                    batch.draw(mask.getColorBufferTexture(), 0.0f, 0.0f, rwidth, rheight, 0, 0, rwidth, rheight, false, true);
                    batch.setColor(Color.WHITE);
                    TextureRegion regionCar = REGION_CAR;
                    TextureRegion regionDecal = REGION_DECAL;
                    TextureRegion regionDraw = REGION_DRAW;
                    Vector2 vec2 = VEC2;
                    List<Decal> list = this.paint.getDecals();
                    if (!list.isEmpty()) {
                        batch.end();
                        float cppm3 = rwidth / atlas.getInfo().getWorldWidth();
                        float worldOriginX = atlas.getInfo().getWorldOrigin().x;
                        float worldOriginY = atlas.getInfo().getWorldOrigin().y;
                        regionCar.setTexture(mask.getColorBufferTexture());
                        regionCar.setRegion(0, 0, rwidth, rheight);
                        regionCar.flip(false, true);
                        decalBatch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA, 0, 1);
                        decalBatch.begin();
                        ajustDecalShader(decalBatch, this.timesOfDay);
                        for (Decal decal : list) {
                            try {
                                String image = decal.isUserDecal() ? decal.getFileName() : decal.getBase().getImage();
                                AssetCache.Asset<Texture> asset = this.assetDecals.get(image);
                                if (asset != null) {
                                    Texture decalTexture = asset.getAsset();
                                    regionDecal.setRegion(decalTexture);
                                    float decalX = decal.getX() * cppm3;
                                    float decalY = decal.getY() * cppm3;
                                    float decalScale = decal.getScale();
                                    float decalRotation = decal.getRotation();
                                    float decalW = (regionDecal.getRegionWidth() / 300.0f) * cppm3 * decalScale;
                                    float decalH = (regionDecal.getRegionHeight() / 300.0f) * cppm3 * decalScale;
                                    float decalX2 = (decalX - (0.5f * decalW)) + (worldOriginX * cppm3);
                                    float decalY2 = (decalY - (0.5f * decalH)) + (worldOriginY * cppm3);
                                    if (decal.getBase().isPainted()) {
                                        BaseColor baseColor = decal.getColor();
                                        List<BaseColor.ColorItem> colors = baseColor.getColors();
                                        int count = colors.size() - 1;
                                        for (int i = 0; i < count; i++) {
                                            BaseColor.ColorItem cc = colors.get(i);
                                            BaseColor.ColorItem nc = colors.get(i + 1);
                                            float a1 = cc.getDelta();
                                            float a2 = nc.getDelta();
                                            float da = a2 - a1;
                                            float segmentHeight = decalH * da;
                                            float segmentY = decalY2 + (decalH * a1);
                                            regionDraw.setRegion(regionDecal);
                                            float v1 = regionDraw.getV();
                                            float v2 = regionDraw.getV2();
                                            float dv = Math.abs(regionDraw.getV2() - regionDraw.getV());
                                            if (dv != 0.0f) {
                                                if (v1 < v2) {
                                                    regionDraw.setRegion(regionDraw.getU(), v2 - (dv * a2), regionDraw.getU2(), v2 - (dv * a1));
                                                } else {
                                                    regionDraw.setRegion(regionDraw.getU(), (dv * a2) + v2, regionDraw.getU2(), (dv * a1) + v2);
                                                }
                                                COLOR_A1.set(cc.getColor());
                                                COLOR_B1.set(nc.getColor());
                                                vec2.x = (0.5f * decalW) + decalX2;
                                                vec2.y = (0.5f * segmentHeight) + segmentY;
                                                SRUtils.rotate(vec2, decalRotation, (0.5f * decalW) + decalX2, (0.5f * decalH) + decalY2);
                                                float segmentX = decalX2 + (vec2.x - ((0.5f * decalW) + decalX2));
                                                decalBatch.draw(regionCar, regionDraw, rwidth, rheight, segmentX, segmentY + (vec2.y - ((0.5f * segmentHeight) + segmentY)), decalW, segmentHeight, 1.0f, decalRotation, COLOR_A1, COLOR_B1);
                                            }
                                        }
                                    } else {
                                        decalBatch.setColor(Color.WHITE);
                                        decalBatch.draw(regionCar, regionDecal, rwidth, rheight, decalX2, decalY2, decalW, decalH, 1.0f, decalRotation);
                                    }
                                }
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                        decalBatch.end();
                        batch.begin();
                    }
                    batch.end();
                    fboManager.end();
                    fboManager.begin(mask);
                    GLUtils.glClear();
                    batch.begin();
                    if (spoiler != null && spoilerPainting) {
                        drawAtlasRegion(batch, spoiler);
                    }
                    if (rearBumper != null && rearBumperPainting) {
                        drawAtlasRegion(batch, rearBumper);
                    }
                    if (centerBumper != null && centerBumperPainting) {
                        drawAtlasRegion(batch, centerBumper);
                    }
                    if (frontBumper != null && frontBumperPainting) {
                        drawAtlasRegion(batch, frontBumper);
                    }
                    if (rearBumperMask != null) {
                        drawAtlasRegion(batch, rearBumperMask);
                    }
                    if (centerBumperMask != null) {
                        drawAtlasRegion(batch, centerBumperMask);
                    }
                    if (frontBumperMask != null) {
                        drawAtlasRegion(batch, frontBumperMask);
                    }
                    batch.end();
                    fboManager.end();
                    fboManager.begin(this.buffer);
                    MultiTextureBatch multiTextureBatch = SRGame.getInstance().getMultiTextureBatch();
                    ShaderProgram shaderInvMask = SRGame.getInstance().getShaderInvMask();
                    multiTextureBatch.setProjectionMatrix(batch.getProjectionMatrix());
                    multiTextureBatch.setTransformMatrix(batch.getTransformMatrix());
                    multiTextureBatch.setShader(shaderInvMask);
                    multiTextureBatch.pushBlendFunc();
                    multiTextureBatch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA, 1);
                    multiTextureBatch.begin();
                    multiTextureBatch.setColor(Color.WHITE);
                    drawByInvMask(multiTextureBatch, mask.getColorBufferTexture(), shadow);
                    if (this.timesOfDay == TimesOfDay.NIGHT) {
                        multiTextureBatch.setColor(GLUtils.getAlphaColor(0.7f));
                    } else {
                        multiTextureBatch.setColor(Color.WHITE);
                    }
                    drawByInvMask(multiTextureBatch, mask.getColorBufferTexture(), light);
                    multiTextureBatch.setColor(Color.WHITE);
                    drawByInvMask(multiTextureBatch, mask.getColorBufferTexture(), details);
                    multiTextureBatch.end();
                    multiTextureBatch.popBlendFunc();
                    batch.begin();
                    if (parkingLightsOff != null) {
                        parkingLightsOff.draw(batch);
                    }
                    if (rearLightsOff != null) {
                        rearLightsOff.draw(batch);
                    }
                    if (frontLightsOff != null) {
                        frontLightsOff.draw(batch);
                    }
                    if (spoiler != null && !spoilerPainting) {
                        drawAtlasRegion(batch, spoiler);
                    }
                    if (spoilerLight != null) {
                        spoilerLight.draw(batch);
                    }
                    if (spoilerShadow != null) {
                        spoilerShadow.draw(batch);
                    }
                    if (rearBumper != null && !rearBumperPainting) {
                        drawAtlasRegion(batch, rearBumper);
                    }
                    if (rearBumperLight != null) {
                        rearBumperLight.draw(batch);
                    }
                    if (rearBumperShadow != null) {
                        rearBumperShadow.draw(batch);
                    }
                    if (frontBumper != null && !frontBumperPainting) {
                        drawAtlasRegion(batch, frontBumper);
                    }
                    if (frontBumperLight != null) {
                        frontBumperLight.draw(batch);
                    }
                    if (frontBumperShadow != null) {
                        frontBumperShadow.draw(batch);
                    }
                    if (centerBumper != null && !centerBumperPainting) {
                        drawAtlasRegion(batch, centerBumper);
                    }
                    if (centerBumperLight != null) {
                        centerBumperLight.draw(batch);
                    }
                    if (centerBumperShadow != null) {
                        centerBumperShadow.draw(batch);
                    }
                    batch.setShader(SRGame.getInstance().getShaderCarScreen());
                    Sprite spriteFrontBumperLightsOn = atlas.createSprite(this.visual.FRONT_BUMPER_NAME.concat("_lights_on"));
                    Sprite spriteFrontLightsOn = atlas.createSprite("front_lights_on");
                    if (spriteFrontBumperLightsOn != null && this.timesOfDay != TimesOfDay.DAY) {
                        spriteFrontBumperLightsOn.draw(batch);
                    }
                    if (spriteFrontLightsOn != null && this.timesOfDay != TimesOfDay.DAY) {
                        spriteFrontLightsOn.draw(batch);
                    }
                    batch.setShader(null);
                    batch.end();
                    fboManager.end();
                    this.spriteCar = new Sprite(this.buffer.getColorBufferTexture(), 0, 0, rwidth, rheight);
                    this.spriteCar.flip(false, true);
                    this.spriteCar.setSize(this.width, this.height);
                    this.spriteCar.setOrigin(this.origin.x, this.origin.y);
                    restoreMatrix(batch, decalBatch);
                    batch.popBlendFunc();
                    batch.begin();
                } catch (Exception e2) {
                    e2.printStackTrace();
                }
            }
        }
    }

    private void freeAll() {
        AssetCache cache = SRGame.getInstance().getAssetCache();
        if (this.assetCar != null) {
            cache.free(this.assetCar);
            this.assetCar = null;
        }
        for (int i = 0; i < this.requests.size; i++) {
            SRGame.getInstance().getController().removeListener(this.requests.get(i));
        }
        this.requests.clear();
        for (AssetCache.Asset<Texture> asset : this.assetDecals.values()) {
            cache.free(asset);
        }
        this.assetDecals.clear();
    }

    private void loadAssets() {
        AssetCache cache = SRGame.getInstance().getAssetCache();
        this.assetCar = cache.getSync(this.visual.CAR_ATLAS, CarAtlas.class);
    }

    public void dirty() {
        this.dirty = 1;
    }

    public boolean isDirty() {
        return this.dirty != 0;
    }

    private boolean updateGraphics(PolygonBatch batch, DecalBatch decalBatch) {
        if (this.visual == null || this.paint == null) {
            return false;
        }
        if (this.dirty == 0) {
            return true;
        }
        freeAll();
        loadAssets();
        CarAtlas atlas = this.assetCar.getAsset();
        this.width = atlas.getInfo().getWorldWidth();
        this.height = atlas.getInfo().getWorldHeight();
        this.origin.x = atlas.getInfo().getWorldOrigin().x;
        this.origin.y = atlas.getInfo().getWorldOrigin().y;
        this.muffler.set(atlas.getInfo().getWorldMuffler());
        this.muffler.x += this.visual.MUFFLER_OFFSET_X;
        this.muffler.y += this.visual.MUFFLER_OFFSET_Y;
        this.rearWheel.set(atlas.getInfo().getWorldRearWheel());
        this.frontWheel.set(atlas.getInfo().getWorldFrontWheel());
        this.headlight.set(atlas.getInfo().getWorldHeadlight());
        this.driver.set(atlas.getInfo().getWorldDriver());
        this.hintWeight.set(atlas.getInfo().getWorldHintWeight());
        this.hintHp.set(atlas.getInfo().getWorldHintHp());
        this.intercooler.set(atlas.getInfo().getWorldIntercooler());
        Array<Vector2> carBorder = atlas.getInfo().getWorldBorder();
        if (carBorder != null && carBorder.size > 0) {
            this.carControl.updateBorder(carBorder, false);
        }
        this.spriteArcs = atlas.createSprite("arcs");
        if (this.spriteArcs != null) {
            this.spriteArcs.setSize(this.width, this.height);
            this.spriteArcs.setOrigin(this.origin.x, this.origin.y);
        }
        this.spriteArcsShadow = atlas.createSprite("arcs_shadow");
        if (this.spriteArcsShadow != null) {
            this.spriteArcsShadow.setSize(this.width, this.height);
            this.spriteArcsShadow.setOrigin(this.origin.x, this.origin.y);
        }
        this.spriteRearLightsStop = atlas.createSprite("rear_lights_stop");
        if (this.spriteRearLightsStop != null) {
            this.spriteRearLightsStop.setSize(this.width, this.height);
            this.spriteRearLightsStop.setOrigin(this.origin.x, this.origin.y);
        }
        AssetCache cache = SRGame.getInstance().getAssetCache();
        Iterator<AssetCache.Asset<Texture>> it = this.assetDecals.values().iterator();
        while (it.hasNext()) {
            cache.free(it.next());
        }
        this.assetDecals.clear();
        this.decals.clear();
        for (Decal decal : this.paint.getDecals()) {
            BaseDecal baseDecal = decal.getBase();
            String image = decal.isUserDecal() ? decal.getFileName() : baseDecal.getImage();
            AssetCache.Asset<Texture> asset = this.assetDecals.get(image);
            if (asset == null) {
                if (decal.isUserDecal()) {
                    String path = FileSystemUtils.resolveUserDecal(image);
                    boolean exists = Gdx.files.local(path).exists();
                    if (exists) {
                        asset = cache.getSync(path, Texture.class);
                        this.assetDecals.put(image, asset);
                    } else {
                        final GameController controller = SRGame.getInstance().getController();
                        final String str = image;
                        int request = controller.getUserDecal(getEntity().getUserCar().getId(), image, new GdxPackListener() { // from class: mobi.sr.game.car.render.CarRender.1
                            @Override // mobi.square.net.IGdxPackListener
                            public void onReceive(Pack pack) {
                                CarRender.this.requests.removeValue(pack.getSequence());
                                if (pack.isHasBytes()) {
                                    byte[] data = controller.handleGetUserDecal(pack);
                                    FileSystemUtils.writeUserDecalFile(str, data);
                                    CarRender.this.dirty();
                                }
                            }
                        });
                        this.requests.add(request);
                    }
                } else {
                    asset = cache.getSync(resolve(image), Texture.class);
                    this.assetDecals.put(image, asset);
                }
            }
            if (asset != null) {
                DecalInfo info = new DecalInfo(this.paint, decal.getId(), asset);
                this.decals.add(info);
            }
        }
        createCarSprite(batch, decalBatch);
        TextureAtlas atlasUpgrade = SRGame.getInstance().getAtlasUpgrade();
        if (this.visual.NEON_INSTALLED) {
            TextureRegion regionNeonUp = atlasUpgrade.findRegion(aresolve(this.visual.NEON_NAME + "_up"));
            if (regionNeonUp != null) {
                this.neonUp = new NeonRender(this.entity.getViewer(), this, regionNeonUp);
            } else {
                this.neonUp = null;
            }
            TextureRegion regionNeonDown = atlasUpgrade.findRegion(aresolve(this.visual.NEON_NAME + "_down"));
            if (regionNeonDown != null) {
                this.neonDown = new NeonRender(this.entity.getViewer(), this, regionNeonDown);
            } else {
                this.neonDown = null;
            }
        } else {
            this.neonUp = null;
            this.neonDown = null;
        }
        this.frontSuspension = new SuspensionRender(this.carData.getStaticData().getFrontSuspension(), atlasUpgrade.createSprite(aresolve(this.visual.SUSPENSION_HUB_IMAGE)), atlasUpgrade.createSprite(aresolve(this.visual.FRONT_SUSPENSION_IMAGE)), atlasUpgrade.createSprite(aresolve(this.visual.FRONT_SUSPENSION_PISTON_IMAGE)), atlasUpgrade.createSprite(aresolve(this.visual.FRONT_SUSPENSION_SPRING_IMAGE)));
        this.rearSuspension = new SuspensionRender(this.carData.getStaticData().getRearSuspension(), atlasUpgrade.createSprite(aresolve(this.visual.SUSPENSION_HUB_IMAGE)), atlasUpgrade.createSprite(aresolve(this.visual.REAR_SUSPENSION_IMAGE)), atlasUpgrade.createSprite(aresolve(this.visual.REAR_SUSPENSION_PISTON_IMAGE)), atlasUpgrade.createSprite(aresolve(this.visual.REAR_SUSPENSION_SPRING_IMAGE)));
        this.rearBrake = new BrakeRender(this.carData.getStaticData().getRearBrake(), atlasUpgrade.createSprite(aresolve(this.visual.REAR_BRAKE_IMAGE)), atlasUpgrade.createSprite(aresolve(this.visual.REAR_SUPPORT_IMAGE)));
        this.frontBrake = new BrakeRender(this.carData.getStaticData().getFrontBrake(), atlasUpgrade.createSprite(aresolve(this.visual.FRONT_BRAKE_IMAGE)), atlasUpgrade.createSprite(aresolve(this.visual.FRONT_SUPPORT_IMAGE)));
        this.spriteMuffler = atlasUpgrade.createSprite(this.visual.MUFFLER_IMAGE);
        if (this.spriteMuffler != null) {
            this.spriteMuffler.setSize(this.spriteMuffler.getWidth() / 300.0f, this.spriteMuffler.getHeight() / 300.0f);
        }
        Color diskColor = new Color(this.paint.getDiskColor().getColors().get(0).getColor());
        Color rimColor = new Color(this.paint.getRimColor().getColors().get(0).getColor());
        Color diskColorFront = new Color(this.paint.getDiskColorFront().getColors().get(0).getColor());
        Color rimColorFront = new Color(this.paint.getRimColorFront().getColors().get(0).getColor());
        if (this.rearWheelRender != null) {
            this.rearWheelRender.dispose();
            this.rearWheelRender = null;
        }
        this.rearWheelRender = new WheelSpriteRenderer(batch, this.carData.getStaticData().getRearWheel(), aresolve(this.visual.DISK_IMAGE), aresolve(this.visual.TIRES_IMAGE), this.paint.isDiskPainted(), ajustColor(diskColor, this.timesOfDay));
        if (this.rearRimRender != null) {
            this.rearRimRender.dispose();
            this.rearRimRender = null;
        }
        this.rearRimRender = new RimSpriteRenderer(batch, this.carData.getStaticData().getRearWheel(), this.visual.RIM_INSTALLED.booleanValue(), false, this.paint.isRimPainted(), ajustColor(rimColor, this.timesOfDay));
        if (this.frontWheelRender != null) {
            this.frontWheelRender.dispose();
            this.frontWheelRender = null;
        }
        this.frontWheelRender = new WheelSpriteRenderer(batch, this.carData.getStaticData().getFrontWheel(), aresolve(this.visual.FRONT_DISK_IMAGE), aresolve(this.visual.FRONT_TIRES_IMAGE), this.paint.isDiskPaintedFront(), ajustColor(diskColorFront, this.timesOfDay));
        if (this.frontRimRender != null) {
            this.frontRimRender.dispose();
            this.frontRimRender = null;
        }
        this.frontRimRender = new RimSpriteRenderer(batch, this.carData.getStaticData().getFrontWheel(), this.visual.FRONT_RIM_INSTALLED.booleanValue(), true, this.paint.isRimPaintedFront(), ajustColor(rimColorFront, this.timesOfDay));
        this.spriteHeadlight = atlasUpgrade.createSprite(aresolve(this.visual.HEADLIGHT_NAME));
        if (this.spriteHeadlight != null) {
            this.spriteHeadlight.setSize(this.spriteHeadlight.getWidth() / 300.0f, this.spriteHeadlight.getHeight() / 300.0f);
        }
        if (this.enableHeadlight) {
            TextureAtlas atlasHeadlights = SRGame.getInstance().getAtlas(SRAtlasNames.HEADLIGHTS);
            if (!SRUtils.isEmpty(this.visual.HEADLIGHT_NAME)) {
                this.light = LightFactory.createLight(this.viewer, this.entity, atlasHeadlights.findRegion(aresolve(this.visual.HEADLIGHT_NAME)));
            }
        } else {
            this.light = null;
        }
        return true;
    }

    public void update(float delta) {
        if (this.dirty == 0) {
            this.exhaustGasEffect.update(delta);
            if (this.light != null) {
                this.light.update(delta);
            }
        }
    }

    public void draw(PolygonBatch batch, DecalBatch decalBatch) {
        if (this.entityCreated ^ this.entity.isCreated()) {
            this.entityCreated = true;
            dirty();
        }
        if (this.dirty != 0) {
            if (updateGraphics(batch, decalBatch)) {
                this.dirty = 0;
            } else {
                return;
            }
        }
        Vector2 position = this.carData.getChassisBodyPosition();
        float rotation = 57.295776f * this.carData.getChassisBodyRotation();
        float wx = position.x - this.origin.x;
        float wy = position.y - this.origin.y;
        if (this.shadow != null) {
            this.shadow.draw(batch, !this.showBackWheel);
        }
        if (this.neonDown != null) {
            this.neonDown.draw(batch);
        }
        if (this.spriteCar != null) {
            this.effectRenderer.drawBottom(batch, this.carData.getEffects());
            Vector2 vec = this.vectmp;
            if (this.spriteMuffler != null) {
                vec.x = this.muffler.x;
                vec.y = this.muffler.y;
                SRUtils.rotate(vec, rotation, 0.0f, 0.0f);
                this.spriteMuffler.setPosition(position.x + vec.x, (position.y + vec.y) - (this.spriteMuffler.getHeight() * 0.5f));
                this.spriteMuffler.setOrigin(0.0f, this.spriteMuffler.getHeight() * 0.5f);
                this.spriteMuffler.setRotation(rotation);
                this.spriteMuffler.draw(batch);
            }
            if (this.spriteArcs != null) {
                this.spriteArcs.setPosition(wx, wy);
                this.spriteArcs.setRotation(rotation);
                this.spriteArcs.draw(batch);
            }
            this.rearSuspension.fillRendererData(this.carData, false);
            this.rearSuspension.draw(batch);
            this.frontSuspension.fillRendererData(this.carData, true);
            this.frontSuspension.draw(batch);
            this.rearBrake.fillRendererData(this.carData, false);
            this.rearBrake.draw(batch);
            this.frontBrake.fillRendererData(this.carData, true);
            this.frontBrake.draw(batch);
            this.rearWheelRender.fillRendererData(this.carData, false);
            this.rearWheelRender.draw(batch);
            this.rearRimRender.fillRendererData(this.carData, false);
            this.rearRimRender.draw(batch);
            this.frontWheelRender.fillRendererData(this.carData, true);
            this.frontWheelRender.draw(batch);
            this.frontRimRender.fillRendererData(this.carData, true);
            this.frontRimRender.draw(batch);
            if (this.spriteCar != null) {
                this.spriteCar.setPosition(wx, wy);
                this.spriteCar.setRotation(rotation);
                this.spriteCar.draw(batch);
            }
            if (this.carData.isFrontBraking() || this.carData.isRearBraking() || this.spriteHeadlight != null) {
                int lastSrcFunc = batch.getBlendSrcFunc();
                int lastDstFunc = batch.getBlendDstFunc();
                batch.setBlendFunction(1, GL20.GL_ONE_MINUS_SRC_COLOR);
                if ((this.carData.isFrontBraking() || this.carData.isRearBraking()) && this.spriteRearLightsStop != null) {
                    this.spriteRearLightsStop.setPosition(wx, wy);
                    this.spriteRearLightsStop.setRotation(rotation);
                    this.spriteRearLightsStop.draw(batch);
                }
                if (this.spriteHeadlight != null && this.timesOfDay != TimesOfDay.DAY) {
                    vec.x = this.headlight.x;
                    vec.y = this.headlight.y;
                    SRUtils.rotate(vec, rotation, 0.0f, 0.0f);
                    this.spriteHeadlight.setPosition((position.x + vec.x) - (this.spriteHeadlight.getWidth() * 0.5f), (position.y + vec.y) - (this.spriteHeadlight.getHeight() * 0.5f));
                    this.spriteHeadlight.setOrigin(this.spriteHeadlight.getWidth() * 0.5f, this.spriteHeadlight.getHeight() * 0.5f);
                    this.spriteHeadlight.setRotation(rotation);
                    this.spriteHeadlight.draw(batch);
                }
                batch.setBlendFunction(lastSrcFunc, lastDstFunc);
            }
            if (this.neonUp != null) {
                this.neonUp.draw(batch);
            }
            this.exhaustGasEffect.draw(batch);
            this.effectRenderer.drawTop(batch, this.carData.getEffects());
        }
    }

    public void drawLight(PolygonBatch batch) {
        if (this.dirty == 0 && this.light != null) {
            this.light.draw(batch);
        }
    }

    public void drawLightDebug(ShapeRenderer renderer) {
        if (this.dirty == 0 && this.light != null) {
            this.light.drawDebug(renderer);
        }
    }

    public void updatePaint(CarVisual visual, Paint paint) {
        this.visual = visual;
        this.paint = paint;
        this.dirty = 1;
    }

    public void updatePaint(Paint paint) {
        this.paint = paint;
        this.dirty = 1;
    }

    public void updateMuffler(CarVisual visual) {
        this.visual = visual;
        CarAtlas atlas = this.assetCar.getAsset();
        this.muffler.set(atlas.getInfo().getWorldMuffler());
        this.muffler.x += visual.MUFFLER_OFFSET_X;
        this.muffler.y += visual.MUFFLER_OFFSET_Y;
    }

    @Handler
    public void handleCarEvent(final WorldCarEvent event) {
        Gdx.app.postRunnable(new Runnable() { // from class: mobi.sr.game.car.render.CarRender.2
            @Override // java.lang.Runnable
            public void run() {
                CarRender.this.exhaustGasEffect.handleCarEvent(event);
            }
        });
    }

    @Deprecated
    public EffectRenderBase onCreate(IEffect effect) {
        return null;
    }

    @Deprecated
    public boolean onRemove(IEffect effect) {
        return false;
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        freeAll();
        SRGame.getInstance().getGlobalBus().unsubscribe(this);
        if (this.buffer != null) {
            SRGame.getInstance().disposeFrameBuffer(this.buffer);
            this.buffer = null;
        }
        if (this.rearWheelRender != null) {
            this.rearWheelRender.dispose();
            this.rearWheelRender = null;
        }
        if (this.frontWheelRender != null) {
            this.frontWheelRender.dispose();
            this.frontWheelRender = null;
        }
        if (this.rearRimRender != null) {
            this.rearRimRender.dispose();
            this.rearRimRender = null;
        }
        if (this.frontRimRender != null) {
            this.frontRimRender.dispose();
            this.frontRimRender = null;
        }
    }

    public CarEntity getEntity() {
        return this.entity;
    }

    public Vector2 getPosition() {
        return this.carData.getChassisBodyPosition();
    }

    public float getX() {
        return this.carData.getChassisBodyPosition().x;
    }

    public float getY() {
        return this.carData.getChassisBodyPosition().y;
    }

    public float getWidth() {
        return this.width;
    }

    public float getHeight() {
        return this.height;
    }

    public float getOriginX() {
        return this.origin.x;
    }

    public float getOriginY() {
        return this.origin.y;
    }

    public float getMufflerX() {
        return this.muffler.x;
    }

    public float getMufflerY() {
        return this.muffler.y;
    }

    public float getIntercoolerX() {
        return this.intercooler.x;
    }

    public float getIntercoolerY() {
        return this.intercooler.y;
    }

    public float getRearWheelX() {
        return this.rearWheel.x;
    }

    public float getRearWheelY() {
        return this.rearWheel.y;
    }

    public float getFrontWheelX() {
        return this.frontWheel.x;
    }

    public float getFrontWheelY() {
        return this.frontWheel.y;
    }

    public Vector2 getHintWeight() {
        return this.hintWeight;
    }

    public Vector2 getHintHp() {
        return this.hintHp;
    }

    public Vector2 getHeadlight() {
        return this.headlight;
    }

    public float getRotation() {
        return this.carData.getChassisBodyRotation() * 57.295776f;
    }

    public float getChassisWidth() {
        return this.carData.getStaticData().getChassis().chassisWidth;
    }

    @Override // mobi.sr.game.ui.IDaypartStyle
    public void setDayStyle() {
        this.shadow = new ShadowRender(this.entity.getViewer(), this, SRGame.getInstance().getAtlasUpgrade().findRegion("shadow_day"));
    }

    @Override // mobi.sr.game.ui.IDaypartStyle
    public void setNightStyle() {
        this.shadow = new ShadowRender(this.entity.getViewer(), this, SRGame.getInstance().getAtlasUpgrade().findRegion("shadow_night"));
    }

    @Override // mobi.sr.game.ui.ITimesOfDay
    public TimesOfDay getTimesOfDay() {
        return this.timesOfDay;
    }

    @Override // mobi.sr.game.ui.ITimesOfDay
    public void setTimesOfDay(TimesOfDay timesOfDay) {
        if (this.timesOfDay != timesOfDay) {
            this.timesOfDay = timesOfDay;
            if (timesOfDay == TimesOfDay.DAY) {
                setDayStyle();
            } else {
                setNightStyle();
            }
            this.dirty = 1;
        }
    }

    public DecalInfo getDecalInfo(int decalId) {
        for (DecalInfo info : this.decals) {
            if (info.getDecalId() == decalId) {
                return info;
            }
        }
        return null;
    }

    public int getEffectsCount() {
        return this.carData.getEffects().size();
    }
}
