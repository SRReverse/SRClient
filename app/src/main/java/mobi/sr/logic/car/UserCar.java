package mobi.sr.logic.car;

import com.google.protobuf.InvalidProtocolBufferException;
import java.util.Collection;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import mobi.square.common.exception.GameException;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.enums.DriveType;
import mobi.sr.common.errors.Error;
import mobi.sr.logic.car.base.BaseCar;
import mobi.sr.logic.car.base.BaseColor;
import mobi.sr.logic.car.paint.Paint;
import mobi.sr.logic.car.upgrades.CarUpgrade;
import mobi.sr.logic.car.upgrades.UpgradeSlot;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.car.upgrades.slots.AirFilterSlot;
import mobi.sr.logic.car.upgrades.slots.CamshaftSlot;
import mobi.sr.logic.car.upgrades.slots.CenterBumperSlot;
import mobi.sr.logic.car.upgrades.slots.DifferentialSlot;
import mobi.sr.logic.car.upgrades.slots.DiskSlot;
import mobi.sr.logic.car.upgrades.slots.EcuSlot;
import mobi.sr.logic.car.upgrades.slots.EngineSlot;
import mobi.sr.logic.car.upgrades.slots.ExhaustMainfoldSlot;
import mobi.sr.logic.car.upgrades.slots.ExhaustMufflerSlot;
import mobi.sr.logic.car.upgrades.slots.ExhaustOutletSlot;
import mobi.sr.logic.car.upgrades.slots.FrameSlot;
import mobi.sr.logic.car.upgrades.slots.FrontBrakePadSlot;
import mobi.sr.logic.car.upgrades.slots.FrontBrakeSlot;
import mobi.sr.logic.car.upgrades.slots.FrontBumperSlot;
import mobi.sr.logic.car.upgrades.slots.FrontDiskSlot;
import mobi.sr.logic.car.upgrades.slots.FrontSpringSlot;
import mobi.sr.logic.car.upgrades.slots.FrontSuspensionSlot;
import mobi.sr.logic.car.upgrades.slots.FrontTiresSlot;
import mobi.sr.logic.car.upgrades.slots.FrontWheelSlot;
import mobi.sr.logic.car.upgrades.slots.HeadlightSlot;
import mobi.sr.logic.car.upgrades.slots.HoodSlot;
import mobi.sr.logic.car.upgrades.slots.IntakeMainfoldSlot;
import mobi.sr.logic.car.upgrades.slots.IntercoolerSlot;
import mobi.sr.logic.car.upgrades.slots.NeonDiskSlot;
import mobi.sr.logic.car.upgrades.slots.NeonSlot;
import mobi.sr.logic.car.upgrades.slots.PipeSlot;
import mobi.sr.logic.car.upgrades.slots.PneumoSlot;
import mobi.sr.logic.car.upgrades.slots.RearBrakePadSlot;
import mobi.sr.logic.car.upgrades.slots.RearBrakeSlot;
import mobi.sr.logic.car.upgrades.slots.RearBumperSlot;
import mobi.sr.logic.car.upgrades.slots.RearSpringSlot;
import mobi.sr.logic.car.upgrades.slots.RearSuspensionSlot;
import mobi.sr.logic.car.upgrades.slots.RoofSlot;
import mobi.sr.logic.car.upgrades.slots.SpoilerSlot;
import mobi.sr.logic.car.upgrades.slots.TimingGearSlot;
import mobi.sr.logic.car.upgrades.slots.TiresSlot;
import mobi.sr.logic.car.upgrades.slots.TransmissionSlot;
import mobi.sr.logic.car.upgrades.slots.TrunkSlot;
import mobi.sr.logic.car.upgrades.slots.Turbo1Slot;
import mobi.sr.logic.car.upgrades.slots.Turbo2Slot;
import mobi.sr.logic.car.upgrades.slots.WestgateSlot;
import mobi.sr.logic.car.upgrades.slots.WheelSlot;
import mobi.sr.logic.config.Config;
import mobi.sr.logic.database.TiresDatabase;
import mobi.sr.logic.money.Money;
import mobi.sr.logic.police.CarNumber;

/* JADX INFO: loaded from: classes3.dex */
public class UserCar extends ACar implements ProtoConvertor<mobi.sr.common.proto.compiled.UserCar.UserCarProto> {
    private AirFilterSlot airFilterSlot;
    private CamshaftSlot camshaftSlot;
    private CenterBumperSlot centerBumperSlot;
    private CarConfig config;
    private DifferentialSlot differentialSlot;
    private float dirtiness;
    private DiskSlot diskSlot;
    private EcuSlot ecuSlot;
    private EngineSlot engineSlot;
    private ExhaustMainfoldSlot exhaustMainfoldSlot;
    private ExhaustMufflerSlot exhaustMufflerSlot;
    private ExhaustOutletSlot exhaustOutletSlot;
    private FrameSlot frameSlot;
    private FrontBrakePadSlot frontBrakePadSlot;
    private FrontBrakeSlot frontBrakeSlot;
    private FrontBumperSlot frontBumperSlot;
    private FrontDiskSlot frontDiskSlot;
    private FrontSpringSlot frontSpringSlot;
    private FrontSuspensionSlot frontSuspensionSlot;
    private FrontTiresSlot frontTiresSlot;
    private FrontWheelSlot frontWheelSlot;
    private float frontWheelX;
    private float frontWheelY;
    private HeadlightSlot headlightSlot;
    private HoodSlot hoodSlot;
    private IntakeMainfoldSlot intakeMainfoldSlot;
    private IntercoolerSlot intercoolerSlot;
    private NeonDiskSlot neonDiskSlot;
    private NeonSlot neonSlot;
    private CarNumber number;
    private Paint paint;
    private PipeSlot pipeSlot;
    private PneumoSlot pneumoSlot;
    private RearBrakePadSlot rearBrakePadSlot;
    private RearBrakeSlot rearBrakeSlot;
    private RearBumperSlot rearBumperSlot;
    private RearSpringSlot rearSpringSlot;
    private RearSuspensionSlot rearSuspensionSlot;
    private float rearWheelX;
    private float rearWheelY;
    private RoofSlot roofSlot;
    private CarSettings setting;
    private SpoilerSlot spoilerSlot;
    private float time402;
    private TimingGearSlot timingGearSlot;
    private TiresSlot tiresSlot;
    private TransmissionSlot transmissionSlot;
    private TrunkSlot trunkSlot;
    private Turbo1Slot turbo1Slot;
    private Turbo2Slot turbo2Slot;
    private CarVisual visual;
    private WestgateSlot westgateSlot;
    private WheelSlot wheelSlot;

    public static UserCar valueOf(byte[] bytes) {
        if (bytes == null) {
            return null;
        }
        UserCar result = new UserCar(-1L, -1);
        try {
            result.fromProto(mobi.sr.common.proto.compiled.UserCar.UserCarProto.parseFrom(bytes));
            if (result.getId() == -1) {
                return null;
            }
            return result;
        } catch (InvalidProtocolBufferException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static UserCar newInstance(mobi.sr.common.proto.compiled.UserCar.UserCarProto proto) {
        UserCar instance = new UserCar(-1L, -1);
        instance.fromProto(proto);
        instance.updateConfig();
        return instance;
    }

    public UserCar(long id, int baseId) {
        super(id, baseId);
        this.config = null;
        this.visual = null;
        this.paint = null;
        this.number = null;
        this.setting = null;
        this.dirtiness = 0.0f;
        this.frontWheelX = 0.0f;
        this.frontWheelY = 0.0f;
        this.rearWheelX = 0.0f;
        this.rearWheelY = 0.0f;
        this.time402 = 0.0f;
        this.hoodSlot = null;
        this.trunkSlot = null;
        this.roofSlot = null;
        this.wheelSlot = null;
        this.frontWheelSlot = null;
        this.frameSlot = null;
        this.frontBumperSlot = null;
        this.rearBumperSlot = null;
        this.centerBumperSlot = null;
        this.spoilerSlot = null;
        this.headlightSlot = null;
        this.neonSlot = null;
        this.neonDiskSlot = null;
        this.pneumoSlot = null;
        this.diskSlot = null;
        this.tiresSlot = null;
        this.frontDiskSlot = null;
        this.frontTiresSlot = null;
        this.frontSuspensionSlot = null;
        this.frontSpringSlot = null;
        this.frontBrakeSlot = null;
        this.frontBrakePadSlot = null;
        this.rearSuspensionSlot = null;
        this.rearSpringSlot = null;
        this.rearBrakeSlot = null;
        this.rearBrakePadSlot = null;
        this.turbo1Slot = null;
        this.turbo2Slot = null;
        this.transmissionSlot = null;
        this.differentialSlot = null;
        this.engineSlot = null;
        this.airFilterSlot = null;
        this.intercoolerSlot = null;
        this.pipeSlot = null;
        this.intakeMainfoldSlot = null;
        this.exhaustMainfoldSlot = null;
        this.exhaustOutletSlot = null;
        this.exhaustMufflerSlot = null;
        this.westgateSlot = null;
        this.timingGearSlot = null;
        this.camshaftSlot = null;
        this.ecuSlot = null;
        this.paint = new Paint();
        this.number = new CarNumber(id);
        this.setting = new CarSettings();
        this.hoodSlot = new HoodSlot(id);
        this.trunkSlot = new TrunkSlot(id);
        this.roofSlot = new RoofSlot(id);
        this.wheelSlot = new WheelSlot(id);
        this.frontWheelSlot = new FrontWheelSlot(id);
        this.frameSlot = new FrameSlot(id);
        this.frontBumperSlot = new FrontBumperSlot(id);
        this.rearBumperSlot = new RearBumperSlot(id);
        this.centerBumperSlot = new CenterBumperSlot(id);
        this.spoilerSlot = new SpoilerSlot(id);
        this.headlightSlot = new HeadlightSlot(id);
        this.neonSlot = new NeonSlot(id);
        this.neonDiskSlot = new NeonDiskSlot(id);
        this.pneumoSlot = new PneumoSlot(id);
        this.diskSlot = new DiskSlot(id);
        this.tiresSlot = new TiresSlot(id);
        this.frontDiskSlot = new FrontDiskSlot(id);
        this.frontTiresSlot = new FrontTiresSlot(id);
        this.frontSuspensionSlot = new FrontSuspensionSlot(id);
        this.frontSpringSlot = new FrontSpringSlot(id);
        this.frontBrakeSlot = new FrontBrakeSlot(id);
        this.frontBrakePadSlot = new FrontBrakePadSlot(id);
        this.rearSuspensionSlot = new RearSuspensionSlot(id);
        this.rearSpringSlot = new RearSpringSlot(id);
        this.rearBrakeSlot = new RearBrakeSlot(id);
        this.rearBrakePadSlot = new RearBrakePadSlot(id);
        this.turbo1Slot = new Turbo1Slot(id);
        this.turbo2Slot = new Turbo2Slot(id);
        this.transmissionSlot = new TransmissionSlot(id);
        this.differentialSlot = new DifferentialSlot(id);
        this.engineSlot = new EngineSlot(id);
        this.airFilterSlot = new AirFilterSlot(id);
        this.intercoolerSlot = new IntercoolerSlot(id);
        this.pipeSlot = new PipeSlot(id);
        this.intakeMainfoldSlot = new IntakeMainfoldSlot(id);
        this.exhaustMainfoldSlot = new ExhaustMainfoldSlot(id);
        this.exhaustOutletSlot = new ExhaustOutletSlot(id);
        this.exhaustMufflerSlot = new ExhaustMufflerSlot(id);
        this.westgateSlot = new WestgateSlot(id);
        this.timingGearSlot = new TimingGearSlot(id);
        this.camshaftSlot = new CamshaftSlot(id);
        this.ecuSlot = new EcuSlot(id);
    }

    public CarConfig getConfig() {
        if (this.config == null) {
            updateConfig();
        }
        return this.config;
    }

    public CarVisual getVisual() {
        if (this.visual == null) {
            this.visual = getBaseCar().getVisual();
        }
        return this.visual;
    }

    public synchronized void updateConfig(boolean applyActiveSetting) {
        getBaseCar().updateConfigs();
        this.config = getBaseCar().getConfig();
        this.visual = getBaseCar().getVisual();
        this.config.TURBO_INSTALLED_1 = false;
        this.config.TURBO_INSTALLED_2 = false;
        this.config.ADDITION_RPM = 0.0f;
        if (applyActiveSetting) {
            this.setting.applyActiveSetting(this);
        }
        this.setting.applyTransmissionSettings(this);
        this.setting.applyMufflerSettings(this);
        this.setting.applyShiftLampSettings(this);
        updateSlots();
        updateEngine();
        updateLamps();
        updateUpgradeSets();
        this.config.TIRES_INSTALLED = isTiresInstalled();
        this.config.FRONT_TIRES_INSTALLED = isFrontTiresInstalled();
    }

    public void updateConfig() {
        updateConfig(true);
    }

    public Paint getPaint() {
        return this.paint;
    }

    public void applyPaint(Paint paint) throws GameException {
        if (paint != null) {
            paint.removeWrapper();
            this.paint = Paint.getCopy(paint);
            this.paint.removeWrapper();
            return;
        }
        throw new GameException(Error.WRONG_PAINT);
    }

    public void clearPaint() throws GameException {
        BaseCar baseCar = getBaseCar();
        if (baseCar != null) {
            this.paint = Paint.getCopy(baseCar.getPaint());
        }
    }

    public CarSettings getSetting() {
        return this.setting;
    }

    private void updateSlots() {
        getTiresSlot().update(this.config, this.visual);
        getFrontTiresSlot().update(this.config, this.visual);
        getDiskSlot().update(this.config, this.visual);
        getFrontDiskSlot().update(this.config, this.visual);
        getHoodSlot().update(this.config, this.visual);
        getTrunkSlot().update(this.config, this.visual);
        getRoofSlot().update(this.config, this.visual);
        getWheelSlot().update(this.config, this.visual);
        getFrontWheelSlot().update(this.config, this.visual);
        getFrameSlot().update(this.config, this.visual);
        getFrontBumperSlot().update(this.config, this.visual);
        getRearBumperSlot().update(this.config, this.visual);
        getCenterBumperSlot().update(this.config, this.visual);
        getSpoilerSlot().update(this.config, this.visual);
        getHeadlightSlot().update(this.config, this.visual);
        getNeonSlot().update(this.config, this.visual);
        getNeonDiskSlot().update(this.config, this.visual);
        getFrontSuspensionSlot().update(this.config, this.visual);
        getFrontSpringSlot().update(this.config, this.visual);
        getFrontBrakeSlot().update(this.config, this.visual);
        getFrontBrakePadSlot().update(this.config, this.visual);
        getRearSuspensionSlot().update(this.config, this.visual);
        getRearSpringSlot().update(this.config, this.visual);
        getRearBrakeSlot().update(this.config, this.visual);
        getRearBrakePadSlot().update(this.config, this.visual);
        getPneumoSlot().update(this.config, this.visual);
        getTurbo1Slot().update(this.config, this.visual);
        getTurbo2Slot().update(this.config, this.visual);
        getTransmissionSlot().update(this.config, this.visual);
        getDifferentialSlot().update(this.config, this.visual);
        getEngineSlot().update(this.config, this.visual);
        getCamshaftSlot().update(this.config, this.visual);
        getTimingGearSlot().update(this.config, this.visual);
        getEcuSlot().update(this.config, this.visual);
        getAirFilterSlot().update(this.config, this.visual);
        getIntercoolerSlot().update(this.config, this.visual);
        getPipeSlot().update(this.config, this.visual);
        getIntakeMainfoldSlot().update(this.config, this.visual);
        getExhaustMainfoldSlot().update(this.config, this.visual);
        getExhaustOutletSlot().update(this.config, this.visual);
        getExhaustMufflerSlot().update(this.config, this.visual);
        getWestgateSlot().update(this.config, this.visual);
        float deltaPercent = this.config.CAR_MASS_DELTA_EASER * 0.01f;
        float massDelta = this.config.CAR_MASS_DELTA * deltaPercent;
        this.config.CAR_MASS -= massDelta;
        float weightDeltaPrcent = this.config.CAR_MASS_EASER * 0.01f;
        float weightDelta = this.config.CAR_MASS * weightDeltaPrcent;
        this.config.CAR_MASS += weightDelta;
        if (this.config.CAR_MASS < 400.0f) {
            this.config.CAR_MASS = 400.0f;
        }
    }

    private void checkUpgrades() {
        getHoodSlot().checkWrongUpgrades(this);
        getTrunkSlot().checkWrongUpgrades(this);
        getRoofSlot().checkWrongUpgrades(this);
        getWheelSlot().checkWrongUpgrades(this);
        getFrontWheelSlot().checkWrongUpgrades(this);
        getFrameSlot().checkWrongUpgrades(this);
        getFrontBumperSlot().checkWrongUpgrades(this);
        getRearBumperSlot().checkWrongUpgrades(this);
        getCenterBumperSlot().checkWrongUpgrades(this);
        getSpoilerSlot().checkWrongUpgrades(this);
        getHeadlightSlot().checkWrongUpgrades(this);
        getNeonSlot().checkWrongUpgrades(this);
        getNeonDiskSlot().checkWrongUpgrades(this);
        getDiskSlot().checkWrongUpgrades(this);
        getTiresSlot().checkWrongUpgrades(this);
        getFrontDiskSlot().checkWrongUpgrades(this);
        getFrontTiresSlot().checkWrongUpgrades(this);
        getFrontSuspensionSlot().checkWrongUpgrades(this);
        getFrontSpringSlot().checkWrongUpgrades(this);
        getFrontBrakeSlot().checkWrongUpgrades(this);
        getFrontBrakePadSlot().checkWrongUpgrades(this);
        getRearSuspensionSlot().checkWrongUpgrades(this);
        getRearSpringSlot().checkWrongUpgrades(this);
        getRearBrakeSlot().checkWrongUpgrades(this);
        getRearBrakePadSlot().checkWrongUpgrades(this);
        getPneumoSlot().checkWrongUpgrades(this);
        getTurbo1Slot().checkWrongUpgrades(this);
        getTurbo2Slot().checkWrongUpgrades(this);
        getTransmissionSlot().checkWrongUpgrades(this);
        getDifferentialSlot().checkWrongUpgrades(this);
        getEngineSlot().checkWrongUpgrades(this);
        getAirFilterSlot().checkWrongUpgrades(this);
        getIntercoolerSlot().checkWrongUpgrades(this);
        getPipeSlot().checkWrongUpgrades(this);
        getIntakeMainfoldSlot().checkWrongUpgrades(this);
        getExhaustMainfoldSlot().checkWrongUpgrades(this);
        getExhaustOutletSlot().checkWrongUpgrades(this);
        getExhaustMufflerSlot().checkWrongUpgrades(this);
        getWestgateSlot().checkWrongUpgrades(this);
        getTimingGearSlot().checkWrongUpgrades(this);
        getCamshaftSlot().checkWrongUpgrades(this);
        getEcuSlot().checkWrongUpgrades(this);
    }

    private void checkPaint() {
        int baseColorId = getBaseCar().getBaseColorId();
        BaseColor c = getPaint().getCarColor();
        if (c == null || c.getShopIndex() != 1) {
            getPaint().setCarColorId(baseColorId);
        }
        BaseColor c2 = getPaint().getFrontBumperColor();
        if (c2 == null || c2.getShopIndex() != 1) {
            getPaint().setFrontBumperColorId(baseColorId);
        }
        BaseColor c3 = getPaint().getCenterBumperColor();
        if (c3 == null || c3.getShopIndex() != 1) {
            getPaint().setCenterBumperColorId(baseColorId);
        }
        BaseColor c4 = getPaint().getRearBumperColor();
        if (c4 == null || c4.getShopIndex() != 1) {
            getPaint().setRearBumperColorId(baseColorId);
        }
        BaseColor c5 = getPaint().getDiskColor();
        if (c5 == null || c5.getShopIndex() != 2) {
            getPaint().setDiskColorId(-1);
            getPaint().setDiskPainted(false);
        }
        BaseColor c6 = getPaint().getRimColor();
        if (c6 == null || c6.getShopIndex() != 2) {
            getPaint().setRimColorId(-1);
            getPaint().setRimPainted(false);
        }
        BaseColor c7 = getPaint().getDiskColorFront();
        if (c7 == null || c7.getShopIndex() != 2) {
            getPaint().setDiskColorIdFront(-1);
            getPaint().setDiskPaintedFront(false);
        }
        BaseColor c8 = getPaint().getRimColorFront();
        if (c8 == null || c8.getShopIndex() != 2) {
            getPaint().setRimColorIdFront(-1);
            getPaint().setRimPaintedFront(false);
        }
        if (getPaint().getTintingColor().getShopIndex() != 3) {
            getPaint().setTintingColorId(-2);
        }
    }

    private void updateEngine() {
        Collection<ACar.EngineUpgrade> list = getEngineUpgrades().values();
        for (ACar.EngineUpgrade engineUpgrade : list) {
            this.config.TORQUE_BONUS += engineUpgrade.getHP();
        }
        this.config.HP = this.config.getMaxHp();
    }

    private void updateLamps() {
    }

    private void updateUpgradeSets() {
        int turboSetBonus = getTurboSetBonus();
        if (turboSetBonus != 0) {
            this.config.TURBO_1_START_RPM -= turboSetBonus;
            this.config.TURBO_2_START_RPM -= turboSetBonus;
        }
        int exhaustSetBonus = getExhaustSetBonus();
        if (exhaustSetBonus != 0) {
            this.config.TORQUE_BONUS += exhaustSetBonus;
        }
    }

    private boolean isTiresInstalled() {
        float tiresRadius;
        if (getTiresSlot().isEmpty()) {
            tiresRadius = TiresDatabase.get(getBaseCar().getTiresBaseId()).getRadius();
        } else {
            tiresRadius = getTiresSlot().getBaseUpgrade().getRadius();
        }
        return getConfig().DISK_SIZE == tiresRadius;
    }

    private boolean isFrontTiresInstalled() {
        float tiresRadius;
        if (getFrontTiresSlot().isEmpty()) {
            tiresRadius = TiresDatabase.get(getBaseCar().getTiresBaseId()).getRadius();
        } else {
            tiresRadius = getFrontTiresSlot().getBaseUpgrade().getRadius();
        }
        return getConfig().FRONT_DISK_SIZE == tiresRadius;
    }

    @Override // mobi.sr.logic.car.ACar
    public void upgradeAccumulator(float bonus) {
        super.upgradeAccumulator(bonus);
        updateConfig();
    }

    @Override // mobi.sr.logic.car.ACar
    public void upgradeBrake(float bonus) {
        super.upgradeBrake(bonus);
        updateConfig();
    }

    @Override // mobi.sr.logic.car.ACar
    public void upgradeEngine(float bonus) {
        super.upgradeEngine(bonus);
        updateConfig();
    }

    @Override // mobi.sr.logic.car.ACar
    public void upgradeOli(float bonus) {
        super.upgradeOli(bonus);
        updateConfig();
    }

    public HoodSlot getHoodSlot() {
        return this.hoodSlot;
    }

    public TrunkSlot getTrunkSlot() {
        return this.trunkSlot;
    }

    public RoofSlot getRoofSlot() {
        return this.roofSlot;
    }

    public WheelSlot getWheelSlot() {
        return this.wheelSlot;
    }

    public FrontWheelSlot getFrontWheelSlot() {
        return this.frontWheelSlot;
    }

    public FrameSlot getFrameSlot() {
        return this.frameSlot;
    }

    public FrontBumperSlot getFrontBumperSlot() {
        return this.frontBumperSlot;
    }

    public RearBumperSlot getRearBumperSlot() {
        return this.rearBumperSlot;
    }

    public CenterBumperSlot getCenterBumperSlot() {
        return this.centerBumperSlot;
    }

    public SpoilerSlot getSpoilerSlot() {
        return this.spoilerSlot;
    }

    public HeadlightSlot getHeadlightSlot() {
        return this.headlightSlot;
    }

    public NeonSlot getNeonSlot() {
        return this.neonSlot;
    }

    public NeonDiskSlot getNeonDiskSlot() {
        return this.neonDiskSlot;
    }

    public DiskSlot getDiskSlot() {
        return this.diskSlot;
    }

    public TiresSlot getTiresSlot() {
        return this.tiresSlot;
    }

    public FrontDiskSlot getFrontDiskSlot() {
        return this.frontDiskSlot;
    }

    public FrontTiresSlot getFrontTiresSlot() {
        return this.frontTiresSlot;
    }

    public FrontSpringSlot getFrontSpringSlot() {
        return this.frontSpringSlot;
    }

    public FrontSuspensionSlot getFrontSuspensionSlot() {
        return this.frontSuspensionSlot;
    }

    public FrontBrakeSlot getFrontBrakeSlot() {
        return this.frontBrakeSlot;
    }

    public FrontBrakePadSlot getFrontBrakePadSlot() {
        return this.frontBrakePadSlot;
    }

    public RearSpringSlot getRearSpringSlot() {
        return this.rearSpringSlot;
    }

    public RearSuspensionSlot getRearSuspensionSlot() {
        return this.rearSuspensionSlot;
    }

    public RearBrakeSlot getRearBrakeSlot() {
        return this.rearBrakeSlot;
    }

    public RearBrakePadSlot getRearBrakePadSlot() {
        return this.rearBrakePadSlot;
    }

    public PneumoSlot getPneumoSlot() {
        return this.pneumoSlot;
    }

    public Turbo1Slot getTurbo1Slot() {
        return this.turbo1Slot;
    }

    public Turbo2Slot getTurbo2Slot() {
        return this.turbo2Slot;
    }

    public TransmissionSlot getTransmissionSlot() {
        return this.transmissionSlot;
    }

    public DifferentialSlot getDifferentialSlot() {
        return this.differentialSlot;
    }

    public EngineSlot getEngineSlot() {
        return this.engineSlot;
    }

    public AirFilterSlot getAirFilterSlot() {
        return this.airFilterSlot;
    }

    public IntercoolerSlot getIntercoolerSlot() {
        return this.intercoolerSlot;
    }

    public PipeSlot getPipeSlot() {
        return this.pipeSlot;
    }

    public IntakeMainfoldSlot getIntakeMainfoldSlot() {
        return this.intakeMainfoldSlot;
    }

    public ExhaustMainfoldSlot getExhaustMainfoldSlot() {
        return this.exhaustMainfoldSlot;
    }

    public ExhaustOutletSlot getExhaustOutletSlot() {
        return this.exhaustOutletSlot;
    }

    public ExhaustMufflerSlot getExhaustMufflerSlot() {
        return this.exhaustMufflerSlot;
    }

    public WestgateSlot getWestgateSlot() {
        return this.westgateSlot;
    }

    public TimingGearSlot getTimingGearSlot() {
        return this.timingGearSlot;
    }

    public CamshaftSlot getCamshaftSlot() {
        return this.camshaftSlot;
    }

    public EcuSlot getEcuSlot() {
        return this.ecuSlot;
    }

    public boolean isCanConfigFrontSpring() {
        if (this.frontSpringSlot.isEmpty()) {
            return false;
        }
        return this.frontSpringSlot.getUpgrade().isCanCofig();
    }

    public boolean isCanConfigFrontSuspension() {
        if (this.frontSuspensionSlot.isEmpty()) {
            return false;
        }
        return this.frontSuspensionSlot.getUpgrade().isCanCofig();
    }

    public boolean isCanConfigRearSpring() {
        if (this.rearSpringSlot.isEmpty()) {
            return false;
        }
        return this.rearSpringSlot.getUpgrade().isCanCofig();
    }

    public boolean isCanConfigRearSuspension() {
        if (this.rearSuspensionSlot.isEmpty()) {
            return false;
        }
        return this.rearSuspensionSlot.getUpgrade().isCanCofig();
    }

    public boolean isCanConfigClirence() {
        if (this.pneumoSlot.isEmpty()) {
            return false;
        }
        return this.pneumoSlot.getUpgrade().isCanCofig();
    }

    public boolean isCanConfigTransmission() {
        if (this.transmissionSlot.isEmpty()) {
            return false;
        }
        return this.transmissionSlot.getUpgrade().isCanCofig();
    }

    public boolean isCanConfig() {
        return isCanConfigClirence() || isCanConfigFrontSpring() || isCanConfigFrontSuspension() || isCanConfigRearSpring() || isCanConfigRearSuspension();
    }

    public UpgradeSlot<?> getUpgradeSlot(UpgradeSlotType slotType) {
        switch (slotType) {
            case HOOD_SLOT:
                return getHoodSlot();
            case TRUNK_SLOT:
                return getTrunkSlot();
            case ROOF_SLOT:
                return getRoofSlot();
            case WHEEL_SLOT:
                return getWheelSlot();
            case FRONT_WHEEL_SLOT:
                return getFrontWheelSlot();
            case FRAME_SLOT:
                return getFrameSlot();
            case FRONT_BUMPER_SLOT:
                return getFrontBumperSlot();
            case REAR_BUMPER_SLOT:
                return getRearBumperSlot();
            case CENTER_BUMPER_SLOT:
                return getCenterBumperSlot();
            case SPOILER_SLOT:
                return getSpoilerSlot();
            case HEADLIGHT_SLOT:
                return getHeadlightSlot();
            case NEON_SLOT:
                return getNeonSlot();
            case NEON_DISK_SLOT:
                return getNeonDiskSlot();
            case PNEUMO_SLOT:
                return getPneumoSlot();
            case DISK_SLOT:
                return getDiskSlot();
            case TIRES_SLOT:
                return getTiresSlot();
            case FRONT_DISK_SLOT:
                return getFrontDiskSlot();
            case FRONT_TIRES_SLOT:
                return getFrontTiresSlot();
            case FRONT_SUSPENSION_SLOT:
                return getFrontSuspensionSlot();
            case FRONT_SPRING_SLOT:
                return getFrontSpringSlot();
            case FRONT_BRAKE_SLOT:
                return getFrontBrakeSlot();
            case FRONT_BRAKE_PAD_SLOT:
                return getFrontBrakePadSlot();
            case REAR_SUSPENSION_SLOT:
                return getRearSuspensionSlot();
            case REAR_SPRING_SLOT:
                return getRearSpringSlot();
            case REAR_BRAKE_SLOT:
                return getRearBrakeSlot();
            case REAR_BRAKE_PAD_SLOT:
                return getRearBrakePadSlot();
            case TURBO_1_SLOT:
                return getTurbo1Slot();
            case TURBO_2_SLOT:
                return getTurbo2Slot();
            case TRANSMISSION_SLOT:
                return getTransmissionSlot();
            case DIFFERENTIAL_SLOT:
                return getDifferentialSlot();
            case ENGINE_SLOT:
                return getEngineSlot();
            case AIR_FILTER_SLOT:
                return getAirFilterSlot();
            case INTERCOOLER_SLOT:
                return getIntercoolerSlot();
            case PIPE_SLOT:
                return getPipeSlot();
            case INTAKE_MAINFOLD_SLOT:
                return getIntakeMainfoldSlot();
            case EXHAUST_MAINFOLD_SLOT:
                return getExhaustMainfoldSlot();
            case EXHAUST_OUTLET_SLOT:
                return getExhaustOutletSlot();
            case EXHAUST_MUFFLER_SLOT:
                return getExhaustMufflerSlot();
            case WESTGATE_SLOT:
                return getWestgateSlot();
            case TIMING_GEAR_SLOT:
                return getTimingGearSlot();
            case CAMSHAFT_SLOT:
                return getCamshaftSlot();
            case ECU_SLOT:
                return getEcuSlot();
            default:
                throw new IllegalStateException("Default upgrade slot case exception!");
        }
    }

    public List<UpgradeSlot<?>> getSlotsList() {
        List<UpgradeSlot<?>> result = new LinkedList<>();
        for (UpgradeSlotType type : UpgradeSlotType.values()) {
            if (type != UpgradeSlotType.NONE) {
                result.add(getUpgradeSlot(type));
            }
        }
        return result;
    }

    public CarUpgrade getInstalledUpgradeById(long upgradeId) {
        for (UpgradeSlotType slotType : UpgradeSlotType.values()) {
            if (slotType != UpgradeSlotType.NONE) {
                UpgradeSlot<?> slot = getUpgradeSlot(slotType);
                if (!slot.isEmpty() && slot.getUpgrade().getId() == upgradeId) {
                    return slot.getUpgrade();
                }
            }
        }
        return null;
    }

    public float getDirtiness() {
        return this.dirtiness;
    }

    public void setDirtiness(float dirtiness) {
        this.dirtiness = dirtiness;
    }

    public float getFrontWheelX() {
        return this.frontWheelX;
    }

    public void setFrontWheelX(float frontWheelX) {
        this.frontWheelX = frontWheelX;
    }

    public float getFrontWheelY() {
        return this.frontWheelY;
    }

    public void setFrontWheelY(float frontWheelY) {
        this.frontWheelY = frontWheelY;
    }

    public float getRearWheelX() {
        return this.rearWheelX;
    }

    public void setRearWheelX(float rearWheelX) {
        this.rearWheelX = rearWheelX;
    }

    public float getRearWheelY() {
        return this.rearWheelY;
    }

    public void setRearWheelY(float rearWheelY) {
        this.rearWheelY = rearWheelY;
    }

    public CarNumber getNumber() {
        return this.number;
    }

    public DriveType getDriveType() {
        if (getConfig().DRIVE_TRACTION == 100.0f) {
            return DriveType.REAR;
        }
        return getConfig().DRIVE_TRACTION == 0.0f ? DriveType.FRONT : DriveType.FULL;
    }

    public byte[] getSig() {
        updateConfig();
        return this.config.getSig();
    }

    public boolean checkSig(byte[] bytes) {
        updateConfig();
        return this.config.checkSig(bytes);
    }

    public Money getSellPrice() {
        Money sellPrice = getBaseCar().getSellPrice();
        sellPrice.deposit(getHoodSlot().getUpgradeSellPrice());
        sellPrice.deposit(getTrunkSlot().getUpgradeSellPrice());
        sellPrice.deposit(getRoofSlot().getUpgradeSellPrice());
        sellPrice.deposit(getWheelSlot().getUpgradeSellPrice());
        sellPrice.deposit(getFrontWheelSlot().getUpgradeSellPrice());
        sellPrice.deposit(getFrameSlot().getUpgradeSellPrice());
        sellPrice.deposit(getFrontBumperSlot().getUpgradeSellPrice());
        sellPrice.deposit(getRearBumperSlot().getUpgradeSellPrice());
        sellPrice.deposit(getCenterBumperSlot().getUpgradeSellPrice());
        sellPrice.deposit(getSpoilerSlot().getUpgradeSellPrice());
        sellPrice.deposit(getHeadlightSlot().getUpgradeSellPrice());
        sellPrice.deposit(getNeonSlot().getUpgradeSellPrice());
        sellPrice.deposit(getNeonDiskSlot().getUpgradeSellPrice());
        sellPrice.deposit(getDiskSlot().getUpgradeSellPrice());
        sellPrice.deposit(getTiresSlot().getUpgradeSellPrice());
        sellPrice.deposit(getFrontDiskSlot().getUpgradeSellPrice());
        sellPrice.deposit(getFrontTiresSlot().getUpgradeSellPrice());
        sellPrice.deposit(getFrontSuspensionSlot().getUpgradeSellPrice());
        sellPrice.deposit(getFrontSpringSlot().getUpgradeSellPrice());
        sellPrice.deposit(getFrontBrakeSlot().getUpgradeSellPrice());
        sellPrice.deposit(getFrontBrakePadSlot().getUpgradeSellPrice());
        sellPrice.deposit(getRearSuspensionSlot().getUpgradeSellPrice());
        sellPrice.deposit(getRearSpringSlot().getUpgradeSellPrice());
        sellPrice.deposit(getRearBrakeSlot().getUpgradeSellPrice());
        sellPrice.deposit(getRearBrakePadSlot().getUpgradeSellPrice());
        sellPrice.deposit(getPneumoSlot().getUpgradeSellPrice());
        sellPrice.deposit(getTurbo1Slot().getUpgradeSellPrice());
        sellPrice.deposit(getTurbo2Slot().getUpgradeSellPrice());
        sellPrice.deposit(getTransmissionSlot().getUpgradeSellPrice());
        sellPrice.deposit(getDifferentialSlot().getUpgradeSellPrice());
        sellPrice.deposit(getEngineSlot().getUpgradeSellPrice());
        sellPrice.deposit(getAirFilterSlot().getUpgradeSellPrice());
        sellPrice.deposit(getIntercoolerSlot().getUpgradeSellPrice());
        sellPrice.deposit(getPipeSlot().getUpgradeSellPrice());
        sellPrice.deposit(getIntakeMainfoldSlot().getUpgradeSellPrice());
        sellPrice.deposit(getExhaustMainfoldSlot().getUpgradeSellPrice());
        sellPrice.deposit(getExhaustOutletSlot().getUpgradeSellPrice());
        sellPrice.deposit(getExhaustMufflerSlot().getUpgradeSellPrice());
        sellPrice.deposit(getWestgateSlot().getUpgradeSellPrice());
        sellPrice.deposit(getTimingGearSlot().getUpgradeSellPrice());
        sellPrice.deposit(getCamshaftSlot().getUpgradeSellPrice());
        sellPrice.deposit(getEcuSlot().getUpgradeSellPrice());
        Money upgradeCost = Money.newInstance();
        Map<ACar.EngineUpgradeType, ACar.EngineUpgrade> upgrades = getEngineUpgrades();
        Collection<ACar.EngineUpgrade> vals = upgrades.values();
        for (ACar.EngineUpgrade upgrade : vals) {
            if (upgrade.getLevel() > 0) {
                Money itemCost = Config.getEngineUpgradeSpend(upgrade.getType(), upgrade.getLevel());
                upgradeCost.deposit(itemCost);
            }
        }
        sellPrice.deposit(upgradeCost.multiple(0.2f));
        return sellPrice;
    }

    @Override // mobi.sr.logic.car.ACar, mobi.square.common.proto.ProtoConvertor
    public void fromProto(mobi.sr.common.proto.compiled.UserCar.UserCarProto proto) {
        super.fromProto(proto);
        this.paint.fromProto(proto.getPaint());
        this.number.fromProto(proto.getNumber());
        this.setting.fromProto(proto.getSettings());
        this.dirtiness = proto.getDirtiness();
        this.frontWheelX = proto.getFrontWheelX();
        this.frontWheelY = proto.getFrontWheelY();
        this.rearWheelX = proto.getRearWheelX();
        this.rearWheelY = proto.getRearWheelY();
        this.time402 = proto.getTime402();
        this.hoodSlot.fromProto(proto.getHoodSlot());
        this.trunkSlot.fromProto(proto.getTrunkSlot());
        this.roofSlot.fromProto(proto.getRoofSlot());
        this.wheelSlot.fromProto(proto.getWheelSlot());
        this.frontWheelSlot.fromProto(proto.getFrontWheelSlot());
        this.frameSlot.fromProto(proto.getFrameSlot());
        this.frontBumperSlot.fromProto(proto.getFrontBumperSlot());
        this.rearBumperSlot.fromProto(proto.getRearBumperSlot());
        this.centerBumperSlot.fromProto(proto.getCenterBumperSlot());
        this.spoilerSlot.fromProto(proto.getSpoilerSlot());
        this.headlightSlot.fromProto(proto.getHeadlightSlot());
        this.neonSlot.fromProto(proto.getNeonSlot());
        this.neonDiskSlot.fromProto(proto.getNeonDiskSlot());
        this.pneumoSlot.fromProto(proto.getPneumoSlot());
        this.diskSlot.fromProto(proto.getDiskSlot());
        this.tiresSlot.fromProto(proto.getTiresSlot());
        this.frontDiskSlot.fromProto(proto.getFrontDiskSlot());
        this.frontTiresSlot.fromProto(proto.getFrontTiresSlot());
        this.frontSuspensionSlot.fromProto(proto.getFrontSuspensionSlot());
        this.frontSpringSlot.fromProto(proto.getFrontSpringSlot());
        this.frontBrakeSlot.fromProto(proto.getFrontBrakeSlot());
        this.frontBrakePadSlot.fromProto(proto.getFrontBrakePadSlot());
        this.rearSuspensionSlot.fromProto(proto.getRearSuspensionSlot());
        this.rearSpringSlot.fromProto(proto.getRearSpringSlot());
        this.rearBrakeSlot.fromProto(proto.getRearBrakeSlot());
        this.rearBrakePadSlot.fromProto(proto.getRearBrakePadSlot());
        this.turbo1Slot.fromProto(proto.getTurbo1Slot());
        this.turbo2Slot.fromProto(proto.getTurbo2Slot());
        this.transmissionSlot.fromProto(proto.getTransmissionSlot());
        this.differentialSlot.fromProto(proto.getDifferentialSlot());
        this.engineSlot.fromProto(proto.getEngineSlot());
        this.airFilterSlot.fromProto(proto.getAirFilterSlot());
        this.intercoolerSlot.fromProto(proto.getIntercoolerSlot());
        this.pipeSlot.fromProto(proto.getPipeSlot());
        this.intakeMainfoldSlot.fromProto(proto.getIntakeMainfoldSlot());
        this.exhaustMainfoldSlot.fromProto(proto.getExhaustMainfoldSlot());
        this.exhaustOutletSlot.fromProto(proto.getExhaustOutletSlot());
        this.exhaustMufflerSlot.fromProto(proto.getExhaustMufflerSlot());
        this.westgateSlot.fromProto(proto.getWestgateSlot());
        this.timingGearSlot.fromProto(proto.getTimingGearSlot());
        this.camshaftSlot.fromProto(proto.getCamshaftSlot());
        this.ecuSlot.fromProto(proto.getEcuSlot());
        checkUpgrades();
        checkPaint();
    }

    @Override // mobi.sr.logic.car.ACar, mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.UserCar.UserCarProto toProto() {
        checkUpgrades();
        checkPaint();
        mobi.sr.common.proto.compiled.UserCar.UserCarProto.Builder builder = mobi.sr.common.proto.compiled.UserCar.UserCarProto.newBuilder(super.toProto());
        builder.setPaint(this.paint.toProto());
        builder.setNumber(this.number.toProto());
        builder.setSettings(this.setting.toProto());
        builder.setDirtiness(this.dirtiness);
        builder.setFrontWheelX(this.frontWheelX);
        builder.setFrontWheelY(this.frontWheelY);
        builder.setRearWheelX(this.rearWheelX);
        builder.setRearWheelY(this.rearWheelY);
        builder.setTime402(this.time402);
        builder.setHoodSlot(this.hoodSlot.toProto());
        builder.setTrunkSlot(this.trunkSlot.toProto());
        builder.setRoofSlot(this.roofSlot.toProto());
        builder.setWheelSlot(this.wheelSlot.toProto());
        builder.setFrontWheelSlot(this.frontWheelSlot.toProto());
        builder.setFrameSlot(this.frameSlot.toProto());
        builder.setFrontBumperSlot(this.frontBumperSlot.toProto());
        builder.setRearBumperSlot(this.rearBumperSlot.toProto());
        builder.setCenterBumperSlot(this.centerBumperSlot.toProto());
        builder.setSpoilerSlot(this.spoilerSlot.toProto());
        builder.setHeadlightSlot(this.headlightSlot.toProto());
        builder.setNeonSlot(this.neonSlot.toProto());
        builder.setNeonDiskSlot(this.neonDiskSlot.toProto());
        builder.setPneumoSlot(this.pneumoSlot.toProto());
        builder.setDiskSlot(this.diskSlot.toProto());
        builder.setTiresSlot(this.tiresSlot.toProto());
        builder.setFrontDiskSlot(this.frontDiskSlot.toProto());
        builder.setFrontTiresSlot(this.frontTiresSlot.toProto());
        builder.setFrontSuspensionSlot(this.frontSuspensionSlot.toProto());
        builder.setFrontSpringSlot(this.frontSpringSlot.toProto());
        builder.setFrontBrakeSlot(this.frontBrakeSlot.toProto());
        builder.setFrontBrakePadSlot(this.frontBrakePadSlot.toProto());
        builder.setRearSuspensionSlot(this.rearSuspensionSlot.toProto());
        builder.setRearSpringSlot(this.rearSpringSlot.toProto());
        builder.setRearBrakeSlot(this.rearBrakeSlot.toProto());
        builder.setRearBrakePadSlot(this.rearBrakePadSlot.toProto());
        builder.setTurbo1Slot(this.turbo1Slot.toProto());
        builder.setTurbo2Slot(this.turbo2Slot.toProto());
        builder.setTransmissionSlot(this.transmissionSlot.toProto());
        builder.setDifferentialSlot(this.differentialSlot.toProto());
        builder.setEngineSlot(this.engineSlot.toProto());
        builder.setAirFilterSlot(this.airFilterSlot.toProto());
        builder.setIntercoolerSlot(this.intercoolerSlot.toProto());
        builder.setPipeSlot(this.pipeSlot.toProto());
        builder.setIntakeMainfoldSlot(this.intakeMainfoldSlot.toProto());
        builder.setExhaustMainfoldSlot(this.exhaustMainfoldSlot.toProto());
        builder.setExhaustOutletSlot(this.exhaustOutletSlot.toProto());
        builder.setExhaustMufflerSlot(this.exhaustMufflerSlot.toProto());
        builder.setWestgateSlot(this.westgateSlot.toProto());
        builder.setTimingGearSlot(this.timingGearSlot.toProto());
        builder.setCamshaftSlot(this.camshaftSlot.toProto());
        builder.setEcuSlot(this.ecuSlot.toProto());
        return builder.build();
    }

    public float getHp() {
        return getConfig().HP;
    }

    public float getMaxRpm() {
        return getConfig().CUT_OFF_RPM;
    }

    public float getCarMass() {
        return getConfig().CAR_MASS;
    }

    public String getCarClass() {
        return getBaseCar().getCarClass();
    }

    public float getChassisWidth() {
        return getConfig().CHASSIS_WIDTH;
    }

    public float getTime402() {
        return this.time402;
    }

    public void setTime402(float time402) {
        this.time402 = time402;
    }

    public int getExhaustSetBonus() {
        return (getExhaustMufflerSlot().isEmpty() || getExhaustOutletSlot().isEmpty() || getExhaustMainfoldSlot().isEmpty()) ? 0 : 5;
    }

    public int getTurboSetBonus() {
        boolean t1 = (getTurbo1Slot().isEmpty() || getTurbo2Slot().isEmpty()) ? false : true;
        boolean t2 = (getAirFilterSlot().isEmpty() || getIntercoolerSlot().isEmpty() || getWestgateSlot().isEmpty()) ? false : true;
        boolean t3 = (getPipeSlot().isEmpty() || getIntakeMainfoldSlot().isEmpty()) ? false : true;
        return (t1 && t2 && t3) ? 100 : 0;
    }
}
