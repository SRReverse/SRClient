package mobi.sr.game.stages;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.utils.Timer;
import mobi.square.common.exception.GameException;
import mobi.square.common.net.Pack;
import mobi.square.net.GdxPackListener;
import mobi.sr.game.SRGame;
import mobi.sr.game.logic.CreateRaceResult;
import mobi.sr.game.screens.EnemyScreen;
import mobi.sr.game.screens.ILoadScreenCommand;
import mobi.sr.game.screens.RaceScreen;
import mobi.sr.game.screens.SRScreenBase;
import mobi.sr.game.ui.header.HeaderButtonType;
import mobi.sr.game.ui.viewer.EnemyViewer;
import mobi.sr.game.world.WorldManager;
import mobi.sr.logic.race.RaceType;
import mobi.sr.logic.race.StartParams;
import mobi.sr.logic.race.enemies.Enemy;
import mobi.sr.logic.race.enemies.PointsEnemies;
import mobi.sr.logic.race.enemies.UserEnemies;
import mobi.sr.logic.world.TimesOfDay;

/* JADX INFO: loaded from: classes3.dex */
public abstract class EnemyStage extends GameStage {
    private final ILoadScreenCommand command;
    private final RaceType raceType;
    private EnemyViewer viewer;
    private static final String TAG = EnemyStage.class.getSimpleName();

    public EnemyStage(SRScreenBase parent, TimesOfDay timesOfDay, RaceType raceType, ILoadScreenCommand command) {
        super(parent, true);
        setManuallySetTimeOfDay(true);
        setTimesOfDay(timesOfDay);
        this.raceType = raceType;
        this.command = command;
        EnemyViewer.EnemyViewerConfig config = new EnemyViewer.EnemyViewerConfig();
        config.raceType = raceType;
        config.timesOfDay = timesOfDay;
        this.viewer = new EnemyViewer(config);
        this.viewer.setFillParent(true);
        addToContainer(this.viewer);
        addListeners();
        schedule(new Timer.Task() { // from class: mobi.sr.game.stages.EnemyStage.1
            @Override // com.badlogic.gdx.utils.Timer.Task, java.lang.Runnable
            public void run() {
                Gdx.graphics.setContinuousRendering(false);
                EnemyStage.this.setActionsRequestRendering(false);
                WorldManager.getInstance().setRenderFps(20.0f);
            }
        }, 10.0f);
        setupHeaderButtons();
    }

    protected void setupHeaderButtons() {
        getHeader().hideAllButtons();
        getHeader().showButton(HeaderButtonType.BACK);
        getHeader().showButton(HeaderButtonType.HP, true);
        getHeader().showButton(HeaderButtonType.FUEL);
    }

    private void addListeners() {
        this.viewer.setListener(new EnemyViewer.EnemyViewerListener() { // from class: mobi.sr.game.stages.EnemyStage.2
            @Override // mobi.sr.game.ui.viewer.EnemyViewer.EnemyViewerListener
            public void enemyClicked(Enemy enemy) {
                EnemyStage.this.startRace(enemy);
            }
        });
    }

    @Override // mobi.sr.game.stages.SRStageBase
    public String getName() {
        return "enemy";
    }

    @Override // mobi.sr.game.stages.GameStage, mobi.sr.game.stages.SRStageBase, com.badlogic.gdx.scenes.scene2d.Stage, com.badlogic.gdx.utils.Disposable
    public void dispose() {
        super.dispose();
        this.viewer.dispose();
    }

    protected void showEnemies(UserEnemies enemies) {
        this.viewer.showEnemies(enemies);
    }

    protected void showEnemies(PointsEnemies enemies) {
        this.viewer.showEnemies(enemies);
    }

    protected void hideEnemies() {
        this.viewer.hideEnemies();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startRace(Enemy enemy) {
        Gdx.app.debug(TAG, "startRace");
        switch (this.raceType) {
            case RACE:
                if (SRGame.getInstance().getUser().getFuel().isFuelEnought(5)) {
                    startRaceFromServer(enemy);
                } else {
                    showInfoWindow(SRGame.getInstance().getString("L_NOT_ENOUGHT_FUEL_TO_RACE", new Object[0]));
                }
                break;
            default:
                startRaceFromServer(enemy);
                break;
        }
    }

    private void startRaceFromServer(Enemy enemy) {
        showLoading(null);
        final StartParams params = new StartParams();
        params.setType(this.raceType);
        params.setEnemyId(enemy.getId());
        params.setUserSig(SRGame.getInstance().getUser().getGarage().getCurrentCar().getSig());
        params.setEnemySig(enemy.getCar().getSig());
        try {
            SRGame.getInstance().getController().createRace(params, new GdxPackListener() { // from class: mobi.sr.game.stages.EnemyStage.3
                @Override // mobi.square.net.IGdxPackListener
                public void onReceive(Pack pack) {
                    if (pack.isOk()) {
                        try {
                            CreateRaceResult result = SRGame.getInstance().getController().handleCreateRace(params, pack);
                            RaceScreen screen = new RaceScreen(EnemyStage.this.getGame(), EnemyStage.this.raceType, result.getTrack(), SRGame.getInstance().getUser().getGarage().getCurrentCar(), result.getEnemy(), new EnemyScreen.LoadEnemyScreenCommand(EnemyStage.this.getGame(), EnemyStage.this.raceType, EnemyStage.this.command));
                            SRGame.getInstance().loadScreen(screen);
                        } catch (GameException ex) {
                            EnemyStage.this.handleGameException(ex);
                        }
                    }
                }
            });
        } catch (GameException ex) {
            handleGameException(ex);
        }
    }
}
