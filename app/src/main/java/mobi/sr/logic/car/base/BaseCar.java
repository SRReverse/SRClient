package mobi.sr.logic.car.base;

import java.util.List;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.enums.SupportAlign;
import mobi.sr.common.proto.compiled.Base;
import mobi.sr.logic.car.CarConfig;
import mobi.sr.logic.car.CarVisual;
import mobi.sr.logic.car.paint.Paint;
import mobi.sr.logic.database.BrakeDatabase;
import mobi.sr.logic.database.DiskDatabase;
import mobi.sr.logic.database.EngineDatabase;
import mobi.sr.logic.database.SpringDatabase;
import mobi.sr.logic.database.SuspensionDatabase;
import mobi.sr.logic.database.TiresDatabase;
import mobi.sr.logic.database.TransmissionDatabase;
import mobi.sr.logic.database.TuningDatabase;
import mobi.sr.logic.money.Money;

/* JADX INFO: loaded from: classes3.dex */
public class BaseCar implements ProtoConvertor<Base.BaseCarProto> {
    private int baseId;
    private Money price;
    private CarConfig config = null;
    private CarVisual visual = null;
    private Paint paint = null;
    private float chassisWidth = 0.0f;
    private float arcRadius = 0.0f;
    private float carMass = 0.0f;
    private float carMassDelta = 0.0f;
    private float massClirence = 0.0f;
    private float massBalance = 0.0f;
    private float clirence = 0.0f;
    private float brakeTraction = 0.0f;
    private float gripBonus = 0.0f;
    private int engineBaseId = 0;
    private float driveTraction = 0.0f;
    private int transmissionBaseId = 0;
    private int maxDiskSize = 0;
    private int diskBaseId = 0;
    private int tiresBaseId = 0;
    private int frontSuspensionBaseId = 0;
    private int frontSpringBaseId = 0;
    private int frontBrakeBaseId = 0;
    private SupportAlign frontBrakeBaseSupportAlign = SupportAlign.LEFT;
    private int rearSuspensionBaseId = 0;
    private int rearSpringBaseId = 0;
    private int rearBrakeBaseId = 0;
    private SupportAlign rearBrakeBaseSupportAlign = SupportAlign.LEFT;
    private int rearBumperBaseId = 0;
    private int centerBumperBaseId = 0;
    private int frontBumperBaseId = 0;
    private String image = null;
    private int level = 0;
    private String carClass = null;
    private int shopIndex = 0;
    private float cx = 0.0f;
    private float square = 0.0f;
    private int baseColorId = -1;

    public BaseCar(int baseId) {
        this.baseId = 0;
        this.price = null;
        this.baseId = baseId;
        this.price = Money.newBuilder().build();
    }

    public BaseCar getCopy() {
        BaseCar instance = new BaseCar(this.baseId);
        instance.fromProto(toProto());
        return instance;
    }

    public void updateConfigs() {
        this.config = new CarConfig();
        this.config.CHASSIS_WIDTH = getChassisWidth();
        this.config.ARC_RADIUS = getArcRadius();
        this.config.CAR_MASS = getCarMass();
        this.config.CAR_MASS_DELTA = getCarMassDelta();
        this.config.MASS_CLIRENCE = getMassClirence();
        this.config.MASS_BALANCE = getMassBalance();
        this.config.CLIRENCE = getClirence();
        this.config.FRONT_CLIRENCE = 0.0f;
        this.config.REAR_CLIRENCE = 0.0f;
        this.config.BRAKE_TRACTION = getBrakeTraction();
        this.config.FRONT_SUSPENSION_FREQUENCY = SpringDatabase.get(getFrontSpringBaseId()).getFrequency();
        this.config.FRONT_SUSPENSION_DAMPING = SuspensionDatabase.get(getFrontSuspensionBaseId()).getDamping();
        this.config.REAR_SUSPENSION_FREQUENCY = SpringDatabase.get(getRearSpringBaseId()).getFrequency();
        this.config.REAR_SUSPENSION_DAMPING = SuspensionDatabase.get(getRearSuspensionBaseId()).getDamping();
        this.config.DRIVE_TRACTION = getDriveTraction();
        this.config.MAIN_GEAR = TransmissionDatabase.get(getTransmissionBaseId()).getMainGear();
        this.config.GEARS = TransmissionDatabase.get(getTransmissionBaseId()).getGearsCount();
        this.config.GEARS_POINTS.clear();
        List<BaseTransmission.GearPoint> baseGearsList = TransmissionDatabase.get(getTransmissionBaseId()).getGears();
        for (BaseTransmission.GearPoint gearPoint : baseGearsList) {
            this.config.GEARS_POINTS.add(new BaseTransmission.GearPoint(gearPoint.gearNumber, gearPoint.gearValue));
        }
        this.config.SHIFT_SPEED = TransmissionDatabase.get(getTransmissionBaseId()).getShiftSpeed();
        this.config.DYNO_POINTS = EngineDatabase.get(getEngineBaseId()).getCopy().getDynoPoints();
        this.config.CUT_OFF_RPM = EngineDatabase.get(getEngineBaseId()).getCopy().getCutOffRpm();
        this.config.ENGINE_VOLUME = EngineDatabase.get(getEngineBaseId()).getCopy().getVolume();
        this.config.HP = this.config.getMaxHp();
        this.config.DISK_SIZE = DiskDatabase.get(getDiskBaseId()).getRadius();
        this.config.TIRES_FRICTION = TiresDatabase.get(getTiresBaseId()).getFriction() + getGripBonus();
        this.config.TIRES_FRICTION_COEFFICIENT = TiresDatabase.get(getTiresBaseId()).getFrictionCoefficient();
        this.config.TIRES_TEMPERATIRE_COEFFICIENT = TiresDatabase.get(getTiresBaseId()).getTemperatureCoefficient();
        this.config.TIRES_WIDTH = TiresDatabase.get(getTiresBaseId()).getWidth();
        this.config.TIRES_SIDE = TiresDatabase.get(getTiresBaseId()).getSide();
        this.config.FRONT_DISK_SIZE = DiskDatabase.get(getDiskBaseId()).getRadius();
        this.config.FRONT_TIRES_FRICTION = TiresDatabase.get(getTiresBaseId()).getFriction() + getGripBonus();
        this.config.FRONT_TIRES_FRICTION_COEFFICIENT = TiresDatabase.get(getTiresBaseId()).getFrictionCoefficient();
        this.config.FRONT_TIRES_TEMPERATIRE_COEFFICIENT = TiresDatabase.get(getTiresBaseId()).getTemperatureCoefficient();
        this.config.FRONT_TIRES_WIDTH = TiresDatabase.get(getTiresBaseId()).getWidth();
        this.config.FRONT_TIRES_SIDE = TiresDatabase.get(getTiresBaseId()).getSide();
        this.config.REAR_TIRES_SMOKE = TiresDatabase.get(getTiresBaseId()).getColor();
        this.config.REAR_TIRES_SMOKE = TiresDatabase.get(getTiresBaseId()).getColor();
        this.config.FRONT_BREAKE_SIZE = BrakeDatabase.get(getFrontBrakeBaseId()).getRadius();
        this.config.FRONT_SUPPORT_WIDTH = BrakeDatabase.get(getFrontBrakeBaseId()).getSupportWidth();
        this.config.FRONT_SUPPORT_ALIGN = getFrontBrakeBaseSupportAlign();
        this.config.FRONT_BRAKE_TYPE = BrakeDatabase.get(getFrontBrakeBaseId()).getBrakeType();
        this.config.REAR_BREAKE_SIZE = BrakeDatabase.get(getRearBrakeBaseId()).getRadius();
        this.config.REAR_SUPPORT_WIDTH = BrakeDatabase.get(getRearBrakeBaseId()).getSupportWidth();
        this.config.REAR_SUPPORT_ALIGN = getRearBrakeBaseSupportAlign();
        this.config.REAR_BRAKE_TYPE = BrakeDatabase.get(getRearBrakeBaseId()).getBrakeType();
        this.config.CX = getCx();
        this.config.SQUARE = getSquare();
        this.visual = new CarVisual();
        this.visual.CAR_ATLAS = getImage();
        this.visual.REAR_BUMPER_NAME = TuningDatabase.get(getRearBumperBaseId()).getImage();
        this.visual.REAR_BUMPER_PAINTING = TuningDatabase.get(getRearBumperBaseId()).isPainting();
        this.visual.CENTER_BUMPER_NAME = TuningDatabase.get(getCenterBumperBaseId()).getImage();
        this.visual.CENTER_BUMPER_PAINTING = TuningDatabase.get(getCenterBumperBaseId()).isPainting();
        this.visual.FRONT_BUMPER_NAME = TuningDatabase.get(getFrontBumperBaseId()).getImage();
        this.visual.FRONT_BUMPER_PAINTING = TuningDatabase.get(getFrontBumperBaseId()).isPainting();
        this.visual.SPOILER_NAME = "spoiler";
        this.visual.SPOILER_PAINTING = true;
        this.visual.SUSPENSION_HUB_IMAGE = "hub";
        this.visual.FRONT_SUSPENSION_IMAGE = SuspensionDatabase.get(getFrontSuspensionBaseId()).getCylinderImage();
        this.visual.FRONT_SUSPENSION_PISTON_IMAGE = SuspensionDatabase.get(getFrontSuspensionBaseId()).getPistonImage();
        this.visual.FRONT_SUSPENSION_SPRING_IMAGE = SpringDatabase.get(getFrontSpringBaseId()).getImage();
        this.visual.REAR_SUSPENSION_IMAGE = SuspensionDatabase.get(getRearSuspensionBaseId()).getCylinderImage();
        this.visual.REAR_SUSPENSION_PISTON_IMAGE = SuspensionDatabase.get(getRearSuspensionBaseId()).getPistonImage();
        this.visual.REAR_SUSPENSION_SPRING_IMAGE = SpringDatabase.get(getFrontSpringBaseId()).getImage();
        this.visual.DISK_IMAGE = DiskDatabase.get(getDiskBaseId()).getImage();
        this.visual.TIRES_IMAGE = TiresDatabase.get(getTiresBaseId()).getImage();
        this.visual.FRONT_DISK_IMAGE = DiskDatabase.get(getDiskBaseId()).getImage();
        this.visual.FRONT_TIRES_IMAGE = TiresDatabase.get(getTiresBaseId()).getImage();
        this.visual.FRONT_BRAKE_IMAGE = BrakeDatabase.get(getFrontBrakeBaseId()).getImage();
        this.visual.FRONT_SUPPORT_IMAGE = BrakeDatabase.get(getFrontBrakeBaseId()).getSupportImage();
        this.visual.REAR_BRAKE_IMAGE = BrakeDatabase.get(getRearBrakeBaseId()).getImage();
        this.visual.REAR_SUPPORT_IMAGE = BrakeDatabase.get(getRearBrakeBaseId()).getSupportImage();
    }

    public CarConfig getConfig() {
        if (this.config == null) {
            updateConfigs();
        }
        return this.config;
    }

    public int getBaseId() {
        return this.baseId;
    }

    public void setBaseId(int baseId) {
        this.baseId = baseId;
    }

    public float getChassisWidth() {
        return this.chassisWidth;
    }

    public void setChassisWidth(float chassisWidth) {
        this.chassisWidth = chassisWidth;
    }

    public float getArcRadius() {
        return this.arcRadius;
    }

    public void setArcRadius(float arcRadius) {
        this.arcRadius = arcRadius;
    }

    public float getCarMass() {
        return this.carMass;
    }

    public void setCarMass(float carMass) {
        this.carMass = carMass;
    }

    public float getCarMassDelta() {
        return this.carMassDelta;
    }

    public void setCarMassDelta(float carMassDelta) {
        this.carMassDelta = carMassDelta;
    }

    public float getMassClirence() {
        return this.massClirence;
    }

    public void setMassClirence(float massClirence) {
        this.massClirence = massClirence;
    }

    public float getMassBalance() {
        return this.massBalance;
    }

    public void setMassBalance(float massBalance) {
        this.massBalance = massBalance;
    }

    public float getClirence() {
        return this.clirence;
    }

    public void setClirence(float clirence) {
        this.clirence = clirence;
    }

    public float getBrakeTraction() {
        return this.brakeTraction;
    }

    public void setBrakeTraction(float brakeTraction) {
        this.brakeTraction = brakeTraction;
    }

    public float getGripBonus() {
        return this.gripBonus;
    }

    public void setGripBonus(float gripBonus) {
        this.gripBonus = gripBonus;
    }

    public float getDriveTraction() {
        return this.driveTraction;
    }

    public float getHp() {
        return this.config.HP;
    }

    public float getMaxRpm() {
        return this.config.CUT_OFF_RPM;
    }

    public void setDriveTraction(float driveTraction) {
        this.driveTraction = driveTraction;
    }

    public int getEngineBaseId() {
        return this.engineBaseId;
    }

    public void setEngineBaseId(int engineBaseId) {
        this.engineBaseId = engineBaseId;
    }

    public float getMainGear() {
        return this.config.MAIN_GEAR;
    }

    public int getGearsCount() {
        return this.config.GEARS;
    }

    public float getDrive() {
        return this.config.TIRES_FRICTION + this.config.FRONT_TIRES_FRICTION;
    }

    public int getTransmissionBaseId() {
        return this.transmissionBaseId;
    }

    public void setTransmissionBaseId(int transmissionBaseId) {
        this.transmissionBaseId = transmissionBaseId;
    }

    public int getFrontSuspensionBaseId() {
        return this.frontSuspensionBaseId;
    }

    public void setFrontSuspensionBaseId(int frontSuspensionBaseId) {
        this.frontSuspensionBaseId = frontSuspensionBaseId;
    }

    public int getFrontSpringBaseId() {
        return this.frontSpringBaseId;
    }

    public void setFrontSpringBaseId(int frontSpringBaseId) {
        this.frontSpringBaseId = frontSpringBaseId;
    }

    public int getFrontBrakeBaseId() {
        return this.frontBrakeBaseId;
    }

    public void setFrontBrakeBaseId(int frontBrakeBaseId) {
        this.frontBrakeBaseId = frontBrakeBaseId;
    }

    public SupportAlign getFrontBrakeBaseSupportAlign() {
        return this.frontBrakeBaseSupportAlign;
    }

    public void setFrontBrakeBaseSupportAlign(SupportAlign frontBrakeBaseSupportAlign) {
        this.frontBrakeBaseSupportAlign = frontBrakeBaseSupportAlign;
    }

    public int getRearSuspensionBaseId() {
        return this.rearSuspensionBaseId;
    }

    public void setRearSuspensionBaseId(int rearSuspensionBaseId) {
        this.rearSuspensionBaseId = rearSuspensionBaseId;
    }

    public int getRearSpringBaseId() {
        return this.rearSpringBaseId;
    }

    public void setRearSpringBaseId(int rearSpringBaseId) {
        this.rearSpringBaseId = rearSpringBaseId;
    }

    public int getRearBrakeBaseId() {
        return this.rearBrakeBaseId;
    }

    public void setRearBrakeBaseId(int rearBrakeBaseId) {
        this.rearBrakeBaseId = rearBrakeBaseId;
    }

    public SupportAlign getRearBrakeBaseSupportAlign() {
        return this.rearBrakeBaseSupportAlign;
    }

    public void setRearBrakeBaseSupportAlign(SupportAlign rearBrakeBaseSupportAlign) {
        this.rearBrakeBaseSupportAlign = rearBrakeBaseSupportAlign;
    }

    public void setRearBumperBaseId(int rearBumperBaseId) {
        this.rearBumperBaseId = rearBumperBaseId;
    }

    public int getRearBumperBaseId() {
        return this.rearBumperBaseId;
    }

    public void setCenterBumperBaseId(int centerBumperBaseId) {
        this.centerBumperBaseId = centerBumperBaseId;
    }

    public int getCenterBumperBaseId() {
        return this.centerBumperBaseId;
    }

    public void setFrontBumperBaseId(int frontBumperBaseId) {
        this.frontBumperBaseId = frontBumperBaseId;
    }

    public int getFrontBumperBaseId() {
        return this.frontBumperBaseId;
    }

    public int getMaxDiskSize() {
        return this.maxDiskSize;
    }

    public void setMaxDiskSize(int maxDiskSize) {
        this.maxDiskSize = maxDiskSize;
    }

    public int getDiskBaseId() {
        return this.diskBaseId;
    }

    public void setDiskBaseId(int diskBaseId) {
        this.diskBaseId = diskBaseId;
    }

    public int getTiresBaseId() {
        return this.tiresBaseId;
    }

    public void setTiresBaseId(int tiresBaseId) {
        this.tiresBaseId = tiresBaseId;
    }

    public String getImage() {
        return this.image;
    }

    public void setImage(String image) {
        this.image = image.intern();
    }

    public CarVisual getVisual() {
        if (this.visual == null) {
            updateConfigs();
        }
        return this.visual;
    }

    public void setVisual(CarVisual visual) {
        this.visual = visual;
    }

    public Paint getPaint() {
        return this.paint;
    }

    public void setPaint(Paint paint) {
        this.paint = paint;
    }

    public Money getPrice() {
        return this.price;
    }

    public Money getSellPrice() {
        Money.MoneyBuilder builder = Money.newBuilder();
        builder.setMoney(getPrice().getMoney() / 2);
        builder.setGold(getPrice().getGold() / 3);
        return builder.build();
    }

    public void setPrice(Money price) {
        this.price = price;
    }

    public int getLevel() {
        return this.level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public String getCarClass() {
        return this.carClass;
    }

    public void setCarClass(String carClass) {
        this.carClass = carClass.intern();
    }

    public int getShopIndex() {
        return this.shopIndex;
    }

    public void setShopIndex(int shopIndex) {
        this.shopIndex = shopIndex;
    }

    public float getCx() {
        return this.cx;
    }

    public void setCx(float cx) {
        this.cx = cx;
    }

    public float getSquare() {
        return this.square;
    }

    public void setSquare(float square) {
        this.square = square;
    }

    public float getEngineVolume() {
        return this.config.ENGINE_VOLUME;
    }

    public int getBaseColorId() {
        return this.baseColorId;
    }

    public void setBaseColorId(int baseColorId) {
        this.baseColorId = baseColorId;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(Base.BaseCarProto proto) {
        reset();
        this.baseId = proto.getBaseId();
        this.chassisWidth = proto.getChassisWidth();
        this.arcRadius = proto.getArcRadius();
        this.carMass = proto.getCarMass();
        this.carMassDelta = proto.getCarMassDelta();
        this.massClirence = proto.getMassClirence();
        this.massBalance = proto.getMassBalance();
        this.clirence = proto.getClirence();
        this.brakeTraction = proto.getBrakeTraction();
        this.gripBonus = proto.getGripBonus();
        this.engineBaseId = proto.getEngineBaseId();
        this.driveTraction = proto.getDriveTraction();
        this.transmissionBaseId = proto.getTransmissionBaseId();
        this.maxDiskSize = proto.getMaxDiskSize();
        this.diskBaseId = proto.getDiskBaseId();
        this.tiresBaseId = proto.getTiresBaseId();
        this.frontSuspensionBaseId = proto.getFrontSuspensionBaseId();
        this.frontSpringBaseId = proto.getFrontSpringBaseId();
        this.frontBrakeBaseId = proto.getFrontBrakeBaseId();
        this.frontBrakeBaseSupportAlign = SupportAlign.valueOf(proto.getFrontSupportAlign().toString());
        this.rearSuspensionBaseId = proto.getRearSuspensionBaseId();
        this.rearSpringBaseId = proto.getRearSpringBaseId();
        this.rearBrakeBaseId = proto.getRearBrakeBaseId();
        this.rearBrakeBaseSupportAlign = SupportAlign.valueOf(proto.getRearSupportAlign().toString());
        this.image = proto.getImage().intern();
        this.rearBumperBaseId = proto.getRearBumperBaseId();
        this.centerBumperBaseId = proto.getCenterBumperBaseId();
        this.frontBumperBaseId = proto.getFrontBumperBaseId();
        this.price.fromProto(proto.getPrice());
        this.level = proto.getLevel();
        this.carClass = proto.getCarClass().intern();
        this.shopIndex = proto.getShopIndex();
        this.baseColorId = proto.getBaseColor();
        this.paint.setCarColorId(proto.getBaseColor());
        this.paint.setFrontBumperColorId(proto.getBaseColor());
        this.paint.setRearBumperColorId(proto.getBaseColor());
        this.paint.setCenterBumperColorId(proto.getBaseColor());
        this.cx = proto.getCx();
        this.square = proto.getSquare();
        updateConfigs();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public Base.BaseCarProto toProto() {
        Base.BaseCarProto.Builder builder = Base.BaseCarProto.newBuilder();
        builder.setBaseId(this.baseId);
        builder.setChassisWidth(this.chassisWidth);
        builder.setArcRadius(this.arcRadius);
        builder.setCarMass(this.carMass);
        builder.setCarMassDelta(this.carMassDelta);
        builder.setMassClirence(this.massClirence);
        builder.setMassBalance(this.massBalance);
        builder.setClirence(this.clirence);
        builder.setBrakeTraction(this.brakeTraction);
        builder.setGripBonus(this.gripBonus);
        builder.setEngineBaseId(this.engineBaseId);
        builder.setDriveTraction(this.driveTraction);
        builder.setTransmissionBaseId(this.transmissionBaseId);
        builder.setMaxDiskSize(this.maxDiskSize);
        builder.setDiskBaseId(this.diskBaseId);
        builder.setTiresBaseId(this.tiresBaseId);
        builder.setFrontSuspensionBaseId(this.frontSuspensionBaseId);
        builder.setFrontSpringBaseId(this.frontSpringBaseId);
        builder.setFrontBrakeBaseId(this.frontBrakeBaseId);
        builder.setFrontSupportAlign(Base.SupportAlign.valueOf(this.frontBrakeBaseSupportAlign.toString()));
        builder.setRearSuspensionBaseId(this.rearSuspensionBaseId);
        builder.setRearSpringBaseId(this.rearSpringBaseId);
        builder.setRearBrakeBaseId(this.rearBrakeBaseId);
        builder.setRearSupportAlign(Base.SupportAlign.valueOf(this.rearBrakeBaseSupportAlign.toString()));
        builder.setImage(this.image);
        builder.setRearBumperBaseId(this.rearBumperBaseId);
        builder.setCenterBumperBaseId(this.centerBumperBaseId);
        builder.setFrontBumperBaseId(this.frontBumperBaseId);
        builder.setPrice(this.price.toProto());
        builder.setLevel(this.level);
        builder.setCarClass(this.carClass);
        builder.setShopIndex(this.shopIndex);
        builder.setBaseColor(this.paint.getCarColorId());
        builder.setCx(this.cx);
        builder.setSquare(this.square);
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.paint = new Paint();
    }
}
