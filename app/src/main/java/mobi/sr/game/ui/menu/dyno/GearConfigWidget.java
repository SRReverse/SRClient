package mobi.sr.game.ui.menu.dyno;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.game.res.SRAtlasNames;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Button;
import mobi.sr.game.utils.SRUtils;
import mobi.sr.game.utils.observer.IObserver;

/* JADX INFO: loaded from: classes3.dex */
class GearConfigWidget extends Table {
    private static final float CONFIG_STEP = 0.001f;
    private float current;
    private AdaptiveLabel gearName;
    private int gearNumber;
    private AdaptiveLabel gearValue;
    private boolean isCanConfig;
    private Listener listener;
    private float max;
    private float min;
    private Button minusButton;
    private Button plusButton;
    private GearConfigKnob scale;

    interface Listener {
        void onGearChanged(int i, float f);
    }

    GearConfigWidget(String name, int gearNumber, boolean isConfig, float currentValue, float configMin, float configMax, GearConfigStyle style) {
        this.gearNumber = 0;
        this.gearNumber = gearNumber;
        this.isCanConfig = isConfig;
        this.current = currentValue;
        this.min = configMin;
        this.max = configMax;
        TextureAtlas atlas = SRGame.getInstance().getAtlas(SRAtlasNames.DYNO);
        Button.ButtonStyle minusStyle = new Button.ButtonStyle();
        minusStyle.up = new TextureRegionDrawable(atlas.findRegion("button_minus"));
        minusStyle.down = new TextureRegionDrawable(atlas.findRegion("button_minus_down"));
        minusStyle.disabled = new TextureRegionDrawable(atlas.findRegion("button_minus_disabled"));
        Button.ButtonStyle plusStyle = new Button.ButtonStyle();
        plusStyle.up = new TextureRegionDrawable(atlas.findRegion("button_plus"));
        plusStyle.down = new TextureRegionDrawable(atlas.findRegion("button_plus_down"));
        plusStyle.disabled = new TextureRegionDrawable(atlas.findRegion("button_plus_disabled"));
        this.minusButton = Button.newInstance(minusStyle);
        this.minusButton.setDisabled(!isConfig);
        this.plusButton = Button.newInstance(plusStyle);
        this.plusButton.setDisabled(!isConfig);
        AdaptiveLabel.AdaptiveLabelStyle labelStyle = new AdaptiveLabel.AdaptiveLabelStyle();
        labelStyle.font = style.font;
        labelStyle.fontSize = style.fontSize;
        labelStyle.fontColor = style.color;
        this.gearName = AdaptiveLabel.newInstance(name, labelStyle);
        this.gearValue = AdaptiveLabel.newInstance(SRUtils.formatFloat3(currentValue), labelStyle);
        this.scale = new GearConfigKnob(currentValue, configMin, configMax, style);
        this.scale.setActive(isConfig);
        pad(20.0f);
        add(this.gearName).width(250.0f);
        add(this.minusButton).padLeft(15.0f);
        add(this.scale).padLeft(80.0f).padRight(80.0f);
        add(this.plusButton).padRight(15.0f);
        add(this.gearValue).growX();
        setListeners();
    }

    private void setListeners() {
        this.scale.setListener(new GearConfigKnob.Listener() { // from class: mobi.sr.game.ui.menu.dyno.GearConfigWidget.1
            @Override // mobi.sr.game.ui.menu.dyno.GearConfigKnob.Listener
            public void onCurrentChange(float newCurrent) {
                if (GearConfigWidget.this.isCanConfig) {
                    GearConfigWidget.this.updateCurrent(newCurrent);
                }
            }
        });
        this.minusButton.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.dyno.GearConfigWidget.2
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (GearConfigWidget.this.isCanConfig && event == 1) {
                    GearConfigWidget.this.current -= GearConfigWidget.CONFIG_STEP;
                    GearConfigWidget.this.updateCurrent(GearConfigWidget.this.current);
                }
            }
        });
        this.plusButton.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.dyno.GearConfigWidget.3
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (GearConfigWidget.this.isCanConfig && event == 1) {
                    GearConfigWidget.this.current += GearConfigWidget.CONFIG_STEP;
                    GearConfigWidget.this.updateCurrent(GearConfigWidget.this.current);
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateCurrent(float newCurrent) {
        setCurent(newCurrent);
        if (this.listener != null) {
            this.listener.onGearChanged(this.gearNumber, this.current);
        }
    }

    public void setCurent(float newCurrent) {
        this.current = MathUtils.clamp(newCurrent, this.min, this.max);
        this.scale.setCurrent(this.current);
        this.gearValue.setText(SRUtils.formatFloat3(this.current));
    }

    public int getGearNumber() {
        return this.gearNumber;
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public static class GearConfigStyle {
        public Color color;
        public Drawable scale;
        public Drawable scale_line;
        public float fontSize = 42.0f;
        public DistanceFieldFont font = SRGame.getInstance().getFontTahoma();

        public GearConfigStyle() {
            this.color = Color.WHITE;
            this.color = Color.valueOf("daf1ff");
            TextureAtlas atlas = SRGame.getInstance().getAtlas(SRAtlasNames.DYNO);
            this.scale = new TextureRegionDrawable(atlas.findRegion("scale_active_background"));
            this.scale_line = new TextureRegionDrawable(atlas.findRegion("scale_line"));
        }
    }
}
