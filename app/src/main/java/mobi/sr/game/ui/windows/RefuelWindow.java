package mobi.sr.game.ui.windows;

import com.badlogic.gdx.graphics.Color;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.MoneyWidget;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.logic.config.Config;
import mobi.sr.logic.money.Money;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class RefuelWindow extends YesNoWindow {
    public RefuelWindow(String title, String message, User user, AdaptiveLabel.AdaptiveLabelStyle style) {
        super(title, message, style);
        if (user.getTimersAndCounters().isCanRefuel()) {
            Money cost = user.getTimersAndCounters().getRefuelCost();
            MoneyWidget.MoneyWidgetStyle moneyStyle = MoneyWidget.MoneyWidgetStyle.newColoredDefault();
            moneyStyle.fontSize = 48.0f;
            MoneyWidget money = MoneyWidget.newInstance(moneyStyle, cost, true);
            money.setCheckMoney(true);
            getBody().row();
            getBody().add(money).padTop(30.0f).center();
            getButtonYes().setDisabled(false);
            return;
        }
        getButtonYes().setDisabled(true);
    }

    public static RefuelWindow newInstance(User user) {
        String message;
        if (user.getTimersAndCounters().isCanRefuel()) {
            message = String.format(SRGame.getInstance().getString("L_REFUEL_CAR", new Object[0]), 100, Integer.valueOf(user.getTimersAndCounters().getRefuelCount()), Integer.valueOf(Config.REFUEL_COST.length));
        } else {
            message = SRGame.getInstance().getString("L_REFUEL_CAR_MAX", new Object[0]);
        }
        AdaptiveLabel.AdaptiveLabelStyle styleMessage = new AdaptiveLabel.AdaptiveLabelStyle();
        styleMessage.font = SRGame.getInstance().getFontTahoma();
        styleMessage.fontColor = Color.WHITE;
        styleMessage.fontSize = 48.0f;
        RefuelWindow instance = new RefuelWindow(SRGame.getInstance().getBaseString("L_APP_TITLE"), message, user, styleMessage);
        return instance;
    }
}
