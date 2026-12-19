package mobi.sr.game.event;

import mobi.sr.common.proto.compiled.CarDataContainer;
import mobi.sr.game.world.WorldEvent;

/* JADX INFO: loaded from: classes.dex */
@Deprecated
public class SlowMotionEvent extends WorldEvent {
    private State state;

    /* JADX INFO: loaded from: classes3.dex */
    public enum State {
        START,
        STOP
    }

    public SlowMotionEvent(State state) {
        super(CarDataContainer.WorldEventProto.WorldEventClass.RACE_TYPE, CarDataContainer.WorldEventProto.WorldEventType.SLOW_MOTION_START, 0.0f);
        this.state = state;
    }

    public State getState() {
        return this.state;
    }

    @Override // mobi.sr.game.world.WorldEvent
    public String toString() {
        return "SlowMotionEvent{state=" + this.state + '}';
    }
}
