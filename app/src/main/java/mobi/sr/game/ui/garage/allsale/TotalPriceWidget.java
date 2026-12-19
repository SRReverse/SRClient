package mobi.sr.game.ui.garage.allsale;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.MoneyWidget;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.BackgroundTable;
import mobi.sr.logic.money.Money;

/* JADX INFO: loaded from: classes3.dex */
public class TotalPriceWidget extends BackgroundTable {
    private AdaptiveLabel labelSum;
    private MoneyWidget moneyWidget;

    public enum TotalPriceWidgetColor {
        BLUE("all_price_bg_blue"),
        YELLOW("all_price_bg_yellow"),
        GREEN("all_price_bg_green");

        public final String background;

        TotalPriceWidgetColor(String background) {
            this.background = background;
        }
    }

    private TotalPriceWidget(TotalPriceWidgetColor color) {
        if (color == null) {
            throw new IllegalArgumentException("color cannot be null");
        }
        TextureAtlas atlasGarage = SRGame.getInstance().getAtlas("atlas/Garage.pack");
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        Drawable background = new NinePatchDrawable(atlasGarage.createPatch(color.background));
        AdaptiveLabel.AdaptiveLabelStyle styleSum = new AdaptiveLabel.AdaptiveLabelStyle();
        styleSum.font = fontTahoma;
        styleSum.fontColor = Color.WHITE;
        styleSum.fontSize = 32.0f;
        this.labelSum = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_SALE_PRICE_WIDGET_SUM", new Object[0]), styleSum);
        this.moneyWidget = MoneyWidget.newInstance(MoneyWidget.MoneyWidgetStyle.newFlatDefault());
        Table root = getRoot();
        root.defaults().pad(4.0f);
        root.background(background);
        root.add(this.labelSum).expand().top().left();
        root.add(this.moneyWidget).top();
    }

    public static TotalPriceWidget newInstance(TotalPriceWidgetColor color) {
        TotalPriceWidget instance = new TotalPriceWidget(color);
        return instance;
    }

    @Override // mobi.sr.game.ui.base.BackgroundTable, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return Math.max(60.0f, super.getPrefHeight());
    }

    public boolean isCheckMoney() {
        return this.moneyWidget.isCheckMoney();
    }

    public void setCheckMoney(boolean isCheckMoney) {
        this.moneyWidget.setCheckMoney(isCheckMoney);
    }

    public Money getPrice() {
        return this.moneyWidget.getPrice();
    }

    public void setPrice(Money price) {
        this.moneyWidget.setPrice(price);
    }
}
