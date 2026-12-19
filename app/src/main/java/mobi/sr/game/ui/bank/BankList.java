package mobi.sr.game.ui.bank;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import java.util.List;
import mobi.sr.bank.Bank;
import mobi.sr.bank.BankItem;
import mobi.sr.bank.ExchangeItem;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.SRScrollPane;
import mobi.sr.game.ui.menu.MenuTitle;
import mobi.sr.logic.user.TimersAndCounters;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class BankList extends Container implements Disposable {
    private Bank bank;
    private Array<BankDealerWidget> bankDealerWidgets;
    private Array<BankExchangeWidget> bankExchangeWidgets;
    private Array<BankHotSaleWidget> bankHotSaleWidgets;
    private BankListListener listener;
    private MenuTitle menuTitleDealer;
    private MenuTitle menuTitleExchange;
    private MenuTitle menuTitleHotSale;
    private SRScrollPane pane;
    private Table tableDealer;
    private Table tableExchange;
    private Table tableHotSale;
    private static final String TAG = BankList.class.getSimpleName();
    private final BankHotSaleWidget.BankHotSaleWidgetListener bankHotSaleWidgetListener = new BankHotSaleWidget.BankHotSaleWidgetListener() { // from class: mobi.sr.game.ui.bank.BankList.1
        @Override // mobi.sr.game.ui.bank.BankHotSaleWidget.BankHotSaleWidgetListener
        public void buyClicked(BankHotSaleWidget sender) {
            if (BankList.this.listener != null) {
                BankList.this.listener.buyClicked(sender.getBankItem());
            }
        }

        @Override // mobi.sr.game.ui.bank.BankHotSaleWidget.BankHotSaleWidgetListener
        public void timeOver(BankHotSaleWidget sender) {
            BankList.this.maket();
        }
    };
    private final BankDealerWidget.BankDealerWidgetListener bankDealerWidgetListener = new BankDealerWidget.BankDealerWidgetListener() { // from class: mobi.sr.game.ui.bank.BankList.2
        @Override // mobi.sr.game.ui.bank.BankDealerWidget.BankDealerWidgetListener
        public void buyClicked(BankDealerWidget sender) {
            if (BankList.this.listener != null) {
                BankList.this.listener.buyClicked(sender.getBankItem());
            }
        }
    };
    private final BankExchangeWidget.BankExchangeWidgetListener bankExchangeWidgetListener = new BankExchangeWidget.BankExchangeWidgetListener() { // from class: mobi.sr.game.ui.bank.BankList.3
        @Override // mobi.sr.game.ui.bank.BankExchangeWidget.BankExchangeWidgetListener
        public void buyClicked(BankExchangeWidget sender) {
            if (BankList.this.listener != null) {
                BankList.this.listener.exchangeClicked(sender.getExchangeItem());
            }
        }
    };
    private Table root = new Table();

    public interface BankListListener {
        void buyClicked(BankItem bankItem);

        void exchangeClicked(ExchangeItem exchangeItem);
    }

    private BankList() {
        Table t = new Table() { // from class: mobi.sr.game.ui.bank.BankList.4
            @Override // com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.utils.Cullable
            public void setCullingArea(Rectangle cullingArea) {
                super.setCullingArea(cullingArea);
                BankList.this.root.setCullingArea(cullingArea);
            }
        };
        t.add(this.root).growX().expand().padTop(24.0f).top();
        this.pane = new SRScrollPane(t);
        this.pane.setFillParent(true);
        addActor(this.pane);
        this.menuTitleHotSale = MenuTitle.newInstance(MenuTitle.MenuTitleColor.LIGHT_GREEN, SRGame.getInstance().getString("L_BANK_LIST_HOT_SALE", new Object[0]));
        this.tableHotSale = new Table();
        this.bankHotSaleWidgets = new Array<>();
        this.menuTitleDealer = MenuTitle.newInstance(MenuTitle.MenuTitleColor.LIGHT_GREEN, SRGame.getInstance().getString("L_BANK_LIST_DEALER", new Object[0]));
        this.tableDealer = new Table();
        this.bankDealerWidgets = new Array<>();
        this.menuTitleExchange = MenuTitle.newInstance(MenuTitle.MenuTitleColor.LIGHT_GREEN, SRGame.getInstance().getString("L_BANK_LIST_EXCHANGE", new Object[0]));
        this.tableExchange = new Table();
        this.bankExchangeWidgets = new Array<>();
    }

    public static BankList newInstance() {
        BankList instance = new BankList();
        return instance;
    }

    private void clearList() {
        this.root.clear();
        this.tableHotSale.clear();
        for (BankHotSaleWidget widget : this.bankHotSaleWidgets) {
            widget.dispose();
        }
        this.bankHotSaleWidgets.clear();
        this.tableDealer.clear();
        for (BankDealerWidget widget2 : this.bankDealerWidgets) {
            widget2.dispose();
        }
        this.bankDealerWidgets.clear();
        this.tableExchange.clear();
        for (BankExchangeWidget widget3 : this.bankExchangeWidgets) {
            widget3.dispose();
        }
        this.bankExchangeWidgets.clear();
    }

    public Bank getBank() {
        return this.bank;
    }

    public void setBank(Bank bank) {
        this.bank = bank;
        maket();
    }

    public void updateExchangeBlock() {
        String message;
        User user = SRGame.getInstance().getUser();
        if (user.getTimersAndCounters().isCounterAvailable(TimersAndCounters.TimerType.EXCHANGE)) {
            message = SRGame.getInstance().getString("L_EXCHANGE_DESC", new Object[0]);
        } else {
            message = SRGame.getInstance().getString("L_EXCHANGE_MAX_DESC", new Object[0]);
        }
        this.menuTitleExchange.setText(message);
        for (BankExchangeWidget widget : this.bankExchangeWidgets) {
            widget.update(user.getTimersAndCounters().isCounterAvailable(TimersAndCounters.TimerType.EXCHANGE));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void maket() {
        Gdx.app.debug(TAG, "maket");
        clearList();
        if (this.bank != null) {
            List<BankItem> items = this.bank.getItems();
            boolean isContainsSpecial = false;
            for (BankItem bankItem : items) {
                if (bankItem.isSpecial() && bankItem.isActive()) {
                    isContainsSpecial = true;
                    break;
                }
            }
            if (isContainsSpecial) {
                this.tableHotSale.clear();
                Table line = null;
                this.root.add(this.menuTitleHotSale).expandX().fill(0.6f, 1.0f).row();
                for (BankItem bankItem2 : items) {
                    if (bankItem2.isSpecial() && bankItem2.isActive()) {
                        if (line == null) {
                            line = new Table();
                            line.defaults().pad(16.0f);
                        }
                        BankHotSaleWidget widget = BankHotSaleWidget.newInstance();
                        widget.setBankItem(bankItem2);
                        widget.setListener(this.bankHotSaleWidgetListener);
                        this.bankHotSaleWidgets.add(widget);
                        Cell<?> cell = line.add(widget);
                        if (cell.getColumn() == 2) {
                            this.tableHotSale.add(line).row();
                            line = null;
                        }
                    }
                }
                if (line != null) {
                    this.tableHotSale.add(line).row();
                }
            }
            this.root.add(this.tableHotSale).growX().row();
            this.root.add(this.menuTitleDealer).expandX().fill(0.6f, 1.0f).row();
            int size = items.size();
            for (int i = 0; i < size; i++) {
                BankItem bankItem3 = items.get(i);
                if (!bankItem3.isSpecial()) {
                    BankDealerWidget widget2 = BankDealerWidget.newInstance();
                    widget2.setBankItem(bankItem3);
                    widget2.setListener(this.bankDealerWidgetListener);
                    this.bankDealerWidgets.add(widget2);
                    this.tableDealer.add(widget2).padTop(8.0f).padBottom(8.0f).growX().row();
                }
            }
            this.root.add(this.tableDealer).growX().row();
            List<ExchangeItem> exchangeItems = this.bank.getExchaneItems();
            this.root.add(this.menuTitleExchange).expandX().fill(0.6f, 1.0f).row();
            int size2 = exchangeItems.size();
            for (int i2 = 0; i2 < size2; i2++) {
                ExchangeItem exchangeItem = exchangeItems.get(i2);
                BankExchangeWidget widget3 = BankExchangeWidget.newInstance();
                widget3.setExchangeItem(exchangeItem);
                widget3.setListener(this.bankExchangeWidgetListener);
                this.bankExchangeWidgets.add(widget3);
                this.tableExchange.add(widget3).padTop(8.0f).padBottom(8.0f).growX().row();
            }
            this.root.add(this.tableExchange).growX().row();
            updateExchangeBlock();
        }
    }

    public void setListener(BankListListener listener) {
        this.listener = listener;
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        clearList();
    }
}
