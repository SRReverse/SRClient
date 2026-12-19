package mobi.sr.game.event;

import mobi.sr.common.proto.compiled.CarDataContainer;
import mobi.sr.game.world.WorldEvent;

/* JADX INFO: loaded from: classes3.dex */
public class RaceStartReadyEvent extends WorldEvent {
    private long carId;

    public RaceStartReadyEvent(long carId) {
        super(CarDataContainer.WorldEventProto.WorldEventClass.RACE_TYPE, CarDataContainer.WorldEventProto.WorldEventType.BLOW_OFF, 0.0f);
        this.carId = carId;
    }

    @Override // mobi.sr.game.world.WorldEvent
    public long getCarId() {
        return this.carId;
    }
}
