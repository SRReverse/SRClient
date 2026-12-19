package mobi.sr.game.ui.wallet;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Disposable;
import java.text.DateFormat;
import java.util.Date;
import mobi.square.common.exception.GameException;
import mobi.sr.game.SRGame;
import mobi.sr.game.SRKeymap;
import mobi.sr.game.ui.MoneyWidget;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Image;
import mobi.sr.logic.money.Money;
import mobi.sr.logic.money.Transaction;

/* JADX INFO: loaded from: classes3.dex */
class WalletTransactionWidget extends Table implements Disposable {
    private MoneyWidget after;
    private AdaptiveLabel balance;
    private MoneyWidget before;
    private AdaptiveLabel date;
    private AdaptiveLabel desc;
    private MoneyWidget price;
    private AdaptiveLabel type;

    WalletTransactionWidget(long uid, Transaction transaction) {
        TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
        Image background = new Image();
        background.setFillParent(true);
        addActor(background);
        AdaptiveLabel.AdaptiveLabelStyle style = new AdaptiveLabel.AdaptiveLabelStyle();
        style.fontSize = 26.0f;
        style.font = SRGame.getInstance().getFontTahoma();
        AdaptiveLabel.AdaptiveLabelStyle gray = new AdaptiveLabel.AdaptiveLabelStyle();
        gray.fontSize = 26.0f;
        gray.font = SRGame.getInstance().getFontTahoma();
        gray.fontColor = Color.LIGHT_GRAY;
        this.type = AdaptiveLabel.newInstance(style);
        Table top = new Table();
        switch (transaction.getType()) {
            case NONE:
                background.setDrawable(new TextureRegionDrawable(atlasCommon.findRegion("transaction_red")));
                break;
            case AWARD:
            case SELL:
            case QUEST:
                background.setDrawable(new TextureRegionDrawable(atlasCommon.findRegion("transaction_green")));
                this.type.setText(SRKeymap.Keystroke.DIVIDER);
                break;
            case MAIL:
            case LEVEL:
                background.setDrawable(new TextureRegionDrawable(atlasCommon.findRegion("transaction_green")));
                break;
            case BUY:
                background.setDrawable(new TextureRegionDrawable(atlasCommon.findRegion("transaction_red")));
                break;
            case BANK:
                background.setDrawable(new TextureRegionDrawable(atlasCommon.findRegion("transaction_blue")));
                this.type.setText(SRKeymap.Keystroke.DIVIDER);
                break;
            case EXCHANGE:
                background.setDrawable(new TextureRegionDrawable(atlasCommon.findRegion("transaction_yellow")));
                this.type.setText("<->");
                break;
        }
        this.date = AdaptiveLabel.newInstance(gray);
        Date dateTime = new Date(transaction.getTime());
        this.date.setText(DateFormat.getInstance().format(dateTime));
        top.add(this.date).padRight(30.0f);
        this.desc = AdaptiveLabel.newInstance(style);
        this.desc.setText(uid + "-" + transaction.getId() + ". " + TransactionDescriptionFactory.getDescription(transaction));
        top.add(this.desc).growX();
        this.balance = AdaptiveLabel.newInstance(gray);
        this.balance.setText(SRGame.getInstance().getString("L_WALLET_BALANCE", new Object[0]));
        add(top).pad(10.0f).padLeft(20.0f).padRight(20.0f).growX().row();
        Table bottom = new Table();
        this.before = MoneyWidget.newInstance(MoneyWidget.MoneyWidgetStyle.newColoredFlatDefault(), true);
        this.before.setPrice(transaction.getMoneyBefore());
        bottom.add(this.before);
        this.price = MoneyWidget.newInstance(MoneyWidget.MoneyWidgetStyle.newColoredFlatDefault(), true);
        try {
            this.price.setPrice(transaction.getMoneyDelta());
        } catch (GameException e) {
            this.price.setPrice(Money.EMPTY);
        }
        bottom.add().growX();
        bottom.add(this.type).padRight(5.0f);
        bottom.add(this.price);
        bottom.add().growX();
        this.after = MoneyWidget.newInstance(MoneyWidget.MoneyWidgetStyle.newColoredFlatDefault(), true);
        this.after.setPrice(transaction.getMoneyAfter());
        bottom.add(this.after);
        add(bottom).padLeft(20.0f).padRight(20.0f).padBottom(10.0f).growX();
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
    }
}
