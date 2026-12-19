package mobi.sr.game.ui.race;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.ui.Widget;
import com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.game.res.SRAtlasNames;
import mobi.sr.game.ui.IDaypartStyle;
import mobi.sr.game.ui.base.Image;

/* JADX INFO: loaded from: classes3.dex */
public class RaceProgress extends WidgetGroup implements IDaypartStyle {
    private Image background;
    private Car car1;
    private Car car2;
    private Drawable drawableBackgroundDay;
    private Drawable drawableBackgroundNight;
    private float progress1;
    private float progress2;

    protected RaceProgress() {
        TextureAtlas atlasRace = SRGame.getInstance().getAtlas(SRAtlasNames.RACE);
        this.drawableBackgroundDay = new NinePatchDrawable(atlasRace.createPatch("race_progress_bg_day"));
        this.drawableBackgroundNight = new NinePatchDrawable(atlasRace.createPatch("race_progress_bg_night"));
        this.background = new Image(this.drawableBackgroundDay);
        this.background.setFillParent(true);
        addActor(this.background);
        this.car1 = Car.newInstance(atlasRace.findRegion("race_progress_car_red"));
        addActor(this.car1);
        this.car2 = Car.newInstance(atlasRace.findRegion("race_progress_car_green"));
        this.car2.setFlipY(true);
        addActor(this.car2);
        this.progress1 = 0.0f;
        this.progress2 = 0.0f;
    }

    public static RaceProgress newInstance() {
        RaceProgress instance = new RaceProgress();
        return instance;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        updateCars();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        if (isVisible()) {
            super.act(delta);
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void draw(Batch batch, float parentAlpha) {
        if (isVisible()) {
            super.draw(batch, parentAlpha);
        }
    }

    public float getProgress1() {
        return this.progress1;
    }

    public void setProgress1(float progress1) {
        this.progress1 = progress1;
        updateCars();
    }

    public float getProgress2() {
        return this.progress2;
    }

    public void setProgress2(float progress2) {
        this.progress2 = progress2;
        updateCars();
    }

    public boolean isVisibleProgress1() {
        return this.car2.isVisible();
    }

    public void setVisibleProgress1(boolean visible) {
        this.car2.setVisible(visible);
    }

    public boolean isVisibleProgress2() {
        return this.car1.isVisible();
    }

    public void setVisibleProgress2(boolean visible) {
        this.car1.setVisible(visible);
    }

    private void updateCars() {
        float p1 = MathUtils.clamp(this.progress1, 0.0f, 1.0f);
        float p2 = MathUtils.clamp(this.progress2, 0.0f, 1.0f);
        float width = getWidth();
        float maxCarWidth = (width - 12.0f) - 25.0f;
        float minCar1Width = this.car1.getMinWidth();
        float minCar2Width = this.car2.getMinWidth();
        float car1Width = minCar1Width + ((maxCarWidth - minCar1Width) * p2);
        float car2Width = minCar2Width + ((maxCarWidth - minCar2Width) * p1);
        this.car1.setSize(car1Width, this.car1.getPrefHeight());
        this.car2.setSize(car2Width, this.car2.getPrefHeight());
        this.car1.setPosition(12.0f, 25.0f);
        this.car2.setPosition(12.0f, 12.0f);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return this.background.getPrefHeight();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return 1920.0f;
    }

    @Override // mobi.sr.game.ui.IDaypartStyle
    public void setDayStyle() {
        this.background.setDrawable(this.drawableBackgroundDay);
    }

    @Override // mobi.sr.game.ui.IDaypartStyle
    public void setNightStyle() {
        this.background.setDrawable(this.drawableBackgroundNight);
    }

    public static class Car extends Widget {
        private TextureRegion regionCar;
        private TextureRegion regionStretch;

        public Car(TextureRegion region) {
            this.regionStretch = new TextureRegion(region, 0, 0, 69, 21);
            this.regionCar = new TextureRegion(region, 69, 0, 73, 21);
        }

        public static Car newInstance(TextureRegion region) {
            Car instance = new Car(region);
            return instance;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.Actor
        public void act(float delta) {
            super.act(delta);
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.Widget, com.badlogic.gdx.scenes.scene2d.Actor
        public void draw(Batch batch, float parentAlpha) {
            super.draw(batch, parentAlpha);
            float x = getX();
            float y = getY();
            float width = getWidth();
            float height = getHeight();
            float prefWidth = getPrefWidth();
            if (width >= prefWidth) {
                float stretch = width - getPrefWidth();
                if (stretch > 0.0f) {
                    batch.draw(this.regionStretch, x, y, stretch, height);
                }
                batch.draw(this.regionCar, x + stretch, y, width - stretch, height);
            }
        }

        public void setFlipY(boolean flipY) {
            this.regionStretch.flip(false, flipY);
            this.regionCar.flip(false, flipY);
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.Widget, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefWidth() {
            return this.regionCar.getRegionWidth();
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.Widget, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefHeight() {
            return this.regionCar.getRegionHeight();
        }
    }
}
