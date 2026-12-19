package mobi.sr.game.ui.viewer;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.utils.Scaling;
import mobi.sr.common.enums.Direction;
import mobi.sr.game.SRGame;
import mobi.sr.game.car.render.CarRender;
import mobi.sr.game.event.SettingsEvent;
import mobi.sr.game.ground.GarageGround;
import mobi.sr.game.ui.CarLinkWidgetBase;
import mobi.sr.game.ui.CarPreviewWidget;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.viewer.base.CarEntity;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.base.BaseCar;
import mobi.sr.logic.garage.Garage;
import mobi.sr.logic.user.User;
import net.engio.mbassy.listener.Handler;
import org.apache.commons.lang3.StringUtils;

/* JADX INFO: loaded from: classes.dex */
public class GarageViewer extends GarageViewerBase implements IObserver {
    private static final boolean ENABLE_CAR_PREVIEW = false;
    private CarPreviewWidget carPreviewWidget;
    private Image engine;
    private GarageViewerListener listener;
    private boolean needsUpdateWheelPosition;
    private float noTestTime;
    private CarEntity prevCarEntity;
    private CarLinkWidgetBase prevCarLinkWidget;

    /* JADX INFO: loaded from: classes3.dex */
    public static class GarageViewerConfig extends GarageViewerBase.GarageViewerBaseConfig {
    }

    /* JADX INFO: loaded from: classes3.dex */
    public interface GarageViewerListener {
        void slideToLeft();

        void slideToRight();

        void updateWheelPosition(long j, float f, float f2, float f3, float f4);
    }

    public GarageViewer(GarageViewerConfig config) {
        super(config);
        Texture textureEngineBg = SRGame.getInstance().getTexture("images/engine_bg.jpg");
        setFillParent(true);
        setAutoRemoveCar(false);
        this.engine = new Image();
        this.engine.setFillParent(true);
        this.engine.setTexture(textureEngineBg);
        this.engine.setScaling(Scaling.fill);
        this.engine.setVisible(false);
        this.engine.getColor().a = 0.0f;
        addActor(this.engine);
        this.needsUpdateWheelPosition = true;
        this.prevCarEntity = null;
        this.prevCarLinkWidget = null;
        this.noTestTime = 0.0f;
        boolean useAccelerometer = Gdx.input.isPeripheralAvailable(Input.Peripheral.Accelerometer) && SRGame.getInstance().isAccelerometerEnabled();
        getWorldCamera().setUseAccelerometer(useAccelerometer);
    }

    @Override // mobi.sr.game.ui.viewer.base.WorldViewer, mobi.sr.game.ui.base.Container, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        super.act(delta);
        if (this.noTestTime > 0.0f) {
            this.noTestTime -= delta;
            if (this.noTestTime < 0.0f) {
                this.noTestTime = 0.0f;
            }
        }
        testUpdateWheelPosition();
    }

    @Override // mobi.sr.game.ui.viewer.base.WorldViewer, mobi.sr.game.ui.base.Container
    protected void onSubscribeReady() {
        subscribe(this);
    }

    @Handler
    public void handleSettingsEvent(SettingsEvent settingsEvent) {
        switch (settingsEvent.getSettings()) {
            case ACCELEROMETER:
                boolean useAccelerometer = ((Boolean) settingsEvent.getValue()).booleanValue();
                getWorldCamera().setUseAccelerometer(useAccelerometer);
                break;
            case CAMERA_FLUCTUATION:
                cameraMoveToCar(getWorldCamera().getWorldWidth());
                break;
        }
    }

    @Override // mobi.sr.game.ui.viewer.base.WorldViewer, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        if (this.carPreviewWidget != null) {
            float width = getWidth();
            float height = getHeight();
            this.carPreviewWidget.setSize(width * 0.5f, height * 0.5f);
            this.carPreviewWidget.setPosition(0.0f, height * 0.5f);
        }
    }

    private void testUpdateWheelPosition() {
        if (this.needsUpdateWheelPosition) {
            CarEntity carEntity = getCarEntity();
            if (carEntity != null) {
                UserCar userCar = carEntity.getUserCar();
                if (userCar == null) {
                    this.needsUpdateWheelPosition = false;
                    return;
                }
                if (carEntity.getCarData().getChassisLinearVelocity().len() < 1.0E-4f && carEntity.getCarData().getChassisAngularVelocity() < 1.0E-4f) {
                    this.needsUpdateWheelPosition = false;
                    Vector2 rearWheelPos = carEntity.getCarData().getRearWheelBodyPosition();
                    Vector2 frontWheelPos = carEntity.getCarData().getFrontWheelBodyPosition();
                    CarRender render = carEntity.getCarRender();
                    long carId = userCar.getId();
                    Vector2 position = carEntity.getPosition();
                    Vector2 offset = new Vector2();
                    offset.x = render.getRearWheelX();
                    offset.y = render.getRearWheelY();
                    offset.rotate(carEntity.getRotation() * 57.295776f);
                    float rearX = rearWheelPos.x - (position.x + offset.x);
                    float rearY = rearWheelPos.y - (position.y + offset.y);
                    offset.x = render.getFrontWheelX();
                    offset.y = render.getFrontWheelY();
                    offset.rotate(carEntity.getRotation() * 57.295776f);
                    float frontX = frontWheelPos.x - (position.x + offset.x);
                    float frontY = frontWheelPos.y - (position.y + offset.y);
                    if (this.listener != null) {
                        Gdx.app.debug(TAG, String.format("updateWheelPosition %d (%f; %f), (%f; %f)", Long.valueOf(carId), Float.valueOf(rearX), Float.valueOf(rearY), Float.valueOf(frontX), Float.valueOf(frontY)));
                        this.listener.updateWheelPosition(carId, rearX, rearY, frontX, frontY);
                        if (this.carPreviewWidget != null) {
                            this.carPreviewWidget.dirty();
                            return;
                        }
                        return;
                    }
                    return;
                }
                return;
            }
            this.needsUpdateWheelPosition = false;
        }
    }

    public void init() {
        Garage garage = SRGame.getInstance().getUser().getGarage();
        if (garage.getCurrentCar() != null) {
            showCar(garage.getCurrentCar(), GarageGround.SHOW_CAR_POSITION);
            this.needsUpdateWheelPosition = true;
        }
        validate();
        cameraSetLeft();
    }

    @Override // mobi.sr.game.utils.observer.IObserver
    public void onEvent(Object object, int event, Object... params) {
        if (object instanceof User) {
            Garage garage = ((User) object).getGarage();
            if (garage.getCurrentCarId() != getCarId()) {
                slide(garage.getCurrentCar(), Direction.FORWARD);
            }
        }
    }

    @Override // mobi.sr.game.ui.viewer.GarageViewerBase
    public void showCar(UserCar userCar, Vector2 position) {
        super.showCar(userCar, position);
        if (this.carPreviewWidget != null) {
            this.carPreviewWidget.setUserCar(userCar);
        }
    }

    @Override // mobi.sr.game.ui.viewer.GarageViewerBase
    public void showCar(BaseCar baseCar, Vector2 position) {
        super.showCar(baseCar, position);
        if (this.carPreviewWidget != null) {
            this.carPreviewWidget.setBaseCar(baseCar);
        }
    }

    @Override // mobi.sr.game.ui.viewer.GarageViewerBase
    public void hideCar() {
        super.hideCar();
        this.needsUpdateWheelPosition = false;
        if (this.prevCarEntity != null) {
            this.prevCarEntity.dispose();
            this.prevCarEntity = null;
        }
        if (this.prevCarLinkWidget != null) {
            this.prevCarLinkWidget.remove();
            this.prevCarLinkWidget = null;
        }
    }

    public void slide(UserCar userCar, Direction direction) {
        if (direction == null) {
            throw new IllegalArgumentException("direction cannot be null");
        }
        CarEntity prevCarEntity = getCarEntity();
        if (prevCarEntity == null) {
            showCar(userCar, GarageGround.SHOW_CAR_POSITION);
            this.needsUpdateWheelPosition = true;
        } else {
            hideCar();
            showCar(userCar, GarageGround.SHOW_CAR_POSITION);
            this.needsUpdateWheelPosition = true;
        }
    }

    public boolean isCanTest() {
        return this.noTestTime == 0.0f;
    }

    public void test() {
        if (isCanTest()) {
            this.noTestTime = 0.85f;
            CarEntity carEntity = getCarEntity();
            if (carEntity != null) {
                float dx = GarageGround.SHOW_CAR_POSITION.x - carEntity.getPosition().x;
                float dy = 1.0f - carEntity.getPosition().y;
                carEntity.getCarControl().translate(new Vector2(dx, dy));
            }
        }
    }

    public void showEngine() {
        this.engine.clearActions();
        this.engine.addAction(Actions.sequence(Actions.visible(true), Actions.alpha(1.0f, 0.2f, Interpolation.linear), Actions.delay(0.5f), Actions.run(new Runnable() { // from class: mobi.sr.game.ui.viewer.GarageViewer.1
            @Override // java.lang.Runnable
            public void run() {
                GarageViewer.this.setVisibleCars(false);
            }
        })));
    }

    public void hideEngine() {
        this.engine.clearActions();
        setVisibleCars(true);
        this.engine.addAction(Actions.alpha(0.0f, 0.2f, Interpolation.linear));
    }

    public void cameraMoveToCar(float worldWidth) {
        if (getCarEntity() != null) {
            float f = GarageGround.SHOW_CAR_POSITION.x;
            if (worldWidth == 0.0f) {
                worldWidth = getWorldCamera().getWorldWidth();
            }
            float posX = f - (0.5f * worldWidth);
            float posY = (-this.ground.getPrefCameraHeight()) * 0.35f;
            if (posY < this.ground.getMinCameraY()) {
                posY = this.ground.getMinCameraY();
            }
            cameraFluctuationSetup(posX, posY, this.ground.getPrefCameraHeight());
        }
    }

    public void cameraSetLeft() {
        float posY = (-this.ground.getPrefCameraHeight()) * 0.35f;
        if (posY < this.ground.getMinCameraY()) {
            posY = this.ground.getMinCameraY();
        }
        cameraSetup(GarageGround.SHOW_CAR_POSITION.x - 3.25f, posY, this.ground.getPrefCameraHeight());
    }

    public void setListener(GarageViewerListener listener) {
        this.listener = listener;
    }

    public void needsUpdateWheelPosition() {
        this.needsUpdateWheelPosition = true;
    }

    @Override // mobi.sr.game.ui.viewer.base.WorldViewer
    protected void toStringState(StringBuilder builder) {
        CarEntity carEntity = getCarEntity();
        builder.append("current car position: ").append(carEntity != null ? carEntity.getPosition() : "null").append(StringUtils.LF);
    }

    @Override // mobi.sr.game.ui.viewer.base.WorldViewer, com.badlogic.gdx.utils.Disposable
    public void dispose() {
        super.dispose();
        if (this.carPreviewWidget != null) {
            this.carPreviewWidget.dispose();
            this.carPreviewWidget.remove();
            this.carPreviewWidget = null;
        }
    }
}
