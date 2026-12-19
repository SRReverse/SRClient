package mobi.sr.game.stages;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.Timer;
import java.util.List;
import mobi.sr.game.ground.GarageGround;
import mobi.sr.game.logic.CarHandle;
import mobi.sr.game.screens.SRScreenBase;
import mobi.sr.game.screens.SelectCarScreen;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.header.HeaderButtonType;
import mobi.sr.game.ui.menu.SelectCarMenu;
import mobi.sr.game.ui.viewer.CarViewer;
import mobi.sr.logic.world.TimesOfDay;

/* JADX INFO: loaded from: classes3.dex */
public class SelectCarStage extends GameStage {
    private int carIndex;
    private SelectCarScreen.IReturnToScreenCommand command;
    private List<CarHandle> handles;
    private SelectCarMenu selectCarMenu;
    private TimesOfDay timesOfDay;
    private CarViewer viewer;

    public SelectCarStage(SRScreenBase parent, TimesOfDay timesOfDay, SelectCarScreen.IReturnToScreenCommand command, List<CarHandle> handles) {
        super(parent, true);
        this.timesOfDay = timesOfDay;
        setManuallySetTimeOfDay(true);
        CarViewer.CarViewerConfig config = new CarViewer.CarViewerConfig();
        config.timesOfDay = timesOfDay;
        this.viewer = new CarViewer(config);
        this.viewer.setFillParent(true);
        addToContainer(this.viewer);
        this.selectCarMenu = new SelectCarMenu(this);
        this.selectCarMenu.setFillParent(true);
        this.selectCarMenu.setVisible(false);
        addToContainer(this.selectCarMenu);
        this.command = command;
        this.handles = handles;
        addListeners();
        schedule(new Timer.Task() { // from class: mobi.sr.game.stages.SelectCarStage.1
            @Override // com.badlogic.gdx.utils.Timer.Task, java.lang.Runnable
            public void run() {
                Gdx.graphics.setContinuousRendering(false);
            }
        }, 10.0f);
        setupHeaderButtons();
    }

    private void setupHeaderButtons() {
        getHeader().hideAllButtons();
        getHeader().showButton(HeaderButtonType.BACK);
        getHeader().showButton(HeaderButtonType.GARAGE);
    }

    private void addListeners() {
        this.selectCarMenu.setListener(new SelectCarMenu.SelectCarMenuListener() { // from class: mobi.sr.game.stages.SelectCarStage.2
            @Override // mobi.sr.game.ui.menu.MenuBase.AbstractMenuBaseListener, mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void backClicked() {
                SelectCarStage.this.getCurrentMenu().hide(new CompleteHandler() { // from class: mobi.sr.game.stages.SelectCarStage.2.1
                    @Override // mobi.sr.game.ui.base.CompleteHandler
                    public void onComplete() {
                        SelectCarScreen.SelectCarResult result = new SelectCarScreen.SelectCarResult();
                        result.setType(SelectCarScreen.SelectCarResultType.CANCELLED);
                        SelectCarStage.this.command.setSelectCarResult(result);
                        SelectCarStage.this.command.load();
                    }
                });
            }

            @Override // mobi.sr.game.ui.menu.SelectCarMenu.SelectCarMenuListener
            public void prevClicked() {
                int nextIndex = SelectCarStage.this.carIndex == 0 ? SelectCarStage.this.handles.size() - 1 : SelectCarStage.this.carIndex - 1;
                SelectCarStage.this.showCar(nextIndex);
            }

            @Override // mobi.sr.game.ui.menu.SelectCarMenu.SelectCarMenuListener
            public void nextClicked() {
                int nextIndex = SelectCarStage.this.carIndex == SelectCarStage.this.handles.size() + (-1) ? 0 : SelectCarStage.this.carIndex + 1;
                SelectCarStage.this.showCar(nextIndex);
            }

            @Override // mobi.sr.game.ui.menu.SelectCarMenu.SelectCarMenuListener
            public void selectClicked() {
                SelectCarStage.this.getCurrentMenu().hide(new CompleteHandler() { // from class: mobi.sr.game.stages.SelectCarStage.2.2
                    @Override // mobi.sr.game.ui.base.CompleteHandler
                    public void onComplete() {
                        SelectCarScreen.SelectCarResult result = new SelectCarScreen.SelectCarResult();
                        result.setType(SelectCarScreen.SelectCarResultType.SELECTED);
                        result.setCarHandle((CarHandle) SelectCarStage.this.handles.get(SelectCarStage.this.carIndex));
                        SelectCarStage.this.command.setSelectCarResult(result);
                        SelectCarStage.this.command.load();
                    }
                });
            }
        });
    }

    private void setupStage() {
        if (this.handles == null || this.handles.isEmpty()) {
            this.carIndex = -1;
            this.selectCarMenu.setVisibleControls(false);
        } else {
            this.selectCarMenu.setVisibleControls(true);
            this.selectCarMenu.getButtonNext().setVisible(this.handles.size() > 1);
            this.selectCarMenu.getButtonPrev().setVisible(this.handles.size() > 1);
            showCar(0);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showCar(int index) {
        this.carIndex = index;
        if (index == -1) {
            this.viewer.hideCar();
            return;
        }
        CarHandle handle = this.handles.get(index);
        if (handle.isUserCar()) {
            this.viewer.showCar(handle.getUserCar(), GarageGround.SHOW_CAR_POSITION);
            this.selectCarMenu.setUserCar(handle.getUserCar());
        } else if (handle.getBaseCar() != null) {
            this.viewer.showCar(handle.getBaseCar(), GarageGround.SHOW_CAR_POSITION);
            this.selectCarMenu.setBaseCar(handle.getBaseCar());
        } else {
            this.viewer.hideCar();
        }
    }

    @Override // mobi.sr.game.stages.SRStageBase
    public String getName() {
        return "selectCar";
    }

    @Override // mobi.sr.game.stages.GameStage, mobi.sr.game.stages.SRStageBase, mobi.square.lifecycle.StageBase
    public void onShow() {
        super.onShow();
        this.viewer.validate();
        this.selectCarMenu.validate();
        switchMenu(this.selectCarMenu);
        setupStage();
        float leftBorder = this.selectCarMenu.getLeftBorder();
        float rightBorder = this.selectCarMenu.getRightBorder();
        float actorX = (leftBorder + rightBorder) * 0.5f;
        float offsetX = (actorX / this.viewer.getWidth()) * this.viewer.getWorldCamera().getWorldWidth();
        this.viewer.cameraSetup(GarageGround.SHOW_CAR_POSITION.x - offsetX, -1.25f, this.viewer.getGround().getPrefCameraHeight());
        setTimesOfDay(this.timesOfDay);
    }

    @Override // mobi.sr.game.stages.GameStage, mobi.sr.game.stages.SRStageBase, com.badlogic.gdx.scenes.scene2d.Stage, com.badlogic.gdx.utils.Disposable
    public void dispose() {
        super.dispose();
        this.viewer.dispose();
        this.handles.clear();
    }

    public CarViewer getViewer() {
        return this.viewer;
    }
}
