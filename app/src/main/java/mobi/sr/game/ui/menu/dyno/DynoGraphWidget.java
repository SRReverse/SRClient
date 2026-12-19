package mobi.sr.game.ui.menu.dyno;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Disposable;
import java.util.ArrayList;
import java.util.List;
import mobi.sr.game.SRGame;
import mobi.sr.game.car.physics.part.engine.OBD2;
import mobi.sr.game.res.SRAtlasNames;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Button;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.utils.SRUtils;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.dyno.DynoSpeed;
import mobi.sr.logic.dyno.DynoTest;
import mobi.sr.logic.dyno.DynoTestPoint;
import mobi.sr.logic.dyno.DynoTestType;

/* JADX INFO: loaded from: classes3.dex */
class DynoGraphWidget extends Container implements Disposable {
    private Image background;
    private Image backgroundX;
    private Image backgroundY;
    private DynoTest currentTest;
    private Button infoButton;
    private GraphLabel labelX;
    private GraphLabel labelY;
    private Listener listener;
    private float maxHp;
    private int maxRpm;
    private float maxSpeed;
    private float maxTorque;
    private OBD2 obd2;
    private GraphLine positionLine;
    private GraphRenderer renderer;
    private List<Actor> speedLabels;
    private DynoSpeed speedTest;
    private static final String TAG = DynoGraphWidget.class.getSimpleName();
    private int recordedRpm = 0;
    private int recordedGear = 0;
    private int recordedMinRpm = 0;
    private int recordedMaxRpm = 0;
    private float recordedMinSpeed = 0.0f;
    private float recordedMaxSpeed = 0.0f;
    private float recordedSpeed = 0.0f;
    private DynoTestType testType = DynoTestType.DYNO;
    private boolean started = false;

    interface Listener {
        void onInfoPressed(DynoTestType dynoTestType);

        void onSpeedDataRecorded(int i, float f);
    }

    DynoGraphWidget(float graphWidth, float graphHeight, float fontSize) {
        setSize(graphWidth, graphHeight);
        TextureAtlas atlas = SRGame.getInstance().getAtlas(SRAtlasNames.DYNO);
        this.background = new Image(atlas.findRegion("dyno_graph_bg"));
        addActor(this.background);
        this.renderer = new GraphRenderer(graphWidth, graphHeight);
        addActor(this.renderer);
        this.backgroundX = new Image(atlas.findRegion("dyno_info_bg"));
        addActor(this.backgroundX);
        this.backgroundY = new Image(atlas.findRegion("dyno_info_bg"));
        addActor(this.backgroundY);
        this.labelX = new GraphLabel(fontSize);
        addActor(this.labelX);
        this.labelY = new GraphLabel(fontSize);
        addActor(this.labelY);
        this.labelX.setText(SRGame.getInstance().getString("L_RPM_LABEL_X", new Object[0]));
        this.labelY.setText(SRGame.getInstance().getString("L_TQ_HP_LABEL_Y", new Object[0]));
        this.labelY.setRotation(90.0f);
        this.positionLine = new GraphLine();
        addActor(this.positionLine);
        this.speedLabels = new ArrayList();
        Button.ButtonStyle style = new Button.ButtonStyle();
        style.up = new TextureRegionDrawable(atlas.findRegion("info_button"));
        style.down = new TextureRegionDrawable(atlas.findRegion("info_button"));
        this.infoButton = Button.newInstance(style);
        addActor(this.infoButton);
        this.infoButton.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.dyno.DynoGraphWidget.1
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && DynoGraphWidget.this.listener != null) {
                    DynoGraphWidget.this.listener.onInfoPressed(DynoGraphWidget.this.testType);
                }
            }
        });
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void draw(Batch batch, float parentAlpha) {
        super.draw(batch, parentAlpha);
    }

    public void connectOBD2(UserCar car, OBD2 obd2) {
        this.obd2 = obd2;
        this.maxRpm = obd2.getMaxRpm();
        this.maxHp = car.getConfig().getMaxHp();
        this.maxTorque = car.getConfig().getMaxTorque();
        this.maxSpeed = 420.0f;
        this.renderer.setup(this.maxRpm, this.maxHp, this.maxTorque, this.maxSpeed);
        this.recordedRpm = 0;
        this.recordedGear = 0;
        clearSpeedLabels();
        layout();
    }

    public void drawDynoTests(DynoTest... tests) {
        if (tests != null && tests.length > 0) {
            for (DynoTest dynoTest : tests) {
                if (dynoTest != null) {
                    this.maxRpm = Math.max(this.maxRpm, dynoTest.getMaxRpm());
                    this.maxHp = Math.max(this.maxHp, dynoTest.getMaxHp());
                    this.maxTorque = Math.max(this.maxTorque, dynoTest.getMaxTorque());
                }
            }
            this.renderer.setup(this.maxRpm, this.maxHp, this.maxTorque, this.maxSpeed);
            this.renderer.drawCoordinates(1);
            for (DynoTest dynoTest2 : tests) {
                this.renderer.drawTest(dynoTest2, true);
            }
        }
    }

    public void drawSpeedTests(DynoSpeed... tests) {
        if (tests != null && tests.length > 0) {
            this.renderer.setup(this.maxRpm, this.maxHp, this.maxTorque, this.maxSpeed);
            this.renderer.drawCoordinates(2);
            for (DynoSpeed speedTest : tests) {
                this.renderer.drawTest(speedTest, true, false);
            }
        }
    }

    public void setupDynoTest(DynoTest currentTest) {
        this.renderer.setup(this.maxRpm, this.maxHp, this.maxTorque, this.maxSpeed);
        this.renderer.drawCoordinates(1);
        this.recordedRpm = 0;
        this.recordedGear = 0;
        this.testType = DynoTestType.DYNO;
        this.currentTest = currentTest;
        this.currentTest.setCompleted(false);
        this.positionLine.hideMark();
        clearSpeedLabels();
        this.labelX.setText(SRGame.getInstance().getString("L_RPM_LABEL_X", new Object[0]));
        this.labelY.setText(SRGame.getInstance().getString("L_TQ_HP_LABEL_Y", new Object[0]));
    }

    public void setupTorqueTest() {
        this.renderer.setup(this.maxRpm, this.maxHp, this.maxTorque, this.maxSpeed);
        this.renderer.drawCoordinates(1);
        this.recordedRpm = 0;
        this.recordedGear = 0;
        this.testType = DynoTestType.TORQUE;
        this.positionLine.showMark();
        clearSpeedLabels();
        this.labelX.setText(SRGame.getInstance().getString("L_RPM_LABEL_X", new Object[0]));
        this.labelY.setText(SRGame.getInstance().getString("L_TQ_LABEL_Y", new Object[0]));
    }

    public void setupSpeedTest(DynoSpeed speedTest) {
        this.renderer.setup(this.maxRpm, this.maxHp, this.maxTorque, this.maxSpeed);
        this.renderer.drawCoordinates(2);
        this.recordedRpm = 0;
        this.recordedGear = 0;
        this.recordedMinRpm = 0;
        this.recordedMaxRpm = 0;
        this.recordedMinSpeed = 0.0f;
        this.recordedMaxSpeed = 0.0f;
        this.recordedSpeed = 0.0f;
        this.testType = DynoTestType.SPEED;
        this.speedTest = speedTest;
        this.positionLine.showMark();
        clearSpeedLabels();
        this.labelX.setText(SRGame.getInstance().getString("L_RPM_LABEL_X", new Object[0]));
        this.labelY.setText(SRGame.getInstance().getString("L_SPEED_LABEL_Y", new Object[0]));
    }

    @Override // mobi.sr.game.ui.base.Container, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        super.act(delta);
        if (isTestOnlilne()) {
            switch (this.testType) {
                case DYNO:
                    drawDynoOnline();
                    break;
                case TORQUE:
                    drawTorqueOnline();
                    break;
                case SPEED:
                    drawSpeedOnline();
                    break;
            }
        }
    }

    private void drawDynoOnline() {
        int rpm = this.obd2.getRpm();
        float posLine = rpm * this.renderer.getPixRpm();
        this.positionLine.setX(2.0f * posLine);
        if (this.obd2.getCurrentGear() >= 1 && this.obd2.isAccelerate()) {
            float hp = this.obd2.getHp();
            float torque = this.obd2.getTorque();
            if (this.recordedRpm < rpm && rpm - this.recordedRpm >= 100) {
                this.renderer.drawDynoOnline(rpm, hp, torque);
                DynoTestPoint hpPoint = new DynoTestPoint(rpm, hp);
                DynoTestPoint torquePoint = new DynoTestPoint(rpm, torque);
                this.currentTest.addHpPoint(hpPoint);
                this.currentTest.addTorquePoint(torquePoint);
                this.recordedRpm = rpm;
            }
        }
    }

    private void drawTorqueOnline() {
        int rpm = this.obd2.getRpm();
        float torque = this.obd2.getTorque();
        this.renderer.drawTorqueOnline(rpm, torque);
        float posLine = rpm * this.renderer.getPixRpm();
        float posMark = torque * this.renderer.getPixTq();
        this.positionLine.setX(posLine * 2.0f);
        this.positionLine.setMarkY(posMark * 2.0f);
    }

    private void drawSpeedOnline() {
        int rpm = this.obd2.getRpm();
        int gear = this.obd2.getCurrentGear();
        float speed = this.obd2.getSpeedFromWheels();
        float posLine = rpm * this.renderer.getPixRpm();
        float posMark = speed * this.renderer.getPixSpeed();
        this.positionLine.setX(posLine * 2.0f);
        this.positionLine.setMarkY(posMark * 2.0f);
        if (gear >= 1) {
            if (this.recordedGear != gear) {
                this.speedTest.updatePoint(this.recordedGear, this.recordedMinRpm, this.recordedMinSpeed, this.recordedMaxRpm, this.recordedMaxSpeed);
                if (this.listener != null) {
                    this.listener.onSpeedDataRecorded(this.recordedGear, this.recordedMaxSpeed);
                }
                GraphLabel speedLabel = new GraphLabel(24.0f);
                speedLabel.setText(SRUtils.formatFloat0(this.recordedMaxSpeed));
                addActor(speedLabel);
                speedLabel.setX(this.recordedMaxRpm * this.renderer.getPixRpm() * 2.0f);
                speedLabel.setY(this.recordedMaxSpeed * this.renderer.getPixSpeed() * 2.0f);
                this.speedLabels.add(speedLabel);
                this.recordedGear = gear;
                this.recordedMinRpm = rpm;
                this.recordedMaxRpm = rpm;
                this.recordedMinSpeed = speed;
                this.recordedMaxSpeed = speed;
            }
            if (this.recordedSpeed < speed) {
                this.renderer.drawSpeedOnline(gear, rpm, speed);
                this.recordedSpeed = speed;
            }
        }
        this.recordedMinRpm = Math.min(rpm, this.recordedMinRpm);
        this.recordedMaxRpm = Math.max(rpm, this.recordedMaxRpm);
        this.recordedMinSpeed = Math.min(speed, this.recordedMinSpeed);
        this.recordedMaxSpeed = Math.max(speed, this.recordedMaxSpeed);
    }

    private boolean isTestOnlilne() {
        return isStarted() && this.obd2 != null && this.renderer != null && this.obd2.isEngineStarted() && this.obd2.isOnDynoRollers();
    }

    public void setStarted(boolean started) {
        this.started = started;
    }

    public boolean isStarted() {
        return this.started;
    }

    public DynoTest getCurrentTest() {
        return this.currentTest;
    }

    public DynoSpeed getSpeedTest() {
        return this.speedTest;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        this.background.setSize(getWidth(), getHeight());
        this.renderer.setSize(getWidth(), getHeight());
        this.positionLine.setSize(getWidth(), getHeight());
        this.backgroundX.setSize((getWidth() - this.labelY.getHeight()) - 2.0f, this.labelX.getPrefHeight());
        this.backgroundX.setPosition(this.labelY.getHeight(), 1.0f);
        this.backgroundY.setSize(this.labelY.getPrefHeight(), getHeight() - 2.0f);
        this.backgroundY.setPosition(1.0f, 1.0f);
        this.labelX.setPosition(getWidth() * 0.5f, 0.0f);
        this.labelY.setPosition(this.labelY.getHeight(), getHeight() * 0.5f);
        this.infoButton.setPosition(this.backgroundY.getWidth() + 20.0f, (getHeight() - this.infoButton.getHeight()) - 20.0f);
    }

    public void showPositionLine(boolean visible) {
        this.positionLine.setVisible(visible);
    }

    public void showInfoButton(boolean visible) {
        this.infoButton.setVisible(visible);
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    private void clearSpeedLabels() {
        for (Actor speedLabel : this.speedLabels) {
            removeActor(speedLabel);
        }
        this.speedLabels.clear();
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        if (this.renderer != null) {
            this.renderer.dispose();
            this.renderer = null;
        }
        clearSpeedLabels();
    }

    static class GraphLabel extends Container {
        private AdaptiveLabel label;

        GraphLabel(float fontSize) {
            DistanceFieldFont font = SRGame.getInstance().getFontTahoma();
            AdaptiveLabel.AdaptiveLabelStyle style = new AdaptiveLabel.AdaptiveLabelStyle(font, Color.valueOf("65e3fa"), fontSize);
            this.label = AdaptiveLabel.newInstance(style);
            this.label.setAlignment(1);
            addActor(this.label);
            setTransform(true);
        }

        public void setText(String text) {
            this.label.setText(text);
        }

        @Override // com.badlogic.gdx.scenes.scene2d.Actor
        public float getHeight() {
            return this.label.getHeight();
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefHeight() {
            return this.label.getPrefHeight();
        }
    }
}
