package mobi.sr.game.stages;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import java.util.Collection;
import java.util.List;
import mobi.square.common.exception.GameException;
import mobi.square.common.net.Pack;
import mobi.square.net.GdxPackListener;
import mobi.sr.game.SRGame;
import mobi.sr.game.ground.GarageGround;
import mobi.sr.game.logic.GameController;
import mobi.sr.game.res.SRSounds;
import mobi.sr.game.screens.MapScreen;
import mobi.sr.game.screens.PaintScreen;
import mobi.sr.game.screens.SRScreenBase;
import mobi.sr.game.statistics.Statistics;
import mobi.sr.game.ui.MoneyWidget;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.header.HeaderButtonType;
import mobi.sr.game.ui.menu.ShopMenu;
import mobi.sr.game.ui.viewer.GarageViewerBase;
import mobi.sr.game.ui.windows.YesNoWindowBase;
import mobi.sr.game.utils.SRUtils;
import mobi.sr.game.world.WorldManager;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.base.BaseCar;
import mobi.sr.logic.money.Money;
import mobi.sr.logic.shop.Shop;
import mobi.sr.logic.user.User;
import mobi.sr.logic.world.TimesOfDay;

/* JADX INFO: loaded from: classes3.dex */
public class ShopStage extends GameStage {
    public static final int LEVELS_SHOW = 80;
    private List<BaseCar> cars;
    private ConfirmWindow confirmWindow;
    private int index;
    private boolean isFirstStart;
    private int shopIndex;
    private ShopMenu shopMenu;
    private TimesOfDay timesOfDay;
    private GarageViewerBase viewer;

    public ShopStage(SRScreenBase parent, TimesOfDay timesOfDay, int shopIndex, boolean isFirstStart) {
        super(parent, true);
        this.timesOfDay = timesOfDay;
        this.shopIndex = shopIndex;
        this.isFirstStart = isFirstStart;
        setManuallySetTimeOfDay(true);
        GarageViewerBase.GarageViewerBaseConfig config = new GarageViewerBase.GarageViewerBaseConfig();
        config.timesOfDay = timesOfDay;
        this.viewer = new GarageViewerBase(config);
        this.viewer.setFillParent(true);
        getContainer().addActor(this.viewer);
        this.shopMenu = new ShopMenu(this, isFirstStart);
        this.shopMenu.setFillParent(true);
        this.shopMenu.setVisible(false);
        getContainer().addActor(this.shopMenu);
        this.cars = null;
        this.index = -1;
        addListeners();
        this.confirmWindow = new ConfirmWindow();
        addActor(this.confirmWindow);
        Gdx.graphics.setContinuousRendering(false);
        WorldManager.getInstance().setRenderFps(10.0f);
        setupHeaderButtons(isFirstStart);
    }

    private void setupHeaderButtons(boolean firstStart) {
        getHeader().hideAllButtons();
        if (firstStart) {
            getHeader().showButton(HeaderButtonType.CURRENCY);
            return;
        }
        getHeader().showButton(HeaderButtonType.BACK);
        getHeader().showButton(HeaderButtonType.GARAGE);
        getHeader().showButton(HeaderButtonType.CURRENCY);
        getHeader().showButton(HeaderButtonType.BANK);
    }

    private void addListeners() {
        this.shopMenu.setListener(new ShopMenu.ShopViewerListener() { // from class: mobi.sr.game.stages.ShopStage.1
            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void backClicked() {
                ShopStage.this.shopMenu.hide(new CompleteHandler() { // from class: mobi.sr.game.stages.ShopStage.1.1
                    @Override // mobi.sr.game.ui.base.CompleteHandler
                    public void onComplete() {
                        SRGame.getInstance().loadScreen(new MapScreen(ShopStage.this.getGame()));
                    }
                });
            }

            @Override // mobi.sr.game.ui.menu.ShopMenu.ShopViewerListener
            public void prevClicked() {
                if (ShopStage.this.cars != null && ShopStage.this.cars.size() > 1) {
                    if (ShopStage.this.index == 0) {
                        ShopStage.this.setCurrentCar(ShopStage.this.cars.size() - 1);
                    } else {
                        ShopStage.this.setCurrentCar(ShopStage.this.index - 1);
                    }
                }
            }

            @Override // mobi.sr.game.ui.menu.ShopMenu.ShopViewerListener
            public void nextClicked() {
                if (ShopStage.this.cars != null && ShopStage.this.cars.size() > 1) {
                    if (ShopStage.this.index == ShopStage.this.cars.size() - 1) {
                        ShopStage.this.setCurrentCar(0);
                    } else {
                        ShopStage.this.setCurrentCar(ShopStage.this.index + 1);
                    }
                }
            }

            @Override // mobi.sr.game.ui.menu.ShopMenu.ShopViewerListener
            public void buyClicked() {
                ShopStage.this.buyClicked();
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onShow() {
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onHide() {
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onPreShow() {
                ShopStage.this.getHeader().showCurrency();
            }
        });
    }

    @Override // mobi.sr.game.stages.SRStageBase
    protected float getSleepTime() {
        return 5.0f;
    }

    @Override // mobi.sr.game.stages.SRStageBase
    public String getName() {
        return "shop";
    }

    @Override // mobi.sr.game.stages.GameStage, mobi.sr.game.stages.SRStageBase, mobi.square.lifecycle.StageBase
    public void onShow() {
        super.onShow();
        GameController controller = SRGame.getInstance().getController();
        List<BaseCar> cars = Shop.getInstance().getCars(this.shopIndex, SRGame.getInstance().getUser().getLevel() + 80);
        setCars(cars);
        this.viewer.validate();
        this.shopMenu.validate();
        float leftBorder = this.shopMenu.getBorderLeft();
        float rightBorder = this.shopMenu.getBorderRight();
        float actorX = (leftBorder + rightBorder) * 0.5f;
        float offsetX = (actorX / this.viewer.getWidth()) * this.viewer.getWorldCamera().getWorldWidth();
        this.viewer.cameraSetup(GarageGround.SHOW_CAR_POSITION.x - offsetX, -1.25f, this.viewer.getGround().getPrefCameraHeight());
        switchMenu(this.shopMenu);
        controller.addObserver(this.shopMenu);
        setTimesOfDay(this.timesOfDay);
    }

    @Override // mobi.sr.game.stages.GameStage, mobi.square.lifecycle.StageBase
    public void onHide() {
        super.onHide();
        GameController controller = SRGame.getInstance().getController();
        controller.removeObserver(this.shopMenu);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void buyCar() {
        BaseCar baseCar = this.cars.get(this.index);
        Collection<UserCar> carList = SRGame.getInstance().getUser().getGarage().getCars().values();
        for (UserCar userCar : carList) {
            if (userCar.getBaseId() == baseCar.getBaseId()) {
                showInfoWindow(SRGame.getInstance().getString("L_THIS_CAR_ALRADY_BYED", new Object[0]));
                return;
            }
        }
        GameController controller = SRGame.getInstance().getController();
        Statistics.buyCar(SRGame.getInstance().getUser(), baseCar);
        showLoading(SRGame.getInstance().getBaseString("L_LOADING_WIDGET_BUY_CAR"));
        try {
            controller.buyCar(baseCar.getBaseId(), Color.WHITE.toIntBits(), new AnonymousClass2(controller));
        } catch (GameException ex) {
            hideLoading();
            handleGameException(ex);
        }
    }

    /* JADX INFO: renamed from: mobi.sr.game.stages.ShopStage$2, reason: invalid class name */
    class AnonymousClass2 extends GdxPackListener {
        final /* synthetic */ GameController val$controller;

        AnonymousClass2(GameController gameController) {
            this.val$controller = gameController;
        }

        @Override // mobi.square.net.IGdxPackListener
        public void onReceive(Pack pack) {
            ShopStage.this.hideLoading();
            if (!pack.isError()) {
                try {
                    this.val$controller.handleBuyCar(pack);
                    ShopStage.this.shopMenu.hide(new CompleteHandler() { // from class: mobi.sr.game.stages.ShopStage.2.1
                        @Override // mobi.sr.game.ui.base.CompleteHandler
                        public void onComplete() {
                            ShopStage.this.addAction(Actions.delay(0.45f, Actions.run(new Runnable() { // from class: mobi.sr.game.stages.ShopStage.2.1.1
                                @Override // java.lang.Runnable
                                public void run() {
                                    PaintScreen screen = new PaintScreen(ShopStage.this.getGame());
                                    screen.setFirstStart(ShopStage.this.isFirstStart);
                                    SRGame.getInstance().loadScreen(screen);
                                }
                            })));
                        }
                    });
                } catch (GameException ex) {
                    ShopStage.this.handleGameException(ex);
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void buyClicked() {
        User user = SRGame.getInstance().getUser();
        BaseCar baseCar = this.cars.get(this.index);
        if (user.getMoney().checkMoney(baseCar.getPrice())) {
            this.confirmWindow.setBaseCar(baseCar);
            this.confirmWindow.setListener(new YesNoWindowBase.YesNoWindowListener() { // from class: mobi.sr.game.stages.ShopStage.3
                @Override // mobi.sr.game.ui.windows.WindowBase.WindowBaseListener
                public void closeClicked() {
                }

                @Override // mobi.sr.game.ui.windows.YesNoWindowBase.YesNoWindowListener
                public void yesClicked() {
                    ShopStage.this.confirmWindow.hide(new CompleteHandler() { // from class: mobi.sr.game.stages.ShopStage.3.1
                        @Override // mobi.sr.game.ui.base.CompleteHandler
                        public void onComplete() {
                            ShopStage.this.buyCar();
                        }
                    });
                }

                @Override // mobi.sr.game.ui.windows.YesNoWindowBase.YesNoWindowListener
                public void noClicked() {
                    ShopStage.this.confirmWindow.hide();
                }
            });
            this.confirmWindow.show();
        } else if (SRUtils.moneyIsNotEnoughDollar(baseCar.getPrice())) {
            showNotEnoughMoney(baseCar.getPrice());
        }
    }

    @Override // mobi.sr.game.stages.GameStage, mobi.sr.game.stages.SRStageBase, com.badlogic.gdx.scenes.scene2d.Stage, com.badlogic.gdx.utils.Disposable
    public void dispose() {
        super.dispose();
        this.viewer.dispose();
    }

    public void setCars(List<BaseCar> cars) {
        if (cars == null) {
            throw new IllegalArgumentException("cars cannot be null");
        }
        this.cars = cars;
        if (this.cars.size() > 0) {
            if (this.cars.size() == 1) {
                this.shopMenu.getButtonPrev().setVisible(false);
                this.shopMenu.getButtonNext().setVisible(false);
            } else {
                this.shopMenu.getButtonPrev().setVisible(true);
                this.shopMenu.getButtonNext().setVisible(true);
            }
            setCurrentCar(0);
            return;
        }
        this.shopMenu.getButtonPrev().setVisible(false);
        this.shopMenu.getButtonNext().setVisible(false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setCurrentCar(int index) {
        this.index = index;
        BaseCar car = this.cars.get(index);
        this.shopMenu.setCarInfo(car);
        this.viewer.showCar(car, GarageGround.SHOW_CAR_POSITION);
    }

    public GarageViewerBase getViewer() {
        return this.viewer;
    }

    public static class ConfirmWindow extends YesNoWindowBase {
        private BaseCar baseCar;
        private AdaptiveLabel message1;
        private AdaptiveLabel message2;
        private AdaptiveLabel message3;
        private MoneyWidget price;

        public ConfirmWindow() {
            super(SRGame.getInstance().getString("L_SHOP_STAGE_CONFIRM_TITLE", new Object[0]));
            DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
            getButtonYes().setSoundClick(SRGame.getInstance().getSound(SRSounds.BUY));
            AdaptiveLabel.AdaptiveLabelStyle styleMessage = new AdaptiveLabel.AdaptiveLabelStyle();
            styleMessage.font = fontTahoma;
            styleMessage.fontColor = Color.WHITE;
            styleMessage.fontSize = 36.0f;
            this.message1 = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_SHOP_STAGE_CONFIRM_MSG_1", new Object[0]), styleMessage);
            this.message2 = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_SHOP_STAGE_CONFIRM_MSG_2", new Object[0]), styleMessage);
            this.message3 = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_SHOP_STAGE_CONFIRM_MSG_3", new Object[0]), styleMessage);
            MoneyWidget.MoneyWidgetStyle stylePrice = MoneyWidget.MoneyWidgetStyle.newFlatDefault();
            stylePrice.font = fontTahoma;
            stylePrice.fontSize = 36.0f;
            this.price = MoneyWidget.newInstance(stylePrice, true);
            Table body = getBody();
            body.add(this.message1).colspan(3).row();
            body.add(this.message2).right().expandX();
            body.add(this.price);
            body.add(this.message3).left().expandX();
        }

        public BaseCar getUserCar() {
            return this.baseCar;
        }

        public void setBaseCar(BaseCar baseCar) {
            this.baseCar = baseCar;
            if (this.baseCar != null) {
                this.message1.setFormatText(SRGame.getInstance().getString("L_SHOP_STAGE_CONFIRM_MSG_1", new Object[0]), SRGame.getInstance().getCarName(baseCar.getBaseId()));
                this.price.setPrice(baseCar.getPrice());
            } else {
                this.message1.setFormatText(SRGame.getInstance().getString("L_SHOP_STAGE_CONFIRM_MSG_1", new Object[0]), "null");
                this.price.setPrice(Money.EMPTY);
            }
        }
    }
}
