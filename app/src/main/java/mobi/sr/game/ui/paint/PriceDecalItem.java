package mobi.sr.game.ui.paint;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop;
import com.badlogic.gdx.utils.Disposable;
import mobi.sr.game.ui.MoneyWidget;
import mobi.sr.game.ui.itemlist.DragUpScrollPane;
import mobi.sr.game.ui.viewer.PaintViewer;
import mobi.sr.logic.car.base.BaseDecal;
import mobi.sr.logic.money.Money;

/* JADX INFO: loaded from: classes3.dex */
public class PriceDecalItem extends Table implements Disposable {
    private DecalItem decalItem;
    private MoneyWidget price = MoneyWidget.newInstance(MoneyWidget.MoneyWidgetStyle.newFlatDefault(), Money.EMPTY, true);

    protected PriceDecalItem(TextureAtlas atlas) {
        this.decalItem = DecalItem.newInstance(atlas);
        add(this.decalItem).padBottom(4.0f).row();
        add(this.price);
    }

    public static PriceDecalItem newInstance(TextureAtlas atlas) {
        PriceDecalItem instance = new PriceDecalItem(atlas);
        return instance;
    }

    public BaseDecal getBaseDecal() {
        return this.decalItem.getBaseDecal();
    }

    public void setBaseDecal(BaseDecal baseDecal) {
        this.decalItem.setBaseDecal(baseDecal);
        this.price.setPrice(baseDecal == null ? null : baseDecal.getPrice());
    }

    public Money getPrice() {
        return this.price.getPrice();
    }

    public void setSelected(boolean selected) {
        this.decalItem.setSelected(selected);
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        this.decalItem.dispose();
    }

    public DADSource createSource(DragAndDrop parent, PaintViewer viewer) {
        return new DADSource(parent, viewer, this);
    }

    public static class DecalPayload extends DragAndDrop.Payload {
        private float actorX;
        private float actorY;

        public float getActorX() {
            return this.actorX;
        }

        public void setActorX(float actorX) {
            this.actorX = actorX;
        }

        public float getActorY() {
            return this.actorY;
        }

        public void setActorY(float actorY) {
            this.actorY = actorY;
        }
    }

    public static class DADSource extends DragAndDrop.Source {
        private final DragAndDrop parent;
        private final PaintViewer viewer;
        private final PriceDecalItem widget;

        public DADSource(DragAndDrop parent, PaintViewer viewer, PriceDecalItem widget) {
            super(widget);
            if (parent == null) {
                throw new IllegalArgumentException("parent cannot be null");
            }
            this.parent = parent;
            this.viewer = viewer;
            this.widget = widget;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop.Source
        public DragAndDrop.Payload dragStart(InputEvent event, float x, float y, int pointer) {
            if (!DragUpScrollPane.testUpOnly(this.widget, event, x, y)) {
                return null;
            }
            DecalPayload payload = new DecalPayload();
            DecalDragWidget dragWidget = new DecalDragWidget();
            dragWidget.setBaseDecal(this.widget.getBaseDecal());
            dragWidget.setWorldSize(this.viewer.getPointsPerMeterX(), this.viewer.getPointsPerMeterY());
            payload.setDragActor(dragWidget);
            float nx = x / this.widget.getWidth();
            float ny = y / this.widget.getHeight();
            float wx = nx * dragWidget.getWidth();
            float wy = ny * dragWidget.getHeight();
            payload.setActorX(wx);
            payload.setActorY(wy);
            this.parent.setDragActorPosition(dragWidget.getWidth() * 0.5f, (-dragWidget.getHeight()) * 0.5f);
            return payload;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop.Source
        public void dragStop(InputEvent event, float x, float y, int pointer, DragAndDrop.Payload payload, DragAndDrop.Target target) {
            super.dragStop(event, x, y, pointer, payload, target);
            DecalDragWidget dragWidget = (DecalDragWidget) payload.getDragActor();
            if ((target == null || !(target.getActor() instanceof CarLinkWidget)) && dragWidget != null) {
                dragWidget.dispose();
            }
        }
    }
}
