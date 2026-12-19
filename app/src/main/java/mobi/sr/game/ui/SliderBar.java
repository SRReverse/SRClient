package mobi.sr.game.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.Disableable;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Scaling;
import com.facebook.appevents.AppEventsConstants;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Button;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.utils.ChangeValueListener;
import mobi.sr.game.ui.utils.OneTouchListener;

/* JADX INFO: loaded from: classes3.dex */
public class SliderBar extends WidgetGroup implements Disableable {
    private Image backgroud;
    private SRButton buttonDown;
    private SRButton buttonUp;
    private Drawable drawableBg;
    private Drawable drawableBgDisabled;
    private Drawable drawableSlider;
    private Drawable drawableSliderDisabled;
    private Image foreground;
    private Image imageDownDisabled;
    private Image imageUpDisabled;
    private boolean isDisabled;
    private AdaptiveLabel labelMax;
    private AdaptiveLabel labelMin;
    private LabelValue labelValue;
    private SliderBarListener listener;
    private float max;
    private float min;
    private Image shadow;
    private Image slider;
    private Rectangle sliderRect;
    private float value;

    public interface SliderBarListener {
        void changeValue(SliderBar sliderBar, float f);

        void disableClicked(SliderBar sliderBar);
    }

    public SliderBar(TextureAtlas atlas, DistanceFieldFont font, String title) {
        this.labelValue = LabelValue.newInstance(atlas, font, title);
        addActor(this.labelValue);
        this.shadow = new Image(atlas.findRegion("slider_shadow"));
        this.shadow.setScaling(Scaling.stretch);
        addActor(this.shadow);
        this.drawableBg = new TextureRegionDrawable(atlas.findRegion("slider_bg"));
        this.drawableBgDisabled = new TextureRegionDrawable(atlas.findRegion("slider_disabled_bg"));
        this.backgroud = new Image();
        this.backgroud.setScaling(Scaling.stretch);
        this.backgroud.setDrawable(this.drawableBg);
        addActor(this.backgroud);
        Button.ButtonStyle styleUp = new Button.ButtonStyle();
        styleUp.up = new TextureRegionDrawable(atlas.findRegion("slider_plus_up"));
        styleUp.down = new TextureRegionDrawable(atlas.findRegion("slider_plus_down"));
        styleUp.disabled = new TextureRegionDrawable(atlas.findRegion("slider_plus_disabled"));
        Button.ButtonStyle styleDown = new Button.ButtonStyle();
        styleDown.up = new TextureRegionDrawable(atlas.findRegion("slider_minus_up"));
        styleDown.down = new TextureRegionDrawable(atlas.findRegion("slider_minus_down"));
        styleDown.disabled = new TextureRegionDrawable(atlas.findRegion("slider_minus_disabled"));
        this.buttonUp = SRButton.newInstance(styleUp);
        addActor(this.buttonUp);
        this.imageUpDisabled = new Image();
        this.imageUpDisabled.setVisible(false);
        this.imageUpDisabled.setRegion(atlas.findRegion("slider_disabled_plus"));
        addActor(this.imageUpDisabled);
        this.buttonDown = SRButton.newInstance(styleDown);
        addActor(this.buttonDown);
        this.imageDownDisabled = new Image();
        this.imageDownDisabled.setVisible(false);
        this.imageDownDisabled.setRegion(atlas.findRegion("slider_disabled_minus"));
        addActor(this.imageDownDisabled);
        AdaptiveLabel.AdaptiveLabelStyle styleMinMax = new AdaptiveLabel.AdaptiveLabelStyle();
        styleMinMax.font = font;
        styleMinMax.fontColor = new Color(-561246977);
        styleMinMax.fontSize = 24.0f;
        this.labelMin = AdaptiveLabel.newInstance(styleMinMax);
        this.labelMin.setAlignment(1);
        addActor(this.labelMin);
        this.labelMax = AdaptiveLabel.newInstance(styleMinMax);
        this.labelMax.setAlignment(1);
        addActor(this.labelMax);
        this.foreground = new Image(atlas.findRegion("slider_fg"));
        this.foreground.setScaling(Scaling.stretch);
        addActor(this.foreground);
        this.drawableSlider = new TextureRegionDrawable(atlas.findRegion("slider_cursor"));
        this.drawableSliderDisabled = new TextureRegionDrawable(atlas.findRegion("slider_disabled_cursor"));
        this.slider = new Image();
        this.slider.setScaling(Scaling.fit);
        this.slider.setDrawable(this.drawableSlider);
        addActor(this.slider);
        this.sliderRect = new Rectangle();
        setInterval(-100.0f, 100.0f);
        setValue(0.0f);
        this.isDisabled = false;
        addListeners();
    }

    private void addListeners() {
        addListener(new ClickListener() { // from class: mobi.sr.game.ui.SliderBar.1
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
            public void clicked(InputEvent event, float x, float y) {
                if (SliderBar.this.isDisabled && SliderBar.this.listener != null) {
                    SliderBar.this.listener.disableClicked(SliderBar.this);
                }
            }
        });
        this.slider.addListener(new OneTouchListener() { // from class: mobi.sr.game.ui.SliderBar.2
            private float offsetY = 0.0f;
            private final Vector2 vec = new Vector2();

            @Override // mobi.sr.game.ui.utils.OneTouchListener
            public boolean touchDown(InputEvent event, float x, float y, int button) {
                if (SliderBar.this.isDisabled) {
                    return false;
                }
                this.offsetY = y;
                return true;
            }

            @Override // mobi.sr.game.ui.utils.OneTouchListener
            public void touchDragged(InputEvent event, float x, float y) {
                float newValue;
                this.vec.x = x;
                this.vec.y = y;
                SliderBar.this.slider.localToParentCoordinates(this.vec);
                this.vec.y -= this.offsetY;
                float newY = MathUtils.clamp(this.vec.y, SliderBar.this.sliderRect.y, (SliderBar.this.sliderRect.y + SliderBar.this.sliderRect.height) - SliderBar.this.slider.getHeight());
                float newValue2 = ((SliderBar.this.max - SliderBar.this.min) * ((newY - SliderBar.this.sliderRect.y) / (SliderBar.this.sliderRect.height - SliderBar.this.slider.getHeight()))) + SliderBar.this.min;
                if (newValue2 < SliderBar.this.min) {
                    newValue = SliderBar.this.min;
                } else {
                    newValue = newValue2 > SliderBar.this.max ? SliderBar.this.max : Math.round(10.0f * newValue2) * 0.1f;
                }
                float newValue3 = MathUtils.clamp(newValue, SliderBar.this.min, SliderBar.this.max);
                if (newValue3 != SliderBar.this.value) {
                    SliderBar.this.setValue(newValue3);
                }
            }

            @Override // mobi.sr.game.ui.utils.OneTouchListener
            public void touchUp(InputEvent event, float x, float y, int button) {
            }
        });
        this.buttonUp.addListener(new ChangeValueListener(this.buttonUp) { // from class: mobi.sr.game.ui.SliderBar.3
            @Override // mobi.sr.game.ui.utils.ChangeValueListener
            public void changeValue(float dv) {
                float newValue = SliderBar.this.value + 0.1f;
                if (newValue > SliderBar.this.max) {
                    newValue = SliderBar.this.max;
                }
                if (newValue != SliderBar.this.value) {
                    SliderBar.this.setValue(newValue);
                }
            }
        });
        this.buttonDown.addListener(new ChangeValueListener(this.buttonDown) { // from class: mobi.sr.game.ui.SliderBar.4
            @Override // mobi.sr.game.ui.utils.ChangeValueListener
            public void changeValue(float dv) {
                float newValue = SliderBar.this.value - 0.1f;
                if (newValue < SliderBar.this.min) {
                    newValue = SliderBar.this.min;
                }
                if (newValue != SliderBar.this.value) {
                    SliderBar.this.setValue(newValue);
                }
            }
        });
    }

    public static SliderBar newInstance(TextureAtlas atlas, DistanceFieldFont font, String title) {
        SliderBar instance = new SliderBar(atlas, font, title);
        instance.setSize(instance.getPrefWidth(), instance.getPrefHeight());
        return instance;
    }

    public void init(float value, float min, float max) {
        float value2 = MathUtils.clamp(value, min, max);
        if (min >= max) {
            throw new IllegalArgumentException(String.format("min >= max! (%f >= %f)", Float.valueOf(min), Float.valueOf(max)));
        }
        if (value2 < min) {
            throw new IllegalArgumentException(String.format("value < min (%f < %f)", Float.valueOf(value2), Float.valueOf(min)));
        }
        if (value2 > max) {
            throw new IllegalArgumentException(String.format("value > max (%f > %f)", Float.valueOf(value2), Float.valueOf(max)));
        }
        setMin(min);
        setMax(max);
        setValue(value2);
        updateSliderPosition();
    }

    public float getMin() {
        return this.min;
    }

    private void setMin(float min) {
        this.min = min;
        this.labelMin.setFormatText("%s\n%.1f", SRGame.getInstance().getString("L_SLIDER_BAR_MIN", new Object[0]), Float.valueOf(min));
    }

    public float getMax() {
        return this.max;
    }

    private void setMax(float max) {
        this.max = max;
        this.labelMax.setFormatText("%s\n%.1f", SRGame.getInstance().getString("L_SLIDER_BAR_MAX", new Object[0]), Float.valueOf(max));
    }

    public void setInterval(float min, float max) {
        if (min >= max) {
            throw new IllegalArgumentException("min >= max!");
        }
        setMin(min);
        setMax(max);
        setValue(MathUtils.clamp(this.value, min, max));
    }

    public float getValue() {
        return this.value;
    }

    public void setValue(float value) {
        float fixValue = MathUtils.clamp(value, this.min, this.max);
        this.value = fixValue;
        this.labelValue.setValue(fixValue);
        this.buttonUp.setDisabled(this.value == this.max);
        this.buttonDown.setDisabled(this.value == this.min);
        updateSliderPosition();
        if (this.listener != null) {
            this.listener.changeValue(this, fixValue);
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        float width = getWidth();
        float height = getHeight();
        this.labelValue.setBounds(0.374f * width, 0.889f * height, 0.559f * width, 0.111f * height);
        this.shadow.setBounds(0.0f * width, 0.004f * height, 0.918f * width, 0.216f * height);
        this.backgroud.setBounds(0.392f * width, 0.087f * height, 0.518f * width, 0.695f * height);
        this.buttonUp.setBounds(0.347f * width, 0.688f * height, width * 0.616f, height * 0.177f);
        this.buttonDown.setBounds(0.351f * width, 0.002f * height, width * 0.616f, height * 0.177f);
        this.imageUpDisabled.setBounds(this.buttonUp.getX(), this.buttonUp.getY(), this.buttonUp.getWidth(), this.buttonUp.getHeight());
        this.imageDownDisabled.setBounds(this.buttonDown.getX(), this.buttonDown.getY(), this.buttonDown.getWidth(), this.buttonDown.getHeight());
        this.labelMax.setBounds(width * 0.441f, 0.698f * height, width * 0.437f, height * 0.071f);
        this.labelMin.setBounds(width * 0.441f, 0.099f * height, width * 0.437f, height * 0.071f);
        this.foreground.setBounds(width * 0.616f, 0.116f * height, 0.184f * width, 0.637f * height);
        float sliderHight = height * 0.059f;
        float sliderOffset = ((2.0f * sliderHight) - sliderHight) * 0.5f;
        this.slider.setSize(0.686f * width, sliderHight * 2.0f);
        this.sliderRect.set(0.314f * width, (0.16f * height) - sliderOffset, 0.686f * width, (0.542f * height) + (2.0f * sliderOffset));
        updateSliderPosition();
    }

    private void updateSliderPosition() {
        float t = this.isDisabled ? 0.5f : (this.value - this.min) / (this.max - this.min);
        this.slider.setX(this.sliderRect.x);
        this.slider.setY(this.sliderRect.y + ((this.sliderRect.height - this.slider.getHeight()) * t));
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return 245.0f;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return 802.0f;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.utils.Disableable
    public void setDisabled(boolean isDisabled) {
        this.isDisabled = isDisabled;
        this.labelValue.setDisabled(isDisabled);
        this.buttonUp.setVisible(!isDisabled);
        this.imageUpDisabled.setVisible(isDisabled);
        this.buttonDown.setVisible(!isDisabled);
        this.imageDownDisabled.setVisible(isDisabled);
        this.labelMax.setVisible(!isDisabled);
        this.labelMin.setVisible(isDisabled ? false : true);
        if (isDisabled) {
            this.backgroud.setDrawable(this.drawableBgDisabled);
            this.slider.setDrawable(this.drawableSliderDisabled);
        } else {
            this.backgroud.setDrawable(this.drawableBg);
            this.slider.setDrawable(this.drawableSlider);
        }
        updateSliderPosition();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.utils.Disableable
    public boolean isDisabled() {
        return this.isDisabled;
    }

    public void setListener(SliderBarListener listener) {
        this.listener = listener;
    }

    public static class LabelValue extends WidgetGroup implements Disableable {
        private Drawable drawableBg;
        private Drawable drawableBgDisabled;
        private boolean isDisabled;
        private AdaptiveLabel labelTitle;
        private AdaptiveLabel labelValue;
        private Image background = new Image();

        public LabelValue(TextureAtlas atlas, DistanceFieldFont font, String title) {
            this.drawableBg = new TextureRegionDrawable(atlas.findRegion("slider_title"));
            this.drawableBgDisabled = new TextureRegionDrawable(atlas.findRegion("slider_disabled_title"));
            this.background.setScaling(Scaling.stretch);
            this.background.setDrawable(this.drawableBg);
            this.background.setFillParent(true);
            addActor(this.background);
            AdaptiveLabel.AdaptiveLabelStyle styleTitle = new AdaptiveLabel.AdaptiveLabelStyle();
            styleTitle.font = font;
            styleTitle.fontColor = Color.BLACK;
            styleTitle.fontSize = 24.0f;
            this.labelTitle = AdaptiveLabel.newInstance(title, styleTitle);
            this.labelTitle.setAlignment(1);
            addActor(this.labelTitle);
            AdaptiveLabel.AdaptiveLabelStyle styleValue = new AdaptiveLabel.AdaptiveLabelStyle();
            styleValue.font = font;
            styleValue.fontColor = new Color(-23396097);
            styleValue.fontSize = 24.0f;
            this.labelValue = AdaptiveLabel.newInstance(AppEventsConstants.EVENT_PARAM_VALUE_NO, styleValue);
            this.labelValue.setAlignment(1);
            addActor(this.labelValue);
        }

        public static LabelValue newInstance(TextureAtlas atlas, DistanceFieldFont font, String title) {
            LabelValue instance = new LabelValue(atlas, font, title);
            return instance;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public void layout() {
            super.layout();
            float width = getWidth();
            float height = getHeight();
            this.labelTitle.setBounds(0.088f * width, 0.483f * height, 0.818f * width, 0.393f * height);
            this.labelValue.setBounds(0.124f * width, 0.146f * height, 0.759f * width, 0.292f * height);
        }

        public void setValue(float value) {
            this.labelValue.setFormatText("%.1f", Float.valueOf(value));
        }

        @Override // com.badlogic.gdx.scenes.scene2d.utils.Disableable
        public void setDisabled(boolean isDisabled) {
            this.isDisabled = isDisabled;
            this.background.setDrawable(isDisabled ? this.drawableBgDisabled : this.drawableBg);
            this.labelValue.setVisible(!isDisabled);
        }

        @Override // com.badlogic.gdx.scenes.scene2d.utils.Disableable
        public boolean isDisabled() {
            return this.isDisabled;
        }
    }
}
