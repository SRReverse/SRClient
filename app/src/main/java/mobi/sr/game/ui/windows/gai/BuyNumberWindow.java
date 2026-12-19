package mobi.sr.game.ui.windows.gai;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.game.res.SRSounds;
import mobi.sr.game.ui.CarNumberWidget;
import mobi.sr.game.ui.MoneyWidget;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.ui.windows.TitleWindowBase;
import mobi.sr.game.ui.windows.WindowBase;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.money.Money;
import mobi.sr.logic.police.CarNumber;

/* JADX INFO: loaded from: classes3.dex */
public class BuyNumberWindow extends TitleWindowBase {
    private SRTextButton buttonBuy;
    private CarNumberWidget carNumberWidget;
    private AdaptiveLabel labelTitle;
    private AdaptiveLabel labelWarn;
    private BuyNumberWindowListener listener;
    private MoneyWidget price;

    public interface BuyNumberWindowListener extends WindowBase.WindowBaseListener {
        void buyClicked();
    }

    public BuyNumberWindow() {
        super(SRGame.getInstance().getString("L_BUY_NUMBER_WINDOW_TITLE", new Object[0]));
        TextureAtlas atlasGai = (TextureAtlas) SRGame.getInstance().getResource().get("atlas/Gai.pack");
        setWidth(960.0f);
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        AdaptiveLabel.AdaptiveLabelStyle styleTitle = new AdaptiveLabel.AdaptiveLabelStyle();
        styleTitle.font = fontTahoma;
        styleTitle.fontColor = new Color(-36275201);
        styleTitle.fontSize = 48.0f;
        this.labelTitle = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_BUY_NUMBER_WINDOW_TITLE2", new Object[0]), styleTitle);
        AdaptiveLabel.AdaptiveLabelStyle styleWarn = new AdaptiveLabel.AdaptiveLabelStyle();
        styleWarn.font = fontTahoma;
        styleWarn.fontColor = Color.WHITE;
        styleWarn.fontSize = 48.0f;
        NinePatchDrawable bg = new NinePatchDrawable(atlasGai.createPatch("orange_bg"));
        bg.setTopHeight(2.0f);
        bg.setBottomHeight(2.0f);
        styleWarn.background = bg;
        this.labelWarn = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_BUY_NUMBER_WINDOW_WARN", new Object[0]), styleWarn);
        this.carNumberWidget = CarNumberWidget.newInstance();
        MoneyWidget.MoneyWidgetStyle stylePrice = MoneyWidget.MoneyWidgetStyle.newColoredDefault();
        stylePrice.fontSize = 48.0f;
        this.price = MoneyWidget.newInstance(stylePrice);
        this.buttonBuy = SRTextButton.newButton(SRTextButton.ButtonColor.GREEN, SRGame.getInstance().getString("L_BUY_NUMBER_WINDOW_BUY", new Object[0]));
        this.buttonBuy.setSoundClick(SRGame.getInstance().getSound(SRSounds.BUY));
        Table root = getRoot();
        root.add(this.labelTitle).padBottom(16.0f).colspan(2).row();
        root.add(this.labelWarn).colspan(2).padLeft(36.0f).padRight(36.0f).row();
        root.add(this.carNumberWidget).padTop(36.0f).padBottom(36.0f).center();
        root.add(this.buttonBuy).padLeft(64.0f).padTop(16.0f).row();
        root.add();
        root.add(this.price).padLeft(64.0f).left();
        addListeners();
    }

    private void addListeners() {
        this.buttonBuy.addObserver(new IObserver() { // from class: mobi.sr.game.ui.windows.gai.BuyNumberWindow.1
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && BuyNumberWindow.this.listener != null) {
                    BuyNumberWindow.this.listener.buyClicked();
                }
            }
        });
    }

    public CarNumber getCarNumber() {
        return this.carNumberWidget.getCarNumber();
    }

    public void setCarNumber(CarNumber carNumber) {
        this.carNumberWidget.setCarNumber(carNumber);
    }

    public void setPrice(Money money) {
        this.price.setPrice(money);
    }

    public void setListener(BuyNumberWindowListener listener) {
        this.listener = listener;
    }
}
