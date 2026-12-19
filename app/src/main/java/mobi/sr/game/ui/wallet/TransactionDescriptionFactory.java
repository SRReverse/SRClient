package mobi.sr.game.ui.wallet;

import mobi.sr.common.net.methods.Methods;
import mobi.sr.game.SRGame;
import mobi.sr.logic.money.Transaction;
import mobi.sr.logic.race.RaceType;
import org.apache.commons.lang3.StringUtils;

/* JADX INFO: loaded from: classes3.dex */
public class TransactionDescriptionFactory {
    public static String getDescription(Transaction transaction) {
        switch (transaction.getType()) {
            case AWARD:
                return getAwardDesc(transaction);
            case LEVEL:
                return SRGame.getInstance().getString("L_LEVEL_TRANSACTION_TYPE", new Object[0]);
            case MAIL:
                return getMailDesc(transaction);
            case QUEST:
                return getQuestDesc(transaction);
            case SELL:
                return getSellDesc(transaction);
            case BUY:
                return getBuyDesc(transaction);
            case BANK:
                return getBankDesc(transaction);
            case EXCHANGE:
                return SRGame.getInstance().getString("L_EXCHANGE_TRANSACTION_TYPE", new Object[0]);
            default:
                return SRGame.getInstance().getString("L_NONE_TRANSACTION_TYPE", new Object[0]);
        }
    }

    private static String getAwardDesc(Transaction transaction) {
        if (transaction.getDescription() == null) {
            return SRGame.getInstance().getString("L_RACE_AWARD_TRANSACTION_TYPE", new Object[0]);
        }
        RaceType type = RaceType.valueOf(transaction.getDescription());
        switch (type) {
            case CHALLENGE:
                return SRGame.getInstance().getString("L_RACE_CHALLENGE_TRANSACTION_TYPE", new Object[0]);
            case POINTS:
                return SRGame.getInstance().getString("L_RACE_POINTS_TRANSACTION_TYPE", new Object[0]);
            case RACE:
                return SRGame.getInstance().getString("L_RACE_AWARD_TRANSACTION_TYPE", new Object[0]);
            case TIME:
                return SRGame.getInstance().getString("L_RACE_TIME_TRANSACTION_TYPE", new Object[0]);
            case TOURNAMENT:
                return SRGame.getInstance().getString("L_RACE_TOURNAMENT_TRANSACTION_TYPE", new Object[0]);
            default:
                return SRGame.getInstance().getString("L_RACE_AWARD_TRANSACTION_TYPE", new Object[0]);
        }
    }

    private static String getQuestDesc(Transaction transaction) {
        return transaction.getDescription() == null ? SRGame.getInstance().getString("L_QUEST_TRANSACTION_TYPE", new Object[0]) : SRGame.getInstance().getString("L_QUEST_TRANSACTION_TYPE", new Object[0]) + ": " + transaction.getDescription();
    }

    private static String getSellDesc(Transaction transaction) {
        Methods method = transaction.getMethod();
        switch (method) {
            case sellCar:
                return transaction.getDescription() == null ? SRGame.getInstance().getString("L_SELL_CAR_TRANSACTION_TYPE", new Object[0]) : SRGame.getInstance().getString("L_SELL_CAR_TRANSACTION_TYPE", new Object[0]) + StringUtils.SPACE + SRGame.getInstance().getCarName(Integer.valueOf(transaction.getDescription()).intValue());
            case sellUpgrade:
            case sellUpgrades:
                return SRGame.getInstance().getString("L_SELL_UPGRADE_TRANSACTION_TYPE", new Object[0]);
            case sellItem:
                return SRGame.getInstance().getString("L_SELL_ITEM_TRANSACTION_TYPE", new Object[0]);
            default:
                return SRGame.getInstance().getString("L_SELL_TRANSACTION_TYPE", new Object[0]);
        }
    }

    private static String getBuyDesc(Transaction transaction) {
        Methods method = transaction.getMethod();
        switch (method) {
            case buyCar:
                return transaction.getDescription() == null ? SRGame.getInstance().getString("L_BUY_CAR_TRANSACTION_TYPE", new Object[0]) : SRGame.getInstance().getString("L_BUY_CAR_TRANSACTION_TYPE", new Object[0]) + StringUtils.SPACE + SRGame.getInstance().getCarName(Integer.valueOf(transaction.getDescription()).intValue());
            case buyUpgrade:
                return SRGame.getInstance().getString("L_BUY_UPGRADE_TRANSACTION_TYPE", new Object[0]);
            case buyItem:
                return SRGame.getInstance().getString("L_BUY_ITEM_TRANSACTION_TYPE", new Object[0]);
            case upgradeEngine:
                return SRGame.getInstance().getString("L_BUY_UPGRADE_ENGINE_TRANSACTION_TYPE", new Object[0]);
            case paintCar:
                return SRGame.getInstance().getString("L_BUY_PAINT_TRANSACTION_TYPE", new Object[0]);
            case washCar:
                return SRGame.getInstance().getString("L_BUY_WASH_TRANSACTION_TYPE", new Object[0]);
            case startDynoTest:
                return SRGame.getInstance().getString("L_BUY_DYNO_TEST_TRANSACTION_TYPE", new Object[0]);
            case buyNumber:
                return SRGame.getInstance().getString("L_BUY_CAR_NUMBER_TRANSACTION_TYPE", new Object[0]);
            case createRace:
                return SRGame.getInstance().getString("L_BUY_RACE_TRANSACTION_TYPE", new Object[0]);
            case buyTournamentTry:
                return SRGame.getInstance().getString("L_BUY_TOURNAMENT_TRY_TRANSACTION_TYPE", new Object[0]);
            case craftUpgrade:
                return SRGame.getInstance().getString("L_CRAFT_UPGRADE_TRANSACTION_TYPE", new Object[0]);
            case refuel:
                return SRGame.getInstance().getString("L_REFUEL_TRANSACTION_TYPE", new Object[0]);
            default:
                return SRGame.getInstance().getString("L_BUY_TRANSACTION_TYPE", new Object[0]);
        }
    }

    private static String getMailDesc(Transaction transaction) {
        Methods method = transaction.getMethod();
        switch (method) {
            case readAllMails:
                return SRGame.getInstance().getString("L_MAILS_TRANSACTION_TYPE", new Object[0]) + (transaction.getDescription() == null ? "" : ":\n" + transaction.getDescription());
            default:
                return SRGame.getInstance().getString("L_MAIL_TRANSACTION_TYPE", new Object[0]) + (transaction.getDescription() == null ? "" : ":\n" + transaction.getDescription());
        }
    }

    private static String getBankDesc(Transaction transaction) {
        return transaction.getDescription();
    }
}
