package mobi.sr.logic.dyno;

import com.google.protobuf.InvalidProtocolBufferException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mobi.square.common.proto.ProtoConvertor;

/* JADX INFO: loaded from: classes3.dex */
public class DynoSpeed implements ProtoConvertor<mobi.sr.common.proto.compiled.Dyno.DynoSpeedProto> {
    private int carId;
    private int maxSpeed;
    private Map<Integer, DynoSpeedPoint> points;

    public static DynoSpeed valueOf(byte[] data) {
        if (data == null) {
            return null;
        }
        try {
            mobi.sr.common.proto.compiled.Dyno.DynoSpeedProto proto = mobi.sr.common.proto.compiled.Dyno.DynoSpeedProto.parseFrom(data);
            return newInstance(proto);
        } catch (InvalidProtocolBufferException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static DynoSpeed newInstance(mobi.sr.common.proto.compiled.Dyno.DynoSpeedProto proto) {
        DynoSpeed instance = new DynoSpeed();
        instance.fromProto(proto);
        return instance;
    }

    private DynoSpeed() {
        this.carId = 0;
        this.maxSpeed = 0;
        this.points = new HashMap();
    }

    public DynoSpeed(int carId) {
        this.carId = 0;
        this.maxSpeed = 0;
        this.carId = carId;
        this.points = new HashMap();
    }

    public void updatePoint(int gear, float rpm0, float speed0, float rpm1, float speed1) {
        DynoSpeedPoint currentPoint = this.points.get(Integer.valueOf(gear));
        if (currentPoint == null) {
            currentPoint = new DynoSpeedPoint(gear);
            currentPoint.setStartRpm(rpm0);
            currentPoint.setEndRpm(rpm1);
            currentPoint.setStartSpeed(speed0);
            currentPoint.setEndSpeed(speed1);
        }
        currentPoint.setStartRpm(rpm0);
        currentPoint.setEndRpm(rpm1);
        currentPoint.setStartSpeed(speed0);
        currentPoint.setEndSpeed(speed1);
        this.maxSpeed = (int) Math.max(this.maxSpeed, speed1);
        this.points.put(Integer.valueOf(currentPoint.getGear()), currentPoint);
    }

    public int getCarId() {
        return this.carId;
    }

    public void setCarId(int carId) {
        this.carId = carId;
    }

    public int getMaxSpeed() {
        return this.maxSpeed;
    }

    public void setMaxSpeed(int maxSpeed) {
        this.maxSpeed = maxSpeed;
    }

    public Map<Integer, DynoSpeedPoint> getPoints() {
        return this.points;
    }

    public void setPoints(Map<Integer, DynoSpeedPoint> points) {
        this.points = points;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(mobi.sr.common.proto.compiled.Dyno.DynoSpeedProto proto) {
        reset();
        this.carId = proto.getCarId();
        this.maxSpeed = proto.getMaxSpeed();
        List<mobi.sr.common.proto.compiled.Dyno.DynoSpeedPointProto> list = proto.getSpeedPointsList();
        for (mobi.sr.common.proto.compiled.Dyno.DynoSpeedPointProto dynoSpeedPointProto : list) {
            DynoSpeedPoint point = DynoSpeedPoint.newInstance(dynoSpeedPointProto);
            this.points.put(Integer.valueOf(point.getGear()), point);
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.Dyno.DynoSpeedProto toProto() {
        mobi.sr.common.proto.compiled.Dyno.DynoSpeedProto.Builder builder = mobi.sr.common.proto.compiled.Dyno.DynoSpeedProto.newBuilder();
        builder.setCarId(this.carId);
        builder.setMaxSpeed(this.maxSpeed);
        for (Integer integer : this.points.keySet()) {
            builder.addSpeedPoints(this.points.get(integer).toProto());
        }
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.points.clear();
    }
}
