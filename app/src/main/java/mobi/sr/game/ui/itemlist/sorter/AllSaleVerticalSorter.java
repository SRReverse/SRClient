package mobi.sr.game.ui.itemlist.sorter;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.ui.ButtonGroup;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Array;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.SRScrollPane;
import mobi.sr.logic.car.upgrades.UpgradeType;

/* JADX INFO: loaded from: classes3.dex */
public class AllSaleVerticalSorter extends SorterBase {
    private static final int BID_ALL = -1;
    private static final int BID_BLUEPRINTS = -2;
    private int buttonIds;
    private ButtonGroup<SortButton> group;
    private AllSaleVerticalSorterListener listener;
    private SRScrollPane pane;
    private SortButton sortButtonAll;
    private SortButton sortButtonBlueprints;
    private Array<UpgradeSortButton> upgradeSortButtons;
    private final SortButton.SortButtonListener sortButtonListener = new SortButton.SortButtonListener() { // from class: mobi.sr.game.ui.itemlist.sorter.AllSaleVerticalSorter.1
        @Override // mobi.sr.game.ui.itemlist.sorter.SortButton.SortButtonListener
        public void checked(SortButton sender) {
            int id = sender.getId();
            if (id == -2) {
                if (AllSaleVerticalSorter.this.listener != null) {
                    AllSaleVerticalSorter.this.listener.blueprintsChecked();
                }
            } else if (id == -1) {
                if (AllSaleVerticalSorter.this.listener != null) {
                    AllSaleVerticalSorter.this.listener.allChecked();
                }
            } else {
                UpgradeType type = ((UpgradeSortButton) AllSaleVerticalSorter.this.upgradeSortButtons.get(id)).getUpgradeType();
                if (AllSaleVerticalSorter.this.listener != null) {
                    AllSaleVerticalSorter.this.listener.upgradeChecked(type);
                }
            }
        }
    };
    private Table table = new Table();

    public interface AllSaleVerticalSorterListener {
        void allChecked();

        void blueprintsChecked();

        void upgradeChecked(UpgradeType upgradeType);
    }

    private AllSaleVerticalSorter() {
        Table t = new Table() { // from class: mobi.sr.game.ui.itemlist.sorter.AllSaleVerticalSorter.2
            @Override // com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.utils.Cullable
            public void setCullingArea(Rectangle cullingArea) {
                super.setCullingArea(cullingArea);
                AllSaleVerticalSorter.this.table.setCullingArea(cullingArea);
            }
        };
        t.add(this.table).expand().fillX().top();
        this.table.padTop(40.0f);
        this.table.padBottom(40.0f);
        this.pane = new SRScrollPane(t);
        add(this.pane).grow();
        this.group = new ButtonGroup<>();
        this.group.setMinCheckCount(1);
        this.group.setMaxCheckCount(1);
        this.upgradeSortButtons = new Array<>();
        this.table.defaults().growX().padLeft(12.0f).padRight(8.0f).padTop(8.0f).padBottom(8.0f);
        this.sortButtonBlueprints = SortButton.newInstance(SRGame.getInstance().getString("L_ALL_SALE_VERTICAL_SORTER_BLUEPRINTS", new Object[0]), -2, this.sortButtonListener);
        this.sortButtonAll = SortButton.newInstance(SRGame.getInstance().getString("L_ALL_SALE_VERTICAL_SORTER_ALL", new Object[0]), -1, this.sortButtonListener);
        this.group.add(this.sortButtonBlueprints);
        this.group.add(this.sortButtonAll);
        this.table.add(this.sortButtonBlueprints).row();
        this.table.add(this.sortButtonAll).row();
        this.buttonIds = 0;
    }

    public static AllSaleVerticalSorter newInstance() {
        AllSaleVerticalSorter instance = new AllSaleVerticalSorter();
        return instance;
    }

    private void addUpgradeButton(UpgradeType upgradeType) {
        int i = this.buttonIds;
        this.buttonIds = i + 1;
        UpgradeSortButton button = UpgradeSortButton.newInstance(upgradeType, i, this.sortButtonListener);
        this.upgradeSortButtons.add(button);
        this.group.add(button);
        this.table.add(button).row();
    }

    public boolean isBlueprintsChecked() {
        return this.group.getChecked() == this.sortButtonBlueprints;
    }

    public void setBlueprintsChecked() {
        this.sortButtonBlueprints.setChecked(true);
    }

    public boolean isAllChecked() {
        return this.group.getChecked() == this.sortButtonAll;
    }

    public void setAllChecked() {
        this.sortButtonAll.setChecked(true);
    }

    public boolean isUpgradeChecked() {
        return this.group.getChecked() != this.sortButtonAll;
    }

    public void setUpgradeChecked(UpgradeType upgradeType) {
        if (upgradeType != null && upgradeType != UpgradeType.NONE) {
            for (UpgradeSortButton button : this.upgradeSortButtons) {
                if (button.getUpgradeType() == upgradeType) {
                    button.setChecked(true);
                    return;
                }
            }
        }
    }

    public UpgradeType getUpgradeChecked() {
        SortButton button = (SortButton) this.group.getChecked();
        if (button.getId() == -1) {
            return null;
        }
        return this.upgradeSortButtons.get(button.getId()).getUpgradeType();
    }

    public void setListener(AllSaleVerticalSorterListener listener) {
        this.listener = listener;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Table, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return 300.0f;
    }
}
