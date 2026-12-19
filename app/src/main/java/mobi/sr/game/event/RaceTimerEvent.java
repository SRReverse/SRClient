package mobi.sr.game.event;

import mobi.sr.common.proto.compiled.CarDataContainer;
import mobi.sr.game.world.WorldEvent;

/* JADX INFO: loaded from: classes3.dex */
public class RaceTimerEvent extends WorldEvent {
    private String pid;
    private float speed;
    private float time;
    private TimerType type;

    public enum TimerType {
        START,
        FINISH,
        TO_100,
        TO_200
    }

    public RaceTimerEvent(float time, float speed, String pid, TimerType type) {
        super(CarDataContainer.WorldEventProto.WorldEventClass.RACE_TYPE, CarDataContainer.WorldEventProto.WorldEventType.BLOW_OFF, 0.0f);
        this.time = time;
        this.speed = speed;
        this.pid = pid;
        this.type = type;
    }

    public float getSpeed() {
        return this.speed;
    }

    public float getTime() {
        return this.time;
    }

    public String getPid() {
        return this.pid;
    }

    public TimerType getType() {
        return this.type;
    }

    @Override // mobi.sr.game.world.WorldEvent
    public String toString() {
        return "RaceTimerEvent{time=" + this.time + ", speed=" + this.speed + ", type=" + this.type + '}';
    }
}
