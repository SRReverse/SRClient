package mobi.sr.game.ui.menu.dyno;

import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Disposable;
import mobi.sr.game.car.physics.part.engine.OBD2;
import mobi.sr.game.ui.base.Container;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.dyno.DynoSpeed;
import mobi.sr.logic.dyno.DynoTest;
import mobi.sr.logic.dyno.DynoTestType;

/* JADX INFO: loaded from: classes3.dex */
class DynoWidgetMin extends Container implements Disposable {
    private DynoInfoWidget dynoInfo;
    private DynoGraphWidget graph;
    private Cell infoCell;
    private SpeedInfoWidget speedInfo;
    private TorqueInfoWidget torqueInfo;
    private Table root = new Table();

    DynoWidgetMin() {
        this.root.setFillParent(true);
        addActor(this.root);
        this.graph = new DynoGraphWidget(287.5f, 142.5f, 16.0f);
        this.graph.showPositionLine(true);
        this.graph.showInfoButton(false);
        this.root.add(this.graph).width(575.0f).height(285.0f);
        this.dynoInfo = new DynoInfoWidget();
        this.torqueInfo = new TorqueInfoWidget(24.0f, false);
        this.speedInfo = new SpeedInfoWidget(24.0f);
        this.infoCell = this.root.add().grow();
        setTransform(true);
        this.root.setTransform(true);
        addListeners();
    }

    private void addListeners() {
        this.graph.setListener(new DynoGraphWidget.Listener() { // from class: mobi.sr.game.ui.menu.dyno.DynoWidgetMin.1
            @Override // mobi.sr.game.ui.menu.dyno.DynoGraphWidget.Listener
            public void onInfoPressed(DynoTestType testType) {
            }

            @Override // mobi.sr.game.ui.menu.dyno.DynoGraphWidget.Listener
            public void onSpeedDataRecorded(int gear, float speed) {
                DynoWidgetMin.this.speedInfo.updateData(gear, speed);
            }
        });
    }

    public void connectOBD2(UserCar car, OBD2 obd2) {
        this.graph.connectOBD2(car, obd2);
        this.dynoInfo.connectOBD2(obd2);
        this.torqueInfo.connectOBD2(obd2);
        this.speedInfo.connectOBD2(obd2);
    }

    public void drawDynoTests(DynoTest... tests) {
        this.graph.drawDynoTests(tests);
    }

    public void drawSpeedTests(DynoSpeed... tests) {
        this.graph.drawSpeedTests(tests);
    }

    public void setupDynoTest(DynoTest currentTest) {
        this.graph.setupDynoTest(currentTest);
        this.graph.setStarted(true);
        this.dynoInfo.setStarted(true);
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
        this.graph.setStarted(false);
        this.dynoInfo.setStarted(false);
        this.torqueInfo.setStarted(false);
        this.speedInfo.setStarted(false);
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        this.graph.dispose();
    }
}
