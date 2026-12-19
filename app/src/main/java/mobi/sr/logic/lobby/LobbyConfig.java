package mobi.sr.logic.lobby;

import mobi.sr.logic.world.TimesOfDay;

/* JADX INFO: loaded from: classes3.dex */
public class LobbyConfig {
    public static final long DEFAULT_CAR_DATA_DELAY = 200;
    public static final long DEFAULT_CAR_EVENT_DELAY = 120;
    private int brakeDistance;
    private long carDataDelay;
    private long carEventDelay;
    private int distance;
    private int maxMembers;
    private long prepareToGoDelay;
    private int readyMembers;
    private boolean serverWorld;
    private TimesOfDay timesOfDay;
    private int trackId;

    public static LobbyConfig createDefault() {
        return new LobbyConfig().setMaxMembers(2).setReadyMembers(2).setTrackId(8).setTimesOfDay(TimesOfDay.DAY).setDistance(804).setBrakeDistance(800).setCarEventDelay(120L).setCarDataDelay(200L).setPrepareToGoDelay(3200L);
    }

    public int getMaxMembers() {
        return this.maxMembers;
    }

    public LobbyConfig setMaxMembers(int maxMembers) {
        this.maxMembers = maxMembers;
        return this;
    }

    public int getReadyMembers() {
        return this.readyMembers;
    }

    public LobbyConfig setReadyMembers(int readyMembers) {
        this.readyMembers = readyMembers;
        return this;
    }

    public int getTrackId() {
        return this.trackId;
    }

    public LobbyConfig setTrackId(int trackId) {
        this.trackId = trackId;
        return this;
    }

    public TimesOfDay getTimesOfDay() {
        return this.timesOfDay;
    }

    public LobbyConfig setTimesOfDay(TimesOfDay timesOfDay) {
        this.timesOfDay = timesOfDay;
        return this;
    }

    public int getDistance() {
        return this.distance;
    }

    public LobbyConfig setDistance(int distance) {
        this.distance = distance;
        return this;
    }

    public int getBrakeDistance() {
        return this.brakeDistance;
    }

    public LobbyConfig setBrakeDistance(int brakeDistance) {
        this.brakeDistance = brakeDistance;
        return this;
    }

    public long getCarEventDelay() {
        return this.carEventDelay;
    }

    public LobbyConfig setCarEventDelay(long carEventDelay) {
        this.carEventDelay = carEventDelay;
        return this;
    }

    public long getCarDataDelay() {
        return this.carDataDelay;
    }

    public LobbyConfig setCarDataDelay(long carDataDelay) {
        this.carDataDelay = carDataDelay;
        return this;
    }

    public long getPrepareToGoDelay() {
        return this.prepareToGoDelay;
    }

    public LobbyConfig setPrepareToGoDelay(long prepareToGoDelay) {
        this.prepareToGoDelay = prepareToGoDelay;
        return this;
    }

    public boolean isServerWorld() {
        return this.serverWorld;
    }

    public LobbyConfig setServerWorld(boolean serverWorld) {
        this.serverWorld = serverWorld;
        return this;
    }
}
