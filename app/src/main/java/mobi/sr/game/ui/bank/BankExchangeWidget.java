package mobi.sr.game.ui.bank;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Disposable;
import mobi.sr.bank.ExchangeItem;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.MoneyWidgetNumeric;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.money.Money;

/* JADX INFO: loaded from: classes3.dex */
public class BankExchangeWidget extends Container implements Disposable {
    private Image arrow;
    private SRTextButton buttonBuy;
    private ExchangeItem exchangeItem;
    private MoneyWidgetNumeric fromMoney;
    private BankExchangeWidgetListener listener;
    private MoneyWidgetNumeric toMoney;
    private Table root = new Table();

    public interface BankExchangeWidgetListener {
        void buyClicked(BankExchangeWidget bankExchangeWidget);
    }

    private BankExchangeWidget() {
        this.root.setFillParent(true);
        addActor(this.root);
        TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
        this.arrow = new Image();
        this.arrow.setRegion(atlasCommon.findRegion("arrow_b"));
        this.buttonBuy = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, SRGame.getInstance().getString("L_EXCHANGE", new Object[0]), 32.0f);
        this.fromMoney = MoneyWidgetNumeric.newInstance();
        this.toMoney = MoneyWidgetNumeric.newInstance();
        Table t = this.root;
        t.clear();
        t.setFillParent(true);
        t.defaults().padLeft(12.0f).padRight(12.0f);
        t.add().expandX();
        t.add(this.fromMoney).padBottom(12.0f).width(450.0f).left();
        t.add(this.arrow).padLeft(20.0f).padRight(20.0f).center();
        t.add(this.toMoney).padBottom(12.0f).width(450.0f).right();
        t.add(this.buttonBuy).left();
        t.add().expandX();
        addListeners();
    }

    public void update(boolean active) {
        this.buttonBuy.setDisabled(!active);
    }

    private void addListeners() {
        this.buttonBuy.addObserver(new IObserver() { // from class: mobi.sr.game.ui.bank.BankExchangeWidget.1
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && BankExchangeWidget.this.listener != null) {
                    BankExchangeWidget.this.listener.buyClicked(BankExchangeWidget.this);
                }
            }
        });
    }

    public static BankExchangeWidget newInstance() {
        BankExchangeWidget instance = new BankExchangeWidget();
        return instance;
    }

    public void setExchangeItem(ExchangeItem exchangeItem) {
        if (exchangeItem != null) {
            this.exchangeItem = exchangeItem;
            this.fromMoney.setPrice(exchangeItem.getFromMoney());
            this.toMoney.setPrice(exchangeItem.getToMoney());
        } else {
            this.exchangeItem = null;
            this.fromMoney.setPrice(Money.EMPTY);
            this.toMoney.setPrice(Money.EMPTY);
        }
    }

    public ExchangeItem getExchangeItem() {
        return this.exchangeItem;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return this.root.getPrefWidth();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return this.root.getPrefHeight();
    }

    public void setListener(BankExchangeWidgetListener listener) {
        this.listener = listener;
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
    }
}
