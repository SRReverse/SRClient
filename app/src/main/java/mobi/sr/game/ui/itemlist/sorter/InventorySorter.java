package mobi.sr.game.ui.itemlist.sorter;

import com.badlogic.gdx.scenes.scene2d.ui.ButtonGroup;
import mobi.sr.game.SRGame;

/* JADX INFO: loaded from: classes3.dex */
public class InventorySorter extends SorterBase {
    public InventorySorterListener listener;
    private SortButton sortButtonAll;
    private SortButton sortButtonGrade;
    private SortButton sortButtonName;
    private SortButton sortButtonNew;
    private ButtonGroup<SortButton> sorters;

    public interface InventorySorterListener {
        void sortByAll();

        void sortByGrade();

        void sortByName();

        void sortByNew();
    }

    public InventorySorter() {
        defaults().pad(4.0f).expandX().growY();
        this.sorters = new ButtonGroup<>();
        this.sortButtonAll = SortButton.newInstance(SRGame.getInstance().getString("L_UPGRADE_LIST_INVENTORY_SORT_BY_ALL", new Object[0]), new SortButton.SortButtonListener() { // from class: mobi.sr.game.ui.itemlist.sorter.InventorySorter.1
            @Override // mobi.sr.game.ui.itemlist.sorter.SortButton.SortButtonListener
            public void checked(SortButton sender) {
                if (InventorySorter.this.listener != null) {
                    InventorySorter.this.listener.sortByAll();
                }
            }
        });
        this.sortButtonNew = SortButton.newInstance(SRGame.getInstance().getString("L_UPGRADE_LIST_INVENTORY_SORT_BY_NEW", new Object[0]), new SortButton.SortButtonListener() { // from class: mobi.sr.game.ui.itemlist.sorter.InventorySorter.2
            @Override // mobi.sr.game.ui.itemlist.sorter.SortButton.SortButtonListener
            public void checked(SortButton sender) {
                if (InventorySorter.this.listener != null) {
                    InventorySorter.this.listener.sortByNew();
                }
            }
        });
        this.sortButtonName = SortButton.newInstance(SRGame.getInstance().getString("L_UPGRADE_LIST_INVENTORY_SORT_BY_NAME", new Object[0]), new SortButton.SortButtonListener() { // from class: mobi.sr.game.ui.itemlist.sorter.InventorySorter.3
            @Override // mobi.sr.game.ui.itemlist.sorter.SortButton.SortButtonListener
            public void checked(SortButton sender) {
                if (InventorySorter.this.listener != null) {
                    InventorySorter.this.listener.sortByName();
                }
            }
        });
        this.sortButtonGrade = SortButton.newInstance(SRGame.getInstance().getString("L_UPGRADE_LIST_INVENTORY_SORT_BY_GRADE", new Object[0]), new SortButton.SortButtonListener() { // from class: mobi.sr.game.ui.itemlist.sorter.InventorySorter.4
            @Override // mobi.sr.game.ui.itemlist.sorter.SortButton.SortButtonListener
            public void checked(SortButton sender) {
                if (InventorySorter.this.listener != null) {
                    InventorySorter.this.listener.sortByGrade();
                }
            }
        });
        this.sorters.add(this.sortButtonAll);
        this.sorters.add(this.sortButtonNew);
        this.sorters.add(this.sortButtonName);
        this.sorters.add(this.sortButtonGrade);
        add(this.sortButtonAll);
        add(this.sortButtonNew);
        add(this.sortButtonName);
        add(this.sortButtonGrade);
    }

    public static InventorySorter newInstance() {
        InventorySorter instance = new InventorySorter();
        return instance;
    }

    public boolean isCheckedSortByAll() {
        return this.sortButtonAll.isChecked();
    }

    public void setCheckedSortByAll() {
        this.sortButtonAll.setChecked(true);
    }

    public void setListener(InventorySorterListener listener) {
        this.listener = listener;
    }
}
