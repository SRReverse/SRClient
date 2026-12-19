package mobi.sr.game.event;

import mobi.sr.common.proto.compiled.CarDataContainer;
import mobi.sr.game.world.WorldEvent;

/* JADX INFO: loaded from: classes3.dex */
public class WorldRaceEvent extends WorldEvent {
    public WorldRaceEvent(CarDataContainer.WorldEventProto.WorldEventType eventType) {
        super(CarDataContainer.WorldEventProto.WorldEventClass.RACE_TYPE, eventType, 0.0f);
    }

    public WorldRaceEvent(CarDataContainer.WorldEventProto.WorldEventType eventType, float value) {
        super(CarDataContainer.WorldEventProto.WorldEventClass.RACE_TYPE, eventType, value);
    }

    public WorldRaceEvent(CarDataContainer.WorldEventProto.WorldEventType eventType, boolean value) {
        super(CarDataContainer.WorldEventProto.WorldEventClass.RACE_TYPE, eventType, value ? 1.0f : 0.0f);
    }
}
