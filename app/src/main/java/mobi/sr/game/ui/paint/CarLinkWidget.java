package mobi.sr.game.ui.paint;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop;
import com.badlogic.gdx.utils.Array;
import java.util.List;
import mobi.sr.game.ui.CarLinkWidgetBase;
import mobi.sr.game.ui.base.EventDropTarget;
import mobi.sr.game.ui.viewer.base.CarEntity;
import mobi.sr.game.ui.viewer.base.WorldViewer;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.car.base.BaseDecal;
import mobi.sr.logic.car.paint.Decal;

/* JADX INFO: loaded from: classes3.dex */
public class CarLinkWidget extends CarLinkWidgetBase {
    private final TextureAtlas atlas;
    private final DecalLinkWidget.DecalLinkListener decalLinkListener;
    private Array<DecalLinkWidget> decals;
    private CarLinkListener listener;
    private DecalLinkWidget selected;

    public interface CarLinkListener {
        void addDecal(BaseDecal baseDecal, float f, float f2, float f3);

        void selectDecal(int i);

        void updateCameraPosition(int i, float f, float f2);

        void updatePosition(int i, float f, float f2);

        void updateRotation(int i, float f);

        void updateScale(int i, float f);
    }

    public CarLinkWidget(TextureAtlas atlas, WorldViewer parent, CarEntity carEntity) {
        super(parent, carEntity);
        this.decalLinkListener = new DecalLinkWidget.DecalLinkListener() { // from class: mobi.sr.game.ui.paint.CarLinkWidget.1
            @Override // mobi.sr.game.ui.paint.DecalLinkWidget.DecalLinkListener
            public void updateScale(DecalLinkWidget sender, float newScale) {
                if (CarLinkWidget.this.listener != null) {
                    CarLinkWidget.this.listener.updateScale(sender.getDecalId(), newScale);
                }
            }

            @Override // mobi.sr.game.ui.paint.DecalLinkWidget.DecalLinkListener
            public void updatePosition(DecalLinkWidget sender, float newX, float newY) {
                if (CarLinkWidget.this.listener != null) {
                    CarLinkWidget.this.listener.updatePosition(sender.getDecalId(), newX, newY);
                }
            }

            @Override // mobi.sr.game.ui.paint.DecalLinkWidget.DecalLinkListener
            public void decalClicked(DecalLinkWidget sender) {
                if (CarLinkWidget.this.listener != null) {
                    CarLinkWidget.this.listener.selectDecal(sender.getDecalId());
                }
            }

            @Override // mobi.sr.game.ui.paint.DecalLinkWidget.DecalLinkListener
            public void updateRotation(DecalLinkWidget sender, float newRotation) {
                if (CarLinkWidget.this.listener != null) {
                    CarLinkWidget.this.listener.updateRotation(sender.getDecalId(), newRotation);
                }
            }

            @Override // mobi.sr.game.ui.paint.DecalLinkWidget.DecalLinkListener
            public void updateCameraPosition(DecalLinkWidget sender, float newX, float newY) {
                if (CarLinkWidget.this.listener != null) {
                    CarLinkWidget.this.listener.updateCameraPosition(sender.getDecalId(), newX, newY);
                }
            }
        };
        this.atlas = atlas;
        this.decals = new Array<>();
        carEntity.addObserver(new IObserver() { // from class: mobi.sr.game.ui.paint.CarLinkWidget.2
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 10 || event == 11) {
                    CarLinkWidget.this.updateDecals();
                }
            }
        });
        setName("car_link");
    }

    public DADTarget createTarget(DragAndDrop parent) {
        return new DADTarget(parent, this);
    }

    public float getWorldWidth() {
        return getCarEntity().getCarRender().getWidth();
    }

    public float getWorldHeight() {
        return getCarEntity().getCarRender().getHeight();
    }

    public float getWorldOriginX() {
        return getCarEntity().getCarRender().getOriginX();
    }

    public float getWorldOriginY() {
        return getCarEntity().getCarRender().getOriginY();
    }

    public float getPointsPerMeterX() {
        return getWorldViewer().getPointsPerMeterX();
    }

    public float getPointsPerMeterY() {
        return getWorldViewer().getPointsPerMeterY();
    }

    public void setListener(CarLinkListener listener) {
        this.listener = listener;
    }

    public int getSelectedDecalId() {
        if (this.selected != null) {
            return this.selected.getDecalId();
        }
        return -1;
    }

    public void setSelectedDecalId(int decalId) {
        if (getSelectedDecalId() != decalId) {
            if (this.selected != null) {
                this.selected.setSelected(false);
                this.selected = null;
            }
            this.selected = findDecalLinkWidget(decalId);
            if (this.selected != null) {
                this.selected.setSelected(true);
                this.selected.toFront();
            }
        }
    }

    public DecalLinkWidget findDecalLinkWidget(int decalId) {
        for (DecalLinkWidget widget : this.decals) {
            if (widget.getDecalId() == decalId) {
                return widget;
            }
        }
        return null;
    }

    public boolean containsDecalLink(int decalId) {
        return findDecalLinkWidget(decalId) != null;
    }

    private static boolean containsDecal(List<Decal> list, int decalId) {
        for (Decal decal : list) {
            if (decal.getId() == decalId) {
                return true;
            }
        }
        return false;
    }

    public void updateDecals() {
        List<Decal> list = getCarEntity().getPaint().getDecals();
        for (Decal decal : list) {
            if (!containsDecalLink(decal.getId())) {
                DecalLinkWidget decalLink = new DecalLinkWidget(this.atlas, this, decal.getId());
                decalLink.setListener(this.decalLinkListener);
                this.decals.add(decalLink);
                addActor(decalLink);
                decalLink.validate();
            }
        }
        Array<DecalLinkWidget> removeList = null;
        for (DecalLinkWidget widget : this.decals) {
            if (!containsDecal(list, widget.getDecalId())) {
                if (removeList == null) {
                    removeList = new Array<>(4);
                }
                widget.clear();
                removeActor(widget);
                removeList.add(widget);
            }
        }
        if (removeList != null) {
            this.decals.removeAll(removeList, true);
        }
    }

    public void clearDecals() {
        for (DecalLinkWidget widget : this.decals) {
            widget.clear();
            removeActor(widget);
        }
        this.decals.clear();
        this.selected = null;
    }

    public static class DADTarget extends EventDropTarget {
        private CarLinkWidget widget;

        public DADTarget(DragAndDrop parent, CarLinkWidget widget) {
            super(widget);
            this.widget = widget;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop.Target
        public boolean drag(DragAndDrop.Source source, DragAndDrop.Payload payload, float x, float y, int pointer) {
            return payload.getDragActor() != null && (payload.getDragActor() instanceof DecalDragWidget);
        }

        @Override // mobi.sr.game.ui.base.EventDropTarget, com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop.Target
        public void drop(DragAndDrop.Source source, DragAndDrop.Payload payload, float x, float y, int pointer) {
            super.drop(source, payload, x, y, pointer);
            if (payload.getDragActor() != null && (payload.getDragActor() instanceof DecalDragWidget)) {
                PriceDecalItem.DecalPayload decalPayload = (PriceDecalItem.DecalPayload) payload;
                DecalDragWidget dragWidget = (DecalDragWidget) payload.getDragActor();
                BaseDecal baseDecal = dragWidget.getBaseDecal();
                dragWidget.dispose();
                payload.setDragActor(null);
                float ox = decalPayload.getActorX() - (dragWidget.getWidth() * 0.5f);
                float oy = decalPayload.getActorY() - (dragWidget.getHeight() * 0.5f);
                float nx = (x - ox) / this.widget.getWidth();
                float ny = (y - oy) / this.widget.getHeight();
                float worldX = nx * this.widget.getWorldWidth();
                float worldY = ny * this.widget.getWorldHeight();
                float worldScale = MathUtils.clamp(1.0f, baseDecal.getMinScale(), baseDecal.getMaxScale());
                float worldX2 = worldX - this.widget.getWorldOriginX();
                float worldY2 = worldY - this.widget.getWorldOriginY();
                if (this.widget.listener != null) {
                    this.widget.listener.addDecal(baseDecal, worldX2, worldY2, worldScale);
                }
            }
        }
    }
}
