package mobi.sr.logic.lobby;

import io.netty.channel.Channel;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.EnumSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.LobbyEventContainer;
import mobi.sr.common.proto.compiled.Online;
import mobi.sr.logic.race.net.CarNetEvent;
import mobi.sr.logic.race.track.Track;
import mobi.sr.logic.user.User;
import org.apache.commons.configuration2.tree.DefaultExpressionEngineSymbols;

/* JADX INFO: loaded from: classes3.dex */
public class Lobby implements ProtoConvertor<Online.LobbyProto> {
    public static final int MAX_LOG_ENTRIES = 50;
    private LobbyConfig config;
    private TimerTask goTask;
    private long id;
    private BlockingQueue<LobbyLog> logs;
    private LobbyManager manager;
    private List<OnlineMember> members;
    private OnlineMember owner;
    private OnlineRace race;
    private AtomicLong raceCounter;
    private AtomicBoolean raceInited;
    private Online.LobbyProto.LobbyStatus status;
    private Timer timer;
    private Track track;

    public Lobby() {
        this.status = Online.LobbyProto.LobbyStatus.OPEN;
        this.raceCounter = new AtomicLong();
        this.timer = null;
        this.members = Collections.synchronizedList(new ArrayList());
        this.race = null;
        this.raceInited = new AtomicBoolean(false);
        this.logs = new LinkedBlockingQueue(50);
    }

    public Lobby(long id, LobbyManager manager, LobbyConfig config) {
        this.status = Online.LobbyProto.LobbyStatus.OPEN;
        this.raceCounter = new AtomicLong();
        this.timer = null;
        this.members = Collections.synchronizedList(new ArrayList());
        this.race = null;
        this.raceInited = new AtomicBoolean(false);
        this.logs = new LinkedBlockingQueue(50);
        this.id = id;
        this.manager = manager;
        this.config = config;
        if (manager != null && config != null) {
            config.setServerWorld(true);
            this.track = manager.generateTrack(config.getTrackId(), config.getDistance(), config.getBrakeDistance(), config.getTimesOfDay());
            this.timer = new Timer("lobby-" + id + "-timer");
            updateGoTask();
        }
    }

    public static Lobby newInstance(Online.LobbyProto proto) {
        Lobby lobby = new Lobby();
        lobby.fromProto(proto);
        return lobby;
    }

    public long getId() {
        return this.id;
    }

    public List<OnlineMember> getMembers() {
        return this.members;
    }

    public void addLog(LobbyEventContainer.LobbyLogProto.LobbyLogLevel level, LobbyEventContainer.LobbyLogProto.LobbyLogType type, String message) {
        LobbyLog log = new LobbyLog().setDate(new Date()).setLevel(level).setType(type).setMessage(message);
        if (this.logs.remainingCapacity() == 0) {
            this.logs.poll();
        }
        if (!this.logs.offer(log)) {
            addLog(level, type, message);
        }
        for (OnlineMember onlineMember : this.members) {
        }
    }

    public List<LobbyLog> getLogs() {
        return new LinkedList(this.logs);
    }

    void join(User user, Channel channel) {
        System.out.println("Lobby.join");
        System.out.println("user = [" + user + "], channel = [" + channel + DefaultExpressionEngineSymbols.DEFAULT_ATTRIBUTE_END);
        boolean ownerAssigned = false;
        OnlineMember member = new OnlineMember(user.getInfo(), user.getGarage().getCurrentCar(), channel);
        member.setLobbyStatus(Online.OnlineMemberProto.MemberLobbyStatus.ONLINE);
        this.members.add(member);
        member.setType(Online.OnlineMemberProto.OnlineMemberType.CLIENT);
        if (this.config.isServerWorld()) {
            member.setType(Online.OnlineMemberProto.OnlineMemberType.CLIENT);
        } else if (this.owner == null) {
            member.setType(Online.OnlineMemberProto.OnlineMemberType.HOST);
            this.owner = member;
            ownerAssigned = true;
        }
        synchronized (this.members) {
            for (OnlineMember onlineMember : this.members) {
                if (onlineMember.equals(member)) {
                    this.manager.sendEvent(onlineMember.getChannel(), new LobbyEvent(this, LobbyEventContainer.LobbyEventProto.LobbyEventType.JOINED));
                } else {
                    this.manager.sendEvent(onlineMember.getChannel(), new LobbyEvent(this, LobbyEventContainer.LobbyEventProto.LobbyEventType.UPDATED));
                }
            }
        }
        if (!this.config.isServerWorld() && ownerAssigned && this.owner != null) {
            this.manager.sendEvent(this.owner.getChannel(), new LobbyEvent(this, LobbyEventContainer.LobbyEventProto.LobbyEventType.SET_HOST));
        }
    }

    public void exit(User user) {
        System.out.println("Lobby.exit");
        System.out.println("user = [" + user + DefaultExpressionEngineSymbols.DEFAULT_ATTRIBUTE_END);
        OnlineMember member = findMember(user);
        if (member != null) {
            if (this.owner != null && user.getId() == this.owner.getId()) {
                this.owner = null;
            }
            this.members.remove(member);
            if (member.getChannel().isOpen()) {
                this.manager.sendEvent(member.getChannel(), new LobbyEvent(this, LobbyEventContainer.LobbyEventProto.LobbyEventType.EXITED));
            }
            synchronized (this.members) {
                for (OnlineMember onlineMember : this.members) {
                    this.manager.sendEvent(onlineMember.getChannel(), new LobbyEvent(this, LobbyEventContainer.LobbyEventProto.LobbyEventType.UPDATED));
                }
            }
            if (this.race != null) {
                this.race.updateMemberStatus(member.getId(), Online.OnlineMemberProto.MemberRaceStatus.DISCONNECTED);
            }
        }
    }

    void ready(User user, boolean ready) {
        System.out.println("Lobby.ready");
        System.out.println("user = [" + user + "], ready = [" + ready + DefaultExpressionEngineSymbols.DEFAULT_ATTRIBUTE_END);
        OnlineMember member = findMember(user);
        if (member != null) {
            EnumSet<Online.OnlineMemberProto.MemberLobbyStatus> allowed = EnumSet.of(Online.OnlineMemberProto.MemberLobbyStatus.READY, Online.OnlineMemberProto.MemberLobbyStatus.ONLINE);
            Online.OnlineMemberProto.MemberLobbyStatus status = ready ? Online.OnlineMemberProto.MemberLobbyStatus.READY : Online.OnlineMemberProto.MemberLobbyStatus.ONLINE;
            if (allowed.contains(member.getLobbyStatus()) && !member.getLobbyStatus().equals(status)) {
                member.setLobbyStatus(status);
                synchronized (this.members) {
                    for (OnlineMember onlineMember : this.members) {
                        this.manager.sendEvent(onlineMember.getChannel(), new LobbyEvent(this, LobbyEventContainer.LobbyEventProto.LobbyEventType.UPDATED));
                    }
                }
                checkStartConditions();
            }
        }
    }

    public void updateMemberRaceStatus(long raceId, long memberId, Online.OnlineMemberProto.MemberRaceStatus status) {
        if (this.race != null) {
            this.race.updateMemberStatus(memberId, status);
        }
    }

    void readyToRace(User user, boolean ready) {
        System.out.println("Lobby.readyToRace");
        System.out.println("user = [" + user + "], ready = [" + ready + DefaultExpressionEngineSymbols.DEFAULT_ATTRIBUTE_END);
    }

    void pauseRace(User user, boolean pause) {
    }

    void readyToGo(long carId, boolean ready) {
        System.out.println("Lobby.readyToGo");
        System.out.println("carId = [" + carId + "], ready = [" + ready + DefaultExpressionEngineSymbols.DEFAULT_ATTRIBUTE_END);
    }

    void setRaceStartTime(float startTime) {
    }

    void setRaceFinishTime(long carId, LobbyEventContainer.MemberResultProto.FinishStatus status, float finishTime) {
        System.out.println("Lobby.setFinishRaceTime");
        System.out.println("carId = [" + carId + "], finishTime = [" + finishTime + DefaultExpressionEngineSymbols.DEFAULT_ATTRIBUTE_END);
    }

    public OnlineMember find(User user) {
        synchronized (this.members) {
            for (OnlineMember member : this.members) {
                if (user.getId() == member.getId()) {
                    return member;
                }
            }
            return null;
        }
    }

    public void handleCarEvent(OnlineMember member, CarNetEvent event) {
        if (this.race != null) {
            this.race.onCarNetEvent(member, event);
        }
    }

    void onDestroy() {
    }

    void onUpdate() {
    }

    private OnlineMember findMember(User user) {
        synchronized (this.members) {
            for (OnlineMember member : this.members) {
                if (user.getId() == member.getId()) {
                    return member;
                }
            }
            return null;
        }
    }

    private OnlineRace buildRace(List<OnlineMember> members, Track track, LobbyConfig config) {
        return new OnlineRace(this.raceCounter.incrementAndGet(), this.id, members, track, config);
    }

    private synchronized void checkStartConditions() {
        System.out.println("Lobby.checkStartConditions");
        List<OnlineMember> readyMembers = new ArrayList<>();
        synchronized (this.members) {
            for (OnlineMember onlineMember : this.members) {
                if (onlineMember.getLobbyStatus().equals(Online.OnlineMemberProto.MemberLobbyStatus.READY)) {
                    readyMembers.add(onlineMember);
                }
            }
        }
        if (!this.raceInited.get() && this.race == null && readyMembers.size() == this.config.getReadyMembers()) {
            this.raceInited.set(true);
            System.out.println("build race");
            System.out.println("readyMembers = " + readyMembers);
            this.race = buildRace(readyMembers, this.track, this.config);
            this.race.init();
        }
    }

    private void checkStartRaceConditions() {
    }

    private void checkPrepareToGoRaceConditions() {
    }

    private void prepareToGo() {
    }

    private void startRace(List<LobbyMemberInfo> readyMembers) {
        System.out.println("Lobby.startRace");
        System.out.println("readyMembers = " + readyMembers);
    }

    private void stopRace() {
        System.out.println("Lobby.stopRace");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void go() {
    }

    private void updateGoTask() {
        this.goTask = new TimerTask() { // from class: mobi.sr.logic.lobby.Lobby.1
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                Lobby.this.go();
            }
        };
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(Online.LobbyProto proto) {
        this.id = proto.getId();
        this.status = proto.getStatus();
        this.members.clear();
        for (Online.OnlineMemberProto memberProto : proto.getMembersList()) {
            this.members.add(OnlineMember.valueOf(memberProto));
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public Online.LobbyProto toProto() {
        Online.LobbyProto.Builder builder = Online.LobbyProto.newBuilder();
        builder.setId(this.id).setStatus(this.status);
        for (OnlineMember onlineMember : this.members) {
            builder.addMembers(onlineMember.toProto());
        }
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
    }

    public String toString() {
        return "Lobby{id=" + this.id + ", status=" + this.status + ", members=" + this.members + '}';
    }
}
