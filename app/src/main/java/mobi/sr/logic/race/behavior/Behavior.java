package mobi.sr.logic.race.behavior;

import com.google.protobuf.InvalidProtocolBufferException;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import mobi.square.common.proto.ProtoConvertor;

/* JADX INFO: loaded from: classes3.dex */
public class Behavior implements ProtoConvertor<mobi.sr.common.proto.compiled.Behavior.BehaviorProto> {
    private List<RaceEvent> eventPool;
    private LinkedList<RaceEventItem> events;
    private float frontTiresHeat;
    private float rearTiresHeat;
    private int startRpm;
    private float tiresHeat;
    private int transmissionType;

    public static Behavior valueOf(byte[] data) {
        if (data == null) {
            return null;
        }
        try {
            mobi.sr.common.proto.compiled.Behavior.BehaviorProto proto = mobi.sr.common.proto.compiled.Behavior.BehaviorProto.parseFrom(data);
            return newInstance(proto);
        } catch (InvalidProtocolBufferException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static Behavior newInstance(mobi.sr.common.proto.compiled.Behavior.BehaviorProto proto) {
        Behavior instance = new Behavior();
        instance.fromProto(proto);
        return instance;
    }

    public Behavior(int transmissionType) {
        this.tiresHeat = 0.0f;
        this.frontTiresHeat = 0.0f;
        this.rearTiresHeat = 0.0f;
        this.startRpm = 0;
        this.transmissionType = 0;
        this.transmissionType = transmissionType;
        this.events = new LinkedList<>();
        this.eventPool = new ArrayList();
    }

    private Behavior() {
        this.tiresHeat = 0.0f;
        this.frontTiresHeat = 0.0f;
        this.rearTiresHeat = 0.0f;
        this.startRpm = 0;
        this.transmissionType = 0;
        this.events = new LinkedList<>();
        this.eventPool = new ArrayList();
    }

    public Behavior getCopy() {
        Behavior copy = newInstance(toProto());
        return copy;
    }

    public void addEvent(RaceEvent event, float time) {
        this.events.add(new RaceEventItem(event, time));
    }

    public List<RaceEvent> checkEvent(float time) {
        try {
            if (this.events.isEmpty()) {
                this.eventPool.clear();
                return this.eventPool;
            }
            this.eventPool.clear();
            while (!this.events.isEmpty() && this.events.getFirst().getTime() <= time) {
                this.eventPool.add(this.events.removeFirst().getEvent());
            }
            return this.eventPool;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public float getTiresHeat() {
        return this.tiresHeat;
    }

    public void setTiresHeat(float tiresHeat) {
        this.tiresHeat = tiresHeat;
    }

    public float getFrontTiresHeat() {
        return this.frontTiresHeat;
    }

    public void setFrontTiresHeat(float frontTiresHeat) {
        this.frontTiresHeat = frontTiresHeat;
    }

    public float getRearTiresHeat() {
        return this.rearTiresHeat;
    }

    public void setRearTiresHeat(float rearTiresHeat) {
        this.rearTiresHeat = rearTiresHeat;
    }

    public int getStartRpm() {
        return this.startRpm;
    }

    public void setStartRpm(int startRpm) {
        this.startRpm = startRpm;
    }

    public int getTransmissionType() {
        return this.transmissionType;
    }

    public void setTransmissionType(int transmissionType) {
        this.transmissionType = transmissionType;
    }

    public List<RaceEventItem> getEvents() {
        return this.events;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(mobi.sr.common.proto.compiled.Behavior.BehaviorProto proto) {
        reset();
        this.tiresHeat = proto.getTiresHeat();
        this.frontTiresHeat = proto.getFrontTiresHeat();
        this.rearTiresHeat = proto.getRearTiresHeat();
        this.startRpm = proto.getStartRpm();
        this.transmissionType = proto.getTransmissionType();
        List<mobi.sr.common.proto.compiled.Behavior.RaceEventItemProto> list = proto.getEventsList();
        for (mobi.sr.common.proto.compiled.Behavior.RaceEventItemProto raceEventItemProto : list) {
            this.events.add(RaceEventItem.newInstance(raceEventItemProto));
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.Behavior.BehaviorProto toProto() {
        mobi.sr.common.proto.compiled.Behavior.BehaviorProto.Builder builder = mobi.sr.common.proto.compiled.Behavior.BehaviorProto.newBuilder();
        builder.setTiresHeat(this.tiresHeat);
        builder.setFrontTiresHeat(this.frontTiresHeat);
        builder.setRearTiresHeat(this.rearTiresHeat);
        builder.setStartRpm(this.startRpm);
        builder.setTransmissionType(this.transmissionType);
        for (RaceEventItem event : this.events) {
            builder.addEvents(event.toProto());
        }
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.events.clear();
        this.eventPool.clear();
    }
}
