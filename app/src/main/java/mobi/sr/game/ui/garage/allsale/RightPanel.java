package mobi.sr.game.ui.garage.allsale;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.BackgroundTable;
import mobi.sr.game.ui.itemlist.sorter.AllSaleVerticalSorter;
import mobi.sr.logic.car.upgrades.UpgradeType;

/* JADX INFO: loaded from: classes3.dex */
public class RightPanel extends BackgroundTable {
    private AllSaleVerticalSorter allSaleVerticalSorter;

    private RightPanel() {
        TextureAtlas atlasGarage = SRGame.getInstance().getAtlas("atlas/Garage.pack");
        setPatch(atlasGarage.createPatch("all_right_panel_bg_blue"));
        this.allSaleVerticalSorter = AllSaleVerticalSorter.newInstance();
        Table root = getRoot();
        root.add(this.allSaleVerticalSorter).grow();
    }

    public static RightPanel newInstance() {
        RightPanel instance = new RightPanel();
        return instance;
    }

    public boolean isBlueprintsChecked() {
        return this.allSaleVerticalSorter.isBlueprintsChecked();
    }

    public void setBlueprintsChecked() {
        this.allSaleVerticalSorter.setBlueprintsChecked();
    }

    public boolean isAllChecked() {
        return this.allSaleVerticalSorter.isAllChecked();
    }

    public void setAllChecked() {
        this.allSaleVerticalSorter.setAllChecked();
    }

    public boolean isUpgradeChecked() {
        return this.allSaleVerticalSorter.isUpgradeChecked();
    }

    public void setUpgradeChecked(UpgradeType upgradeType) {
        this.allSaleVerticalSorter.setUpgradeChecked(upgradeType);
    }

    public UpgradeType getUpgradeChecked() {
        return this.allSaleVerticalSorter.getUpgradeChecked();
    }

    public void setListener(AllSaleVerticalSorter.AllSaleVerticalSorterListener listener) {
        this.allSaleVerticalSorter.setListener(listener);
    }
}
