package mobi.sr.logic.config;

import com.badlogic.gdx.Input;
import java.util.HashMap;
import java.util.Map;
import mobi.sr.logic.car.ACar;
import mobi.sr.logic.money.Money;

/* JADX INFO: loaded from: classes.dex */
public class Config {

    @Deprecated
    public static final int ACCUMULATOR_DISTANCE = 950000;

    @Deprecated
    public static final int BRAKE_DISTANCE = 50000000;
    public static final int CHALLENGE_RACE_DELAY = 300;
    public static final int CHALLENGE_RACE_LIMIT = 5;
    public static final float DEFAULT_CLUTCH_SPEED = 1.0f;
    public static final float DEFAULT_SHIFT_SPEED = 0.65f;

    @Deprecated
    public static final int DEFAULT_TINT_COLOR = 0;

    @Deprecated
    public static final int ENGINE_DISTANCE = 100000000;
    public static final int EXCHANGE_DELAY = 0;
    public static final int EXCHANGE_LIMIT = 3;
    public static final int EXHAUST_SET_BONUS = 5;
    public static final int FUEL_LAMP_VALUE = 5;
    public static final int FUEL_RESTORE_TIME = 180;
    public static final float F_DUMMY = -1.0f;
    public static final int I_DUMMY = -1;
    public static final long L_DUMMY = -1;
    public static final int MAX_AVATAR_HEIGHT = 75;
    public static final int MAX_AVATAR_WIDTH = 75;
    public static final int MAX_CHAT_SIZE = 47;
    public static final int MAX_FUEL = 75;
    public static final int MAX_ITEM_STACK = 999;
    public static final int MAX_LEVEL = 100;
    public static final int MAX_SHOP_DECALS_COUNT = 600;
    public static final int MAX_USER_DECALS_COUNT = 2;
    public static final float MIN_CAR_MASS = 400.0f;

    @Deprecated
    public static final int OIL_DISTANCE = 30000000;
    public static final int RACE_PER_ENEMY = 3;
    public static final int RATING_RACE_DELAY = 300;
    public static final int RATING_RACE_LIMIT = 5;
    public static final int REFUEL_VALUE = 100;
    public static final float START_BOOST_LIMIT = 0.3f;
    public static final int START_GOLD = 100;
    public static final int START_MONEY = 7500;
    public static final String S_DYMMY = "NONE";
    public static final int TIME_RACE_DELAY = 300;
    public static final int TIME_RACE_LIMIT = 5;
    public static final int TIRBO_SET_BONUS_RPM = 100;
    public static final int TOURNAMENT_GOLD = 10;
    private static Map<ACar.EngineUpgradeType, Money[]> UPGRADE_COST_MAP = null;
    private static Map<ACar.EngineUpgradeType, Integer[]> UPGRADE_POWERS_MAP = null;
    public static final int USER_DECALS_BASE_ID = 10000;
    public static final Money MONEY_FOR_LEVEL_UP = new Money(1000, 20);
    public static final Money MONEY_FOR_RACE_WIN = new Money(300, 0);
    public static final Money MONEY_FOR_TOP_WIN = new Money(100, 0);
    public static final Money SHOP_NUMBERS_COST = new Money(5000, 30);
    public static final Money MONEY_FOR_DYNO_TEST = new Money(300, 0);
    public static final Money MONEY_FOR_TEST_RACE = new Money(400, 0);
    public static final Money[] REFUEL_COST = {new Money(0, 20), new Money(0, 50), new Money(0, 100), new Money(0, 100), new Money(0, 200)};

    static {
        UPGRADE_POWERS_MAP = null;
        UPGRADE_POWERS_MAP = new HashMap();
        UPGRADE_POWERS_MAP.put(ACar.EngineUpgradeType.NONE, new Integer[]{0});
        UPGRADE_POWERS_MAP.put(ACar.EngineUpgradeType.GEARS, new Integer[]{0, 2, 4, 5, 7, 8, 11, 14, 16, 19, 22});
        UPGRADE_POWERS_MAP.put(ACar.EngineUpgradeType.EXHAUST, new Integer[]{0, 2, 3, 5, 8, 9, 11, 13, 15, 20, 23});
        UPGRADE_POWERS_MAP.put(ACar.EngineUpgradeType.CANDLE, new Integer[]{0, 2, 4, 6, 8, 10, 12, 14, 16, 19, 21});
        UPGRADE_POWERS_MAP.put(ACar.EngineUpgradeType.PISTON, new Integer[]{0, 3, 4, 7, 9, 12, 14, 15, 17, 20, 23});
        UPGRADE_POWERS_MAP.put(ACar.EngineUpgradeType.ROD, new Integer[]{0, 2, 3, 4, 6, 9, 12, 14, 17, 19, 22});
        UPGRADE_POWERS_MAP.put(ACar.EngineUpgradeType.CYLINDER_HEAD, new Integer[]{0, 1, 2, 4, 7, 8, 10, 14, 16, 18, 21});
        UPGRADE_POWERS_MAP.put(ACar.EngineUpgradeType.CAMSHAFT, new Integer[]{0, 2, 3, 5, 6, 11, 14, 15, 17, 18, 22});
        UPGRADE_POWERS_MAP.put(ACar.EngineUpgradeType.FUEL_PUMP, new Integer[]{0, 2, 3, 5, 8, 12, 14, 15, 17, 19, 23});
        UPGRADE_COST_MAP = null;
        UPGRADE_COST_MAP = new HashMap();
        UPGRADE_COST_MAP.put(ACar.EngineUpgradeType.NONE, new Money[]{Money.EMPTY});
        UPGRADE_COST_MAP.put(ACar.EngineUpgradeType.GEARS, new Money[]{Money.EMPTY, new Money(300, 0), new Money(850, 0), new Money(3200, 0), new Money(0, 40), new Money(0, 60), new Money(11900, 0), new Money(11900, 0), new Money(0, 90), new Money(0, 110), new Money(25200, 0)});
        UPGRADE_COST_MAP.put(ACar.EngineUpgradeType.EXHAUST, new Money[]{Money.EMPTY, new Money(850, 0), new Money(900, 0), new Money(3550, 0), new Money(0, 20), new Money(0, 50), new Money(15000, 0), new Money(15233, 0), new Money(0, 100), new Money(0, 110), new Money(21300, 0)});
        UPGRADE_COST_MAP.put(ACar.EngineUpgradeType.CANDLE, new Money[]{Money.EMPTY, new Money(450, 0), new Money(1790, 0), new Money(4100, 0), new Money(0, 30), new Money(0, 60), new Money(12000, 0), new Money(12600, 0), new Money(0, 110), new Money(0, 110), new Money(25750, 0)});
        UPGRADE_COST_MAP.put(ACar.EngineUpgradeType.PISTON, new Money[]{Money.EMPTY, new Money(900, 0), new Money(550, 0), new Money(1910, 0), new Money(0, 40), new Money(0, 70), new Money(15800, 0), new Money(15700, 0), new Money(0, 80), new Money(0, 130), new Money(29600, 0)});
        UPGRADE_COST_MAP.put(ACar.EngineUpgradeType.ROD, new Money[]{Money.EMPTY, new Money(350, 0), new Money(1090, 0), new Money(3150, 0), new Money(0, 50), new Money(0, 80), new Money(11000, 0), new Money(11620, 0), new Money(0, 130), new Money(0, 130), new Money(27650, 0)});
        UPGRADE_COST_MAP.put(ACar.EngineUpgradeType.CYLINDER_HEAD, new Money[]{Money.EMPTY, new Money(Input.Keys.F7, 0), new Money(800, 0), new Money(2990, 0), new Money(0, 30), new Money(0, 40), new Money(15100, 0), new Money(15400, 0), new Money(0, 150), new Money(0, 180), new Money(22300, 0)});
        UPGRADE_COST_MAP.put(ACar.EngineUpgradeType.CAMSHAFT, new Money[]{Money.EMPTY, new Money(300, 0), new Money(2100, 0), new Money(3860, 0), new Money(0, 40), new Money(0, 80), new Money(15200, 0), new Money(15700, 0), new Money(0, 110), new Money(0, 140), new Money(22600, 0)});
        UPGRADE_COST_MAP.put(ACar.EngineUpgradeType.FUEL_PUMP, new Money[]{Money.EMPTY, new Money(450, 0), new Money(1800, 0), new Money(4250, 0), new Money(0, 20), new Money(0, 60), new Money(11000, 0), new Money(11650, 0), new Money(0, 100), new Money(0, 180), new Money(27800, 0)});
        check();
    }

    public static int getEngineUpgradeHp(ACar.EngineUpgradeType type, int level) {
        if (level < 0) {
            return 0;
        }
        int size = getUpgradesPowerMap().get(type).length;
        if (level >= size) {
            return getUpgradesPowerMap().get(type)[size - 1].intValue();
        }
        return getUpgradesPowerMap().get(type)[level].intValue();
    }

    public static Money getEngineUpgradeCost(ACar.EngineUpgradeType type, int level) {
        if (level < 0) {
            return Money.EMPTY;
        }
        int size = getUpgradesCostMap().get(type).length;
        if (level >= size) {
            return getUpgradesCostMap().get(type)[size - 1];
        }
        return getUpgradesCostMap().get(type)[level];
    }

    public static Money getEngineUpgradeSpend(ACar.EngineUpgradeType type, int level) {
        if (level <= 0) {
            return Money.EMPTY;
        }
        int size = getUpgradesCostMap().get(type).length;
        int count = level >= size ? size - 1 : level;
        Money result = Money.newBuilder().build();
        for (int i = 0; i <= count; i++) {
            result.deposit(getUpgradesCostMap().get(type)[i]);
        }
        return result;
    }

    public static int getMaxEngineUpgradeLevel(ACar.EngineUpgradeType type) {
        return getUpgradesCostMap().get(type).length - 1;
    }

    private static Map<ACar.EngineUpgradeType, Integer[]> getUpgradesPowerMap() {
        return UPGRADE_POWERS_MAP;
    }

    private static Map<ACar.EngineUpgradeType, Money[]> getUpgradesCostMap() {
        return UPGRADE_COST_MAP;
    }

    private static void check() {
        ACar.EngineUpgradeType[] upgrades = ACar.EngineUpgradeType.values();
        getUpgradesPowerMap();
        getUpgradesCostMap();
        for (ACar.EngineUpgradeType engineUpgradeType : upgrades) {
            if (UPGRADE_POWERS_MAP.get(engineUpgradeType).length != UPGRADE_COST_MAP.get(engineUpgradeType).length) {
                throw new IllegalStateException(engineUpgradeType + " уровней больше чем цен или наоборот!");
            }
        }
    }
}
