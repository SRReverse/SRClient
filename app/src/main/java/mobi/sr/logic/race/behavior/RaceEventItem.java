package mobi.sr.logic.race.behavior;

import mobi.square.common.proto.ProtoConvertor;

/* JADX INFO: loaded from: classes3.dex */
public class RaceEventItem implements ProtoConvertor<mobi.sr.common.proto.compiled.Behavior.RaceEventItemProto> {
    private RaceEvent event;
    private float time;

    RaceEventItem(RaceEvent event, float time) {
        this.event = event;
        this.time = time;
    }

    private RaceEventItem() {
    }

    public static RaceEventItem newInstance(mobi.sr.common.proto.compiled.Behavior.RaceEventItemProto raceEventItemProto) {
        RaceEventItem instance = new RaceEventItem();
        instance.fromProto(raceEventItemProto);
        return instance;
    }

    public RaceEvent getEvent() {
        return this.event;
    }

    public float getTime() {
        return this.time;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(mobi.sr.common.proto.compiled.Behavior.RaceEventItemProto proto) {
        reset();
        this.event = RaceEvent.valueOf(proto.getEvent().toString());
        this.time = proto.getTime();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.Behavior.RaceEventItemProto toProto() {
        mobi.sr.common.proto.compiled.Behavior.RaceEventItemProto.Builder builder = mobi.sr.common.proto.compiled.Behavior.RaceEventItemProto.newBuilder();
        builder.setEvent(mobi.sr.common.proto.compiled.Behavior.RaceEvent.valueOf(this.event.toString()));
        builder.setTime(this.time);
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
    }
}
