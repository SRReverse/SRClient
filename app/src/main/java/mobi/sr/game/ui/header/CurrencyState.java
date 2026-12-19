package mobi.sr.game.ui.header;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import mobi.sr.game.ColorSchema;
import mobi.sr.game.SRGame;
import mobi.sr.game.logic.events.HeaderEvents;
import mobi.sr.game.logic.events.UpdateUserEvent;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.money.Money;
import mobi.sr.logic.user.User;
import net.engio.mbassy.listener.Handler;

/* JADX INFO: loaded from: classes.dex */
public class CurrencyState extends Table {
    private BackButton backButton;
    Cell<BackButton> backCell;
    private BankButton bankButton;
    Cell<BankButton> bankCell;
    private Table currencyTable;
    private GarageButton garageButton;
    Cell<GarageButton> garageCell;
    private CurrencyButton gold;
    private Listener listener;
    private CurrencyButton money;
    private CurrencyButton tournament;
    private CurrencyButton upgrade;

    /* JADX INFO: loaded from: classes3.dex */
    public interface Listener {
        void clicked();
    }

    public CurrencyState() {
        TextureAtlas common = SRGame.getInstance().getAtlasCommon();
        this.tournament = CurrencyButton.newInstance(common, "icon_tournament_points_active");
        this.upgrade = CurrencyButton.newInstance(common, "icon_upgrade_points_active");
        this.gold = CurrencyButton.newInstance(common, "icon_dollar_active");
        this.money = CurrencyButton.newInstance(common, "icon_money_active");
        this.tournament.setTextColor(ColorSchema.TOURNAMENT_POINTS_COLOR);
        this.upgrade.setTextColor(ColorSchema.UPGRADE_POINTS_COLOR);
        this.upgrade.showCorner(false);
        this.gold.setTextColor(ColorSchema.GOLD_COLOR);
        this.gold.showCorner(false);
        this.money.setTextColor(ColorSchema.MONEY_COLOR);
        this.money.showCorner(false);
        this.currencyTable = new Table();
        this.currencyTable.defaults().uniformX();
        this.currencyTable.add(this.tournament).grow();
        this.currencyTable.add(this.upgrade).grow();
        this.currencyTable.add(this.gold).grow();
        this.currencyTable.add(this.money).grow();
        this.backButton = BackButton.newInstance(common);
        this.garageButton = GarageButton.newInstance(common);
        this.bankButton = BankButton.newInstance(common);
        this.backCell = add(this.backButton);
        this.garageCell = add(this.garageButton);
        add(this.currencyTable).grow();
        this.bankCell = add(this.bankButton);
        setListeners();
    }

    private void setListeners() {
        this.tournament.addObserver(new IObserver() { // from class: mobi.sr.game.ui.header.CurrencyState.1
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (CurrencyState.this.listener != null && event == 1) {
                    CurrencyState.this.listener.clicked();
                }
            }
        });
        this.upgrade.addObserver(new IObserver() { // from class: mobi.sr.game.ui.header.CurrencyState.2
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (CurrencyState.this.listener != null && event == 1) {
                    CurrencyState.this.listener.clicked();
                }
            }
        });
        this.gold.addObserver(new IObserver() { // from class: mobi.sr.game.ui.header.CurrencyState.3
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (CurrencyState.this.listener != null && event == 1) {
                    CurrencyState.this.listener.clicked();
                }
            }
        });
        this.money.addObserver(new IObserver() { // from class: mobi.sr.game.ui.header.CurrencyState.4
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (CurrencyState.this.listener != null && event == 1) {
                    CurrencyState.this.listener.clicked();
                }
            }
        });
        this.bankButton.addObserver(new IObserver() { // from class: mobi.sr.game.ui.header.CurrencyState.5
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1) {
                    SRGame.getInstance().getGlobalBus().post(new HeaderEvents.BankEvent()).now();
                }
            }
        });
        this.backButton.addObserver(new IObserver() { // from class: mobi.sr.game.ui.header.CurrencyState.6
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && CurrencyState.this.backButton.isShown()) {
                    SRGame.getInstance().getGlobalBus().post(new HeaderEvents.BackEvent()).now();
                }
            }
        });
        this.garageButton.addObserver(new IObserver() { // from class: mobi.sr.game.ui.header.CurrencyState.7
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && CurrencyState.this.garageButton.isShown()) {
                    SRGame.getInstance().getGlobalBus().post(new HeaderEvents.GarageEvent()).now();
                }
            }
        });
    }

    public void updateState() {
        User user = SRGame.getInstance().getUser();
        Money money = user.getMoney();
        this.tournament.setValue(money.getTournamentPoints());
        this.upgrade.setValue(money.getUpgradePoints());
        this.gold.setValue(money.getGold());
        this.money.setValue(money.getMoney());
    }

    public void hideAllButtons() {
        this.backButton.remove();
        this.garageButton.remove();
        this.bankButton.remove();
    }

    public void showButton(HeaderButtonType buttonType) {
        switch (buttonType) {
            case BACK:
                this.backCell.setActor(this.backButton);
                break;
            case GARAGE:
                this.garageCell.setActor(this.garageButton);
                break;
            case BANK:
                this.bankCell.setActor(this.bankButton);
                break;
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Actor
    public float getHeight() {
        return 94.0f;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Table, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return 94.0f;
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    @Handler
    public void onUserUpdateEvent(UpdateUserEvent event) {
        User user = event.getUser();
        if (user != null) {
            Money money = user.getMoney();
            this.tournament.setValue(money.getTournamentPoints());
            this.upgrade.setValue(money.getUpgradePoints());
            this.gold.setValue(money.getGold());
            this.money.setValue(money.getMoney());
            return;
        }
        this.tournament.setValue(0);
        this.upgrade.setValue(0);
        this.gold.setValue(0);
        this.money.setValue(0);
    }
}
