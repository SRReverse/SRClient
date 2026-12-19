package mobi.sr.game.ui.viewer;

import com.badlogic.gdx.math.Ellipse;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import mobi.sr.game.SRGame;
import mobi.sr.game.ground.GarageGround;
import mobi.sr.game.ui.CarLinkWidget;
import mobi.sr.game.ui.CarLinkWidgetBase;
import mobi.sr.game.ui.ITimesOfDay;
import mobi.sr.game.ui.menu.MenuBase;
import mobi.sr.game.ui.viewer.base.CameraMoveByEquationAction;
import mobi.sr.game.ui.viewer.base.CameraMoveToAction;
import mobi.sr.game.ui.viewer.base.CameraSizeToAction;
import mobi.sr.game.ui.viewer.base.CarBounds;
import mobi.sr.game.ui.viewer.base.CarEntity;
import mobi.sr.game.ui.viewer.base.WorldViewer;
import mobi.sr.game.ui.viewer.base.WorldViewerConfig;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.base.BaseCar;
import mobi.sr.logic.world.TimesOfDay;

/* JADX INFO: loaded from: classes3.dex */
public class GarageViewerBase extends WorldViewer implements ITimesOfDay {
    private CarEntity carEntity;
    private CarLinkWidgetBase carLinkWidget;
    private boolean isAutoRemoveCar;

    public static class GarageViewerBaseConfig extends WorldViewerConfig {
    }

    public GarageViewerBase(GarageViewerBaseConfig config) {
        super(config);
        GarageGround.Builder builder = new GarageGround.Builder();
        builder.setTimesOfDay(config.timesOfDay);
        setGround(builder);
        this.isAutoRemoveCar = true;
        setTimesOfDay(config.timesOfDay);
    }

    protected CarLinkWidgetBase newCarLinkWidget(GarageViewerBase viewer, CarEntity carEntity) {
        return CarLinkWidget.newInstance(viewer, carEntity);
    }

    public void showCar(BaseCar baseCar, Vector2 position) {
        if (this.isAutoRemoveCar) {
            if (this.carEntity != null) {
                this.carEntity.dispose();
                this.carEntity = null;
            }
            if (this.carLinkWidget != null) {
                this.carLinkWidget.remove();
                this.carLinkWidget = null;
            }
        }
        this.carEntity = createCar(baseCar, position);
        this.carEntity.getCarControl().setHandBraking(true);
        this.carLinkWidget = newCarLinkWidget(this, this.carEntity);
        addActor(this.carLinkWidget);
    }

    public void showCar(UserCar userCar, Vector2 position) {
        if (this.isAutoRemoveCar) {
            if (this.carEntity != null) {
                this.carEntity.dispose();
                this.carEntity = null;
            }
            if (this.carLinkWidget != null) {
                this.carLinkWidget.remove();
                this.carLinkWidget = null;
            }
        }
        this.carEntity = createCar(userCar, position);
        this.carEntity.getCarControl().setHandBraking(true);
        this.carLinkWidget = newCarLinkWidget(this, this.carEntity);
        addActor(this.carLinkWidget);
    }

    public void hideCar() {
        if (this.carEntity != null) {
            this.carEntity.dispose();
            this.carEntity = null;
        }
        if (this.carLinkWidget != null) {
            this.carLinkWidget.remove();
            this.carLinkWidget = null;
        }
    }

    public void cameraSetup(MenuBase menu) {
        cameraSetup(menu, false);
    }

    public void cameraAnimSetup(MenuBase menu) {
        cameraSetup(menu, true);
    }

    private void cameraSetup(MenuBase menu, boolean anim) {
        if (this.carEntity != null && menu != null) {
            CarBounds bounds = getCarLinkWidget().getBounds();
            float boundsLeft = bounds.left;
            float boundsRight = bounds.right;
            float boundsTop = bounds.top;
            float boundsBottom = bounds.bottom;
            float boundsWidth = boundsRight - boundsLeft;
            float boundsHeight = boundsTop - boundsBottom;
            float boundsCX = (boundsRight + boundsLeft) * 0.5f;
            float boundsCY = (boundsTop + boundsBottom) * 0.5f;
            menu.validate();
            float borderLeft = menu.getBorderLeft();
            float borderRight = menu.getBorderRight();
            float borderTop = menu.getBorderTop();
            float borderBottom = menu.getBorderBottom();
            float borderWidth = borderRight - borderLeft;
            float borderHeight = borderTop - borderBottom;
            float borderCX = (borderRight + borderLeft) * 0.5f;
            float borderCY = (borderTop + borderBottom) * 0.5f;
            float prefCameraHeight = this.ground.getPrefCameraHeight();
            float ppmx = getPointsPerMeterX();
            float ppmy = getPointsPerMeterY();
            float worldWidth = getWorldCamera().getWorldWidth();
            float worldHeight = getWorldCamera().getWorldHeight();
            float scaleX = borderWidth / boundsWidth;
            float scaleY = borderHeight / boundsHeight;
            float scaleN = getWorldCamera().getWorldHeight() / prefCameraHeight;
            float scaleMin = Math.min(scaleX, scaleY);
            float scale = Math.min(scaleMin, scaleN);
            float cx = getX(1);
            float cy = getY(1);
            float bcx = cx + ((boundsCX - cx) * scale);
            float bcy = cy + ((boundsCY - cy) * scale);
            float x = bcx - borderCX;
            float y = bcy - borderCY;
            float owx = x / (ppmx * scale);
            float owy = y / (ppmy * scale);
            float wh = getWorldCamera().getWorldHeight() * (1.0f / scale);
            float ww = wh * (getWidth() / getHeight());
            float wx = (getWorldCamera().getWorldX() + owx) - ((ww - worldWidth) * 0.5f);
            float wy = (getWorldCamera().getWorldY() + owy) - ((wh - worldHeight) * 0.5f);
            if (anim) {
                cameraAnimSetup(wx, wy, wh);
            } else {
                cameraSetup(wx, wy, wh);
            }
        }
    }

    public void cameraSetup(float x, float y, float height) {
        cameraSetup(x, y, height, false, false, false);
    }

    public void cameraAnimSetup(float x, float y, float height) {
        cameraSetup(x, y, height, true, false, false);
    }

    public void cameraFluctuationSetup(float x, float y, float height) {
        cameraSetup(x, y, height, true, true, true);
    }

    private void cameraSetup(float x, float y, float height, boolean anim, boolean fluctuation, boolean accelerometer) {
        float aw = getWidth();
        float ah = getHeight();
        float scale = (!(aw > 0.0f) || !(ah > 0.0f)) ? 0.0f : aw / ah;
        float width = height * scale;
        clearActions();
        if (anim) {
            Ellipse ellipse = new Ellipse(x - 0.125f, y, 0.25f, 0.1f);
            CameraMoveByEquationAction.EllipseEquation equation = new CameraMoveByEquationAction.EllipseEquation(ellipse);
            addAction(Actions.sequence(Actions.parallel(CameraMoveToAction.newAction(x, y, 0.5f, Interpolation.exp10), CameraSizeToAction.newAction(width, height, 0.5f, Interpolation.exp10)), Actions.parallel((fluctuation && SRGame.getInstance().isCameraFluctuationEnabled()) ? Actions.forever(CameraMoveByEquationAction.newAction(equation, 50.0f, Interpolation.linear)) : Actions.forever(CameraMoveToAction.newAction(x, y, 0.0f, Interpolation.exp10)))));
        } else {
            getWorldCamera().setWorldX(x);
            getWorldCamera().setWorldY(y);
            getWorldCamera().setWorldWidth(width);
            getWorldCamera().setWorldHeight(height);
        }
    }

    public boolean isAutoRemoveCar() {
        return this.isAutoRemoveCar;
    }

    public void setAutoRemoveCar(boolean isAutoRemoveCar) {
        this.isAutoRemoveCar = isAutoRemoveCar;
    }

    public long getCarId() {
        UserCar userCar;
        if (this.carEntity == null || (userCar = this.carEntity.getUserCar()) == null) {
            return -1L;
        }
        return userCar.getId();
    }

    public CarEntity getCarEntity() {
        return this.carEntity;
    }

    public CarLinkWidgetBase getCarLinkWidget() {
        return this.carLinkWidget;
    }

    @Override // mobi.sr.game.ui.viewer.base.WorldViewer, mobi.sr.game.ui.ITimesOfDay
    public void setTimesOfDay(TimesOfDay timesOfDay) {
        super.setTimesOfDay(timesOfDay);
    }
}
