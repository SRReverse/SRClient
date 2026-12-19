package mobi.sr.game.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.ui.utils.ChangeValueListener;
import mobi.sr.logic.car.CarSettings;
import mobi.sr.logic.car.upgrades.slots.PneumoSlot;

/* JADX INFO: loaded from: classes3.dex */
public class PneumoTune extends Table {
    private SRTextButton buttonDown;
    private SRTextButton buttonUp;
    private AdaptiveLabel labelMax;
    private AdaptiveLabel labelMin;
    private AdaptiveLabel labelTitle;
    private AdaptiveLabel labelValue;
    private PneumoTuneListener listener;
    private float max;
    private float min;
    private float value;

    public interface PneumoTuneListener {
        void changeValue(PneumoTune pneumoTune, float f);
    }

    private PneumoTune(TextureAtlas atlas, DistanceFieldFont font) {
        setBackground(new TextureRegionDrawable(atlas.findRegion("pneumo_bg")));
        AdaptiveLabel.AdaptiveLabelStyle styleTitle = new AdaptiveLabel.AdaptiveLabelStyle();
        styleTitle.font = font;
        styleTitle.fontColor = new Color(-139653377);
        styleTitle.fontSize = 24.0f;
        this.labelTitle = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_PNEUMO_TUNE_TITLE", new Object[0]), styleTitle);
        this.labelTitle.setAlignment(1);
        AdaptiveLabel.AdaptiveLabelStyle styleMinMax = new AdaptiveLabel.AdaptiveLabelStyle();
        styleMinMax.font = font;
        styleMinMax.fontColor = new Color(-139653377);
        styleMinMax.fontSize = 24.0f;
        this.labelMin = AdaptiveLabel.newInstance(styleMinMax);
        this.labelMin.setAlignment(1);
        this.labelMax = AdaptiveLabel.newInstance(styleMinMax);
        this.labelMax.setAlignment(1);
        AdaptiveLabel.AdaptiveLabelStyle styleValue = new AdaptiveLabel.AdaptiveLabelStyle();
        styleValue.font = font;
        styleValue.fontColor = new Color(-139653377);
        styleValue.fontSize = 48.0f;
        this.labelValue = AdaptiveLabel.newInstance(styleValue);
        this.labelValue.setAlignment(1);
        SRTextButton.TextButtonStyle styleUp = new SRTextButton.TextButtonStyle();
        styleUp.font = font;
        styleUp.fontSize = 18.0f;
        styleUp.fontColor = Color.WHITE;
        styleUp.up = new TextureRegionDrawable(atlas.findRegion("pneumo_button_up_up"));
        styleUp.down = new TextureRegionDrawable(atlas.findRegion("pneumo_button_up_down"));
        styleUp.disabled = new TextureRegionDrawable(atlas.findRegion("pneumo_button_up_disabled"));
        this.buttonUp = SRTextButton.newInstance(styleUp, SRGame.getInstance().getString("L_PNEUMO_TUNE_UP", new Object[0]));
        this.buttonUp.getLabelCell().padTop(16.0f);
        SRTextButton.TextButtonStyle styleDown = new SRTextButton.TextButtonStyle();
        styleDown.font = font;
        styleDown.fontSize = 18.0f;
        styleDown.fontColor = Color.WHITE;
        styleDown.up = new TextureRegionDrawable(atlas.findRegion("pneumo_button_down_up"));
        styleDown.down = new TextureRegionDrawable(atlas.findRegion("pneumo_button_down_down"));
        styleDown.disabled = new TextureRegionDrawable(atlas.findRegion("pneumo_button_down_disabled"));
        this.buttonDown = SRTextButton.newInstance(styleDown, SRGame.getInstance().getString("L_PNEUMO_TUNE_DOWN", new Object[0]));
        this.buttonDown.getLabelCell().padBottom(20.0f);
        Table t = new Table();
        t.add(this.labelTitle).size(275.0f, 80.0f).colspan(3).row();
        t.add(this.labelMin).padLeft(8.0f).expandY().uniformX().fill();
        t.add(this.labelValue).expand().fill();
        t.add(this.labelMax).padRight(8.0f).expandY().uniformX().fill();
        add(t).padLeft(4.0f).size(274.0f, 188.0f);
        Table t2 = new Table();
        t2.add(this.buttonUp).padBottom(3.0f).row();
        t2.add(this.buttonDown).padBottom(3.0f);
        add(t2).padLeft(8.0f).expandY();
        setMin(-9999.0f);
        setMax(9999.0f);
        setValue(1000.0f);
        addListeners();
    }

    public static PneumoTune newInstance(TextureAtlas atlas, DistanceFieldFont font) {
        PneumoTune instance = new PneumoTune(atlas, font);
        instance.setSize(instance.getPrefWidth(), instance.getPrefHeight());
        return instance;
    }

    private void addListeners() {
        this.buttonUp.addListener(new ChangeValueListener(this.buttonUp) { // from class: mobi.sr.game.ui.PneumoTune.1
            @Override // mobi.sr.game.ui.utils.ChangeValueListener
            public void changeValue(float dv) {
                float newValue = PneumoTune.this.value + dv;
                if (newValue > PneumoTune.this.max) {
                    newValue = PneumoTune.this.max;
                }
                if (newValue != PneumoTune.this.value) {
                    PneumoTune.this.setValue(newValue);
                }
            }
        });
        this.buttonDown.addListener(new ChangeValueListener(this.buttonDown) { // from class: mobi.sr.game.ui.PneumoTune.2
            @Override // mobi.sr.game.ui.utils.ChangeValueListener
            public void changeValue(float dv) {
                float newValue = PneumoTune.this.value - dv;
                if (newValue < PneumoTune.this.min) {
                    newValue = PneumoTune.this.min;
                }
                if (newValue != PneumoTune.this.value) {
                    PneumoTune.this.setValue(newValue);
                }
            }
        });
    }

    public float getMin() {
        return this.min;
    }

    private void setMin(float min) {
        this.min = min;
        this.labelMin.setFormatText("%s\n%.0f", SRGame.getInstance().getString("L_PNEUMO_TUNE_MIN", new Object[0]), Float.valueOf(min));
    }

    public float getMax() {
        return this.max;
    }

    private void setMax(float max) {
        this.max = max;
        this.labelMax.setFormatText("%s\n%.0f", SRGame.getInstance().getString("L_PNEUMO_TUNE_MAX", new Object[0]), Float.valueOf(max));
    }

    private void setCurrent(float value) {
        this.value = value;
        this.labelValue.setFormatText("%.0f", Float.valueOf(value));
        updateButtons();
    }

    public float getValue() {
        return this.value;
    }

    public void setValue(float value) {
        float oldValue = this.value;
        float fixValue = MathUtils.clamp(value, this.min, this.max);
        setCurrent(value);
        if (oldValue != fixValue && this.listener != null) {
            this.listener.changeValue(this, fixValue);
        }
    }

    private void updateButtons() {
        this.buttonUp.setDisabled(this.value == this.max);
        this.buttonDown.setDisabled(this.value == this.min);
    }

    public void init(PneumoSlot slot, CarSettings.Setting setting) {
        float min = slot.getUpgrade().getBaseUpgrade().getMin();
        float max = slot.getUpgrade().getBaseUpgrade().getMax();
        float value = setting.getClirence();
        setMin(min);
        setMax(max);
        setCurrent(value);
    }

    public void setListener(PneumoTuneListener listener) {
        this.listener = listener;
    }
}
