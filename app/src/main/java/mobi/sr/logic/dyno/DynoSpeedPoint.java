package mobi.sr.logic.dyno;

import mobi.square.common.proto.ProtoConvertor;

/* JADX INFO: loaded from: classes3.dex */
public class DynoSpeedPoint implements ProtoConvertor<mobi.sr.common.proto.compiled.Dyno.DynoSpeedPointProto> {
    private float endRpm;
    private float endSpeed;
    private int gear;
    private float startRpm;
    private float startSpeed;

    public static DynoSpeedPoint newInstance(mobi.sr.common.proto.compiled.Dyno.DynoSpeedPointProto proto) {
        DynoSpeedPoint instance = new DynoSpeedPoint();
        instance.fromProto(proto);
        return instance;
    }

    private DynoSpeedPoint() {
        this.gear = 0;
        this.startSpeed = 0.0f;
        this.endSpeed = 0.0f;
        this.startRpm = 0.0f;
        this.endRpm = 0.0f;
    }

    public DynoSpeedPoint(int gear) {
        this.gear = 0;
        this.startSpeed = 0.0f;
        this.endSpeed = 0.0f;
        this.startRpm = 0.0f;
        this.endRpm = 0.0f;
        this.gear = gear;
    }

    public int getGear() {
        return this.gear;
    }

    public void setGear(int gear) {
        this.gear = gear;
    }

    public float getStartSpeed() {
        return this.startSpeed;
    }

    public void setStartSpeed(float startSpeed) {
        this.startSpeed = startSpeed;
    }

    public float getEndSpeed() {
        return this.endSpeed;
    }

    public void setEndSpeed(float endSpeed) {
        this.endSpeed = endSpeed;
    }

    public float getStartRpm() {
        return this.startRpm;
    }

    public void setStartRpm(float startRpm) {
        this.startRpm = startRpm;
    }

    public float getEndRpm() {
        return this.endRpm;
    }

    public void setEndRpm(float endRpm) {
        this.endRpm = endRpm;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(mobi.sr.common.proto.compiled.Dyno.DynoSpeedPointProto proto) {
        reset();
        this.gear = proto.getGear();
        this.startSpeed = proto.getStartSpeed();
        this.endSpeed = proto.getEndSpeed();
        this.startRpm = proto.getStartRpm();
        this.endRpm = proto.getEndRpm();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.Dyno.DynoSpeedPointProto toProto() {
        mobi.sr.common.proto.compiled.Dyno.DynoSpeedPointProto.Builder builder = mobi.sr.common.proto.compiled.Dyno.DynoSpeedPointProto.newBuilder();
        builder.setGear(this.gear);
        builder.setStartSpeed(this.startSpeed);
        builder.setEndSpeed(this.endSpeed);
        builder.setStartRpm(this.startRpm);
        builder.setEndRpm(this.endRpm);
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
    }
}
