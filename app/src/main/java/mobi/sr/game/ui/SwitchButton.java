package mobi.sr.game.ui;

import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.Disableable;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Pools;
import com.badlogic.gdx.utils.Scaling;
import mobi.sr.game.SRGame;
import mobi.sr.game.res.SRSounds;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;

/* JADX INFO: loaded from: classes3.dex */
public class SwitchButton extends Container implements Disableable {
    private ClickListener clickListener;
    private boolean isDisabled;
    private boolean programmaticChangeEvent;
    private Sound soundClick;
    private SwitchButtonState state;
    private SwitchButtonStyle style;
    private Image background = new Image();

    public enum SwitchButtonState {
        ON,
        OFF
    }

    protected SwitchButton(SwitchButtonStyle style) {
        this.background.setFillParent(true);
        this.background.setScaling(Scaling.stretch);
        this.background.setMinPref(true);
        addActor(this.background);
        this.style = style;
        this.state = SwitchButtonState.OFF;
        this.isDisabled = false;
        this.programmaticChangeEvent = false;
        this.soundClick = SRGame.getInstance().getSound(SRSounds.BUTTON_CLICK);
        addListeners();
        updateDrawable();
    }

    private void addListeners() {
        ClickListener clickListener = new ClickListener() { // from class: mobi.sr.game.ui.SwitchButton.1
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
            public void clicked(InputEvent event, float x, float y) {
                super.clicked(event, x, y);
                if (!SwitchButton.this.isDisabled) {
                    if (SwitchButton.this.state == SwitchButtonState.ON) {
                        if (SwitchButton.this.soundClick != null) {
                            SwitchButton.this.soundClick.play();
                        }
                        SwitchButton.this.setState(SwitchButtonState.OFF, true);
                    } else if (SwitchButton.this.state == SwitchButtonState.OFF) {
                        if (SwitchButton.this.soundClick != null) {
                            SwitchButton.this.soundClick.play();
                        }
                        SwitchButton.this.setState(SwitchButtonState.ON, true);
                    }
                }
            }
        };
        this.clickListener = clickListener;
        addListener(clickListener);
    }

    public static SwitchButton newInstance() {
        TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
        SwitchButtonStyle style = new SwitchButtonStyle();
        style.onUp = new TextureRegionDrawable(atlasCommon.findRegion("switch_button_on_up"));
        style.onDown = new TextureRegionDrawable(atlasCommon.findRegion("switch_button_on_down"));
        style.onDisabled = new TextureRegionDrawable(atlasCommon.findRegion("switch_button_on_disabled"));
        style.offUp = new TextureRegionDrawable(atlasCommon.findRegion("switch_button_off_up"));
        style.offDown = new TextureRegionDrawable(atlasCommon.findRegion("switch_button_off_down"));
        style.offDisabled = new TextureRegionDrawable(atlasCommon.findRegion("switch_button_off_disabled"));
        SwitchButton instance = new SwitchButton(style);
        return instance;
    }

    private void updateDrawable() {
        SwitchButtonStyle style = this.style;
        SwitchButtonState state = this.state;
        if (style != null) {
            if (state == SwitchButtonState.ON) {
                if (this.isDisabled && style.onDisabled != null) {
                    this.background.setDrawable(style.onDisabled);
                    return;
                } else if (!this.isDisabled && this.clickListener.isVisualPressed() && style.onDown != null) {
                    this.background.setDrawable(style.onDown);
                    return;
                } else {
                    this.background.setDrawable(style.onUp);
                    return;
                }
            }
            if (state == SwitchButtonState.OFF) {
                if (this.isDisabled && style.offDisabled != null) {
                    this.background.setDrawable(style.offDisabled);
                    return;
                } else if (!this.isDisabled && this.clickListener.isVisualPressed() && style.offDown != null) {
                    this.background.setDrawable(style.offDown);
                    return;
                } else {
                    this.background.setDrawable(style.offUp);
                    return;
                }
            }
            this.background.setEmpty();
            return;
        }
        this.background.setEmpty();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void draw(Batch batch, float parentAlpha) {
        validate();
        updateDrawable();
        super.draw(batch, parentAlpha);
    }

    public SwitchButtonStyle getStyle() {
        return this.style;
    }

    public void setStyle(SwitchButtonStyle style) {
        this.style = style;
    }

    public boolean isSwitched() {
        return this.state == SwitchButtonState.ON;
    }

    public void setSwitched(boolean switched) {
        setState(switched ? SwitchButtonState.ON : SwitchButtonState.OFF);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return this.background.getPrefWidth();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return this.background.getPrefHeight();
    }

    public SwitchButtonState getState() {
        return this.state;
    }

    public void setState(SwitchButtonState state) {
        setState(state, this.programmaticChangeEvent);
    }

    public void setState(SwitchButtonState state, boolean fireEvent) {
        if (state == null) {
            throw new IllegalArgumentException("state cannot be null");
        }
        if (this.state != state) {
            SwitchButtonState lastState = this.state;
            this.state = state;
            if (fireEvent) {
                ChangeListener.ChangeEvent changeEvent = (ChangeListener.ChangeEvent) Pools.obtain(ChangeListener.ChangeEvent.class);
                try {
                    boolean isCancelled = fire(changeEvent);
                    if (isCancelled) {
                        this.state = lastState;
                    }
                } finally {
                    Pools.free(changeEvent);
                }
            }
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.utils.Disableable
    public boolean isDisabled() {
        return this.isDisabled;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.utils.Disableable
    public void setDisabled(boolean isDisabled) {
        this.isDisabled = isDisabled;
    }

    public static class SwitchButtonStyle {
        public Drawable onUp = null;
        public Drawable onDown = null;
        public Drawable onDisabled = null;
        public Drawable offUp = null;
        public Drawable offDown = null;
        public Drawable offDisabled = null;
    }
}
