package mobi.sr.logic.car.base;

import com.google.protobuf.ProtocolStringList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.upgrades.Upgrade;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.car.upgrades.UpgradeType;
import org.apache.commons.configuration2.tree.DefaultExpressionEngineSymbols;

/* JADX INFO: loaded from: classes3.dex */
public class BaseCamshaft extends Upgrade implements ProtoConvertor<Base.BaseCamshaftProto> {
    private Map<Integer, CamshaftPoint> camshaftPoints;
    private Map<Integer, CamshaftSwapPoint> camshaftSwapPoints;
    private List<String> classes;
    private float rpm;

    public BaseCamshaft(int baseId) {
        super(baseId, UpgradeType.CAMSHAFTS);
        this.camshaftPoints = new HashMap();
        this.camshaftSwapPoints = new HashMap();
        this.classes = new LinkedList();
        this.rpm = 0.0f;
    }

    private BaseCamshaft() {
        this.camshaftPoints = new HashMap();
        this.camshaftSwapPoints = new HashMap();
        this.classes = new LinkedList();
        this.rpm = 0.0f;
        setType(UpgradeType.CAMSHAFTS);
    }

    @Override // mobi.sr.logic.car.upgrades.Upgrade
    protected Upgrade getCopy() {
        BaseCamshaft copy = new BaseCamshaft();
        copy.fromProto(toProto());
        return copy;
    }

    public Map<Integer, CamshaftPoint> getCamshaftPoints() {
        return this.camshaftPoints;
    }

    public void setCamshaftPoints(Map<Integer, CamshaftPoint> camshaftPoints) {
        this.camshaftPoints = camshaftPoints;
    }

    public Map<Integer, CamshaftSwapPoint> getCamshaftSwapPoints() {
        return this.camshaftSwapPoints;
    }

    public void setCamshaftSwapPoints(Map<Integer, CamshaftSwapPoint> camshaftSwapPoints) {
        this.camshaftSwapPoints = camshaftSwapPoints;
    }

    public List<String> getClasses() {
        return this.classes;
    }

    public void setClasses(List<String> classes) {
        this.classes = classes;
    }

    public float getRpm() {
        return getGrade().applyPartial(this.rpm);
    }

    public void setRpm(float rpm) {
        this.rpm = rpm;
    }

    @Override // mobi.sr.logic.car.upgrades.Upgrade
    public boolean checkUpgrade(UserCar car, UpgradeSlotType slotType) {
        return this.classes.isEmpty() || this.classes.contains(car.getCarClass()) || this.carId == car.getId();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(Base.BaseCamshaftProto proto) {
        reset();
        super.initFromProto(proto.getBase());
        List<Base.BaseCamshaftProto.CamshaftPointProto> pointsList = proto.getCamshaftPointsList();
        for (Base.BaseCamshaftProto.CamshaftPointProto camshaftPointProto : pointsList) {
            CamshaftPoint point = CamshaftPoint.newInstance(camshaftPointProto);
            if (point != null) {
                this.camshaftPoints.put(Integer.valueOf(point.index), point);
            }
        }
        List<Base.BaseCamshaftProto.CamshaftSwapPointProto> swapPointsList = proto.getCamshaftSwapPointsList();
        for (Base.BaseCamshaftProto.CamshaftSwapPointProto camshaftSwapPointProto : swapPointsList) {
            CamshaftSwapPoint point2 = CamshaftSwapPoint.newInstance(camshaftSwapPointProto);
            if (point2 != null) {
                this.camshaftSwapPoints.put(Integer.valueOf(point2.index1), point2);
            }
        }
        this.rpm = proto.getRpm();
        ProtocolStringList list = proto.getClassesList();
        for (String carClass : list) {
            this.classes.add(carClass);
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public Base.BaseCamshaftProto toProto() {
        Base.BaseCamshaftProto.Builder builder = Base.BaseCamshaftProto.newBuilder();
        builder.setBase(super.packToProto());
        Collection<CamshaftPoint> pointsVals = this.camshaftPoints.values();
        for (CamshaftPoint pointsVal : pointsVals) {
            builder.addCamshaftPoints(pointsVal.toProto());
        }
        Collection<CamshaftSwapPoint> swapPointsVals = this.camshaftSwapPoints.values();
        for (CamshaftSwapPoint swapPointsVal : swapPointsVals) {
            builder.addCamshaftSwapPoints(swapPointsVal.toProto());
        }
        builder.setRpm(this.rpm);
        for (String carClass : this.classes) {
            builder.addClasses(carClass);
        }
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.camshaftPoints.clear();
        this.camshaftSwapPoints.clear();
        this.classes.clear();
        this.rpm = 0.0f;
    }

    public static class CamshaftPoint implements ProtoConvertor<Base.BaseCamshaftProto.CamshaftPointProto> {
        public int index = 0;
        public float torque = 0.0f;

        public static CamshaftPoint newInstance(Base.BaseCamshaftProto.CamshaftPointProto proto) {
            if (proto == null) {
                return null;
            }
            CamshaftPoint instance = new CamshaftPoint();
            instance.fromProto(proto);
            return instance;
        }

        @Override // mobi.square.common.proto.ProtoConvertor
        public void fromProto(Base.BaseCamshaftProto.CamshaftPointProto proto) {
            reset();
            this.index = proto.getIndex();
            this.torque = proto.getTorque();
        }

        @Override // mobi.square.common.proto.ProtoConvertor
        public Base.BaseCamshaftProto.CamshaftPointProto toProto() {
            Base.BaseCamshaftProto.CamshaftPointProto.Builder builder = Base.BaseCamshaftProto.CamshaftPointProto.newBuilder();
            builder.setIndex(this.index);
            builder.setTorque(this.torque);
            return builder.build();
        }

        @Override // mobi.square.common.proto.ProtoConvertor
        public void reset() {
            this.index = 0;
            this.torque = 0.0f;
        }

        public String toString() {
            return this.index + DefaultExpressionEngineSymbols.DEFAULT_INDEX_START + this.torque + DefaultExpressionEngineSymbols.DEFAULT_INDEX_END;
        }
    }

    public static class CamshaftSwapPoint implements ProtoConvertor<Base.BaseCamshaftProto.CamshaftSwapPointProto> {
        public int index1 = 0;
        public int index2 = 0;

        public static CamshaftSwapPoint newInstance(Base.BaseCamshaftProto.CamshaftSwapPointProto proto) {
            if (proto == null) {
                return null;
            }
            CamshaftSwapPoint instance = new CamshaftSwapPoint();
            instance.fromProto(proto);
            return instance;
        }

        @Override // mobi.square.common.proto.ProtoConvertor
        public void fromProto(Base.BaseCamshaftProto.CamshaftSwapPointProto proto) {
            reset();
            this.index1 = proto.getIndex1();
            this.index2 = proto.getIndex2();
        }

        @Override // mobi.square.common.proto.ProtoConvertor
        public Base.BaseCamshaftProto.CamshaftSwapPointProto toProto() {
            Base.BaseCamshaftProto.CamshaftSwapPointProto.Builder builder = Base.BaseCamshaftProto.CamshaftSwapPointProto.newBuilder();
            builder.setIndex1(this.index1);
            builder.setIndex2(this.index2);
            return builder.build();
        }

        @Override // mobi.square.common.proto.ProtoConvertor
        public void reset() {
            this.index1 = 0;
            this.index2 = 0;
        }

        public String toString() {
            return this.index1 + "<>" + this.index2;
        }
    }
}
