package mobi.sr.game.ui.wallet;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import java.util.List;
import mobi.square.common.exception.GameException;
import mobi.sr.common.enums.UserType;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.SRScrollPane;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.ui.menu.MenuTitle;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.money.Transaction;
import mobi.sr.logic.money.Wallet;

/* JADX INFO: loaded from: classes3.dex */
public class WalletList extends Container implements Disposable {
    private SRTextButton lastTransactions;
    private WalletListListener listener;
    private MenuTitle menuTitle;
    private SRTextButton nextTransactions;
    private SRScrollPane pane;
    private SRTextButton transactionFilter;
    private Array<WalletTransactionWidget> walletItemWidgets;
    private Long lastTransactionId = null;
    private Long firstTransactionId = 0L;
    private boolean onlyGold = false;
    private Table root = new Table();

    interface WalletListListener {
        void loadNextTransactions(Long l);
    }

    private WalletList() {
        Table t = new Table() { // from class: mobi.sr.game.ui.wallet.WalletList.1
            @Override // com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.utils.Cullable
            public void setCullingArea(Rectangle cullingArea) {
                super.setCullingArea(cullingArea);
                WalletList.this.root.setCullingArea(cullingArea);
            }
        };
        t.add(this.root).growX().expand().padTop(24.0f).top();
        this.pane = new SRScrollPane(t);
        this.pane.setFillParent(true);
        addActor(this.pane);
        this.menuTitle = MenuTitle.newInstance(MenuTitle.MenuTitleColor.LIGHT_GREEN, SRGame.getInstance().getString("L_WALLET_LIST", new Object[0]));
        this.walletItemWidgets = new Array<>();
        this.nextTransactions = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, SRGame.getInstance().getString("L_NEXT_WALLET_LIST", new Object[0]));
        this.nextTransactions.addObserver(new IObserver() { // from class: mobi.sr.game.ui.wallet.WalletList.2
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && WalletList.this.listener != null) {
                    WalletList.this.listener.loadNextTransactions(WalletList.this.lastTransactionId);
                }
            }
        });
        this.lastTransactions = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, SRGame.getInstance().getString("L_LAST_WALLET_LIST", new Object[0]));
        this.lastTransactions.addObserver(new IObserver() { // from class: mobi.sr.game.ui.wallet.WalletList.3
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && WalletList.this.listener != null) {
                    WalletList.this.listener.loadNextTransactions(WalletList.this.firstTransactionId);
                }
            }
        });
        this.transactionFilter = SRTextButton.newSmallButton(SRTextButton.ButtonColor.YELLOW, "$");
        this.transactionFilter.addObserver(new IObserver() { // from class: mobi.sr.game.ui.wallet.WalletList.4
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && WalletList.this.listener != null) {
                    WalletList.this.onlyGold = WalletList.this.onlyGold ? false : true;
                }
            }
        });
    }

    public static WalletList newInstance() {
        WalletList instance = new WalletList();
        return instance;
    }

    public void updateWallet(Wallet wallet) {
        clearList();
        if (wallet != null) {
            this.root.add(this.menuTitle).expandX().fill(0.6f, 1.0f).row();
            List<Transaction> items = wallet.getCommonLog();
            this.firstTransactionId = 0L;
            for (Transaction transaction : items) {
                this.lastTransactionId = Long.valueOf(transaction.getId());
                this.firstTransactionId = Long.valueOf(Math.max(this.firstTransactionId.longValue(), this.lastTransactionId.longValue()));
                if (this.onlyGold) {
                    try {
                        int gold = transaction.getMoneyDelta().getGold();
                        if (gold != 0) {
                        }
                    } catch (GameException e) {
                    }
                }
                WalletTransactionWidget widget = new WalletTransactionWidget(wallet.getId(), transaction);
                this.walletItemWidgets.add(widget);
                this.root.add(widget).growX().pad(10.0f).padBottom(0.0f).row();
            }
            this.firstTransactionId = Long.valueOf(this.firstTransactionId.longValue() + 50);
            Table t = new Table();
            t.add(this.lastTransactions).padRight(5.0f);
            t.add(this.nextTransactions).padLeft(5.0f);
            if (SRGame.getInstance().getUser().getInfo().getType() == UserType.ADMIN) {
                t.add(this.transactionFilter).padLeft(5.0f);
            }
            this.root.add(t).center().pad(20.0f);
        }
    }

    private void clearList() {
        this.root.clear();
        for (WalletTransactionWidget widget : this.walletItemWidgets) {
            widget.dispose();
        }
        this.walletItemWidgets.clear();
    }

    public void setListener(WalletListListener listener) {
        this.listener = listener;
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        clearList();
    }
}
