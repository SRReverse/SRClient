package mobi.sr.game.ui.itemlist.sorter;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.ButtonGroup;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.IntArray;
import java.util.List;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.SRScrollPane;
import mobi.sr.logic.car.base.BaseDecal;

/* JADX INFO: loaded from: classes3.dex */
public class DecalSorter extends SorterBase {
    private ButtonGroup<DecalSortButton> groupType;
    private DecalSorterListener listener;
    private SRScrollPane paneType;
    private Array<DecalSortButton> sortersType;
    private final SortButton.SortButtonListener listenerDiskSize = new SortButton.SortButtonListener() { // from class: mobi.sr.game.ui.itemlist.sorter.DecalSorter.1
        @Override // mobi.sr.game.ui.itemlist.sorter.SortButton.SortButtonListener
        public void checked(SortButton sender) {
            DecalSortButton button = (DecalSortButton) sender;
            if (DecalSorter.this.listener != null) {
                DecalSorter.this.listener.showDecals(button.getType());
            }
        }
    };
    private Table tableType = new Table();
    private Table tableDecalType = new Table();

    public interface DecalSorterListener {
        void showDecals(int i);
    }

    public DecalSorter() {
        Table t = new Table();
        t.add(this.tableDecalType).expand().left();
        this.paneType = new SRScrollPane(t);
        this.groupType = new ButtonGroup<>();
        this.groupType.setMaxCheckCount(1);
        this.groupType.setMinCheckCount(1);
        this.sortersType = new Array<>();
        this.tableType.defaults().pad(4.0f);
        add(this.tableType).growY();
        this.tableDecalType.defaults().pad(4.0f);
        add(this.paneType).grow();
    }

    public static DecalSorter newInstance() {
        DecalSorter instance = new DecalSorter();
        return instance;
    }

    public void init(IntArray decalTypes) {
        this.sortersType.clear();
        this.groupType.clear();
        this.groupType.setMinCheckCount(0);
        int size = decalTypes.size;
        for (int i = 0; i < size; i++) {
            DecalSortButton button = DecalSortButton.newInstance(decalTypes.get(i), this.listenerDiskSize);
            this.groupType.add(button);
            this.sortersType.add(button);
        }
        this.groupType.setMinCheckCount(1);
        showFirstType();
    }

    public void init(List<BaseDecal> decals) {
        IntArray decalTypes = new IntArray();
        for (BaseDecal decal : decals) {
            if (!decalTypes.contains(decal.getType())) {
                decalTypes.add(decal.getType());
            }
        }
        decalTypes.sort();
        init(decalTypes);
    }

    public void showFirstType() {
        this.tableDecalType.clear();
        for (DecalSortButton button : this.sortersType) {
            this.tableDecalType.add(button);
        }
        DecalSortButton button2 = (DecalSortButton) this.groupType.getChecked();
        if (button2 == null && this.groupType.getButtons().size > 0) {
            ((DecalSortButton) this.groupType.getButtons().first()).setChecked(true);
        }
    }

    public void showType(int type) {
        for (DecalSortButton button : this.sortersType) {
            if (type == button.getType()) {
                if (button.isChecked()) {
                    if (this.listener != null) {
                        this.listener.showDecals(button.getType());
                        return;
                    }
                    return;
                }
                button.setChecked(true);
                return;
            }
        }
        showFirstType();
    }

    public void setListener(DecalSorterListener listener) {
        this.listener = listener;
    }

    private static class DecalSortButton extends SortButton {
        private int type;

        protected DecalSortButton(int type, SortButton.SortButtonListener listener, Drawable up, Drawable checked) {
            super(SRGame.getInstance().getString("L_PAINT_DECAL_TYPE_" + type, new Object[0]), 0, listener, up, checked);
            getLabelCell().width(180.0f);
            this.type = type;
        }

        public static DecalSortButton newInstance(int type, SortButton.SortButtonListener listener) {
            TextureAtlas atlas = SRGame.getInstance().getAtlas("atlas/Paint.pack");
            NinePatchDrawable up = new NinePatchDrawable(atlas.createPatch("item_list_sort_up"));
            NinePatchDrawable checked = new NinePatchDrawable(atlas.createPatch("item_list_sort_checked"));
            DecalSortButton instance = new DecalSortButton(type, listener, up, checked);
            return instance;
        }

        public int getType() {
            return this.type;
        }
    }
}
