package mobi.sr.logic.lobby;

import io.netty.channel.Channel;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.locks.ReentrantLock;
import mobi.square.common.net.Pack;
import mobi.sr.common.net.methods.Methods;
import mobi.sr.common.proto.compiled.LobbyEventContainer;
import mobi.sr.game.world.WorldManager;
import mobi.sr.logic.database.TrackDatabase;
import mobi.sr.logic.race.net.CarNetEvent;
import mobi.sr.logic.race.track.BaseTrack;
import mobi.sr.logic.race.track.Track;
import mobi.sr.logic.user.User;
import mobi.sr.logic.world.TimesOfDay;

/* JADX INFO: loaded from: classes3.dex */
public class LobbyManager {
    private static LobbyManager instance;
    private ReentrantLock lock = new ReentrantLock();
    private Timer timer = new Timer("lobby-manager-timer");
    private ConcurrentMap<Long, Lobby> lobbies = new ConcurrentHashMap();

    private LobbyManager() {
        this.lobbies.put(1L, LobbyFactory.createLobby(1L, this, LobbyConfig.createDefault()));
        this.timer.scheduleAtFixedRate(new TimerTask() { // from class: mobi.sr.logic.lobby.LobbyManager.1
            @Override // java.util.TimerTask, java.lang.Runnable
            public void run() {
                LobbyManager.this.processUpdates();
            }
        }, 1000L, 3000L);
        WorldManager.getInstance(false).start();
    }

    public static LobbyManager getInstance() {
        if (instance == null) {
            instance = new LobbyManager();
        }
        return instance;
    }

    public Lobby getLobby(long lobbyId) {
        return this.lobbies.get(Long.valueOf(lobbyId));
    }

    public Lobby createLobby(User user) {
        System.out.println("LobbyManager.createLobby");
        System.out.println("user = " + user);
        if (!this.lock.isLocked()) {
            Lobby lobby = LobbyFactory.createLobby();
            this.lobbies.put(Long.valueOf(lobby.getId()), lobby);
            System.out.println("lobby = " + lobby);
            return lobby;
        }
        throw new IllegalStateException("Can't creates lobby until 'destroyAll' operation will not be completed");
    }

    public Lobby join(long lobbyId, User user, Channel channel) {
        Lobby lobby;
        if (channel == null || !channel.isOpen() || (lobby = getLobby(lobbyId)) == null) {
            return null;
        }
        lobby.join(user, channel);
        return lobby;
    }

    public void exit(long lobbyId, User user) {
        Lobby lobby = getLobby(lobbyId);
        if (lobby != null) {
            lobby.exit(user);
        }
    }

    public void ready(long lobbyId, User user, boolean ready) {
        Lobby lobby = getLobby(lobbyId);
        if (lobby != null) {
            lobby.ready(user, ready);
        }
    }

    public void readyToRace(long lobbyId, User user, boolean ready) {
        Lobby lobby = getLobby(lobbyId);
        if (lobby != null) {
            lobby.readyToRace(user, ready);
        }
    }

    public void pauseRace(long lobbyId, User user, boolean pause) {
        Lobby lobby = getLobby(lobbyId);
        if (lobby != null) {
            lobby.pauseRace(user, pause);
        }
    }

    public void readyToGo(long lobbyId, long carId, boolean ready) {
        Lobby lobby = getLobby(lobbyId);
        if (lobby != null) {
            lobby.readyToGo(carId, ready);
        }
    }

    public void setRaceStartTime(long lobbyId, float startTime) {
        Lobby lobby = getLobby(lobbyId);
        if (lobby != null) {
            lobby.setRaceStartTime(startTime);
        }
    }

    public void setRaceFinishTime(long lobbyId, long carId, LobbyEventContainer.MemberResultProto.FinishStatus status, float finishTime) {
        Lobby lobby = getLobby(lobbyId);
        if (lobby != null) {
            lobby.setRaceFinishTime(carId, status, finishTime);
        }
    }

    public void destroyLobby(long lobbyId) {
        if (!this.lock.isLocked() || this.lock.isHeldByCurrentThread()) {
            Lobby lobby = getLobby(lobbyId);
            if (lobby != null) {
                lobby.onDestroy();
                this.lobbies.remove(Long.valueOf(lobbyId));
                return;
            }
            return;
        }
        throw new IllegalStateException("Can't destroy lobby until 'destroyAll' operation will not be completed");
    }

    public void handleCarEvent(CarNetEvent event) {
    }

    public void destroyAll() {
        this.lock.lock();
        try {
            Long[] ids = (Long[]) this.lobbies.keySet().toArray(new Long[0]);
            for (Long l : ids) {
                long id = l.longValue();
                destroyLobby(id);
            }
            this.lock.unlock();
        } catch (Throwable th) {
            this.lock.unlock();
            throw th;
        }
    }

    public void stop() {
        this.timer.cancel();
        destroyAll();
    }

    public void sendEvent(Channel channel, LobbyEvent event) {
        if (channel != null && channel.isOpen()) {
            Pack response = Pack.newInstance(Methods.onLobbyEvent.getId());
            response.writeBytes(event.toProto().toByteArray());
            channel.writeAndFlush(response.toByteBuff());
        }
    }

    public void sendRaceEvent(Channel channel, OnlineRaceEvent event) {
        if (channel != null && channel.isOpen()) {
            Pack response = Pack.newInstance(Methods.onOnlineRaceEvent.getId());
            response.writeBytes(event.toProto().toByteArray());
            channel.writeAndFlush(response.toByteBuff());
        }
    }

    public void sendCarEvent(Channel channel, CarNetEvent event) {
        if (channel != null && channel.isOpen()) {
            Pack response = Pack.newInstance(Methods.onCarEvent.getId());
            response.writeBytes(event.toProto().toByteArray());
            channel.writeAndFlush(response.toByteBuff());
        }
    }

    public Track generateTrack(int trackId, int distance, int brakeDistance, TimesOfDay timesOfDay) {
        BaseTrack base = TrackDatabase.get(trackId);
        Track track = Track.newInstance(base, timesOfDay);
        track.setDistance(distance);
        track.setBrakeDistance(brakeDistance);
        return track;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void processUpdates() {
        synchronized (this.lobbies) {
            for (Lobby lobby : this.lobbies.values()) {
                lobby.onUpdate();
            }
        }
    }
}
