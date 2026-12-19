package mobi.sr.game.ui.viewer.base;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.PolygonBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import com.google.android.gms.games.GamesStatusCodes;
import com.google.common.base.Preconditions;
import java.util.Comparator;
import java.util.concurrent.locks.ReentrantLock;
import mobi.square.graphics.GLUtils;
import mobi.sr.common.proto.compiled.CarDataContainer;
import mobi.sr.game.SRGame;
import mobi.sr.game.car.physics.CarParams;
import mobi.sr.game.car.render.DecalBatch;
import mobi.sr.game.car.render.effects.EffectPool;
import mobi.sr.game.car.render.effects.EffectRenderBase;
import mobi.sr.game.car.render.effects.EffectRenderList;
import mobi.sr.game.car.render.effects.TraceTreadEffect;
import mobi.sr.game.event.WorldCarEvent;
import mobi.sr.game.objects.GroundObjectRendererBase;
import mobi.sr.game.objects.GroundObjectsList;
import mobi.sr.game.objects.IObject;
import mobi.sr.game.ui.ITimesOfDay;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.world.WorldManager;
import mobi.sr.game.world.WorldObjectType;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.base.BaseCar;
import mobi.sr.logic.world.TimesOfDay;
import net.engio.mbassy.listener.Handler;
import net.engio.mbassy.listener.Listener;
import org.apache.commons.lang3.StringUtils;

/* JADX INFO: loaded from: classes.dex */
@Listener
public class WorldViewer extends Container implements Disposable, ITimesOfDay {
    private Vector2 actorMousePosition;
    private final TextureAtlas atlas;
    protected PolygonBatch batch;
    private final Array<CarEntity> cars;
    private WorldViewerConfig config;
    private DecalBatch decalBatch;
    private EffectRenderList effectListBottom;
    private EffectRenderList effectListTop;
    private EffectPool effectPool;
    private boolean enableEffects;
    private boolean enableHeadlight;
    protected Ground ground;
    private boolean isVisibleCars;
    private AdaptiveLabel labelState;
    private final Matrix4 mat4tmp;
    private Vector2 mousePosition;
    private GroundObjectsList objectsList;
    private final TextureRegion regionPointA;
    private final TextureRegion regionPointB;
    private final TextureRegion regionPointC;
    private final TextureRegion regionPointD;
    protected DebugRenderer renderer;
    private TimesOfDay timesOfDay;
    private WorldCamera worldCamera;
    private Vector2 worldMousePosition;
    public static final String TAG = WorldViewer.class.getSimpleName();
    private static final Comparator<CarEntity> COMPARATOR_Z = new Comparator<CarEntity>() { // from class: mobi.sr.game.ui.viewer.base.WorldViewer.1
        @Override // java.util.Comparator
        public int compare(CarEntity o1, CarEntity o2) {
            if (o1.getZ() > o2.getZ()) {
                return -1;
            }
            if (o1.getZ() < o2.getZ()) {
                return 1;
            }
            return 0;
        }
    };

    public WorldViewer(WorldViewerConfig config) {
        this(null, config);
    }

    public WorldViewer(GroundBuilder builder, WorldViewerConfig config) {
        Preconditions.checkNotNull(config);
        this.config = config;
        this.decalBatch = new DecalBatch(128);
        this.batch = new PolygonBatch(GamesStatusCodes.STATUS_SNAPSHOT_NOT_FOUND);
        this.batch.setShader(SRGame.getInstance().getShaderDefault());
        this.mat4tmp = new Matrix4();
        WorldManager.getInstance().createWorld();
        this.worldCamera = new WorldCamera();
        if (builder != null) {
            setGround(builder);
        }
        this.cars = new Array<>();
        this.isVisibleCars = true;
        this.effectPool = new EffectPool();
        this.effectListBottom = new EffectRenderList();
        this.effectListTop = new EffectRenderList();
        this.objectsList = new GroundObjectsList();
        setTimesOfDay(TimesOfDay.DAY);
        this.enableHeadlight = (config.timesOfDay == TimesOfDay.NIGHT || config.timesOfDay == TimesOfDay.EVENING || config.timesOfDay == TimesOfDay.MORNING) && config.enableHeadlight;
        this.enableEffects = config.enableEffects;
        this.atlas = null;
        this.regionPointA = null;
        this.regionPointB = null;
        this.regionPointC = null;
        this.regionPointD = null;
    }

    @Override // mobi.sr.game.ui.base.Container
    protected void onSubscribeReady() {
        subscribe(this);
    }

    @Handler
    public void handleCarEvent(final WorldCarEvent event) {
        if (this.enableEffects) {
            Gdx.app.postRunnable(new Runnable() { // from class: mobi.sr.game.ui.viewer.base.WorldViewer.3
                @Override // java.lang.Runnable
                public void run() {
                    switch (AnonymousClass4.$SwitchMap$mobi$sr$common$proto$compiled$CarDataContainer$WorldEventProto$WorldEventType[event.getEventType().ordinal()]) {
                        case 1:
                            CarEntity entity = event.getCarId() > 0 ? WorldViewer.this.findEntityByCar(event.getCarId()) : WorldViewer.this.findEntityByCar(event.getPid());
                            if (entity != null && SRGame.getInstance().isEffects()) {
                                boolean front = event.getValue() > 0.0f;
                                TraceTreadEffect traceTreadEffect = new TraceTreadEffect(entity, front);
                                traceTreadEffect.setViewer(WorldViewer.this);
                                WorldViewer.this.effectListBottom.add(traceTreadEffect);
                            } else {
                                return;
                            }
                            break;
                    }
                    WorldViewer.this.effectListBottom.handleCarEvent(event);
                    WorldViewer.this.effectListTop.handleCarEvent(event);
                }
            });
        }
    }

    /* JADX INFO: renamed from: mobi.sr.game.ui.viewer.base.WorldViewer$4, reason: invalid class name */
    /* JADX INFO: loaded from: classes3.dex */
    static /* synthetic */ class AnonymousClass4 {
        static final /* synthetic */ int[] $SwitchMap$mobi$sr$common$proto$compiled$CarDataContainer$WorldEventProto$WorldEventType = new int[CarDataContainer.WorldEventProto.WorldEventType.values().length];

        static {
            try {
                $SwitchMap$mobi$sr$common$proto$compiled$CarDataContainer$WorldEventProto$WorldEventType[CarDataContainer.WorldEventProto.WorldEventType.TRACE_TREAD_START.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
        }
    }

    public WorldCamera getWorldCamera() {
        return this.worldCamera;
    }

    private void updateCamera() {
        if (this.ground != null) {
            float minX = this.ground.getMinCameraX();
            float maxX = this.ground.getMaxCameraX();
            float minY = this.ground.getMinCameraY();
            float maxY = this.ground.getMaxCameraY();
            this.worldCamera.validatePosition(minX, maxX, minY, maxY);
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void draw(Batch batch, float parentAlpha) {
        GLUtils.glClear();
        setupBatch(batch);
        drawGround();
        drawObjectsBack();
        drawBottomEffects();
        drawLights();
        drawCars();
        drawObjectsFront();
        drawTopEffects();
        restoreBatch(batch);
        super.draw(batch, parentAlpha);
    }

    private void setupBatch(Batch batch) {
        updateCamera();
        batch.end();
        this.decalBatch.setProjectionMatrix(batch.getProjectionMatrix());
        this.batch.setProjectionMatrix(batch.getProjectionMatrix());
        this.batch.setTransformMatrix(this.worldCamera.computeBaseMatrix(this));
        this.batch.setColor(Color.WHITE);
        this.batch.begin();
    }

    private void drawGround() {
        if (this.ground != null) {
            this.ground.draw(this.batch);
        }
    }

    private void drawBottomEffects() {
        this.effectListBottom.draw(this.batch);
    }

    private void drawCars() {
        if (this.isVisibleCars) {
            for (CarEntity entity : this.cars) {
                if (entity.isVisible()) {
                    Matrix4 transform = this.worldCamera.computeMatrixForCar(this, entity);
                    this.batch.setTransformMatrix(transform);
                    this.decalBatch.setTransformMatrix(transform);
                    entity.getCarRender().draw(this.batch, this.decalBatch);
                    if (getDebug()) {
                        Vector2 position = entity.getPosition();
                        this.batch.draw(this.regionPointA, position.x - 0.05f, position.y - 0.05f, 0.1f, 0.1f);
                        this.batch.draw(this.regionPointB, (position.x - (entity.getCarData().getStaticData().getChassis().chassisWidth * 0.5f)) - 0.05f, position.y - 0.05f, 0.1f, 0.1f);
                        this.batch.draw(this.regionPointC, (position.x + (entity.getCarData().getStaticData().getChassis().chassisWidth * 0.5f)) - 0.05f, position.y - 0.05f, 0.1f, 0.1f);
                        this.batch.draw(this.regionPointD, (position.x + entity.getCarRender().getMufflerX()) - 0.05f, (position.y + entity.getCarRender().getMufflerY()) - 0.05f, 0.1f, 0.1f);
                    }
                    this.batch.flush();
                }
            }
        }
    }

    private void drawTopEffects() {
        this.batch.setTransformMatrix(this.worldCamera.computeBaseMatrix(this));
        this.effectListTop.draw(this.batch);
    }

    private void drawLights() {
        if (this.isVisibleCars) {
            for (CarEntity entity : this.cars) {
                if (entity.isVisible()) {
                    this.batch.setTransformMatrix(this.worldCamera.computeMatrixForCar(this, entity));
                    entity.getCarRender().drawLight(this.batch);
                    this.batch.flush();
                }
            }
        }
    }

    private void drawObjectsBack() {
        this.objectsList.drawBack(this.batch);
    }

    private void drawObjectsFront() {
        this.objectsList.drawFront(this.batch);
    }

    private void restoreBatch(Batch batch) {
        this.batch.end();
        batch.begin();
    }

    @Override // mobi.sr.game.ui.base.Container, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        super.act(delta);
        if (this.ground != null) {
            this.ground.update(delta);
        }
        int cars = this.cars.size;
        if (isVisibleCars() && cars > 0) {
            ReentrantLock lock = WorldManager.getInstance().getLock();
            lock.lock();
            for (int i = 0; i < cars; i++) {
                try {
                    this.cars.get(i).update(delta);
                } catch (Throwable th) {
                    lock.unlock();
                    throw th;
                }
            }
            lock.unlock();
            this.effectListBottom.update(delta);
            this.effectListTop.update(delta);
            this.objectsList.update(delta);
        }
        if (this.worldCamera != null) {
            this.worldCamera.act(delta);
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        updateWorldSize();
        updateCamera();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.Actor
    protected void sizeChanged() {
        super.sizeChanged();
        updateWorldSize();
        updateCamera();
    }

    private void updateWorldSize() {
        float width = getWidth();
        float height = getHeight();
        this.worldCamera.updateWorldSize(width, height);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Group
    public Matrix4 computeTransform() {
        return super.computeTransform();
    }

    protected void addCarEntity(CarEntity entity) {
        this.cars.add(entity);
        this.cars.sort(COMPARATOR_Z);
    }

    public CarEntity createCar(UserCar userCar, Vector2 position, float z, boolean useCamera) {
        if (userCar == null) {
            throw new IllegalArgumentException("userCar cannot be null");
        }
        if (position == null) {
            throw new IllegalArgumentException("position cannot be null");
        }
        CarEntity entity = new CarEntity(this, userCar, position, this.timesOfDay, z, this.enableHeadlight, useCamera);
        addCarEntity(entity);
        return entity;
    }

    public CarEntity createCar(UserCar userCar, float x, float y, float z) {
        return createCar(userCar, new Vector2(x, y), z, true);
    }

    public CarEntity createCar(UserCar userCar, float x, float y, float z, boolean useCamera) {
        return createCar(userCar, new Vector2(x, y), z, useCamera);
    }

    public CarEntity createCar(UserCar userCar, Vector2 position) {
        return createCar(userCar, position, 0.0f, true);
    }

    public CarEntity createCar(BaseCar baseCar, Vector2 position, float z) {
        if (baseCar == null) {
            throw new IllegalArgumentException("baseCar cannot be null");
        }
        if (position == null) {
            throw new IllegalArgumentException("position cannot be null");
        }
        CarEntity entity = new CarEntity(this, baseCar, position, this.timesOfDay, z, this.enableHeadlight);
        addCarEntity(entity);
        return entity;
    }

    public CarEntity createCar(BaseCar baseCar, float x, float y, float z) {
        return createCar(baseCar, new Vector2(x, y), 0.0f);
    }

    public CarEntity createCar(BaseCar baseCar, Vector2 position) {
        return createCar(baseCar, position, 0.0f);
    }

    public CarEntity createCar(UserCar userCar, WorldObjectType type, CarParams carParams, float z, boolean enableHeadlight) {
        CarEntity entity = new CarEntity(this, userCar, type, carParams, z, enableHeadlight, this.timesOfDay);
        addCarEntity(entity);
        return entity;
    }

    public GroundObjectEntity createGroundObject(IObject object, GroundObjectRendererBase renderer) {
        GroundObjectEntity entity = new GroundObjectEntity(object, renderer);
        addGroundObjectEntity(entity);
        return entity;
    }

    public void addGroundObjectEntity(GroundObjectEntity entity) {
        this.objectsList.add(entity);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public CarEntity findEntityByCar(String pid) {
        for (CarEntity entity : this.cars) {
            if (entity.getPid().equals(pid)) {
                return entity;
            }
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public CarEntity findEntityByCar(long carId) {
        for (CarEntity entity : this.cars) {
            if (entity.getCarData().getCarId() == carId) {
                return entity;
            }
        }
        return null;
    }

    void onDisposed(CarEntity entity) {
        if (!this.cars.removeValue(entity, true)) {
            Gdx.app.error(TAG, "onDisposed car not found");
        }
    }

    public boolean isEnableHeadlight() {
        return this.enableHeadlight;
    }

    public void destroyCar(CarEntity entity) {
        if (entity == null) {
            throw new IllegalArgumentException("entity cannot be null");
        }
        if (entity.isDisposed()) {
            throw new IllegalArgumentException("entity was disposed");
        }
        if (this.cars.contains(entity, true)) {
            entity.dispose();
            return;
        }
        throw new IllegalArgumentException("entity not found");
    }

    public Ground getGround() {
        return this.ground;
    }

    public void setGround(GroundBuilder builder) {
        if (builder == null) {
            throw new IllegalArgumentException("builder cannot be null");
        }
        if (this.ground != null) {
            this.ground.dispose();
        }
        this.ground = builder.build(this);
        this.worldCamera.setWorldHeight(this.ground.getPrefCameraHeight());
        updateWorldSize();
        invalidate();
    }

    void onDisposed(Ground ground) {
        if (this.ground != ground) {
            Gdx.app.error(TAG, "onDisposed ground != this.ground");
        } else {
            this.ground = null;
        }
    }

    public <T extends EffectRenderBase> T obtain(Class<T> cls) {
        T t = (T) this.effectPool.obtain(cls);
        t.setViewer(this);
        return t;
    }

    public void free(EffectRenderBase object) {
        this.effectPool.free(object);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void drawDebug(ShapeRenderer shapes) {
        if (getDebug()) {
            if (this.renderer == null) {
                this.renderer = new DebugRenderer(true, true, false, true, true, true);
            }
            shapes.end();
            this.mat4tmp.set(shapes.getProjectionMatrix());
            this.worldCamera.setOrigin(this.mat4tmp);
            Matrix4 transform = this.worldCamera.computeMatrix(this, shapes.getTransformMatrix(), false);
            this.mat4tmp.mul(transform);
            this.renderer.render(WorldManager.getInstance().getWorld(), this.mat4tmp);
            this.mat4tmp.set(shapes.getTransformMatrix());
            shapes.setTransformMatrix(transform);
            shapes.begin();
            if (this.ground != null) {
                this.ground.drawDebug(shapes);
            }
            if (this.isVisibleCars) {
                for (CarEntity entity : this.cars) {
                    if (entity.isVisible()) {
                        shapes.setTransformMatrix(this.worldCamera.computeMatrixForCar(this, entity));
                        entity.getCarRender().drawLightDebug(shapes);
                        shapes.flush();
                    }
                }
                shapes.setTransformMatrix(this.mat4tmp);
                shapes.flush();
            }
        }
    }

    public void dispose() {
        Array<CarEntity> list = new Array<>(this.cars);
        for (CarEntity entity : list) {
            entity.dispose();
        }
        if (this.ground != null) {
            this.ground.dispose();
            this.ground = null;
        }
        if (this.batch != null) {
            this.batch.dispose();
            this.batch = null;
        }
        if (this.decalBatch != null) {
            this.decalBatch.dispose();
            this.decalBatch = null;
        }
        WorldManager.getInstance().destroyWorld();
    }

    public float getGameTime() {
        return WorldManager.getInstance().getWorldTime();
    }

    public float getPointsPerMeterX() {
        return getWidth() / this.worldCamera.getWorldWidth();
    }

    public float getPointsPerMeterY() {
        return getHeight() / this.worldCamera.getWorldHeight();
    }

    @Override // mobi.sr.game.ui.ITimesOfDay
    public TimesOfDay getTimesOfDay() {
        return this.timesOfDay;
    }

    public void setTimesOfDay(TimesOfDay timesOfDay) {
        if (this.timesOfDay != timesOfDay) {
            this.timesOfDay = timesOfDay;
            for (CarEntity entity : this.cars) {
                entity.setTimesOfDay(timesOfDay);
            }
        }
    }

    protected void worldCameraChanged() {
    }

    public boolean isVisibleCars() {
        return this.isVisibleCars;
    }

    public void setVisibleCars(boolean visibleCars) {
        this.isVisibleCars = visibleCars;
    }

    public void worldToActorCoordinates(Vector2 vec, Vector2 coord) {
        worldToActorCoordinates(vec, coord.x, coord.y);
    }

    public void worldToActorCoordinates(Vector2 vec, float x, float y) {
        float wx = x - this.worldCamera.getWorldX();
        float wy = y - this.worldCamera.getWorldY();
        vec.x = getWidth() * (wx / this.worldCamera.getWorldWidth());
        vec.y = getHeight() * (wy / this.worldCamera.getWorldHeight());
    }

    public void worldToActorCoordinates(Vector2 vec, float x, float y, float z, boolean zScaling) {
        float wx = x - this.worldCamera.getWorldX();
        float wy = (y - this.worldCamera.getWorldY()) + z;
        vec.x = getWidth() * (wx / this.worldCamera.getWorldWidth());
        vec.y = getHeight() * (wy / this.worldCamera.getWorldWidth());
    }

    public void actorToWorldCoordinates(Vector2 vec, Vector2 coord) {
        actorToWorldCoordinates(vec, coord.x, coord.y);
    }

    public void actorToWorldCoordinates(Vector2 vec, float x, float y) {
        vec.x = this.worldCamera.getWorldX() + (this.worldCamera.getWorldWidth() * (x / getWidth()));
        vec.y = this.worldCamera.getWorldY() + (this.worldCamera.getWorldHeight() * (y / getHeight()));
    }

    public WorldViewerConfig getConfig() {
        return this.config;
    }

    private CharSequence getStringState() {
        StringBuilder builder = new StringBuilder();
        builder.append("cars: ").append(this.cars.size).append(StringUtils.LF);
        actorToWorldCoordinates(this.worldMousePosition, this.mousePosition);
        worldToActorCoordinates(this.actorMousePosition, this.worldMousePosition);
        builder.append("mousePosition: ").append(this.mousePosition).append(StringUtils.LF);
        builder.append("worldMousePosition: ").append(this.worldMousePosition).append(StringUtils.LF);
        builder.append("actorMousePosition: ").append(this.actorMousePosition).append(StringUtils.LF);
        builder.append("custom (").append(getClass().getSimpleName()).append("):\n");
        int effectsCount = 0 + this.effectListBottom.getSize();
        int effectsCount2 = effectsCount + this.effectListTop.getSize();
        for (CarEntity entity : this.cars) {
            effectsCount2 += entity.getCarRender().getEffectsCount();
        }
        builder.append("effectsCount: ").append(effectsCount2).append(StringUtils.LF);
        builder.append("AssetCache: \n");
        builder.append(SRGame.getInstance().getAssetCache()).append(StringUtils.LF);
        toStringState(builder);
        return builder;
    }

    protected void overAllEffects() {
        this.effectListTop.overAllEffects();
        this.effectListBottom.overAllEffects();
    }

    protected void toStringState(StringBuilder builder) {
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public String toString() {
        return super.toString();
    }
}
