package mobi.sr.game.ui.itemlist.sorter;

import mobi.sr.game.SRGame;
import mobi.sr.logic.car.upgrades.UpgradeType;

/* JADX INFO: loaded from: classes3.dex */
public class UpgradeSortButton extends SortButton {
    private UpgradeType upgradeType;

    protected UpgradeSortButton(UpgradeType upgradeType, String text, int id, SortButton.SortButtonListener listener) {
        super(text, id, listener);
        this.upgradeType = upgradeType;
        getLabel().setWrap(true);
        getLabelCell().growX();
    }

    public static UpgradeSortButton newInstance(UpgradeType upgradeType, int id, SortButton.SortButtonListener listener) {
        String text = SRGame.getInstance().getString("L_UPGRADE_TYPE_".concat(upgradeType.name()), new Object[0]);
        UpgradeSortButton instance = new UpgradeSortButton(upgradeType, text, id, listener);
        return instance;
    }

    public UpgradeType getUpgradeType() {
        return this.upgradeType;
    }
}
