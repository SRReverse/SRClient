package mobi.sr.logic.dyno;

import com.google.protobuf.InvalidProtocolBufferException;
import mobi.square.common.proto.ProtoConvertor;

/* JADX INFO: loaded from: classes3.dex */
public class Dyno implements ProtoConvertor<mobi.sr.common.proto.compiled.Dyno.DynoProto> {
    private DynoTest currentTest;
    private DynoSpeed speedTest;
    private long currentTestId = -1;

    public static Dyno valueOf(byte[] data) {
        if (data == null) {
            return null;
        }
        try {
            mobi.sr.common.proto.compiled.Dyno.DynoProto proto = mobi.sr.common.proto.compiled.Dyno.DynoProto.parseFrom(data);
            return newInstance(proto);
        } catch (InvalidProtocolBufferException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static Dyno newInstance(mobi.sr.common.proto.compiled.Dyno.DynoProto proto) {
        Dyno instance = new Dyno();
        instance.fromProto(proto);
        return instance;
    }

    public DynoTest getCurrentTest() {
        return this.currentTest;
    }

    public void setCurrentTest(DynoTest currentTest) {
        this.currentTest = currentTest;
    }

    public DynoSpeed getSpeedTest() {
        return this.speedTest;
    }

    public void setSpeedTest(DynoSpeed speedTest) {
        this.speedTest = speedTest;
    }

    public long getCurrentTestId() {
        return this.currentTestId;
    }

    public void setCurrentTestId(long currentTestId) {
        this.currentTestId = currentTestId;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(mobi.sr.common.proto.compiled.Dyno.DynoProto proto) {
        reset();
        this.currentTestId = proto.getCurrentTestId();
        if (proto.hasCurrentTest()) {
            this.currentTest = DynoTest.newInstance(proto.getCurrentTest());
        }
        if (proto.hasSpeedTest()) {
            this.speedTest = DynoSpeed.newInstance(proto.getSpeedTest());
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.Dyno.DynoProto toProto() {
        mobi.sr.common.proto.compiled.Dyno.DynoProto.Builder builder = mobi.sr.common.proto.compiled.Dyno.DynoProto.newBuilder();
        builder.setCurrentTestId(this.currentTestId);
        if (this.currentTest != null) {
            builder.setCurrentTest(this.currentTest.toProto());
        }
        if (this.speedTest != null) {
            builder.setSpeedTest(this.speedTest.toProto());
        }
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.currentTestId = -1L;
        this.currentTest = null;
        this.speedTest = null;
    }
}
