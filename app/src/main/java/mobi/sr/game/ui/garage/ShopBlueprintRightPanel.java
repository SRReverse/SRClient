package mobi.sr.game.ui.garage;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.BackgroundTable;
import mobi.sr.game.ui.itemlist.sorter.UpgradeTypeVerticalSorter;
import mobi.sr.logic.car.upgrades.UpgradeType;

/* JADX INFO: loaded from: classes3.dex */
public class ShopBlueprintRightPanel extends BackgroundTable {
    private UpgradeTypeVerticalSorter upgradeTypeVerticalSorter;

    private ShopBlueprintRightPanel() {
        TextureAtlas atlasGarage = SRGame.getInstance().getAtlas("atlas/Garage.pack");
        setPatch(atlasGarage.createPatch("all_right_panel_bg_blue"));
        this.upgradeTypeVerticalSorter = UpgradeTypeVerticalSorter.newInstance();
        Table root = getRoot();
        root.add(this.upgradeTypeVerticalSorter).grow();
    }

    public static ShopBlueprintRightPanel newInstance() {
        ShopBlueprintRightPanel instance = new ShopBlueprintRightPanel();
        return instance;
    }

    public boolean isAllChecked() {
        return this.upgradeTypeVerticalSorter.isAllChecked();
    }

    public void setAllChecked() {
        this.upgradeTypeVerticalSorter.setAllChecked();
    }

    public boolean isUpgradeChecked() {
        return this.upgradeTypeVerticalSorter.isUpgradeChecked();
    }

    public void setUpgradeChecked(UpgradeType upgradeType) {
        this.upgradeTypeVerticalSorter.setUpgradeChecked(upgradeType);
    }

    public UpgradeType getUpgradeChecked() {
        return this.upgradeTypeVerticalSorter.getUpgradeChecked();
    }

    public void setListener(UpgradeTypeVerticalSorter.UpgradeTypeVerticalSorterListener listener) {
        this.upgradeTypeVerticalSorter.setListener(listener);
    }
}
