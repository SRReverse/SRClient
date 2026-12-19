package mobi.sr.logic.car;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.proto.compiled.UpgradeEnum;
import mobi.sr.logic.car.base.BaseCar;
import mobi.sr.logic.config.Config;
import mobi.sr.logic.database.CarDatabase;
import mobi.sr.logic.money.Money;

/* JADX INFO: loaded from: classes3.dex */
public abstract class ACar implements ProtoConvertor<mobi.sr.common.proto.compiled.UserCar.UserCarProto> {
    static final /* synthetic */ boolean $assertionsDisabled;
    private float accumulatorBonus;
    private int accumulatorDistance;
    private int baseId;
    private float brakeBonus;
    private int brakeDistance;
    private float engineBonus;
    private int engineDistance;
    private Map<EngineUpgradeType, EngineUpgrade> engineUpgrades;
    private long id;
    private int odometr;
    private float oilBonus;
    private int oilDistance;
    private BaseCar baseCar = null;

    public enum EngineUpgradeType {
        NONE,
        GEARS,
        EXHAUST,
        CANDLE,
        PISTON,
        ROD,
        CYLINDER_HEAD,
        CAMSHAFT,
        FUEL_PUMP
    }

    static {
        $assertionsDisabled = !ACar.class.desiredAssertionStatus();
    }

    public ACar(long id, int baseId) {
        this.id = 0L;
        this.baseId = 0;
        this.odometr = 0;
        this.accumulatorDistance = 0;
        this.oilDistance = 0;
        this.brakeDistance = 0;
        this.engineDistance = 0;
        this.accumulatorBonus = 0.0f;
        this.oilBonus = 0.0f;
        this.brakeBonus = 0.0f;
        this.engineBonus = 0.0f;
        this.engineUpgrades = null;
        this.id = id;
        this.baseId = baseId;
        this.odometr = 0;
        this.accumulatorDistance = 0;
        this.oilDistance = 0;
        this.brakeDistance = 0;
        this.engineDistance = 0;
        this.accumulatorBonus = 0.0f;
        this.oilBonus = 0.0f;
        this.brakeBonus = 0.0f;
        this.engineBonus = 0.0f;
        this.engineUpgrades = new HashMap();
        updateEngineUpgrades();
    }

    public void addDistance(int distance) {
        this.odometr += distance;
        this.accumulatorDistance += distance;
        this.oilDistance += distance;
        this.brakeDistance += distance;
        this.engineDistance += distance;
    }

    public LampState getAccumulatorLamp() {
        return LampState.OFF;
    }

    public LampState getOilLamp() {
        return LampState.OFF;
    }

    public LampState getBrakeLamp() {
        return LampState.OFF;
    }

    public LampState getEngineLamp() {
        return LampState.OFF;
    }

    public void upgradeAccumulator(float bonus) {
        this.accumulatorBonus = bonus;
        this.accumulatorDistance = 0;
    }

    public void upgradeOli(float bonus) {
        if (bonus > 1.0f) {
            System.err.println("WARNING: oil bonus is greater than 1");
        }
        this.oilBonus = bonus;
        this.oilDistance = 0;
    }

    public void upgradeBrake(float bonus) {
        this.brakeBonus = bonus;
        this.brakeDistance = 0;
    }

    public void upgradeEngine(float bonus) {
        if (getEngineLamp() != LampState.OFF) {
            this.engineBonus += bonus;
            this.engineDistance = 0;
        }
    }

    public Map<EngineUpgradeType, EngineUpgrade> getEngineUpgrades() {
        return this.engineUpgrades;
    }

    public EngineUpgrade getEngineUpgrade(EngineUpgradeType type) {
        return getEngineUpgrades().get(type);
    }

    private void updateEngineUpgrades() {
        if (!this.engineUpgrades.containsKey(EngineUpgradeType.NONE)) {
            this.engineUpgrades.put(EngineUpgradeType.NONE, new EngineUpgrade(EngineUpgradeType.NONE));
        }
        if (!this.engineUpgrades.containsKey(EngineUpgradeType.GEARS)) {
            this.engineUpgrades.put(EngineUpgradeType.GEARS, new EngineUpgrade(EngineUpgradeType.GEARS));
        }
        if (!this.engineUpgrades.containsKey(EngineUpgradeType.EXHAUST)) {
            this.engineUpgrades.put(EngineUpgradeType.EXHAUST, new EngineUpgrade(EngineUpgradeType.EXHAUST));
        }
        if (!this.engineUpgrades.containsKey(EngineUpgradeType.CANDLE)) {
            this.engineUpgrades.put(EngineUpgradeType.CANDLE, new EngineUpgrade(EngineUpgradeType.CANDLE));
        }
        if (!this.engineUpgrades.containsKey(EngineUpgradeType.PISTON)) {
            this.engineUpgrades.put(EngineUpgradeType.PISTON, new EngineUpgrade(EngineUpgradeType.PISTON));
        }
        if (!this.engineUpgrades.containsKey(EngineUpgradeType.ROD)) {
            this.engineUpgrades.put(EngineUpgradeType.ROD, new EngineUpgrade(EngineUpgradeType.ROD));
        }
        if (!this.engineUpgrades.containsKey(EngineUpgradeType.CYLINDER_HEAD)) {
            this.engineUpgrades.put(EngineUpgradeType.CYLINDER_HEAD, new EngineUpgrade(EngineUpgradeType.CYLINDER_HEAD));
        }
        if (!this.engineUpgrades.containsKey(EngineUpgradeType.CAMSHAFT)) {
            this.engineUpgrades.put(EngineUpgradeType.CAMSHAFT, new EngineUpgrade(EngineUpgradeType.CAMSHAFT));
        }
        if (!this.engineUpgrades.containsKey(EngineUpgradeType.FUEL_PUMP)) {
            this.engineUpgrades.put(EngineUpgradeType.FUEL_PUMP, new EngineUpgrade(EngineUpgradeType.FUEL_PUMP));
        }
    }

    public ACar setId(long id) {
        this.id = id;
        return this;
    }

    public long getId() {
        return this.id;
    }

    public int getBaseId() {
        return this.baseId;
    }

    public int getOdometr() {
        return this.odometr;
    }

    public void setOdometr(int odometr) {
        this.odometr = odometr;
    }

    public float getAccumulatorBonus() {
        switch (getAccumulatorLamp()) {
            case OFF:
                return this.accumulatorBonus;
            case YELLOW:
            case RED:
            default:
                return 0.0f;
        }
    }

    public float getOilBonus() {
        switch (getOilLamp()) {
            case OFF:
                return 1.0f + this.oilBonus;
            case YELLOW:
            case RED:
            default:
                return 0.5f;
        }
    }

    public float getBrakeBonus() {
        switch (getBrakeLamp()) {
            case OFF:
                return 1.0f + this.brakeBonus;
            case YELLOW:
            case RED:
            default:
                return 0.5f;
        }
    }

    public float getEngineBonus() {
        switch (getEngineLamp()) {
            case OFF:
                return 1.0f + this.engineBonus;
            case YELLOW:
            case RED:
            default:
                return 0.5f;
        }
    }

    public BaseCar getBaseCar() {
        if (this.baseCar == null) {
            this.baseCar = CarDatabase.get(this.baseId).getCopy();
            if (!$assertionsDisabled && this.baseCar == null) {
                throw new AssertionError();
            }
            this.baseCar.updateConfigs();
        }
        return this.baseCar;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(mobi.sr.common.proto.compiled.UserCar.UserCarProto proto) {
        reset();
        this.id = proto.getId();
        this.baseId = proto.getBaseId();
        this.odometr = proto.getOdometr();
        this.accumulatorDistance = proto.getAccumulatorDistance();
        this.oilDistance = proto.getOilDistance();
        this.brakeDistance = proto.getBrakeDistance();
        this.engineDistance = proto.getEngineDistance();
        this.accumulatorBonus = proto.getAccumulatorBonus();
        this.oilBonus = proto.getOilBonus();
        this.brakeBonus = proto.getBrakeBonus();
        this.engineBonus = proto.getEngineBonus();
        List<mobi.sr.common.proto.compiled.UserCar.EngineUpgradeProto> upgradesList = proto.getEngineUpgradesList();
        for (mobi.sr.common.proto.compiled.UserCar.EngineUpgradeProto engineUpgradeProto : upgradesList) {
            EngineUpgrade upgrade = getEngineUpgrade(EngineUpgradeType.valueOf(engineUpgradeProto.getType().toString()));
            if (upgrade != null) {
                upgrade.fromProto(engineUpgradeProto);
            }
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.UserCar.UserCarProto toProto() {
        mobi.sr.common.proto.compiled.UserCar.UserCarProto.Builder builder = mobi.sr.common.proto.compiled.UserCar.UserCarProto.newBuilder();
        builder.setId(this.id);
        builder.setBaseId(this.baseId);
        builder.setOdometr(this.odometr);
        builder.setAccumulatorDistance(this.accumulatorDistance);
        builder.setOilDistance(this.oilDistance);
        builder.setBrakeDistance(this.brakeDistance);
        builder.setEngineDistance(this.engineDistance);
        builder.setAccumulatorBonus(this.accumulatorBonus);
        builder.setOilBonus(this.oilBonus);
        builder.setBrakeBonus(this.brakeBonus);
        builder.setEngineBonus(this.engineBonus);
        Collection<EngineUpgrade> upgradesList = this.engineUpgrades.values();
        for (EngineUpgrade engineUpgrade : upgradesList) {
            builder.addEngineUpgrades(engineUpgrade.toProto());
        }
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.engineUpgrades.clear();
        updateEngineUpgrades();
    }

    public static class EngineUpgrade implements ProtoConvertor<mobi.sr.common.proto.compiled.UserCar.EngineUpgradeProto> {
        private EngineUpgradeType type;
        private int level = 0;

        public EngineUpgrade(EngineUpgradeType type) {
            this.type = EngineUpgradeType.NONE;
            this.type = type;
        }

        public int getHP() {
            return Config.getEngineUpgradeHp(getType(), getLevel());
        }

        public int getNextHp() {
            return Config.getEngineUpgradeHp(getType(), getLevel() + 1);
        }

        public Money getUpgradeCost() {
            Money result = Config.getEngineUpgradeCost(getType(), getLevel() + 1).getCopy();
            return result;
        }

        public int getLevel() {
            return this.level;
        }

        public void setLevel(int level) {
            this.level = level;
        }

        public EngineUpgradeType getType() {
            return this.type;
        }

        public void setType(EngineUpgradeType type) {
            this.type = type;
        }

        public boolean isMaxLevel() {
            return getLevel() >= Config.getMaxEngineUpgradeLevel(getType());
        }

        public int getMax() {
            return Config.getMaxEngineUpgradeLevel(getType());
        }

        @Override // mobi.square.common.proto.ProtoConvertor
        public void fromProto(mobi.sr.common.proto.compiled.UserCar.EngineUpgradeProto proto) {
            reset();
            this.type = EngineUpgradeType.valueOf(proto.getType().toString());
            this.level = proto.getLevel();
        }

        @Override // mobi.square.common.proto.ProtoConvertor
        public mobi.sr.common.proto.compiled.UserCar.EngineUpgradeProto toProto() {
            mobi.sr.common.proto.compiled.UserCar.EngineUpgradeProto.Builder builder = mobi.sr.common.proto.compiled.UserCar.EngineUpgradeProto.newBuilder();
            builder.setType(UpgradeEnum.EngineUpgradeType.valueOf(this.type.toString()));
            builder.setLevel(getLevel());
            return builder.build();
        }

        @Override // mobi.square.common.proto.ProtoConvertor
        public void reset() {
        }
    }

    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        ACar aCar = (ACar) o;
        return this.id == aCar.id;
    }

    public int hashCode() {
        return (int) (this.id ^ (this.id >>> 32));
    }
}
