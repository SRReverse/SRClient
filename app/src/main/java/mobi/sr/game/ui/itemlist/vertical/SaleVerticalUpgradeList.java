package mobi.sr.game.ui.itemlist.vertical;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import mobi.sr.game.ui.AnimateCellTable;
import mobi.sr.game.ui.SaleFrame;
import mobi.sr.game.ui.UpgradePrice;
import mobi.sr.game.ui.base.EventDropTarget;
import mobi.sr.game.ui.itemlist.DragHorizontalScrollPane;
import mobi.sr.game.ui.itemlist.WidgetContainer;

/* JADX INFO: loaded from: classes3.dex */
public class SaleVerticalUpgradeList extends VerticalItemListBase {
    private static final String TAG = SaleVerticalUpgradeList.class.getSimpleName();
    private final List<WidgetContainer<UpgradePrice>> upgrades = new ArrayList();

    public static SaleVerticalUpgradeList newInstance() {
        SaleVerticalUpgradeList instance = new SaleVerticalUpgradeList();
        return instance;
    }

    public void setUpgrades(List<WidgetContainer<UpgradePrice>> upgrades) {
        this.upgrades.clear();
        AnimateCellTable table = getRoot();
        table.clear();
        if (upgrades != null) {
            this.upgrades.addAll(upgrades);
            Iterator<WidgetContainer<UpgradePrice>> it = upgrades.iterator();
            while (it.hasNext()) {
                table.addActor(it.next());
            }
        }
    }

    public List<WidgetContainer<UpgradePrice>> getUpgrades() {
        return this.upgrades;
    }

    public void clearUpgrades() {
        getRoot().clear();
    }

    public static class UpgradePriceDADSource extends DragAndDrop.Source {
        private final SaleVerticalUpgradeList list;
        private final DragAndDrop parent;
        private final UpgradePrice widget;

        public UpgradePriceDADSource(DragAndDrop parent, SaleVerticalUpgradeList list, UpgradePrice widget) {
            super(widget);
            if (parent == null) {
                throw new IllegalArgumentException("parent cannot be null");
            }
            this.parent = parent;
            this.list = list;
            this.widget = widget;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop.Source
        public DragAndDrop.Payload dragStart(InputEvent event, float x, float y, int pointer) {
            WidgetContainer<?> container;
            if (isHorizontalOnly() && !DragHorizontalScrollPane.testHorizontalOnly(this.widget, event, x, y)) {
                return null;
            }
            this.widget.clearActions();
            DragAndDrop.Payload payload = new DragAndDrop.Payload();
            payload.setDragActor(this.widget);
            this.parent.setDragActorPosition(getActor().getWidth(), (-getActor().getHeight()) * 0.5f);
            Actor hit = event.getStage().hit(event.getStageX(), event.getStageY(), true);
            if ((hit == null || !hit.isDescendantOf(this.list)) && (container = this.widget.getContainer()) != null) {
                container.setPrefWidth(0.0f);
                container.invalidateHierarchy();
                return payload;
            }
            return payload;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop.Source
        public void dragStop(InputEvent event, float x, float y, int pointer, DragAndDrop.Payload payload, DragAndDrop.Target target) {
            super.dragStop(event, x, y, pointer, payload, target);
            if (target != null && (target.getActor() instanceof SaleFrame)) {
                this.widget.setHorizontalOnly(false);
                return;
            }
            this.widget.setHorizontalOnly(true);
            if (this.widget.getContainer() != null && this.widget.getContainer().getParent() != null) {
                this.widget.getContainer().setToContainer();
            }
            payload.setDragActor(null);
        }

        public boolean isHorizontalOnly() {
            return this.widget.isHorizontalOnly();
        }
    }

    public static class SaleVerticalUpgradeListDADTarget extends EventDropTarget {
        public SaleVerticalUpgradeListDADTarget(Actor actor) {
            super(actor);
        }

        @Override // com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop.Target
        public boolean drag(DragAndDrop.Source source, DragAndDrop.Payload payload, float x, float y, int pointer) {
            Gdx.app.debug(SaleVerticalUpgradeList.TAG, "drag");
            UpgradePrice widget = (UpgradePrice) payload.getDragActor();
            WidgetContainer<?> container = widget.getContainer();
            if (container != null && container.getPrefWidth() == 0.0f) {
                container.setPrefWidth(widget.getPrefWidth());
                container.invalidateHierarchy();
                return true;
            }
            return true;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop.Target
        public void reset(DragAndDrop.Source source, DragAndDrop.Payload payload) {
            WidgetContainer<?> container;
            Gdx.app.debug(SaleVerticalUpgradeList.TAG, "reset");
            super.reset(source, payload);
            UpgradePrice widget = (UpgradePrice) payload.getDragActor();
            if (widget != null && (container = widget.getContainer()) != null) {
                container.setPrefWidth(0.0f);
                container.invalidateHierarchy();
            }
        }

        @Override // mobi.sr.game.ui.base.EventDropTarget, com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop.Target
        public void drop(DragAndDrop.Source source, DragAndDrop.Payload payload, float x, float y, int pointer) {
            super.drop(source, payload, x, y, pointer);
            Gdx.app.debug(SaleVerticalUpgradeList.TAG, "drop");
        }
    }
}
