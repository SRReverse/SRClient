package mobi.sr.logic.race.net;

import com.google.protobuf.InvalidProtocolBufferException;
import java.util.ArrayList;
import java.util.List;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.CarDataContainer;
import mobi.sr.common.proto.compiled.CarEvent;
import mobi.sr.game.car.physics.data.WorldCarControl;
import mobi.sr.game.world.WorldEvent;

/* JADX INFO: loaded from: classes3.dex */
public class CarNetEvent implements ProtoConvertor<CarEvent.CarEventProto>, Comparable<CarNetEvent> {
    private WorldCarControl control;
    private WorldEvent event;
    private boolean processed;
    private long raceId;
    private float time;
    private long timestamp;
    private CarEvent.CarEventProto.CarEventType type;
    private List<CarDataContainer.CarDataProto> data = new ArrayList();

    public static CarNetEvent valueOf(byte[] data) throws InvalidProtocolBufferException {
        CarNetEvent event = new CarNetEvent();
        event.fromProto(CarEvent.CarEventProto.parseFrom(data));
        return event;
    }

    public static int compare(long x, long y) {
        if (x < y) {
            return -1;
        }
        return x == y ? 0 : 1;
    }

    public long getRaceId() {
        return this.raceId;
    }

    public CarNetEvent setRaceId(long raceId) {
        this.raceId = raceId;
        return this;
    }

    public CarEvent.CarEventProto.CarEventType getType() {
        return this.type;
    }

    public CarNetEvent setType(CarEvent.CarEventProto.CarEventType type) {
        this.type = type;
        return this;
    }

    public long getTimestamp() {
        return this.timestamp;
    }

    public CarNetEvent setTimestamp(long timestamp) {
        this.timestamp = timestamp;
        return this;
    }

    public float getTime() {
        return this.time;
    }

    public CarNetEvent setTime(float time) {
        this.time = time;
        return this;
    }

    public WorldCarControl getControl() {
        return this.control;
    }

    public CarNetEvent setControl(WorldCarControl control) {
        this.control = control;
        return this;
    }

    public List<CarDataContainer.CarDataProto> getData() {
        return this.data;
    }

    public CarNetEvent setData(List<CarDataContainer.CarDataProto> data) {
        this.data = data;
        return this;
    }

    public WorldEvent getEvent() {
        return this.event;
    }

    public CarNetEvent setEvent(WorldEvent event) {
        this.event = event;
        return this;
    }

    public CarDataContainer.CarDataProto getData(long carId) {
        for (CarDataContainer.CarDataProto proto : this.data) {
            if (proto.getCarId() == carId) {
                return proto;
            }
        }
        return null;
    }

    public boolean isProcessed() {
        return this.processed;
    }

    public CarNetEvent setProcessed(boolean processed) {
        this.processed = processed;
        return this;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(CarEvent.CarEventProto proto) {
        reset();
        this.raceId = proto.getOnlineRaceId();
        this.type = proto.getType();
        this.timestamp = proto.getTimestamp();
        this.time = proto.getTime();
        switch (this.type) {
            case CONTROL:
                this.control = WorldCarControl.newInstance(proto.getControl());
                break;
            case DATA:
                this.data.clear();
                this.data.addAll(proto.getDataList());
                break;
            case EVENT:
                this.event = WorldEvent.newInstance(proto.getEvent());
                break;
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public CarEvent.CarEventProto toProto() {
        CarEvent.CarEventProto.Builder builder = CarEvent.CarEventProto.newBuilder();
        builder.setOnlineRaceId(this.raceId).setType(this.type).setTimestamp(this.timestamp).setTime(this.time);
        switch (this.type) {
            case CONTROL:
                if (this.control != null) {
                    builder.setControl(this.control.toProto());
                }
                break;
            case DATA:
                if (this.data != null) {
                    builder.addAllData(this.data);
                }
                break;
            case EVENT:
                if (this.event != null) {
                    builder.setEvent(this.event.toProto());
                }
                break;
        }
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.control = null;
        this.data.clear();
    }

    public String toString() {
        return "CarNetEvent{raceId=" + this.raceId + ", type=" + this.type + ", timestamp=" + this.timestamp + ", time=" + this.time + '}';
    }

    @Override // java.lang.Comparable
    public int compareTo(CarNetEvent o) {
        return compare(this.timestamp, o.timestamp);
    }
}
