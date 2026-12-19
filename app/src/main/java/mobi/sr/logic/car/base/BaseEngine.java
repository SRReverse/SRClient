package mobi.sr.logic.car.base;

import java.util.LinkedList;
import java.util.List;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.upgrades.Upgrade;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.car.upgrades.UpgradeType;

/* JADX INFO: loaded from: classes3.dex */
public class BaseEngine extends Upgrade implements ProtoConvertor<Base.BaseEngineProto> {
    private float cutOffRpm;
    private List<DynoPoint> dynoPoints;
    private float volume;

    private BaseEngine() {
        this.volume = 0.0f;
        this.cutOffRpm = 0.0f;
        this.dynoPoints = new LinkedList();
        setType(UpgradeType.ENGINE);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // mobi.sr.logic.car.upgrades.Upgrade
    public BaseEngine getCopy() {
        BaseEngine copy = new BaseEngine();
        copy.fromProto(toProto());
        return copy;
    }

    public BaseEngine(int baseId) {
        super(baseId, UpgradeType.ENGINE);
        this.volume = 0.0f;
        this.cutOffRpm = 0.0f;
        this.dynoPoints = new LinkedList();
    }

    public float getVolume() {
        return this.volume;
    }

    public void setVolume(float volume) {
        this.volume = volume;
    }

    public float getCutOffRpm() {
        return this.cutOffRpm;
    }

    public void setCutOffRpm(float cutOffRpm) {
        this.cutOffRpm = cutOffRpm;
    }

    public List<DynoPoint> getDynoPoints() {
        return this.dynoPoints;
    }

    public void setDynoPoints(List<DynoPoint> dynoPoints) {
        this.dynoPoints = dynoPoints;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(Base.BaseEngineProto proto) {
        reset();
        super.initFromProto(proto.getBase());
        this.volume = proto.getVolume();
        this.cutOffRpm = proto.getCutOffRpm();
        List<Base.BaseEngineProto.EnginePointProto> list = proto.getDynoPointsList();
        for (Base.BaseEngineProto.EnginePointProto enginePointProto : list) {
            DynoPoint point = new DynoPoint();
            point.rpm = enginePointProto.getRpm();
            point.torque = enginePointProto.getTorque();
            this.dynoPoints.add(point);
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public Base.BaseEngineProto toProto() {
        Base.BaseEngineProto.Builder builder = Base.BaseEngineProto.newBuilder();
        builder.setBase(super.packToProto());
        builder.setVolume(this.volume);
        builder.setCutOffRpm(this.cutOffRpm);
        for (DynoPoint dynoPoint : this.dynoPoints) {
            Base.BaseEngineProto.EnginePointProto.Builder protoPoint = Base.BaseEngineProto.EnginePointProto.newBuilder();
            protoPoint.setRpm(dynoPoint.rpm);
            protoPoint.setTorque(dynoPoint.torque);
            builder.addDynoPoints(protoPoint.build());
        }
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.dynoPoints.clear();
    }

    @Override // mobi.sr.logic.car.upgrades.Upgrade
    public boolean checkUpgrade(UserCar car, UpgradeSlotType type) {
        return true;
    }

    public static class DynoPoint {
        public float rpm;
        public float torque;

        public DynoPoint() {
        }

        public DynoPoint(float rpm, float torque) {
            this.rpm = rpm;
            this.torque = torque;
        }

        public DynoPoint getCopy() {
            return new DynoPoint(this.rpm, this.torque);
        }
    }
}
