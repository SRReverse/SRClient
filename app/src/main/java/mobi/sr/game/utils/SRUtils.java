package mobi.sr.game.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonWriter;
import io.netty.util.internal.StringUtil;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import mobi.sr.game.SRGame;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.base.BaseCar;
import mobi.sr.logic.car.base.BaseExhaust;
import mobi.sr.logic.car.base.BaseIntake;
import mobi.sr.logic.car.base.BasePart;
import mobi.sr.logic.car.base.BaseTuning;
import mobi.sr.logic.car.upgrades.CarUpgrade;
import mobi.sr.logic.car.upgrades.Upgrade;
import mobi.sr.logic.car.upgrades.UpgradeSlot;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.car.upgrades.UpgradeType;
import mobi.sr.logic.money.Money;
import mobi.sr.logic.shop.Shop;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public final class SRUtils {
    private static final Date DATE;
    private static final DateFormat DATE_FORMAT;
    private static final String STR_COIN = "coin";
    private static final String STR_COINS = "coins";
    private static final String STR_DOLLAR = "dollar";
    private static final String STR_DOLLARS = "dollars";
    private static final Vector2 VEC2TMP0;
    private static final String TAG = SRGame.class.getSimpleName();
    public static final TimeZone UTC = TimeZone.getTimeZone("UTC");
    private static final DateFormat FORMAT_REMAIN_TIME_2 = new SimpleDateFormat("mm:ss");
    private static final DateFormat FORMAT_REMAIN_TIME_3 = new SimpleDateFormat("HH:mm:ss");
    private static final DateFormat FORMAT_REMAIN_TIME_4 = new SimpleDateFormat("DDD HH:mm:ss");

    private SRUtils() {
    }

    static {
        FORMAT_REMAIN_TIME_2.setTimeZone(UTC);
        FORMAT_REMAIN_TIME_3.setTimeZone(UTC);
        FORMAT_REMAIN_TIME_4.setTimeZone(UTC);
        VEC2TMP0 = new Vector2();
        DATE = new Date();
        DATE_FORMAT = new SimpleDateFormat("dd MMM yyyy kk:mm");
    }

    public static void rotate(Vector2 vec, float angle, float originX, float originY) {
        VEC2TMP0.x = vec.x - originX;
        VEC2TMP0.y = vec.y - originY;
        VEC2TMP0.rotate(angle);
        vec.x = VEC2TMP0.x + originX;
        vec.y = VEC2TMP0.y + originY;
    }

    public static <T> T getRandomItem(T[] array) {
        if (array == null || array.length == 0) {
            return null;
        }
        return array[MathUtils.random(array.length - 1)];
    }

    public static int findIndex(long[] arr, long value) {
        if (arr == null) {
            return -1;
        }
        for (int i = 0; i < arr.length; i++) {
            if (arr[i] == value) {
                return i;
            }
        }
        return -1;
    }

    public static int findIndex(Long[] arr, long value) {
        if (arr == null) {
            return -1;
        }
        for (int i = 0; i < arr.length; i++) {
            if (arr[i].longValue() == value) {
                return i;
            }
        }
        return -1;
    }

    public static Money moneyAdd(Money m1, Money m2) {
        Money result = new Money(m1.getMoney(), m1.getGold());
        result.deposit(m2);
        return result;
    }

    public static boolean moneyIsZero(Money money) {
        if (money == null) {
            return true;
        }
        return money.isFree();
    }

    public static boolean moneyEquals(Money m1, Money m2) {
        if (m1 == m2) {
            return true;
        }
        if (moneyIsZero(m1) && moneyIsZero(m2)) {
            return true;
        }
        if (m1 != null && m2 != null) {
            return m1.getMoney() == m2.getMoney() && m1.getGold() == m2.getGold() && m1.getTournamentPoints() == m2.getTournamentPoints() && m1.getTopPoints() == m2.getTopPoints() && m1.getUpgradePoints() == m2.getUpgradePoints();
        }
        return false;
    }

    public static boolean moneyIsNotEnoughDollar(Money price) {
        User user = SRGame.getInstance().getUser();
        return moneyIsNotEnoughDollar(user, price);
    }

    public static boolean moneyIsNotEnoughDollar(User user, Money price) {
        if (user == null || price == null) {
            return false;
        }
        Money money = user.getMoney();
        return money.getMoney() >= price.getMoney() && money.getTournamentPoints() >= price.getTournamentPoints() && money.getTopPoints() >= price.getTopPoints() && money.getUpgradePoints() >= price.getUpgradePoints() && money.getGold() < price.getGold();
    }

    public static String moneyToString(Money money) {
        if (money == null) {
            return "";
        }
        SRGame game = SRGame.getInstance();
        StringBuilder builder = new StringBuilder();
        if (money.getMoney() > 0) {
            builder.append(money.getMoney());
            builder.append(StringUtil.SPACE);
            if (game != null) {
                builder.append(money.getMoney() == 1 ? game.getString("L_COIN_U", new Object[0]) : game.getString("L_COINS_U", new Object[0]));
            } else {
                builder.append(money.getMoney() == 1 ? STR_COIN : STR_COINS);
            }
        }
        if (money.getGold() > 0) {
            if (money.getMoney() > 0) {
                builder.append(StringUtil.SPACE);
            }
            builder.append(money.getGold());
            builder.append(StringUtil.SPACE);
            if (game != null) {
                builder.append(money.getGold() == 1 ? game.getString("L_DOLLAR_U", new Object[0]) : game.getString("L_DOLLARS_U", new Object[0]));
            } else {
                builder.append(money.getGold() == 1 ? STR_DOLLAR : STR_DOLLARS);
            }
        }
        return builder.toString();
    }

    public static Money moneyMul(Money money, int x) {
        if (x < 0) {
            throw new IllegalArgumentException("x must be >= 0");
        }
        return (moneyIsZero(money) || x == 0) ? Money.getCopy(Money.EMPTY) : money.getCopy().multiple(x);
    }

    public static boolean isAlreadyInstalled(UpgradeSlot<?> slot, CarUpgrade carUpgrade) {
        boolean z = false;
        if (slot.isEmpty()) {
            return carUpgrade == null;
        }
        if (carUpgrade != null && slot.getUpgrade().getId() == carUpgrade.getId()) {
            z = true;
        }
        return z;
    }

    public static List<? extends Upgrade> getUpgradeShopList(int shopIndex, UpgradeType type, BaseCar baseCar, Float radius) {
        if (type == null) {
            Gdx.app.debug(TAG, "getUpgradeShopList type: null ret null");
            return null;
        }
        Shop shop = Shop.getInstance();
        switch (type) {
            case BRAKE:
                return shop.getBrakes(shopIndex);
            case BRAKE_PAD:
                return shop.getBrakePads(shopIndex);
            case DISK:
                return radius == null ? shop.getDisks(shopIndex) : shop.getDisks(shopIndex, radius.floatValue());
            case PNEUMATIC_SUSPENSION:
                return shop.getPneumos(shopIndex);
            case SPRING:
                return shop.getSprings(shopIndex);
            case SUSPENSION:
                return shop.getSuspensions(shopIndex);
            case TIRES:
                return radius == null ? shop.getTires(shopIndex) : shop.getTires(shopIndex, radius.floatValue());
            case TURBO_1:
                return shop.getTurbos1(shopIndex);
            case TURBO_2:
                return shop.getTurbos2(shopIndex);
            case TRANSMISSION:
                return shop.getTransmission(shopIndex);
            case DIFFERENTIAL:
                return shop.getDifferential(shopIndex);
            case CENTER_BUMPER:
            case FRONT_BUMPER:
            case REAR_BUMPER:
            case HEADLIGHT:
            case NEON:
            case NEON_DISK:
            case SPOILER:
                ArrayList<BaseTuning> tuningsFilter = new ArrayList<>();
                List<BaseTuning> tunigs = shop.getTunings(shopIndex);
                if (baseCar == null) {
                    return tunigs;
                }
                for (BaseTuning upgrade : tunigs) {
                    if (upgrade.getType() == type && (upgrade.getBaseCarId() == -1 || upgrade.getBaseCarId() == baseCar.getBaseId())) {
                        tuningsFilter.add(upgrade);
                    }
                }
                return tuningsFilter;
            case FRAME_PART:
            case HOOD_PART:
            case TRUNK_PART:
            case WHEEL_PART:
            case ROOF_PART:
                ArrayList<BasePart> partsFilter = new ArrayList<>();
                List<BasePart> parts = shop.getParts(shopIndex);
                if (baseCar == null) {
                    return parts;
                }
                for (BasePart upgrade2 : parts) {
                    if (upgrade2.getType() == type) {
                        partsFilter.add(upgrade2);
                    }
                }
                return partsFilter;
            case AIR_FILTER:
            case INTERCOOLER:
            case PIPES:
            case INTAKE_MAINFOLD:
            case WESTGATE:
                ArrayList<BaseIntake> intakeFilter = new ArrayList<>();
                List<BaseIntake> intake = shop.getIntake(shopIndex);
                if (baseCar == null) {
                    return intake;
                }
                for (BaseIntake upgrade3 : intake) {
                    if (upgrade3.getType() == type) {
                        intakeFilter.add(upgrade3);
                    }
                }
                return intakeFilter;
            case EXHAUST_MAINFOLD:
            case EXHAUST_OUTLET:
            case EXHAUST_MUFFLER:
                ArrayList<BaseExhaust> exhaustFilter = new ArrayList<>();
                List<BaseExhaust> exhaust = shop.getExhaust(shopIndex);
                if (baseCar == null) {
                    return exhaust;
                }
                for (BaseExhaust upgrade4 : exhaust) {
                    if (upgrade4.getType() == type) {
                        exhaustFilter.add(upgrade4);
                    }
                }
                return exhaustFilter;
            case TIMING_GEAR:
                return shop.getTimingGear(shopIndex);
            case CAMSHAFTS:
                return shop.getCamshaft(shopIndex);
            case ECU:
                return shop.getEcu(shopIndex);
            default:
                Gdx.app.debug(TAG, String.format("getUpgradeShopList type: %s ret null", type.name()));
                return null;
        }
    }

    public static Upgrade getBaseUpgrade(UserCar userCar, UpgradeSlotType type) {
        if (userCar != null && type != null) {
            userCar.getBaseCar();
            int i = AnonymousClass2.$SwitchMap$mobi$sr$logic$car$upgrades$UpgradeSlotType[type.ordinal()];
        }
        return null;
    }

    public static UpgradeType getUpgradeType(UpgradeSlotType type) {
        if (type == null) {
            return null;
        }
        switch (type) {
            case DISK_SLOT:
            case FRONT_DISK_SLOT:
                return UpgradeType.DISK;
            case FRONT_BRAKE_SLOT:
            case REAR_BRAKE_SLOT:
                return UpgradeType.BRAKE;
            case FRONT_SPRING_SLOT:
            case REAR_SPRING_SLOT:
                return UpgradeType.SPRING;
            case FRONT_SUSPENSION_SLOT:
            case REAR_SUSPENSION_SLOT:
                return UpgradeType.SUSPENSION;
            case TIRES_SLOT:
            case FRONT_TIRES_SLOT:
                return UpgradeType.TIRES;
            case CENTER_BUMPER_SLOT:
                return UpgradeType.CENTER_BUMPER;
            case WHEEL_SLOT:
            case FRONT_WHEEL_SLOT:
                return UpgradeType.WHEEL_PART;
            case FRAME_SLOT:
                return UpgradeType.FRAME_PART;
            case FRONT_BRAKE_PAD_SLOT:
            case REAR_BRAKE_PAD_SLOT:
                return UpgradeType.BRAKE_PAD;
            case FRONT_BUMPER_SLOT:
                return UpgradeType.FRONT_BUMPER;
            case HOOD_SLOT:
                return UpgradeType.HOOD_PART;
            case PNEUMO_SLOT:
                return UpgradeType.PNEUMATIC_SUSPENSION;
            case REAR_BUMPER_SLOT:
                return UpgradeType.REAR_BUMPER;
            case ROOF_SLOT:
                return UpgradeType.ROOF_PART;
            case TRUNK_SLOT:
                return UpgradeType.TRUNK_PART;
            case TURBO_1_SLOT:
                return UpgradeType.TURBO_1;
            case TURBO_2_SLOT:
                return UpgradeType.TURBO_2;
            case HEADLIGHT_SLOT:
                return UpgradeType.HEADLIGHT;
            case NEON_DISK_SLOT:
                return UpgradeType.NEON_DISK;
            case NEON_SLOT:
                return UpgradeType.NEON;
            case SPOILER_SLOT:
                return UpgradeType.SPOILER;
            case TRANSMISSION_SLOT:
                return UpgradeType.TRANSMISSION;
            case NONE:
            default:
                return UpgradeType.NONE;
            case DIFFERENTIAL_SLOT:
                return UpgradeType.DIFFERENTIAL;
            case AIR_FILTER_SLOT:
                return UpgradeType.AIR_FILTER;
            case INTERCOOLER_SLOT:
                return UpgradeType.INTERCOOLER;
            case PIPE_SLOT:
                return UpgradeType.PIPES;
            case INTAKE_MAINFOLD_SLOT:
                return UpgradeType.INTAKE_MAINFOLD;
            case WESTGATE_SLOT:
                return UpgradeType.WESTGATE;
            case EXHAUST_MAINFOLD_SLOT:
                return UpgradeType.EXHAUST_MAINFOLD;
            case EXHAUST_OUTLET_SLOT:
                return UpgradeType.EXHAUST_OUTLET;
            case EXHAUST_MUFFLER_SLOT:
                return UpgradeType.EXHAUST_MUFFLER;
            case TIMING_GEAR_SLOT:
                return UpgradeType.TIMING_GEAR;
            case CAMSHAFT_SLOT:
                return UpgradeType.CAMSHAFTS;
            case ECU_SLOT:
                return UpgradeType.ECU;
        }
    }

    public static boolean equals(String str1, String str2) {
        if (str1 == str2) {
            return true;
        }
        if (str1 == null) {
            return false;
        }
        return str1.equals(str2);
    }

    public static boolean isEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }

    public static String prettyObjToJson(Object object) {
        if (object == null) {
            return "null";
        }
        Json json = new Json();
        json.setOutputType(JsonWriter.OutputType.json);
        return json.prettyPrint(object, 4);
    }

    public static String objToJson(Object object) {
        if (object == null) {
            return "null";
        }
        Json json = new Json();
        json.setOutputType(JsonWriter.OutputType.json);
        return json.toJson(object);
    }

    public static <T> T jsonToObj(Class<T> cls, String str) {
        if (str == null) {
            return null;
        }
        return (T) new Json().fromJson(cls, str);
    }

    public static void printPoints2(float[] vertices) {
        if (vertices != null) {
            int count = vertices.length / 2;
            for (int i = 0; i < count; i++) {
                System.out.println(String.format("(%f; %f)", Float.valueOf(vertices[i * 2]), Float.valueOf(vertices[(i * 2) + 1])));
            }
        }
    }

    public static void printPointsVCTT(float[] vertices, int offset, int count) {
        if (vertices == null) {
            System.out.println("null");
            return;
        }
        for (int i = 0; i < count; i++) {
            System.out.println(String.format("(%f; %f)", Float.valueOf(vertices[(offset * 7) + (i * 7)]), Float.valueOf(vertices[(offset * 7) + (i * 7) + 1])));
            System.out.println(String.format("(%f)", Float.valueOf(vertices[(offset * 7) + (i * 7) + 2])));
            System.out.println(String.format("(%f; %f)", Float.valueOf(vertices[(offset * 7) + (i * 7) + 3]), Float.valueOf(vertices[(offset * 7) + (i * 7) + 4])));
            System.out.println(String.format("(%f; %f)", Float.valueOf(vertices[(offset * 7) + (i * 7) + 5]), Float.valueOf(vertices[(offset * 7) + (i * 7) + 6])));
            System.out.println();
        }
    }

    public static String formatRemainTime(long time) {
        if (time <= 0) {
            return "00:00";
        }
        Calendar calendar = Calendar.getInstance(UTC);
        calendar.setTimeInMillis(time);
        int days = (int) (time / 86400000);
        if (days >= 1) {
            SRGame game = SRGame.getInstance();
            String unit = game == null ? "days" : game.getString("L_DATE_DAYS", new Object[0]);
            return String.format("%d %s %s", Integer.valueOf(days), unit, FORMAT_REMAIN_TIME_3.format(calendar.getTime()));
        }
        if (days == 1) {
            SRGame game2 = SRGame.getInstance();
            String unit2 = game2 == null ? "day" : game2.getString("L_DATE_DAY", new Object[0]);
            return String.format("%d %s %s", Integer.valueOf(days), unit2, FORMAT_REMAIN_TIME_3.format(calendar.getTime()));
        }
        int hours = calendar.get(11);
        if (hours > 0) {
            return FORMAT_REMAIN_TIME_3.format(calendar.getTime());
        }
        return FORMAT_REMAIN_TIME_2.format(calendar.getTime());
    }

    public static String formatTimeMinSecMilsec(float time) {
        int time3 = MathUtils.ceil(1000.0f * time);
        if (time3 <= 0) {
            return "00:00:000";
        }
        int milsec = time3 % 1000;
        int tsec = time3 / 1000;
        int sec = tsec % 60;
        int min = tsec / 60;
        return String.format("%02d:%02d:%03d", Integer.valueOf(min), Integer.valueOf(sec), Integer.valueOf(milsec));
    }

    public static String formatDate(long time) {
        DATE.setTime(time);
        return DATE_FORMAT.format(DATE);
    }

    public static String reductionNumbers(int number) {
        SRGame game = SRGame.getInstance();
        int abs = Math.abs(number);
        if (abs >= 1000000) {
            String str = game != null ? game.getString("L_RNUM_M", new Object[0]) : "m";
            return String.format("%d%s", Integer.valueOf(number / 1000000), str);
        }
        if (abs >= 1000) {
            String str2 = game != null ? game.getString("L_RNUM_K", new Object[0]) : "k";
            return String.format("%d%s", Integer.valueOf(number / 1000), str2);
        }
        return String.valueOf(number);
    }

    public static void printCell(Cell<?> cell) {
        if (cell == null) {
        }
    }

    public static String formatFloat0(float value) {
        DecimalFormat format = new DecimalFormat("#");
        DecimalFormatSymbols newSymbols = new DecimalFormatSymbols();
        newSymbols.setDecimalSeparator('.');
        format.setDecimalFormatSymbols(newSymbols);
        return format.format(value);
    }

    public static String formatFloat1(float value) {
        DecimalFormat format = new DecimalFormat("#.#");
        DecimalFormatSymbols newSymbols = new DecimalFormatSymbols();
        newSymbols.setDecimalSeparator('.');
        format.setDecimalFormatSymbols(newSymbols);
        return format.format(value);
    }

    public static String formatFloat2(float value) {
        DecimalFormat format = new DecimalFormat("#.##");
        DecimalFormatSymbols newSymbols = new DecimalFormatSymbols();
        newSymbols.setDecimalSeparator('.');
        format.setDecimalFormatSymbols(newSymbols);
        return format.format(value);
    }

    public static String formatFloat3(float value) {
        DecimalFormat format = new DecimalFormat("#.###");
        DecimalFormatSymbols newSymbols = new DecimalFormatSymbols();
        newSymbols.setDecimalSeparator('.');
        format.setDecimalFormatSymbols(newSymbols);
        return format.format(value);
    }

    public static void loadAvatar(String url, final IActionResultHandler<byte[], Void> handler) {
        if (handler == null) {
            throw new IllegalArgumentException("handler cannot be null");
        }
        Net.HttpRequest request = new Net.HttpRequest();
        request.setMethod(Net.HttpMethods.GET);
        request.setUrl(url);
        request.setTimeOut(1000);
        Gdx.f0net.sendHttpRequest(request, new Net.HttpResponseListener() { // from class: mobi.sr.game.utils.SRUtils.1
            @Override // com.badlogic.gdx.Net.HttpResponseListener
            public void handleHttpResponse(Net.HttpResponse httpResponse) throws Throwable {
                Pixmap tmp;
                Pixmap pixmap;
                PixmapIO.PNG png = null;
                ByteArrayOutputStream stream = null;
                try {
                    try {
                        byte[] bytes = httpResponse.getResult();
                        pixmap = new Pixmap(bytes, 0, bytes.length);
                        try {
                            tmp = new Pixmap(75, 75, Pixmap.Format.RGBA8888);
                            try {
                                tmp.drawPixmap(pixmap, 0, 0, pixmap.getWidth(), pixmap.getHeight(), 0, 0, 75, 75);
                                ByteArrayOutputStream stream2 = new ByteArrayOutputStream();
                                try {
                                    PixmapIO.PNG png2 = new PixmapIO.PNG();
                                    try {
                                        png2.setFlipY(false);
                                        png2.write(stream2, tmp);
                                        byte[] result = stream2.toByteArray();
                                        handler.onSuccess(result);
                                        if (pixmap != null) {
                                            pixmap.dispose();
                                        }
                                        if (tmp != null) {
                                            tmp.dispose();
                                        }
                                        if (png2 != null) {
                                            png2.dispose();
                                        }
                                        if (stream2 != null) {
                                            try {
                                                stream2.close();
                                            } catch (IOException e) {
                                            }
                                        }
                                    } catch (Exception e2) {
                                        stream = stream2;
                                        png = png2;
                                        handler.onFailure(null);
                                        if (pixmap != null) {
                                            pixmap.dispose();
                                        }
                                        if (tmp != null) {
                                            tmp.dispose();
                                        }
                                        if (png != null) {
                                            png.dispose();
                                        }
                                        if (stream != null) {
                                            try {
                                                stream.close();
                                            } catch (IOException e3) {
                                            }
                                        }
                                    } catch (Throwable th) {
                                        th = th;
                                        stream = stream2;
                                        png = png2;
                                        if (pixmap != null) {
                                            pixmap.dispose();
                                        }
                                        if (tmp != null) {
                                            tmp.dispose();
                                        }
                                        if (png != null) {
                                            png.dispose();
                                        }
                                        if (stream != null) {
                                            try {
                                                stream.close();
                                            } catch (IOException e4) {
                                            }
                                        }
                                        throw th;
                                    }
                                } catch (Exception e5) {
                                    stream = stream2;
                                } catch (Throwable th2) {
                                    th = th2;
                                    stream = stream2;
                                }
                            } catch (Exception e6) {
                            }
                        } catch (Exception e7) {
                            tmp = null;
                        } catch (Throwable th3) {
                            th = th3;
                            tmp = null;
                        }
                    } catch (Exception e8) {
                        tmp = null;
                        pixmap = null;
                    } catch (Throwable th4) {
                        th = th4;
                        tmp = null;
                        pixmap = null;
                    }
                } catch (Throwable th5) {
                    th = th5;
                }
            }

            @Override // com.badlogic.gdx.Net.HttpResponseListener
            public void failed(Throwable t) {
                handler.onFailure(null);
            }

            @Override // com.badlogic.gdx.Net.HttpResponseListener
            public void cancelled() {
                handler.onCancel();
            }
        });
    }

    public static TextureRegion findRegionLang(TextureAtlas atlas, String name, Locale locale) {
        if (atlas == null) {
            throw new IllegalArgumentException("atlas cannot be null");
        }
        if (name == null) {
            throw new IllegalArgumentException("name cannot be null");
        }
        if (locale == null) {
            throw new IllegalArgumentException("locale cannot be null");
        }
        String nameLocalized = name + "_" + locale.getLanguage();
        TextureRegion region = atlas.findRegion(nameLocalized);
        return region != null ? region : atlas.findRegion(name);
    }

    public static Sprite createSpriteLang(TextureAtlas atlas, String name, Locale locale) {
        if (atlas == null) {
            throw new IllegalArgumentException("atlas cannot be null");
        }
        if (name == null) {
            throw new IllegalArgumentException("name cannot be null");
        }
        if (locale == null) {
            throw new IllegalArgumentException("locale cannot be null");
        }
        String nameLocalized = name + "_" + locale.getLanguage();
        Sprite region = atlas.createSprite(nameLocalized);
        return region != null ? region : atlas.createSprite(name);
    }

    public static float computeFontScale(BitmapFont font, float size) {
        BitmapFont.BitmapFontData data = font.getData();
        float lineHeight = (data.lineHeight - data.padBottom) - data.padTop;
        return (1.0f * size) / lineHeight;
    }

    public static class FormattedTime {
        public long partHour;
        public long partMilsec;
        public long partMin;
        public long partSec;
        public long timeDay;
        public long timeHour;
        public long timeMilsec;
        public long timeMin;
        public long timeSec;

        public String toString() {
            return SRUtils.prettyObjToJson(this);
        }
    }

    public static void formatTime(FormattedTime out, long time) {
        if (time < 0) {
            time = 0;
        }
        out.timeMilsec = time;
        out.partMilsec = time % 1000;
        out.timeSec = time / 1000;
        out.partSec = out.timeSec % 60;
        out.timeMin = out.timeSec / 60;
        out.partMin = out.timeMin % 60;
        out.timeHour = out.timeMin / 60;
        out.partHour = out.timeHour % 24;
        out.timeDay = out.timeHour / 24;
    }

    public static void formatTime(FormattedTime out, float time) {
        formatTime(out, (long) (1000.0f * time));
    }

    public static FormattedTime formatTime(float time) {
        return formatTime((long) (1000.0f * time));
    }

    public static FormattedTime formatTime(long time) {
        FormattedTime result = new FormattedTime();
        formatTime(result, time);
        return result;
    }

    public static String getUpgradeTypeName(UpgradeType type) {
        return type == null ? "null" : SRGame.getInstance().getString("L_UPGRADE_TYPE_" + type.name(), new Object[0]);
    }

    public static String fixImageName(String image) {
        if (image == null || image.trim().isEmpty()) {
            return null;
        }
        return "images/" + image + ".png";
    }

    public static String formatNumber(int value) {
        DecimalFormat f = new DecimalFormat("###,###");
        DecimalFormatSymbols s = new DecimalFormatSymbols();
        s.setGroupingSeparator(StringUtil.SPACE);
        f.setDecimalFormatSymbols(s);
        return f.format(value);
    }

    public static String formatNumber(float value) {
        DecimalFormat f = new DecimalFormat("### ###.00");
        DecimalFormatSymbols s = new DecimalFormatSymbols();
        s.setGroupingSeparator(StringUtil.SPACE);
        f.setDecimalFormatSymbols(s);
        return f.format(value);
    }
}
