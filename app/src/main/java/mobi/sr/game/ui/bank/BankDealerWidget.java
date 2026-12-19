package mobi.sr.game.ui.bank;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.utils.Disposable;
import mobi.sr.bank.BankItem;
import mobi.sr.game.SRGame;
import mobi.sr.game.SRKeymap;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.base.NumberLabel;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.utils.observer.IObserver;

/* JADX INFO: loaded from: classes3.dex */
public class BankDealerWidget extends Container implements Disposable {
    private BankItem bankItem;
    private SRTextButton buttonBuy;
    private Image imageIconDollar;
    private Image imageIconFuel;
    private Image imageIconFullDollar;
    private AdaptiveLabel labelDiscount;
    private AdaptiveLabel labelDollar;
    private AdaptiveLabel labelEq;
    private AdaptiveLabel labelFuel;
    private AdaptiveLabel labelPlus;
    private NumberLabel labelTotalDollar;
    private BankDealerWidgetListener listener;
    private Table root;

    public interface BankDealerWidgetListener {
        void buyClicked(BankDealerWidget bankDealerWidget);
    }

    private BankDealerWidget() {
        TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        this.root = new Table();
        this.root.setFillParent(true);
        addActor(this.root);
        AdaptiveLabel.AdaptiveLabelStyle styleText = new AdaptiveLabel.AdaptiveLabelStyle();
        styleText.font = fontTahoma;
        styleText.fontColor = Color.WHITE;
        styleText.fontSize = 92.0f;
        this.imageIconDollar = new Image();
        this.imageIconDollar.setRegion(atlasCommon.findRegion("bank_icon_dollar"));
        this.labelDollar = AdaptiveLabel.newInstance(styleText);
        this.labelPlus = AdaptiveLabel.newInstance(SRKeymap.Keystroke.DIVIDER, styleText);
        AdaptiveLabel.AdaptiveLabelStyle styleDiscount = new AdaptiveLabel.AdaptiveLabelStyle();
        styleDiscount.font = fontTahoma;
        styleDiscount.fontColor = Color.WHITE;
        styleDiscount.fontSize = 64.0f;
        styleDiscount.background = new NinePatchDrawable(atlasCommon.createPatch("bank_discount_bg"));
        this.labelDiscount = AdaptiveLabel.newInstance(styleDiscount);
        this.labelDiscount.setMinPrefBg(true);
        this.labelDiscount.setAlignment(1);
        this.labelEq = AdaptiveLabel.newInstance("=", styleText);
        this.imageIconFullDollar = new Image();
        this.imageIconFullDollar.setRegion(atlasCommon.findRegion("bank_icon_dollar"));
        this.labelTotalDollar = NumberLabel.newInstance(atlasCommon, "bank_digit_green");
        this.labelFuel = AdaptiveLabel.newInstance(styleText);
        this.imageIconFuel = new Image();
        this.imageIconFuel.setRegion(atlasCommon.findRegion("bank_icon_fuel"));
        this.buttonBuy = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, "", 32.0f);
        Table t = this.root;
        t.clear();
        t.setFillParent(true);
        t.defaults().padLeft(12.0f).padRight(12.0f);
        t.add().expandX();
        t.add(this.imageIconFullDollar).padBottom(12.0f).right();
        t.add(this.labelTotalDollar).padBottom(12.0f).width(550.0f).right();
        t.add(this.buttonBuy).left();
        t.add().expandX();
        addListeners();
    }

    private void addListeners() {
        this.buttonBuy.addObserver(new IObserver() { // from class: mobi.sr.game.ui.bank.BankDealerWidget.1
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && BankDealerWidget.this.listener != null) {
                    BankDealerWidget.this.listener.buyClicked(BankDealerWidget.this);
                }
            }
        });
    }

    public static BankDealerWidget newInstance() {
        BankDealerWidget instance = new BankDealerWidget();
        return instance;
    }

    public void setBankItem(BankItem bankItem) {
        if (bankItem != null) {
            if (bankItem.isSpecial()) {
                throw new IllegalArgumentException("bankItem.isSpecial must be a false");
            }
            this.bankItem = bankItem;
            this.labelDollar.setValue(bankItem.getGold());
            this.labelDiscount.setFormatText("%d%%", Integer.valueOf(bankItem.getBonus()));
            this.labelTotalDollar.setValue(bankItem.getTotalGold());
            this.labelFuel.setFormatText(SRGame.getInstance().getString("L_BANK_DEALER_WIDGET_BONUS_FUEL", new Object[0]), Integer.valueOf(bankItem.getFuel()));
            this.buttonBuy.setText(bankItem.getPrice());
            return;
        }
        this.bankItem = null;
        this.labelDollar.setEmptyText();
        this.labelDiscount.setEmptyText();
        this.labelTotalDollar.setValue(0);
        this.labelFuel.setEmptyText();
        this.buttonBuy.setText("null");
    }

    public BankItem getBankItem() {
        return this.bankItem;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return this.root.getPrefWidth();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return this.root.getPrefHeight();
    }

    public void setListener(BankDealerWidgetListener listener) {
        this.listener = listener;
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
    }
}
