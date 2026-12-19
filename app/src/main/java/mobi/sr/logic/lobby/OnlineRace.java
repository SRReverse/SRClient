package mobi.sr.logic.lobby;

import com.badlogic.gdx.math.Vector2;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.locks.ReentrantLock;
import mobi.square.common.net.Pack;
import mobi.sr.common.net.methods.Methods;
import mobi.sr.common.proto.compiled.CarDataContainer;
import mobi.sr.common.proto.compiled.CarEvent;
import mobi.sr.common.proto.compiled.Online;
import mobi.sr.game.car.physics.CarObject;
import mobi.sr.game.car.physics.CarParams;
import mobi.sr.game.car.physics.data.WorldCarControl;
import mobi.sr.game.ground.physics.IGround;
import mobi.sr.game.world.WorldEvent;
import mobi.sr.game.world.WorldManager;
import mobi.sr.game.world.WorldObjectType;
import mobi.sr.game.world.WorldWorker;
import mobi.sr.game.world.handler.NetReadyRaceHandler;
import mobi.sr.game.world.handler.SendCarDataHandler;
import mobi.sr.lobby.Endpoint;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.lobby.state.LoadingState;
import mobi.sr.logic.lobby.state.OnlineRaceState;
import mobi.sr.logic.lobby.state.OverState;
import mobi.sr.logic.race.net.CarNetEvent;
import mobi.sr.logic.race.track.Track;
import net.engio.mbassy.bus.MBassador;
import net.engio.mbassy.bus.config.BusConfiguration;
import net.engio.mbassy.bus.config.Feature;
import net.engio.mbassy.bus.error.IPublicationErrorHandler;
import net.engio.mbassy.bus.error.PublicationError;

/* JADX INFO: loaded from: classes3.dex */
public class OnlineRace {
    private LobbyConfig config;
    private OnlineRaceEndpoint endpoint;
    private long lobbyId;
    private List<OnlineMember> members;
    private int netReadyRaceHandlerId;
    private long raceId;
    private Track track;
    private int workerId;
    private long raceStartTime = 0;
    private List<CarObject> cars = new ArrayList();
    private OnlineRaceState currentState = new LoadingState(this);
    private MBassador<WorldEvent> bus = new MBassador<>(new BusConfiguration().addFeature(Feature.SyncPubSub.Default()).addFeature(Feature.AsynchronousHandlerInvocation.Default()).addFeature(Feature.AsynchronousMessageDispatch.Default()).addPublicationErrorHandler(new IPublicationErrorHandler() { // from class: mobi.sr.logic.lobby.OnlineRace.1
        @Override // net.engio.mbassy.bus.error.IPublicationErrorHandler
        public void handleError(PublicationError error) {
            error.getCause().printStackTrace();
        }
    }));

    public OnlineRace(long raceId, long lobbyId, List<OnlineMember> members, Track track, LobbyConfig config) {
        this.raceId = 0L;
        this.members = null;
        this.track = null;
        this.raceId = raceId;
        this.lobbyId = lobbyId;
        this.members = new ArrayList(members);
        this.track = track;
        this.config = config;
    }

    public OnlineRaceState getCurrentState() {
        return this.currentState;
    }

    public int getWorkerId() {
        return this.workerId;
    }

    public List<CarObject> getCars() {
        return this.cars;
    }

    public void init() {
        for (OnlineMember member : this.members) {
            switch (member.getType()) {
                case TEST:
                    member.setRaceStatus(Online.OnlineMemberProto.MemberRaceStatus.LOADED);
                    break;
                default:
                    member.setRaceStatus(Online.OnlineMemberProto.MemberRaceStatus.LOADING);
                    break;
            }
        }
        this.endpoint = new OnlineRaceEndpoint(this, this.members);
        if (this.config.isServerWorld()) {
            createWorld();
        }
        OnlineRaceEvent event = new OnlineRaceEvent(this.raceId, Online.OnlineRaceEventProto.RaceEventType.LOADING);
        event.setMembers(this.members);
        event.setTrack(this.track);
        sendEvent(event);
    }

    public synchronized void updateMemberStatus(long memberId, Online.OnlineMemberProto.MemberRaceStatus status) {
        this.currentState.updateMemberStatus(this.members, memberId, status);
        Set<Online.OnlineMemberProto.MemberRaceStatus> breakStatuses = EnumSet.of(Online.OnlineMemberProto.MemberRaceStatus.DISCONNECTED, Online.OnlineMemberProto.MemberRaceStatus.DISQUALIFICATION);
        if (breakStatuses.contains(status)) {
            for (OnlineMember member : this.members) {
                if (member.getId() == memberId) {
                    setBreakState();
                    break;
                }
            }
        }
    }

    public void changeState(OnlineRaceState state) {
        this.currentState = state;
    }

    public void onCarNetEvent(OnlineMember member, CarNetEvent event) {
        long gameTime = System.currentTimeMillis() - this.raceStartTime;
        long delay = event.getType() == CarEvent.CarEventProto.CarEventType.CONTROL ? this.config.getCarEventDelay() : this.config.getCarDataDelay();
        event.setTimestamp(this.currentState.isStarted() ? delay + gameTime : 0L);
        synchronized (this.endpoint.getListeners()) {
            for (Endpoint.CarNetEventListener listener : this.endpoint.getListeners()) {
                listener.onCarNetEvent(event);
            }
        }
        if (this.currentState.processNetEvent(event)) {
            event.setProcessed(true);
            this.endpoint.send(event);
        }
    }

    public void setBreakState() {
        destroyWorld();
        OverState overState = new OverState(this);
        changeState(overState);
        OnlineRaceEvent event = new OnlineRaceEvent(getRaceId(), Online.OnlineRaceEventProto.RaceEventType.BRAKE);
        sendEvent(event);
        LobbyManager.getInstance().destroyLobby(this.lobbyId);
    }

    public long getRaceId() {
        return this.raceId;
    }

    public List<OnlineMember> getMembers() {
        return this.members;
    }

    public MBassador<WorldEvent> getBus() {
        return this.bus;
    }

    public OnlineRaceEndpoint getEndpoint() {
        return this.endpoint;
    }

    public void createWorld() {
        WorldManager manager = WorldManager.getInstance();
        WorldWorker worldWorker = manager.obtainAvailable();
        this.workerId = worldWorker.getId();
        ReentrantLock lock = manager.getLock(this.workerId);
        lock.lock();
        try {
            System.out.println("workerId = " + this.workerId);
            manager.createWorld(this.workerId);
            System.out.println("world created");
            manager.createGround(this.workerId, IGround.GroundType.TRACK, this.track);
            System.out.println("ground created");
            Vector2 position = new Vector2(3.0f, 0.7f);
            int handler = manager.addHandler(this.workerId, new SendCarDataHandler(this.endpoint));
            for (OnlineMember member : this.members) {
                UserCar userCar = member.getCar();
                System.out.println("userCar = " + userCar.getId());
                CarParams params = new CarParams().setBaseId(userCar.getBaseId()).setCarId(userCar.getId()).setEndpoint(this.endpoint).setPosition(position.cpy()).setRaceId(this.raceId).setConfig(userCar.getConfig()).setSig(userCar.getSig()).setUseCamera(true);
                CarObject carObject = manager.createCar(this.workerId, WorldObjectType.SERVER, params);
                this.cars.add(carObject);
                System.out.println("carObject.getPid() = " + carObject.getPid());
                manager.postData(this.workerId, handler, carObject.getPid());
            }
            lock.unlock();
            this.netReadyRaceHandlerId = manager.addHandler(this.workerId, new NetReadyRaceHandler(this.cars.get(0).getPid(), this.cars.get(1).getPid(), this.endpoint));
        } catch (Throwable th) {
            lock.unlock();
            throw th;
        }
    }

    public void destroyWorld() {
        System.out.println("OnlineRace.destroyWorld");
        WorldManager manager = WorldManager.getInstance();
        if (this.workerId > 0) {
            ReentrantLock lock = manager.getLock(this.workerId);
            lock.lock();
            try {
                if (this.netReadyRaceHandlerId > 0) {
                    manager.removeHandler(this.workerId, this.netReadyRaceHandlerId);
                }
                for (CarObject carObject : this.cars) {
                    manager.destroyCar(this.workerId, carObject);
                }
                this.cars.clear();
                System.out.println("remove all handler");
                manager.removeAllHandlers(this.workerId);
                System.out.println("destroy ground");
                manager.destroyGround(this.workerId);
                System.out.println("destroy world");
                manager.destroyWorld(this.workerId);
                this.netReadyRaceHandlerId = -1;
                this.workerId = -1;
            } finally {
                lock.unlock();
            }
        }
    }

    public long getRaceStartTime() {
        return this.raceStartTime;
    }

    public void setRaceStartTime(long raceStartTime) {
        this.raceStartTime = raceStartTime;
        if (this.config.isServerWorld()) {
            for (CarObject carObject : this.cars) {
                carObject.getControl().startBehaviorUpdate();
            }
        }
    }

    public LobbyConfig getConfig() {
        return this.config;
    }

    public synchronized void sendEvent(OnlineRaceEvent event) {
        for (OnlineMember member : this.members) {
            if (member.getType() != Online.OnlineMemberProto.OnlineMemberType.TEST) {
                if (member.getChannel() == null || !member.getChannel().isOpen()) {
                    member.setRaceStatus(Online.OnlineMemberProto.MemberRaceStatus.DISCONNECTED);
                } else {
                    Pack pack = Pack.newInstance(Methods.onOnlineRaceEvent);
                    pack.writeBytes(event.toProto().toByteArray());
                    member.getChannel().writeAndFlush(pack.toByteBuff());
                }
            }
        }
    }

    public void sendEvent(OnlineMember member, OnlineRaceEvent event) {
        if (member.getType() != Online.OnlineMemberProto.OnlineMemberType.TEST) {
            if (member.getChannel() == null || !member.getChannel().isOpen()) {
                member.setRaceStatus(Online.OnlineMemberProto.MemberRaceStatus.DISCONNECTED);
                return;
            }
            Pack pack = Pack.newInstance(Methods.onOnlineRaceEvent);
            pack.writeBytes(event.toProto().toByteArray());
            member.getChannel().writeAndFlush(pack.toByteBuff());
        }
    }

    public void sendControlEvent(CarDataContainer.CarControlProto.CarControlType type, long carId, float value) {
        CarNetEvent event = new CarNetEvent().setType(CarEvent.CarEventProto.CarEventType.CONTROL).setTimestamp(System.currentTimeMillis()).setControl(WorldCarControl.of(type).setCarId(carId).setValue(value));
        getEndpoint().send(event);
    }

    public boolean isStarted() {
        return this.currentState.isStarted();
    }
}
