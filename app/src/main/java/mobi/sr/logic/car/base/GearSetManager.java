package mobi.sr.logic.car.base;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.UserCar;
import mobi.sr.logic.database.TransmissionDatabase;

/* JADX INFO: loaded from: classes3.dex */
public class GearSetManager implements ProtoConvertor<UserCar.GearSetManagerProto> {
    private ArrayList<GearSet> sets;
    private int currentSet = 0;
    private UserCar userCar = this.userCar;
//    private UserCar userCar = this.userCar;

    public GearSetManager() {
        this.sets = null;
        this.sets = new ArrayList<>();
        this.sets.add(new GearSet());
        this.sets.add(new GearSet());
        this.sets.add(new GearSet());
    }

    public void setCurrentSet(int current) {
        if (this.currentSet != current) {
            this.currentSet = current;
        }
    }

    public int getCurrentSetNumber() {
        return this.currentSet;
    }

    public GearSet getCurrentSet() {
        return this.sets.get(this.currentSet);
    }

    public Map<Integer, Float> getCurrentSetMap() {
        return getCurrentSet().getSet();
    }

    public void configureSets(int gear, float value) {
        for (GearSet set : this.sets) {
            if (!set.isConfigured()) {
                set.getSet().put(Integer.valueOf(gear), Float.valueOf(value));
            }
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(UserCar.GearSetManagerProto proto) {
        reset();
        this.currentSet = proto.getGearSetNumber();
        this.sets.clear();
        List<UserCar.GearSetProto> gearSets = proto.getGearSetList();
        for (UserCar.GearSetProto gsProto : gearSets) {
            GearSet set = new GearSet(gsProto);
            this.sets.add(set);
        }
        while (this.sets.size() < 3) {
            this.sets.add(new GearSet());
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public UserCar.GearSetManagerProto toProto() {
        UserCar.GearSetManagerProto.Builder builder = UserCar.GearSetManagerProto.newBuilder();
        builder.setGearSetNumber(getCurrentSetNumber());
        for (GearSet set : this.sets) {
            builder.addGearSet(set.toProto());
        }
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.currentSet = 0;
        this.sets.clear();
    }

    public static class GearSet implements ProtoConvertor<UserCar.GearSetProto> {
        private boolean isConfigured;
        private HashMap<Integer, Float> set;

        public GearSet(UserCar.GearSetProto proto) {
            this();
            fromProto(proto);
        }

        public GearSet() {
            this.isConfigured = false;
            this.set = new HashMap<>();
            reset();
        }

        public HashMap<Integer, Float> getSet() {
            return this.set;
        }

        public void setConfigured(boolean configured) {
            this.isConfigured = configured;
        }

        @Override // mobi.square.common.proto.ProtoConvertor
        public void fromProto(UserCar.GearSetProto proto) {
            reset();
            this.isConfigured = proto.getIsConfigured();
            List<UserCar.GearSettingProto> list = proto.getGearSettingsList();
            for (UserCar.GearSettingProto setting : list) {
                this.set.put(Integer.valueOf(setting.getGearNumber()), Float.valueOf(setting.getGearValue()));
            }
        }

        @Override // mobi.square.common.proto.ProtoConvertor
        public UserCar.GearSetProto toProto() {
            UserCar.GearSetProto.Builder builder = UserCar.GearSetProto.newBuilder();
            Set<Map.Entry<Integer, Float>> entrySet = this.set.entrySet();
            for (Map.Entry<Integer, Float> entry : entrySet) {
                UserCar.GearSettingProto.Builder gspBuilder = UserCar.GearSettingProto.newBuilder();
                gspBuilder.setGearNumber(entry.getKey().intValue());
                gspBuilder.setGearValue(entry.getValue().floatValue());
                builder.addGearSettings(gspBuilder.build());
            }
            builder.setIsConfigured(isConfigured());
            return builder.build();
        }

        @Override // mobi.square.common.proto.ProtoConvertor
        public void reset() {
            setConfigured(false);
            this.set.put(1, Float.valueOf(3.242f));
            this.set.put(2, Float.valueOf(1.989f));
            this.set.put(3, Float.valueOf(1.289f));
            this.set.put(4, Float.valueOf(1.0f));
            this.set.put(5, Float.valueOf(0.759f));
            this.set.put(6, Float.valueOf(0.645f));
        }

        public void reset(int transmissionId) {
            setConfigured(false);
            List<BaseTransmission.GearPoint> baseGearsList = TransmissionDatabase.get(transmissionId).getGears();
            for (BaseTransmission.GearPoint gearPoint : baseGearsList) {
                this.set.put(Integer.valueOf(gearPoint.gearNumber), Float.valueOf(gearPoint.gearValue));
            }
        }

        public boolean isConfigured() {
            return this.isConfigured;
        }
    }
}
