package mobi.sr.logic.dyno;

import mobi.square.common.proto.ProtoConvertor;

/* JADX INFO: loaded from: classes3.dex */
public class DynoTestPoint implements ProtoConvertor<mobi.sr.common.proto.compiled.Dyno.DynoTestPointProto> {
    private int rpm;
    private float value;

    public static DynoTestPoint newInstance(mobi.sr.common.proto.compiled.Dyno.DynoTestPointProto proto) {
        DynoTestPoint instance = new DynoTestPoint();
        instance.fromProto(proto);
        return instance;
    }

    private DynoTestPoint() {
    }

    public DynoTestPoint(int rpm, float value) {
        this.rpm = rpm;
        this.value = value;
    }

    public int getRpm() {
        return this.rpm;
    }

    public float getValue() {
        return this.value;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(mobi.sr.common.proto.compiled.Dyno.DynoTestPointProto proto) {
        reset();
        this.rpm = proto.getRpm();
        this.value = proto.getValue();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.Dyno.DynoTestPointProto toProto() {
        mobi.sr.common.proto.compiled.Dyno.DynoTestPointProto.Builder builder = mobi.sr.common.proto.compiled.Dyno.DynoTestPointProto.newBuilder();
        builder.setRpm(this.rpm);
        builder.setValue(this.value);
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.rpm = 0;
        this.value = 0.0f;
    }
}
