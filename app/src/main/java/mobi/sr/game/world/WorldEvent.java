package mobi.sr.game.world;

import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.CarDataContainer;

/* JADX INFO: loaded from: classes3.dex */
public class WorldEvent implements ProtoConvertor<CarDataContainer.WorldEventProto> {
    private long carId;
    private CarDataContainer.WorldEventProto.WorldEventClass eventClass;
    private CarDataContainer.WorldEventProto.WorldEventType eventType;
    private float value;
    private int workerId;

    public WorldEvent(CarDataContainer.WorldEventProto proto) {
        fromProto(proto);
    }

    public WorldEvent(CarDataContainer.WorldEventProto.WorldEventClass eventClass, CarDataContainer.WorldEventProto.WorldEventType eventType, float value) {
        this.eventClass = eventClass;
        this.eventType = eventType;
        this.value = value;
        this.workerId = WorldManager.id();
    }

    public static WorldEvent newInstance(CarDataContainer.WorldEventProto proto) {
        WorldEvent instance = WorldEventFactory.create(proto);
        return instance;
    }

    public int getWorkerId() {
        return this.workerId;
    }

    public CarDataContainer.WorldEventProto.WorldEventClass getEventClass() {
        return this.eventClass;
    }

    public CarDataContainer.WorldEventProto.WorldEventType getEventType() {
        return this.eventType;
    }

    public void setValue(float value) {
        this.value = value;
    }

    public float getValue() {
        return this.value;
    }

    public WorldEvent setCarId(long carId) {
        this.carId = carId;
        return this;
    }

    public long getCarId() {
        return this.carId;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(CarDataContainer.WorldEventProto proto) {
        this.eventClass = proto.getEventClass();
        this.eventType = proto.getEventType();
        this.value = proto.getValue();
        if (proto.hasCarId()) {
            this.carId = proto.getCarId();
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public CarDataContainer.WorldEventProto toProto() {
        return CarDataContainer.WorldEventProto.newBuilder().setEventClass(this.eventClass).setEventType(this.eventType).setValue(this.value).setCarId(this.carId).build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
    }

    public String toString() {
        return "WorldEvent{workerId=" + this.workerId + ", eventClass=" + this.eventClass + ", eventType=" + this.eventType + ", value=" + this.value + ", carId=" + this.carId + '}';
    }
}
