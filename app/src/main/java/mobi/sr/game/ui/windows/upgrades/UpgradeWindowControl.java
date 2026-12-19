package mobi.sr.game.ui.windows.upgrades;

import com.badlogic.gdx.scenes.scene2d.ui.Table;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.car.upgrades.CarUpgrade;
import mobi.sr.logic.items.wrappers.Blueprint;

/* JADX INFO: loaded from: classes3.dex */
public class UpgradeWindowControl extends Table {
    private Blueprint blueprint;
    private Listener listener;
    private CarUpgrade upgrade;
    private boolean isCanUpgrade = false;
    private SRTextButton upgradeButton = SRTextButton.newButton(SRTextButton.ButtonColor.GREEN, SRGame.getInstance().getString("L_UPGRADE_ITEM_GO", new Object[0]));
    private SRTextButton shopButton = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, SRGame.getInstance().getString("L_BLUEPRINT_SHOP_GO", new Object[0]));
    private SRTextButton upgradeButtonYellow = SRTextButton.newSmallButton(SRTextButton.ButtonColor.YELLOW, SRGame.getInstance().getString("L_UPGRADE_ITEM_INFO", new Object[0]), 24.0f);

    interface Listener {
        void shopClicked(Blueprint blueprint);

        void upgradeClicked(CarUpgrade carUpgrade);
    }

    UpgradeWindowControl() {
        this.upgradeButtonYellow.addObserver(new IObserver() { // from class: mobi.sr.game.ui.windows.upgrades.UpgradeWindowControl.1
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && UpgradeWindowControl.this.listener != null && UpgradeWindowControl.this.upgrade != null) {
                    UpgradeWindowControl.this.listener.upgradeClicked(UpgradeWindowControl.this.upgrade);
                }
            }
        });
        this.upgradeButton.addObserver(new IObserver() { // from class: mobi.sr.game.ui.windows.upgrades.UpgradeWindowControl.2
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && UpgradeWindowControl.this.listener != null && UpgradeWindowControl.this.upgrade != null) {
                    UpgradeWindowControl.this.listener.upgradeClicked(UpgradeWindowControl.this.upgrade);
                }
            }
        });
        this.shopButton.addObserver(new IObserver() { // from class: mobi.sr.game.ui.windows.upgrades.UpgradeWindowControl.3
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && UpgradeWindowControl.this.listener != null && UpgradeWindowControl.this.blueprint != null) {
                    UpgradeWindowControl.this.listener.shopClicked(UpgradeWindowControl.this.blueprint);
                }
            }
        });
    }

    void update(CarUpgrade upgrade, Blueprint blueprint) {
        this.upgrade = upgrade;
        this.blueprint = blueprint;
        clear();
        if (blueprint.getCount() >= blueprint.getTotalCount()) {
            add(this.upgradeButton);
            this.isCanUpgrade = true;
        } else {
            add(this.upgradeButtonYellow);
            add(this.shopButton);
            this.isCanUpgrade = false;
        }
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public boolean isCanUpgrade() {
        return this.isCanUpgrade;
    }
}
