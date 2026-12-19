package mobi.sr.game.stages;

import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import mobi.square.common.exception.GameException;
import mobi.square.common.net.Pack;
import mobi.square.net.GdxPackListener;
import mobi.sr.game.SRGame;
import mobi.sr.game.audio.sound.SRSound;
import mobi.sr.game.car.physics.part.engine.TransmissionBlock;
import mobi.sr.game.ground.TrackGround;
import mobi.sr.game.ground.TrackGroundInfo;
import mobi.sr.game.res.SRSounds;
import mobi.sr.game.screens.GarageScreen;
import mobi.sr.game.screens.LoadScreenCommand;
import mobi.sr.game.screens.SRScreenBase;
import mobi.sr.game.statistics.Statistics;
import mobi.sr.game.ui.IDaypartStyle;
import mobi.sr.game.ui.menu.IMenuSwitcher;
import mobi.sr.game.ui.menu.RaceDebugMenu;
import mobi.sr.game.ui.race.FinishRaceEffect;
import mobi.sr.game.ui.race.RaceResultWidget;
import mobi.sr.game.ui.race.SlowMotionEffect;
import mobi.sr.game.ui.race.control.RaceControl;
import mobi.sr.game.ui.viewer.RaceViewer;
import mobi.sr.game.ui.viewer.base.CarEntity;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.race.FinishParams;
import mobi.sr.logic.race.RaceResult;
import mobi.sr.logic.race.RaceType;
import mobi.sr.logic.race.StartParams;
import mobi.sr.logic.race.award.RaceAward;
import mobi.sr.logic.race.enemies.Enemy;
import mobi.sr.logic.world.TimesOfDay;

/* JADX INFO: loaded from: classes3.dex */
public class RaceStage extends GameStage implements IMenuSwitcher, IDaypartStyle {
    private RaceControl control;
    private final Enemy enemy;
    private FinishRaceEffect finishRaceEffect;
    private boolean needAddHandler;
    private final LoadScreenCommand next;
    private RaceDebugMenu raceDebugMenu;
    private RaceResultWidget raceResultWidget;
    private final RaceType raceType;
    private SlowMotionEffect slowMotionEffect;
    private Sound soundLose;
    private Sound soundWin;
    private long tournamentId;
    private int trackId;
    private UserCar userCar;
    private RaceViewer viewer;
    private static final String TAG = RaceStage.class.getSimpleName();

    public RaceStage(SRScreenBase parent, RaceType raceType, TrackGroundInfo track, UserCar userCar, Enemy enemy, LoadScreenCommand next) {
        super(parent, false);
        this.trackId = -1;
        this.needAddHandler = false;
        setPlayMainMusic(false);
        setCanShowLevelUp(false);
        hideHeader();
        this.raceType = raceType;
        this.userCar = userCar;
        this.enemy = enemy;
        this.next = next;
        TrackGround.Builder builder = new TrackGround.Builder();
        builder.setTrack(track);
        this.trackId = track.getTrack().getBaseId();
        RaceViewer.RaceViewerConfig config = new RaceViewer.RaceViewerConfig();
        config.timesOfDay = SRGame.getInstance().getUser().getWorld().getCurrentDayState();
        config.enableHeadlight = true;
        this.viewer = new RaceViewer(builder, config);
        this.viewer.setFillParent(true);
        addToContainer(this.viewer);
        RaceControl.RaceControlConfig raceControlConfig = new RaceControl.RaceControlConfig();
        raceControlConfig.showRaceProgress = true;
        this.control = RaceControl.newInstance(raceControlConfig);
        this.control.setFillParent(true);
        getContainer().addActor(this.control);
        this.raceResultWidget = RaceResultWidget.newInstance();
        this.raceResultWidget.setFillParent(true);
        this.raceResultWidget.setVisible(false);
        addToContainer(this.raceResultWidget);
        this.finishRaceEffect = FinishRaceEffect.newInstance(config.timesOfDay);
        this.finishRaceEffect.setFillParent(true);
        this.finishRaceEffect.setVisible(false);
        addToContainer(this.finishRaceEffect);
        this.slowMotionEffect = new SlowMotionEffect();
        this.slowMotionEffect.setFillParent(true);
        addToContainer(this.slowMotionEffect);
        switch (raceType) {
            case RACE:
                this.control.setVisibleProgress2(true);
                this.control.getConfig().showStopWatch = false;
                this.control.getConfig().showSpeed100 = false;
                break;
            case TIME:
                this.control.setVisibleProgress2(false);
                this.control.getConfig().showStopWatch = true;
                this.control.getConfig().showSpeed100 = true;
                break;
            case POINTS:
                this.control.setVisibleProgress2(true);
                this.control.getConfig().showStopWatch = false;
                this.control.getConfig().showSpeed100 = false;
                break;
            case CHALLENGE:
                this.control.setVisibleProgress2(false);
                this.control.getConfig().showStopWatch = false;
                this.control.getConfig().showSpeed100 = false;
                break;
            case TEST402:
            case TEST804:
                this.control.setVisibleProgress2(false);
                this.control.getConfig().showStopWatch = true;
                this.control.getConfig().showSpeed100 = true;
                this.control.getConfig().showGearsShift = true;
                break;
            case TOURNAMENT:
                this.control.getConfig().showStopWatch = true;
                this.control.getConfig().showSpeed100 = false;
                break;
            case CHAT:
                this.control.getConfig().showStopWatch = false;
                this.control.getConfig().showSpeed100 = false;
                break;
            case SHADOW:
                this.control.getConfig().showStopWatch = true;
                this.control.getConfig().showSpeed100 = false;
                break;
            case ONLINE:
                this.control.getConfig().showStopWatch = true;
                this.control.getConfig().showSpeed100 = false;
                break;
            default:
                this.control.setVisibleProgress2(false);
                this.control.getConfig().showSpeed100 = false;
                break;
        }
        this.soundWin = SRGame.getInstance().getSound(SRSounds.WIN);
        this.soundLose = SRGame.getInstance().getSound(SRSounds.LOSE);
        addListeners();
    }

    private void addListeners() {
        addListener(new InputListener() { // from class: mobi.sr.game.stages.RaceStage.1
            @Override // com.badlogic.gdx.scenes.scene2d.InputListener
            public boolean keyDown(InputEvent event, int keycode) {
                return RaceStage.this.control != null ? RaceStage.this.control.handleKeyDown(event, keycode) : super.keyDown(event, keycode);
            }

            @Override // com.badlogic.gdx.scenes.scene2d.InputListener
            public boolean keyUp(InputEvent event, int keycode) {
                return RaceStage.this.control != null ? RaceStage.this.control.handleKeyUp(event, keycode) : super.keyUp(event, keycode);
            }
        });
        this.viewer.setListener(new RaceViewer.RaceViewerListener() { // from class: mobi.sr.game.stages.RaceStage.3
            @Override // mobi.sr.game.ui.viewer.RaceViewer.RaceViewerListener
            public void startRace() {
                RaceStage.this.handleStartRace();
            }

            @Override // mobi.sr.game.ui.viewer.RaceViewer.RaceViewerListener
            public void endRace() {
                RaceStage.this.handleEndRace();
            }

            @Override // mobi.sr.game.ui.viewer.RaceViewer.RaceViewerListener
            public void playerFinished(float speed) {
                RaceStage.this.finishRaceEffect.play(null, new Object[0]);
                RaceStage.this.control.setFinishSpeed(speed);
                RaceStage.this.control.hide();
                RaceStage.this.control.showStats();
            }

            @Override // mobi.sr.game.ui.viewer.RaceViewer.RaceViewerListener
            public void heatingMode() {
                RaceStage.this.control.heatingMode();
            }

            @Override // mobi.sr.game.ui.viewer.RaceViewer.RaceViewerListener
            public void updateTiresTemp(float temp) {
                RaceStage.this.control.setTiresHeating(temp);
            }

            @Override // mobi.sr.game.ui.viewer.RaceViewer.RaceViewerListener
            public void timeTo100(float time) {
                RaceStage.this.control.setTime100(time);
            }

            @Override // mobi.sr.game.ui.viewer.RaceViewer.RaceViewerListener
            public void timeTo200(float time) {
                RaceStage.this.control.setTime200(time);
            }

            @Override // mobi.sr.game.ui.viewer.RaceViewer.RaceViewerListener
            public void userCarBroken() {
                RaceStage.this.control.showBrakeButton();
            }

            @Override // mobi.sr.game.ui.viewer.RaceViewer.RaceViewerListener
            public void countDown() {
                RaceStage.this.control.countDownMode();
            }

            @Override // mobi.sr.game.ui.viewer.RaceViewer.RaceViewerListener
            public void outOfTrack() {
                RaceStage.this.finishRaceEffect.play(null, new Object[0]);
                RaceStage.this.control.hide();
                RaceStage.this.control.showBrakeButton();
            }
        });
        this.control.setListener(new RaceControl.RaceControlListener() { // from class: mobi.sr.game.stages.RaceStage.4
            @Override // mobi.sr.game.ui.race.control.RaceControl.RaceControlListener
            public void gasUp() {
                RaceStage.this.viewer.gasUp();
            }

            @Override // mobi.sr.game.ui.race.control.RaceControl.RaceControlListener
            public void gasDown() {
                RaceStage.this.viewer.gasDown();
            }

            @Override // mobi.sr.game.ui.race.control.RaceControl.RaceControlListener
            public void brakeUp() {
                RaceStage.this.viewer.brakeUp();
            }

            @Override // mobi.sr.game.ui.race.control.RaceControl.RaceControlListener
            public void brakeDown() {
                RaceStage.this.viewer.brakeDown();
            }

            @Override // mobi.sr.game.ui.race.control.RaceControl.RaceControlListener
            public void shiftUp() {
                RaceStage.this.viewer.shiftUp();
            }

            @Override // mobi.sr.game.ui.race.control.RaceControl.RaceControlListener
            public void shiftDown() {
                RaceStage.this.viewer.shiftDown();
            }

            @Override // mobi.sr.game.ui.race.control.RaceControl.RaceControlListener
            public void clutchDown() {
                RaceStage.this.viewer.clutchDown();
            }

            @Override // mobi.sr.game.ui.race.control.RaceControl.RaceControlListener
            public void clutchUp() {
                RaceStage.this.viewer.clutchUp();
            }

            @Override // mobi.sr.game.ui.race.control.RaceControl.RaceControlListener
            public void parkingBrakeDown() {
                RaceStage.this.viewer.handBrakeDown();
            }

            @Override // mobi.sr.game.ui.race.control.RaceControl.RaceControlListener
            public void parkingBrakeUp() {
                RaceStage.this.viewer.handBrakeUp();
            }

            @Override // mobi.sr.game.ui.race.control.RaceControl.RaceControlListener
            public void selectTransmission(TransmissionBlock.TransmissionMode mode) {
                RaceStage.this.control.preRaceMode();
                RaceStage.this.viewer.getPlayer().getCarControl().setTransmissionMode(mode);
                SRGame.getInstance().setTransmissionMode(mode);
                SRGame.getInstance().setTransmissionSelected(true);
            }

            @Override // mobi.sr.game.ui.race.control.RaceControl.RaceControlListener
            public void brakeRace() {
                try {
                    SRGame.getInstance().getController().brakeRace();
                    if (RaceStage.this.next != null) {
                        RaceStage.this.next.load();
                    } else {
                        SRGame.getInstance().loadScreen(new GarageScreen(RaceStage.this.getGame()));
                    }
                } catch (GameException e) {
                    RaceStage.this.handleGameException(e);
                }
            }
        });
        this.raceResultWidget.setListener(new RaceResultWidget.RaceResultWidgetListener() { // from class: mobi.sr.game.stages.RaceStage.5
            @Override // mobi.sr.game.ui.race.RaceResultWidget.RaceResultWidgetListener
            public void retryClicked() {
                RaceAward raceAward = RaceStage.this.raceResultWidget.getRaceAward();
                Enemy enemy = raceAward.getEnemy();
                final StartParams params = new StartParams();
                params.setType(raceAward.getType());
                if (enemy != null) {
                    params.setEnemyId(enemy.getId());
                    params.setEnemySig(enemy.getCar().getSig());
                }
                params.setTrackId(RaceStage.this.trackId);
                params.setTournamentId(RaceStage.this.tournamentId);
                params.setUserSig(SRGame.getInstance().getUser().getGarage().getCurrentCar().getSig());
                RaceStage.this.showLoading(null);
                try {
                    SRGame.getInstance().getController().createRace(params, new GdxPackListener() { // from class: mobi.sr.game.stages.RaceStage.5.1
                        @Override // mobi.square.net.IGdxPackListener
                        public void onReceive(Pack pack) {
                            RaceStage.this.hideLoading();
                            if (!pack.isError()) {
                                try {
                                    SRGame.getInstance().getController().handleCreateRace(params, pack);
                                    RaceStage.this.raceResultWidget.hideRaceResult();
                                    RaceStage.this.control.setVisible(true);
                                    RaceStage.this.restart();
                                } catch (GameException e) {
                                    RaceStage.this.handleGameException(e);
                                }
                            }
                        }
                    });
                } catch (GameException ex) {
                    RaceStage.this.handleGameException(ex);
                }
            }

            @Override // mobi.sr.game.ui.race.RaceResultWidget.RaceResultWidgetListener
            public void continueClicked() {
                SRGame.getInstance().stopMusicRace();
                if (RaceStage.this.raceResultWidget.getRaceAward().getType() != RaceType.POINTS) {
                    if (RaceStage.this.raceResultWidget.getRaceAward().getType() != RaceType.CHALLENGE || RaceStage.this.raceResultWidget.getRaceAward().getResult() != RaceResult.WIN) {
                        if (RaceStage.this.next != null) {
                            RaceStage.this.next.load();
                            return;
                        } else {
                            SRGame.getInstance().loadScreen(new GarageScreen(RaceStage.this.getGame()));
                            return;
                        }
                    }
                    SRGame.getInstance().loadScreen(new GarageScreen(RaceStage.this.getGame()));
                    return;
                }
                SRGame.getInstance().loadScreen(new GarageScreen(RaceStage.this.getGame()));
            }
        });
    }

    @Override // mobi.sr.game.stages.GameStage, mobi.sr.game.stages.SRStageBase, com.badlogic.gdx.scenes.scene2d.Stage
    public void act(float delta) {
        if (this.needAddHandler) {
            boolean created = this.viewer.getPlayer() != null && this.viewer.getPlayer().isCreated() && (this.viewer.getEnemy() == null || this.viewer.getEnemy().isCreated());
            if (created) {
                this.viewer.addHandlers();
                this.needAddHandler = false;
            }
        }
        this.control.setProgress1(this.viewer.getProgressPlayer());
        if (this.control.isVisibleTime()) {
            float time = this.viewer.getFinishTimePlayer() == 0.0f ? this.viewer.getCurrentTimePlayer() : this.viewer.getFinishTimePlayer();
            this.control.setTime(time);
        }
        if (this.viewer.getEnemy() != null) {
            this.control.setProgress2(this.viewer.getProgressEnemy());
        }
        super.act(delta);
    }

    @Override // mobi.sr.game.stages.SRStageBase
    public String getName() {
        return "race";
    }

    @Override // mobi.sr.game.stages.GameStage, mobi.sr.game.stages.SRStageBase, mobi.square.lifecycle.StageBase
    public void onShow() {
        super.onShow();
        CarEntity entity = this.viewer.createPlayer(this.userCar, SRGame.getInstance().getTransmissionMode());
        this.control.setGearType(SRGame.getInstance().getTransmissionMode());
        if (!SRGame.getInstance().isTransmissionSelected()) {
            this.control.transmissionSelectMode();
        } else {
            this.control.preRaceMode();
        }
        this.control.restart();
        this.control.setObd2(entity.getObd2());
        if (this.enemy != null) {
            this.viewer.createEnemy(this.enemy);
        }
        this.needAddHandler = true;
        SRGame.getInstance().switchMusicRace();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void restart() {
        if (this.viewer.getEnemy() != null) {
            this.viewer.destroyCar(this.viewer.getEnemy());
        }
        if (this.viewer.getPlayer() != null) {
            this.viewer.destroyCar(this.viewer.getPlayer());
        }
        CarEntity entity = this.viewer.createPlayer(this.userCar, SRGame.getInstance().getTransmissionMode());
        this.control.setGearType(SRGame.getInstance().getTransmissionMode());
        if (!SRGame.getInstance().isTransmissionSelected()) {
            this.control.transmissionSelectMode();
        } else {
            this.control.preRaceMode();
        }
        this.control.restart();
        this.control.setObd2(entity.getObd2());
        if (this.enemy != null) {
            this.viewer.createEnemy(this.enemy);
        }
        this.viewer.restart();
        this.needAddHandler = true;
    }

    @Override // mobi.sr.game.stages.GameStage, mobi.square.lifecycle.StageBase
    public void onHide() {
        super.onHide();
    }

    @Override // mobi.sr.game.stages.GameStage
    public void onChangeTimeOfDay(TimesOfDay timesOfDay) {
        super.onChangeTimeOfDay(timesOfDay);
        if (timesOfDay == TimesOfDay.DAY || timesOfDay == TimesOfDay.MORNING) {
            setDayStyle();
        } else {
            setNightStyle();
        }
    }

    @Override // mobi.sr.game.stages.GameStage, mobi.sr.game.stages.SRStageBase, com.badlogic.gdx.scenes.scene2d.Stage, com.badlogic.gdx.utils.Disposable
    public void dispose() {
        super.dispose();
        this.viewer.dispose();
        SRSound soundWin = SRGame.getInstance().getSound(SRSounds.WIN);
        if (soundWin != null) {
            soundWin.dispose();
        }
        SRSound soundLose = SRGame.getInstance().getSound(SRSounds.LOSE);
        if (soundLose != null) {
            soundLose.dispose();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleStartRace() {
        this.control.raceMode();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleEndRace() {
        if (this.raceType == RaceType.NONE) {
            addAction(Actions.delay(1.5f, Actions.run(new Runnable() { // from class: mobi.sr.game.stages.RaceStage.6
                @Override // java.lang.Runnable
                public void run() {
                    if (RaceStage.this.next != null) {
                        RaceStage.this.next.load();
                    } else {
                        SRGame.getInstance().loadScreen(new GarageScreen(RaceStage.this.getGame()));
                    }
                }
            })));
            return;
        }
        final FinishParams params = new FinishParams();
        params.setType(this.raceType);
        params.setUserSig(this.viewer.getPlayer().getUserCar().getSig());
        params.setUserTime((this.viewer.getEndTime() - this.viewer.getStartTime()) - this.viewer.getRandomTime());
        params.setUserBreak(this.viewer.getBrakingDistancePlayer());
        params.setUserDistance((int) this.viewer.getPlayer().getPosition().x);
        params.setPlayerBehavior(this.viewer.getPlayerBehavior());
        if (this.enemy != null) {
            params.setEnemyId(this.enemy.getId());
            params.setEnemySig(this.enemy.getCar().getSig());
            params.setEnemyTime((this.viewer.getEndTimeEnemy() + this.viewer.getRandomTime()) - this.viewer.getStartTime());
            params.setEnemyBreak(this.viewer.getBrakingDistanceEnemy());
        }
        try {
            SRGame.getInstance().getController().getRaceAward(params, new GdxPackListener() { // from class: mobi.sr.game.stages.RaceStage.7
                @Override // mobi.square.net.IGdxPackListener
                public void onReceive(Pack pack) {
                    if (pack.isOk()) {
                        try {
                            final RaceAward raceAward = SRGame.getInstance().getController().handleGetRaceAward(params, pack);
                            RaceStage.this.setCanShowLevelUp(true);
                            if (!RaceStage.this.isWaitLevelUp()) {
                                RaceStage.this.control.hideStats();
                                RaceStage.this.showEndRace(raceAward);
                            } else {
                                RaceStage.this.addAction(new Action() { // from class: mobi.sr.game.stages.RaceStage.7.1
                                    @Override // com.badlogic.gdx.scenes.scene2d.Action
                                    public boolean act(float delta) {
                                        if (!RaceStage.this.isWaitLevelUp()) {
                                            RaceStage.this.control.hideStats();
                                            RaceStage.this.showEndRace(raceAward);
                                            return true;
                                        }
                                        return false;
                                    }
                                });
                            }
                        } catch (GameException ex) {
                            RaceStage.this.handleGameException(ex);
                        }
                    }
                }
            });
        } catch (GameException ex) {
            handleGameException(ex);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showEndRace(RaceAward raceAward) {
        Statistics.endRace(SRGame.getInstance().getUser(), raceAward.getResult());
        if (this.raceType == RaceType.TIME) {
            showRaceAward(raceAward);
        } else {
            showEngine(raceAward);
        }
    }

    private void showEngine(RaceAward raceAward) {
        this.control.setVisible(false);
        showRaceAward(raceAward);
        if (raceAward.getResult() == RaceResult.WIN && this.soundWin != null) {
            this.soundWin.play();
        } else if (raceAward.getResult() == RaceResult.LOST && this.soundLose != null) {
            this.soundLose.play();
        }
    }

    private void showRaceAward(RaceAward raceAward) {
        this.raceResultWidget.setVisible(true);
        this.raceResultWidget.showRaceResult(raceAward, this.viewer.getFinishTimePlayer());
    }

    public long getTournamentId() {
        return this.tournamentId;
    }

    public void setTournamentId(long tournamentId) {
        this.tournamentId = tournamentId;
    }

    @Override // mobi.sr.game.stages.GameStage, mobi.sr.game.stages.SRStageBase
    public void handlePostError(GameException ex) {
        super.handlePostError(ex);
        SRGame.getInstance().stopMusicRace();
        if (this.next != null) {
            this.next.load();
        } else {
            SRGame.getInstance().loadScreen(new GarageScreen(getGame()));
        }
    }

    @Override // mobi.sr.game.stages.GameStage, mobi.sr.game.stages.SRStageBase
    public void handlePostCriticalError(Exception ex) {
        SRGame.getInstance().stopMusicRace();
        super.handlePostCriticalError(ex);
    }

    @Override // mobi.sr.game.stages.GameStage, mobi.sr.game.stages.SRStageBase
    public void handlePostCriticalError(GameException ex) {
        SRGame.getInstance().stopMusicRace();
        super.handlePostCriticalError(ex);
    }

    @Override // mobi.sr.game.ui.IDaypartStyle
    public void setDayStyle() {
        this.control.setDayStyle();
    }

    @Override // mobi.sr.game.ui.IDaypartStyle
    public void setNightStyle() {
        this.control.setNightStyle();
    }
}
