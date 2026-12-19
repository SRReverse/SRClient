package mobi.sr.game.world;

import mobi.sr.common.proto.compiled.CarDataContainer;
import mobi.sr.game.event.WorldCarEvent;

/* JADX INFO: loaded from: classes3.dex */
public class WorldEventFactory {
    public static WorldEvent create(CarDataContainer.WorldEventProto proto) {
        switch (proto.getEventClass()) {
            case CAR:
                WorldCarEvent worldCarEvent = new WorldCarEvent(null, null);
                worldCarEvent.fromProto(proto);
                return worldCarEvent;
            default:
                return new WorldEvent(proto);
        }
    }
}
