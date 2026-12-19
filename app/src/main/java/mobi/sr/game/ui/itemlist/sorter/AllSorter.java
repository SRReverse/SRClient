package mobi.sr.game.ui.itemlist.sorter;

import com.badlogic.gdx.scenes.scene2d.ui.ButtonGroup;
import mobi.sr.game.SRGame;

/* JADX INFO: loaded from: classes3.dex */
public class AllSorter extends SorterBase {
    private SortButton sortButtonAll;
    private ButtonGroup<SortButton> buttonGroup = new ButtonGroup<>();

    public AllSorter() {
        this.buttonGroup.setMinCheckCount(1);
        this.buttonGroup.setMaxCheckCount(1);
        this.sortButtonAll = SortButton.newInstance(SRGame.getInstance().getString("L_ALL_SORTER_ALL", new Object[0]), new SortButton.SortButtonListener() { // from class: mobi.sr.game.ui.itemlist.sorter.AllSorter.1
            @Override // mobi.sr.game.ui.itemlist.sorter.SortButton.SortButtonListener
            public void checked(SortButton sender) {
            }
        });
        this.buttonGroup.add(this.sortButtonAll);
        left();
        defaults().pad(4.0f);
        add(this.sortButtonAll).growY();
    }

    public static AllSorter newInstance() {
        AllSorter instance = new AllSorter();
        return instance;
    }
}
