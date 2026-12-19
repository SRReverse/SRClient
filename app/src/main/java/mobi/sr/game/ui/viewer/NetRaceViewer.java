package mobi.sr.game.ui.viewer;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import mobi.sr.common.enums.TrackType;
import mobi.sr.common.proto.compiled.CarDataContainer;
import mobi.sr.game.SRGame;
import mobi.sr.game.car.physics.CarParams;
import mobi.sr.game.car.sounds.CarSoundFactory;
import mobi.sr.game.event.WorldCarEvent;
import mobi.sr.game.ground.TrackGround;
import mobi.sr.game.ui.race.CountdownWidget;
import mobi.sr.game.ui.race.RaceControl;
import mobi.sr.game.ui.viewer.base.CarEntity;
import mobi.sr.game.ui.viewer.base.GroundBuilder;
import mobi.sr.game.ui.viewer.base.WorldViewer;
import mobi.sr.game.ui.viewer.base.WorldViewerConfig;
import mobi.sr.game.world.WorldObjectType;
import mobi.sr.game.world.handler.NetCountdownHandler;
import mobi.sr.game.world.handler.NetRaceTimerHandler;
import mobi.sr.game.world.handler.NetReadyRaceHandler;
import mobi.sr.game.world.handler.NetStartRaceHandler;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.lobby.OnlineMember;
import net.engio.mbassy.listener.Handler;

/* JADX INFO: loaded from: classes.dex */
public class NetRaceViewer extends WorldViewer implements RaceControl.RaceControlListener {
    private RaceCamera camera;
    private CountdownWidget countdownWidget;
    private StateBase currentState;
    private CarEntity enemy;
    private TrackGround ground;
    private boolean host;
    private RaceViewerListener listener;
    private int netReadyRaceHandlerId;
    private int netTimeHandlerId;
    private CarEntity player;
    private int playerSoundType;
    private long raceId;
    private boolean spectrator;
    private static final String TAG = NetRaceViewer.class.getSimpleName();

    /* JADX INFO: loaded from: classes3.dex */
    public interface RaceViewerListener {
        void countDown();

        void endRace();

        void heatingMode();

        void outOfTrack();

        void playerFinished(float f);

        void spectratorMode();

        void startRace();

        void timeTo100(float f);

        void timeTo200(float f);

        void updateTiresTemp(float f);

        void userCarBroken();
    }

    public NetRaceViewer(GroundBuilder builder, WorldViewerConfig config, long raceId, boolean isHost, boolean isSpectrator) {
        super(builder, config);
        this.netReadyRaceHandlerId = 0;
        this.netTimeHandlerId = 0;
        this.playerSoundType = 0;
        this.ground = (TrackGround) getGround();
        this.countdownWidget = CountdownWidget.newInstance();
        this.countdownWidget.setFillParent(true);
        this.countdownWidget.setTouchable(Touchable.disabled);
        addActor(this.countdownWidget);
        this.camera = new RaceCamera();
        this.currentState = new LoadingState();
        setTimesOfDay(config.timesOfDay);
        this.raceId = raceId;
        this.host = isHost;
        this.spectrator = isSpectrator;
    }

    public void restart() {
        this.currentState = new LoadingState();
    }

    public void heatingState() {
        this.currentState = new HeatingState();
        if (this.listener != null) {
            this.listener.heatingMode();
        }
    }

    public void countdownState() {
        this.currentState = new CountdownState();
        if (this.listener != null) {
            this.listener.countDown();
        }
        if (this.host) {
            String ppid = this.player == null ? null : this.player.getPid();
            String epid = this.enemy == null ? null : this.enemy.getPid();
            getWorldManager().addHandler(new NetCountdownHandler(ppid, epid, SRGame.getInstance().getOnlineController().getEndpoint()));
        }
    }

    public void playCountdown() {
        this.countdownWidget.play(null, new Object[0]);
    }

    public void raceState() {
        this.currentState = new RaceState();
        if (this.listener != null) {
            this.listener.startRace();
        }
        if (this.host) {
            String ppid = this.player == null ? null : this.player.getPid();
            String epid = this.enemy == null ? null : this.enemy.getPid();
            getWorldManager().addHandler(new NetStartRaceHandler(ppid, epid));
            if (this.netTimeHandlerId > 0) {
                getWorldManager().removeHandler(this.netTimeHandlerId);
            }
            this.netTimeHandlerId = getWorldManager().addHandler(new NetRaceTimerHandler(ppid, epid, SRGame.getInstance().getOnlineController().getEndpoint()));
        }
    }

    public void overState() {
        this.currentState = new OverState();
        if (this.listener != null) {
            this.listener.playerFinished(0.0f);
        }
    }

    @Override // mobi.sr.game.ui.viewer.base.WorldViewer, mobi.sr.game.ui.base.Container
    protected void onSubscribeReady() {
        subscribe(this);
    }

    @Override // mobi.sr.game.ui.viewer.base.WorldViewer
    @Handler
    public void handleCarEvent(final WorldCarEvent event) {
        super.handleCarEvent(event);
        Gdx.app.postRunnable(new Runnable() { // from class: mobi.sr.game.ui.viewer.NetRaceViewer.1
            @Override // java.lang.Runnable
            public void run() {
                switch (AnonymousClass2.$SwitchMap$mobi$sr$common$proto$compiled$CarDataContainer$WorldEventProto$WorldEventType[event.getEventType().ordinal()]) {
                    case 1:
                        if (event.getCarId() == NetRaceViewer.this.player.getUserCar().getId() && NetRaceViewer.this.listener != null) {
                            NetRaceViewer.this.listener.userCarBroken();
                            break;
                        }
                        break;
                }
            }
        });
    }

    /* JADX INFO: renamed from: mobi.sr.game.ui.viewer.NetRaceViewer$2, reason: invalid class name */
    /* JADX INFO: loaded from: classes3.dex */
    static /* synthetic */ class AnonymousClass2 {
        static final /* synthetic */ int[] $SwitchMap$mobi$sr$common$proto$compiled$CarDataContainer$WorldEventProto$WorldEventType = new int[CarDataContainer.WorldEventProto.WorldEventType.values().length];

        static {
            try {
                $SwitchMap$mobi$sr$common$proto$compiled$CarDataContainer$WorldEventProto$WorldEventType[CarDataContainer.WorldEventProto.WorldEventType.BROKEN.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
        }
    }

    @Override // mobi.sr.game.ui.viewer.base.WorldViewer, mobi.sr.game.ui.base.Container, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        super.act(delta);
        if (this.currentState != null) {
            this.currentState.update(delta);
        }
        this.camera.update(getPlayer());
        getWorldCamera().setWorldX(this.camera.getCameraPosition().x - (getWorldCamera().getWorldWidth() * 0.4f));
        getWorldCamera().setWorldY(this.camera.getCameraPosition().y - (getWorldCamera().getWorldHeight() * 0.4f));
        if (this.player != null && this.player.isCreated() && !this.player.getCarSound().isInitialized()) {
            this.player.setCarSound(CarSoundFactory.create(this.playerSoundType, this.player));
            TrackType trackType = TrackType.ASPHALT;
            try {
                trackType = ((TrackGround) TrackGround.class.cast(getGround())).getTrackType();
            } catch (Exception e) {
                e.printStackTrace();
            }
            this.player.getCarSound().initializeSounds(trackType);
        }
    }

    public CarEntity createPlayer(OnlineMember member) {
        UserCar userCar = member.getCar();
        Vector2 position = new Vector2(3.0f, 0.7f);
        CarParams params = new CarParams();
        params.setBaseId(userCar.getBaseId());
        params.setCarId(userCar.getId());
        params.setConfig(userCar.getConfig());
        params.setEndpoint(SRGame.getInstance().getOnlineController().getEndpoint());
        params.setPosition(position);
        params.setUseCamera(true);
        params.setRaceId(this.raceId);
        this.player = createCar(userCar, this.host ? WorldObjectType.HOST : WorldObjectType.CLIENT, params, 0.0f, true);
        this.player.getCarControl().setTransmissionMode(SRGame.getInstance().getTransmissionMode());
        this.playerSoundType = userCar.getConfig().SOUND_TYPE;
        return this.player;
    }

    public CarEntity createEnemy(OnlineMember member) {
        UserCar userCar = member.getCar();
        Vector2 position = new Vector2(3.0f, 0.7f);
        CarParams params = new CarParams();
        params.setBaseId(userCar.getBaseId());
        params.setCarId(userCar.getId());
        params.setConfig(userCar.getConfig());
        params.setEndpoint(SRGame.getInstance().getOnlineController().getEndpoint());
        params.setPosition(position);
        params.setUseCamera(true);
        params.setRaceId(this.raceId);
        this.enemy = createCar(userCar, this.host ? WorldObjectType.HOST : WorldObjectType.CLIENT, params, 1.2f, true);
        return this.enemy;
    }

    public void addHandlers() {
        if (this.host) {
            String ppid = this.player == null ? null : this.player.getPid();
            String epid = this.enemy == null ? null : this.enemy.getPid();
            if (this.netReadyRaceHandlerId > 0) {
                getWorldManager().removeHandler(this.netReadyRaceHandlerId);
            }
            this.netReadyRaceHandlerId = getWorldManager().addHandler(new NetReadyRaceHandler(ppid, epid, SRGame.getInstance().getOnlineController().getEndpoint()));
        }
    }

    @Override // mobi.sr.game.ui.viewer.base.WorldViewer, com.badlogic.gdx.utils.Disposable
    public void dispose() {
        super.dispose();
    }

    @Override // mobi.sr.game.ui.viewer.base.WorldViewer, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
    }

    @Override // mobi.sr.game.ui.race.RaceControl.RaceControlListener
    public void gasDown() {
        if (this.currentState != null) {
            this.currentState.gasDown();
        }
    }

    @Override // mobi.sr.game.ui.race.RaceControl.RaceControlListener
    public void gasUp() {
        if (this.currentState != null) {
            this.currentState.gasUp();
        }
    }

    @Override // mobi.sr.game.ui.race.RaceControl.RaceControlListener
    public void brakeDown() {
        if (this.currentState != null) {
            this.currentState.brakeDown();
        }
    }

    @Override // mobi.sr.game.ui.race.RaceControl.RaceControlListener
    public void brakeUp() {
        if (this.currentState != null) {
            this.currentState.brakeUp();
        }
    }

    @Override // mobi.sr.game.ui.race.RaceControl.RaceControlListener
    public void shiftUp() {
        if (this.currentState != null) {
            this.currentState.shiftUp();
        }
    }

    @Override // mobi.sr.game.ui.race.RaceControl.RaceControlListener
    public void shiftDown() {
        if (this.currentState != null) {
            this.currentState.shiftDown();
        }
    }

    @Override // mobi.sr.game.ui.race.RaceControl.RaceControlListener
    public void clutchDown() {
        if (this.currentState != null) {
            this.currentState.clutchDown();
        }
    }

    @Override // mobi.sr.game.ui.race.RaceControl.RaceControlListener
    public void clutchUp() {
        if (this.currentState != null) {
            this.currentState.clutchUp();
        }
    }

    @Override // mobi.sr.game.ui.race.RaceControl.RaceControlListener
    public void handBrakeDown() {
        if (this.currentState != null) {
            this.currentState.handBrakeDown();
        }
    }

    @Override // mobi.sr.game.ui.race.RaceControl.RaceControlListener
    public void handBrakeUp() {
        if (this.currentState != null) {
            this.currentState.handBrakeUp();
        }
    }

    public CarEntity getEnemy() {
        return this.enemy;
    }

    public CarEntity getPlayer() {
        return this.player;
    }

    private float getProgress(CarEntity carEntity) {
        if (carEntity == null) {
            return 0.0f;
        }
        Vector2 position = carEntity.getCarData().getFrontWheelBodyPosition();
        float start = this.ground.getStart();
        float distance = this.ground.getDistance();
        float progress = MathUtils.clamp(position.x, start, start + distance) - start;
        return progress / distance;
    }

    public float getProgressPlayer() {
        return getProgress(this.player);
    }

    public float getProgressEnemy() {
        return getProgress(this.enemy);
    }

    private float getBrakingDistance(CarEntity entity) {
        float carX = entity.getCarData().getFrontWheelBodyPosition().x;
        if (carX < this.ground.getFinishLine()) {
            return 0.0f;
        }
        return carX - this.ground.getFinishLine();
    }

    public float getBrakingDistancePlayer() {
        return getBrakingDistance(getPlayer());
    }

    public float getBrakingDistanceEnemy() {
        return getBrakingDistance(getEnemy());
    }

    public void setListener(RaceViewerListener listener) {
        this.listener = listener;
    }

    /* JADX INFO: loaded from: classes3.dex */
    public static class RaceCamera {
        private final Vector2 cameraPosition = new Vector2();

        public void update(CarEntity car) {
            this.cameraPosition.set(car.getCarData().getCameraPosition());
        }

        public Vector2 getCameraPosition() {
            return this.cameraPosition;
        }
    }

    /* JADX INFO: loaded from: classes3.dex */
    private class LoadingState extends StateBase {
        private LoadingState() {
            super();
        }
    }

    /* JADX INFO: loaded from: classes3.dex */
    private class HeatingState extends StateBase {
        HeatingState() {
            super();
            NetRaceViewer.this.overAllEffects();
            NetRaceViewer.this.getWorldManager().setTimeScale(1.0f);
        }

        @Override // mobi.sr.game.ui.viewer.NetRaceViewer.StateBase
        public void update(float delta) {
            if (NetRaceViewer.this.player.isCreated()) {
                if (NetRaceViewer.this.listener != null) {
                    NetRaceViewer.this.listener.updateTiresTemp(NetRaceViewer.this.player.getObd2().getTiresTemp());
                }
                if (NetRaceViewer.this.player.getCarData().getRearWheelBodyPosition().x < 0.3f && NetRaceViewer.this.listener != null) {
                    NetRaceViewer.this.listener.outOfTrack();
                    NetRaceViewer.this.currentState = NetRaceViewer.this.new OverState();
                }
            }
        }

        @Override // mobi.sr.game.ui.viewer.NetRaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void gasDown() {
            if (NetRaceViewer.this.player != null) {
                NetRaceViewer.this.player.getCarControl().accelerate(1.0f);
            }
        }

        @Override // mobi.sr.game.ui.viewer.NetRaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void gasUp() {
            if (NetRaceViewer.this.player != null) {
                NetRaceViewer.this.player.getCarControl().accelerate(0.0f);
            }
        }

        @Override // mobi.sr.game.ui.viewer.NetRaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void brakeDown() {
            if (NetRaceViewer.this.player != null) {
                NetRaceViewer.this.player.getCarControl().brake(1.0f);
            }
        }

        @Override // mobi.sr.game.ui.viewer.NetRaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void brakeUp() {
            if (NetRaceViewer.this.player != null) {
                NetRaceViewer.this.player.getCarControl().brake(0.0f);
            }
        }

        @Override // mobi.sr.game.ui.viewer.NetRaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void shiftUp() {
            if (NetRaceViewer.this.player != null) {
                NetRaceViewer.this.player.getCarControl().shiftUp();
            }
        }

        @Override // mobi.sr.game.ui.viewer.NetRaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void shiftDown() {
            if (NetRaceViewer.this.player != null) {
                NetRaceViewer.this.player.getCarControl().shiftDown();
            }
        }

        @Override // mobi.sr.game.ui.viewer.NetRaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void clutchDown() {
            if (NetRaceViewer.this.player != null) {
                NetRaceViewer.this.player.getCarControl().setClutch(true);
            }
        }

        @Override // mobi.sr.game.ui.viewer.NetRaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void clutchUp() {
            if (NetRaceViewer.this.player != null) {
                NetRaceViewer.this.player.getCarControl().setClutch(false);
            }
        }

        @Override // mobi.sr.game.ui.viewer.NetRaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void handBrakeDown() {
        }

        @Override // mobi.sr.game.ui.viewer.NetRaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void handBrakeUp() {
        }
    }

    /* JADX INFO: loaded from: classes3.dex */
    private class OverState extends StateBase {
        OverState() {
            super();
        }

        @Override // mobi.sr.game.ui.viewer.NetRaceViewer.StateBase
        public void update(float delta) {
        }
    }

    /* JADX INFO: loaded from: classes3.dex */
    private class RaceState extends StateBase {
        public RaceState() {
            super();
        }

        @Override // mobi.sr.game.ui.viewer.NetRaceViewer.StateBase
        public void update(float delta) {
        }

        @Override // mobi.sr.game.ui.viewer.NetRaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void gasDown() {
            if (NetRaceViewer.this.player != null) {
                NetRaceViewer.this.player.getCarControl().accelerate(1.0f);
            }
        }

        @Override // mobi.sr.game.ui.viewer.NetRaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void gasUp() {
            if (NetRaceViewer.this.player != null) {
                NetRaceViewer.this.player.getCarControl().accelerate(0.0f);
            }
        }

        @Override // mobi.sr.game.ui.viewer.NetRaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void brakeDown() {
            if (NetRaceViewer.this.player != null) {
                NetRaceViewer.this.player.getCarControl().brake(1.0f);
            }
        }

        @Override // mobi.sr.game.ui.viewer.NetRaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void brakeUp() {
            if (NetRaceViewer.this.player != null) {
                NetRaceViewer.this.player.getCarControl().brake(0.0f);
            }
        }

        @Override // mobi.sr.game.ui.viewer.NetRaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void shiftUp() {
            if (NetRaceViewer.this.player != null) {
                NetRaceViewer.this.player.getCarControl().shiftUp();
            }
        }

        @Override // mobi.sr.game.ui.viewer.NetRaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void shiftDown() {
            if (NetRaceViewer.this.player != null) {
                NetRaceViewer.this.player.getCarControl().shiftDown();
            }
        }

        @Override // mobi.sr.game.ui.viewer.NetRaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void clutchDown() {
            if (NetRaceViewer.this.player != null) {
                NetRaceViewer.this.player.getCarControl().setClutch(true);
            }
        }

        @Override // mobi.sr.game.ui.viewer.NetRaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void clutchUp() {
            if (NetRaceViewer.this.player != null) {
                NetRaceViewer.this.player.getCarControl().setClutch(false);
            }
        }

        @Override // mobi.sr.game.ui.viewer.NetRaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void handBrakeDown() {
        }

        @Override // mobi.sr.game.ui.viewer.NetRaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void handBrakeUp() {
        }
    }

    /* JADX INFO: loaded from: classes3.dex */
    private class CountdownState extends StateBase {
        public CountdownState() {
            super();
        }

        @Override // mobi.sr.game.ui.viewer.NetRaceViewer.StateBase
        public void update(float delta) {
        }

        @Override // mobi.sr.game.ui.viewer.NetRaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void gasDown() {
            if (NetRaceViewer.this.player != null) {
                NetRaceViewer.this.player.getCarControl().accelerate(1.0f);
            }
        }

        @Override // mobi.sr.game.ui.viewer.NetRaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void gasUp() {
            if (NetRaceViewer.this.player != null) {
                NetRaceViewer.this.player.getCarControl().accelerate(0.0f);
            }
        }

        @Override // mobi.sr.game.ui.viewer.NetRaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void brakeDown() {
        }

        @Override // mobi.sr.game.ui.viewer.NetRaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void brakeUp() {
        }

        @Override // mobi.sr.game.ui.viewer.NetRaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void shiftUp() {
        }

        @Override // mobi.sr.game.ui.viewer.NetRaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void shiftDown() {
        }

        @Override // mobi.sr.game.ui.viewer.NetRaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void clutchDown() {
        }

        @Override // mobi.sr.game.ui.viewer.NetRaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void clutchUp() {
        }

        @Override // mobi.sr.game.ui.viewer.NetRaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void handBrakeDown() {
        }

        @Override // mobi.sr.game.ui.viewer.NetRaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void handBrakeUp() {
        }
    }

    /* JADX INFO: loaded from: classes3.dex */
    private abstract class StateBase implements RaceControl.RaceControlListener {
        private StateBase() {
        }

        public void update(float delta) {
        }

        @Override // mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void gasDown() {
        }

        @Override // mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void gasUp() {
        }

        @Override // mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void brakeDown() {
        }

        @Override // mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void brakeUp() {
        }

        @Override // mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void shiftUp() {
        }

        @Override // mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void shiftDown() {
        }

        @Override // mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void clutchDown() {
        }

        @Override // mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void clutchUp() {
        }

        @Override // mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void handBrakeDown() {
        }

        @Override // mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void handBrakeUp() {
        }
    }
}
