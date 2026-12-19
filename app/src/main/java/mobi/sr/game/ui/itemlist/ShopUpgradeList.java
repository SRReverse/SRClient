package mobi.sr.game.ui.itemlist;

import com.badlogic.gdx.Gdx;
import java.util.ArrayList;
import java.util.List;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.UpgradePrice;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.upgrades.Upgrade;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;

/* JADX INFO: loaded from: classes3.dex */
public class ShopUpgradeList extends ShopItemListBase {
    private UpgradeListShopListener listener;
    private static final String TAG = ShopUpgradeList.class.getSimpleName();
    private UpgradeSlotType slotType = UpgradeSlotType.NONE;
    private List<UpgradePrice> upgradeWidgets = new ArrayList();
    private boolean needsUpdateCompatible = true;

    public interface UpgradeListShopListener extends ShopItemListBase.ShopItemListBaseListener {
    }

    public static ShopUpgradeList newInstance() {
        ShopUpgradeList instance = new ShopUpgradeList();
        return instance;
    }

    @Override // mobi.sr.game.ui.base.Container, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        super.act(delta);
        if (this.needsUpdateCompatible) {
            this.needsUpdateCompatible = false;
            updateCompatible();
        }
    }

    public void clearUpgradeWidgets() {
        getTableList().clear();
        this.needsUpdateCompatible = true;
    }

    public void addUpgradeWidget(UpgradePrice widget) {
        getTableList().add(widget);
        this.needsUpdateCompatible = true;
    }

    public void setUpgrades(List<? extends Upgrade> list, UpgradeSlotType slotType) {
        clearUpgradeWidgets();
        this.slotType = slotType;
        this.upgradeWidgets.clear();
        for (Upgrade upgrade : list) {
            UpgradePrice slotPrice = UpgradePrice.newInstance(upgrade);
            slotPrice.setUpOnly(true);
            addUpgradeWidget(slotPrice);
            this.upgradeWidgets.add(slotPrice);
        }
        this.needsUpdateCompatible = true;
    }

    public List<UpgradePrice> getUpgradeWidgets() {
        return this.upgradeWidgets;
    }

    public void setListener(UpgradeListShopListener listener) {
        super.setListener((ShopItemListBase.ShopItemListBaseListener) listener);
        this.listener = listener;
    }

    @Override // mobi.sr.game.ui.itemlist.ShopItemListBase, mobi.sr.game.ui.base.Container, mobi.sr.game.ui.base.IUpdatableWidget
    public void updateWidget() {
        Gdx.app.debug(TAG, "updateWidget");
        super.updateWidget();
        this.needsUpdateCompatible = true;
    }

    private void updateCompatible() {
        UserCar userCar = SRGame.getInstance().getUser().getGarage().getCurrentCar();
        int userLevel = SRGame.getInstance().getUser().getLevel();
        for (UpgradePrice upgradePrice : this.upgradeWidgets) {
            upgradePrice.hideReason();
            if (userCar != null) {
                if (userLevel < upgradePrice.getUpgrade().getLevel()) {
                    upgradePrice.setCompatible(false);
                    upgradePrice.setReason(String.format(SRGame.getInstance().getString("L_REQ_LEVEL", new Object[0]), Integer.valueOf(upgradePrice.getUpgrade().getLevel())));
                } else if (upgradePrice.getUpgrade().checkUpgrade(userCar, this.slotType)) {
                    upgradePrice.setCompatible(true);
                } else {
                    upgradePrice.setCompatible(false);
                    upgradePrice.setReason(SRGame.getInstance().getString("L_UPGRADE_CANT_BE_INSTALLED", new Object[0]));
                }
            } else {
                upgradePrice.setCompatible(true);
            }
        }
    }
}
