package mobi.sr.game.ui.wallet;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import mobi.square.common.net.Pack;
import mobi.square.net.GdxPackListener;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.ui.windows.OkWindow;
import mobi.sr.game.ui.windows.OkWindowBase;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.money.Money;

/* JADX INFO: loaded from: classes3.dex */
public class WalletSystemMail extends Table {
    private AdaptiveLabel labelGold;
    private AdaptiveLabel labelMoney;
    private AdaptiveLabel labelPoints;
    private AdaptiveLabel labelTournPoints;
    private AdaptiveLabel labelUid;
    private SRTextButton sendButton;
    private InputLine toUid = InputLine.newInstance();
    private InputLine money = InputLine.newInstance();
    private InputLine gold = InputLine.newInstance();
    private InputLine upgradePoints = InputLine.newInstance();
    private InputLine tournPoints = InputLine.newInstance();

    WalletSystemMail() {
        AdaptiveLabel.AdaptiveLabelStyle style = new AdaptiveLabel.AdaptiveLabelStyle(SRGame.getInstance().getFontTahoma(), Color.WHITE, 36.0f);
        this.labelUid = new AdaptiveLabel("UID", style);
        this.labelMoney = new AdaptiveLabel("Money", style);
        this.labelGold = new AdaptiveLabel("Gold", style);
        this.labelPoints = new AdaptiveLabel("Points", style);
        this.labelTournPoints = new AdaptiveLabel("Tourn", style);
        this.sendButton = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, "Send mail");
        add(this.labelUid).pad(10.0f).left();
        add(this.toUid).pad(10.0f).width(400.0f).row();
        add(this.labelMoney).pad(10.0f).left();
        add(this.money).pad(10.0f).width(400.0f).row();
        add(this.labelGold).pad(10.0f).left();
        add(this.gold).pad(10.0f).width(400.0f).row();
        add(this.labelPoints).pad(10.0f).left();
        add(this.upgradePoints).pad(10.0f).width(400.0f).row();
        add(this.labelTournPoints).pad(10.0f).left();
        add(this.tournPoints).pad(10.0f).width(400.0f).row();
        add(this.sendButton).pad(10.0f).colspan(2).center();
        this.sendButton.addObserver(new IObserver() { // from class: mobi.sr.game.ui.wallet.WalletSystemMail.1
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1) {
                    WalletSystemMail.this.sendMail();
                }
            }
        });
        pack();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void sendMail() {
        if (this.toUid.getText() != null && !this.toUid.getText().isEmpty()) {
            try {
                long userId = Long.valueOf(this.toUid.getText()).longValue();
                if (userId <= 0) {
                    showWindow("Uid <= 0");
                    return;
                }
                int toMoney = 0;
                int toGold = 0;
                int toPoints = 0;
                int toTournPoints = 0;
                if (!this.money.getText().isEmpty()) {
                    try {
                        toMoney = Integer.valueOf(this.money.getText()).intValue();
                    } catch (Exception e) {
                        showWindow("Invalid money");
                        return;
                    }
                }
                if (!this.gold.getText().isEmpty()) {
                    try {
                        toGold = Integer.valueOf(this.gold.getText()).intValue();
                    } catch (Exception e2) {
                        showWindow("Invalid gold");
                        return;
                    }
                }
                if (!this.upgradePoints.getText().isEmpty()) {
                    try {
                        toPoints = Integer.valueOf(this.upgradePoints.getText()).intValue();
                    } catch (Exception e3) {
                        showWindow("Invalid points");
                        return;
                    }
                }
                if (!this.tournPoints.getText().isEmpty()) {
                    try {
                        toTournPoints = Integer.valueOf(this.tournPoints.getText()).intValue();
                    } catch (Exception e4) {
                        showWindow("Invalid points");
                        return;
                    }
                }
                Money.MoneyBuilder builder = Money.newBuilder();
                builder.setMoney(toMoney);
                builder.setGold(toGold);
                builder.setUpgradePoints(toPoints);
                builder.setTournamentPoints(toTournPoints);
                SRGame.getInstance().getController().sendSystemMail(userId, builder.build(), new GdxPackListener() { // from class: mobi.sr.game.ui.wallet.WalletSystemMail.2
                    @Override // mobi.square.net.IGdxPackListener
                    public void onReceive(Pack pack) {
                        WalletSystemMail.this.clearInputs();
                        if (pack.isError()) {
                            WalletSystemMail.this.showWindow("Send mail ERROR");
                        } else {
                            WalletSystemMail.this.showWindow("Mail sended");
                        }
                    }
                });
            } catch (Exception e5) {
                showWindow("Invalid uid");
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showWindow(String text) {
        final OkWindow okWindow = new OkWindow("", text);
        getStage().addActor(okWindow);
        okWindow.setListener(new OkWindowBase.OkWindowListener() { // from class: mobi.sr.game.ui.wallet.WalletSystemMail.3
            @Override // mobi.sr.game.ui.windows.OkWindowBase.OkWindowListener
            public void okClicked() {
                okWindow.hide();
            }

            @Override // mobi.sr.game.ui.windows.WindowBase.WindowBaseListener
            public void closeClicked() {
                okWindow.hide();
            }
        });
        okWindow.setAutoRemove(true);
        okWindow.setVisible(false);
        okWindow.show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void clearInputs() {
        this.toUid.setText("");
        this.money.setText("");
        this.gold.setText("");
        this.upgradePoints.setText("");
        if (getStage() != null) {
            getStage().unfocusAll();
            Gdx.input.setOnscreenKeyboardVisible(false);
        }
    }
}
