package mobi.sr.game.car.physics;

import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.enums.BrakeType;
import mobi.sr.common.enums.SupportAlign;
import mobi.sr.common.proto.compiled.CarDataContainer;

/* JADX INFO: loaded from: classes3.dex */
public class CarStaticData implements ProtoConvertor<CarDataContainer.CarStaticDataProto> {
    private ChassisStaticData chassis = new ChassisStaticData();
    private WheelStaticData frontWheel = new WheelStaticData();
    private WheelStaticData rearWheel = new WheelStaticData();
    private SuspensionStaticData frontSuspension = new SuspensionStaticData();
    private SuspensionStaticData rearSuspension = new SuspensionStaticData();
    private BrakeStaticData frontBrake = new BrakeStaticData();
    private BrakeStaticData rearBrake = new BrakeStaticData();
    private EngineStaticData engine = new EngineStaticData();

    public static CarStaticData newInstance(CarDataContainer.CarStaticDataProto proto) {
        CarStaticData instance = new CarStaticData();
        instance.fromProto(proto);
        return instance;
    }

    public ChassisStaticData getChassis() {
        return this.chassis;
    }

    public WheelStaticData getFrontWheel() {
        return this.frontWheel;
    }

    public WheelStaticData getRearWheel() {
        return this.rearWheel;
    }

    public SuspensionStaticData getFrontSuspension() {
        return this.frontSuspension;
    }

    public SuspensionStaticData getRearSuspension() {
        return this.rearSuspension;
    }

    public BrakeStaticData getFrontBrake() {
        return this.frontBrake;
    }

    public BrakeStaticData getRearBrake() {
        return this.rearBrake;
    }

    public EngineStaticData getEngine() {
        return this.engine;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(CarDataContainer.CarStaticDataProto proto) {
        this.chassis.chassisWidth = proto.getChassisWidth();
        this.frontWheel.diskRadius = proto.getFrontWheelDiskRadius();
        this.frontWheel.diskSize = proto.getFrontWheelDiskSize();
        this.frontWheel.isTires = proto.getFrontWheelIsTires();
        this.frontWheel.razval = proto.getFrontWheelRazval();
        this.frontWheel.rimSize = proto.getFrontWheelRimSize();
        this.frontWheel.tiresHeight = proto.getFrontWheelTiresHeight();
        this.frontWheel.totalWheelRadius = proto.getFrontWheelTotolWheelRadius();
        this.rearWheel.diskRadius = proto.getRearWheelDiskRadius();
        this.rearWheel.diskSize = proto.getRearWheelDiskSize();
        this.rearWheel.isTires = proto.getRearWheelIsTires();
        this.rearWheel.razval = proto.getRearWheelRazval();
        this.rearWheel.rimSize = proto.getRearWheelRimSize();
        this.rearWheel.tiresHeight = proto.getRearWheelTiresHeight();
        this.rearWheel.totalWheelRadius = proto.getRearWheelTotolWheelRadius();
        this.frontSuspension.cylinderHeight = proto.getFrontSuspentionCylinderHeight();
        this.frontSuspension.cylinderWidth = proto.getFrontSuspentionCylinderWidth();
        this.frontSuspension.hubRadius = proto.getFrontSuspentionHubRadius();
        this.frontSuspension.pistonHeight = proto.getFrontSuspentionPistonHeight();
        this.frontSuspension.pistonWidth = proto.getFrontSuspentionPistonWidth();
        this.rearSuspension.cylinderHeight = proto.getRearSuspentionCylinderHeight();
        this.rearSuspension.cylinderWidth = proto.getRearSuspentionCylinderWidth();
        this.rearSuspension.hubRadius = proto.getRearSuspentionHubRadius();
        this.rearSuspension.pistonHeight = proto.getRearSuspentionPistonHeight();
        this.rearSuspension.pistonWidth = proto.getRearSuspentionPistonWidth();
        this.frontBrake.brakeRadius = proto.getFrontBrakeRadius();
        this.frontBrake.brakeType = BrakeType.values()[proto.getFrontBrakeType()];
        this.frontBrake.supportWidth = proto.getFrontBrakeSupportWidth();
        this.frontBrake.supportAlign = SupportAlign.values()[proto.getFrontBrakeSupportAlign()];
        this.rearBrake.brakeRadius = proto.getRearBrakeRadius();
        this.rearBrake.brakeType = BrakeType.values()[proto.getRearBrakeType()];
        this.rearBrake.supportWidth = proto.getRearBrakeSupportWidth();
        this.rearBrake.supportAlign = SupportAlign.values()[proto.getRearBrakeSupportAlign()];
        this.engine.cutOffDownRpm = proto.getCutOffDownRpm();
        this.engine.cutOffRpm = proto.getCutOffRpm();
        this.engine.frontTraction = proto.getFrontTraction();
        this.engine.rearTraction = proto.getRearTraction();
        this.engine.gearsCount = proto.getGearsCount();
        this.engine.idleRpm = proto.getIdleRpm();
        this.engine.maxHp = proto.getMaxHp();
        this.engine.maxTemperature = proto.getMaxTemperature();
        this.engine.turboActive_1 = proto.getTurboActive1();
        this.engine.turboActive_2 = proto.getTurboActive2();
        this.engine.maxPsi_1 = proto.getMaxPsi1();
        this.engine.maxPsi_2 = proto.getMaxPsi2();
        this.engine.greenZone = proto.getGreenZone();
        this.engine.redZone = proto.getRedZone();
        this.engine.yellowZone = proto.getYellowZone();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public CarDataContainer.CarStaticDataProto toProto() {
        return CarDataContainer.CarStaticDataProto.newBuilder().setChassisWidth(this.chassis.chassisWidth).setFrontWheelDiskRadius(this.frontWheel.diskRadius).setFrontWheelDiskSize(this.frontWheel.diskSize).setFrontWheelIsTires(this.frontWheel.isTires).setFrontWheelRazval(this.frontWheel.razval).setFrontWheelRimSize(this.frontWheel.rimSize).setFrontWheelTiresHeight(this.frontWheel.tiresHeight).setFrontWheelTotolWheelRadius(this.frontWheel.totalWheelRadius).setFrontSuspentionPistonHeight(this.frontSuspension.pistonHeight).setFrontSuspentionPistonWidth(this.frontSuspension.pistonWidth).setFrontSuspentionCylinderHeight(this.frontSuspension.cylinderHeight).setFrontSuspentionCylinderWidth(this.frontSuspension.cylinderWidth).setFrontBrakeRadius(this.frontBrake.brakeRadius).setFrontBrakeSupportWidth(this.frontBrake.supportWidth).setFrontBrakeType(this.frontBrake.brakeType.ordinal()).setFrontBrakeSupportAlign(this.frontBrake.supportAlign.ordinal()).setRearWheelDiskRadius(this.rearWheel.diskRadius).setRearWheelDiskSize(this.rearWheel.diskSize).setRearWheelIsTires(this.rearWheel.isTires).setRearWheelRazval(this.rearWheel.razval).setRearWheelRimSize(this.rearWheel.rimSize).setRearWheelTiresHeight(this.rearWheel.tiresHeight).setRearWheelTotolWheelRadius(this.rearWheel.totalWheelRadius).setRearSuspentionPistonHeight(this.rearSuspension.pistonHeight).setRearSuspentionPistonWidth(this.rearSuspension.pistonWidth).setRearSuspentionCylinderHeight(this.rearSuspension.cylinderHeight).setRearSuspentionCylinderWidth(this.rearSuspension.cylinderWidth).setRearBrakeRadius(this.rearBrake.brakeRadius).setRearBrakeSupportWidth(this.rearBrake.supportWidth).setRearBrakeType(this.rearBrake.brakeType.ordinal()).setRearBrakeSupportAlign(this.rearBrake.supportAlign.ordinal()).setCutOffDownRpm(this.engine.cutOffDownRpm).setCutOffRpm(this.engine.cutOffRpm).setFrontTraction(this.engine.frontTraction).setRearTraction(this.engine.rearTraction).setGearsCount(this.engine.gearsCount).setIdleRpm(this.engine.idleRpm).setMaxHp(this.engine.maxHp).setMaxTemperature(this.engine.maxTemperature).setTurboActive1(this.engine.turboActive_1).setTurboActive2(this.engine.turboActive_2).setMaxPsi1(this.engine.maxPsi_1).setMaxPsi2(this.engine.maxPsi_2).setGreenZone(this.engine.greenZone).setYellowZone(this.engine.yellowZone).setRedZone(this.engine.redZone).build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
    }

    public static class ChassisStaticData {
        public float chassisWidth = 0.0f;
    }

    public static class WheelStaticData {
        public float diskSize = 0.0f;
        public int diskRadius = 0;
        public float tiresHeight = 0.0f;
        public float rimSize = 0.0f;
        public float razval = 0.0f;
        public float totalWheelRadius = 0.0f;
        public boolean isTires = false;
    }

    public static class SuspensionStaticData {
        public float cylinderWidth = 0.0f;
        public float cylinderHeight = 0.0f;
        public float pistonWidth = 0.0f;
        public float pistonHeight = 0.0f;
        public float hubRadius = 0.0f;
    }

    public static class BrakeStaticData {
        public float brakeRadius = 0.0f;
        public float supportWidth = 0.0f;
        public BrakeType brakeType = BrakeType.BARREL;
        public SupportAlign supportAlign = SupportAlign.LEFT;
    }

    public static class EngineStaticData {
        public boolean turboActive_1 = false;
        public boolean turboActive_2 = false;
        public float cutOffDownRpm = 0.0f;
        public float cutOffRpm = 0.0f;
        public float maxPsi_1 = 0.0f;
        public float maxPsi_2 = 0.0f;
        public int idleRpm = 0;
        public float maxHp = 0.0f;
        public float maxTemperature = 0.0f;
        public int gearsCount = 0;
        public float yellowZone = 0.0f;
        public float greenZone = 0.0f;
        public float redZone = 0.0f;
        public float frontTraction = 0.0f;
        public float rearTraction = 0.0f;
    }
}
