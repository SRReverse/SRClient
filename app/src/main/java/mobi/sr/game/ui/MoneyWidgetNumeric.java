package mobi.sr.game.ui;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.base.NumberLabel;
import mobi.sr.logic.money.Money;

/* JADX INFO: loaded from: classes3.dex */
public class MoneyWidgetNumeric extends Table {
    private Image dollarIcon;
    private NumberLabel dollarValue;
    private Image moneyIcon;
    private NumberLabel moneyValue;
    private Image tournamentPointsIcon;
    private NumberLabel tournamentPointsValue;
    private Image upgradePointsIcon;
    private NumberLabel upgradePointsValue;

    protected MoneyWidgetNumeric(Money money) {
        TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
        this.moneyIcon = new Image();
        this.moneyIcon.setRegion(atlasCommon.findRegion("bank_icon_money"));
        this.moneyValue = NumberLabel.newInstance(atlasCommon, "bank_digit_yellow");
        this.dollarIcon = new Image();
        this.dollarIcon.setRegion(atlasCommon.findRegion("bank_icon_dollar"));
        this.dollarValue = NumberLabel.newInstance(atlasCommon, "bank_digit_green");
        this.tournamentPointsIcon = new Image();
        this.tournamentPointsIcon.setRegion(atlasCommon.findRegion("bank_icon_tournament_points"));
        this.tournamentPointsValue = NumberLabel.newInstance(atlasCommon, "bank_digit_blue");
        this.upgradePointsIcon = new Image();
        this.upgradePointsIcon.setRegion(atlasCommon.findRegion("bank_icon_upgrade_points"));
        this.upgradePointsValue = NumberLabel.newInstance(atlasCommon, "bank_digit_blue");
        top();
        defaults().pad(2.0f);
        columnDefaults(1).expandX().left();
        columnDefaults(3).expandX().left();
        setPrice(money);
        pack();
    }

    public static MoneyWidgetNumeric newInstance(Money money) {
        return new MoneyWidgetNumeric(money);
    }

    public static MoneyWidgetNumeric newInstance() {
        return new MoneyWidgetNumeric(null);
    }

    public void setPrice(Money money) {
        clearChildren();
        if (money != null) {
            if (money.getTournamentPoints() > 0) {
                this.tournamentPointsValue.setValue(money.getTournamentPoints());
                add(this.tournamentPointsIcon).padRight(8.0f);
                add(this.tournamentPointsValue).padRight(10.0f);
            }
            if (money.getUpgradePoints() > 0) {
                this.upgradePointsValue.setValue(money.getUpgradePoints());
                add(this.upgradePointsIcon).padRight(8.0f);
                add(this.upgradePointsValue).padRight(10.0f);
            }
            if (money.getMoney() > 0) {
                this.moneyValue.setValue(money.getMoney());
                add(this.moneyIcon).padRight(8.0f);
                add(this.moneyValue).padRight(10.0f);
            }
            if (money.getGold() > 0) {
                this.dollarValue.setValue(money.getGold());
                add(this.dollarIcon).padRight(8.0f);
                add(this.dollarValue);
            }
        }
    }
}
