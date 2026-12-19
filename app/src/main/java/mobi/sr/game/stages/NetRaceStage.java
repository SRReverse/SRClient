package mobi.sr.game.stages;

import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import java.util.List;
import mobi.square.common.exception.GameException;
import mobi.square.common.net.Pack;
import mobi.square.net.GdxPackListener;
import mobi.sr.common.proto.compiled.Online;
import mobi.sr.game.SRGame;
import mobi.sr.game.audio.sound.SRSound;
import mobi.sr.game.car.physics.part.engine.TransmissionBlock;
import mobi.sr.game.ground.TrackGround;
import mobi.sr.game.ground.TrackGroundInfo;
import mobi.sr.game.res.SRSounds;
import mobi.sr.game.screens.GarageScreen;
import mobi.sr.game.screens.LoadScreenCommand;
import mobi.sr.game.screens.SRScreenBase;
import mobi.sr.game.ui.IDaypartStyle;
import mobi.sr.game.ui.menu.IMenuSwitcher;
import mobi.sr.game.ui.menu.RaceDebugMenu;
import mobi.sr.game.ui.race.FinishRaceEffect;
import mobi.sr.game.ui.race.RaceResultWidget;
import mobi.sr.game.ui.race.SlowMotionEffect;
import mobi.sr.game.ui.race.control.RaceControl;
import mobi.sr.game.ui.viewer.NetRaceViewer;
import mobi.sr.game.ui.viewer.base.CarEntity;
import mobi.sr.game.ui.viewer.base.WorldViewerConfig;
import mobi.sr.logic.lobby.OnlineMember;
import mobi.sr.logic.lobby.OnlineRaceEvent;
import mobi.sr.logic.race.RaceResult;
import mobi.sr.logic.race.RaceType;
import mobi.sr.logic.race.StartParams;
import mobi.sr.logic.race.award.RaceAward;
import mobi.sr.logic.race.enemies.Enemy;
import mobi.sr.logic.world.TimesOfDay;
import net.engio.mbassy.listener.Handler;

/* JADX INFO: loaded from: classes.dex */
public class NetRaceStage extends GameStage implements IMenuSwitcher, IDaypartStyle {
    private RaceAward award;
    private RaceControl control;
    private OnlineMember enemy;
    private FinishRaceEffect finishRaceEffect;
    private boolean host;
    private final LoadScreenCommand next;
    private OnlineMember player;
    private RaceDebugMenu raceDebugMenu;
    private final long raceId;
    private RaceResultWidget raceResultWidget;
    private float showAwardDelay;
    private float showAwardTimer;
    private SlowMotionEffect slowMotionEffect;
    private Sound soundLose;
    private Sound soundWin;
    private boolean spectrator;
    private int trackId;
    private NetRaceViewer viewer;
    private boolean waitForReady;
    private static final String TAG = NetRaceStage.class.getSimpleName();

    public NetRaceStage(SRScreenBase parent, long raceId, boolean isHost, boolean isSpectrator, TrackGroundInfo track, List<OnlineMember> members, LoadScreenCommand next) {
        super(parent, false);
        this.host = false;
        this.spectrator = false;
        this.waitForReady = false;
        this.trackId = -1;
        this.showAwardTimer = 0.0f;
        this.showAwardDelay = 0.0f;
        this.player = null;
        this.enemy = null;
        setPlayMainMusic(false);
        setCanShowLevelUp(false);
        hideHeader();
        this.raceId = raceId;
        this.next = next;
        this.host = isHost;
        this.spectrator = isSpectrator;
        TrackGround.Builder builder = new TrackGround.Builder();
        builder.setTrack(track);
        this.trackId = track.getTrack().getBaseId();
        WorldViewerConfig config = new WorldViewerConfig();
        config.timesOfDay = SRGame.getInstance().getUser().getWorld().getCurrentDayState();
        config.enableHeadlight = true;
        this.viewer = new NetRaceViewer(builder, config, raceId, this.host, this.spectrator);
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
        this.control.getConfig().showStopWatch = false;
        this.control.getConfig().showSpeed100 = false;
        this.control.hide();
        this.control.hideStats();
        this.soundWin = SRGame.getInstance().getSound(SRSounds.WIN);
        this.soundLose = SRGame.getInstance().getSound(SRSounds.LOSE);
        for (OnlineMember member : members) {
            switch (member.getType()) {
                case CLIENT:
                case HOST:
                    if (member.getId() == SRGame.getInstance().getUser().getId()) {
                        this.player = member;
                    } else {
                        this.enemy = member;
                    }
                    break;
            }
        }
        addListeners();
        showLoading("Waiting for other player...");
        subscribe(this);
    }

    private void addListeners() {
        addListener(new InputListener() { // from class: mobi.sr.game.stages.NetRaceStage.1
            @Override // com.badlogic.gdx.scenes.scene2d.InputListener
            public boolean keyDown(InputEvent event, int keycode) {
                return NetRaceStage.this.control != null ? NetRaceStage.this.control.handleKeyDown(event, keycode) : super.keyDown(event, keycode);
            }

            @Override // com.badlogic.gdx.scenes.scene2d.InputListener
            public boolean keyUp(InputEvent event, int keycode) {
                return NetRaceStage.this.control != null ? NetRaceStage.this.control.handleKeyUp(event, keycode) : super.keyUp(event, keycode);
            }
        });
        this.viewer.setListener(new NetRaceViewer.RaceViewerListener() { // from class: mobi.sr.game.stages.NetRaceStage.3
            @Override // mobi.sr.game.ui.viewer.NetRaceViewer.RaceViewerListener
            public void spectratorMode() {
                NetRaceStage.this.control.hideStats();
                NetRaceStage.this.control.hide();
            }

            @Override // mobi.sr.game.ui.viewer.NetRaceViewer.RaceViewerListener
            public void startRace() {
                NetRaceStage.this.handleStartRace();
            }

            @Override // mobi.sr.game.ui.viewer.NetRaceViewer.RaceViewerListener
            public void endRace() {
            }

            @Override // mobi.sr.game.ui.viewer.NetRaceViewer.RaceViewerListener
            public void playerFinished(float speed) {
                NetRaceStage.this.finishRaceEffect.play(null, new Object[0]);
                NetRaceStage.this.control.hide();
            }

            @Override // mobi.sr.game.ui.viewer.NetRaceViewer.RaceViewerListener
            public void heatingMode() {
                NetRaceStage.this.control.heatingMode();
            }

            @Override // mobi.sr.game.ui.viewer.NetRaceViewer.RaceViewerListener
            public void updateTiresTemp(float temp) {
                NetRaceStage.this.control.setTiresHeating(temp);
            }

            @Override // mobi.sr.game.ui.viewer.NetRaceViewer.RaceViewerListener
            public void timeTo100(float time) {
                NetRaceStage.this.control.setTime100(time);
            }

            @Override // mobi.sr.game.ui.viewer.NetRaceViewer.RaceViewerListener
            public void timeTo200(float time) {
                NetRaceStage.this.control.setTime200(time);
            }

            @Override // mobi.sr.game.ui.viewer.NetRaceViewer.RaceViewerListener
            public void userCarBroken() {
                NetRaceStage.this.control.showBrakeButton();
            }

            @Override // mobi.sr.game.ui.viewer.NetRaceViewer.RaceViewerListener
            public void countDown() {
                NetRaceStage.this.control.countDownMode();
            }

            @Override // mobi.sr.game.ui.viewer.NetRaceViewer.RaceViewerListener
            public void outOfTrack() {
                NetRaceStage.this.finishRaceEffect.play(null, new Object[0]);
                NetRaceStage.this.control.hide();
                NetRaceStage.this.control.hideStats();
                NetRaceStage.this.control.showBrakeButton();
                SRGame.getInstance().getOnlineController().updateMemberStatus(NetRaceStage.this.raceId, Online.OnlineMemberProto.MemberRaceStatus.DISQUALIFICATION);
            }
        });
        this.control.setListener(new RaceControl.RaceControlListener() { // from class: mobi.sr.game.stages.NetRaceStage.4
            @Override // mobi.sr.game.ui.race.control.RaceControl.RaceControlListener
            public void gasUp() {
                NetRaceStage.this.viewer.gasUp();
            }

            @Override // mobi.sr.game.ui.race.control.RaceControl.RaceControlListener
            public void gasDown() {
                NetRaceStage.this.viewer.gasDown();
            }

            @Override // mobi.sr.game.ui.race.control.RaceControl.RaceControlListener
            public void brakeUp() {
                NetRaceStage.this.viewer.brakeUp();
            }

            @Override // mobi.sr.game.ui.race.control.RaceControl.RaceControlListener
            public void brakeDown() {
                NetRaceStage.this.viewer.brakeDown();
            }

            @Override // mobi.sr.game.ui.race.control.RaceControl.RaceControlListener
            public void shiftUp() {
                NetRaceStage.this.viewer.shiftUp();
            }

            @Override // mobi.sr.game.ui.race.control.RaceControl.RaceControlListener
            public void shiftDown() {
                NetRaceStage.this.viewer.shiftDown();
            }

            @Override // mobi.sr.game.ui.race.control.RaceControl.RaceControlListener
            public void clutchDown() {
                NetRaceStage.this.viewer.clutchDown();
            }

            @Override // mobi.sr.game.ui.race.control.RaceControl.RaceControlListener
            public void clutchUp() {
                NetRaceStage.this.viewer.clutchUp();
            }

            @Override // mobi.sr.game.ui.race.control.RaceControl.RaceControlListener
            public void parkingBrakeDown() {
                NetRaceStage.this.viewer.handBrakeDown();
            }

            @Override // mobi.sr.game.ui.race.control.RaceControl.RaceControlListener
            public void parkingBrakeUp() {
                NetRaceStage.this.viewer.handBrakeUp();
            }

            @Override // mobi.sr.game.ui.race.control.RaceControl.RaceControlListener
            public void selectTransmission(TransmissionBlock.TransmissionMode mode) {
            }

            @Override // mobi.sr.game.ui.race.control.RaceControl.RaceControlListener
            public void brakeRace() {
                try {
                    SRGame.getInstance().getController().brakeRace();
                    if (NetRaceStage.this.next != null) {
                        NetRaceStage.this.next.load();
                    } else {
                        SRGame.getInstance().loadScreen(new GarageScreen(NetRaceStage.this.getGame()));
                    }
                } catch (GameException e) {
                    NetRaceStage.this.handleGameException(e);
                }
            }
        });
        this.raceResultWidget.setListener(new RaceResultWidget.RaceResultWidgetListener() { // from class: mobi.sr.game.stages.NetRaceStage.5
            @Override // mobi.sr.game.ui.race.RaceResultWidget.RaceResultWidgetListener
            public void retryClicked() {
                RaceAward raceAward = NetRaceStage.this.raceResultWidget.getRaceAward();
                Enemy enemy = raceAward.getEnemy();
                final StartParams params = new StartParams();
                params.setType(raceAward.getType());
                if (enemy != null) {
                    params.setEnemyId(enemy.getId());
                    params.setEnemySig(enemy.getCar().getSig());
                }
                params.setTrackId(NetRaceStage.this.trackId);
                params.setTournamentId(-1L);
                params.setUserSig(SRGame.getInstance().getUser().getGarage().getCurrentCar().getSig());
                NetRaceStage.this.showLoading(null);
                try {
                    SRGame.getInstance().getController().createRace(params, new GdxPackListener() { // from class: mobi.sr.game.stages.NetRaceStage.5.1
                        @Override // mobi.square.net.IGdxPackListener
                        public void onReceive(Pack pack) {
                            NetRaceStage.this.hideLoading();
                            if (!pack.isError()) {
                                try {
                                    SRGame.getInstance().getController().handleCreateRace(params, pack);
                                    NetRaceStage.this.raceResultWidget.hideRaceResult();
                                    NetRaceStage.this.control.setVisible(true);
                                    NetRaceStage.this.restart();
                                } catch (GameException e) {
                                    NetRaceStage.this.handleGameException(e);
                                }
                            }
                        }
                    });
                } catch (GameException ex) {
                    NetRaceStage.this.handleGameException(ex);
                }
            }

            @Override // mobi.sr.game.ui.race.RaceResultWidget.RaceResultWidgetListener
            public void continueClicked() {
                SRGame.getInstance().stopMusicRace();
                if (NetRaceStage.this.raceResultWidget.getRaceAward().getType() != RaceType.POINTS) {
                    if (NetRaceStage.this.raceResultWidget.getRaceAward().getType() != RaceType.CHALLENGE || NetRaceStage.this.raceResultWidget.getRaceAward().getResult() != RaceResult.WIN) {
                        if (NetRaceStage.this.next != null) {
                            NetRaceStage.this.next.load();
                            return;
                        } else {
                            SRGame.getInstance().loadScreen(new GarageScreen(NetRaceStage.this.getGame()));
                            return;
                        }
                    }
                    SRGame.getInstance().loadScreen(new GarageScreen(NetRaceStage.this.getGame()));
                    return;
                }
                SRGame.getInstance().loadScreen(new GarageScreen(NetRaceStage.this.getGame()));
            }
        });
    }

    @Handler
    public void handleRaceEvents(OnlineRaceEvent event) {
        System.out.println("NetRaceStage.handleRaceEvents");
        System.out.println("event = " + event);
        Online.OnlineRaceEventProto.RaceEventType type = event.getType();
        switch (type) {
            case HEATING:
                this.waitForReady = true;
                if (this.viewer.getPlayer() != null) {
                    this.viewer.getPlayer().getCarControl().startBehaviorUpdate();
                }
                if (this.viewer.getEnemy() != null) {
                    this.viewer.getEnemy().getCarControl().startBehaviorUpdate();
                }
                break;
            case COUNTDOWN:
                this.viewer.countdownState();
                break;
            case COUNTDOWN_START:
                this.viewer.playCountdown();
                break;
            case RACE:
                this.viewer.raceState();
                break;
            case FINISH:
                this.viewer.overState();
                break;
            case RESULT:
                handleEndRace(event.getAward(), event.getValue());
                break;
            case BRAKE:
                SRGame.getInstance().loadScreen(new GarageScreen(getGame()));
                break;
        }
    }

    @Override // mobi.sr.game.stages.GameStage, mobi.sr.game.stages.SRStageBase, com.badlogic.gdx.scenes.scene2d.Stage
    public void act(float delta) {
        if (this.waitForReady) {
            if (this.viewer.getPlayer().isCreated() && (this.viewer.getEnemy() == null || this.viewer.getEnemy().isCreated())) {
                hideLoading();
                this.viewer.getPlayer().getCarControl().startEngine();
                this.viewer.heatingState();
                this.waitForReady = false;
            } else {
                this.viewer.getPlayer().getCarControl().refillStaticData();
                if (this.viewer.getEnemy() != null) {
                    this.viewer.getEnemy().getCarControl().refillStaticData();
                }
            }
        }
        this.control.setProgress1(this.viewer.getProgressPlayer());
        if (this.viewer.getEnemy() != null) {
            this.control.setProgress2(this.viewer.getProgressEnemy());
        }
        this.showAwardTimer += delta;
        if (this.award != null && this.showAwardTimer >= this.showAwardDelay) {
            showEndRace(this.award);
            this.award = null;
            this.showAwardTimer = 0.0f;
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
        CarEntity entity = this.viewer.createPlayer(this.player);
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
        this.viewer.addHandlers();
        SRGame game = SRGame.getInstance();
        game.switchMusicRace();
        game.getOnlineController().updateMemberStatus(this.raceId, Online.OnlineMemberProto.MemberRaceStatus.LOADED);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void restart() {
        SRGame game = SRGame.getInstance();
        if (this.viewer.getEnemy() != null) {
            this.viewer.destroyCar(this.viewer.getEnemy());
        }
        if (this.viewer.getPlayer() != null) {
            this.viewer.destroyCar(this.viewer.getPlayer());
        }
        CarEntity entity = this.viewer.createPlayer(this.player);
        this.control.setGearType(game.getTransmissionMode());
        if (!game.isTransmissionSelected()) {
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
        this.viewer.addHandlers();
        game.getOnlineController().updateMemberStatus(this.raceId, Online.OnlineMemberProto.MemberRaceStatus.LOADED);
    }

    @Override // mobi.sr.game.stages.GameStage, mobi.square.lifecycle.StageBase
    public void onHide() {
        super.onHide();
        unsubscribe(this);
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
        unsubscribe(this);
        SRGame game = SRGame.getInstance();
        game.getOnlineController().updateMemberStatus(this.raceId, Online.OnlineMemberProto.MemberRaceStatus.DISCONNECTED);
        game.getOnlineController().exitLobby();
        this.viewer.dispose();
        SRSound soundWin = game.getSound(SRSounds.WIN);
        if (soundWin != null) {
            soundWin.dispose();
        }
        SRSound soundLose = game.getSound(SRSounds.LOSE);
        if (soundLose != null) {
            soundLose.dispose();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleStartRace() {
        this.control.raceMode();
    }

    private void handleEndRace(RaceAward award, float delay) {
        this.award = award;
        this.showAwardDelay = delay;
        this.showAwardTimer = 0.0f;
        this.control.hideStats();
        this.control.setVisible(false);
    }

    private void showEndRace(RaceAward raceAward) {
        this.raceResultWidget.setVisible(true);
        this.raceResultWidget.showRaceResult(raceAward, raceAward.getUserTime());
        if (raceAward.getResult() == RaceResult.WIN && this.soundWin != null) {
            this.soundWin.play();
        } else if (raceAward.getResult() == RaceResult.LOST && this.soundLose != null) {
            this.soundLose.play();
        }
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
