package mobi.sr.game.ui.menu.dyno;

import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Disposable;
import mobi.square.common.exception.GameException;
import mobi.sr.game.SRGame;
import mobi.sr.game.stages.GameStage;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.race.control.ShiftLamp;
import mobi.sr.game.ui.viewer.base.CarEntity;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.dyno.DynoSpeed;
import mobi.sr.logic.dyno.DynoTest;
import mobi.sr.logic.dyno.DynoTestType;

/* JADX INFO: loaded from: classes3.dex */
class DynoWidgetMax extends Container implements Disposable, ShiftWidget.OnShiftChangeListener {
    private UserCar car;
    private DynoInfoResultWidget dynoInfo;
    private CarEntity entity;
    private DynoGraphWidget graph;
    private ShiftWidget greenShift;
    private Cell infoCell;
    private ShiftWidget redShift;
    private SpeedInfoWidget speedInfo;
    private TorqueInfoWidget torqueInfo;
    private ShiftWidget yellowShift;
    private Table root = new Table();

    DynoWidgetMax() {
        this.root.setFillParent(true);
        addActor(this.root);
        this.graph = new DynoGraphWidget(575.0f, 285.0f, 24.0f);
        this.graph.showPositionLine(false);
        this.graph.showInfoButton(true);
        this.root.add(this.graph).width(1150.0f).height(570.0f);
        this.dynoInfo = new DynoInfoResultWidget();
        this.torqueInfo = new TorqueInfoWidget(42.0f, true);
        this.speedInfo = new SpeedInfoWidget(42.0f);
        this.infoCell = this.root.add().grow();
        setTransform(true);
        this.root.setTransform(true);
        this.yellowShift = new ShiftWidget(ShiftLamp.ShiftLampState.YELLOW);
        addActor(this.yellowShift);
        this.greenShift = new ShiftWidget(ShiftLamp.ShiftLampState.GREEN);
        addActor(this.greenShift);
        this.redShift = new ShiftWidget(ShiftLamp.ShiftLampState.RED);
        addActor(this.redShift);
        this.yellowShift.setRightBoundary(this.greenShift);
        this.greenShift.setLeftBoundary(this.yellowShift);
        this.greenShift.setRightBoundary(this.redShift);
        this.redShift.setLeftBoundary(this.greenShift);
        this.greenShift.bindGrath(this.graph);
        this.yellowShift.bindGrath(this.graph);
        this.redShift.bindGrath(this.graph);
        addListeners();
    }

    private void addListeners() {
        this.graph.setListener(new DynoGraphWidget.Listener() { // from class: mobi.sr.game.ui.menu.dyno.DynoWidgetMax.1
            @Override // mobi.sr.game.ui.menu.dyno.DynoGraphWidget.Listener
            public void onInfoPressed(DynoTestType testType) {
                Stage stage = DynoWidgetMax.this.getStage();
                if (stage != null && (stage instanceof GameStage)) {
                    switch (AnonymousClass2.$SwitchMap$mobi$sr$logic$dyno$DynoTestType[testType.ordinal()]) {
                        case 1:
                            ((GameStage) stage).showInfoWindow(SRGame.getInstance().getString("L_DYNO_HELP_TITLE", new Object[0]), SRGame.getInstance().getString("L_DYNO_HELP_DESCRIPTION", new Object[0]));
                            break;
                        case 2:
                            ((GameStage) stage).showInfoWindow(SRGame.getInstance().getString("L_TORQUE_HELP_TITLE", new Object[0]), SRGame.getInstance().getString("L_TORQUE_HELP_DESCRIPTION", new Object[0]));
                            break;
                        case 3:
                            ((GameStage) stage).showInfoWindow(SRGame.getInstance().getString("L_SPEED_HELP_TITLE", new Object[0]), SRGame.getInstance().getString("L_SPEED_HELP_DESCRIPTION", new Object[0]));
                            break;
                    }
                }
            }

            @Override // mobi.sr.game.ui.menu.dyno.DynoGraphWidget.Listener
            public void onSpeedDataRecorded(int gear, float speed) {
                DynoWidgetMax.this.speedInfo.updateData(gear, speed);
            }
        });
        this.yellowShift.setOnShiftChangeListener(this);
        this.greenShift.setOnShiftChangeListener(this);
        this.redShift.setOnShiftChangeListener(this);
    }

    /* JADX INFO: renamed from: mobi.sr.game.ui.menu.dyno.DynoWidgetMax$2, reason: invalid class name */
    static /* synthetic */ class AnonymousClass2 {
        static final /* synthetic */ int[] $SwitchMap$mobi$sr$logic$dyno$DynoTestType = new int[DynoTestType.values().length];

        static {
            try {
                $SwitchMap$mobi$sr$logic$dyno$DynoTestType[DynoTestType.DYNO.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                $SwitchMap$mobi$sr$logic$dyno$DynoTestType[DynoTestType.TORQUE.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            try {
                $SwitchMap$mobi$sr$logic$dyno$DynoTestType[DynoTestType.SPEED.ordinal()] = 3;
            } catch (NoSuchFieldError e3) {
            }
        }
    }

    public void connectOBD2(UserCar car, CarEntity entity) {
        this.car = car;
        this.entity = entity;
        this.graph.connectOBD2(car, entity.getObd2());
        this.torqueInfo.connectOBD2(entity.getObd2());
        this.speedInfo.connectOBD2(entity.getObd2());
        this.greenShift.connectToOBD2(entity.getObd2());
        this.yellowShift.connectToOBD2(entity.getObd2());
        this.redShift.connectToOBD2(entity.getObd2());
    }

    public void drawSavedDynoTest(DynoTest test) {
        this.graph.drawDynoTests(test);
        if (test != null) {
            this.dynoInfo.setupSavedTest(test);
        }
    }

    public void drawSavedSpeedTest(DynoSpeed test) {
        this.graph.drawSpeedTests(test);
    }

    public void setupDynoTest(DynoTest currentTest) {
        this.graph.setupDynoTest(currentTest);
        this.graph.setStarted(true);
        this.infoCell.setActor(this.dynoInfo);
    }

    public void setupTorqueTest() {
        this.graph.setupTorqueTest();
        this.graph.setStarted(true);
        this.torqueInfo.setStarted(true);
        this.infoCell.setActor(this.torqueInfo);
    }

    public void setupSpeedTest(DynoSpeed speedTest) {
        this.graph.setupSpeedTest(speedTest);
        this.graph.setStarted(true);
        this.speedInfo.setStarted(true);
        this.infoCell.setActor(this.speedInfo);
    }

    public void endTest() {
        if (this.graph.getCurrentTest() != null) {
            this.graph.getCurrentTest().setCompleted(true);
        }
        this.dynoInfo.setupCurrentTest(this.graph.getCurrentTest());
        this.speedInfo.setupCurrentTest(this.graph.getSpeedTest());
        this.graph.setStarted(false);
        this.torqueInfo.setStarted(false);
        this.speedInfo.setStarted(false);
    }

    public void setupDynoInfo() {
        this.infoCell.setActor(this.dynoInfo);
        this.dynoInfo.setupCurrentTest(null);
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        this.yellowShift.setOnShiftChangeListener(null);
        this.greenShift.setOnShiftChangeListener(null);
        this.redShift.setOnShiftChangeListener(null);
        this.car = null;
        this.graph.dispose();
    }

    @Override // mobi.sr.game.ui.menu.dyno.ShiftWidget.OnShiftChangeListener
    public void onShiftChanged(ShiftLamp.ShiftLampState type, int rpm) {
        try {
            if (this.car != null) {
                SRGame.getInstance().getController().configShiftLamps(this.car.getId(), ShiftLamp.ShiftLampState.YELLOW.equals(type) ? rpm : this.car.getConfig().YELLOW_ZONE, ShiftLamp.ShiftLampState.GREEN.equals(type) ? rpm : this.car.getConfig().GREEN_ZONE, ShiftLamp.ShiftLampState.RED.equals(type) ? rpm : this.car.getConfig().RED_ZONE);
                this.entity.getCarControl().updateConfig(this.car.getConfig(), null);
            }
        } catch (GameException e) {
            e.printStackTrace();
        }
    }
}
