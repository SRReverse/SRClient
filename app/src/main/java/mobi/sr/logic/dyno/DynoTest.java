package mobi.sr.logic.dyno;

import com.google.protobuf.InvalidProtocolBufferException;
import java.util.ArrayList;
import java.util.List;
import mobi.square.common.proto.ProtoConvertor;

/* JADX INFO: loaded from: classes3.dex */
public class DynoTest implements ProtoConvertor<mobi.sr.common.proto.compiled.Dyno.DynoTestProto> {
    private int carId;
    private boolean completed;
    private List<DynoTestPoint> hpPoints;
    private float maxHp;
    private int maxRpm;
    private float maxTorque;
    private List<DynoTestPoint> torquePoints;

    public static DynoTest valueOf(byte[] data) {
        if (data == null) {
            return null;
        }
        try {
            mobi.sr.common.proto.compiled.Dyno.DynoTestProto proto = mobi.sr.common.proto.compiled.Dyno.DynoTestProto.parseFrom(data);
            return newInstance(proto);
        } catch (InvalidProtocolBufferException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static DynoTest newInstance(mobi.sr.common.proto.compiled.Dyno.DynoTestProto proto) {
        DynoTest instance = new DynoTest();
        instance.fromProto(proto);
        return instance;
    }

    private DynoTest() {
        this.carId = 0;
        this.maxRpm = 0;
        this.maxHp = 0.0f;
        this.maxTorque = 0.0f;
        this.completed = false;
        this.hpPoints = new ArrayList();
        this.torquePoints = new ArrayList();
    }

    public DynoTest(int carId) {
        this.carId = 0;
        this.maxRpm = 0;
        this.maxHp = 0.0f;
        this.maxTorque = 0.0f;
        this.completed = false;
        this.carId = carId;
        this.hpPoints = new ArrayList();
        this.torquePoints = new ArrayList();
    }

    public void addHpPoint(DynoTestPoint point) {
        this.hpPoints.add(point);
        if (point.getValue() > this.maxHp) {
            this.maxHp = point.getValue();
        }
    }

    public void addTorquePoint(DynoTestPoint point) {
        this.torquePoints.add(point);
        if (point.getValue() > this.maxTorque) {
            this.maxTorque = point.getValue();
        }
    }

    public int getCarId() {
        return this.carId;
    }

    public void setCarId(int carId) {
        this.carId = carId;
    }

    public List<DynoTestPoint> getHpPoints() {
        return this.hpPoints;
    }

    public List<DynoTestPoint> getTorquePoints() {
        return this.torquePoints;
    }

    public int getMaxRpm() {
        return this.maxRpm;
    }

    public void setMaxRpm(int maxRpm) {
        this.maxRpm = maxRpm;
    }

    public float getMaxHp() {
        return this.maxHp;
    }

    public void setMaxHp(float maxHp) {
        this.maxHp = maxHp;
    }

    public float getMaxTorque() {
        return this.maxTorque;
    }

    public void setMaxTorque(float maxTorque) {
        this.maxTorque = maxTorque;
    }

    public boolean isCompleted() {
        return this.completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(mobi.sr.common.proto.compiled.Dyno.DynoTestProto proto) {
        reset();
        this.carId = proto.getCarId();
        this.maxRpm = proto.getMaxRpm();
        this.maxHp = proto.getMaxHp();
        this.maxTorque = proto.getMaxTorque();
        List<mobi.sr.common.proto.compiled.Dyno.DynoTestPointProto> hpList = proto.getHpPointsList();
        for (mobi.sr.common.proto.compiled.Dyno.DynoTestPointProto dynoTestPointProto : hpList) {
            this.hpPoints.add(DynoTestPoint.newInstance(dynoTestPointProto));
        }
        List<mobi.sr.common.proto.compiled.Dyno.DynoTestPointProto> torqueList = proto.getTorquePointsList();
        for (mobi.sr.common.proto.compiled.Dyno.DynoTestPointProto dynoTestPointProto2 : torqueList) {
            this.torquePoints.add(DynoTestPoint.newInstance(dynoTestPointProto2));
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.Dyno.DynoTestProto toProto() {
        mobi.sr.common.proto.compiled.Dyno.DynoTestProto.Builder builder = mobi.sr.common.proto.compiled.Dyno.DynoTestProto.newBuilder();
        builder.setCarId(this.carId);
        builder.setMaxRpm(this.maxRpm);
        builder.setMaxHp(this.maxHp);
        builder.setMaxTorque(this.maxTorque);
        for (DynoTestPoint hpPoint : this.hpPoints) {
            builder.addHpPoints(hpPoint.toProto());
        }
        for (DynoTestPoint torquePoint : this.torquePoints) {
            builder.addTorquePoints(torquePoint.toProto());
        }
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.maxRpm = 0;
        this.maxHp = 0.0f;
        this.maxTorque = 0.0f;
        this.hpPoints.clear();
        this.torquePoints.clear();
    }
}
