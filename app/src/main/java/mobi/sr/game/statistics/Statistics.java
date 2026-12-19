package mobi.sr.game.statistics;

import java.util.HashMap;
import mobi.square.common.social.SocialType;
import mobi.sr.logic.car.base.BaseCar;
import mobi.sr.logic.money.Money;
import mobi.sr.logic.race.RaceResult;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes.dex */
public class Statistics {
    private static boolean isActive = false;
    private static AppsFlyerBase appsFlyer = new AppsFlyerBase();
    private static GoogleEventsBase googleEvents = new GoogleEventsBase();
    private static FlurryBase flurryBase = new FlurryBase();
    private static FbBase fbBase = new FbBase();
    private static GoogleAnalitycsBase gaBase = new GoogleAnalitycsBase();

    public static void setAppsFlyerImplementation(AppsFlyerBase appsFlyer2) {
        appsFlyer = appsFlyer2;
    }

    public static void setGoogleEventsImplementation(GoogleEventsBase googleEvents2) {
        googleEvents = googleEvents2;
    }

    public static void setFlurryImplementation(FlurryBase flurryBase2) {
        flurryBase = flurryBase2;
    }

    public static void setFbImplementation(FbBase fbBase2) {
        fbBase = fbBase2;
    }

    public static void setGaImplementation(GoogleAnalitycsBase gaBase2) {
        gaBase = gaBase2;
    }

    public static void loadGame() {
        if (isActive()) {
            flurryBase.logEvent("Экран запуска игры");
            gaBase.submitScreen("Экран запуска игры");
        }
    }

    public static void assetsError() {
        if (isActive()) {
            flurryBase.logEvent("Ошибка загрузки ассетов (Asset Error)");
            gaBase.submitException("Ошибка загрузки ассетов (Asset Error)");
        }
    }

    public static void authEvent(SocialType socialType) {
        if (isActive()) {
            HashMap<String, String> params = new HashMap<>();
            params.put("Социалка", socialType.toString());
            flurryBase.logEvent("Авторизация", params);
            gaBase.submitScreen("Авторизация");
            gaBase.submitEvent("Авторизация", socialType.toString());
        }
    }

    public static void firstCarShop() {
        if (isActive()) {
            flurryBase.logEvent("Первый магазин авто");
            gaBase.submitScreen("Первый магазин авто");
        }
    }

    public static void buyCar(User user, BaseCar car) {
        if (isActive()) {
            String event = "Покупка авто";
            HashMap<String, String> params = new HashMap<>();
            params.put("Ид авто", String.valueOf(car.getBaseId()));
            flurryBase.logEvent("Покупка авто", params);
            if (user.getLevel() <= 3) {
                event = "Покупка авто до 4 уровня";
                flurryBase.logEvent("Покупка авто до 4 уровня", params);
            }
            gaBase.submitEvent(event, "car_" + car.getBaseId());
        }
    }

    public static void garageScreen() {
        if (isActive()) {
            flurryBase.logEvent("Экран гаража");
            gaBase.submitScreen("Экран гаража");
        }
    }

    public static void enemyScreen() {
        if (isActive()) {
            flurryBase.logEvent("Экран выбора соперников");
            gaBase.submitScreen("Экран выбора соперников");
        }
    }

    public static void raceScreen() {
        if (isActive()) {
            flurryBase.logEvent("Экран гонки");
            gaBase.submitScreen("Экран гонки");
        }
    }

    public static void onlineRaceScreen() {
        if (isActive()) {
            flurryBase.logEvent("Экран сетевой гонки");
            gaBase.submitScreen("Экран сетевой гонки");
        }
    }

    public static void lobbyScreen() {
        if (isActive()) {
            flurryBase.logEvent("Экран лобби");
            gaBase.submitScreen("Экран лобби");
        }
    }

    public static void endRace(User user, RaceResult result) {
        if (isActive()) {
            HashMap<String, String> params = new HashMap<>();
            params.put("Результат", result.toString());
            flurryBase.logEvent("Завершение гонки", params);
            if (user.getLevel() == 1) {
                flurryBase.logEvent("Завершение гонки 1 ур", params);
            } else if (user.getLevel() <= 3) {
                flurryBase.logEvent("Завершение гонки 2-3 ур", params);
            }
        }
    }

    public static void levelUp(int userLevel) {
        if (isActive()) {
            HashMap<String, String> params = new HashMap<>();
            params.put("Уровень игрока", String.valueOf(userLevel));
            flurryBase.logEvent("Новый уровень", params);
            appsFlyer.onLevelUp(userLevel);
            gaBase.submitEvent("Новый уровень", "Level " + userLevel);
            if (userLevel == 2) {
                fbBase.logTutorialComplete();
            }
            if (userLevel == 3) {
                fbBase.logLevel3();
            }
        }
    }

    public static void upgradeEngine(int userLevel) {
        if (isActive()) {
            HashMap<String, String> params = new HashMap<>();
            params.put("Уровень игрока", String.valueOf(userLevel));
            flurryBase.logEvent("Улучшение двигателя", params);
            gaBase.submitEvent("Улучшение двигателя", "upgrade");
        }
    }

    public static void buyFuel(int counter) {
        if (isActive()) {
            HashMap<String, String> params = new HashMap<>();
            params.put("", String.valueOf(counter));
            flurryBase.logEvent("Покупка бензина", params);
        }
    }

    public static void onPurchase(String purchaseType, String purchaseId, float revenue) {
        if (isActive()) {
            appsFlyer.onPurchase(purchaseType, purchaseId, revenue);
            fbBase.logPurchase(revenue);
            gaBase.submitEvent("Purchase", "Rev " + revenue);
        }
    }

    public static void onDeposit(Money money) {
        if (googleEvents != null) {
            if (money.getMoney() > 0) {
                googleEvents.submitEvent("CgkIkqyt9dMOEAIQCA", money.getMoney());
            }
            if (money.getGold() > 0) {
                googleEvents.submitEvent("CgkIkqyt9dMOEAIQCg", money.getGold());
            }
        }
        if (money.getMoney() > 0) {
            gaBase.submitEvent("Deposit", "Money " + money.getMoney());
        }
        if (money.getGold() > 0) {
            gaBase.submitEvent("Deposit", "Gold " + money.getGold());
        }
    }

    public static void onWithdraw(Money money) {
        if (googleEvents != null) {
            if (money.getMoney() > 0) {
                googleEvents.submitEvent("CgkIkqyt9dMOEAIQCQ", money.getMoney());
            }
            if (money.getGold() > 0) {
                googleEvents.submitEvent("CgkIkqyt9dMOEAIQCw", money.getGold());
            }
        }
        if (money.getMoney() > 0) {
            gaBase.submitEvent("Withdraw", "Money " + money.getMoney());
        }
        if (money.getGold() > 0) {
            gaBase.submitEvent("Withdraw", "Gold " + money.getGold());
        }
    }

    public static void onError(Throwable e) {
        flurryBase.onError("error", e.getMessage(), e);
        gaBase.submitException(e.getMessage());
    }

    public static void setIsActive(boolean isActive2) {
        isActive = isActive2;
    }

    private static boolean isActive() {
        return isActive;
    }
}
