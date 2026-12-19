package mobi.sr.game.ui.race.control;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import java.util.HashSet;
import java.util.Set;
import mobi.sr.game.SRGame;
import mobi.sr.game.SRKeymap;
import mobi.sr.game.car.physics.part.engine.OBD2;
import mobi.sr.game.car.physics.part.engine.TransmissionBlock;
import mobi.sr.game.res.SRAtlasNames;
import mobi.sr.game.ui.IDaypartStyle;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.BackgroundTable;
import mobi.sr.game.ui.base.Button;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.ui.menu.engine.DynoButton;
import mobi.sr.game.ui.race.GearsShiftWidget;
import mobi.sr.game.ui.race.RaceProgress;
import mobi.sr.game.ui.race.RaceStatisticWidget;
import mobi.sr.game.ui.race.StopwatchWidget;
import mobi.sr.game.utils.SRUtils;
import mobi.sr.game.utils.observer.IObserver;

/* JADX INFO: loaded from: classes3.dex */
public class RaceControl extends Container implements IDaypartStyle {
    private AutoGearButton autoGearButton;
    private SRTextButton brakeRace;
    private RaceControlConfig config;
    private ControlPanel controlPanel;
    private BackgroundTable gearModeHeader;
    private GearSelectButton gearSelectButton;
    private AdaptiveLabel gearSelectHint;
    private GearsShiftWidget gearsShiftWidget;
    private HeatingTiresWidget heatingIngicator;
    private RaceControlListener listener;
    private ManualGearButton manualGearButton;
    private OBD2 obd2;
    private ParkingBrake parkingBrake;
    private Pedal pedalBrake;
    private Pedal pedalBrakeBig;
    private Pedal pedalClutch;
    private Pedal pedalGas;
    private RaceProgress raceProgress;
    private SemiAutoGearButton semiAutoGearButton;
    private Pedal shiftDown;
    private Pedal shiftDownLeft;
    private Pedal shiftUp;
    private Pedal shiftUpLeft;
    private RaceStatisticWidget speed100Stat;
    private StopwatchWidget speed100Widget;
    private RaceStatisticWidget speed200Stat;
    private RaceStatisticWidget speedFinishStat;
    private StopwatchWidget stopwatchWidget;
    private boolean isCreated = false;
    private float parkingBrakeOffset = 100.0f;
    private Set<String> actions = new HashSet();

    public interface RaceControlListener {
        void brakeDown();

        void brakeRace();

        void brakeUp();

        void clutchDown();

        void clutchUp();

        void gasDown();

        void gasUp();

        void parkingBrakeDown();

        void parkingBrakeUp();

        void selectTransmission(TransmissionBlock.TransmissionMode transmissionMode);

        void shiftDown();

        void shiftUp();
    }

    private RaceControl(RaceControlConfig config) {
        TextureAtlas atlasRace = SRGame.getInstance().getAtlas(SRAtlasNames.RACE);
        this.parkingBrake = ParkingBrake.newInstance();
        Button.ButtonStyle stylePedal = new Button.ButtonStyle();
        stylePedal.up = new TextureRegionDrawable(atlasRace.findRegion("control_pedal_up"));
        stylePedal.down = new TextureRegionDrawable(atlasRace.findRegion("control_pedal_down"));
        stylePedal.checked = new TextureRegionDrawable(atlasRace.findRegion("control_pedal_down"));
        this.pedalClutch = Pedal.newInstance(stylePedal, SRKeymap.ACTION_CLUTCH);
        addActor(this.pedalClutch);
        this.pedalBrake = Pedal.newInstance(stylePedal, SRKeymap.ACTION_BRAKE);
        addActor(this.pedalBrake);
        Button.ButtonStyle stylePedalBrakeBig = new Button.ButtonStyle();
        stylePedalBrakeBig.up = new TextureRegionDrawable(atlasRace.findRegion("control_pedal_brake_big_up"));
        stylePedalBrakeBig.down = new TextureRegionDrawable(atlasRace.findRegion("control_pedal_brake_big_down"));
        stylePedalBrakeBig.checked = new TextureRegionDrawable(atlasRace.findRegion("control_pedal_brake_big_down"));
        this.pedalBrakeBig = Pedal.newInstance(stylePedalBrakeBig, SRKeymap.ACTION_BRAKE);
        addActor(this.pedalBrakeBig);
        Button.ButtonStyle stylePedalGas = new Button.ButtonStyle();
        stylePedalGas.up = new TextureRegionDrawable(atlasRace.findRegion("control_pedal_gas_up"));
        stylePedalGas.down = new TextureRegionDrawable(atlasRace.findRegion("control_pedal_gas_down"));
        stylePedalGas.checked = new TextureRegionDrawable(atlasRace.findRegion("control_pedal_gas_down"));
        this.pedalGas = Pedal.newInstance(stylePedalGas, SRKeymap.ACTION_ACCELERATE);
        addActor(this.pedalGas);
        Button.ButtonStyle styleShiftUp = new Button.ButtonStyle();
        styleShiftUp.up = new TextureRegionDrawable(atlasRace.findRegion("control_shift_up_up"));
        styleShiftUp.down = new TextureRegionDrawable(atlasRace.findRegion("control_shift_up_down"));
        styleShiftUp.disabled = new TextureRegionDrawable(atlasRace.findRegion("control_shift_up_disabled"));
        styleShiftUp.checked = new TextureRegionDrawable(atlasRace.findRegion("control_shift_up_down"));
        this.shiftUp = Pedal.newInstance(styleShiftUp, SRKeymap.ACTION_GEAR_SHIFT_UP);
        addActor(this.shiftUp);
        Button.ButtonStyle styleShiftDown = new Button.ButtonStyle();
        styleShiftDown.up = new TextureRegionDrawable(atlasRace.findRegion("control_shift_down_up"));
        styleShiftDown.down = new TextureRegionDrawable(atlasRace.findRegion("control_shift_down_down"));
        styleShiftDown.disabled = new TextureRegionDrawable(atlasRace.findRegion("control_shift_down_disabled"));
        styleShiftDown.checked = new TextureRegionDrawable(atlasRace.findRegion("control_shift_down_down"));
        this.shiftDown = Pedal.newInstance(styleShiftDown, SRKeymap.ACTION_GEAR_SHIFT_DWON);
        addActor(this.shiftDown);
        Button.ButtonStyle styleShiftUpLeft = new Button.ButtonStyle();
        styleShiftUpLeft.up = new TextureRegionDrawable(atlasRace.findRegion("control_shift_up_left_up"));
        styleShiftUpLeft.down = new TextureRegionDrawable(atlasRace.findRegion("control_shift_up_left_down"));
        styleShiftUpLeft.disabled = new TextureRegionDrawable(atlasRace.findRegion("control_shift_up_left_disabled"));
        styleShiftUpLeft.checked = new TextureRegionDrawable(atlasRace.findRegion("control_shift_up_left_down"));
        this.shiftUpLeft = Pedal.newInstance(styleShiftUpLeft, SRKeymap.ACTION_GEAR_SHIFT_UP);
        addActor(this.shiftUpLeft);
        Button.ButtonStyle styleShiftDownLeft = new Button.ButtonStyle();
        styleShiftDownLeft.up = new TextureRegionDrawable(atlasRace.findRegion("control_shift_down_left_up"));
        styleShiftDownLeft.down = new TextureRegionDrawable(atlasRace.findRegion("control_shift_down_left_down"));
        styleShiftDownLeft.disabled = new TextureRegionDrawable(atlasRace.findRegion("control_shift_down_left_disabled"));
        styleShiftDownLeft.checked = new TextureRegionDrawable(atlasRace.findRegion("control_shift_down_left_down"));
        this.shiftDownLeft = Pedal.newInstance(styleShiftDownLeft, SRKeymap.ACTION_GEAR_SHIFT_DWON);
        addActor(this.shiftDownLeft);
        this.controlPanel = ControlPanel.newInstance();
        addActor(this.controlPanel);
        this.raceProgress = RaceProgress.newInstance();
        addActor(this.raceProgress);
        this.stopwatchWidget = StopwatchWidget.newInstance();
        addActor(this.stopwatchWidget);
        this.speed100Widget = StopwatchWidget.newInstance();
        addActor(this.speed100Widget);
        this.gearsShiftWidget = new GearsShiftWidget();
        addActor(this.gearsShiftWidget);
        this.heatingIngicator = new HeatingTiresWidget();
        addActor(this.heatingIngicator);
        this.gearSelectButton = GearSelectButton.newInstance();
        addActor(this.gearSelectButton);
        TextureAtlas atlas = SRGame.getInstance().getAtlasBase();
        AdaptiveLabel.AdaptiveLabelStyle style = new AdaptiveLabel.AdaptiveLabelStyle();
        style.font = SRGame.getInstance().getFontTahoma();
        style.fontColor = Color.WHITE;
        style.fontSize = 52.0f;
        style.background = new TextureRegionDrawable(atlas.findRegion("round_button_text_bg"));
        this.gearSelectHint = AdaptiveLabel.newInstance(style);
        this.gearSelectHint.setText(SRGame.getInstance().getString("L_SELECT_TRANSMISSION", new Object[0]));
        this.gearSelectHint.pack();
        addActor(this.gearSelectHint);
        this.autoGearButton = AutoGearButton.newInstance();
        addActor(this.autoGearButton);
        this.semiAutoGearButton = SemiAutoGearButton.newInstance();
        addActor(this.semiAutoGearButton);
        this.manualGearButton = ManualGearButton.newInstance();
        addActor(this.manualGearButton);
        this.gearModeHeader = new BackgroundTable();
        this.gearModeHeader.setRegion(atlasRace.findRegion("gear_select_title"));
        AdaptiveLabel.AdaptiveLabelStyle labelStyle = new AdaptiveLabel.AdaptiveLabelStyle();
        labelStyle.fontSize = 64.0f;
        labelStyle.font = SRGame.getInstance().getFontTahoma();
        labelStyle.fontColor = Color.WHITE;
        AdaptiveLabel label = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_SELECT_TRANSMISSION_MODE", new Object[0]), labelStyle);
        this.gearModeHeader.getRoot().add(label).center();
        addActor(this.gearModeHeader);
        this.brakeRace = SRTextButton.newButton(SRTextButton.ButtonColor.RED, SRGame.getInstance().getString("L_BRAKE_RACE", new Object[0]));
        addActor(this.brakeRace);
        this.speed100Stat = RaceStatisticWidget.newInstance(SRGame.getInstance().getString("L_SPEED_100", new Object[0]));
        addActor(this.speed100Stat);
        this.speed200Stat = RaceStatisticWidget.newInstance(SRGame.getInstance().getString("L_SPEED_200", new Object[0]));
        addActor(this.speed200Stat);
        this.speedFinishStat = RaceStatisticWidget.newInstance(SRGame.getInstance().getString("L_SPEED_FINISH", new Object[0]));
        addActor(this.speedFinishStat);
        this.config = config;
        this.pedalBrakeBig.setVisible(false);
        this.pedalBrake.setVisible(false);
        this.pedalClutch.setVisible(false);
        this.shiftUp.setVisible(false);
        this.shiftDown.setVisible(false);
        this.shiftUpLeft.setVisible(false);
        this.shiftDownLeft.setVisible(false);
        this.controlPanel.setVisible(false);
        this.pedalGas.setVisible(false);
        this.parkingBrake.setVisible(false);
        this.raceProgress.setVisible(false);
        this.stopwatchWidget.setVisible(false);
        this.speed100Widget.setVisible(false);
        this.gearSelectButton.setVisible(false);
        this.gearSelectHint.setVisible(false);
        this.heatingIngicator.setVisible(false);
        this.gearModeHeader.setVisible(false);
        this.autoGearButton.setVisible(false);
        this.semiAutoGearButton.setVisible(false);
        this.manualGearButton.setVisible(false);
        this.brakeRace.setVisible(false);
        this.speed100Stat.setVisible(false);
        this.speed200Stat.setVisible(false);
        this.speedFinishStat.setVisible(false);
        this.gearsShiftWidget.setVisible(false);
        setTouchable(Touchable.childrenOnly);
        addListeners();
        this.actions.clear();
    }

    public static RaceControl newInstance(RaceControlConfig config) {
        RaceControl instance = new RaceControl(config);
        return instance;
    }

    private void addListeners() {
        this.pedalClutch.setListener(new Pedal.PedalListener() { // from class: mobi.sr.game.ui.race.control.RaceControl.1
            @Override // mobi.sr.game.ui.race.control.Pedal.PedalListener
            public void pedalUp() {
                if (RaceControl.this.listener != null) {
                    RaceControl.this.listener.clutchUp();
                }
            }

            @Override // mobi.sr.game.ui.race.control.Pedal.PedalListener
            public void pedalDown() {
                if (RaceControl.this.listener != null) {
                    RaceControl.this.listener.clutchDown();
                }
            }
        });
        this.pedalBrake.setListener(new Pedal.PedalListener() { // from class: mobi.sr.game.ui.race.control.RaceControl.2
            @Override // mobi.sr.game.ui.race.control.Pedal.PedalListener
            public void pedalUp() {
                if (RaceControl.this.listener != null) {
                    RaceControl.this.listener.brakeUp();
                }
            }

            @Override // mobi.sr.game.ui.race.control.Pedal.PedalListener
            public void pedalDown() {
                if (RaceControl.this.listener != null) {
                    RaceControl.this.listener.brakeDown();
                }
            }
        });
        this.pedalBrakeBig.setListener(new Pedal.PedalListener() { // from class: mobi.sr.game.ui.race.control.RaceControl.3
            @Override // mobi.sr.game.ui.race.control.Pedal.PedalListener
            public void pedalUp() {
                if (RaceControl.this.listener != null) {
                    RaceControl.this.listener.brakeUp();
                }
            }

            @Override // mobi.sr.game.ui.race.control.Pedal.PedalListener
            public void pedalDown() {
                if (RaceControl.this.listener != null) {
                    RaceControl.this.listener.brakeDown();
                }
            }
        });
        this.pedalGas.setListener(new Pedal.PedalListener() { // from class: mobi.sr.game.ui.race.control.RaceControl.4
            @Override // mobi.sr.game.ui.race.control.Pedal.PedalListener
            public void pedalUp() {
                if (RaceControl.this.listener != null) {
                    RaceControl.this.listener.gasUp();
                }
            }

            @Override // mobi.sr.game.ui.race.control.Pedal.PedalListener
            public void pedalDown() {
                if (RaceControl.this.listener != null) {
                    RaceControl.this.listener.gasDown();
                }
            }
        });
        this.shiftUp.setListener(new Pedal.PedalListener() { // from class: mobi.sr.game.ui.race.control.RaceControl.5
            @Override // mobi.sr.game.ui.race.control.Pedal.PedalListener
            public void pedalUp() {
            }

            @Override // mobi.sr.game.ui.race.control.Pedal.PedalListener
            public void pedalDown() {
                if (RaceControl.this.listener != null) {
                    RaceControl.this.listener.shiftUp();
                }
            }
        });
        this.shiftDown.setListener(new Pedal.PedalListener() { // from class: mobi.sr.game.ui.race.control.RaceControl.6
            @Override // mobi.sr.game.ui.race.control.Pedal.PedalListener
            public void pedalUp() {
            }

            @Override // mobi.sr.game.ui.race.control.Pedal.PedalListener
            public void pedalDown() {
                if (RaceControl.this.listener != null) {
                    RaceControl.this.listener.shiftDown();
                }
            }
        });
        this.shiftUpLeft.setListener(new Pedal.PedalListener() { // from class: mobi.sr.game.ui.race.control.RaceControl.7
            @Override // mobi.sr.game.ui.race.control.Pedal.PedalListener
            public void pedalUp() {
            }

            @Override // mobi.sr.game.ui.race.control.Pedal.PedalListener
            public void pedalDown() {
                if (RaceControl.this.listener != null) {
                    RaceControl.this.listener.shiftUp();
                }
            }
        });
        this.shiftDownLeft.setListener(new Pedal.PedalListener() { // from class: mobi.sr.game.ui.race.control.RaceControl.8
            @Override // mobi.sr.game.ui.race.control.Pedal.PedalListener
            public void pedalUp() {
            }

            @Override // mobi.sr.game.ui.race.control.Pedal.PedalListener
            public void pedalDown() {
                if (RaceControl.this.listener != null) {
                    RaceControl.this.listener.shiftDown();
                }
            }
        });
        this.parkingBrake.setListener(new ParkingBrake.ParkingBrakeListener() { // from class: mobi.sr.game.ui.race.control.RaceControl.9
            @Override // mobi.sr.game.ui.race.control.ParkingBrake.ParkingBrakeListener
            public void parkingBrakeChanged(boolean isActive) {
                if (RaceControl.this.listener != null) {
                    if (isActive) {
                        RaceControl.this.listener.parkingBrakeDown();
                    } else {
                        RaceControl.this.listener.parkingBrakeUp();
                    }
                }
            }
        });
        this.autoGearButton.setListener(new DynoButton.DynoButtonListener() { // from class: mobi.sr.game.ui.race.control.RaceControl.10
            @Override // mobi.sr.game.ui.base.buttons.SRRoundButton.RoundButtonListener
            public void clicked() {
                if (RaceControl.this.listener != null) {
                    RaceControl.this.setGearType(TransmissionBlock.TransmissionMode.AUTOMAT);
                    RaceControl.this.listener.selectTransmission(TransmissionBlock.TransmissionMode.AUTOMAT);
                }
            }
        });
        this.semiAutoGearButton.setListener(new DynoButton.DynoButtonListener() { // from class: mobi.sr.game.ui.race.control.RaceControl.11
            @Override // mobi.sr.game.ui.base.buttons.SRRoundButton.RoundButtonListener
            public void clicked() {
                if (RaceControl.this.listener != null) {
                    RaceControl.this.setGearType(TransmissionBlock.TransmissionMode.SEMIAUTOMAT);
                    RaceControl.this.listener.selectTransmission(TransmissionBlock.TransmissionMode.SEMIAUTOMAT);
                }
            }
        });
        this.manualGearButton.setListener(new DynoButton.DynoButtonListener() { // from class: mobi.sr.game.ui.race.control.RaceControl.12
            @Override // mobi.sr.game.ui.base.buttons.SRRoundButton.RoundButtonListener
            public void clicked() {
                if (RaceControl.this.listener != null) {
                    RaceControl.this.setGearType(TransmissionBlock.TransmissionMode.MANUAL);
                    RaceControl.this.listener.selectTransmission(TransmissionBlock.TransmissionMode.MANUAL);
                }
            }
        });
        this.gearSelectButton.setListener(new DynoButton.DynoButtonListener() { // from class: mobi.sr.game.ui.race.control.RaceControl.13
            @Override // mobi.sr.game.ui.base.buttons.SRRoundButton.RoundButtonListener
            public void clicked() {
                RaceControl.this.transmissionSelectMode();
            }
        });
        this.brakeRace.addObserver(new IObserver() { // from class: mobi.sr.game.ui.race.control.RaceControl.14
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (RaceControl.this.listener != null && event == 1) {
                    RaceControl.this.listener.brakeRace();
                }
            }
        });
    }

    public boolean handleKeyDown(InputEvent event, int keycode) {
        for (Actor actor : getChildren()) {
            if (actor instanceof Pedal) {
                String action = ((Pedal) actor).getAction();
                if (!this.actions.contains(action) && ((Pedal) actor).handleKeyDown(event, keycode)) {
                    this.actions.add(action);
                }
            }
        }
        return false;
    }

    public boolean handleKeyUp(InputEvent event, int keycode) {
        for (Actor actor : getChildren()) {
            if (actor instanceof Pedal) {
                String action = ((Pedal) actor).getAction();
                if (this.actions.contains(action) && ((Pedal) actor).handleKeyUp(event, keycode)) {
                    this.actions.remove(action);
                }
            }
        }
        return false;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        float width = getWidth();
        float height = getHeight();
        this.pedalClutch.setPosition(50.0f, 50.0f);
        this.pedalBrake.setPosition(this.pedalClutch.getX() + this.pedalClutch.getWidth() + 15.0f, 50.0f);
        this.pedalBrakeBig.setPosition(50.0f, 50.0f);
        this.pedalGas.setPosition(width - this.pedalGas.getWidth(), -20.0f);
        this.parkingBrake.setPosition(-60.0f, (height - this.parkingBrake.getHeight()) - this.parkingBrakeOffset);
        this.controlPanel.setPosition((width - this.controlPanel.getWidth()) * 0.5f, -150.0f);
        this.shiftDown.setPosition(this.controlPanel.getX(16) - 100.0f, -5.0f);
        this.shiftUp.setPosition(this.shiftDown.getX(), this.shiftDown.getY(2));
        this.shiftDownLeft.setPosition((this.controlPanel.getX(8) - this.shiftDownLeft.getWidth()) + 130.0f, -5.0f);
        this.shiftUpLeft.setPosition(this.shiftDownLeft.getX(), this.shiftDownLeft.getY(2));
        this.raceProgress.setSize(width, this.raceProgress.getPrefHeight());
        this.raceProgress.setPosition(0.0f, (height - this.raceProgress.getHeight()) - 5.0f);
        this.stopwatchWidget.setPosition((width - this.stopwatchWidget.getWidth()) - 32.0f, (this.raceProgress.getY() - this.stopwatchWidget.getHeight()) - 16.0f);
        if (this.config.showStopWatch) {
            this.speed100Widget.setPosition((width - this.speed100Widget.getWidth()) - 32.0f, (this.stopwatchWidget.getY() - this.speed100Widget.getHeight()) - 16.0f);
        } else {
            this.speed100Widget.setPosition((width - this.speed100Widget.getWidth()) - 32.0f, (this.raceProgress.getY() - this.speed100Widget.getHeight()) - 16.0f);
        }
        this.heatingIngicator.setPosition((width * 0.5f) - (this.heatingIngicator.getWidth() * 0.5f), (height - this.heatingIngicator.getHeight()) - 30.0f);
        this.gearSelectButton.setPosition((width * 0.5f) - (this.gearSelectButton.getWidth() * 0.5f), (height - this.gearSelectButton.getHeight()) - 50.0f);
        this.gearSelectHint.setPosition((width * 0.5f) - (this.gearSelectHint.getWidth() * 0.5f), this.gearSelectButton.getY() - this.gearSelectHint.getHeight());
        float btnSize = this.autoGearButton.getWidth();
        this.autoGearButton.setPosition((0.2f * width) - (btnSize * 0.5f), (height * 0.5f) - (btnSize * 0.5f));
        this.semiAutoGearButton.setPosition((width * 0.5f) - (btnSize * 0.5f), (height * 0.5f) - (btnSize * 0.5f));
        this.manualGearButton.setPosition((0.8f * width) - (btnSize * 0.5f), (height * 0.5f) - (btnSize * 0.5f));
        this.gearModeHeader.setSize(1409.0f, 96.0f);
        this.gearModeHeader.setPosition((width * 0.5f) - (this.gearModeHeader.getWidth() * 0.5f), (height - this.gearModeHeader.getHeight()) - 100.0f);
        this.brakeRace.setPosition(10.0f, (this.raceProgress.getY() - this.brakeRace.getHeight()) - 10.0f);
        this.gearsShiftWidget.setSize(620.0f, 50.0f);
        this.gearsShiftWidget.setPosition(30.0f, (height - this.gearsShiftWidget.getHeight()) - 100.0f);
    }

    public void transmissionSelectMode() {
        animate(this.pedalBrakeBig, false);
        animate(this.pedalBrake, false);
        animate(this.pedalClutch, false);
        animate(this.shiftUp, false);
        animate(this.shiftDown, false);
        animate(this.shiftUpLeft, false);
        animate(this.shiftDownLeft, false);
        animate(this.controlPanel, false);
        animate(this.pedalGas, false);
        animate(this.parkingBrake, false);
        animate(this.raceProgress, false);
        animate(this.stopwatchWidget, false);
        animate(this.speed100Widget, false);
        animate(this.gearSelectButton, false);
        animate(this.gearSelectHint, false);
        animate(this.heatingIngicator, false);
        animate(this.gearsShiftWidget, false);
        this.gearsShiftWidget.setUpdating(false);
        animate(this.gearModeHeader, true);
        this.autoGearButton.show();
        this.semiAutoGearButton.show();
        this.manualGearButton.show();
    }

    public void setGearType(TransmissionBlock.TransmissionMode mode) {
        switch (mode) {
            case AUTOMAT:
                this.config.showShift = false;
                this.config.showPedalBrake = false;
                this.config.showPedalClutch = false;
                this.config.showPedalBrakeBig = true;
                this.config.showParkingBrake = true;
                this.config.showShiftLeft = false;
                break;
            case SEMIAUTOMAT:
                this.config.showShift = true;
                this.config.showPedalBrake = false;
                this.config.showPedalClutch = false;
                this.config.showPedalBrakeBig = true;
                this.config.showParkingBrake = true;
                this.config.showShiftLeft = true;
                break;
            case MANUAL:
                this.config.showShift = true;
                this.config.showPedalBrake = true;
                this.config.showPedalClutch = true;
                this.config.showPedalBrakeBig = false;
                this.config.showParkingBrake = true;
                this.config.showShiftLeft = false;
                break;
        }
    }

    public void preRaceMode() {
        animate(this.pedalBrakeBig, this.config.showPedalBrakeBig);
        animate(this.pedalBrake, this.config.showPedalBrake);
        animate(this.pedalClutch, this.config.showPedalClutch);
        animate(this.shiftUp, this.config.showShift);
        animate(this.shiftDown, this.config.showShift);
        animate(this.shiftUpLeft, this.config.showShiftLeft);
        animate(this.shiftDownLeft, this.config.showShiftLeft);
        animate(this.controlPanel, true);
        animate(this.pedalGas, true);
        animate(this.parkingBrake, false);
        animate(this.raceProgress, false);
        animate(this.stopwatchWidget, false);
        animate(this.speed100Widget, false);
        animate(this.gearSelectButton, true);
        animate(this.gearSelectHint, true);
        animate(this.heatingIngicator, false);
        animate(this.gearsShiftWidget, false);
        this.gearsShiftWidget.setUpdating(false);
        animate(this.gearModeHeader, false);
        this.autoGearButton.hide();
        this.semiAutoGearButton.hide();
        this.manualGearButton.hide();
        animate(this.brakeRace, false);
    }

    public void heatingMode() {
        animate(this.pedalBrakeBig, this.config.showPedalBrakeBig);
        animate(this.pedalBrake, this.config.showPedalBrake);
        animate(this.pedalClutch, this.config.showPedalClutch);
        animate(this.shiftUp, this.config.showShift);
        animate(this.shiftDown, this.config.showShift);
        animate(this.shiftUpLeft, this.config.showShiftLeft);
        animate(this.shiftDownLeft, this.config.showShiftLeft);
        animate(this.controlPanel, true);
        animate(this.pedalGas, true);
        animate(this.parkingBrake, false);
        animate(this.raceProgress, false);
        animate(this.stopwatchWidget, false);
        animate(this.speed100Widget, false);
        animate(this.gearSelectButton, false);
        animate(this.gearSelectHint, false);
        animate(this.heatingIngicator, true);
        animate(this.gearsShiftWidget, false);
        this.gearsShiftWidget.setUpdating(false);
        animate(this.gearModeHeader, false);
        this.autoGearButton.hide();
        this.semiAutoGearButton.hide();
        this.manualGearButton.hide();
        this.speed100Stat.setValue("--");
        this.speed200Stat.setValue("--");
    }

    public void countDownMode() {
        animate(this.pedalBrakeBig, this.config.showPedalBrakeBig);
        animate(this.pedalBrake, this.config.showPedalBrake);
        animate(this.pedalClutch, this.config.showPedalClutch);
        animate(this.shiftUp, this.config.showShift);
        animate(this.shiftDown, this.config.showShift);
        animate(this.shiftUpLeft, this.config.showShiftLeft);
        animate(this.shiftDownLeft, this.config.showShiftLeft);
        animate(this.controlPanel, true);
        animate(this.pedalGas, true);
        animate(this.parkingBrake, false);
        animate(this.raceProgress, false);
        animate(this.stopwatchWidget, false);
        animate(this.speed100Widget, false);
        animate(this.gearSelectButton, false);
        animate(this.gearSelectHint, false);
        animate(this.heatingIngicator, false);
        animate(this.gearsShiftWidget, false);
        this.gearsShiftWidget.setUpdating(this.config.showGearsShift);
        animate(this.gearModeHeader, false);
        this.autoGearButton.hide();
        this.semiAutoGearButton.hide();
        this.manualGearButton.hide();
    }

    public void raceMode() {
        animate(this.pedalBrakeBig, this.config.showPedalBrakeBig);
        animate(this.pedalBrake, this.config.showPedalBrake);
        animate(this.pedalClutch, this.config.showPedalClutch);
        animate(this.shiftUp, this.config.showShift);
        animate(this.shiftDown, this.config.showShift);
        animate(this.shiftUpLeft, this.config.showShiftLeft);
        animate(this.shiftDownLeft, this.config.showShiftLeft);
        animate(this.controlPanel, true);
        animate(this.pedalGas, true);
        animate(this.parkingBrake, false);
        animate(this.raceProgress, this.config.showRaceProgress);
        animate(this.stopwatchWidget, this.config.showStopWatch);
        animate(this.gearsShiftWidget, this.config.showGearsShift);
        animate(this.gearSelectButton, false);
        animate(this.gearSelectHint, false);
        animate(this.heatingIngicator, false);
        animate(this.gearsShiftWidget, this.config.showGearsShift);
        this.gearsShiftWidget.setUpdating(this.config.showGearsShift);
        animate(this.gearModeHeader, false);
        animate(this.autoGearButton, false);
        animate(this.semiAutoGearButton, false);
        animate(this.manualGearButton, false);
    }

    public void hide() {
        animate(this.pedalBrakeBig, false);
        animate(this.pedalBrake, false);
        animate(this.pedalClutch, false);
        animate(this.shiftUp, false);
        animate(this.shiftDown, false);
        animate(this.shiftUpLeft, false);
        animate(this.shiftDownLeft, false);
        animate(this.controlPanel, false);
        animate(this.pedalGas, false);
        animate(this.parkingBrake, false);
        animate(this.heatingIngicator, false);
    }

    public void showStats() {
        float width = getWidth();
        float height = getHeight();
        this.speed100Stat.setPosition(width, (0.5f * height) + 100.0f);
        this.speed200Stat.setPosition(width, (this.speed100Stat.getY() - this.speed100Stat.getHeight()) - 10.0f);
        this.speedFinishStat.setPosition(width, (this.speed200Stat.getY() - this.speed200Stat.getHeight()) - 10.0f);
        this.speed100Stat.setAlpha(1.0f);
        this.speed200Stat.setAlpha(1.0f);
        this.speedFinishStat.setAlpha(1.0f);
        this.speed100Stat.setVisible(true);
        this.speed200Stat.setVisible(true);
        this.speedFinishStat.setVisible(true);
        this.speed100Stat.addAction(Actions.sequence(Actions.delay(1.0f), Actions.moveTo(width - this.speed100Stat.getWidth(), this.speed100Stat.getY(), 0.2f, Interpolation.exp5In), Actions.run(new Runnable() { // from class: mobi.sr.game.ui.race.control.RaceControl.15
            @Override // java.lang.Runnable
            public void run() {
                RaceControl.this.speed100Stat.playSound();
            }
        })));
        this.speed200Stat.addAction(Actions.sequence(Actions.delay(1.3f), Actions.moveTo(width - this.speed200Stat.getWidth(), this.speed200Stat.getY(), 0.2f, Interpolation.exp5In), Actions.run(new Runnable() { // from class: mobi.sr.game.ui.race.control.RaceControl.16
            @Override // java.lang.Runnable
            public void run() {
                RaceControl.this.speed200Stat.playSound();
            }
        })));
        this.speedFinishStat.addAction(Actions.sequence(Actions.delay(1.6f), Actions.moveTo(width - this.speedFinishStat.getWidth(), this.speedFinishStat.getY(), 0.2f, Interpolation.exp5In), Actions.run(new Runnable() { // from class: mobi.sr.game.ui.race.control.RaceControl.17
            @Override // java.lang.Runnable
            public void run() {
                RaceControl.this.speedFinishStat.playSound();
            }
        })));
        this.gearsShiftWidget.stopUpdates();
    }

    public void hideStats() {
        animate(this.speed100Stat, false);
        animate(this.speed200Stat, false);
        animate(this.speedFinishStat, false);
        animate(this.gearsShiftWidget, false);
        float width = getWidth();
        float height = getHeight();
        this.speed100Stat.setPosition(width, (0.5f * height) + 100.0f);
        this.speed200Stat.setPosition(width, (this.speed100Stat.getY() - this.speed100Stat.getHeight()) - 10.0f);
        this.speedFinishStat.setPosition(width, (this.speed200Stat.getY() - this.speed200Stat.getHeight()) - 10.0f);
    }

    public void showBrakeButton() {
        animate(this.brakeRace, true);
    }

    private void animate(Actor actor, boolean visible) {
        actor.clearActions();
        if (visible) {
            actor.setVisible(true);
            actor.addAction(Actions.alpha(1.0f, 0.2f));
        } else {
            actor.addAction(Actions.sequence(Actions.alpha(0.0f, 0.2f), Actions.hide()));
        }
    }

    public void moveParkingBrake(float offset) {
        this.parkingBrakeOffset = offset;
        layout();
    }

    public OBD2 getObd2() {
        return this.obd2;
    }

    public void setObd2(OBD2 obd2) {
        this.obd2 = obd2;
        this.controlPanel.setObd2(obd2);
        this.gearsShiftWidget.setObd2(obd2);
    }

    public void restart() {
        this.isCreated = false;
    }

    @Override // mobi.sr.game.ui.base.Container, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        super.act(delta);
        if (this.obd2 != null && !this.isCreated && this.obd2.isCreated()) {
            this.isCreated = true;
            setObd2(this.obd2);
        }
    }

    public void setVisibleProgress1(boolean visible) {
        this.raceProgress.setVisibleProgress1(visible);
    }

    public void setVisibleProgress2(boolean visible) {
        this.raceProgress.setVisibleProgress2(visible);
    }

    public boolean isVisibleTime() {
        return this.stopwatchWidget.isVisible();
    }

    public void setTime(float time) {
        this.stopwatchWidget.setTime(time);
    }

    public void setTime100(float time) {
        this.speed100Widget.setTime(time);
        animate(this.speed100Widget, this.config.showSpeed100);
        this.speed100Stat.setValue(SRUtils.formatFloat3(time));
    }

    public void setTime200(float time) {
        this.speed200Stat.setValue(SRUtils.formatFloat3(time));
    }

    public void setFinishSpeed(float speed) {
        String message = String.format(SRGame.getInstance().getString("L_SPEED_FINISH_VAL", new Object[0]), Integer.valueOf((int) speed));
        this.speedFinishStat.setValue(message);
    }

    public void setProgress1(float progress1) {
        this.raceProgress.setProgress1(progress1);
    }

    public void setProgress2(float progress2) {
        this.raceProgress.setProgress2(progress2);
    }

    public void setTiresHeating(float progress) {
        this.heatingIngicator.setTemperatureProgress(progress);
    }

    @Override // mobi.sr.game.ui.IDaypartStyle
    public void setDayStyle() {
        this.controlPanel.setDayStyle();
        this.raceProgress.setDayStyle();
        this.stopwatchWidget.setDayStyle();
        this.speed100Widget.setDayStyle();
    }

    @Override // mobi.sr.game.ui.IDaypartStyle
    public void setNightStyle() {
        this.controlPanel.setNightStyle();
        this.raceProgress.setNightStyle();
        this.stopwatchWidget.setNightStyle();
        this.speed100Widget.setNightStyle();
    }

    public void setListener(RaceControlListener listener) {
        this.listener = listener;
    }

    public RaceControlConfig getConfig() {
        return this.config;
    }

    public static class RaceControlConfig {
        public boolean showPedalBrakeBig = false;
        public boolean showPedalBrake = false;
        public boolean showPedalClutch = false;
        public boolean showShift = false;
        public boolean showShiftLeft = false;
        public boolean showParkingBrake = false;
        public boolean showRaceProgress = false;
        public boolean showStopWatch = false;
        public boolean showSpeed100 = true;
        public boolean showGearsShift = false;
    }
}
