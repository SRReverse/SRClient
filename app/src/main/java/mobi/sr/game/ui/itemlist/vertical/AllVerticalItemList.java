package mobi.sr.game.ui.itemlist.vertical;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.ButtonGroup;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Array;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.Button;
import mobi.sr.game.ui.base.Image;

/* JADX INFO: loaded from: classes3.dex */
public class AllVerticalItemList<T extends Button> extends VerticalItemListBase {
    private Image background;
    private ButtonGroup<T> group;
    private Array<T> items;
    private AllVerticalItemListListener<T> listener;
    private final ChangeListener globalChangeListener = new ChangeListener() { // from class: mobi.sr.game.ui.itemlist.vertical.AllVerticalItemList.1
        /* JADX WARN: Multi-variable type inference failed */
        @Override // com.badlogic.gdx.scenes.scene2d.utils.ChangeListener
        public void changed(ChangeListener.ChangeEvent event, Actor actor) {
            if (AllVerticalItemList.this.listener != null) {
                AllVerticalItemList.this.listener.checked((Button) AllVerticalItemList.this.group.getChecked());
            }
        }
    };

    public interface AllVerticalItemListListener<T extends Button> {
        void checked(T t);
    }

    private AllVerticalItemList() {
        TextureAtlas atlasGarage = SRGame.getInstance().getAtlas("atlas/Garage.pack");
        this.background = new Image();
        this.background.setFillParent(true);
        this.background.setRegion(atlasGarage.findRegion("all_sale_middle_panel_bg"));
        addActorAt(0, this.background);
        this.items = new Array<>();
        this.group = new ButtonGroup<>();
        this.group.setMinCheckCount(0);
        this.group.setMaxCheckCount(1);
    }

    public static <T extends Button> AllVerticalItemList<T> newInstance() {
        return new AllVerticalItemList<>();
    }

    public void addItem(T item) {
        item.addListener(this.globalChangeListener);
        this.items.add(item);
        this.group.add(item);
        getRoot().addActor(item);
    }

    public boolean containsItem(T item) {
        return this.items.contains(item, true);
    }

    public void removeItem(T item) {
        if (this.items.removeValue(item, true)) {
            item.removeListener(this.globalChangeListener);
            this.group.remove(item);
            getRoot().removeActor(item);
        }
    }

    public void clearItems() {
        for (T item : this.items) {
            item.removeListener(this.globalChangeListener);
        }
        this.items.clear();
        this.group.clear();
        getRoot().clearActions();
        getRoot().clearChildren();
    }

    public Array<T> getItems() {
        return this.items;
    }

    public T getChecked() {
        return (T) this.group.getChecked();
    }

    public void selectFirst() {
        if (this.group.getButtons().size > 0) {
            ((Button) this.group.getButtons().get(0)).setChecked(true);
        }
    }

    public void setListener(AllVerticalItemListListener<T> listener) {
        this.listener = listener;
    }
}
