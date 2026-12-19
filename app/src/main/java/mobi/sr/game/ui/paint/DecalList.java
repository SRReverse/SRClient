package mobi.sr.game.ui.paint;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.Scaling;
import java.util.List;
import mobi.sr.common.enums.UserType;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.itemlist.DragUpScrollPane;
import mobi.sr.game.ui.itemlist.sorter.DecalSorter;
import mobi.sr.logic.car.base.BaseDecal;

/* JADX INFO: loaded from: classes3.dex */
public class DecalList extends Container implements Disposable {
    private final TextureAtlas atlas;
    private List<BaseDecal> decals;
    private Array<PriceDecalItem> items;
    private Image lineTop2;
    private Image lineTop;
    private Table list;
    private Listener listener;
    private DragUpScrollPane pane;
    private PriceDecalItem selected;
    private DecalSorter sorter;
    private Table root = new Table();

    public interface Listener extends DecalSorter.DecalSorterListener {
    }

    protected DecalList(TextureAtlas atlas) {
        this.atlas = atlas;
        this.root.setFillParent(true);
        this.list = new Table();
        this.list.defaults().padLeft(4.0f).padRight(4.0f);
        this.pane = new DragUpScrollPane(this.list);
        this.lineTop = new Image();
        this.lineTop.setRegion(atlas.findRegion("decal_line"));
        this.lineTop.setScaling(Scaling.stretch);
        this.lineTop2 = new Image();
        this.lineTop2.setRegion(atlas.findRegion("decal_line"));
        this.lineTop2.setScaling(Scaling.stretch);
        this.sorter = new DecalSorter();
        this.root.add(this.lineTop).growX().row();
        this.root.add(this.sorter).growX().row();
        this.root.add(this.lineTop2).growX().padBottom(5.0f).row();
        this.root.add(this.pane).grow().row();
        addActor(this.root);
        this.items = new Array<>();
        this.selected = null;
        this.sorter.setListener(new DecalSorter.DecalSorterListener() { // from class: mobi.sr.game.ui.paint.DecalList.1
            @Override // mobi.sr.game.ui.itemlist.sorter.DecalSorter.DecalSorterListener
            public void showDecals(int type) {
                if (DecalList.this.listener != null) {
                    DecalList.this.listener.showDecals(type);
                }
            }
        });
    }

    public static DecalList newInstance(TextureAtlas atlas) {
        return new DecalList(atlas);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return this.root.getPrefWidth();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return Math.max(250.0f, this.root.getPrefHeight());
    }

    private void clearDecals() {
        this.list.clear();
        for (PriceDecalItem item : this.items) {
            item.dispose();
        }
        this.items.clear();
    }

    public void setDecalSelected(int baseId) {
        if (baseId == -1) {
            if (this.selected != null) {
                this.selected.setSelected(false);
                this.selected = null;
                return;
            }
            return;
        }
        if (this.selected != null) {
            if (this.selected.getBaseDecal().getBaseId() != baseId) {
                this.selected.setSelected(false);
                this.selected = null;
            } else {
                return;
            }
        }
        PriceDecalItem item = getPriceDecalItemById(baseId);
        if (item != null) {
            this.selected = item;
            this.selected.setSelected(true);
            this.pane.scrollTo(item.getX(1) - (this.pane.getScrollWidth() * 0.5f), item.getY(1) - (this.pane.getScrollHeight() * 0.5f), this.pane.getScrollWidth(), this.pane.getScrollHeight());
        }
    }

    public PriceDecalItem getPriceDecalItemById(int baseId) {
        int size = this.items.size;
        for (int i = 0; i < size; i++) {
            PriceDecalItem item = this.items.get(i);
            if (item.getBaseDecal().getBaseId() == baseId) {
                return item;
            }
        }
        return null;
    }

    public void setDecalDeselected() {
        setDecalSelected(-1);
    }

    public List<BaseDecal> getDecals() {
        return this.decals;
    }

    public Array<PriceDecalItem> getDecalWidgets() {
        return this.items;
    }

    public void setDecals(List<BaseDecal> decals) {
        this.decals = decals;
        this.sorter.init(decals);
    }

    public void showDecals(int type) {
        clearDecals();
        for (BaseDecal baseDecal : this.decals) {
            if (baseDecal.getBaseId() != 10000 || SRGame.getInstance().getUser().getInfo().getType() != UserType.USER) {
                if (baseDecal.getType() == type) {
                    PriceDecalItem item = PriceDecalItem.newInstance(this.atlas);
                    item.setBaseDecal(baseDecal);
                    this.items.add(item);
                    item.setName("decal_item_" + this.items.size);
                    this.list.add(item);
                }
            }
        }
        this.selected = null;
        this.list.validate();
        this.pane.validate();
    }

    public float getScrollDecalX() {
        return this.pane.getScrollPercentX();
    }

    public void setScrollDecalX(float scrollDecalX) {
        this.pane.setScrollPercentX(scrollDecalX);
        this.pane.updateVisualScroll();
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        clearDecals();
        this.sorter.clear();
        this.sorter.setListener(null);
    }
}
