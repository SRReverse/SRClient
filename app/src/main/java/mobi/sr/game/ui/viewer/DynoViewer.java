package mobi.sr.game.ui.viewer;

import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Disposable;
import mobi.sr.common.enums.TrackType;
import mobi.sr.game.car.sounds.CarSoundFactory;
import mobi.sr.game.ground.DynoGround;
import mobi.sr.game.objects.overpass.physics.IOverpass;
import mobi.sr.game.objects.overpass.renderer.OverpassRenderer;
import mobi.sr.game.ui.viewer.base.CameraMoveToAction;
import mobi.sr.game.ui.viewer.base.CameraSizeToAction;
import mobi.sr.game.ui.viewer.base.CarEntity;
import mobi.sr.game.ui.viewer.base.WorldViewer;
import mobi.sr.game.ui.viewer.base.WorldViewerConfig;
import mobi.sr.game.world.WorldManager;
import mobi.sr.logic.car.UserCar;

/* JADX INFO: loaded from: classes3.dex */
public class DynoViewer extends WorldViewer implements Disposable {
    private RaceViewer.RaceCamera camera;
    private CarEntity carEntity;
    private DynoGround ground;
    private boolean locked;
    private IOverpass overpassObject;
    public static final Vector2 SHOW_OVERPASS_POSITION = new Vector2(10.35f, 0.48f);

    public DynoViewer(WorldViewerConfig config) {
        super(config);
        this.locked = false;
        DynoGround.Builder builder = new DynoGround.Builder();
        builder.setTimesOfDay(config.timesOfDay);
        setGround(builder);
        setTimesOfDay(config.timesOfDay);
        this.ground = (DynoGround) getGround();
        this.camera = new RaceViewer.RaceCamera();
    }

    public void showCar(UserCar userCar) {
        if (this.carEntity != null) {
            this.carEntity.dispose();
            this.carEntity = null;
        }
        this.carEntity = createCar(userCar, DynoGround.SHOW_CAR_POSITION);
        this.carEntity.getCarControl().setHandBraking(false);
        this.carEntity.setCarSound(CarSoundFactory.create(userCar.getConfig().SOUND_TYPE, this.carEntity));
        this.carEntity.getCarSound().initializeSounds(TrackType.ASPHALT);
        cameraSetup(DynoGround.SHOW_CAR_POSITION.x - 5.0f, DynoGround.SHOW_CAR_POSITION.y, 4.0f, false);
        setupRollers(this.carEntity.getUserCar().getChassisWidth());
    }

    public void setupRollers(float chassisWidth) {
        this.overpassObject = WorldManager.getInstance().createOverpass(SHOW_OVERPASS_POSITION, 0.001f * chassisWidth);
        OverpassRenderer renderer = new OverpassRenderer(this.overpassObject);
        createGroundObject(this.overpassObject, renderer);
    }

    @Override // mobi.sr.game.ui.viewer.base.WorldViewer, mobi.sr.game.ui.base.Container, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        super.act(delta);
        if (!this.locked) {
            this.camera.update(this.carEntity.getCarData(), true, 0.0f);
            getWorldCamera().setWorldX(this.camera.getCameraPosition().x - (getWorldCamera().getWorldWidth() * 0.5f));
            getWorldCamera().setWorldY(this.camera.getCameraPosition().y - (getWorldCamera().getWorldHeight() * 0.4f));
            if (getWorldCamera().getWorldX() < getGround().getMinCameraX()) {
                getWorldCamera().setWorldX(getGround().getMinCameraX());
            }
            if (getWorldCamera().getWorldRight() > getGround().getMaxCameraX()) {
                getWorldCamera().setWorldX(getGround().getMaxCameraX() - getWorldCamera().getWorldWidth());
            }
        }
    }

    public void blockRollers() {
        if (this.ground != null) {
            this.locked = false;
            this.overpassObject.blockRollers();
        }
    }

    public void releaseRollers() {
        if (this.ground != null) {
            this.locked = true;
            this.overpassObject.releaseRollers();
            lookAt(this.carEntity.getPosition().x, this.carEntity.getPosition().y);
        }
    }

    public CarEntity getCarEntity() {
        return this.carEntity;
    }

    private void cameraSetup(float x, float y, float height, boolean anim) {
        float scale = 0.0f;
        float aw = getWidth();
        float ah = getHeight();
        if (aw > 0.0f && ah > 0.0f) {
            scale = aw / ah;
        }
        float width = height * scale;
        if (anim) {
            clearActions();
            addAction(CameraMoveToAction.newAction(x, y, 0.5f, Interpolation.exp10));
            addAction(CameraSizeToAction.newAction(width, height, 0.5f, Interpolation.exp10));
        } else {
            getWorldCamera().setWorldX(x - (width * 0.5f));
            getWorldCamera().setWorldY(y - (height * 0.5f));
            getWorldCamera().setWorldWidth(width);
            getWorldCamera().setWorldHeight(height);
        }
    }

    private void lookAt(float x, float y) {
        float aw = getWorldCamera().getWorldWidth() * 0.5f;
        float ah = getWorldCamera().getWorldHeight() * 0.3f;
        clearActions();
        addAction(CameraMoveToAction.newAction(x - aw, y - ah, 0.2f, Interpolation.exp5));
    }

    @Override // mobi.sr.game.ui.viewer.base.WorldViewer, com.badlogic.gdx.utils.Disposable
    public void dispose() {
        if (this.overpassObject != null) {
            WorldManager.getInstance().destroyOverpass();
            this.overpassObject = null;
        }
        super.dispose();
    }
}
