package mobi.sr.game.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Scaling;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Image;

/* JADX INFO: loaded from: classes3.dex */
public class Tachometer extends WidgetGroup implements IDaypartStyle {
    private static final float ARROW_MAX = -130.0f;
    private static final float ARROW_MIN = 130.0f;
    private static final int PRM_MAX = 8000;
    private Image arrow;
    private Image background;
    private final Drawable drawableArrowDay;
    private final Drawable drawableArrowNight;
    private final Drawable drawableBackgroundDay;
    private final Drawable drawableBackgroundNight;
    private AdaptiveLabel labelSpeed;
    private int rpm;
    private float speed;

    public Tachometer(TextureAtlas atlas) {
        DistanceFieldFont font = (DistanceFieldFont) SRGame.getInstance().getResource().get("fonts/tickingtimebombbb.fnt");
        this.drawableBackgroundDay = new TextureRegionDrawable(atlas.findRegion("tachometer_bg_day"));
        this.drawableBackgroundNight = new TextureRegionDrawable(atlas.findRegion("tachometer_bg_night"));
        this.drawableArrowDay = new TextureRegionDrawable(atlas.findRegion("tachometer_arrow_day"));
        this.drawableArrowNight = new TextureRegionDrawable(atlas.findRegion("tachometer_arrow_night"));
        this.background = new Image(this.drawableBackgroundDay);
        this.background.setFillParent(true);
        this.background.setScaling(Scaling.stretch);
        addActor(this.background);
        this.arrow = new Image(this.drawableArrowDay);
        this.arrow.setScaling(Scaling.stretch);
        addActor(this.arrow);
        AdaptiveLabel.AdaptiveLabelStyle style = new AdaptiveLabel.AdaptiveLabelStyle();
        style.font = font;
        style.fontColor = Color.WHITE;
        style.fontSize = 36.0f;
        this.labelSpeed = AdaptiveLabel.newInstance(style);
        this.labelSpeed.setAlignment(1);
        addActor(this.labelSpeed);
        setRpm(0);
        setSpeed(0.0f);
    }

    public static Tachometer newInstance(TextureAtlas atlas) {
        Tachometer instance = new Tachometer(atlas);
        instance.setSize(instance.getPrefWidth(), instance.getPrefHeight());
        return instance;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        super.act(delta);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        float width = getWidth();
        float height = getHeight();
        this.arrow.setBounds(0.468f * width, 0.425f * height, 0.059f * width, 0.528f * height);
        this.arrow.setOrigin(this.arrow.getWidth() * 0.5f, this.arrow.getHeight() * 0.21f);
        this.labelSpeed.setBounds(0.388f * width, 0.201f * height, 0.215f * width, 0.094f * height);
    }

    public int getRpm() {
        return this.rpm;
    }

    public void setRpm(int rpm) {
        if (rpm < 0) {
            throw new IllegalArgumentException("prm must be >= 0");
        }
        this.rpm = rpm;
        int frpm = rpm <= 8000 ? rpm : 8000;
        float rotate = ARROW_MIN + ((-260.0f) * (frpm / 8000.0f));
        this.arrow.setRotation(rotate);
    }

    public float getSpeed() {
        return this.speed;
    }

    public void setSpeed(float speed) {
        if (this.speed < 0.0f) {
            throw new IllegalArgumentException("speed must be >= 0");
        }
        this.speed = speed;
        this.labelSpeed.setFormatText("%03.0f", Float.valueOf(MathUtils.clamp(speed, 0.0f, 999.0f)));
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return this.background.getPrefWidth();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return this.background.getPrefHeight();
    }

    @Override // mobi.sr.game.ui.IDaypartStyle
    public void setDayStyle() {
        this.background.setDrawable(this.drawableBackgroundDay);
        this.arrow.setDrawable(this.drawableArrowDay);
    }

    @Override // mobi.sr.game.ui.IDaypartStyle
    public void setNightStyle() {
        this.background.setDrawable(this.drawableBackgroundNight);
        this.arrow.setDrawable(this.drawableArrowNight);
    }
}
