package mobi.sr.game.stages;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.Timer;
import java.util.ArrayList;
import java.util.List;
import mobi.square.common.exception.GameException;
import mobi.sr.game.SRGame;
import mobi.sr.game.ground.GarageGround;
import mobi.sr.game.screens.MapScreen;
import mobi.sr.game.screens.SRScreenBase;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.header.HeaderButtonType;
import mobi.sr.game.ui.menu.SaleMenu;
import mobi.sr.game.ui.viewer.SaleViewer;
import mobi.sr.game.world.WorldManager;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.garage.Garage;
import mobi.sr.logic.world.TimesOfDay;

/* JADX INFO: loaded from: classes3.dex */
public class SaleStage extends GameStage {
    private int carIndex;
    private List<UserCar> cars;
    private SaleMenu saleMenu;
    private TimesOfDay timesOfDay;
    private SaleViewer viewer;

    public SaleStage(SRScreenBase parent, TimesOfDay timesOfDay) {
        super(parent, true);
        this.timesOfDay = timesOfDay;
        setManuallySetTimeOfDay(true);
        SaleViewer.SaleViewerConfig config = new SaleViewer.SaleViewerConfig();
        config.timesOfDay = timesOfDay;
        this.viewer = new SaleViewer(config);
        this.viewer.setFillParent(true);
        addToContainer(this.viewer);
        this.saleMenu = new SaleMenu(this);
        this.saleMenu.setFillParent(true);
        this.saleMenu.setVisible(false);
        addToContainer(this.saleMenu);
        this.cars = new ArrayList();
        addListeners();
        schedule(new Timer.Task() { // from class: mobi.sr.game.stages.SaleStage.1
            @Override // com.badlogic.gdx.utils.Timer.Task, java.lang.Runnable
            public void run() {
                Gdx.graphics.setContinuousRendering(false);
                WorldManager.getInstance().setRenderFps(10.0f);
            }
        }, 10.0f);
        setupHeaderButtons();
    }

    private void setupHeaderButtons() {
        getHeader().hideAllButtons();
        getHeader().showButton(HeaderButtonType.BACK);
        getHeader().showButton(HeaderButtonType.GARAGE);
        getHeader().showButton(HeaderButtonType.CURRENCY);
        getHeader().showCurrency();
    }

    private void addListeners() {
        this.saleMenu.setListener(new SaleMenu.SaleViewerListener() { // from class: mobi.sr.game.stages.SaleStage.2
            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onShow() {
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onPreShow() {
                SaleStage.this.getHeader().showCurrency();
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onHide() {
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void backClicked() {
                SaleStage.this.getCurrentMenu().hide(new CompleteHandler() { // from class: mobi.sr.game.stages.SaleStage.2.1
                    @Override // mobi.sr.game.ui.base.CompleteHandler
                    public void onComplete() {
                        SRGame.getInstance().loadScreen(new MapScreen(SaleStage.this.getGame()));
                    }
                });
            }

            @Override // mobi.sr.game.ui.menu.SaleMenu.SaleViewerListener
            public void prevClicked() {
                int nextIndex = SaleStage.this.carIndex == 0 ? SaleStage.this.cars.size() - 1 : SaleStage.this.carIndex - 1;
                SaleStage.this.showCar(nextIndex);
            }

            @Override // mobi.sr.game.ui.menu.SaleMenu.SaleViewerListener
            public void nextClicked() {
                int nextIndex = SaleStage.this.carIndex == SaleStage.this.cars.size() + (-1) ? 0 : SaleStage.this.carIndex + 1;
                SaleStage.this.showCar(nextIndex);
            }

            @Override // mobi.sr.game.ui.menu.SaleMenu.SaleViewerListener
            public void saleClicked() {
                SaleStage.this.saleClicked();
            }
        });
    }

    private void loadCars() {
        Garage garage = SRGame.getInstance().getUser().getGarage();
        this.cars.clear();
        this.cars.addAll(garage.getCars().values());
        if (this.cars.isEmpty()) {
            this.saleMenu.setVisibleControls(false);
            return;
        }
        this.saleMenu.setVisibleControls(true);
        this.saleMenu.getButtonNext().setVisible(this.cars.size() > 1);
        this.saleMenu.getButtonPrev().setVisible(this.cars.size() > 1);
        int carIndex = this.cars.indexOf(garage.getCurrentCar());
        showCar(carIndex);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void saleClicked() {
        if (this.carIndex != -1) {
            try {
                UserCar userCar = this.cars.get(this.carIndex);
                SRGame.getInstance().getController().sellCar(userCar.getId());
                this.cars.remove(this.carIndex);
                this.saleMenu.getButtonNext().setVisible(this.cars.size() > 1);
                this.saleMenu.getButtonPrev().setVisible(this.cars.size() > 1);
                if (this.cars.isEmpty()) {
                    this.saleMenu.setVisibleControls(false);
                    showCar(-1);
                } else {
                    int nextIndex = this.carIndex < this.cars.size() + (-1) ? this.carIndex + 1 : 0;
                    showCar(nextIndex);
                }
            } catch (GameException ex) {
                handleGameException(ex);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showCar(int index) {
        this.carIndex = index;
        if (index == -1) {
            this.viewer.hideCar();
            return;
        }
        UserCar userCar = this.cars.get(index);
        this.viewer.showCar(userCar, GarageGround.SHOW_CAR_POSITION);
        this.saleMenu.setUserCar(userCar);
    }

    @Override // mobi.sr.game.stages.SRStageBase
    public String getName() {
        return "sale";
    }

    @Override // mobi.sr.game.stages.GameStage, mobi.sr.game.stages.SRStageBase, mobi.square.lifecycle.StageBase
    public void onShow() {
        super.onShow();
        this.viewer.validate();
        this.saleMenu.validate();
        switchMenu(this.saleMenu);
        loadCars();
        float leftBorder = this.saleMenu.getLeftBorder();
        float rightBorder = this.saleMenu.getRightBorder();
        float actorX = (leftBorder + rightBorder) * 0.5f;
        float offsetX = (actorX / this.viewer.getWidth()) * this.viewer.getWorldCamera().getWorldWidth();
        this.viewer.cameraSetup(GarageGround.SHOW_CAR_POSITION.x - offsetX, -1.25f, this.viewer.getGround().getPrefCameraHeight());
        setTimesOfDay(this.timesOfDay);
    }

    public SaleViewer getViewer() {
        return this.viewer;
    }

    @Override // mobi.sr.game.stages.GameStage, mobi.sr.game.stages.SRStageBase, com.badlogic.gdx.scenes.scene2d.Stage, com.badlogic.gdx.utils.Disposable
    public void dispose() {
        super.dispose();
        this.viewer.dispose();
    }
}
