package mobi.sr.game.stages;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.Timer;
import mobi.square.common.exception.GameException;
import mobi.square.common.net.Pack;
import mobi.square.net.GdxPackListener;
import mobi.sr.game.SRGame;
import mobi.sr.game.logic.CreateRaceResult;
import mobi.sr.game.screens.GarageScreen;
import mobi.sr.game.screens.RaceScreen;
import mobi.sr.game.screens.SRScreenBase;
import mobi.sr.game.screens.TournamentScreen;
import mobi.sr.game.ui.header.HeaderButtonType;
import mobi.sr.game.ui.menu.tournament.TournamentEnemyMenu;
import mobi.sr.game.ui.menu.tournament.TournamentGetTryesMenu;
import mobi.sr.game.ui.menu.tournament.TournamentInfoMenu;
import mobi.sr.game.ui.menu.tournament.TournamentListMenu;
import mobi.sr.game.ui.menu.tournament.TournamentTopMenu;
import mobi.sr.game.ui.notify.events.OnTournamentEvent;
import mobi.sr.game.ui.tournament.TournamentWidget;
import mobi.sr.game.ui.viewer.EnemyViewer;
import mobi.sr.game.world.WorldManager;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.race.RaceType;
import mobi.sr.logic.race.StartParams;
import mobi.sr.logic.race.enemies.Enemy;
import mobi.sr.logic.tournament.ITournamentListener;
import mobi.sr.logic.tournament.Tournament;
import mobi.sr.logic.tournament.TournamentStatus;
import mobi.sr.logic.tournament.UserTournament;
import mobi.sr.logic.tournament.UserTournaments;
import mobi.sr.logic.world.TimesOfDay;
import net.engio.mbassy.listener.Handler;

/* JADX INFO: loaded from: classes.dex */
public class TournamentStage extends GameStage implements ITournamentListener {
    private TournamentEnemyMenu tournamentEnemyMenu;
    private TournamentGetTryesMenu tournamentGetTryesMenu;
    private long tournamentId;
    private TournamentInfoMenu tournamentInfoMenu;
    private TournamentListMenu tournamentListMenu;
    private TournamentScreen.LoadTournamentScreenCommand.TournamentMenu tournamentMenu;
    private TournamentTopMenu tournamentTopMenu;
    private EnemyViewer viewer;
    private static final String TAG = TournamentStage.class.getSimpleName();

    public TournamentStage(SRScreenBase parent, TimesOfDay timesOfDay) {
        super(parent, true);
        setManuallySetTimeOfDay(true);
        setTimesOfDay(timesOfDay);
        EnemyViewer.EnemyViewerConfig config = new EnemyViewer.EnemyViewerConfig();
        config.raceType = RaceType.TOURNAMENT;
        config.timesOfDay = timesOfDay;
        this.viewer = new EnemyViewer(config);
        this.viewer.setFillParent(true);
        addToContainer(this.viewer);
        this.tournamentListMenu = new TournamentListMenu(this);
        this.tournamentListMenu.setVisible(false);
        this.tournamentListMenu.setFillParent(true);
        addToContainer(this.tournamentListMenu);
        this.tournamentInfoMenu = new TournamentInfoMenu(this);
        this.tournamentInfoMenu.setVisible(false);
        this.tournamentInfoMenu.setFillParent(true);
        addToContainer(this.tournamentInfoMenu);
        this.tournamentEnemyMenu = new TournamentEnemyMenu(this);
        this.tournamentEnemyMenu.setVisible(false);
        this.tournamentEnemyMenu.setFillParent(true);
        addToContainer(this.tournamentEnemyMenu);
        this.tournamentGetTryesMenu = new TournamentGetTryesMenu(this);
        this.tournamentGetTryesMenu.setVisible(false);
        this.tournamentGetTryesMenu.setFillParent(true);
        addToContainer(this.tournamentGetTryesMenu);
        this.tournamentTopMenu = new TournamentTopMenu(this);
        this.tournamentTopMenu.setVisible(false);
        this.tournamentTopMenu.setFillParent(true);
        addToContainer(this.tournamentTopMenu);
        addListeners();
        schedule(new Timer.Task() { // from class: mobi.sr.game.stages.TournamentStage.1
            @Override // com.badlogic.gdx.utils.Timer.Task, java.lang.Runnable
            public void run() {
                Gdx.graphics.setContinuousRendering(false);
                TournamentStage.this.setActionsRequestRendering(false);
                WorldManager.getInstance().setRenderFps(20.0f);
            }
        }, 10.0f);
        setupHeaderButtons();
        SRGame.getInstance().getGlobalBus().subscribe(this);
    }

    protected void setupHeaderButtons() {
        getHeader().hideAllButtons();
        getHeader().showButton(HeaderButtonType.BACK);
        getHeader().showButton(HeaderButtonType.HP, true);
        getHeader().showButton(HeaderButtonType.CAR_CLASS, true);
        getHeader().showButton(HeaderButtonType.FUEL);
    }

    private void addListeners() {
        this.viewer.setListener(new EnemyViewer.EnemyViewerListener() { // from class: mobi.sr.game.stages.TournamentStage.2
            @Override // mobi.sr.game.ui.viewer.EnemyViewer.EnemyViewerListener
            public void enemyClicked(Enemy enemy) {
                final UserTournament userTournament;
                if (enemy != null && (userTournament = TournamentStage.this.tournamentEnemyMenu.getUserTournament()) != null) {
                    final StartParams params = new StartParams();
                    params.setEnemyId(enemy.getId());
                    params.setEnemySig(enemy.getCar().getSig());
                    params.setTournamentId(userTournament.getTournamentId());
                    params.setType(RaceType.TOURNAMENT);
                    params.setUserSig(SRGame.getInstance().getUser().getGarage().getCurrentCar().getSig());
                    try {
                        TournamentStage.this.showLoading(null);
                        SRGame.getInstance().getController().createRace(params, new GdxPackListener() { // from class: mobi.sr.game.stages.TournamentStage.2.1
                            @Override // mobi.square.net.IGdxPackListener
                            public void onReceive(Pack pack) {
                                TournamentStage.this.hideLoading();
                                if (!pack.isError()) {
                                    try {
                                        UserCar userCar = SRGame.getInstance().getUser().getGarage().getCurrentCar();
                                        CreateRaceResult result = SRGame.getInstance().getController().handleCreateRace(params, pack);
                                        TournamentScreen.LoadTournamentScreenCommand command = new TournamentScreen.LoadTournamentScreenCommand(TournamentStage.this.getGame());
                                        command.setTournamentMenu(TournamentScreen.LoadTournamentScreenCommand.TournamentMenu.ENEMY);
                                        command.setTournamentId(userTournament.getTournamentId());
                                        RaceScreen screen = new RaceScreen(TournamentStage.this.getGame(), RaceType.TOURNAMENT, result.getTrack(), userCar, result.getEnemy(), command);
                                        screen.setTournamentId(userTournament.getTournamentId());
                                        SRGame.getInstance().loadScreen(screen);
                                    } catch (GameException ex) {
                                        TournamentStage.this.handleGameException(ex);
                                    }
                                }
                            }
                        });
                    } catch (GameException ex) {
                        TournamentStage.this.handleGameException(ex);
                    }
                }
            }
        });
        this.tournamentListMenu.setListener(new TournamentListMenu.TournamentListMenuListener() { // from class: mobi.sr.game.stages.TournamentStage.3
            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onShow() {
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onPreShow() {
                TournamentStage.this.setupHeaderButtons();
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onHide() {
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void backClicked() {
                SRGame.getInstance().loadScreen(new GarageScreen(TournamentStage.this.getGame()));
            }

            @Override // mobi.sr.game.ui.menu.tournament.TournamentListMenu.TournamentListMenuListener
            public void moreInfoClicked(TournamentWidget sender) {
                Tournament tournament = sender.getTournament();
                if (tournament != null) {
                    if (tournament.getStatus() == TournamentStatus.SCHEDULED) {
                        TournamentStage.this.tournamentInfoMenu.setTournament(tournament);
                        TournamentStage.this.switchMenu(TournamentStage.this.tournamentInfoMenu);
                        return;
                    }
                    if (tournament.getStatus() == TournamentStatus.IN_PROGRESS) {
                        UserTournament userTournament = sender.getUserTournament();
                        if (userTournament != null && !userTournament.isRegistered() && userTournament.isCanRegister(SRGame.getInstance().getUser())) {
                            TournamentStage.this.tournamentInfoMenu.setUserTournament(userTournament);
                            TournamentStage.this.switchMenu(TournamentStage.this.tournamentInfoMenu);
                            return;
                        }
                        return;
                    }
                    if (tournament.getStatus() == TournamentStatus.FINISHED) {
                        TournamentStage.this.tournamentTopMenu.setTournament(tournament);
                        TournamentStage.this.switchMenu(TournamentStage.this.tournamentTopMenu);
                    }
                }
            }

            @Override // mobi.sr.game.ui.menu.tournament.TournamentListMenu.TournamentListMenuListener
            public void continueClicked(TournamentWidget sender) {
                UserTournament userTournament = sender.getUserTournament();
                if (userTournament != null) {
                    if (userTournament.isLost()) {
                        TournamentStage.this.tournamentGetTryesMenu.setUserTournament(userTournament);
                        TournamentStage.this.switchMenu(TournamentStage.this.tournamentGetTryesMenu);
                    } else {
                        TournamentStage.this.tournamentEnemyMenu.setUserTournament(userTournament);
                        TournamentStage.this.switchMenu(TournamentStage.this.tournamentEnemyMenu);
                    }
                }
            }
        });
        this.tournamentInfoMenu.setListener(new TournamentInfoMenu.TournamentInfoMenuListener() { // from class: mobi.sr.game.stages.TournamentStage.4
            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onShow() {
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onPreShow() {
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onHide() {
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void backClicked() {
                TournamentStage.this.switchLastMenu();
            }

            @Override // mobi.sr.game.ui.menu.tournament.TournamentInfoMenu.TournamentInfoMenuListener
            public void registerClicked() {
                final UserTournament userTournament = TournamentStage.this.tournamentInfoMenu.getUserTournament();
                if (userTournament != null && !userTournament.isRegistered() && userTournament.isCanRegister(SRGame.getInstance().getUser())) {
                    try {
                        TournamentStage.this.showLoading(SRGame.getInstance().getBaseString("L_LOADING_WIDGET_REGISTRATION"));
                        SRGame.getInstance().getController().registerInTournament(userTournament.getTournamentId(), new GdxPackListener() { // from class: mobi.sr.game.stages.TournamentStage.4.1
                            @Override // mobi.square.net.IGdxPackListener
                            public void onReceive(Pack pack) {
                                TournamentStage.this.hideLoading();
                                if (!pack.isError()) {
                                    try {
                                        SRGame.getInstance().getController().handleRegisterInTournament(userTournament.getTournamentId(), pack);
                                        TournamentStage.this.tournamentEnemyMenu.setUserTournament(userTournament);
                                        TournamentStage.this.replaceMenu(TournamentStage.this.tournamentEnemyMenu);
                                    } catch (GameException ex) {
                                        TournamentStage.this.handleGameException(ex);
                                    }
                                }
                            }
                        });
                    } catch (GameException ex) {
                        TournamentStage.this.handleGameException(ex);
                    }
                }
            }

            @Override // mobi.sr.game.ui.menu.tournament.TournamentInfoMenu.TournamentInfoMenuListener
            public void tournamentFinished(Tournament tournament) {
                TournamentStage.this.tournamentTopMenu.setTournament(tournament);
                TournamentStage.this.replaceMenu(TournamentStage.this.tournamentTopMenu);
            }
        });
        this.tournamentEnemyMenu.setListener(new TournamentEnemyMenu.TournamentEnemyMenuListener() { // from class: mobi.sr.game.stages.TournamentStage.5
            private boolean waitUpdate = false;

            @Override // mobi.sr.game.ui.menu.MenuBase.AbstractMenuBaseListener, mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onShow() {
                UserTournament userTournament = TournamentStage.this.tournamentEnemyMenu.getUserTournament();
                TournamentStage.this.showEnemy(userTournament != null ? userTournament.getEnemy() : null);
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.AbstractMenuBaseListener, mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onHide() {
                TournamentStage.this.hideEnemy();
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.AbstractMenuBaseListener, mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void backClicked() {
                if (TournamentStage.this.getStackedMenuCount() == 1) {
                    TournamentStage.this.replaceMenu(TournamentStage.this.tournamentListMenu);
                } else {
                    TournamentStage.this.switchLastMenu();
                }
            }

            @Override // mobi.sr.game.ui.menu.tournament.TournamentEnemyMenu.TournamentEnemyMenuListener
            public void updateClicked() {
                update(true);
            }

            @Override // mobi.sr.game.ui.menu.tournament.TournamentEnemyMenu.TournamentEnemyMenuListener
            public void rulesClicked() {
                TournamentStage.this.tournamentInfoMenu.setUserTournament(TournamentStage.this.tournamentEnemyMenu.getUserTournament());
                TournamentStage.this.switchMenu(TournamentStage.this.tournamentInfoMenu);
            }

            @Override // mobi.sr.game.ui.menu.tournament.TournamentEnemyMenu.TournamentEnemyMenuListener
            public void autoUpdateTick() {
                update(false);
            }

            private void update(final boolean showLoading) {
                if (!this.waitUpdate) {
                    this.waitUpdate = true;
                    if (showLoading) {
                        TournamentStage.this.showLoading(null);
                    }
                    final UserTournament userTournament = TournamentStage.this.tournamentEnemyMenu.getUserTournament();
                    try {
                        SRGame.getInstance().getController().getTournamentEnemy(userTournament.getTournamentId(), new GdxPackListener() { // from class: mobi.sr.game.stages.TournamentStage.5.1
                            @Override // mobi.square.net.IGdxPackListener
                            public void onReceive(Pack pack) {
                                AnonymousClass5.this.waitUpdate = false;
                                if (showLoading) {
                                    TournamentStage.this.hideLoading();
                                }
                                if (!pack.isError()) {
                                    try {
                                        Enemy enemy = SRGame.getInstance().getController().handleGetTournamentEnemy(userTournament.getTournamentId(), pack);
                                        TournamentStage.this.showEnemy(enemy);
                                        TournamentStage.this.tournamentEnemyMenu.updateMenu();
                                    } catch (GameException ex) {
                                        TournamentStage.this.handleGameException(ex);
                                    }
                                }
                            }
                        });
                    } catch (GameException ex) {
                        TournamentStage.this.handleGameException(ex);
                        this.waitUpdate = false;
                    }
                }
            }

            @Override // mobi.sr.game.ui.menu.tournament.TournamentEnemyMenu.TournamentEnemyMenuListener
            public void tournamentFinished(Tournament tournament) {
                TournamentStage.this.tournamentTopMenu.setTournament(tournament);
                TournamentStage.this.replaceMenu(TournamentStage.this.tournamentTopMenu);
            }
        });
        this.tournamentGetTryesMenu.setListener(new TournamentGetTryesMenu.TournamentGetTryesMenuListener() { // from class: mobi.sr.game.stages.TournamentStage.6
            @Override // mobi.sr.game.ui.menu.tournament.TournamentGetTryesMenu.TournamentGetTryesMenuListener
            public void takeClicked() {
                UserTournament userTournament = TournamentStage.this.tournamentGetTryesMenu.getUserTournament();
                try {
                    SRGame.getInstance().getController().buyTournamentTry(userTournament.getTournamentId());
                    TournamentStage.this.tournamentEnemyMenu.setUserTournament(userTournament);
                    TournamentStage.this.replaceMenu(TournamentStage.this.tournamentEnemyMenu);
                } catch (GameException ex) {
                    TournamentStage.this.handleGameException(ex);
                }
            }

            @Override // mobi.sr.game.ui.menu.tournament.TournamentGetTryesMenu.TournamentGetTryesMenuListener
            public void refuseClicked() {
                if (TournamentStage.this.getStackedMenuCount() == 1) {
                    TournamentStage.this.replaceMenu(TournamentStage.this.tournamentListMenu);
                } else {
                    TournamentStage.this.switchLastMenu();
                }
            }

            @Override // mobi.sr.game.ui.menu.tournament.TournamentGetTryesMenu.TournamentGetTryesMenuListener
            public void okClicked() {
                if (TournamentStage.this.getStackedMenuCount() == 1) {
                    TournamentStage.this.replaceMenu(TournamentStage.this.tournamentListMenu);
                } else {
                    TournamentStage.this.switchLastMenu();
                }
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.AbstractMenuBaseListener, mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void backClicked() {
                if (TournamentStage.this.getStackedMenuCount() == 1) {
                    TournamentStage.this.replaceMenu(TournamentStage.this.tournamentListMenu);
                } else {
                    TournamentStage.this.switchLastMenu();
                }
            }

            @Override // mobi.sr.game.ui.menu.tournament.TournamentGetTryesMenu.TournamentGetTryesMenuListener
            public void tournamentFinished(Tournament tournament) {
                TournamentStage.this.tournamentTopMenu.setTournament(tournament);
                TournamentStage.this.replaceMenu(TournamentStage.this.tournamentTopMenu);
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.AbstractMenuBaseListener, mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onPreShow() {
                TournamentStage.this.getHeader().showButton(HeaderButtonType.CURRENCY);
                TournamentStage.this.getHeader().showButton(HeaderButtonType.BANK);
                TournamentStage.this.getHeader().showCurrency();
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.AbstractMenuBaseListener, mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onHide() {
                TournamentStage.this.getHeader().hideButton(HeaderButtonType.CURRENCY);
                TournamentStage.this.getHeader().hideButton(HeaderButtonType.BANK);
                TournamentStage.this.getHeader().showButtons();
            }
        });
        this.tournamentTopMenu.setListener(new TournamentTopMenu.TournamentTopMenuListener() { // from class: mobi.sr.game.stages.TournamentStage.7
            @Override // mobi.sr.game.ui.menu.MenuBase.AbstractMenuBaseListener, mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onPreShow() {
                TournamentStage.this.getHeader().hideButton(HeaderButtonType.FUEL);
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.AbstractMenuBaseListener, mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void backClicked() {
                if (TournamentStage.this.getStackedMenuCount() == 1) {
                    TournamentStage.this.replaceMenu(TournamentStage.this.tournamentListMenu);
                } else {
                    TournamentStage.this.switchLastMenu();
                }
            }
        });
    }

    public void showEnemy(Enemy enemy) {
        this.viewer.showEnemy(enemy);
    }

    public void hideEnemy() {
        this.viewer.hideEnemies();
    }

    @Override // mobi.sr.game.stages.SRStageBase
    public String getName() {
        return "tournament";
    }

    @Override // mobi.sr.game.stages.GameStage, mobi.sr.game.stages.SRStageBase, mobi.square.lifecycle.StageBase
    public void onShow() {
        super.onShow();
        UserTournaments tournaments = SRGame.getInstance().getUser().getTournaments();
        if (this.tournamentMenu == TournamentScreen.LoadTournamentScreenCommand.TournamentMenu.LIST) {
            switchMenu(this.tournamentListMenu);
            return;
        }
        if (this.tournamentMenu == TournamentScreen.LoadTournamentScreenCommand.TournamentMenu.ENEMY) {
            UserTournament userTournament = this.tournamentId != -1 ? tournaments.getTournament(this.tournamentId) : null;
            if (userTournament != null) {
                if (userTournament.isLost()) {
                    this.tournamentGetTryesMenu.setUserTournament(userTournament);
                    switchMenu(this.tournamentGetTryesMenu);
                    return;
                } else {
                    this.tournamentEnemyMenu.setUserTournament(userTournament);
                    switchMenu(this.tournamentEnemyMenu);
                    return;
                }
            }
            switchMenu(this.tournamentListMenu);
        }
    }

    @Override // mobi.sr.game.stages.GameStage, mobi.square.lifecycle.StageBase
    public void onHide() {
        super.onHide();
        SRGame.getInstance().getUser().getTournaments();
    }

    @Override // mobi.sr.game.stages.GameStage, mobi.sr.game.stages.SRStageBase, com.badlogic.gdx.scenes.scene2d.Stage, com.badlogic.gdx.utils.Disposable
    public void dispose() {
        super.dispose();
        this.viewer.dispose();
        this.tournamentTopMenu.dispose();
        this.tournamentListMenu.dispose();
        this.tournamentInfoMenu.dispose();
        this.tournamentEnemyMenu.dispose();
        this.tournamentGetTryesMenu.dispose();
        SRGame.getInstance().getGlobalBus().unsubscribe(this);
    }

    @Override // mobi.sr.logic.tournament.ITournamentListener
    public void onTournamentStart(Tournament tournament) {
        Gdx.app.debug(TAG, "onTournamentStart");
    }

    @Override // mobi.sr.logic.tournament.ITournamentListener
    public void onTournamentFinish(Tournament tournament) {
        Gdx.app.debug(TAG, "onTournamentFinish");
    }

    @Override // mobi.sr.logic.tournament.ITournamentListener
    public void onTournamentSchedule(Tournament tournament) {
        Gdx.app.debug(TAG, "onTournamentSchedule");
    }

    public TournamentScreen.LoadTournamentScreenCommand.TournamentMenu getTournamentMenu() {
        return this.tournamentMenu;
    }

    public void setTournamentMenu(TournamentScreen.LoadTournamentScreenCommand.TournamentMenu tournamentMenu) {
        this.tournamentMenu = tournamentMenu;
    }

    public long getTournamentId() {
        return this.tournamentId;
    }

    public void setTournamentId(long tournamentId) {
        this.tournamentId = tournamentId;
    }

    @Handler
    public void onTournamentScheduleEvent(OnTournamentEvent.OnTournamentScheduleEvent event) {
        Gdx.app.debug(TAG, "onTournamentSchedule");
    }

    @Handler
    public void onTournamentStartEvent(OnTournamentEvent.OnTournamentScheduleEvent event) {
        Gdx.app.debug(TAG, "onTournamentStart");
    }

    @Handler
    public void onTournamentFinishEvent(OnTournamentEvent.OnTournamentScheduleEvent event) {
        Gdx.app.debug(TAG, "onTournamentFinish");
    }
}
