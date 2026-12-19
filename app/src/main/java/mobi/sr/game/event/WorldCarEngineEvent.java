package mobi.sr.game.event;

import mobi.sr.common.proto.compiled.CarDataContainer;

/* JADX INFO: loaded from: classes.dex */
@Deprecated
public class WorldCarEngineEvent extends WorldCarEvent {
    public WorldCarEngineEvent(CarDataContainer.WorldEventProto.WorldEventType eventType, String pid) {
        super(eventType, pid);
    }

    public WorldCarEngineEvent(CarDataContainer.WorldEventProto.WorldEventType eventType, String pid, float data) {
        super(eventType, pid, data);
    }
}
