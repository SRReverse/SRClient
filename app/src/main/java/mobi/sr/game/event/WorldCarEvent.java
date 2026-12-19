package mobi.sr.game.event;

import mobi.sr.common.proto.compiled.CarDataContainer;
import mobi.sr.game.world.WorldEvent;

/* JADX INFO: loaded from: classes3.dex */
public class WorldCarEvent extends WorldEvent {
    private String pid;

    public WorldCarEvent(CarDataContainer.WorldEventProto.WorldEventType eventType, String pid) {
        this(eventType, pid, 0.0f);
    }

    public WorldCarEvent(CarDataContainer.WorldEventProto.WorldEventType eventType, String pid, boolean data) {
        this(eventType, pid, data ? 1.0f : 0.0f);
    }

    public WorldCarEvent(CarDataContainer.WorldEventProto.WorldEventType eventType, String pid, float data) {
        super(CarDataContainer.WorldEventProto.WorldEventClass.CAR_TYPE, eventType, data);
        this.pid = pid;
    }

    public String getPid() {
        return this.pid;
    }
}
