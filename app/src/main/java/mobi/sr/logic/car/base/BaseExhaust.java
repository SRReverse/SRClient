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
public class BaseExhaust extends Upgrade implements ProtoConvertor<Base.BaseExhaustProto> {
    private List<String> classes;
    private Map<Integer, ExhaustPoint> exhaustPoints;
    private String image;
    private int soundType;
    private float torque;

    public BaseExhaust(int baseId) {
        super(baseId);
        this.torque = 0.0f;
        this.exhaustPoints = new HashMap();
        this.classes = new LinkedList();
        this.image = null;
        this.soundType = 0;
    }

    private BaseExhaust() {
        this.torque = 0.0f;
        this.exhaustPoints = new HashMap();
        this.classes = new LinkedList();
        this.image = null;
        this.soundType = 0;
    }

    @Override // mobi.sr.logic.car.upgrades.Upgrade
    protected Upgrade getCopy() {
        BaseExhaust copy = new BaseExhaust();
        copy.fromProto(toProto());
        return copy;
    }

    @Override // mobi.sr.logic.car.upgrades.Upgrade
    public boolean checkUpgrade(UserCar car, UpgradeSlotType slotType) {
        return this.classes.isEmpty() || this.classes.contains(car.getCarClass()) || this.carId == car.getId();
    }

    public float getTorque() {
        return getGrade().applyPartial(this.torque);
    }

    public void setTorque(float torque) {
        this.torque = torque;
    }

    public Map<Integer, ExhaustPoint> getExhaustPoints() {
        return this.exhaustPoints;
    }

    public void setExhaustPoints(Map<Integer, ExhaustPoint> exhaustPoints) {
        this.exhaustPoints = exhaustPoints;
    }

    public List<String> getClasses() {
        return this.classes;
    }

    public void setClasses(List<String> classes) {
        this.classes = classes;
    }

    public String getImage() {
        return this.image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public int getSoundType() {
        return this.soundType;
    }

    public void setSoundType(int soundType) {
        this.soundType = soundType;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(Base.BaseExhaustProto proto) {
        reset();
        super.initFromProto(proto.getBase());
        setType(UpgradeType.valueOf(proto.getType()));
        this.torque = proto.getTorque();
        List<Base.BaseExhaustProto.ExhaustPointProto> pointsList = proto.getExhaustPointsList();
        for (Base.BaseExhaustProto.ExhaustPointProto exhaustPointProto : pointsList) {
            ExhaustPoint point = ExhaustPoint.newInstance(exhaustPointProto);
            if (point != null) {
                this.exhaustPoints.put(Integer.valueOf(point.index), point);
            }
        }
        ProtocolStringList list = proto.getClassesList();
        for (String carClass : list) {
            this.classes.add(carClass);
        }
        if (proto.hasImage()) {
            this.image = proto.getImage();
        }
        this.soundType = proto.getSoundType();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public Base.BaseExhaustProto toProto() {
        Base.BaseExhaustProto.Builder builder = Base.BaseExhaustProto.newBuilder();
        builder.setBase(super.packToProto());
        builder.setType(getType().toString());
        builder.setTorque(this.torque);
        Collection<ExhaustPoint> poinstVals = this.exhaustPoints.values();
        for (ExhaustPoint poinstVal : poinstVals) {
            builder.addExhaustPoints(poinstVal.toProto());
        }
        for (String carClass : this.classes) {
            builder.addClasses(carClass);
        }
        if (this.image != null) {
            builder.setImage(this.image);
        }
        builder.setSoundType(this.soundType);
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.torque = 0.0f;
        this.exhaustPoints.clear();
        this.classes.clear();
        this.image = null;
        this.soundType = 0;
        this.carId = -1L;
    }

    public static class ExhaustPoint implements ProtoConvertor<Base.BaseExhaustProto.ExhaustPointProto> {
        public int index = 0;
        public float torque = 0.0f;

        public static ExhaustPoint newInstance(Base.BaseExhaustProto.ExhaustPointProto proto) {
            if (proto == null) {
                return null;
            }
            ExhaustPoint instance = new ExhaustPoint();
            instance.fromProto(proto);
            return instance;
        }

        @Override // mobi.square.common.proto.ProtoConvertor
        public void fromProto(Base.BaseExhaustProto.ExhaustPointProto proto) {
            reset();
            this.index = proto.getIndex();
            this.torque = proto.getTorque();
        }

        @Override // mobi.square.common.proto.ProtoConvertor
        public Base.BaseExhaustProto.ExhaustPointProto toProto() {
            Base.BaseExhaustProto.ExhaustPointProto.Builder builder = Base.BaseExhaustProto.ExhaustPointProto.newBuilder();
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
}
