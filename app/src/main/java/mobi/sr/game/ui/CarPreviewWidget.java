package mobi.sr.game.ui;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.Scaling;
import mobi.sr.game.SRGame;
import mobi.sr.game.car.render.CarDrawable;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.logic.car.CarVisual;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.base.BaseCar;
import mobi.sr.logic.car.paint.Paint;

/* JADX INFO: loaded from: classes3.dex */
public class CarPreviewWidget extends Container implements Disposable {
    private BaseCar baseCar;
    private CarDrawable drawable;
    private Image image;
    private float lastMinHeight;
    private float lastMinWidth;
    private UserCar userCar;

    public CarPreviewWidget() {
        this(CarDrawable.CarDrawableDefinition.HIGH);
    }

    public CarPreviewWidget(CarDrawable.CarDrawableDefinition definition) {
        this.userCar = null;
        this.baseCar = null;
        init(definition);
    }

    public CarPreviewWidget(UserCar userCar, CarDrawable.CarDrawableDefinition definition) {
        if (userCar == null) {
            throw new IllegalArgumentException("userCar cannot be null");
        }
        this.userCar = userCar;
        this.baseCar = userCar.getBaseCar();
        init(definition);
    }

    public CarPreviewWidget(UserCar userCar) {
        this(userCar, CarDrawable.CarDrawableDefinition.HIGH);
    }

    public CarPreviewWidget(BaseCar baseCar, CarDrawable.CarDrawableDefinition definition) {
        if (baseCar == null) {
            throw new IllegalArgumentException("baseCar cannot be null");
        }
        this.userCar = null;
        this.baseCar = baseCar;
        init(definition);
    }

    public CarPreviewWidget(BaseCar baseCar) {
        this(baseCar, CarDrawable.CarDrawableDefinition.HIGH);
    }

    private void init(CarDrawable.CarDrawableDefinition definition) {
        this.drawable = new CarDrawable(definition);
        if (this.userCar != null) {
            this.drawable.setUserCar(this.userCar);
        } else if (this.baseCar != null) {
            this.drawable.setBaseCar(this.baseCar);
        }
        this.lastMinWidth = this.drawable.getMinWidth();
        this.lastMinHeight = this.drawable.getMinHeight();
        this.image = new Image();
        this.image.setFillParent(true);
        this.image.setScaling(Scaling.fit);
        this.image.setDrawable(this.drawable);
        addActor(this.image);
    }

    public static CarPreviewWidget newInstance() {
        CarPreviewWidget instance = new CarPreviewWidget();
        return instance;
    }

    public static CarPreviewWidget newInstance(CarDrawable.CarDrawableDefinition definition) {
        CarPreviewWidget instance = new CarPreviewWidget(definition);
        return instance;
    }

    @Override // mobi.sr.game.ui.base.Container, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        if (this.drawable != null && isVisible()) {
            float minWidth = this.drawable.getMinWidth();
            float minHeight = this.drawable.getMinHeight();
            if (this.lastMinWidth != minWidth || this.lastMinHeight != minHeight) {
                this.lastMinWidth = minWidth;
                this.lastMinHeight = minHeight;
                this.image.invalidate();
            }
            super.act(delta);
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void draw(Batch batch, float parentAlpha) {
        if (isVisible()) {
            if (this.drawable.isDirty()) {
                this.drawable.updateGraphics(batch, SRGame.getInstance().getDecalBatch());
            }
            super.draw(batch, parentAlpha);
        }
    }

    public void dirty() {
        this.drawable.dirty();
    }

    public void setScaling(Scaling scaling) {
        this.image.setScaling(scaling);
    }

    public void setAlign(int align) {
        this.image.setAlign(align);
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

    public UserCar getUserCar() {
        return this.userCar;
    }

    public BaseCar getBaseCar() {
        return this.baseCar;
    }

    public void setEmpty() {
        this.userCar = null;
        this.baseCar = null;
        this.drawable.setEmpty();
    }

    public void setUserCar(UserCar userCar) {
        if (this.userCar != userCar) {
            this.userCar = userCar;
            this.baseCar = userCar.getBaseCar();
            this.drawable.setUserCar(userCar);
        }
    }

    public void setBaseCar(BaseCar baseCar) {
        if (this.userCar != null || this.baseCar != baseCar) {
            this.userCar = null;
            this.baseCar = baseCar;
            this.drawable.setBaseCar(baseCar);
        }
    }

    public float getFrameWidth() {
        return this.drawable.getFrameWidth();
    }

    public void setFrameWidth(float frameWidth) {
        this.drawable.setFrameWidth(frameWidth);
    }

    public float getFrameHeight() {
        return this.drawable.getFrameHeight();
    }

    public void setFrameHeight(float frameHeight) {
        this.drawable.setFrameHeight(frameHeight);
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        if (this.drawable != null) {
            this.drawable.dispose();
            this.drawable = null;
            this.image.setEmpty();
        }
    }
}
