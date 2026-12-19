package mobi.sr.game.stages;

import com.badlogic.gdx.Gdx;
import mobi.square.common.exception.GameException;
import mobi.square.common.net.Pack;
import mobi.square.net.GdxPackListener;
import mobi.sr.game.SRGame;
import mobi.sr.game.logic.CarHandle;
import mobi.sr.game.logic.CreateRaceResult;
import mobi.sr.game.screens.ChallengeScreen;
import mobi.sr.game.screens.GarageScreen;
import mobi.sr.game.screens.LoadScreenCommand;
import mobi.sr.game.screens.RaceScreen;
import mobi.sr.game.screens.SRScreenBase;
import mobi.sr.game.screens.SelectCarScreen;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.header.HeaderButtonType;
import mobi.sr.game.ui.menu.challenge.ChallengeListMenu;
import mobi.sr.game.ui.menu.challenge.ChallengeTrackInfoMenu;
import mobi.sr.game.ui.menu.challenge.ChallengeTrackListMenu;
import mobi.sr.game.ui.viewer.EnemyViewer;
import mobi.sr.game.world.WorldManager;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.challenge.ChallengeItem;
import mobi.sr.logic.challenge.ChallengeTrack;
import mobi.sr.logic.race.RaceType;
import mobi.sr.logic.race.StartParams;
import mobi.sr.logic.world.TimesOfDay;

/* JADX INFO: loaded from: classes3.dex */
public class ChallengeStage extends GameStage {
    private ChallengeListMenu challengeListMenu;
    private ChallengeTrackInfoMenu challengeTrackInfoMenu;
    private ChallengeTrackListMenu challengeTrackListMenu;
    private ChallengeScreen.ChallengeScreenParams params;
    private EnemyViewer viewer;

    public ChallengeStage(SRScreenBase parent, TimesOfDay timesOfDay, ChallengeScreen.ChallengeScreenParams params) {
        super(parent, true);
        setManuallySetTimeOfDay(true);
        setTimesOfDay(timesOfDay);
        this.params = params;
        EnemyViewer.EnemyViewerConfig config = new EnemyViewer.EnemyViewerConfig();
        config.raceType = RaceType.RACE;
        config.timesOfDay = timesOfDay;
        this.viewer = new EnemyViewer(config);
        this.viewer.setFillParent(true);
        addToContainer(this.viewer);
        this.challengeListMenu = new ChallengeListMenu(this);
        this.challengeListMenu.setFillParent(true);
        this.challengeListMenu.setVisible(false);
        addToContainer(this.challengeListMenu);
        this.challengeTrackListMenu = new ChallengeTrackListMenu(this);
        this.challengeTrackListMenu.setFillParent(true);
        this.challengeTrackListMenu.setVisible(false);
        addToContainer(this.challengeTrackListMenu);
        this.challengeTrackInfoMenu = new ChallengeTrackInfoMenu(this);
        this.challengeTrackInfoMenu.setFillParent(true);
        this.challengeTrackInfoMenu.setVisible(false);
        addToContainer(this.challengeTrackInfoMenu);
        addListeners();
        Gdx.graphics.setContinuousRendering(false);
        WorldManager.getInstance().setRenderFps(20.0f);
        setupHeaderButtons();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setupHeaderButtons() {
        getHeader().hideAllButtons();
        getHeader().showButton(HeaderButtonType.BACK);
    }

    private void addListeners() {
        this.challengeListMenu.setListener(new ChallengeListMenu.ChallengeListMenuListener() { // from class: mobi.sr.game.stages.ChallengeStage.1
            @Override // mobi.sr.game.ui.menu.MenuBase.AbstractMenuBaseListener, mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onPreShow() {
                ChallengeStage.this.setupHeaderButtons();
            }

            @Override // mobi.sr.game.ui.menu.challenge.ChallengeListMenu.ChallengeListMenuListener
            public void challengeClicked(ChallengeItem challengeItem) {
                ChallengeStage.this.challengeTrackListMenu.setChallengeItem(challengeItem);
                ChallengeStage.this.switchMenu(ChallengeStage.this.challengeTrackListMenu);
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.AbstractMenuBaseListener, mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void backClicked() {
                ChallengeStage.this.switchLastMenu(new CompleteHandler() { // from class: mobi.sr.game.stages.ChallengeStage.1.1
                    @Override // mobi.sr.game.ui.base.CompleteHandler
                    public void onComplete() {
                        if (ChallengeStage.this.params != null && ChallengeStage.this.params.getPrevious() != null) {
                            ChallengeStage.this.params.getPrevious().load();
                        } else {
                            SRGame.getInstance().loadScreen(new GarageScreen(ChallengeStage.this.getGame()));
                        }
                    }
                });
            }
        });
        this.challengeTrackListMenu.setListener(new ChallengeTrackListMenu.ChallengeTrackListMenuListener() { // from class: mobi.sr.game.stages.ChallengeStage.2
            @Override // mobi.sr.game.ui.menu.MenuBase.AbstractMenuBaseListener, mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onPreShow() {
                ChallengeStage.this.getHeader().hideAllButtons();
                ChallengeStage.this.getHeader().showButton(HeaderButtonType.BACK);
                ChallengeStage.this.getHeader().showButton(HeaderButtonType.GARAGE);
            }

            @Override // mobi.sr.game.ui.menu.challenge.ChallengeTrackListMenu.ChallengeTrackListMenuListener
            public void challengeTackClicked(ChallengeTrack challengeTrack) {
                ChallengeStage.this.challengeTrackInfoMenu.setChallengeTrack(challengeTrack);
                ChallengeStage.this.switchMenu(ChallengeStage.this.challengeTrackInfoMenu);
            }

            @Override // mobi.sr.game.ui.menu.challenge.ChallengeTrackListMenu.ChallengeTrackListMenuListener
            public void unactiveChallengeItem() {
                if (ChallengeStage.this.getStackedMenuCount() <= 1) {
                    ChallengeStage.this.replaceMenu(ChallengeStage.this.challengeListMenu);
                } else {
                    ChallengeStage.this.switchLastMenu();
                }
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.AbstractMenuBaseListener, mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void backClicked() {
                if (ChallengeStage.this.getStackedMenuCount() <= 1) {
                    ChallengeStage.this.replaceMenu(ChallengeStage.this.challengeListMenu);
                } else {
                    ChallengeStage.this.switchLastMenu();
                }
            }
        });
        this.challengeTrackInfoMenu.setListener(new ChallengeTrackInfoMenu.ChallengeTrackInfoMenuListener() { // from class: mobi.sr.game.stages.ChallengeStage.3
            @Override // mobi.sr.game.ui.menu.challenge.ChallengeTrackInfoMenu.ChallengeTrackInfoMenuListener
            public void startClicked(final ChallengeTrack challengeTrack) {
                final ChallengeScreen.LoadChallengeScreenCommand command = new ChallengeScreen.LoadChallengeScreenCommand(ChallengeStage.this.getGame());
                command.setPrevious(ChallengeStage.this.params != null ? ChallengeStage.this.params.getPrevious() : null);
                command.setChallengeMenu(ChallengeScreen.ChallengeMenu.CHALLENGE_TRACK_LIST);
                command.setChallengeId(challengeTrack.getBase().getChallengeId());
                final StartParams params = new StartParams();
                params.setType(RaceType.CHALLENGE);
                params.setChallengeId(challengeTrack.getBase().getChallengeId());
                params.setTrackId(challengeTrack.getBase().getBaseId());
                params.setCarId(challengeTrack.getCarId());
                params.setUserSig(challengeTrack.getCar().getSig());
                ChallengeStage.this.showLoading(null);
                try {
                    SRGame.getInstance().getController().createRace(params, new GdxPackListener() { // from class: mobi.sr.game.stages.ChallengeStage.3.1
                        @Override // mobi.square.net.IGdxPackListener
                        public void onReceive(Pack pack) {
                            ChallengeStage.this.hideLoading();
                            if (pack.isOk()) {
                                try {
                                    CreateRaceResult result = SRGame.getInstance().getController().handleCreateRace(params, pack);
                                    RaceScreen screen = new RaceScreen(ChallengeStage.this.getGame(), RaceType.CHALLENGE, result.getTrack(), challengeTrack.getCar(), result.getEnemy(), command);
                                    SRGame.getInstance().loadScreen(screen);
                                } catch (GameException ex) {
                                    ChallengeStage.this.handleGameException(ex);
                                }
                            }
                        }
                    });
                } catch (GameException ex) {
                    ChallengeStage.this.handleGameException(ex);
                }
            }

            @Override // mobi.sr.game.ui.menu.challenge.ChallengeTrackInfoMenu.ChallengeTrackInfoMenuListener
            public void changeCarClicked(final ChallengeTrack challengeTrack) {
                ChallengeStage.this.challengeTrackInfoMenu.hide(new CompleteHandler() { // from class: mobi.sr.game.stages.ChallengeStage.3.2
                    @Override // mobi.sr.game.ui.base.CompleteHandler
                    public void onComplete() {
                        LoadScreenCommand previous;
                        ChallengeScreen.LoadChallengeScreenCommand command = new ChallengeScreen.LoadChallengeScreenCommand(ChallengeStage.this.getGame());
                        if (ChallengeStage.this.params != null) {
                            previous = ChallengeStage.this.params.getPrevious();
                        } else {
                            previous = null;
                        }
                        command.setPrevious(previous);
                        command.setChallengeMenu(ChallengeScreen.ChallengeMenu.CHALLENGE_TRACK_INFO);
                        command.setChallengeId(challengeTrack.getBase().getChallengeId());
                        command.setChallengeTrackId(challengeTrack.getBase().getBaseId());
                        SRGame.getInstance().loadScreen(new SelectCarScreen(ChallengeStage.this.getGame(), command, CarHandle.fromUserCarList(challengeTrack.getCarList())));
                    }
                });
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.AbstractMenuBaseListener, mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void backClicked() {
                if (ChallengeStage.this.getStackedMenuCount() <= 1) {
                    ChallengeStage.this.replaceMenu(ChallengeStage.this.challengeTrackListMenu);
                } else {
                    ChallengeStage.this.switchLastMenu();
                }
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.AbstractMenuBaseListener, mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onPreShow() {
                super.onPreShow();
                UserCar userCar = ChallengeStage.this.challengeTrackInfoMenu.getChallengeTrack().getCar();
                ChallengeStage.this.getHeader().hideAllButtons();
                ChallengeStage.this.getHeader().showButton(HeaderButtonType.BACK);
                ChallengeStage.this.getHeader().showButton(HeaderButtonType.GARAGE);
                ChallengeStage.this.getHeader().showButton(HeaderButtonType.CURRENCY);
                if (userCar != null) {
                    ChallengeStage.this.getHeader().updateUserCar(userCar);
                } else {
                    ChallengeStage.this.getHeader().updateUserCar(null);
                }
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.AbstractMenuBaseListener, mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onHide() {
                super.onHide();
                ChallengeStage.this.getHeader().updateUserCar(null);
            }
        });
    }

    @Override // mobi.sr.game.stages.SRStageBase
    public String getName() {
        return "challenge";
    }

    @Override // mobi.sr.game.stages.GameStage, mobi.sr.game.stages.SRStageBase, mobi.square.lifecycle.StageBase
    public void onShow() {
        UserCar userCar;
        super.onShow();
        switchMenu(this.challengeListMenu);
        if (this.params != null) {
            ChallengeScreen.ChallengeMenu menu = this.params.getChallengeMenu();
            if (menu == ChallengeScreen.ChallengeMenu.CHALLENGE_TRACK_LIST) {
                ChallengeItem challengeItem = SRGame.getInstance().getUser().getChallenges(true).getChallengeById(this.params.getChallengeId());
                if (challengeItem != null && challengeItem.isActive() && challengeItem.isHasCar()) {
                    this.challengeTrackListMenu.setChallengeItem(challengeItem);
                    switchMenu(this.challengeTrackListMenu);
                    return;
                }
                return;
            }
            if (menu == ChallengeScreen.ChallengeMenu.CHALLENGE_TRACK_INFO) {
                int challengeId = this.params.getChallengeId();
                int challengeTrackId = this.params.getChallengeTrackId();
                ChallengeItem challengeItem2 = SRGame.getInstance().getUser().getChallenges(true).getChallengeById(challengeId);
                if (challengeItem2 != null && challengeItem2.isActive() && challengeItem2.isHasCar()) {
                    this.challengeTrackListMenu.setChallengeItem(challengeItem2);
                    switchMenu(this.challengeTrackListMenu);
                    ChallengeTrack challengeTrack = challengeItem2.getTrackById(challengeTrackId);
                    if (challengeItem2.getTimer() <= 0 && challengeItem2.getTryes() > 0) {
                        SelectCarScreen.SelectCarResult selectCarResult = this.params.getSelectCarResult();
                        if (selectCarResult != null && selectCarResult.getType() == SelectCarScreen.SelectCarResultType.SELECTED && (userCar = selectCarResult.getCarHandle().getUserCar()) != null) {
                            try {
                                SRGame.getInstance().getController().challengeSelectCar(challengeId, challengeTrackId, userCar.getId());
                            } catch (GameException ex) {
                                handleGameException(ex);
                            }
                        }
                        this.challengeTrackInfoMenu.setChallengeTrack(challengeTrack);
                        switchMenu(this.challengeTrackInfoMenu);
                    }
                }
            }
        }
    }

    @Override // mobi.sr.game.stages.GameStage, mobi.square.lifecycle.StageBase
    public void onHide() {
        super.onHide();
    }

    @Override // mobi.sr.game.stages.GameStage, mobi.sr.game.stages.SRStageBase, com.badlogic.gdx.scenes.scene2d.Stage, com.badlogic.gdx.utils.Disposable
    public void dispose() {
        super.dispose();
        this.viewer.dispose();
        this.challengeTrackInfoMenu.dispose();
    }
}
