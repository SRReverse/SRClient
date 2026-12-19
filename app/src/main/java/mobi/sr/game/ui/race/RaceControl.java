package mobi.sr.game.ui.race;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.game.res.SRAtlasNames;
import mobi.sr.game.ui.IDaypartStyle;
import mobi.sr.game.ui.Tachometer;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Button;
import mobi.sr.game.ui.base.Container;

/* JADX INFO: loaded from: classes.dex */
@Deprecated
public class RaceControl extends Container implements IDaypartStyle {
    private Button handBrake;
    private RaceControlListener listener;
    private Button pedalBrake;
    private Button pedalClutch;
    private Button pedalGas;
    private RaceProgress progress;
    private Button shiftDown;
    private Button shiftUp;
    private StopwatchWidget stopwatch;
    private Tachometer tachometer;

    /* JADX INFO: loaded from: classes3.dex */
    public interface RaceControlListener {
        void brakeDown();

        void brakeUp();

        void clutchDown();

        void clutchUp();

        void gasDown();

        void gasUp();

        void handBrakeDown();

        void handBrakeUp();

        void shiftDown();

        void shiftUp();
    }

    @Deprecated
    public RaceControl() {
        TextureAtlas atlas = (TextureAtlas) SRGame.getInstance().getResource().get(SRAtlasNames.RACE);
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        this.progress = RaceProgress.newInstance();
        addActor(this.progress);
        Button.ButtonStyle stylePedalGas = new Button.ButtonStyle();
        stylePedalGas.up = new TextureRegionDrawable(atlas.findRegion("pedal_gas_up"));
        stylePedalGas.down = new TextureRegionDrawable(atlas.findRegion("pedal_gas_down"));
        this.pedalGas = Button.newInstance(stylePedalGas);
        addActor(this.pedalGas);
        Button.ButtonStyle stylePedalBrake = new Button.ButtonStyle();
        stylePedalBrake.up = new TextureRegionDrawable(atlas.findRegion("pedal_brake_up"));
        stylePedalBrake.down = new TextureRegionDrawable(atlas.findRegion("pedal_brake_down"));
        this.pedalBrake = Button.newInstance(stylePedalBrake);
        addActor(this.pedalBrake);
        this.shiftUp = Button.newInstance(stylePedalGas);
        this.shiftDown = Button.newInstance(stylePedalGas);
        this.pedalClutch = Button.newInstance(stylePedalBrake);
        this.handBrake = Button.newInstance(stylePedalGas);
        this.tachometer = Tachometer.newInstance(atlas);
        addActor(this.tachometer);
        AdaptiveLabel.AdaptiveLabelStyle styleTime = new AdaptiveLabel.AdaptiveLabelStyle();
        styleTime.font = fontTahoma;
        styleTime.fontColor = Color.WHITE;
        styleTime.fontSize = 64.0f;
        this.stopwatch = StopwatchWidget.newInstance();
        addActor(this.stopwatch);
        setTouchable(Touchable.childrenOnly);
        addListeners();
    }

    private void addListeners() {
        this.pedalGas.addListener(new InputListener() { // from class: mobi.sr.game.ui.race.RaceControl.1
            private int pointer = -1;

            @Override // com.badlogic.gdx.scenes.scene2d.InputListener
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                if (this.pointer == -1) {
                    this.pointer = pointer;
                    if (RaceControl.this.listener != null) {
                        RaceControl.this.listener.gasDown();
                        return true;
                    }
                    return true;
                }
                return true;
            }

            @Override // com.badlogic.gdx.scenes.scene2d.InputListener
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                if (this.pointer == pointer) {
                    this.pointer = -1;
                    if (RaceControl.this.listener != null) {
                        RaceControl.this.listener.gasUp();
                    }
                }
            }
        });
        this.pedalBrake.addListener(new InputListener() { // from class: mobi.sr.game.ui.race.RaceControl.2
            private int pointer = -1;

            @Override // com.badlogic.gdx.scenes.scene2d.InputListener
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                if (this.pointer == -1) {
                    this.pointer = pointer;
                    if (RaceControl.this.listener != null) {
                        RaceControl.this.listener.brakeDown();
                        return true;
                    }
                    return true;
                }
                return true;
            }

            @Override // com.badlogic.gdx.scenes.scene2d.InputListener
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                if (this.pointer == pointer) {
                    this.pointer = -1;
                    if (RaceControl.this.listener != null) {
                        RaceControl.this.listener.brakeUp();
                    }
                }
            }
        });
        this.shiftUp.addListener(new InputListener() { // from class: mobi.sr.game.ui.race.RaceControl.3
            private int pointer = -1;

            @Override // com.badlogic.gdx.scenes.scene2d.InputListener
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                if (this.pointer == -1) {
                    this.pointer = pointer;
                    if (RaceControl.this.listener != null) {
                        RaceControl.this.listener.shiftUp();
                        return true;
                    }
                    return true;
                }
                return true;
            }

            @Override // com.badlogic.gdx.scenes.scene2d.InputListener
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                if (this.pointer == pointer) {
                    this.pointer = -1;
                }
            }
        });
        this.shiftDown.addListener(new InputListener() { // from class: mobi.sr.game.ui.race.RaceControl.4
            private int pointer = -1;

            @Override // com.badlogic.gdx.scenes.scene2d.InputListener
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                if (this.pointer == -1) {
                    this.pointer = pointer;
                    if (RaceControl.this.listener != null) {
                        RaceControl.this.listener.shiftDown();
                        return true;
                    }
                    return true;
                }
                return true;
            }

            @Override // com.badlogic.gdx.scenes.scene2d.InputListener
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                if (this.pointer == pointer) {
                    this.pointer = -1;
                }
            }
        });
        this.pedalClutch.addListener(new InputListener() { // from class: mobi.sr.game.ui.race.RaceControl.5
            private int pointer = -1;

            @Override // com.badlogic.gdx.scenes.scene2d.InputListener
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                if (this.pointer == -1) {
                    this.pointer = pointer;
                    if (RaceControl.this.listener != null) {
                        RaceControl.this.listener.clutchDown();
                        return true;
                    }
                    return true;
                }
                return true;
            }

            @Override // com.badlogic.gdx.scenes.scene2d.InputListener
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                if (this.pointer == pointer) {
                    this.pointer = -1;
                    if (RaceControl.this.listener != null) {
                        RaceControl.this.listener.clutchUp();
                    }
                }
            }
        });
        this.handBrake.addListener(new InputListener() { // from class: mobi.sr.game.ui.race.RaceControl.6
            private int pointer = -1;

            @Override // com.badlogic.gdx.scenes.scene2d.InputListener
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                if (this.pointer == -1) {
                    this.pointer = pointer;
                    if (RaceControl.this.listener != null) {
                        RaceControl.this.listener.handBrakeDown();
                        return true;
                    }
                    return true;
                }
                return true;
            }

            @Override // com.badlogic.gdx.scenes.scene2d.InputListener
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                if (this.pointer == pointer) {
                    this.pointer = -1;
                    if (RaceControl.this.listener != null) {
                        RaceControl.this.listener.handBrakeUp();
                    }
                }
            }
        });
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        float width = getWidth();
        float height = getHeight();
        this.progress.setSize(width, this.progress.getPrefHeight());
        this.progress.setPosition(0.0f, (height - this.progress.getHeight()) - 5.0f);
        this.pedalClutch.setSize(250.0f, 300.0f);
        this.pedalClutch.setPosition(4.0f, 6.0f);
        this.pedalBrake.setSize(250.0f, 300.0f);
        this.pedalBrake.setPosition(4.0f, 6.0f);
        this.pedalGas.setSize(300.0f, 350.0f);
        this.pedalGas.setPosition((width - this.pedalGas.getWidth()) - 4.0f, 6.0f);
        this.tachometer.setPosition((width - this.tachometer.getWidth()) * 0.5f, 0.0f);
        this.shiftUp.setSize(200.0f, 150.0f);
        this.shiftUp.setPosition(this.pedalGas.getX() - this.pedalGas.getWidth(), this.pedalGas.getY() + this.shiftUp.getHeight());
        this.shiftDown.setSize(200.0f, 150.0f);
        this.shiftDown.setPosition(this.pedalGas.getX() - this.pedalGas.getWidth(), this.pedalGas.getY());
        this.handBrake.setSize(200.0f, 150.0f);
        this.handBrake.setPosition(4.0f, this.pedalClutch.getHeight() + 4.0f);
        this.stopwatch.setPosition((width - this.stopwatch.getWidth()) - 32.0f, (this.progress.getY() - this.stopwatch.getHeight()) - 16.0f);
    }

    public boolean isVisibleProgress1() {
        return this.progress.isVisibleProgress1();
    }

    public void setVisibleProgress1(boolean visible) {
        this.progress.setVisibleProgress1(visible);
    }

    public boolean isVisibleProgress2() {
        return this.progress.isVisibleProgress2();
    }

    public void setVisibleProgress2(boolean visible) {
        this.progress.setVisibleProgress2(visible);
    }

    public boolean isVisibleTime() {
        return this.stopwatch.isVisible();
    }

    public void setVisibleTime(boolean visible) {
        this.stopwatch.setVisible(visible);
    }

    public float getProgress1() {
        return this.progress.getProgress1();
    }

    public void setProgress1(float progress1) {
        this.progress.setProgress1(progress1);
    }

    public float getProgress2() {
        return this.progress.getProgress2();
    }

    public void setProgress2(float progress2) {
        this.progress.setProgress2(progress2);
    }

    public int getRpm() {
        return this.tachometer.getRpm();
    }

    public void setRpm(int rpm) {
        this.tachometer.setRpm(rpm);
    }

    public float getSpeed() {
        return this.tachometer.getSpeed();
    }

    public void setSpeed(float speed) {
        this.tachometer.setSpeed(speed);
    }

    public void setTime(float time) {
        this.stopwatch.setTime(time);
    }

    @Override // mobi.sr.game.ui.IDaypartStyle
    public void setDayStyle() {
        this.progress.setDayStyle();
        this.tachometer.setDayStyle();
        this.stopwatch.setDayStyle();
    }

    @Override // mobi.sr.game.ui.IDaypartStyle
    public void setNightStyle() {
        this.progress.setNightStyle();
        this.tachometer.setNightStyle();
        this.stopwatch.setNightStyle();
    }

    public void setListener(RaceControlListener listener) {
        this.listener = listener;
    }
}
