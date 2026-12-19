package mobi.sr.game.ui.paint;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import mobi.sr.game.ui.MoneyWidget;
import mobi.sr.logic.money.Money;

/* JADX INFO: loaded from: classes3.dex */
public class PriceWidget extends MoneyWidget {
    protected PriceWidget(MoneyWidget.MoneyWidgetStyle style) {
        super(style, Money.EMPTY, true);
        columnDefaults(1).expand(false, false);
        columnDefaults(3).expand(false, false);
        defaults().padTop(12.0f);
        center();
    }

    public static PriceWidget newInstance(TextureAtlas atlas) {
        MoneyWidget.MoneyWidgetStyle style = MoneyWidget.MoneyWidgetStyle.newFlatDefault();
        NinePatchDrawable bg = new NinePatchDrawable(atlas.createPatch("price_bg"));
        bg.setLeftWidth(6.0f);
        bg.setRightWidth(6.0f);
        bg.setTopHeight(6.0f);
        bg.setBottomHeight(6.0f);
        style.background = bg;
        PriceWidget instance = new PriceWidget(style);
        return instance;
    }
}
