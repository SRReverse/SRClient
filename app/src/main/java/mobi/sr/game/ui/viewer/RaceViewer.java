package mobi.sr.game.ui.viewer;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import mobi.sr.common.enums.TrackType;
import mobi.sr.common.proto.compiled.CarDataContainer;
import mobi.sr.game.car.physics.CarData;
import mobi.sr.game.car.physics.part.engine.TransmissionBlock;
import mobi.sr.game.car.sounds.CarSoundFactory;
import mobi.sr.game.event.RaceStartReadyEvent;
import mobi.sr.game.event.RaceTimerEvent;
import mobi.sr.game.event.WorldCarEvent;
import mobi.sr.game.event.WorldRaceEvent;
import mobi.sr.game.ground.TrackGround;
import mobi.sr.game.ui.race.CountdownWidget;
import mobi.sr.game.ui.race.RaceControl;
import mobi.sr.game.ui.viewer.base.CarEntity;
import mobi.sr.game.ui.viewer.base.GroundBuilder;
import mobi.sr.game.ui.viewer.base.WorldViewer;
import mobi.sr.game.ui.viewer.base.WorldViewerConfig;
import mobi.sr.game.world.handler.RaceSlowMotionHandler;
import mobi.sr.game.world.handler.RaceTimerHandler;
import mobi.sr.game.world.handler.ReadyRaceHandler;
import mobi.sr.game.world.handler.StartRaceHandler;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.race.behavior.Behavior;
import mobi.sr.logic.race.behavior.RaceEvent;
import mobi.sr.logic.race.enemies.Enemy;
import net.engio.mbassy.listener.Handler;
import net.engio.mbassy.listener.Invoke;

/* JADX INFO: loaded from: classes.dex */
public class RaceViewer extends WorldViewer implements RaceControl.RaceControlListener {
    private RaceCamera camera;
    private CountdownWidget countdownWidget;
    private StateBase currentState;
    private float currentTimePlayer;
    private float endTime;
    private float endTimeEnemy;
    private CarEntity enemy;
    private float finishTimeEnemy;
    private float finishTimePlayer;
    private boolean finishedByEnemy;
    private boolean finishedByPlayer;
    private TrackGround ground;
    private RaceViewerListener listener;
    private CarEntity player;
    private Behavior playerBehavior;
    private int playerSoundType;
    private float randomTime;
    private boolean readyToStart;
    private int slowHandle;
    private boolean slowMotion;
    private boolean speed100recorded;
    private boolean speed200recorded;
    private int startHandle;
    private float startTime;
    private int timerHandler;
    private static final String TAG = RaceViewer.class.getSimpleName();

    /* JADX INFO: loaded from: classes3.dex */
    public static class RaceViewerConfig extends WorldViewerConfig {
    }

    /* JADX INFO: loaded from: classes3.dex */
    public interface RaceViewerListener {
        void countDown();

        void endRace();

        void heatingMode();

        void outOfTrack();

        void playerFinished(float f);

        void startRace();

        void timeTo100(float f);

        void timeTo200(float f);

        void updateTiresTemp(float f);

        void userCarBroken();
    }

    public RaceViewer(GroundBuilder builder, RaceViewerConfig config) {
        super(builder, config);
        this.speed100recorded = false;
        this.speed200recorded = false;
        this.slowMotion = false;
        this.playerSoundType = 0;
        this.ground = (TrackGround) getGround();
        this.countdownWidget = CountdownWidget.newInstance();
        this.countdownWidget.setFillParent(true);
        this.countdownWidget.setTouchable(Touchable.disabled);
        addActor(this.countdownWidget);
        this.finishTimePlayer = 0.0f;
        this.finishTimeEnemy = 0.0f;
        this.camera = new RaceCamera();
        this.currentState = new WaitState();
        setTimesOfDay(config.timesOfDay);
        this.randomTime = ((float) Math.random()) * 17.0f;
    }

    public void restart() {
        this.finishTimePlayer = 0.0f;
        this.finishTimeEnemy = 0.0f;
        this.speed100recorded = false;
        this.speed200recorded = false;
        this.readyToStart = false;
        this.finishedByPlayer = false;
        this.finishedByEnemy = false;
        this.randomTime = ((float) Math.random()) * 17.0f;
        this.currentState = new WaitState();
        this.endTime = 0.0f;
        this.endTimeEnemy = 0.0f;
    }

    @Override // mobi.sr.game.ui.viewer.base.WorldViewer, mobi.sr.game.ui.base.Container
    protected void onSubscribeReady() {
        subscribe(this);
    }

    @Handler(delivery = Invoke.Asynchronously)
    public void handleRaceTimerEvent(final RaceTimerEvent event) {
        Gdx.app.postRunnable(new Runnable() { // from class: mobi.sr.game.ui.viewer.RaceViewer.1
            @Override // java.lang.Runnable
            public void run() {
                float gameTime = event.getTime();
                switch (AnonymousClass4.$SwitchMap$mobi$sr$game$event$RaceTimerEvent$TimerType[event.getType().ordinal()]) {
                    case 1:
                        RaceViewer.this.startTime = gameTime;
                        break;
                    case 2:
                        if (event.getPid().equals(RaceViewer.this.getPlayer().getPid())) {
                            if (RaceViewer.this.listener != null) {
                                RaceViewer.this.finishTimePlayer = gameTime - RaceViewer.this.startTime;
                                RaceViewer.this.currentTimePlayer = RaceViewer.this.finishTimePlayer;
                                RaceViewer.this.finishedByPlayer = true;
                                RaceViewer.this.endTime = gameTime;
                                RaceViewer.this.listener.playerFinished(RaceViewer.this.getPlayer().getCarData().getSpeed());
                            }
                        } else {
                            RaceViewer.this.finishTimeEnemy = gameTime - RaceViewer.this.startTime;
                            RaceViewer.this.endTimeEnemy = gameTime;
                            RaceViewer.this.finishedByEnemy = true;
                        }
                        break;
                    case 3:
                        if (!RaceViewer.this.speed100recorded) {
                            RaceViewer.this.speed100recorded = true;
                            if (RaceViewer.this.listener != null) {
                                RaceViewer.this.listener.timeTo100(gameTime - RaceViewer.this.startTime);
                            }
                        }
                        break;
                    case 4:
                        if (!RaceViewer.this.speed200recorded) {
                            RaceViewer.this.speed200recorded = true;
                            if (RaceViewer.this.listener != null) {
                                RaceViewer.this.listener.timeTo200(gameTime - RaceViewer.this.startTime);
                            }
                        }
                        break;
                }
            }
        });
    }

    @Handler(delivery = Invoke.Asynchronously)
    public void handleRaceStartReadyEvent(RaceStartReadyEvent event) {
        this.readyToStart = true;
        Gdx.app.postRunnable(new Runnable() { // from class: mobi.sr.game.ui.viewer.RaceViewer.2
            @Override // java.lang.Runnable
            public void run() {
                RaceViewer.this.playerBehavior.setTiresHeat(Math.max(RaceViewer.this.getPlayer().getCarData().getFrontWheelTemperature(), RaceViewer.this.getPlayer().getCarData().getRearWheelTemperature()));
                RaceViewer.this.playerBehavior.setFrontTiresHeat(RaceViewer.this.getPlayer().getCarData().getFrontWheelTemperature());
                RaceViewer.this.playerBehavior.setRearTiresHeat(RaceViewer.this.getPlayer().getCarData().getRearWheelTemperature());
            }
        });
    }

    @Override // mobi.sr.game.ui.viewer.base.WorldViewer
    @Handler
    public void handleCarEvent(final WorldCarEvent event) {
        super.handleCarEvent(event);
        Gdx.app.postRunnable(new Runnable() { // from class: mobi.sr.game.ui.viewer.RaceViewer.3
            @Override // java.lang.Runnable
            public void run() {
                switch (AnonymousClass4.$SwitchMap$mobi$sr$common$proto$compiled$CarDataContainer$WorldEventProto$WorldEventType[event.getEventType().ordinal()]) {
                    case 1:
                        if (event.getPid().equals(RaceViewer.this.getPlayer().getPid()) && RaceViewer.this.listener != null) {
                            RaceViewer.this.listener.userCarBroken();
                            break;
                        }
                        break;
                }
            }
        });
    }

    /* JADX INFO: renamed from: mobi.sr.game.ui.viewer.RaceViewer$4, reason: invalid class name */
    /* JADX INFO: loaded from: classes3.dex */
    static /* synthetic */ class AnonymousClass4 {
        static final /* synthetic */ int[] $SwitchMap$mobi$sr$game$event$RaceTimerEvent$TimerType;

        static {
            try {
                $SwitchMap$mobi$sr$common$proto$compiled$CarDataContainer$WorldEventProto$WorldEventType[CarDataContainer.WorldEventProto.WorldEventType.BROKEN.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                $SwitchMap$mobi$sr$common$proto$compiled$CarDataContainer$WorldEventProto$WorldEventType[CarDataContainer.WorldEventProto.WorldEventType.SLOW_MOTION_START.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            try {
                $SwitchMap$mobi$sr$common$proto$compiled$CarDataContainer$WorldEventProto$WorldEventType[CarDataContainer.WorldEventProto.WorldEventType.SLOW_MOTION_END.ordinal()] = 3;
            } catch (NoSuchFieldError e3) {
            }
            $SwitchMap$mobi$sr$game$event$RaceTimerEvent$TimerType = new int[RaceTimerEvent.TimerType.values().length];
            try {
                $SwitchMap$mobi$sr$game$event$RaceTimerEvent$TimerType[RaceTimerEvent.TimerType.START.ordinal()] = 1;
            } catch (NoSuchFieldError e4) {
            }
            try {
                $SwitchMap$mobi$sr$game$event$RaceTimerEvent$TimerType[RaceTimerEvent.TimerType.FINISH.ordinal()] = 2;
            } catch (NoSuchFieldError e5) {
            }
            try {
                $SwitchMap$mobi$sr$game$event$RaceTimerEvent$TimerType[RaceTimerEvent.TimerType.TO_100.ordinal()] = 3;
            } catch (NoSuchFieldError e6) {
            }
            try {
                $SwitchMap$mobi$sr$game$event$RaceTimerEvent$TimerType[RaceTimerEvent.TimerType.TO_200.ordinal()] = 4;
            } catch (NoSuchFieldError e7) {
            }
        }
    }

    @Handler
    public void onHandleSlowMotionEvent(WorldRaceEvent event) {
        switch (event.getEventType()) {
            case SLOW_MOTION_START:
                this.slowMotion = true;
                break;
            case SLOW_MOTION_END:
                this.slowMotion = false;
                break;
        }
    }

    @Override // mobi.sr.game.ui.viewer.base.WorldViewer, mobi.sr.game.ui.base.Container, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        super.act(delta);
        if (this.currentState != null) {
            this.currentState.update(delta);
        }
        this.camera.update(getPlayer().getCarData(), this.slowMotion, delta);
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

    public CarEntity createPlayer(UserCar userCar, TransmissionBlock.TransmissionMode transmissionMode) {
        this.player = createCar(userCar, 3.0f, 0.1f, 0.0f);
        this.player.getCarControl().setTransmissionMode(transmissionMode);
        this.playerBehavior = new Behavior(transmissionMode.getId());
        this.playerSoundType = userCar.getConfig().SOUND_TYPE;
        return this.player;
    }

    public void createEnemy(Enemy enemyCar) {
        UserCar userCar = enemyCar.getCar();
        this.enemy = createCar(userCar, 3.0f, 0.15f, 1.2f, false);
        this.enemy.getCarControl().setBehavior(enemyCar.getBehavior());
        this.enemy.getCarControl().lockDestroyTires(true);
    }

    public void addHandlers() {
        if (this.timerHandler > 0) {
            getWorldManager().removeHandler(this.timerHandler);
        }
        this.timerHandler = getWorldManager().addHandler(new RaceTimerHandler(getPlayer().getPid(), getEnemy() != null ? getEnemy().getPid() : null));
        if (this.slowHandle > 0) {
            getWorldManager().removeHandler(this.slowHandle);
        }
        if (this.enemy != null) {
            this.slowHandle = getWorldManager().addHandler(new RaceSlowMotionHandler(this.player.getPid(), this.enemy.getPid()));
        }
        if (this.startHandle > 0) {
            getWorldManager().removeHandler(this.startHandle);
        }
        this.startHandle = getWorldManager().addHandler(new ReadyRaceHandler(this.player.getPid(), this.enemy != null ? this.enemy.getPid() : null));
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

    public float getFinishTimePlayer() {
        return this.finishTimePlayer;
    }

    public float getCurrentTimePlayer() {
        return this.currentTimePlayer;
    }

    public float getFinishTimeEnemy() {
        return this.finishTimeEnemy;
    }

    public float getStartTime() {
        return this.startTime;
    }

    public float getEndTime() {
        return this.endTime + this.randomTime;
    }

    public float getEndTimeEnemy() {
        return this.endTimeEnemy - this.randomTime;
    }

    public float getRandomTime() {
        return this.randomTime;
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

    public Behavior getPlayerBehavior() {
        return this.playerBehavior;
    }

    public void setListener(RaceViewerListener listener) {
        this.listener = listener;
    }

    @Override // mobi.sr.game.ui.viewer.base.WorldViewer, com.badlogic.gdx.utils.Disposable
    public void dispose() {
        super.dispose();
        if (this.timerHandler > 0) {
            getWorldManager().removeHandler(this.timerHandler);
        }
        if (this.slowHandle > 0) {
            getWorldManager().removeHandler(this.slowHandle);
        }
        if (this.startHandle > 0) {
            getWorldManager().removeHandler(this.startHandle);
        }
    }

    /* JADX INFO: loaded from: classes3.dex */
    public static class RaceCamera {
        private static final float UPDATE = 0.025f;
        private final Vector2 cameraPosition = new Vector2();
        private final Vector2 cameraShakeOffset = new Vector2();
        private float time = 0.0f;

        public void update(CarData carData, boolean slowMotion, float delta) {
            this.cameraPosition.set(carData.getCameraPosition());
            if (!slowMotion) {
                float acc = carData.getAcceleration();
                boolean isOnGround = carData.isOnGround();
                this.time += delta;
                if (isOnGround && this.time >= UPDATE) {
                    float vibroSpeed = 0.0f;
                    float vibro = 0.0f;
                    if (acc > 0.0f) {
                        if (carData.getSpeed() > 160) {
                            vibroSpeed = MathUtils.lerp(0.0f, 0.01f, (carData.getSpeed() - 160) / 300.0f);
                        }
                        vibro = vibroSpeed;
                    } else if ((acc < 0.0f && carData.isFrontBraking()) || carData.isFrontBraking()) {
                        float vibroSpeed2 = MathUtils.lerp(0.0f, 0.01f, carData.getSpeed() / 200.0f);
                        float vibroG = Math.abs(carData.getAcceleration() * 0.001f);
                        vibro = Math.min(vibroSpeed2, vibroG);
                    }
                    this.cameraShakeOffset.x = MathUtils.random(-vibro, vibro) * 0.5f;
                    this.cameraShakeOffset.y = MathUtils.random(-vibro, vibro);
                    this.time = 0.0f;
                }
                this.cameraPosition.x += this.cameraShakeOffset.x;
                this.cameraPosition.y += this.cameraShakeOffset.y;
            }
        }

        public Vector2 getCameraPosition() {
            return this.cameraPosition;
        }
    }

    /* JADX INFO: loaded from: classes3.dex */
    private class WaitState extends StateBase {
        private boolean started;

        WaitState() {
            super();
            this.started = false;
            RaceViewer.this.overAllEffects();
            RaceViewer.this.getWorldManager().setTimeScale(1.0f);
        }

        @Override // mobi.sr.game.ui.viewer.RaceViewer.StateBase
        public void update(float delta) {
            CarEntity carPlayer = RaceViewer.this.getPlayer();
            if (carPlayer != null && this.started) {
                if (!(carPlayer.getCarData().getRearWheelBodyPosition().x < 0.3f) || RaceViewer.this.listener == null) {
                    if (RaceViewer.this.listener != null) {
                        RaceViewer.this.listener.updateTiresTemp(carPlayer.getObd2().getTiresTemp());
                    }
                    if (RaceViewer.this.readyToStart) {
                        RaceViewer.this.currentState = RaceViewer.this.new CountdownState();
                        return;
                    }
                    return;
                }
                RaceViewer.this.listener.outOfTrack();
                RaceViewer.this.currentState = RaceViewer.this.new OverState();
            }
        }

        @Override // mobi.sr.game.ui.viewer.RaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void gasDown() {
            if (!this.started || (RaceViewer.this.getPlayer() != null && !RaceViewer.this.getPlayer().getCarData().isStarted())) {
                RaceViewer.this.getWorldManager().postData(RaceViewer.this.startHandle, true);
                this.started = true;
                if (RaceViewer.this.listener != null) {
                    RaceViewer.this.listener.heatingMode();
                }
            }
            if (RaceViewer.this.getPlayer() == null || RaceViewer.this.readyToStart) {
                return;
            }
            RaceViewer.this.getPlayer().getCarControl().accelerate(1.0f);
        }

        @Override // mobi.sr.game.ui.viewer.RaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void gasUp() {
            if (RaceViewer.this.getPlayer() == null || RaceViewer.this.readyToStart) {
                return;
            }
            RaceViewer.this.getPlayer().getCarControl().accelerate(0.0f);
        }

        @Override // mobi.sr.game.ui.viewer.RaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void brakeDown() {
            if (RaceViewer.this.getPlayer() == null || RaceViewer.this.readyToStart) {
                return;
            }
            RaceViewer.this.getPlayer().getCarControl().brake(1.0f);
        }

        @Override // mobi.sr.game.ui.viewer.RaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void brakeUp() {
            if (RaceViewer.this.getPlayer() == null || RaceViewer.this.readyToStart) {
                return;
            }
            RaceViewer.this.getPlayer().getCarControl().brake(0.0f);
        }

        @Override // mobi.sr.game.ui.viewer.RaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void shiftUp() {
            if (RaceViewer.this.getPlayer() != null && RaceViewer.this.getPlayer().getCarData().getCurrentGear() < 1 && !RaceViewer.this.readyToStart) {
                RaceViewer.this.getPlayer().getCarControl().shiftUp();
            }
        }

        @Override // mobi.sr.game.ui.viewer.RaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void shiftDown() {
            if (RaceViewer.this.getPlayer() == null || RaceViewer.this.readyToStart) {
                return;
            }
            RaceViewer.this.getPlayer().getCarControl().shiftDown();
        }

        @Override // mobi.sr.game.ui.viewer.RaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void clutchDown() {
            if (RaceViewer.this.getPlayer() == null || RaceViewer.this.readyToStart) {
                return;
            }
            RaceViewer.this.getPlayer().getCarControl().setClutch(true);
        }

        @Override // mobi.sr.game.ui.viewer.RaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void clutchUp() {
            if (RaceViewer.this.getPlayer() == null || RaceViewer.this.readyToStart) {
                return;
            }
            RaceViewer.this.getPlayer().getCarControl().setClutch(false);
        }

        @Override // mobi.sr.game.ui.viewer.RaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void handBrakeDown() {
            if (RaceViewer.this.getPlayer() != null && !RaceViewer.this.readyToStart) {
                RaceViewer.this.getPlayer().getCarControl().setHandBraking(true);
            }
        }

        @Override // mobi.sr.game.ui.viewer.RaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void handBrakeUp() {
            if (RaceViewer.this.getPlayer() != null && !RaceViewer.this.readyToStart) {
                RaceViewer.this.getPlayer().getCarControl().setHandBraking(false);
            }
        }
    }

    /* JADX INFO: loaded from: classes3.dex */
    private class OverState extends StateBase {
        OverState() {
            super();
        }

        @Override // mobi.sr.game.ui.viewer.RaceViewer.StateBase
        public void update(float delta) {
            if (RaceViewer.this.getPlayer() != null && RaceViewer.this.getPlayer().getCarData().getSpeed() <= 5) {
                RaceViewer.this.getPlayer().getCarControl().stopEngine();
            }
            if (RaceViewer.this.getEnemy() != null) {
                RaceViewer.this.getEnemy().getCarControl().setNeutral();
                RaceViewer.this.getEnemy().getCarControl().accelerate(0.0f);
                RaceViewer.this.getEnemy().getCarControl().setHandBraking(true);
                RaceViewer.this.getEnemy().getCarControl().stopEngine();
            }
        }
    }

    /* JADX INFO: loaded from: classes3.dex */
    private class RaceState extends StateBase {
        private static final int BROKEN = 2;
        private static final int DUMMY = -1;
        private static final int FINISHED = 5;
        private static final int FINISHING = 4;
        private static final int RACE = 1;
        private static final int TURNED_OVER = 3;
        private int enemyState;
        private float overTime;
        private int playerState;

        public RaceState() {
            super();
            this.playerState = 1;
            this.enemyState = RaceViewer.this.getEnemy() == null ? -1 : 1;
            this.overTime = 0.0f;
        }

        private boolean isOver(int state) {
            return state == 5 || state == -1;
        }

        @Override // mobi.sr.game.ui.viewer.RaceViewer.StateBase
        public void update(float delta) {
            this.playerState = updateCarState(RaceViewer.this.getPlayer(), this.playerState);
            this.enemyState = updateCarState(RaceViewer.this.getEnemy(), this.enemyState);
            float gameTime = RaceViewer.this.getGameTime();
            if (this.playerState == 1 || this.playerState == 2 || this.playerState == 3) {
                RaceViewer.this.currentTimePlayer = gameTime - (RaceViewer.this.startTime > 0.0f ? RaceViewer.this.startTime : gameTime);
                RaceViewer.this.endTime = gameTime;
            }
            if (this.enemyState == 1 || this.enemyState == 2 || this.enemyState == 3) {
                RaceViewer.this.finishTimeEnemy = gameTime - (RaceViewer.this.startTime > 0.0f ? RaceViewer.this.startTime : gameTime);
                RaceViewer.this.endTimeEnemy = gameTime;
            }
            if (isOver(this.playerState)) {
                this.overTime += delta;
                if (this.overTime >= 0.5f) {
                    if (RaceViewer.this.listener != null) {
                        RaceViewer.this.listener.endRace();
                    }
                    RaceViewer.this.getWorldManager().removeHandler(RaceViewer.this.slowHandle);
                    RaceViewer.this.currentState = RaceViewer.this.new OverState();
                }
            }
        }

        private int updateCarState(CarEntity entity, int state) {
            boolean alreadyFinished = true;
            if (state == -1 || entity == null) {
                return -1;
            }
            if (state == 1) {
                boolean player = entity.equals(RaceViewer.this.getPlayer());
                if ((!player || !RaceViewer.this.finishedByPlayer) && (player || !RaceViewer.this.finishedByEnemy)) {
                    alreadyFinished = false;
                }
                if (alreadyFinished || entity.getCarData().getFrontWheelBodyPosition().x >= RaceViewer.this.ground.getFinishLine()) {
                    entity.getCarControl().accelerate(0.0f);
                    entity.getCarControl().brake(1.0f);
                    return 4;
                }
                if (entity.getCarData().isBroken()) {
                    entity.getCarControl().accelerate(0.0f);
                    return 2;
                }
                if (entity.getCarData().isTurnedOver()) {
                    return 3;
                }
                return state;
            }
            if (state != 4) {
                return state;
            }
            if (entity.getCarData().getFrontWheelBodyPosition().x >= RaceViewer.this.ground.getStopLine()) {
                entity.getCarControl().stop();
                return 5;
            }
            if (entity.getCarData().getSpeed() < 5) {
                return 5;
            }
            return state;
        }

        @Override // mobi.sr.game.ui.viewer.RaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void gasDown() {
            if (this.playerState == 1) {
                RaceViewer.this.getPlayer().getCarControl().accelerate(1.0f);
                if (RaceViewer.this.playerBehavior != null) {
                    RaceViewer.this.playerBehavior.addEvent(RaceEvent.GAS_DOWN, RaceViewer.this.getGameTime() - RaceViewer.this.startTime);
                }
            }
        }

        @Override // mobi.sr.game.ui.viewer.RaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void gasUp() {
            if (this.playerState == 1) {
                RaceViewer.this.getPlayer().getCarControl().accelerate(0.0f);
                if (RaceViewer.this.playerBehavior != null) {
                    RaceViewer.this.playerBehavior.addEvent(RaceEvent.GAS_UP, RaceViewer.this.getGameTime() - RaceViewer.this.startTime);
                }
            }
        }

        @Override // mobi.sr.game.ui.viewer.RaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void brakeDown() {
            if (this.playerState == 1 || this.playerState == 2) {
                RaceViewer.this.getPlayer().getCarControl().brake(1.0f);
                if (RaceViewer.this.playerBehavior != null) {
                    RaceViewer.this.playerBehavior.addEvent(RaceEvent.BRAKE_DOWN, RaceViewer.this.getGameTime() - RaceViewer.this.startTime);
                }
            }
        }

        @Override // mobi.sr.game.ui.viewer.RaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void brakeUp() {
            if (this.playerState == 1 || this.playerState == 2) {
                RaceViewer.this.getPlayer().getCarControl().brake(0.0f);
                if (RaceViewer.this.playerBehavior != null) {
                    RaceViewer.this.playerBehavior.addEvent(RaceEvent.BRAKE_UP, RaceViewer.this.getGameTime() - RaceViewer.this.startTime);
                }
            }
        }

        @Override // mobi.sr.game.ui.viewer.RaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void shiftUp() {
            if (this.playerState == 1) {
                RaceViewer.this.getPlayer().getCarControl().shiftUp();
                if (RaceViewer.this.playerBehavior != null) {
                    RaceViewer.this.playerBehavior.addEvent(RaceEvent.SHIFT_UP, RaceViewer.this.getGameTime() - RaceViewer.this.startTime);
                }
            }
        }

        @Override // mobi.sr.game.ui.viewer.RaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void shiftDown() {
            if (this.playerState == 1) {
                RaceViewer.this.getPlayer().getCarControl().shiftDown();
                if (RaceViewer.this.playerBehavior != null) {
                    RaceViewer.this.playerBehavior.addEvent(RaceEvent.SHIFT_DOWN, RaceViewer.this.getGameTime() - RaceViewer.this.startTime);
                }
            }
        }

        @Override // mobi.sr.game.ui.viewer.RaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void clutchDown() {
            if (this.playerState == 1) {
                RaceViewer.this.getPlayer().getCarControl().setClutch(true);
                if (RaceViewer.this.playerBehavior != null) {
                    RaceViewer.this.playerBehavior.addEvent(RaceEvent.CLUTCH_DOWN, RaceViewer.this.getGameTime() - RaceViewer.this.startTime);
                }
            }
        }

        @Override // mobi.sr.game.ui.viewer.RaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void clutchUp() {
            if (this.playerState == 1) {
                RaceViewer.this.getPlayer().getCarControl().setClutch(false);
                if (RaceViewer.this.playerBehavior != null) {
                    RaceViewer.this.playerBehavior.addEvent(RaceEvent.CLUTCH_UP, RaceViewer.this.getGameTime() - RaceViewer.this.startTime);
                }
            }
        }

        @Override // mobi.sr.game.ui.viewer.RaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void handBrakeDown() {
        }

        @Override // mobi.sr.game.ui.viewer.RaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void handBrakeUp() {
        }
    }

    /* JADX INFO: loaded from: classes3.dex */
    private class CountdownState extends StateBase {
        private float autoStart;
        private boolean started;
        private float time;

        public CountdownState() {
            super();
            this.autoStart = 3.0f;
            this.started = false;
            this.time = 3.0f;
        }

        @Override // mobi.sr.game.ui.viewer.RaceViewer.StateBase
        public void update(float delta) {
            if (RaceViewer.this.listener != null) {
                if (!this.started) {
                    this.autoStart -= delta;
                    if (RaceViewer.this.getPlayer() != null) {
                        RaceViewer.this.getPlayer().getCarControl().setNeutral();
                        RaceViewer.this.getPlayer().getCarControl().setHandBraking(true);
                        RaceViewer.this.getPlayer().getCarControl().accelerate(0.0f);
                    }
                    if (RaceViewer.this.getEnemy() != null) {
                        RaceViewer.this.getEnemy().getCarControl().setNeutral();
                        RaceViewer.this.getEnemy().getCarControl().brake(0.0f);
                        RaceViewer.this.getEnemy().getCarControl().setHandBraking(true);
                        RaceViewer.this.getEnemy().getCarControl().accelerate(0.0f);
                    }
                    if (RaceViewer.this.getPlayer() != null) {
                        RaceViewer.this.listener.updateTiresTemp(RaceViewer.this.getPlayer().getObd2().getTiresTemp());
                    }
                    if (this.autoStart <= 0.0f) {
                        startCountdown();
                        return;
                    }
                    return;
                }
                this.time -= delta;
                if (this.time <= 0.0f) {
                    RaceViewer.this.listener.startRace();
                    RaceViewer.this.getWorldManager().addHandler(new StartRaceHandler(RaceViewer.this.getPlayer().getPid(), RaceViewer.this.getEnemy() != null ? RaceViewer.this.getEnemy().getPid() : null));
                    RaceViewer.this.playerBehavior.setStartRpm(RaceViewer.this.getPlayer().getCarData().getEngineRpm());
                    RaceViewer.this.currentState = RaceViewer.this.new RaceState();
                    return;
                }
                RaceViewer.this.getPlayer().getCarControl().setNeutral();
                RaceViewer.this.getPlayer().getCarControl().setHandBraking(true);
                if (RaceViewer.this.getEnemy() != null) {
                    RaceViewer.this.getEnemy().getCarControl().setNeutral();
                    RaceViewer.this.getEnemy().getCarControl().setHandBraking(true);
                    RaceViewer.this.getEnemy().getCarControl().accelerate(1.0f);
                    RaceViewer.this.getEnemy().getCarControl().updateBehaviorRpm();
                }
            }
        }

        @Override // mobi.sr.game.ui.viewer.RaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void gasDown() {
            startCountdown();
            RaceViewer.this.getPlayer().getCarControl().accelerate(1.0f);
        }

        @Override // mobi.sr.game.ui.viewer.RaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void gasUp() {
            RaceViewer.this.getPlayer().getCarControl().accelerate(0.0f);
        }

        @Override // mobi.sr.game.ui.viewer.RaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void brakeDown() {
        }

        @Override // mobi.sr.game.ui.viewer.RaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void brakeUp() {
        }

        @Override // mobi.sr.game.ui.viewer.RaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void shiftUp() {
        }

        @Override // mobi.sr.game.ui.viewer.RaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void shiftDown() {
        }

        @Override // mobi.sr.game.ui.viewer.RaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void clutchDown() {
        }

        @Override // mobi.sr.game.ui.viewer.RaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void clutchUp() {
        }

        @Override // mobi.sr.game.ui.viewer.RaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void handBrakeDown() {
        }

        @Override // mobi.sr.game.ui.viewer.RaceViewer.StateBase, mobi.sr.game.ui.race.RaceControl.RaceControlListener
        public void handBrakeUp() {
        }

        private void startCountdown() {
            if (!this.started) {
                this.started = true;
                if (RaceViewer.this.getEnemy() != null) {
                    RaceViewer.this.getEnemy().getCarControl().startEngine();
                    RaceViewer.this.getEnemy().getCarControl().accelerate(1.0f);
                }
                if (!RaceViewer.this.getPlayer().getObd2().isEngineStarted()) {
                    RaceViewer.this.getPlayer().getCarControl().startEngine();
                }
                RaceViewer.this.countdownWidget.play(null, new Object[0]);
                if (RaceViewer.this.listener != null) {
                    RaceViewer.this.listener.countDown();
                }
            }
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
