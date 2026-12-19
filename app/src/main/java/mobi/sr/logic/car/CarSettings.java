package mobi.sr.logic.car;

import com.google.protobuf.InvalidProtocolBufferException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.logic.car.base.GearSetManager;

/* JADX INFO: loaded from: classes3.dex */
public class CarSettings implements ProtoConvertor<mobi.sr.common.proto.compiled.UserCar.CarSettingsProto> {
    static final /* synthetic */ boolean $assertionsDisabled;
    private static final float MAX_GEAR_VALUE = 5.0f;
    private static final float MIN_GEAR_VALUE = 0.1f;
    private GearSetManager gearsSetManager;
    private Map<Integer, Setting> settings;
    private List<Setting> settingsList = null;
    private float mufflerOffsetX = 0.0f;
    private float mufflerOffsetY = 0.0f;
    private int yellowZoneRpm = -1;
    private int greenZoneRpm = -1;
    private int redZoneRpm = -1;

    static {
        $assertionsDisabled = !CarSettings.class.desiredAssertionStatus();
    }

    public CarSettings() {
        this.settings = null;
        this.settings = new HashMap();
        initSettingMap();
    }

    protected void applyActiveSetting(UserCar car) {
        if (!$assertionsDisabled && car == null) {
            throw new AssertionError();
        }
        for (Setting setting : this.settings.values()) {
            if (setting.isActive()) {
                applySettingToCar(setting, car);
                return;
            }
        }
    }

    protected void applyTransmissionSettings(UserCar car) {
        if (!$assertionsDisabled && car == null) {
            throw new AssertionError();
        }
        if (car.isCanConfigTransmission()) {
            car.getTransmissionSlot().setTransmissionSettings(this.gearsSetManager.getCurrentSetMap());
        }
    }

    protected void applyMufflerSettings(UserCar car) {
        if (!$assertionsDisabled && car == null) {
            throw new AssertionError();
        }
        car.getVisual().MUFFLER_OFFSET_X = this.mufflerOffsetX;
        car.getVisual().MUFFLER_OFFSET_Y = this.mufflerOffsetY;
    }

    protected void applyShiftLampSettings(UserCar car) {
        car.getConfig().YELLOW_ZONE = this.yellowZoneRpm;
        car.getConfig().GREEN_ZONE = this.greenZoneRpm;
        car.getConfig().RED_ZONE = this.redZoneRpm;
    }

    protected void updateActiveSetting(UserCar car) {
        if (!$assertionsDisabled && car == null) {
            throw new AssertionError();
        }
        for (Setting setting : this.settings.values()) {
            if (setting.isActive()) {
                saveSetting(setting.getId(), car);
                return;
            }
        }
    }

    public void loadSetting(int settingId, UserCar car) {
        if (!$assertionsDisabled && car == null) {
            throw new AssertionError();
        }
        if (this.settings.containsKey(Integer.valueOf(settingId))) {
            for (Setting setting : this.settings.values()) {
                if (setting.getId() == settingId) {
                    setting.setActive(true);
                } else {
                    setting.setActive(false);
                }
            }
            car.updateConfig();
        }
    }

    public void saveSetting(int settingId, UserCar car) {
        if (!$assertionsDisabled && car == null) {
            throw new AssertionError();
        }
        if (this.settings.containsKey(Integer.valueOf(settingId))) {
            Setting setting = this.settings.get(Integer.valueOf(settingId));
            setting.setFrontSpring(car.getFrontSpringSlot().getCurrent());
            setting.setFrontSuspension(car.getFrontSuspensionSlot().getCurrent());
            setting.setRearSpring(car.getRearSpringSlot().getCurrent());
            setting.setRearSuspension(car.getRearSuspensionSlot().getCurrent());
            setting.setClirence(car.getPneumoSlot().getCurrent());
            this.settings.put(Integer.valueOf(settingId), setting);
        }
    }

    public List<Setting> getSettingsList() {
        if (this.settingsList == null) {
            this.settingsList = new LinkedList(this.settings.values());
            Collections.sort(this.settingsList, new Comparator<Setting>() { // from class: mobi.sr.logic.car.CarSettings.1
                @Override // java.util.Comparator
                public int compare(Setting o1, Setting o2) {
                    if (o1.getId() < o2.getId()) {
                        return -1;
                    }
                    return o1.getId() > o2.getId() ? 1 : 0;
                }
            });
        }
        return this.settingsList;
    }

    private void initSettingMap() {
        this.settings.clear();
        this.settingsList = null;
        Setting defaultSetting = new Setting(1);
        defaultSetting.setActive(true);
        this.settings.put(1, defaultSetting);
        this.settings.put(2, new Setting(2));
        this.settings.put(3, new Setting(3));
        if (this.gearsSetManager == null) {
            this.gearsSetManager = new GearSetManager();
        }
    }

    private void applySettingToCar(Setting setting, UserCar car) {
        if (setting != null && car != null) {
            if (car.isCanConfigFrontSpring()) {
                car.getFrontSpringSlot().getUpgrade().setCurrent(setting.getFrontSpring());
            }
            if (car.isCanConfigFrontSuspension()) {
                car.getFrontSuspensionSlot().getUpgrade().setCurrent(setting.getFrontSuspension());
            }
            if (car.isCanConfigRearSpring()) {
                car.getRearSpringSlot().getUpgrade().setCurrent(setting.getRearSpring());
            }
            if (car.isCanConfigRearSuspension()) {
                car.getRearSuspensionSlot().getUpgrade().setCurrent(setting.getRearSuspension());
            }
            if (car.isCanConfigClirence()) {
                car.getPneumoSlot().getUpgrade().setCurrent(setting.getClirence());
            }
        }
    }

    public List<GearSetting> getTransmissionSettings() {
        List<GearSetting> result = new ArrayList<>();
        Set<Map.Entry<Integer, Float>> entrySet = this.gearsSetManager.getCurrentSetMap().entrySet();
        for (Map.Entry<Integer, Float> integerFloatEntry : entrySet) {
            GearSetting setting = new GearSetting(integerFloatEntry.getKey().intValue(), integerFloatEntry.getValue().floatValue());
            result.add(setting);
        }
        return result;
    }

    public void setupTransmissionSettings(List<GearSetting> settings, int gearSet) {
        this.gearsSetManager.setCurrentSet(gearSet);
        this.gearsSetManager.getCurrentSet().reset();
        for (GearSetting setting : settings) {
            configTransmissionGear(setting.getGearNumber(), setting.getGearValue());
        }
        this.gearsSetManager.getCurrentSet().setConfigured(true);
    }

    public void configTransmissionGear(int gearNumber, float gearValue) {
        if (gearNumber > 0 && !(gearValue < 0.1f) && !(gearValue > 5.0f)) {
            this.gearsSetManager.getCurrentSetMap().put(Integer.valueOf(gearNumber), Float.valueOf(gearValue));
        }
    }

    public void resetTransmissionConfig(int transmissionId) {
        this.gearsSetManager.getCurrentSet().reset(transmissionId);
    }

    public void setMufflerOffset(float offsetX, float offsetY) {
        this.mufflerOffsetX = offsetX;
        this.mufflerOffsetY = offsetY;
    }

    public void setupShiftLamp(int yellowZoneRpm, int greenZoneRpm, int redZoneRpm) {
        this.yellowZoneRpm = yellowZoneRpm;
        if (greenZoneRpm < this.yellowZoneRpm) {
            greenZoneRpm = this.yellowZoneRpm;
        }
        this.greenZoneRpm = greenZoneRpm;
        if (redZoneRpm < this.greenZoneRpm) {
            redZoneRpm = this.greenZoneRpm;
        }
        this.redZoneRpm = redZoneRpm;
    }

    public GearSetManager getGearsSetManager() {
        return this.gearsSetManager;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(mobi.sr.common.proto.compiled.UserCar.CarSettingsProto proto) {
        reset();
        List<mobi.sr.common.proto.compiled.UserCar.SettingProto> list = proto.getSettingsList();
        for (mobi.sr.common.proto.compiled.UserCar.SettingProto settingProto : list) {
            this.settings.put(Integer.valueOf(settingProto.getId()), Setting.newInstance(settingProto));
        }
        this.gearsSetManager.fromProto(proto.getGearSetManager());
        List<mobi.sr.common.proto.compiled.UserCar.GearSettingProto> gearList = proto.getGearSettingsList();
        for (mobi.sr.common.proto.compiled.UserCar.GearSettingProto gearSettingProto : gearList) {
            this.gearsSetManager.getCurrentSetMap().put(Integer.valueOf(gearSettingProto.getGearNumber()), Float.valueOf(gearSettingProto.getGearValue()));
            this.gearsSetManager.configureSets(gearSettingProto.getGearNumber(), gearSettingProto.getGearValue());
        }
        this.mufflerOffsetX = proto.getMufflerOffsetX();
        this.mufflerOffsetY = proto.getMufflerOffsetY();
        this.yellowZoneRpm = proto.getYellowZoneRpm();
        this.greenZoneRpm = proto.getGreenZoneRpm();
        this.redZoneRpm = proto.getRedZoneRpm();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.UserCar.CarSettingsProto toProto() {
        mobi.sr.common.proto.compiled.UserCar.CarSettingsProto.Builder builder = mobi.sr.common.proto.compiled.UserCar.CarSettingsProto.newBuilder();
        List<Setting> list = getSettingsList();
        for (Setting setting : list) {
            builder.addSettings(setting.toProto());
        }
        Set<Map.Entry<Integer, Float>> entrySet = this.gearsSetManager.getCurrentSetMap().entrySet();
        for (Map.Entry<Integer, Float> integerFloatEntry : entrySet) {
            GearSetting setting2 = new GearSetting(integerFloatEntry.getKey().intValue(), integerFloatEntry.getValue().floatValue());
            builder.addGearSettings(setting2.toProto());
        }
        builder.setGearSetManager(this.gearsSetManager.toProto());
        builder.setMufflerOffsetX(this.mufflerOffsetX);
        builder.setMufflerOffsetY(this.mufflerOffsetY);
        builder.setYellowZoneRpm(this.yellowZoneRpm);
        builder.setGreenZoneRpm(this.greenZoneRpm);
        builder.setRedZoneRpm(this.redZoneRpm);
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        initSettingMap();
        this.mufflerOffsetX = 0.0f;
        this.mufflerOffsetY = 0.0f;
        this.yellowZoneRpm = -1;
        this.greenZoneRpm = -1;
        this.redZoneRpm = -1;
    }

    public static class Setting implements ProtoConvertor<mobi.sr.common.proto.compiled.UserCar.SettingProto> {
        private int id;
        private boolean isActive = false;
        private float frontSpring = 0.0f;
        private float frontSuspension = 0.0f;
        private float rearSpring = 0.0f;
        private float rearSuspension = 0.0f;
        private float clirence = 0.0f;

        public Setting(int id) {
            this.id = 0;
            this.id = id;
        }

        public static Setting newInstance(mobi.sr.common.proto.compiled.UserCar.SettingProto proto) {
            Setting instance = new Setting(proto.getId());
            instance.fromProto(proto);
            return instance;
        }

        public int getId() {
            return this.id;
        }

        public boolean isActive() {
            return this.isActive;
        }

        public void setActive(boolean isActive) {
            this.isActive = isActive;
        }

        public float getRearSuspension() {
            return this.rearSuspension;
        }

        void setRearSuspension(float rearSuspension) {
            this.rearSuspension = rearSuspension;
        }

        public float getRearSpring() {
            return this.rearSpring;
        }

        void setRearSpring(float rearSpring) {
            this.rearSpring = rearSpring;
        }

        public float getFrontSuspension() {
            return this.frontSuspension;
        }

        void setFrontSuspension(float frontSuspension) {
            this.frontSuspension = frontSuspension;
        }

        public float getFrontSpring() {
            return this.frontSpring;
        }

        void setFrontSpring(float frontSpring) {
            this.frontSpring = frontSpring;
        }

        public float getClirence() {
            return this.clirence;
        }

        void setClirence(float clirence) {
            this.clirence = clirence;
        }

        @Override // mobi.square.common.proto.ProtoConvertor
        public void fromProto(mobi.sr.common.proto.compiled.UserCar.SettingProto proto) {
            reset();
            this.id = proto.getId();
            this.isActive = proto.getIsActive();
            this.frontSpring = proto.getFrontSpring();
            this.frontSuspension = proto.getFrontSuspension();
            this.rearSpring = proto.getRearSpring();
            this.rearSuspension = proto.getRearSuspension();
            this.clirence = proto.getClirence();
        }

        @Override // mobi.square.common.proto.ProtoConvertor
        public mobi.sr.common.proto.compiled.UserCar.SettingProto toProto() {
            mobi.sr.common.proto.compiled.UserCar.SettingProto.Builder builder = mobi.sr.common.proto.compiled.UserCar.SettingProto.newBuilder();
            builder.setId(this.id);
            builder.setIsActive(this.isActive);
            builder.setFrontSpring(this.frontSpring);
            builder.setFrontSuspension(this.frontSuspension);
            builder.setRearSpring(this.rearSpring);
            builder.setRearSuspension(this.rearSuspension);
            builder.setClirence(this.clirence);
            return builder.build();
        }

        @Override // mobi.square.common.proto.ProtoConvertor
        public void reset() {
            this.isActive = false;
            this.frontSpring = 0.0f;
            this.frontSuspension = 0.0f;
            this.rearSpring = 0.0f;
            this.rearSuspension = 0.0f;
            this.clirence = 0.0f;
        }
    }

    public static class GearSetting implements ProtoConvertor<mobi.sr.common.proto.compiled.UserCar.GearSettingProto> {
        private int gearNumber;
        private float gearValue;

        public static GearSetting valueOf(byte[] data) {
            if (data == null) {
                return null;
            }
            try {
                mobi.sr.common.proto.compiled.UserCar.GearSettingProto proto = mobi.sr.common.proto.compiled.UserCar.GearSettingProto.parseFrom(data);
                return newInstance(proto);
            } catch (InvalidProtocolBufferException e) {
                e.printStackTrace();
                return null;
            }
        }

        public static GearSetting newInstance(mobi.sr.common.proto.compiled.UserCar.GearSettingProto proto) {
            GearSetting instance = new GearSetting();
            instance.fromProto(proto);
            return instance;
        }

        private GearSetting() {
            this.gearNumber = 0;
            this.gearValue = 0.0f;
        }

        public GearSetting(int gearNumber, float gearValue) {
            this.gearNumber = 0;
            this.gearValue = 0.0f;
            this.gearNumber = gearNumber;
            this.gearValue = gearValue;
        }

        public void setGearNumber(int gearNumber) {
            this.gearNumber = gearNumber;
        }

        public int getGearNumber() {
            return this.gearNumber;
        }

        public void setGearValue(float gearValue) {
            this.gearValue = gearValue;
        }

        public float getGearValue() {
            return this.gearValue;
        }

        @Override // mobi.square.common.proto.ProtoConvertor
        public void fromProto(mobi.sr.common.proto.compiled.UserCar.GearSettingProto proto) {
            reset();
            this.gearNumber = proto.getGearNumber();
            this.gearValue = proto.getGearValue();
        }

        @Override // mobi.square.common.proto.ProtoConvertor
        public mobi.sr.common.proto.compiled.UserCar.GearSettingProto toProto() {
            mobi.sr.common.proto.compiled.UserCar.GearSettingProto.Builder builder = mobi.sr.common.proto.compiled.UserCar.GearSettingProto.newBuilder();
            builder.setGearNumber(this.gearNumber);
            builder.setGearValue(this.gearValue);
            return builder.build();
        }

        @Override // mobi.square.common.proto.ProtoConvertor
        public void reset() {
        }
    }
}
