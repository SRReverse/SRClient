package mobi.sr.game.stages;

import mobi.square.common.exception.GameException;
import mobi.square.common.net.Pack;
import mobi.square.net.GdxPackListener;
import mobi.sr.game.SRGame;
import mobi.sr.game.logic.GameController;
import mobi.sr.game.screens.GarageScreen;
import mobi.sr.game.screens.ILoadScreenCommand;
import mobi.sr.game.screens.SRScreenBase;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.header.HeaderButtonType;
import mobi.sr.game.ui.menu.enemy.TopSelectEnemyMenu;
import mobi.sr.logic.race.RaceType;
import mobi.sr.logic.race.enemies.PointsEnemies;
import mobi.sr.logic.top.ITopListener;
import mobi.sr.logic.user.TimersAndCounters;
import mobi.sr.logic.user.User;
import mobi.sr.logic.world.TimesOfDay;

/* JADX INFO: loaded from: classes3.dex */
public class TopEnemyStage extends EnemyStage implements ITopListener {
    private final ILoadScreenCommand command;
    private TopSelectEnemyMenu topSelectEnemyMenu;
    private static final String TAG = EnemyStage.class.getSimpleName();

    public TopEnemyStage(SRScreenBase parent, TimesOfDay timesOfDay, ILoadScreenCommand command) {
        super(parent, timesOfDay, RaceType.POINTS, command);
        setManuallySetTimeOfDay(true);
        setTimesOfDay(timesOfDay);
        this.command = command;
        this.topSelectEnemyMenu = new TopSelectEnemyMenu(this);
        this.topSelectEnemyMenu.setFillParent(true);
        this.topSelectEnemyMenu.setVisible(false);
        addToContainer(this.topSelectEnemyMenu);
        addListeners();
    }

    @Override // mobi.sr.game.stages.EnemyStage
    protected void setupHeaderButtons() {
        getHeader().hideAllButtons();
        getHeader().showButton(HeaderButtonType.BACK);
        getHeader().showButton(HeaderButtonType.HP, true);
        getHeader().showButton(HeaderButtonType.TOP, true);
    }

    private void addListeners() {
        this.topSelectEnemyMenu.setListener(new TopSelectEnemyMenu.TopSelectEnemyMenuListener() { // from class: mobi.sr.game.stages.TopEnemyStage.1
            @Override // mobi.sr.game.ui.menu.MenuBase.AbstractMenuBaseListener, mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void backClicked() {
                TopEnemyStage.this.topSelectEnemyMenu.hide(new CompleteHandler() { // from class: mobi.sr.game.stages.TopEnemyStage.1.1
                    @Override // mobi.sr.game.ui.base.CompleteHandler
                    public void onComplete() {
                        if (TopEnemyStage.this.command != null) {
                            TopEnemyStage.this.command.load();
                        } else {
                            SRGame.getInstance().loadScreen(new GarageScreen(TopEnemyStage.this.getGame()));
                        }
                    }
                });
            }

            @Override // mobi.sr.game.ui.menu.enemy.TopSelectEnemyMenu.TopSelectEnemyMenuListener
            public void updateClicked() {
                TopEnemyStage.this.loadEnemies();
            }

            @Override // mobi.sr.game.ui.menu.enemy.TopSelectEnemyMenu.TopSelectEnemyMenuListener
            public void needsUpdate() {
                User user = SRGame.getInstance().getUser();
                PointsEnemies enemies = user.getPointsEnemies();
                if (enemies.isNeedUpdate() || enemies.getList().isEmpty()) {
                    TopEnemyStage.this.loadEnemies();
                } else {
                    TopEnemyStage.this.showEnemies(enemies);
                }
            }
        });
    }

    @Override // mobi.sr.game.stages.EnemyStage, mobi.sr.game.stages.SRStageBase
    public String getName() {
        return "topEnemy";
    }

    @Override // mobi.sr.game.stages.GameStage, mobi.sr.game.stages.SRStageBase, mobi.square.lifecycle.StageBase
    public void onShow() {
        super.onShow();
        switchMenu(this.topSelectEnemyMenu);
        User user = SRGame.getInstance().getUser();
        if (user.getPlace() != 1 && user.getTimersAndCounters().isCounterAvailable(TimersAndCounters.TimerType.RATING_RACE)) {
            PointsEnemies enemies = user.getPointsEnemies();
            if (enemies.isNeedUpdate() || enemies.getList().isEmpty()) {
                loadEnemies();
            } else {
                showEnemies(enemies);
            }
        }
    }

    @Override // mobi.sr.game.stages.GameStage, mobi.square.lifecycle.StageBase
    public void onHide() {
        super.onHide();
    }

    @Override // mobi.sr.logic.top.ITopListener
    public void onPlaceChanged(int place) {
        this.topSelectEnemyMenu.onPlaceChanged(place);
        if (place == 1) {
            hideEnemies();
            return;
        }
        User user = SRGame.getInstance().getUser();
        if (user.getTimersAndCounters().isCounterAvailable(TimersAndCounters.TimerType.RATING_RACE)) {
            PointsEnemies enemies = user.getPointsEnemies();
            if (enemies.isNeedUpdate() || enemies.getList().isEmpty()) {
                loadEnemies();
            } else {
                showEnemies(enemies);
            }
        }
    }

    @Override // mobi.sr.logic.top.ITopListener
    public void onRatingChanged(int rating) {
        this.topSelectEnemyMenu.onRatingChanged(rating);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadEnemies() {
        final GameController controller = SRGame.getInstance().getController();
        showLoading(SRGame.getInstance().getBaseString("L_LOADING_WIDGET_LOAD_ENEMIES"));
        try {
            controller.updatePointsEnemies(new GdxPackListener() { // from class: mobi.sr.game.stages.TopEnemyStage.2
                @Override // mobi.square.net.IGdxPackListener
                public void onReceive(Pack pack) {
                    TopEnemyStage.this.hideLoading();
                    if (!pack.isError()) {
                        try {
                            PointsEnemies enemies = controller.handleUpdatePointsEnemies(pack);
                            if (SRGame.getInstance().getUser().getPlace() != 1) {
                                TopEnemyStage.this.showEnemies(enemies);
                            }
                        } catch (GameException ex) {
                            TopEnemyStage.this.handleGameException(ex);
                        }
                    }
                }
            });
        } catch (GameException ex) {
            handleGameException(ex);
        }
    }
}
