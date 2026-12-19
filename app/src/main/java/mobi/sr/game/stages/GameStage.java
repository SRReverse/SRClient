package mobi.sr.game.stages;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Queue;
import com.google.protobuf.InvalidProtocolBufferException;
import mobi.square.common.exception.GameException;
import mobi.square.common.net.Pack;
import mobi.square.net.GdxPackListener;
import mobi.sr.bank.Bank;
import mobi.sr.bank.BankItem;
import mobi.sr.bank.BankPurchaseResult;
import mobi.sr.bank.ExchangeItem;
import mobi.sr.common.enums.UserType;
import mobi.sr.common.errors.Error;
import mobi.sr.game.SRGame;
import mobi.sr.game.SRKeymap;
import mobi.sr.game.SRParams;
import mobi.sr.game.graphics.DrawProfiler;
import mobi.sr.game.logic.CreateRaceResult;
import mobi.sr.game.logic.events.HeaderEvents;
import mobi.sr.game.logic.events.OnNewLevelEvent;
import mobi.sr.game.platform.v2.PlatformApiException;
import mobi.sr.game.platform.v2.bank.GdxBuyItemResultHandler;
import mobi.sr.game.platform.v2.bank.GdxGetBankResultHandler;
import mobi.sr.game.platform.v2.bank.IPlatformBankApi;
import mobi.sr.game.screens.ChallengeScreen;
import mobi.sr.game.screens.GarageScreen;
import mobi.sr.game.screens.LoadScreenCommand;
import mobi.sr.game.screens.LoginScreen;
import mobi.sr.game.screens.PaintScreen;
import mobi.sr.game.screens.RaceScreen;
import mobi.sr.game.screens.SRScreenBase;
import mobi.sr.game.statistics.Statistics;
import mobi.sr.game.ui.ConsoleButton;
import mobi.sr.game.ui.ConsoleWidget;
import mobi.sr.game.ui.ITimesOfDay;
import mobi.sr.game.ui.LevelUpWidget;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.FPS;
import mobi.sr.game.ui.header.BaseHeader;
import mobi.sr.game.ui.header.HeaderButtonType;
import mobi.sr.game.ui.help.TutorialManager;
import mobi.sr.game.ui.menu.BankMenu;
import mobi.sr.game.ui.menu.IMenuSwitcher;
import mobi.sr.game.ui.menu.MenuBase;
import mobi.sr.game.ui.menu.MenuSwitcher;
import mobi.sr.game.ui.menu.ProfileMenu;
import mobi.sr.game.ui.notify.NotificationCenter;
import mobi.sr.game.ui.wallet.WalletMenu;
import mobi.sr.game.ui.wallet.WalletSystemMenu;
import mobi.sr.game.ui.windows.ErrorWindow;
import mobi.sr.game.ui.windows.NotEnoughMoneyWindow;
import mobi.sr.game.ui.windows.OkWindow;
import mobi.sr.game.ui.windows.OkWindowBase;
import mobi.sr.game.ui.windows.RefuelWindow;
import mobi.sr.game.ui.windows.YesNoWindowBase;
import mobi.sr.game.utils.IActionResultHandler;
import mobi.sr.game.utils.SRUtils;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.chat.ChatMessage;
import mobi.sr.logic.chat.ChatRoomType;
import mobi.sr.logic.money.Money;
import mobi.sr.logic.money.Wallet;
import mobi.sr.logic.race.RaceResult;
import mobi.sr.logic.race.RaceType;
import mobi.sr.logic.race.StartParams;
import mobi.sr.logic.user.IUserListener;
import mobi.sr.logic.user.LevelUpAward;
import mobi.sr.logic.user.User;
import mobi.sr.logic.user.UserInfo;
import mobi.sr.logic.world.TimesOfDay;
import net.engio.mbassy.listener.Handler;

/* JADX INFO: loaded from: classes.dex */
public class GameStage extends SRStageBase implements ITimesOfDay, IMenuSwitcher, IUserListener {
    private Queue<LevelUpAward> awards;
    private BankMenu bankMenu;
    private BaseHeader baseHeader;
    private ConsoleWidget console;
    private ConsoleButton consoleButton;
    private Container container;
    private FPS fps;
    private Cell headerCell;
    private boolean isCanShowLevelUp;
    private boolean isEnableBank;
    private boolean isManuallySetTimeOfDay;
    private boolean isPlayMainMusic;
    private boolean isWaitDisconnect;
    private LevelUpWidget levelUpWidget;
    private MenuSwitcher menuSwitcher;
    private NotEnoughMoneyWindow notEnoughMoneyWindow;
    private NotificationCenter notificationCenter;
    private ProfileMenu profileMenu;
    private Table table;
    private TimesOfDay timesOfDay;
    private boolean waitLevelUpAnimation;
    private WalletMenu walletMenu;
    private WalletSystemMenu walletSystemMenu;
    private static final String TAG = GameStage.class.getSimpleName();

    public GameStage(SRScreenBase parent, boolean isEnableBank) {
        super(parent);
        TextureAtlas atlas = SRGame.getInstance().getAtlasCommon();
        this.isEnableBank = isEnableBank;
        this.isCanShowLevelUp = true;
        this.container = new Container();
        this.baseHeader = new BaseHeader();
        this.table = new Table();
        this.table.setFillParent(true);
        this.headerCell = this.table.add().growX().height(this.baseHeader.getHeight());
        this.headerCell.row();
        this.table.add(this.container).expand().fill();
        addActor(this.table);
        addActor(this.baseHeader);
        this.baseHeader.subscribe();
        this.fps = FPS.newInstance();
        this.fps.setVisible(false);
        this.fps.setTouchable(Touchable.disabled);
        Table table = new Table();
        table.setFillParent(true);
        table.top().left();
        table.add(this.fps);
        addActor(table);
        setShadingRegion(atlas.findRegion("shading"));
        this.notEnoughMoneyWindow = new NotEnoughMoneyWindow(this);
        addActor(this.notEnoughMoneyWindow);
        this.notificationCenter = new NotificationCenter(this);
        this.awards = new Queue<>();
        this.levelUpWidget = LevelUpWidget.newInstance();
        this.levelUpWidget.setFillParent(true);
        this.levelUpWidget.setVisible(false);
        addActor(this.levelUpWidget);
        this.waitLevelUpAnimation = false;
        this.isPlayMainMusic = true;
        this.menuSwitcher = new MenuSwitcher();
        this.bankMenu = new BankMenu(this);
        this.bankMenu.setFillParent(true);
        this.bankMenu.setVisible(false);
        addToContainer(this.bankMenu);
        this.walletMenu = new WalletMenu(this);
        this.walletMenu.setFillParent(true);
        this.walletMenu.setVisible(false);
        getContainer().addActor(this.walletMenu);
        this.walletSystemMenu = new WalletSystemMenu(this);
        this.walletSystemMenu.setFillParent(true);
        this.walletSystemMenu.setVisible(false);
        if (SRGame.getInstance().getUser().getInfo().getType() == UserType.ADMIN) {
            getContainer().addActor(this.walletSystemMenu);
        }
        this.profileMenu = new ProfileMenu(this);
        this.profileMenu.setFillParent(true);
        this.profileMenu.setVisible(false);
        addToContainer(this.profileMenu);
        this.isWaitDisconnect = false;
        addListeners();
        SRGame.getInstance().getGlobalBus().subscribe(this);
        Gdx.graphics.setContinuousRendering(true);
        setActionsRequestRendering(true);
    }

    private void addListeners() {
        addListener(new InputListener() { // from class: mobi.sr.game.stages.GameStage.1
            @Override // com.badlogic.gdx.scenes.scene2d.InputListener
            public boolean keyDown(final InputEvent event, int keycode) {
                switch (keycode) {
                    case 4:
                    case 131:
                        Gdx.app.postRunnable(new Runnable() { // from class: mobi.sr.game.stages.GameStage.1.1
                            @Override // java.lang.Runnable
                            public void run() {
                                if (TutorialManager.getInstance().isTutorialActive()) {
                                    TutorialManager.getInstance().endTutorial();
                                    event.stop();
                                } else if (GameStage.this.getHeader() != null && GameStage.this.getHeader().isBackButton() && !GameStage.this.isLoading()) {
                                    GameStage.this.post(new HeaderEvents.BackEvent());
                                }
                            }
                        });
                        return true;
                    case 68:
                    case 82:
                        return true;
                    case Input.Keys.F8 /* 251 */:
                        SRParams.setEnableFunction(SRParams.isEnableFunction() ? false : true);
                        return true;
                    case Input.Keys.F9 /* 252 */:
                        if (DrawProfiler.isEnable()) {
                            DrawProfiler.disable();
                            return true;
                        }
                        DrawProfiler.enable();
                        return true;
                    case Input.Keys.F10 /* 253 */:
                        SRParams.setShowFps(SRParams.isShowFps() ? false : true);
                        GameStage.this.fps.setVisible(SRParams.isShowFps());
                        return true;
                    default:
                        SRKeymap keymap = SRKeymap.getInstance();
                        if (keymap.isPressed(SRKeymap.ACTION_SHOW_PAINT_SCREEN)) {
                            Gdx.app.postRunnable(new Runnable() { // from class: mobi.sr.game.stages.GameStage.1.2
                                @Override // java.lang.Runnable
                                public void run() {
                                    SRGame.getInstance().loadScreen(new PaintScreen(GameStage.this.getGame(), 1, 2, 3, 1, 4));
                                }
                            });
                        } else if (keymap.isPressed(SRKeymap.ACTION_SHOW_TEST_RACE_SCREEN)) {
                            GarageScreen.LoadGarageScreenCommand command = new GarageScreen.LoadGarageScreenCommand(GameStage.this.getGame());
                            GameStage.this.startTestRace(command, RaceType.TEST402);
                        } else if (keymap.isPressed(SRKeymap.ACTION_SHOW_CHALLENGE_SCREEN)) {
                            Gdx.app.postRunnable(new Runnable() { // from class: mobi.sr.game.stages.GameStage.1.3
                                @Override // java.lang.Runnable
                                public void run() {
                                    GarageScreen.LoadGarageScreenCommand command2 = new GarageScreen.LoadGarageScreenCommand(GameStage.this.getGame());
                                    SRGame.getInstance().loadScreen(new ChallengeScreen(GameStage.this.getGame(), command2));
                                }
                            });
                        } else if (keymap.isPressed(SRKeymap.ACTION_SHOW_TUTORIAL)) {
                            TutorialManager.getInstance().start(GameStage.this.getName(), GameStage.this, true);
                        } else if (keymap.isPressed(SRKeymap.ACTION_SHOW_TUTORIAL_EDITOR)) {
                            TutorialManager.getInstance().edit(GameStage.this.getName(), GameStage.this);
                        } else if (keymap.isPressed(SRKeymap.ACTION_SHOW_ONLINE_RACE_SCREEN)) {
                            Gdx.app.postRunnable(new Runnable() { // from class: mobi.sr.game.stages.GameStage.1.4
                                @Override // java.lang.Runnable
                                public void run() {
                                    SRGame.getInstance().getController().createLobbyDirect(1057L);
                                }
                            });
                        } else if (keymap.isPressed(SRKeymap.ACTION_SEND_TEST_MESSAGE)) {
                            Gdx.app.postRunnable(new Runnable() { // from class: mobi.sr.game.stages.GameStage.1.5
                                @Override // java.lang.Runnable
                                public void run() {
                                    try {
                                        ChatRoomType t = ChatRoomType.PUBLIC;
                                        ChatMessage chatMessage = SRGame.getInstance().getController().createMessage("test");
                                        chatMessage.setFromUid(chatMessage.getFromUid() + 1);
                                        SRGame.getInstance().getController().sendChatMessage(t, chatMessage);
                                    } catch (GameException ge) {
                                        ge.printStackTrace();
                                    }
                                }
                            });
                        } else if (keymap.isPressed(SRKeymap.ACTION_SHOW_LVLUP_WIDGET)) {
                            GameStage.this.showlevelUpWidget();
                        }
                        return super.keyDown(event, keycode);
                }
            }
        });
        this.bankMenu.setListener(new BankMenu.BankMenuListener() { // from class: mobi.sr.game.stages.GameStage.3
            @Override // mobi.sr.game.ui.menu.MenuBase.AbstractMenuBaseListener, mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onPreShow() {
                super.onPreShow();
                GameStage.this.getHeader().hideAllButtons();
                GameStage.this.getHeader().showButton(HeaderButtonType.BACK);
                GameStage.this.getHeader().showButton(HeaderButtonType.LEVEL);
                GameStage.this.getHeader().showButton(HeaderButtonType.CURRENCY);
                GameStage.this.getHeader().showCurrency();
            }

            @Override // mobi.sr.game.ui.menu.BankMenu.BankMenuListener
            public void buyClicked(BankItem bankItem) {
                GameStage.this.buy(bankItem);
            }

            @Override // mobi.sr.game.ui.menu.BankMenu.BankMenuListener
            public void exchangeClicked(ExchangeItem exchangeItem) {
                GameStage.this.showLoading(null);
                SRGame.getInstance().getController().exchange(exchangeItem, new GdxPackListener() { // from class: mobi.sr.game.stages.GameStage.3.1
                    @Override // mobi.square.net.IGdxPackListener
                    public void onReceive(Pack pack) {
                        GameStage.this.hideLoading();
                        if (!pack.isError()) {
                            try {
                                SRGame.getInstance().getController().handleExchange(pack);
                                GameStage.this.bankMenu.updateExchangeBlock();
                            } catch (GameException ex) {
                                GameStage.this.handleGameException(ex);
                            }
                        }
                    }
                });
            }

            @Override // mobi.sr.game.ui.menu.BankMenu.BankMenuListener
            public void operationsClicked() {
                GameStage.this.showLoading(null);
                SRGame.getInstance().getController().loadWallet(SRGame.getInstance().getUser().getId(), null, 50, new GdxPackListener() { // from class: mobi.sr.game.stages.GameStage.3.2
                    @Override // mobi.square.net.IGdxPackListener
                    public void onReceive(Pack pack) {
                        GameStage.this.hideLoading();
                        if (!pack.isError()) {
                            try {
                                Wallet wallet = SRGame.getInstance().getController().handleWalletResponse(pack);
                                GameStage.this.walletMenu.updateWallet(wallet);
                                GameStage.this.switchMenu(GameStage.this.walletMenu);
                            } catch (InvalidProtocolBufferException ex) {
                                GameStage.this.handleException(ex);
                            } catch (GameException ex2) {
                                GameStage.this.handleGameException(ex2);
                            }
                        }
                    }
                });
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.AbstractMenuBaseListener, mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onHide() {
                super.onHide();
                GameStage.this.getHeader().showButtons();
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.AbstractMenuBaseListener, mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void backClicked() {
                GameStage.this.switchLastMenu();
            }
        });
        this.walletMenu.setListener(new WalletMenu.WalletMenuListener() { // from class: mobi.sr.game.stages.GameStage.4
            @Override // mobi.sr.game.ui.wallet.WalletMenu.WalletMenuListener
            public void loadNextTransactions(long uid, Long transactionId) {
                GameStage.this.showLoading(null);
                SRGame.getInstance().getController().loadWallet(uid, transactionId, 50, new GdxPackListener() { // from class: mobi.sr.game.stages.GameStage.4.1
                    @Override // mobi.square.net.IGdxPackListener
                    public void onReceive(Pack pack) {
                        GameStage.this.hideLoading();
                        if (!pack.isError()) {
                            try {
                                Wallet wallet = SRGame.getInstance().getController().handleWalletResponse(pack);
                                GameStage.this.walletMenu.updateWallet(wallet);
                            } catch (InvalidProtocolBufferException ex) {
                                GameStage.this.handleException(ex);
                            } catch (GameException ex2) {
                                GameStage.this.handleGameException(ex2);
                            }
                        }
                    }
                });
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void backClicked() {
                GameStage.this.switchLastMenu();
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onShow() {
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onHide() {
                GameStage.this.walletMenu.dispose();
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onPreShow() {
            }
        });
        this.walletSystemMenu.setListener(new WalletSystemMenu.WalletSystemMenuListener() { // from class: mobi.sr.game.stages.GameStage.5
            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void backClicked() {
                GameStage.this.switchLastMenu();
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onShow() {
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onHide() {
                GameStage.this.walletSystemMenu.dispose();
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onPreShow() {
            }
        });
        this.profileMenu.setListener(new ProfileMenu.ProfileMenuListener() { // from class: mobi.sr.game.stages.GameStage.6
            @Override // mobi.sr.game.ui.menu.MenuBase.AbstractMenuBaseListener, mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onPreShow() {
                GameStage.this.getHeader().hideAllButtons();
                GameStage.this.getHeader().showButton(HeaderButtonType.BACK);
            }

            @Override // mobi.sr.game.ui.menu.ProfileMenu.ProfileMenuListener
            public void logoutClicked() {
                GameStage.this.showLoading(SRGame.getInstance().getBaseString("L_LOADING_WIDGET_LOGOUT"));
                SRGame.getInstance().getPlatformApi().logoutAll();
                GameStage.this.isWaitDisconnect = true;
                SRGame.getInstance().getConnector().disconnect();
            }

            @Override // mobi.sr.game.ui.menu.ProfileMenu.ProfileMenuListener
            public void closeClicked() {
                GameStage.this.switchLastMenu();
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.AbstractMenuBaseListener, mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void backClicked() {
                GameStage.this.switchLastMenu();
            }
        });
        this.notEnoughMoneyWindow.setListener(new NotEnoughMoneyWindow.NotEnoughMoneyWindowListener() { // from class: mobi.sr.game.stages.GameStage.7
            @Override // mobi.sr.game.ui.windows.WindowBase.WindowBaseListener
            public void closeClicked() {
                GameStage.this.notEnoughMoneyWindow.hide();
            }

            @Override // mobi.sr.game.ui.windows.YesNoWindowBase.YesNoWindowListener
            public void yesClicked() {
                GameStage.this.notEnoughMoneyWindow.hide();
                GameStage.this.switchBankMenu();
            }

            @Override // mobi.sr.game.ui.windows.YesNoWindowBase.YesNoWindowListener
            public void noClicked() {
                GameStage.this.notEnoughMoneyWindow.hide();
            }
        });
    }

    protected void startTestRace(final LoadScreenCommand command, RaceType type) {
        final UserCar userCar = SRGame.getInstance().getUser().getGarage().getCurrentCar();
        final StartParams params = new StartParams();
        params.setType(type);
        params.setUserSig(userCar.getSig());
        try {
            showLoading(null);
            SRGame.getInstance().getController().createRace(params, new GdxPackListener() { // from class: mobi.sr.game.stages.GameStage.8
                @Override // mobi.square.net.IGdxPackListener
                public void onReceive(Pack pack) {
                    GameStage.this.hideLoading();
                    if (!pack.isError()) {
                        try {
                            CreateRaceResult result = SRGame.getInstance().getController().handleCreateRace(params, pack);
                            RaceScreen screen = new RaceScreen(GameStage.this.getGame(), result.getParams().getType(), result.getTrack(), userCar, result.getEnemy(), command);
                            SRGame.getInstance().loadScreen(screen);
                        } catch (GameException e) {
                            GameStage.this.handleGameException(e);
                        }
                    }
                }
            });
        } catch (GameException e) {
            hideLoading();
            handleGameException(e);
        }
    }

    @Override // mobi.sr.game.stages.SRStageBase, com.badlogic.gdx.scenes.scene2d.Stage
    public void act(float delta) {
        super.act(delta);
        if (this.isCanShowLevelUp && this.awards.size > 0 && !this.waitLevelUpAnimation) {
            LevelUpAward award = this.awards.first();
            int level = SRGame.getInstance().getUser().getLevel();
            if (level >= award.getLevel()) {
                this.awards.removeFirst();
                this.waitLevelUpAnimation = true;
                this.levelUpWidget.toFront();
                this.levelUpWidget.setVisible(true);
                this.levelUpWidget.play(new CompleteHandler() { // from class: mobi.sr.game.stages.GameStage.9
                    @Override // mobi.sr.game.ui.base.CompleteHandler
                    public void onComplete() {
                        GameStage.this.levelUpWidget.setVisible(false);
                        GameStage.this.waitLevelUpAnimation = false;
                    }
                }, award);
            }
        }
    }

    public void showlevelUpWidget() {
        LevelUpAward award = LevelUpAward.newFakeInstance();
        this.levelUpWidget.toFront();
        this.levelUpWidget.setVisible(true);
        this.levelUpWidget.play(new CompleteHandler() { // from class: mobi.sr.game.stages.GameStage.10
            @Override // mobi.sr.game.ui.base.CompleteHandler
            public void onComplete() {
                GameStage.this.levelUpWidget.setVisible(false);
                GameStage.this.waitLevelUpAnimation = false;
            }
        }, award);
    }

    @Override // mobi.sr.game.stages.SRStageBase, mobi.square.lifecycle.StageBase
    public void onShow() {
        super.onShow();
        this.baseHeader.show();
        this.baseHeader.updateHeader();
        User user = SRGame.getInstance().getUser();
        this.notificationCenter.addListeners(user);
        validate();
        this.levelUpWidget.validateChildren();
        if (this.isPlayMainMusic) {
            SRGame.getInstance().switchMusicMain();
        }
        if (!this.isManuallySetTimeOfDay) {
            setTimesOfDay(user.getWorld().getCurrentDayState());
        }
    }

    @Override // mobi.square.lifecycle.StageBase
    public void onHide() {
        super.onHide();
        SRGame.getInstance().getUser();
        this.notificationCenter.removeListeners();
    }

    @Override // mobi.sr.game.stages.SRStageBase, com.badlogic.gdx.scenes.scene2d.Stage, com.badlogic.gdx.utils.Disposable
    public void dispose() {
        TutorialManager.getInstance().endTutorial();
        TutorialManager.getInstance().endEdit();
        super.dispose();
        this.bankMenu.dispose();
        this.profileMenu.dispose();
        this.baseHeader.dispose();
        SRGame.getInstance().getGlobalBus().unsubscribe(this);
    }

    @Override // mobi.square.lifecycle.StageBase
    public void onResize() {
        super.onResize();
    }

    public void onChangeTimeOfDay(TimesOfDay timesOfDay) {
    }

    public void validate() {
        this.table.validate();
    }

    @Override // mobi.sr.game.stages.SRStageBase, mobi.square.net.IGdxConnectionListener
    public void onError(Exception e) {
        if (!this.isWaitDisconnect) {
            super.onError(e);
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // mobi.sr.game.stages.SRStageBase, mobi.square.net.IGdxConnectionListener
    public void onDisconnected() {
        super.onDisconnected();
        if (this.isWaitDisconnect) {
            this.isWaitDisconnect = false;
            SRGame.getInstance().loadScreen(new LoginScreen(getGame()));
            return;
        }
        final ErrorWindow errorWindow = new ErrorWindow();
        errorWindow.setVisible(false);
        errorWindow.setErrorMessage(SRGame.getInstance().getError(Error.DISCONNECTED));
        errorWindow.setListener(new ErrorWindow.ErrorWindowListener() { // from class: mobi.sr.game.stages.GameStage.11
            @Override // mobi.sr.game.ui.windows.WindowBase.WindowBaseListener
            public void closeClicked() {
                errorWindow.hide(new CompleteHandler() { // from class: mobi.sr.game.stages.GameStage.11.1
                    @Override // mobi.sr.game.ui.base.CompleteHandler
                    public void onComplete() {
                        errorWindow.remove();
                        SRGame.getInstance().unloadCurrentScreen();
                        SRGame.getInstance().loadGame();
                    }
                });
            }
        });
        addActor(errorWindow);
        errorWindow.show();
    }

    @Override // mobi.sr.logic.user.IUserListener
    public void onLevelUp(LevelUpAward award) {
        if (award != null) {
            Gdx.app.debug(TAG, "LevelUpAward enqueued");
            this.awards.addLast(award);
        } else {
            Gdx.app.debug(TAG, "LevelUpAward is null");
        }
    }

    @Override // mobi.sr.logic.user.IUserListener
    public void onChatRace(UserInfo info, RaceResult result) {
        if (this.notificationCenter != null) {
            this.notificationCenter.onChatRace(info, result);
        }
    }

    public void showNotEnoughMoney(Money price) {
        if (SRUtils.moneyIsNotEnoughDollar(price)) {
            this.notEnoughMoneyWindow.show();
        }
    }

    @Override // mobi.sr.game.stages.SRStageBase
    public void handlePostError(Exception ex) {
    }

    @Override // mobi.sr.game.stages.SRStageBase
    public void handlePostError(GameException ex) {
    }

    @Override // mobi.sr.game.stages.SRStageBase
    public void handlePostCriticalError(Exception ex) {
        SRGame.getInstance().loadScreen(new LoginScreen(getGame()));
    }

    @Override // mobi.sr.game.stages.SRStageBase
    public void handlePostCriticalError(GameException ex) {
        SRGame.getInstance().loadScreen(new LoginScreen(getGame()));
    }

    public void showConsole() {
        this.console.show();
    }

    public void hideConsole() {
        this.console.hide();
    }

    public boolean isConsoleShown() {
        return this.console.isShown();
    }

    public MenuBase getCurrentMenu() {
        return this.menuSwitcher.getCurrentMenu();
    }

    public int getStackedMenuCount() {
        return this.menuSwitcher.getStackedMenuCount();
    }

    public MenuBase getMenu(int index) {
        return this.menuSwitcher.getMenu(index);
    }

    @Override // mobi.sr.game.ui.menu.IMenuSwitcher
    public void switchMenu(MenuBase menu) {
        this.menuSwitcher.switchMenu(menu);
    }

    @Override // mobi.sr.game.ui.menu.IMenuSwitcher
    public void switchLastMenu() {
        this.menuSwitcher.switchLastMenu();
    }

    public void switchLastMenu(int count) {
        this.menuSwitcher.switchLastMenu(count);
    }

    public void switchLastMenu(CompleteHandler handler) {
        this.menuSwitcher.switchLastMenu(handler);
    }

    public void switchBankMenu() {
        if (this.isEnableBank && getCurrentMenu() != this.bankMenu) {
            showLoading(SRGame.getInstance().getBaseString("L_LOADING_WIDGET_OPEN_BANK"));
            IPlatformBankApi platformBankApi = SRGame.getInstance().getPlatformApi().getIPlatformBankApi();
            platformBankApi.getBank(new GdxGetBankResultHandler(new IActionResultHandler<Bank, PlatformApiException>() { // from class: mobi.sr.game.stages.GameStage.12
                @Override // mobi.sr.game.utils.IActionResultHandler
                public void onSuccess(Bank result) {
                    GameStage.this.hideLoading();
                    GameStage.this.bankMenu.setBank(result);
                    if (GameStage.this.getCurrentMenu() == GameStage.this.profileMenu) {
                        GameStage.this.replaceMenu(GameStage.this.bankMenu);
                    } else {
                        GameStage.this.switchMenu(GameStage.this.bankMenu);
                    }
                }

                @Override // mobi.sr.game.utils.IActionResultHandler
                public void onFailure(PlatformApiException error) {
                    GameStage.this.hideLoading();
                    if (!error.isServerError()) {
                        final ErrorWindow errorWindow = new ErrorWindow();
                        errorWindow.setErrorMessage((Throwable) error);
                        errorWindow.setListener(new ErrorWindow.ErrorWindowListener() { // from class: mobi.sr.game.stages.GameStage.12.1
                            @Override // mobi.sr.game.ui.windows.WindowBase.WindowBaseListener
                            public void closeClicked() {
                                errorWindow.hide();
                            }
                        });
                        errorWindow.setVisible(false);
                        GameStage.this.addActor(errorWindow);
                        errorWindow.show();
                    }
                }

                @Override // mobi.sr.game.utils.IActionResultHandler
                public void onCancel() {
                    GameStage.this.hideLoading();
                }
            }));
        }
    }

    public void switchSystemMenu() {
        if (this.isEnableBank && getCurrentMenu() != this.walletSystemMenu && SRGame.getInstance().getUser().getInfo().getType() == UserType.ADMIN) {
            switchMenu(this.walletSystemMenu);
        }
    }

    public void switchProfileMenu() {
        if (getCurrentMenu() != this.profileMenu) {
            if (getCurrentMenu() == this.bankMenu) {
                replaceMenu(this.profileMenu);
            } else {
                switchMenu(this.profileMenu);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void buy(BankItem bankItem) {
        showLoading(SRGame.getInstance().getBaseString("L_LOADING_WIDGET_BUY_IN_BANK"));
        IPlatformBankApi platformBankApi = SRGame.getInstance().getPlatformApi().getIPlatformBankApi();
        platformBankApi.buyItem(bankItem, new GdxBuyItemResultHandler(new IActionResultHandler<BankPurchaseResult, PlatformApiException>() { // from class: mobi.sr.game.stages.GameStage.13
            @Override // mobi.sr.game.utils.IActionResultHandler
            public void onSuccess(BankPurchaseResult result) {
                GameStage.this.hideLoading();
            }

            @Override // mobi.sr.game.utils.IActionResultHandler
            public void onFailure(PlatformApiException error) {
                GameStage.this.hideLoading();
                if (!error.isServerError()) {
                    final ErrorWindow errorWindow = new ErrorWindow();
                    errorWindow.setErrorMessage((Throwable) error);
                    errorWindow.setListener(new ErrorWindow.ErrorWindowListener() { // from class: mobi.sr.game.stages.GameStage.13.1
                        @Override // mobi.sr.game.ui.windows.WindowBase.WindowBaseListener
                        public void closeClicked() {
                            errorWindow.hide();
                        }
                    });
                    errorWindow.setVisible(false);
                    GameStage.this.addActor(errorWindow);
                    errorWindow.show();
                }
            }

            @Override // mobi.sr.game.utils.IActionResultHandler
            public void onCancel() {
                GameStage.this.hideLoading();
            }
        }));
    }

    public void replaceMenu(MenuBase menu) {
        this.menuSwitcher.replaceMenu(menu);
    }

    public BaseHeader getHeader() {
        return this.baseHeader;
    }

    public void hideHeader() {
        this.headerCell.height(0.0f);
        this.baseHeader.dispose();
        this.baseHeader.remove();
        this.bankMenu.dispose();
        this.bankMenu.remove();
        this.profileMenu.dispose();
        this.profileMenu.remove();
        this.walletMenu.dispose();
        this.walletMenu.remove();
        this.walletSystemMenu.dispose();
        this.walletSystemMenu.remove();
    }

    public Container getContainer() {
        return this.container;
    }

    public boolean isWaitLevelUp() {
        return this.awards.size > 0 || this.waitLevelUpAnimation;
    }

    public void setCanShowLevelUp(boolean isCanShowLevelUp) {
        this.isCanShowLevelUp = isCanShowLevelUp;
    }

    public void setEnabledChatNotify(boolean isEnabledChatNotify) {
        this.notificationCenter.setEnabledChatNotify(isEnabledChatNotify);
    }

    public void setEnabledMailNotify(boolean isEnabledMailNotify) {
        this.notificationCenter.setEnabledMailNotify(isEnabledMailNotify);
    }

    public void setManuallySetTimeOfDay(boolean isManuallySetTimeOfDay) {
        this.isManuallySetTimeOfDay = isManuallySetTimeOfDay;
    }

    @Override // mobi.sr.game.ui.ITimesOfDay
    public final TimesOfDay getTimesOfDay() {
        return this.timesOfDay;
    }

    @Override // mobi.sr.game.ui.ITimesOfDay
    public final void setTimesOfDay(TimesOfDay timesOfDay) {
        this.timesOfDay = timesOfDay;
        onChangeTimeOfDay(timesOfDay);
    }

    public void setPlayMainMusic(boolean isPlayMainMusic) {
        this.isPlayMainMusic = isPlayMainMusic;
    }

    public void addToContainer(Actor actor) {
        this.container.addActor(actor);
    }

    public void showInfoWindow(String message) {
        showInfoWindow(SRGame.getInstance().getBaseString("L_APP_TITLE"), message);
    }

    public void showInfoWindow(String title, String message) {
        final OkWindow okWindow = new OkWindow(title, message);
        okWindow.setAutoRemove(true);
        okWindow.setAutoHide(false);
        okWindow.setListener(new OkWindowBase.OkWindowListener() { // from class: mobi.sr.game.stages.GameStage.14
            @Override // mobi.sr.game.ui.windows.OkWindowBase.OkWindowListener
            public void okClicked() {
                okWindow.hide();
            }

            @Override // mobi.sr.game.ui.windows.WindowBase.WindowBaseListener
            public void closeClicked() {
                okWindow.hide();
            }
        });
        handle(null);
        okWindow.showInStage(this);
    }

    @Handler
    public void onSettngsEvent(HeaderEvents.SettingsEvent even) {
        if (getCurrentMenu() == this.profileMenu) {
            switchLastMenu();
        } else {
            getHeader().showButton(HeaderButtonType.BACK);
            switchProfileMenu();
        }
    }

    @Handler
    public void onBankEvent(HeaderEvents.BankEvent event) {
        if (getCurrentMenu() == this.bankMenu) {
            switchLastMenu();
        } else {
            getHeader().showButton(HeaderButtonType.BACK);
            switchBankMenu();
        }
    }

    @Handler
    public void onGarageEvent(HeaderEvents.GarageEvent event) {
        try {
            if (SRGame.getInstance().getUser() != null && SRGame.getInstance().getUser().getGarage().getCurrentCar() != null) {
                SRGame.getInstance().getUser().getGarage().getCurrentCar().getPaint().removeWrapper();
            }
        } catch (Exception e) {
            Statistics.onError(e);
        }
        SRGame.getInstance().loadScreen(new GarageScreen(SRGame.getInstance()));
    }

    @Handler
    public void onFuelEvent(HeaderEvents.FuelEvent event) {
        final RefuelWindow refuelWindow = RefuelWindow.newInstance(SRGame.getInstance().getUser());
        refuelWindow.setAutoHide(false);
        refuelWindow.setAutoRemove(true);
        refuelWindow.setListener(new YesNoWindowBase.YesNoWindowListener() { // from class: mobi.sr.game.stages.GameStage.15
            @Override // mobi.sr.game.ui.windows.YesNoWindowBase.YesNoWindowListener
            public void yesClicked() {
                refuelWindow.hide();
                User user = SRGame.getInstance().getUser();
                if (!user.getMoney().checkMoney(user.getTimersAndCounters().getRefuelCost())) {
                    if (GameStage.this.getCurrentMenu() != GameStage.this.bankMenu) {
                        GameStage.this.switchBankMenu();
                    }
                } else {
                    try {
                        SRGame.getInstance().getController().refuel();
                    } catch (GameException e) {
                        GameStage.this.handleGameException(e);
                    }
                }
            }

            @Override // mobi.sr.game.ui.windows.YesNoWindowBase.YesNoWindowListener
            public void noClicked() {
                refuelWindow.hide();
            }

            @Override // mobi.sr.game.ui.windows.WindowBase.WindowBaseListener
            public void closeClicked() {
                refuelWindow.hide();
            }
        });
        refuelWindow.showInStage(this);
    }

    public void onNewLevel(int newLevel) {
        this.profileMenu.onNewLevel(newLevel);
    }

    @Handler
    public void onNewLevelEvent(OnNewLevelEvent event) {
        LevelUpAward award = event.getAward();
        onLevelUp(award);
    }
}
