package mobi.sr.game.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Image;
import mobi.sr.logic.money.Money;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class MoneyWidget extends Table {
    private Image dollarIcon;
    private AdaptiveLabel dollarValue;
    private boolean expandNumber;
    private boolean horizontal;
    private boolean isCheckMoney;
    private AdaptiveLabel moneyValue;
    private Money price;
    private MoneyWidgetStyle style;
    private AdaptiveLabel.AdaptiveLabelStyle styleDollar;
    private AdaptiveLabel.AdaptiveLabelStyle styleDollarNotEnough;
    private AdaptiveLabel.AdaptiveLabelStyle styleMoney;
    private AdaptiveLabel.AdaptiveLabelStyle styleMoneyNotEnough;
    private AdaptiveLabel.AdaptiveLabelStyle styleTournamentPoints;
    private AdaptiveLabel.AdaptiveLabelStyle styleTournamentPointsNotEnough;
    private AdaptiveLabel.AdaptiveLabelStyle styleUpgradePoints;
    private AdaptiveLabel.AdaptiveLabelStyle styleUpgradePointsNotEnough;
    private Image tournamentPointsIcon;
    private AdaptiveLabel tournamentPointsValue;
    private Image upgradePointsIcon;
    private AdaptiveLabel upgradePointsValue;
    private Image moneyIcon = new Image();

    protected MoneyWidget(MoneyWidgetStyle style, Money money, boolean horizontal) {
        this.moneyIcon.setMinPref(true);
        this.dollarIcon = new Image();
        this.dollarIcon.setMinPref(true);
        this.tournamentPointsIcon = new Image();
        this.tournamentPointsIcon.setMinPref(true);
        this.upgradePointsIcon = new Image();
        this.upgradePointsIcon.setMinPref(true);
        this.styleMoney = new AdaptiveLabel.AdaptiveLabelStyle();
        this.styleMoney.font = style.font;
        this.styleMoney.fontColor = style.fontColorMoney;
        this.styleMoney.fontSize = style.fontSize;
        this.moneyValue = AdaptiveLabel.newInstance(this.styleMoney);
        this.moneyValue.setAlignment(style.fontAlign);
        this.styleDollar = new AdaptiveLabel.AdaptiveLabelStyle();
        this.styleDollar.font = style.font;
        this.styleDollar.fontColor = style.fontColorDollar;
        this.styleDollar.fontSize = style.fontSize;
        this.dollarValue = AdaptiveLabel.newInstance(this.styleDollar);
        this.dollarValue.setAlignment(style.fontAlign);
        this.styleTournamentPoints = new AdaptiveLabel.AdaptiveLabelStyle();
        this.styleTournamentPoints.font = style.font;
        this.styleTournamentPoints.fontColor = style.fontColorTournamentPoints;
        this.styleTournamentPoints.fontSize = style.fontSize;
        this.tournamentPointsValue = AdaptiveLabel.newInstance(this.styleTournamentPoints);
        this.tournamentPointsValue.setAlignment(style.fontAlign);
        this.styleUpgradePoints = new AdaptiveLabel.AdaptiveLabelStyle();
        this.styleUpgradePoints.font = style.font;
        this.styleUpgradePoints.fontColor = style.fontColorUpgradePoints;
        this.styleUpgradePoints.fontSize = style.fontSize;
        this.upgradePointsValue = AdaptiveLabel.newInstance(this.styleUpgradePoints);
        this.upgradePointsValue.setAlignment(style.fontAlign);
        this.horizontal = horizontal;
        setStyle(style);
        top();
        defaults().pad(2.0f);
        columnDefaults(1).expandX().right();
        columnDefaults(3).expandX().right();
        setPrice(money);
        pack();
    }

    public static MoneyWidget newInstance(MoneyWidgetStyle style, Money money, boolean horizontal) {
        MoneyWidget instance = new MoneyWidget(style, money, horizontal);
        return instance;
    }

    public static MoneyWidget newInstance(MoneyWidgetStyle style, boolean horizontal) {
        MoneyWidget instance = new MoneyWidget(style, Money.EMPTY, horizontal);
        return instance;
    }

    public static MoneyWidget newInstance(Money money, boolean horizontal) {
        MoneyWidget instance = new MoneyWidget(MoneyWidgetStyle.newFlatDefault(), money, horizontal);
        return instance;
    }

    public static MoneyWidget newInstance(Money money) {
        return newInstance(money, false);
    }

    public static MoneyWidget newInstance() {
        return newInstance(MoneyWidgetStyle.newFlatDefault());
    }

    public static MoneyWidget newInstance(boolean horizontal) {
        return newInstance(MoneyWidgetStyle.newFlatDefault(), Money.EMPTY, horizontal);
    }

    public static MoneyWidget newInstance(MoneyWidgetStyle style) {
        MoneyWidget instance = new MoneyWidget(style, Money.EMPTY, false);
        return instance;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        AdaptiveLabel.AdaptiveLabelStyle styleMoney;
        AdaptiveLabel.AdaptiveLabelStyle styleDollar;
        AdaptiveLabel.AdaptiveLabelStyle styleTournamentPoints;
        AdaptiveLabel.AdaptiveLabelStyle styleUpgradePoints;
        super.act(delta);
        User user = SRGame.getInstance().getUser();
        if (this.isCheckMoney && user != null) {
            Money money = user.getMoney();
            Money price = getPrice();
            styleMoney = money.getMoney() < price.getMoney() ? this.styleMoneyNotEnough : this.styleMoney;
            styleDollar = money.getGold() < price.getGold() ? this.styleDollarNotEnough : this.styleDollar;
            styleTournamentPoints = money.getTournamentPoints() < price.getTournamentPoints() ? this.styleTournamentPointsNotEnough : this.styleTournamentPoints;
            styleUpgradePoints = money.getUpgradePoints() < price.getUpgradePoints() ? this.styleUpgradePointsNotEnough : this.styleUpgradePoints;
        } else {
            styleMoney = this.styleMoney;
            styleDollar = this.styleDollar;
            styleTournamentPoints = this.styleTournamentPoints;
            styleUpgradePoints = this.styleUpgradePoints;
        }
        if (this.moneyValue.getStyle() != styleMoney) {
            this.moneyValue.setStyle(styleMoney);
        }
        if (this.dollarValue.getStyle() != styleDollar) {
            this.dollarValue.setStyle(styleDollar);
        }
        if (this.tournamentPointsValue.getStyle() != styleTournamentPoints) {
            this.tournamentPointsValue.setStyle(styleTournamentPoints);
        }
        if (this.upgradePointsValue.getStyle() != styleUpgradePoints) {
            this.upgradePointsValue.setStyle(styleUpgradePoints);
        }
    }

    public MoneyWidgetStyle getStyle() {
        return this.style;
    }

    public void setStyle(MoneyWidgetStyle style) {
        if (style == null) {
            throw new IllegalArgumentException("style cannot be null");
        }
        this.style = style;
        setBackground(style.background);
        this.moneyIcon.setDrawable(style.iconMoney);
        this.dollarIcon.setDrawable(style.iconDollar);
        this.tournamentPointsIcon.setDrawable(style.iconTournamentPoints);
        this.upgradePointsIcon.setDrawable(style.iconUpgradePoints);
        this.styleMoney = new AdaptiveLabel.AdaptiveLabelStyle();
        this.styleMoney.font = style.font;
        this.styleMoney.fontColor = style.fontColorMoney;
        this.styleMoney.fontSize = style.fontSize;
        this.styleMoneyNotEnough = new AdaptiveLabel.AdaptiveLabelStyle();
        this.styleMoneyNotEnough.font = style.font;
        this.styleMoneyNotEnough.fontColor = style.fontColorNotEnough;
        this.styleMoneyNotEnough.fontSize = style.fontSize;
        this.moneyValue.setStyle(this.styleMoney);
        this.styleDollar = new AdaptiveLabel.AdaptiveLabelStyle();
        this.styleDollar.font = style.font;
        this.styleDollar.fontColor = style.fontColorDollar;
        this.styleDollar.fontSize = style.fontSize;
        this.styleDollarNotEnough = new AdaptiveLabel.AdaptiveLabelStyle();
        this.styleDollarNotEnough.font = style.font;
        this.styleDollarNotEnough.fontColor = style.fontColorNotEnough;
        this.styleDollarNotEnough.fontSize = style.fontSize;
        this.dollarValue.setStyle(this.styleDollar);
        this.styleTournamentPoints = new AdaptiveLabel.AdaptiveLabelStyle();
        this.styleTournamentPoints.font = style.font;
        this.styleTournamentPoints.fontColor = style.fontColorTournamentPoints;
        this.styleTournamentPoints.fontSize = style.fontSize;
        this.styleTournamentPointsNotEnough = new AdaptiveLabel.AdaptiveLabelStyle();
        this.styleTournamentPointsNotEnough.font = style.font;
        this.styleTournamentPointsNotEnough.fontColor = style.fontColorNotEnough;
        this.styleTournamentPointsNotEnough.fontSize = style.fontSize;
        this.tournamentPointsValue.setStyle(this.styleTournamentPoints);
        this.styleUpgradePoints = new AdaptiveLabel.AdaptiveLabelStyle();
        this.styleUpgradePoints.font = style.font;
        this.styleUpgradePoints.fontColor = style.fontColorUpgradePoints;
        this.styleUpgradePoints.fontSize = style.fontSize;
        this.styleUpgradePointsNotEnough = new AdaptiveLabel.AdaptiveLabelStyle();
        this.styleUpgradePointsNotEnough.font = style.font;
        this.styleUpgradePointsNotEnough.fontColor = style.fontColorNotEnough;
        this.styleUpgradePointsNotEnough.fontSize = style.fontSize;
        this.upgradePointsValue.setStyle(this.styleUpgradePoints);
    }

    public void setPrice(Money money) {
        this.price = money;
        clearChildren();
        if (money != null) {
            if (money.getMoney() != 0) {
                add(this.moneyIcon).padRight(8.0f);
                this.moneyValue.setValueFormat(money.getMoney());
                if (this.horizontal) {
                    add(this.moneyValue).padRight(10.0f);
                } else {
                    add(this.moneyValue).row();
                }
            }
            if (money.getGold() != 0) {
                this.dollarValue.setValueFormat(money.getGold());
                add(this.dollarIcon).padRight(8.0f);
                if (this.horizontal) {
                    add(this.dollarValue);
                } else {
                    add(this.dollarValue).row();
                }
            }
            if (money.getTournamentPoints() != 0) {
                this.tournamentPointsValue.setValueFormat(money.getTournamentPoints());
                add(this.tournamentPointsIcon).padRight(8.0f);
                if (this.horizontal) {
                    add(this.tournamentPointsValue).padRight(10.0f);
                } else {
                    add(this.tournamentPointsValue).row();
                }
            }
            if (money.getUpgradePoints() != 0) {
                this.upgradePointsValue.setValueFormat(money.getUpgradePoints());
                add(this.upgradePointsIcon).padRight(8.0f);
                if (this.horizontal) {
                    add(this.upgradePointsValue).padRight(10.0f);
                } else {
                    add(this.upgradePointsValue).row();
                }
            }
        }
    }

    public Money getPrice() {
        if (this.price == null) {
            this.price = Money.newInstance();
        }
        return this.price;
    }

    public void setEmpty() {
        setPrice(null);
    }

    public boolean isCheckMoney() {
        return this.isCheckMoney;
    }

    public void setCheckMoney(boolean isCheckMoney) {
        this.isCheckMoney = isCheckMoney;
    }

    public static class MoneyWidgetStyle {
        public Drawable background;
        public DistanceFieldFont font;
        public Color fontColorDollar;
        public Color fontColorMoney;
        public Color fontColorNotEnough;
        public Color fontColorTopPoints;
        public Color fontColorTournamentPoints;
        public Color fontColorUpgradePoints;
        public float fontSize;
        public Drawable iconDollar;
        public Drawable iconMoney;
        public Drawable iconTopPoints;
        public Drawable iconTournamentPoints;
        public Drawable iconUpgradePoints;
        public int fontAlign = 16;

        public MoneyWidgetStyle() {
        }

        public MoneyWidgetStyle(MoneyWidgetStyle style) {
            this.iconMoney = style.iconMoney;
            this.iconDollar = style.iconDollar;
            this.font = style.font;
            this.fontSize = style.fontSize;
            this.fontColorMoney = style.fontColorMoney != null ? new Color(style.fontColorMoney) : null;
            this.fontColorDollar = style.fontColorDollar != null ? new Color(style.fontColorMoney) : null;
            this.fontColorTournamentPoints = style.fontColorTournamentPoints != null ? new Color(style.fontColorTournamentPoints) : null;
            this.fontColorTopPoints = style.fontColorTopPoints != null ? new Color(style.fontColorTopPoints) : null;
            this.fontColorUpgradePoints = style.fontColorUpgradePoints != null ? new Color(style.fontColorUpgradePoints) : null;
            this.fontColorNotEnough = style.fontColorNotEnough != null ? new Color(style.fontColorNotEnough) : null;
            this.background = style.background;
        }

        public static MoneyWidgetStyle newDefault() {
            TextureAtlas atlas = SRGame.getInstance().getAtlasCommon();
            DistanceFieldFont font = SRGame.getInstance().getFontTahoma();
            MoneyWidgetStyle style = new MoneyWidgetStyle();
            style.iconMoney = new TextureRegionDrawable(atlas.findRegion("icon_day_money"));
            style.iconDollar = new TextureRegionDrawable(atlas.findRegion("icon_day_dollar"));
            style.iconTournamentPoints = new TextureRegionDrawable(atlas.findRegion("icon_day_tournament_points"));
            style.iconTopPoints = new TextureRegionDrawable(atlas.findRegion("icon_day_top_points"));
            style.iconUpgradePoints = new TextureRegionDrawable(atlas.findRegion("icon_day_upgrade_points"));
            style.font = font;
            style.fontSize = 32.0f;
            style.fontColorMoney = Color.WHITE;
            style.fontColorDollar = Color.WHITE;
            style.fontColorTournamentPoints = Color.WHITE;
            style.fontColorTopPoints = Color.WHITE;
            style.fontColorUpgradePoints = Color.WHITE;
            style.fontColorNotEnough = new Color(-1003025153);
            return style;
        }

        public static MoneyWidgetStyle newColoredDefault() {
            MoneyWidgetStyle style = newDefault();
            style.fontColorMoney = new Color(-1965825);
            style.fontColorDollar = new Color(-1510014721);
            style.fontColorTournamentPoints = Color.WHITE;
            style.fontColorTopPoints = Color.WHITE;
            style.fontColorUpgradePoints = new Color(-638189569);
            return style;
        }

        public static MoneyWidgetStyle newFlatDefault() {
            TextureAtlas atlas = SRGame.getInstance().getAtlasCommon();
            DistanceFieldFont font = SRGame.getInstance().getFontTahoma();
            MoneyWidgetStyle style = new MoneyWidgetStyle();
            style.iconMoney = new TextureRegionDrawable(atlas.findRegion("property_icon_price_money"));
            style.iconDollar = new TextureRegionDrawable(atlas.findRegion("property_icon_price_dollar"));
            style.iconTournamentPoints = new TextureRegionDrawable(atlas.findRegion("property_icon_price_tournament_points"));
            style.iconTopPoints = new TextureRegionDrawable(atlas.findRegion("property_icon_price_top_points"));
            style.iconUpgradePoints = new TextureRegionDrawable(atlas.findRegion("property_icon_price_upgrade_points"));
            style.font = font;
            style.fontSize = 32.0f;
            style.fontColorMoney = Color.WHITE;
            style.fontColorDollar = Color.WHITE;
            style.fontColorTournamentPoints = Color.WHITE;
            style.fontColorTopPoints = Color.WHITE;
            style.fontColorUpgradePoints = Color.WHITE;
            style.fontColorNotEnough = new Color(-1003025153);
            return style;
        }

        public static MoneyWidgetStyle newColoredFlatDefault() {
            MoneyWidgetStyle style = newFlatDefault();
            style.fontColorMoney = new Color(-1965825);
            style.fontColorDollar = new Color(-1510014721);
            style.fontColorTournamentPoints = Color.WHITE;
            style.fontColorTopPoints = Color.WHITE;
            style.fontColorUpgradePoints = new Color(-638189569);
            return style;
        }
    }
}
