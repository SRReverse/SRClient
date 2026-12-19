package mobi.sr.game.ui.itemlist;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.Value;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop;
import com.badlogic.gdx.scenes.scene2d.utils.Layout;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.Containerable;
import mobi.sr.game.ui.base.EventDropTarget;
import mobi.sr.game.ui.base.SRTextButton;

/* JADX INFO: loaded from: classes3.dex */
public class InventoryItemListBase extends ItemListBase {
    private SRTextButton buyButton;
    private InventoryItemListBaseListener listener;
    private DragUpScrollPane paneList;
    private Table tableListItems;
    private static final String TAG = InventoryItemListBase.class.getSimpleName();
    private Table tableList = new Table();

    public interface InventoryItemListBaseListener {
        void buyClicked();
    }

    public InventoryItemListBase() {
        Table t = new Table() { // from class: mobi.sr.game.ui.itemlist.InventoryItemListBase.1
            @Override // com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.utils.Cullable
            public void setCullingArea(Rectangle cullingArea) {
                super.setCullingArea(cullingArea);
                InventoryItemListBase.this.tableList.setCullingArea(cullingArea);
            }
        };
        t.add(this.tableList).expand().left();
        this.paneList = new DragUpScrollPane(t);
        this.paneList.setFillParent(true);
        this.tableListItems = new Table();
        this.tableListItems.padTop(6.0f).padBottom(6.0f);
        this.tableListItems.defaults().padRight(new Value() { // from class: mobi.sr.game.ui.itemlist.InventoryItemListBase.2
            /* JADX WARN: Multi-variable type inference failed */
            @Override // com.badlogic.gdx.scenes.scene2d.ui.Value
            public float get(Actor actor) {
                if (!(actor instanceof Layout)) {
                    return 0.0f;
                }
                Layout layout = (Layout) actor;
                return layout.getPrefWidth() > 0.0f ? 8.0f : 0.0f;
            }
        });
        this.buyButton = SRTextButton.newAddButton(SRGame.getInstance().getString("L_INVENTORY_ITEM_LIST_BASE_BUY", new Object[0]));
        this.tableList.add(this.tableListItems);
        this.tableList.add(this.buyButton).size(230.0f);
        getListContainer().addActor(this.paneList);
        addListeners();
    }

    private void addListeners() {
        this.buyButton.addListener(new ClickListener() { // from class: mobi.sr.game.ui.itemlist.InventoryItemListBase.3
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
            public void clicked(InputEvent event, float x, float y) {
                super.clicked(event, x, y);
                Gdx.app.debug(InventoryItemListBase.TAG, "buyClicked");
                if (InventoryItemListBase.this.listener != null) {
                    InventoryItemListBase.this.listener.buyClicked();
                }
            }
        });
    }

    public Table getTableList() {
        return this.tableListItems;
    }

    public void setListener(InventoryItemListBaseListener listener) {
        this.listener = listener;
    }

    public static class InventoryItemListBaseDADTarget extends EventDropTarget {
        private boolean drop;
        private boolean enter;

        public InventoryItemListBaseDADTarget(Actor actor) {
            super(actor);
            this.enter = false;
            this.drop = false;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop.Target
        public boolean drag(DragAndDrop.Source source, DragAndDrop.Payload payload, float x, float y, int pointer) {
            if (!this.enter) {
                this.enter = true;
                Containerable<WidgetContainer> widget = (Containerable) payload.getDragActor();
                WidgetContainer<?> container = (WidgetContainer) widget.getContainer();
                container.clearActions();
                container.addAction(WidgetContainer.PrefWidthToAction.newActionDefault(widget.getPrefWidth()));
            }
            this.drop = false;
            return true;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop.Target
        public void reset(DragAndDrop.Source source, DragAndDrop.Payload payload) {
            super.reset(source, payload);
            if (!this.drop && payload.getDragActor() != null) {
                this.enter = false;
                Containerable<WidgetContainer> widget = (Containerable) payload.getDragActor();
                WidgetContainer<?> container = (WidgetContainer) widget.getContainer();
                container.clearActions();
                container.addAction(WidgetContainer.PrefWidthToAction.newActionDefault(0.0f));
            }
        }

        @Override // mobi.sr.game.ui.base.EventDropTarget, com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop.Target
        public void drop(DragAndDrop.Source source, DragAndDrop.Payload payload, float x, float y, int pointer) {
            super.drop(source, payload, x, y, pointer);
            this.drop = true;
            this.enter = true;
        }
    }
}
