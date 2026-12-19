package mobi.sr.game.car.render;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BlendFunc;
import com.badlogic.gdx.graphics.g2d.PolygonBatch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.StageBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.utils.TransformDrawable;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.StretchViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import java.util.List;
import mobi.square.graphics.GLUtils;
import mobi.sr.common.enums.BrakeType;
import mobi.sr.common.enums.SupportAlign;
import mobi.sr.game.SRGame;
import mobi.sr.game.graphics.CarAtlas;
import mobi.sr.game.graphics.MultiTextureBatch;
import mobi.sr.game.graphics.OnGLThread;
import mobi.sr.game.res.AssetCache;
import mobi.sr.game.ui.utils.FrameBufferManager;
import mobi.sr.game.utils.SRUtils;
import mobi.sr.logic.car.CarConfig;
import mobi.sr.logic.car.CarVisual;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.base.BaseCar;
import mobi.sr.logic.car.base.BaseColor;
import mobi.sr.logic.car.paint.Decal;
import mobi.sr.logic.car.paint.Paint;
import mobi.sr.logic.world.TimesOfDay;

/* JADX INFO: loaded from: classes3.dex */
public class CarDrawable implements TransformDrawable, Disposable, DecalAssets.LoadCallback {
    private AssetCache.Asset<CarAtlas> assetCar;
    private BaseCar baseCar;
    private FrameBuffer buffer;
    private float cppm;
    private DecalAssets decalAssets;
    private CarDrawableDefinition definition;
    private int dirty;
    private float frameHeight;
    private float frameWidth;
    private RimSpriteFactory frontRimFactory;
    private WheelSpriteFactory frontWheelFactory;
    private Vector2 headlight;
    private float localSpriteHeight;
    private float localSpriteWidth;
    private Vector2 muffler;
    private RimSpriteFactory rearRimFactory;
    private WheelSpriteFactory rearWheelFactory;
    private Rectangle rectangleNeonDown;
    private Rectangle rectangleNeonUp;
    private Rectangle rectangleShadow;
    private float rotation;
    private Sprite spriteCar;
    private Sprite spriteHeadlight;
    private Sprite spriteMuffler;
    private Sprite spriteNeonDown;
    private Sprite spriteNeonUp;
    private Sprite spriteShadow;
    private UserCar userCar;
    private Viewport viewport;
    private float worldHeight;
    private float worldWidth;

    public enum CarDrawableDefinition {
        LOW(256, 96),
        MEDIUM(512, 192),
        HIGH(1024, 384);

        public final int height;
        public final int width;

        CarDrawableDefinition(int width, int height) {
            this.width = width;
            this.height = height;
        }
    }

    public CarDrawable(CarDrawableDefinition definition) {
        if (definition == null) {
            throw new IllegalArgumentException("definition cannot be null");
        }
        this.definition = definition;
        this.userCar = null;
        this.baseCar = null;
        try {
            this.buffer = SRGame.getInstance().newFrameBuffer(Pixmap.Format.RGBA8888, definition.width, definition.height);
        } catch (Exception e) {
            this.buffer = null;
        }
        this.decalAssets = new DecalAssets(SRGame.getInstance().getAssetCache());
        this.viewport = new StretchViewport(800.0f, 328.0f);
        this.assetCar = null;
        this.spriteCar = null;
        this.headlight = new Vector2();
        this.muffler = new Vector2();
        this.worldWidth = 0.0f;
        this.worldHeight = 0.0f;
        this.frameWidth = 5.0f;
        this.frameHeight = 1.85f;
        this.rectangleShadow = new Rectangle();
        this.rectangleNeonDown = new Rectangle();
        this.rectangleNeonUp = new Rectangle();
        this.dirty = 0;
    }

    private static void nor(Vector2 vector, float width, float height) {
        vector.x /= width;
        vector.y /= height;
    }

    private static void nor(Rectangle rect, float width, float height) {
        rect.x /= width;
        rect.y /= height;
        rect.width /= width;
        rect.height /= height;
    }

    private void createCarSprite(StageBatch batch, DecalBatch decalBatch) {
        float worldTiresHeight;
        float frontWorldTiresHeight;
        CarVisual visual = getCarVisual();
        CarConfig config = getCarConfig();
        CarDrawableDefinition definition = this.definition;
        Camera camera = this.viewport.getCamera();
        Vector2 vec = new Vector2();
        FrameBuffer tmp = SRGame.getInstance().getFrameBuffer1024x512();
        FrameBuffer cbuffer = this.buffer;
        CarAtlas atlas = this.assetCar.getAsset();
        CarAtlas.CarAtlasInfo info = atlas.getInfo();
        TextureAtlas atlasUpgrade = SRGame.getInstance().getAtlasUpgrade();
        Sprite base = atlas.createSprite("base");
        int rwidth = (int) base.getWidth();
        int rheight = (int) base.getHeight();
        float cppm = rwidth / info.getWorldWidth();
        Sprite arcs = atlas.createSprite("arcs");
        Sprite arcsShadow = atlas.createSprite("arcs_shadow");
        Sprite cabin = atlas.createSprite("cabin");
        float worldRadiusDisk = ((config.DISK_SIZE * 0.0254f) + 0.01f) * 0.5f;
        float localRadiusDisk = worldRadiusDisk * cppm;
        if (config.TIRES_INSTALLED) {
            worldTiresHeight = ((config.TIRES_WIDTH * 0.001f) * (config.TIRES_SIDE * 0.01f)) - 0.01f;
        } else {
            worldTiresHeight = config.RIM_INSTALLED.booleanValue() ? config.RIM_SIZE : 0.0f;
        }
        float worldRadiusTires = worldRadiusDisk + worldTiresHeight;
        float localRadiusTires = worldRadiusTires * cppm;
        float frontWorldRadiusDisk = ((config.FRONT_DISK_SIZE * 0.0254f) + 0.01f) * 0.5f;
        float frontLocalRadiusDisk = frontWorldRadiusDisk * cppm;
        if (config.FRONT_TIRES_INSTALLED) {
            frontWorldTiresHeight = ((config.FRONT_TIRES_WIDTH * 0.001f) * (config.FRONT_TIRES_SIDE * 0.01f)) - 0.01f;
        } else {
            frontWorldTiresHeight = config.FRONT_RIM_INSTALLED.booleanValue() ? config.FRONT_RIM_SIZE : 0.0f;
        }
        float frontWorldRadiusTires = frontWorldRadiusDisk + frontWorldTiresHeight;
        float frontLocalRadiusTires = frontWorldRadiusTires * cppm;
        float localCarOriginX = info.getWorldOrigin().x * cppm;
        float localCarOriginY = info.getWorldOrigin().y * cppm;
        float worldOffsetRearWheelX = this.userCar != null ? this.userCar.getRearWheelX() : 0.0f;
        float worldOffsetRearWheelY = this.userCar != null ? this.userCar.getRearWheelY() : 0.0f;
        float worldOffsetFrontWheelX = this.userCar != null ? this.userCar.getFrontWheelX() : 0.0f;
        float worldOffsetFrontWheelY = this.userCar != null ? this.userCar.getFrontWheelY() : 0.0f;
        float localOffsetRearWheelX = worldOffsetRearWheelX * cppm;
        float localOffsetRearWheelY = worldOffsetRearWheelY * cppm;
        float localOffsetFrontWheelX = worldOffsetFrontWheelX * cppm;
        float localOffsetFrontWheelY = worldOffsetFrontWheelY * cppm;
        float localRearX = (info.getWorldRearWheel().x * cppm) + localCarOriginX + localOffsetRearWheelX;
        float localRearY = (info.getWorldRearWheel().y * cppm) + localCarOriginY + localOffsetRearWheelY;
        float localFrontX = (info.getWorldFrontWheel().x * cppm) + localCarOriginX + localOffsetFrontWheelX;
        float localFrontY = (info.getWorldFrontWheel().y * cppm) + localCarOriginY + localOffsetFrontWheelY;
        float localWidth = rwidth;
        float localHeight = rheight;
        Vector2 rear = new Vector2();
        rear.x = localRearX;
        rear.y = localRearY;
        Vector2 front = new Vector2();
        front.x = localFrontX;
        front.y = localFrontY;
        Vector2 direction = new Vector2();
        direction.set(front);
        direction.sub(rear);
        float point = Intersector.intersectRayRay(rear, direction, Vector2.Zero, Vector2.Y);
        float angle = !Float.isInfinite(point) ? -direction.angle() : 0.0f;
        float lcy = (localRearY + localFrontY) * 0.5f;
        batch.end();
        batch.pushBlendFunc();
        batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA, 1);
        batch.setColor(Color.WHITE);
        boolean glScissorTest = Gdx.gl.glIsEnabled(GL20.GL_SCISSOR_TEST);
        if (glScissorTest) {
            Gdx.gl.glDisable(GL20.GL_SCISSOR_TEST);
        }
        CarRender.PROJECTION.set(batch.getProjectionMatrix());
        CarRender.TRANSFORM.set(batch.getTransformMatrix());
        PolygonBatch wheelBatch = SRGame.getInstance().getWheelBatch();
        wheelBatch.begin();
        freeWheelsFactoryes();
        this.frontWheelFactory = new WheelSpriteFactory(CarDrawableDefinition.LOW);
        this.frontWheelFactory.createSprites(wheelBatch, frontWorldRadiusDisk, frontWorldRadiusTires, config.FRONT_TIRES_INSTALLED, CarRender.aresolve(visual.FRONT_DISK_IMAGE), CarRender.aresolve(visual.FRONT_TIRES_IMAGE), getPaint().isDiskPaintedFront(), new Color(getPaint().getDiskColorFront().getColors().get(0).getColor()));
        this.rearWheelFactory = new WheelSpriteFactory(CarDrawableDefinition.LOW);
        this.rearWheelFactory.createSprites(wheelBatch, worldRadiusDisk, worldRadiusTires, config.TIRES_INSTALLED, CarRender.aresolve(visual.DISK_IMAGE), CarRender.aresolve(visual.TIRES_IMAGE), getPaint().isDiskPainted(), new Color(getPaint().getDiskColor().getColors().get(0).getColor()));
        if (config.FRONT_RIM_INSTALLED.booleanValue()) {
            this.frontRimFactory = new RimSpriteFactory(CarDrawableDefinition.LOW);
            this.frontRimFactory.createSprites(wheelBatch, frontWorldRadiusDisk, frontWorldRadiusTires, (int) config.FRONT_DISK_SIZE, config.FRONT_RIM_SIZE, config.FRONT_RIM_RAZVAL, config.FRONT_TIRES_INSTALLED, true, getPaint().isRimPaintedFront(), new Color(getPaint().getRimColorFront().getColors().get(0).getColor()));
        }
        if (config.RIM_INSTALLED.booleanValue()) {
            this.rearRimFactory = new RimSpriteFactory(CarDrawableDefinition.LOW);
            this.rearRimFactory.createSprites(wheelBatch, worldRadiusDisk, worldRadiusTires, (int) config.DISK_SIZE, config.RIM_SIZE, config.RIM_RAZVAL, config.TIRES_INSTALLED, false, getPaint().isRimPainted(), new Color(getPaint().getRimColor().getColors().get(0).getColor()));
        }
        wheelBatch.end();
        this.spriteShadow = atlasUpgrade.createSprite("shadow_day");
        if (visual.NEON_INSTALLED && visual.NEON_NAME != null) {
            this.spriteNeonDown = atlasUpgrade.createSprite(CarRender.aresolve(visual.NEON_NAME + "_down"));
            this.spriteNeonUp = atlasUpgrade.createSprite(CarRender.aresolve(visual.NEON_NAME + "_up"));
        } else {
            this.spriteNeonDown = null;
            this.spriteNeonUp = null;
        }
        if (this.spriteShadow != null) {
            float sourceWidth = this.spriteShadow.getWidth();
            float sourceHeight = this.spriteShadow.getHeight();
            float chassisWidth = localFrontX - localRearX;
            float ppm = (sourceWidth * 0.44444445f) / chassisWidth;
            this.rectangleShadow.width = sourceWidth / ppm;
            this.rectangleShadow.height = sourceHeight / ppm;
            this.rectangleShadow.x = ((localRearX + localFrontX) * 0.5f) - (this.rectangleShadow.width * 0.5f);
            this.rectangleShadow.y = (lcy - localRadiusTires) - (this.rectangleShadow.height * 0.2f);
        }
        if (this.spriteNeonDown != null) {
            float sourceWidth2 = this.spriteNeonDown.getWidth();
            float sourceHeight2 = this.spriteNeonDown.getHeight();
            float chassisWidth2 = localFrontX - localRearX;
            float ppm2 = (sourceWidth2 * 0.54285717f) / chassisWidth2;
            this.rectangleNeonDown.width = sourceWidth2 / ppm2;
            this.rectangleNeonDown.height = sourceHeight2 / ppm2;
            this.rectangleNeonDown.x = ((localRearX + localFrontX) * 0.5f) - (this.rectangleNeonDown.width * 0.5f);
            this.rectangleNeonDown.y = (lcy - localRadiusTires) - (this.rectangleNeonDown.height * 0.435f);
        }
        if (this.spriteNeonUp != null) {
            float sourceWidth3 = this.spriteNeonUp.getWidth();
            float sourceHeight3 = this.spriteNeonUp.getHeight();
            float chassisWidth3 = localFrontX - localRearX;
            float ppm3 = (sourceWidth3 * 0.54285717f) / chassisWidth3;
            this.rectangleNeonUp.width = sourceWidth3 / ppm3;
            this.rectangleNeonUp.height = sourceHeight3 / ppm3;
            this.rectangleNeonUp.x = ((localRearX + localFrontX) * 0.5f) - (this.rectangleNeonUp.width * 0.5f);
            this.rectangleNeonUp.y = (lcy - localRadiusTires) - (this.rectangleNeonUp.height * 0.435f);
        }
        Array<Vector2> points = new Array<>();
        vec.x = localRearX;
        vec.y = lcy - localRadiusTires;
        points.add(vec.cpy());
        vec.x = localFrontX;
        vec.y = lcy - localRadiusTires;
        points.add(vec.cpy());
        vec.x = 0.0f;
        vec.y = 0.0f;
        SRUtils.rotate(vec, angle, localCarOriginX, localCarOriginY);
        points.add(vec.cpy());
        vec.x = localWidth;
        vec.y = 0.0f;
        SRUtils.rotate(vec, angle, localCarOriginX, localCarOriginY);
        points.add(vec.cpy());
        vec.x = localWidth;
        vec.y = localHeight;
        SRUtils.rotate(vec, angle, localCarOriginX, localCarOriginY);
        points.add(vec.cpy());
        vec.x = 0.0f;
        vec.y = localHeight;
        SRUtils.rotate(vec, angle, localCarOriginX, localCarOriginY);
        points.add(vec.cpy());
        vec.x = this.rectangleShadow.getX();
        vec.y = this.rectangleShadow.getY() + (this.rectangleShadow.getHeight() * 0.25f);
        points.add(vec.cpy());
        vec.x = this.rectangleShadow.getX() + this.rectangleShadow.getWidth();
        vec.y = this.rectangleShadow.getY() + (this.rectangleShadow.getHeight() * 0.25f);
        points.add(vec.cpy());
        vec.x = this.rectangleNeonDown.getX();
        vec.y = this.rectangleNeonDown.getY() + (this.rectangleNeonDown.getHeight() * 0.25f);
        points.add(vec.cpy());
        vec.x = this.rectangleNeonDown.getX() + this.rectangleNeonDown.getWidth();
        vec.y = this.rectangleNeonDown.getY() + (this.rectangleNeonDown.getHeight() * 0.25f);
        points.add(vec.cpy());
        vec.x = this.rectangleNeonUp.getX();
        vec.y = this.rectangleNeonUp.getY() + (this.rectangleNeonUp.getHeight() * 0.25f);
        points.add(vec.cpy());
        vec.x = this.rectangleNeonUp.getX() + this.rectangleNeonUp.getWidth();
        vec.y = this.rectangleNeonUp.getY() + (this.rectangleNeonUp.getHeight() * 0.25f);
        points.add(vec.cpy());
        float minX = 0.0f;
        float maxX = 0.0f;
        float minY = 0.0f;
        float maxY = 0.0f;
        boolean inited = false;
        int size = points.size;
        for (int i = 0; i < size; i++) {
            Vector2 p = points.get(i);
            if (inited) {
                if (p.x < minX) {
                    minX = p.x;
                }
                if (p.x > maxX) {
                    maxX = p.x;
                }
                if (p.y < minY) {
                    minY = p.y;
                }
                if (p.y > maxY) {
                    maxY = p.y;
                }
            } else {
                inited = true;
                maxX = p.x;
                minX = maxX;
                maxY = p.y;
                minY = maxY;
            }
        }
        float localOffsetX = -minX;
        float localOffsetY = -minY;
        this.rectangleShadow.x += localOffsetX;
        this.rectangleShadow.y += localOffsetY;
        this.rectangleNeonDown.x += localOffsetX;
        this.rectangleNeonDown.y += localOffsetY;
        this.rectangleNeonUp.x += localOffsetX;
        this.rectangleNeonUp.y += localOffsetY;
        int regionCarWidth = (int) (maxX - minX);
        int regionCarHeight = (int) (maxY - minY);
        this.viewport.setWorldSize(900.0f, 800.0f * (definition.height / definition.width));
        this.viewport.update(definition.width, definition.height, true);
        batch.setProjectionMatrix(camera.projection);
        batch.setTransformMatrix(camera.view);
        decalBatch.setProjectionMatrix(camera.projection);
        decalBatch.setTransformMatrix(camera.view);
        SRGame.getInstance().getFboManager().begin(cbuffer);
        GLUtils.glClear();
        batch.begin();
        drawCarMask(batch);
        batch.end();
        SRGame.getInstance().getFboManager().end();
        vec.x = base.getWidth();
        vec.y = base.getHeight();
        this.viewport.project(vec);
        int maskWidth = (int) vec.x;
        int maskHeight = (int) vec.y;
        drawCarBody(batch, decalBatch, tmp, cbuffer, maskWidth, maskHeight);
        Sprite car = new Sprite(tmp.getColorBufferTexture(), 0, 0, rwidth, rheight);
        car.flip(false, true);
        this.viewport.setWorldSize(900.0f, 800.0f * (definition.height / definition.width));
        this.viewport.update(definition.width, definition.height, true);
        batch.setProjectionMatrix(camera.projection);
        batch.setTransformMatrix(camera.view);
        decalBatch.setProjectionMatrix(camera.projection);
        decalBatch.setTransformMatrix(camera.view);
        SRGame.getInstance().getFboManager().begin(cbuffer);
        GLUtils.glClear();
        batch.begin();
        car.setOrigin(localCarOriginX, localCarOriginY);
        car.setRotation(angle);
        car.setX(car.getX() + localOffsetX);
        car.setY(car.getY() + localOffsetY);
        if (arcs != null) {
            arcs.setX(car.getX());
            arcs.setY(car.getY());
            arcs.setOrigin(car.getOriginX(), car.getOriginY());
            arcs.setRotation(car.getRotation());
            arcs.draw(batch);
        }
        if (cabin != null) {
            cabin.setX(car.getX());
            cabin.setY(car.getY());
            cabin.setOrigin(car.getOriginX(), car.getOriginY());
            cabin.setRotation(car.getRotation());
            cabin.draw(batch);
        }
        drawBrakes(batch, localRearX + localOffsetX, lcy + localOffsetY, localFrontX + localOffsetX, lcy + localOffsetY, cppm);
        drawWheels(batch, localRearX + localOffsetX, lcy + localOffsetY, localFrontX + localOffsetX, lcy + localOffsetY, localRadiusDisk, localRadiusTires, frontLocalRadiusDisk, frontLocalRadiusTires);
        if (arcsShadow != null) {
            arcsShadow.setX(car.getX());
            arcsShadow.setY(car.getY());
            arcsShadow.setOrigin(car.getOriginX(), car.getOriginY());
            arcsShadow.setRotation(car.getRotation());
            arcsShadow.draw(batch);
        }
        car.draw(batch);
        this.headlight.x = info.getWorldHeadlight().x * cppm;
        this.headlight.y = info.getWorldHeadlight().y * cppm;
        SRUtils.rotate(this.headlight, angle, 0.0f, 0.0f);
        this.headlight.x += car.getX() + car.getOriginX();
        this.headlight.y += car.getY() + car.getOriginY();
        this.muffler.x = (info.getWorldMuffler().x + visual.MUFFLER_OFFSET_X) * cppm;
        this.muffler.y = (info.getWorldMuffler().y + visual.MUFFLER_OFFSET_Y) * cppm;
        SRUtils.rotate(this.muffler, angle, 0.0f, 0.0f);
        this.muffler.x += car.getX() + car.getOriginX();
        this.muffler.y += car.getY() + car.getOriginY();
        batch.end();
        SRGame.getInstance().getFboManager().end();
        vec.x = regionCarWidth;
        vec.y = regionCarHeight;
        this.viewport.project(vec);
        this.spriteCar = new Sprite(cbuffer.getColorBufferTexture(), 0, 0, (int) vec.x, (int) vec.y);
        this.spriteCar.setSize(regionCarWidth, regionCarHeight);
        this.spriteCar.flip(false, true);
        float spriteCarWidth = this.spriteCar.getWidth();
        float spriteCarHeight = this.spriteCar.getHeight();
        this.localSpriteWidth = regionCarWidth;
        this.localSpriteHeight = regionCarHeight;
        nor(this.headlight, spriteCarWidth, spriteCarHeight);
        nor(this.muffler, spriteCarWidth, spriteCarHeight);
        nor(this.rectangleShadow, spriteCarWidth, spriteCarHeight);
        nor(this.rectangleNeonDown, spriteCarWidth, spriteCarHeight);
        nor(this.rectangleNeonUp, spriteCarWidth, spriteCarHeight);
        this.rotation = angle;
        this.cppm = cppm;
        this.worldWidth = spriteCarWidth / cppm;
        this.worldHeight = spriteCarHeight / cppm;
        batch.setProjectionMatrix(CarRender.PROJECTION);
        batch.setTransformMatrix(CarRender.TRANSFORM);
        decalBatch.setProjectionMatrix(CarRender.PROJECTION);
        decalBatch.setTransformMatrix(CarRender.TRANSFORM);
        if (glScissorTest) {
            Gdx.gl.glEnable(GL20.GL_SCISSOR_TEST);
        }
        batch.popBlendFunc();
        batch.begin();
    }

    private void drawCarMask(StageBatch batch) {
        CarVisual visual = getCarVisual();
        Paint paint = getPaint();
        CarAtlas atlas = this.assetCar.getAsset();
        boolean rearBumperPainting = visual.REAR_BUMPER_PAINTING;
        boolean centerBumperPainting = visual.CENTER_BUMPER_PAINTING;
        boolean frontBumperPainting = visual.FRONT_BUMPER_PAINTING;
        boolean spoilerPainting = visual.SPOILER_PAINTING;
        TextureAtlas.AtlasRegion base = atlas.findRegion("base");
        TextureAtlas.AtlasRegion rearBumper = atlas.findRegion(visual.REAR_BUMPER_NAME);
        TextureAtlas.AtlasRegion centerBumper = atlas.findRegion(visual.CENTER_BUMPER_NAME);
        TextureAtlas.AtlasRegion frontBumper = atlas.findRegion(visual.FRONT_BUMPER_NAME);
        TextureAtlas.AtlasRegion spoiler = atlas.findRegion(visual.SPOILER_NAME);
        CarRender.drawAtlasRegion(batch, base, paint.getCarColor(), false);
        if (spoiler != null && spoilerPainting) {
            CarRender.drawAtlasRegion(batch, spoiler, paint.getCarColor(), false);
        }
        if (rearBumper != null && rearBumperPainting) {
            CarRender.drawAtlasRegion(batch, rearBumper, paint.getRearBumperColor(), false);
        }
        if (centerBumper != null && centerBumperPainting) {
            CarRender.drawAtlasRegion(batch, centerBumper, paint.getCenterBumperColor(), false);
        }
        if (frontBumper != null && frontBumperPainting) {
            CarRender.drawAtlasRegion(batch, frontBumper, paint.getFrontBumperColor(), false);
        }
    }

    private static void drawByInvMask(MultiTextureBatch batch, Texture mask, Sprite sprite, float scaleX, float scaleY) {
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
        TextureRegion subMask = new TextureRegion(mask, (int) (regionOffsetX * scaleX), (int) (regionOffsetY * scaleY), (int) (regionWidth * scaleX), (int) (regionHeight * scaleY));
        subMask.flip(false, true);
        TextureRegion subRegion = new TextureRegion(sprite);
        batch.draw(subMask, subRegion, regionOffsetX, regionOffsetY, regionWidth, regionHeight);
    }

    private void drawCarBody(StageBatch batch, DecalBatch decalBatch, FrameBuffer out, FrameBuffer mask, int maskWidth, int maskHeight) {
        this.viewport.setWorldSize(800.0f, 328.0f);
        this.viewport.update(out.getWidth(), out.getHeight(), true);
        Camera camera = this.viewport.getCamera();
        FrameBufferManager fboManager = SRGame.getInstance().getFboManager();
        batch.setColor(Color.WHITE);
        batch.setProjectionMatrix(camera.projection);
        batch.setTransformMatrix(camera.view);
        decalBatch.setProjectionMatrix(camera.projection);
        decalBatch.setTransformMatrix(camera.view);
        fboManager.begin(out);
        GLUtils.glClear();
        batch.begin();
        CarVisual visual = getCarVisual();
        Paint paint = getPaint();
        CarAtlas atlas = this.assetCar.getAsset();
        CarAtlas.CarAtlasInfo info = atlas.getInfo();
        float worldOriginX = info.getWorldOrigin().x;
        float worldOriginY = info.getWorldOrigin().y;
        TextureAtlas.AtlasRegion base = atlas.findRegion("base");
        int rwidth = base.originalWidth;
        int rheight = base.originalHeight;
        float cppm = rwidth / info.getWorldWidth();
        boolean rearBumperPainting = visual.REAR_BUMPER_PAINTING;
        boolean centerBumperPainting = visual.CENTER_BUMPER_PAINTING;
        boolean frontBumperPainting = visual.FRONT_BUMPER_PAINTING;
        boolean spoilerPainting = visual.SPOILER_PAINTING;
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
        TextureAtlas.AtlasRegion centerBumper = atlas.findRegion(visual.CENTER_BUMPER_NAME);
        Sprite centerBumperLight = atlas.createSprite(visual.CENTER_BUMPER_NAME.concat("_light"));
        Sprite centerBumperShadow = atlas.createSprite(visual.CENTER_BUMPER_NAME.concat("_shadow"));
        TextureAtlas.AtlasRegion frontBumper = atlas.findRegion(visual.FRONT_BUMPER_NAME);
        Sprite frontBumperLight = atlas.createSprite(visual.FRONT_BUMPER_NAME.concat("_light"));
        Sprite frontBumperShadow = atlas.createSprite(visual.FRONT_BUMPER_NAME.concat("_shadow"));
        TextureAtlas.AtlasRegion spoiler = atlas.findRegion(visual.SPOILER_NAME);
        Sprite spoilerLight = atlas.createSprite(visual.SPOILER_NAME.concat("_light"));
        Sprite spoilerShadow = atlas.createSprite(visual.SPOILER_NAME.concat("_shadow"));
        TextureAtlas atlasUpgrade = SRGame.getInstance().getAtlasUpgrade();
        Sprite spriteIntercooler = atlasUpgrade.createSprite(visual.INTERCOOLER_IMAGE);
        if (backDetails != null) {
            backDetails.draw(batch);
        }
        if (spriteIntercooler != null && visual.INTERCOOLER_SHOW.booleanValue()) {
            spriteIntercooler.setSize((spriteIntercooler.getWidth() / 250.0f) * cppm, (spriteIntercooler.getHeight() / 250.0f) * cppm);
            Vector2 origin = new Vector2();
            origin.x = atlas.getInfo().getWorldOrigin().x;
            origin.y = atlas.getInfo().getWorldOrigin().y;
            Vector2 intercooler = new Vector2();
            intercooler.set(atlas.getInfo().getWorldIntercooler());
            float origX = origin.x * cppm;
            float origY = origin.y * cppm;
            spriteIntercooler.setPosition(((intercooler.x * cppm) + origX) - (spriteIntercooler.getWidth() * 0.5f), ((intercooler.y * cppm) + origY) - (spriteIntercooler.getHeight() * 0.5f));
            spriteIntercooler.draw(batch);
        }
        batch.pushBlendFunc();
        batch.setBlendFunction(GL20.GL_SRC_ALPHA, 1, GL20.GL_ONE_MINUS_SRC_ALPHA, 1);
        if (glassTintBase != null) {
            CarRender.drawAtlasRegion(batch, glassTintBase, paint.getTintingColor(), true);
        }
        if (glassTint != null) {
            glassTint.draw(batch);
        }
        batch.popBlendFunc();
        TextureRegion subMask = new TextureRegion(mask.getColorBufferTexture(), 0, 0, maskWidth, maskHeight);
        subMask.flip(false, true);
        batch.draw(subMask, 0.0f, 0.0f, rwidth, rheight);
        TextureRegion regionCar = CarRender.REGION_CAR;
        TextureRegion regionDecal = CarRender.REGION_DECAL;
        TextureRegion regionDraw = CarRender.REGION_DRAW;
        Vector2 vec2 = CarRender.VEC2;
        List<Decal> list = paint.getDecals();
        if (!list.isEmpty()) {
            batch.end();
            regionCar.setRegion(subMask);
            decalBatch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA, 0, 1);
            decalBatch.begin();
            CarRender.ajustDecalShader(decalBatch, TimesOfDay.DAY);
            for (Decal decal : list) {
                String image = decal.isUserDecal() ? decal.getFileName() : decal.getBase().getImage();
                AssetCache.Asset<Texture> asset = this.decalAssets.getDecalImage(image);
                if (asset != null) {
                    Texture decalTexture = asset.getAsset();
                    regionDecal.setRegion(decalTexture);
                    float decalX = decal.getX() * cppm;
                    float decalY = decal.getY() * cppm;
                    float decalScale = decal.getScale();
                    float decalRotation = decal.getRotation();
                    float decalW = (regionDecal.getRegionWidth() / 300.0f) * cppm * decalScale;
                    float decalH = (regionDecal.getRegionHeight() / 300.0f) * cppm * decalScale;
                    float decalX2 = (decalX - (0.5f * decalW)) + (worldOriginX * cppm);
                    float decalY2 = (decalY - (0.5f * decalH)) + (worldOriginY * cppm);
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
                                CarRender.COLOR_A1.set(cc.getColor());
                                CarRender.COLOR_B1.set(nc.getColor());
                                vec2.x = (0.5f * decalW) + decalX2;
                                vec2.y = (0.5f * segmentHeight) + segmentY;
                                SRUtils.rotate(vec2, decalRotation, (0.5f * decalW) + decalX2, (0.5f * decalH) + decalY2);
                                float segmentX = decalX2 + (vec2.x - ((0.5f * decalW) + decalX2));
                                decalBatch.draw(regionCar, regionDraw, rwidth, rheight, segmentX, segmentY + (vec2.y - ((0.5f * segmentHeight) + segmentY)), decalW, segmentHeight, 1.0f, decalRotation, CarRender.COLOR_A1, CarRender.COLOR_B1);
                            }
                        }
                    } else {
                        decalBatch.setColor(Color.WHITE);
                        decalBatch.draw(regionCar, regionDecal, rwidth, rheight, decalX2, decalY2, decalW, decalH, 1.0f, decalRotation);
                    }
                }
            }
            decalBatch.end();
            batch.begin();
        }
        batch.end();
        fboManager.end();
        fboManager.begin(mask);
        GLUtils.glClear();
        this.viewport.setWorldSize(800.0f, 328.0f);
        this.viewport.update(mask.getWidth(), mask.getHeight(), true);
        batch.setProjectionMatrix(camera.projection);
        batch.setTransformMatrix(camera.view);
        batch.begin();
        if (spoiler != null && spoilerPainting) {
            CarRender.drawAtlasRegion(batch, spoiler);
        }
        if (rearBumper != null && rearBumperPainting) {
            CarRender.drawAtlasRegion(batch, rearBumper);
        }
        if (centerBumper != null && centerBumperPainting) {
            CarRender.drawAtlasRegion(batch, centerBumper);
        }
        if (frontBumper != null && frontBumperPainting) {
            CarRender.drawAtlasRegion(batch, frontBumper);
        }
        batch.end();
        fboManager.end();
        fboManager.begin(out);
        this.viewport.setWorldSize(800.0f, 328.0f);
        this.viewport.update(out.getWidth(), out.getHeight(), true);
        MultiTextureBatch multiTextureBatch = SRGame.getInstance().getMultiTextureBatch();
        ShaderProgram shaderInvMask = SRGame.getInstance().getShaderInvMask();
        multiTextureBatch.setProjectionMatrix(camera.projection);
        multiTextureBatch.setTransformMatrix(camera.view);
        ShaderProgram lastShader = multiTextureBatch.getShader();
        multiTextureBatch.setShader(shaderInvMask);
        multiTextureBatch.pushBlendFunc();
        multiTextureBatch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA, 1);
        multiTextureBatch.setColor(Color.WHITE);
        multiTextureBatch.begin();
        float scaleX = mask.getWidth() / out.getWidth();
        float scaleY = mask.getHeight() / out.getHeight();
        drawByInvMask(multiTextureBatch, mask.getColorBufferTexture(), shadow, scaleX, scaleY);
        drawByInvMask(multiTextureBatch, mask.getColorBufferTexture(), light, scaleX, scaleY);
        drawByInvMask(multiTextureBatch, mask.getColorBufferTexture(), details, scaleX, scaleY);
        multiTextureBatch.end();
        multiTextureBatch.popBlendFunc();
        multiTextureBatch.setShader(lastShader);
        batch.setProjectionMatrix(camera.projection);
        batch.setTransformMatrix(camera.view);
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
            CarRender.drawAtlasRegion(batch, spoiler);
        }
        if (spoilerLight != null) {
            spoilerLight.draw(batch);
        }
        if (spoilerShadow != null) {
            spoilerShadow.draw(batch);
        }
        if (rearBumper != null && !rearBumperPainting) {
            CarRender.drawAtlasRegion(batch, rearBumper);
        }
        if (rearBumperLight != null) {
            rearBumperLight.draw(batch);
        }
        if (rearBumperShadow != null) {
            rearBumperShadow.draw(batch);
        }
        if (centerBumper != null && !centerBumperPainting) {
            CarRender.drawAtlasRegion(batch, centerBumper);
        }
        if (centerBumperLight != null) {
            centerBumperLight.draw(batch);
        }
        if (centerBumperShadow != null) {
            centerBumperShadow.draw(batch);
        }
        if (frontBumper != null && !frontBumperPainting) {
            CarRender.drawAtlasRegion(batch, frontBumper);
        }
        if (frontBumperLight != null) {
            frontBumperLight.draw(batch);
        }
        if (frontBumperShadow != null) {
            frontBumperShadow.draw(batch);
        }
        batch.end();
        fboManager.end();
    }

    private void drawBrakes(StageBatch batch, float localRearX, float localRearY, float localFrontX, float localFrontY, float cppm) {
        CarVisual visual = getCarVisual();
        CarConfig config = getCarConfig();
        TextureAtlas atlasUpgrade = SRGame.getInstance().getAtlasUpgrade();
        Sprite rearBrake = atlasUpgrade.createSprite(CarRender.aresolve(visual.REAR_BRAKE_IMAGE));
        Sprite frontBrake = atlasUpgrade.createSprite(CarRender.aresolve(visual.FRONT_BRAKE_IMAGE));
        Sprite rearSupport = config.REAR_BRAKE_TYPE == BrakeType.DISK ? atlasUpgrade.createSprite(CarRender.aresolve(visual.REAR_SUPPORT_IMAGE)) : null;
        Sprite frontSupport = config.FRONT_BRAKE_TYPE == BrakeType.DISK ? atlasUpgrade.createSprite(CarRender.aresolve(visual.FRONT_SUPPORT_IMAGE)) : null;
        float worldRadiusRearBrake = config.REAR_BREAKE_SIZE * 0.001f * 0.5f;
        float localRadiusRearBrake = worldRadiusRearBrake * cppm;
        if (rearBrake != null) {
            rearBrake.setSize(2.0f * localRadiusRearBrake, 2.0f * localRadiusRearBrake);
            rearBrake.setPosition((localRearX - localRadiusRearBrake) + 0.0f, (localRearY - localRadiusRearBrake) + 0.0f);
            rearBrake.draw(batch);
        }
        if (config.REAR_BRAKE_TYPE == BrakeType.DISK && rearSupport != null) {
            float worldSupportWidth = config.REAR_SUPPORT_WIDTH * 0.001f * 1.3f;
            float localSupportWidth = worldSupportWidth * cppm;
            float scale = (2.0f * localSupportWidth) / rearSupport.getWidth();
            rearSupport.setSize(rearSupport.getWidth() * scale, rearSupport.getHeight() * scale);
            rearSupport.setOrigin(rearSupport.getWidth() * 0.5f, rearSupport.getHeight() * 0.5f);
            if (config.REAR_SUPPORT_ALIGN == SupportAlign.LEFT) {
                rearSupport.setPosition(((localRearX - localRadiusRearBrake) + 0.0f) - (rearSupport.getWidth() * 0.3f), (localRearY - (rearSupport.getHeight() * 0.5f)) + 0.0f);
            } else {
                rearSupport.flip(true, false);
                rearSupport.setPosition(((localRearX + localRadiusRearBrake) - rearSupport.getWidth()) + 0.0f + (rearSupport.getWidth() * 0.3f), (localRearY - (rearSupport.getHeight() * 0.5f)) + 0.0f);
            }
            rearSupport.draw(batch);
        }
        float worldRadiusFrontBrake = config.FRONT_BREAKE_SIZE * 0.001f * 0.5f;
        float localRadiusFrontBrake = worldRadiusFrontBrake * cppm;
        if (frontBrake != null) {
            frontBrake.setSize(2.0f * localRadiusFrontBrake, 2.0f * localRadiusFrontBrake);
            frontBrake.setPosition((localFrontX - localRadiusFrontBrake) + 0.0f, (localFrontY - localRadiusFrontBrake) + 0.0f);
            frontBrake.draw(batch);
        }
        if (config.FRONT_BRAKE_TYPE == BrakeType.DISK && frontSupport != null) {
            float worldSupportWidth2 = config.FRONT_SUPPORT_WIDTH * 0.001f * 1.3f;
            float localSupportWidth2 = worldSupportWidth2 * cppm;
            float scale2 = (2.0f * localSupportWidth2) / frontSupport.getWidth();
            frontSupport.setSize(frontSupport.getWidth() * scale2, frontSupport.getHeight() * scale2);
            frontSupport.setOrigin(frontSupport.getWidth() * 0.5f, frontSupport.getHeight() * 0.5f);
            if (config.FRONT_SUPPORT_ALIGN == SupportAlign.LEFT) {
                frontSupport.setPosition(((localFrontX - localRadiusFrontBrake) + 0.0f) - (frontSupport.getWidth() * 0.3f), (localFrontY - (frontSupport.getHeight() * 0.5f)) + 0.0f);
            } else {
                frontSupport.flip(true, false);
                frontSupport.setPosition(((localFrontX + localRadiusFrontBrake) - frontSupport.getWidth()) + 0.0f + (frontSupport.getWidth() * 0.3f), (localFrontY - (frontSupport.getHeight() * 0.5f)) + 0.0f);
            }
            frontSupport.draw(batch);
        }
    }

    private void drawWheels(StageBatch batch, float localRearX, float localRearY, float localFrontX, float localFrontY, float localRadiusDisk, float localRadiusTires, float localRadiusFrontDisk, float localRadiusFrontTires) {
        Sprite sprite;
        Sprite sprite2;
        Sprite sprite3;
        Sprite sprite4;
        if (this.frontWheelFactory != null && (sprite4 = this.frontWheelFactory.getCompiledWheel()) != null) {
            sprite4.setSize(localRadiusFrontTires * 2.0f, localRadiusFrontTires * 2.0f);
            sprite4.setPosition(localFrontX - localRadiusFrontTires, localFrontY - localRadiusFrontTires);
            sprite4.draw(batch);
        }
        if (this.frontRimFactory != null && (sprite3 = this.frontRimFactory.getCompiledRim()) != null) {
            sprite3.setSize(localRadiusFrontTires * 2.0f, localRadiusFrontTires * 2.0f);
            sprite3.setPosition(localFrontX - localRadiusFrontTires, localFrontY - localRadiusFrontTires);
            sprite3.draw(batch);
        }
        if (this.rearWheelFactory != null && (sprite2 = this.rearWheelFactory.getCompiledWheel()) != null) {
            sprite2.setSize(localRadiusTires * 2.0f, localRadiusTires * 2.0f);
            sprite2.setPosition(localRearX - localRadiusTires, localRearY - localRadiusTires);
            sprite2.draw(batch);
        }
        if (this.rearRimFactory != null && (sprite = this.rearRimFactory.getCompiledRim()) != null) {
            sprite.setSize(localRadiusTires * 2.0f, localRadiusTires * 2.0f);
            sprite.setPosition(localRearX - localRadiusTires, localRearY - localRadiusTires);
            sprite.draw(batch);
        }
    }

    private void freeAll() {
        AssetCache cache = SRGame.getInstance().getAssetCache();
        if (this.assetCar != null) {
            cache.free(this.assetCar);
            this.assetCar = null;
        }
        this.decalAssets.freeAll();
        freeWheelsFactoryes();
    }

    private void freeWheelsFactoryes() {
        if (this.frontWheelFactory != null) {
            this.frontWheelFactory.dispose();
            this.frontWheelFactory = null;
        }
        if (this.rearWheelFactory != null) {
            this.rearWheelFactory.dispose();
            this.rearWheelFactory = null;
        }
        if (this.frontRimFactory != null) {
            this.frontRimFactory.dispose();
            this.frontRimFactory = null;
        }
        if (this.rearRimFactory != null) {
            this.rearRimFactory.dispose();
            this.rearRimFactory = null;
        }
    }

    private void loadAssets() {
        CarVisual visual = getCarVisual();
        Paint paint = getPaint();
        if (visual == null || paint == null) {
            freeAll();
            return;
        }
        AssetCache cache = SRGame.getInstance().getAssetCache();
        this.assetCar = AssetCache.reloadAsync(cache, this.assetCar, visual.CAR_ATLAS, CarAtlas.class);
        if (this.userCar != null) {
            this.decalAssets.reloadAsync(paint.getDecals(), this.userCar.getId(), this);
        }
    }

    @Override // mobi.sr.game.car.render.DecalAssets.LoadCallback
    public void onImageLoaded(String image) {
        if (getCarVisual() != null) {
            AssetCache cache = SRGame.getInstance().getAssetCache();
            this.assetCar = AssetCache.reloadAsync(cache, this.assetCar, getCarVisual().CAR_ATLAS, CarAtlas.class);
            this.dirty = 1;
        }
    }

    public boolean isLoaded() {
        boolean loaded = true & AssetCache.isLoaded(this.assetCar, true);
        return loaded & this.decalAssets.isLoaded();
    }

    @OnGLThread
    public boolean updateGraphics(Batch batch, DecalBatch decalBatch) {
        if (this.dirty == 0) {
            return true;
        }
        if (this.dirty != 1) {
            return false;
        }
        if (!isLoaded() || this.buffer == null) {
            return false;
        }
        CarVisual visual = getCarVisual();
        createCarSprite((StageBatch) batch, decalBatch);
        freeAll();
        this.dirty = 0;
        TextureAtlas atlasUpgrade = SRGame.getInstance().getAtlasUpgrade();
        this.spriteHeadlight = atlasUpgrade.createSprite(CarRender.aresolve(visual.HEADLIGHT_NAME));
        this.spriteMuffler = atlasUpgrade.createSprite(visual.MUFFLER_IMAGE);
        return true;
    }

    public CarDrawableDefinition getDefinition() {
        return this.definition;
    }

    public UserCar getUserCar() {
        return this.userCar;
    }

    public BaseCar getBaseCar() {
        return this.baseCar;
    }

    public void setUserCar(UserCar userCar) {
        if (this.userCar != userCar) {
            this.userCar = userCar;
            this.baseCar = userCar.getBaseCar();
            this.dirty = 1;
            loadAssets();
        }
    }

    public void setBaseCar(BaseCar baseCar) {
        if (this.userCar != null || this.baseCar != baseCar) {
            this.userCar = null;
            this.baseCar = baseCar;
            this.dirty = 1;
            loadAssets();
        }
    }

    public void setEmpty() {
        this.userCar = null;
        this.baseCar = null;
        this.dirty = 0;
        freeAll();
    }

    private CarConfig getCarConfig() {
        if (this.userCar != null) {
            return this.userCar.getConfig();
        }
        if (this.baseCar != null) {
            return this.baseCar.getConfig();
        }
        return null;
    }

    private CarVisual getCarVisual() {
        if (this.userCar != null) {
            return this.userCar.getVisual();
        }
        if (this.baseCar != null) {
            return this.baseCar.getVisual();
        }
        return null;
    }

    private Paint getPaint() {
        if (this.userCar != null) {
            return this.userCar.getPaint();
        }
        if (this.baseCar != null) {
            return this.baseCar.getPaint();
        }
        return null;
    }

    public void dirty() {
        this.dirty = 1;
        loadAssets();
    }

    public boolean isDirty() {
        return this.dirty != 0;
    }

    public Texture getCarTexture() {
        return this.buffer.getColorBufferTexture();
    }

    public TextureRegion getCarRegion() {
        return this.spriteCar;
    }

    public float getCppm() {
        return this.cppm;
    }

    public float getWorldWidth() {
        return this.worldWidth;
    }

    public float getWorldHeight() {
        return this.worldHeight;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.utils.Drawable
    public void draw(Batch batch, float x, float y, float width, float height) {
        if ((this.userCar != null || this.baseCar != null) && !isDirty()) {
            if (this.frameWidth > this.worldWidth) {
                float fwidth = width * (this.worldWidth / this.frameWidth);
                x += (width - fwidth) * 0.5f;
                width = fwidth;
            }
            if (this.frameHeight > this.worldHeight) {
                float fheight = height * (this.worldHeight / this.frameHeight);
                y += (height - fheight) * 0.5f;
                height = fheight;
            }
            drawFrame(batch, x, y, width, height);
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.utils.TransformDrawable
    public void draw(Batch batch, float x, float y, float originX, float originY, float width, float height, float scaleX, float scaleY, float rotation) {
        draw(batch, x, y, width, height);
    }

    private void drawFrame(Batch batch, float x, float y, float width, float height) {
        if (width != 0.0f && height != 0.0f) {
            StageBatch sbatch = batch instanceof StageBatch ? (StageBatch) batch : null;
            if (this.spriteShadow != null) {
                Rectangle r = this.rectangleShadow;
                this.spriteShadow.setSize(r.width * width, r.height * height);
                this.spriteShadow.setPosition((r.x * width) + x, (r.y * height) + y);
                this.spriteShadow.draw(batch);
            }
            if (sbatch != null && this.spriteNeonDown != null) {
                Rectangle r2 = this.rectangleNeonDown;
                this.spriteNeonDown.setSize(r2.width * width, r2.height * height);
                this.spriteNeonDown.setPosition((r2.x * width) + x, (r2.y * height) + y);
                this.spriteNeonDown.draw(batch);
            }
            if (sbatch != null && this.spriteMuffler != null) {
                float ppmx = width / (this.localSpriteWidth / this.cppm);
                float ppmy = height / (this.localSpriteHeight / this.cppm);
                this.spriteMuffler.setSize((this.spriteMuffler.getRegionWidth() / 300.0f) * ppmx, (this.spriteMuffler.getRegionHeight() / 300.0f) * ppmy);
                this.spriteMuffler.setOrigin(0.0f, this.spriteMuffler.getHeight() * 0.5f);
                this.spriteMuffler.setPosition(((this.muffler.x * width) + x) - this.spriteMuffler.getOriginX(), ((this.muffler.y * height) + y) - this.spriteMuffler.getOriginY());
                this.spriteMuffler.setRotation(this.rotation);
                this.spriteMuffler.draw(batch);
            }
            this.spriteCar.setPosition(x, y);
            this.spriteCar.setSize(width, height);
            this.spriteCar.draw(batch);
            if (sbatch != null && this.spriteNeonUp != null) {
                Rectangle r3 = this.rectangleNeonUp;
                this.spriteNeonUp.setSize(r3.width * width, r3.height * height);
                this.spriteNeonUp.setPosition((r3.x * width) + x, (r3.y * height) + y);
                this.spriteNeonUp.draw(batch);
            }
            if (sbatch != null && this.spriteHeadlight != null) {
                float ppmx2 = width / (this.localSpriteWidth / this.cppm);
                float ppmy2 = height / (this.localSpriteHeight / this.cppm);
                this.spriteHeadlight.setSize((this.spriteHeadlight.getRegionWidth() / 300.0f) * ppmx2, (this.spriteHeadlight.getRegionHeight() / 300.0f) * ppmy2);
                this.spriteHeadlight.setOrigin(this.spriteHeadlight.getWidth() * 0.5f, this.spriteHeadlight.getHeight() * 0.5f);
                this.spriteHeadlight.setPosition(((this.headlight.x * width) + x) - this.spriteHeadlight.getOriginX(), ((this.headlight.y * height) + y) - this.spriteHeadlight.getOriginY());
                this.spriteHeadlight.setRotation(this.rotation);
                sbatch.pushBlendFunc();
                sbatch.setBlendFunction(BlendFunc.SCREEN);
                this.spriteHeadlight.draw(batch);
                sbatch.popBlendFunc();
            }
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.utils.Drawable
    public float getLeftWidth() {
        return 0.0f;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.utils.Drawable
    public void setLeftWidth(float leftWidth) {
        throw new UnsupportedOperationException();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.utils.Drawable
    public float getRightWidth() {
        return 0.0f;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.utils.Drawable
    public void setRightWidth(float rightWidth) {
        throw new UnsupportedOperationException();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.utils.Drawable
    public float getTopHeight() {
        return 0.0f;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.utils.Drawable
    public void setTopHeight(float topHeight) {
        throw new UnsupportedOperationException();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.utils.Drawable
    public float getBottomHeight() {
        return 0.0f;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.utils.Drawable
    public void setBottomHeight(float bottomHeight) {
        throw new UnsupportedOperationException();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.utils.Drawable
    public void setMinWidth(float minWidth) {
        throw new UnsupportedOperationException();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.utils.Drawable
    public float getMinWidth() {
        return this.frameWidth > this.worldWidth ? this.frameWidth : this.worldWidth;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.utils.Drawable
    public void setMinHeight(float minHeight) {
        throw new UnsupportedOperationException();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.utils.Drawable
    public float getMinHeight() {
        return this.frameHeight > this.worldHeight ? this.frameHeight : this.worldHeight;
    }

    public float getFrameWidth() {
        return this.frameWidth;
    }

    public void setFrameWidth(float frameWidth) {
        this.frameWidth = frameWidth;
    }

    public float getFrameHeight() {
        return this.frameHeight;
    }

    public void setFrameHeight(float frameHeight) {
        this.frameHeight = frameHeight;
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        this.dirty = 0;
        this.userCar = null;
        this.baseCar = null;
        if (this.buffer != null) {
            SRGame.getInstance().disposeFrameBuffer(this.buffer);
            this.buffer = null;
        }
        freeAll();
    }
}
