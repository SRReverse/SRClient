package mobi.sr.game.ui;

import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.viewer.base.CarBounds;
import mobi.sr.game.ui.viewer.base.CarEntity;
import mobi.sr.game.ui.viewer.base.WorldViewer;

/* JADX INFO: loaded from: classes3.dex */
public class CarLinkWidgetBase extends Container {
    private final CarEntity carEntity;
    private final WorldViewer parent;
    private final CarBounds bounds = new CarBounds();
    private boolean isWithUpgrades = true;

    public CarLinkWidgetBase(WorldViewer parent, CarEntity carEntity) {
        this.parent = parent;
        this.carEntity = carEntity;
    }

    @Override // mobi.sr.game.ui.base.Container, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        updateBounds();
        super.act(delta);
    }

    private void updateBounds() {
        CarEntity entity = this.carEntity;
        if (entity != null && entity.getCarRender() != null) {
            CarBounds bounds = this.bounds;
            CarBounds.compute(bounds, entity, this.isWithUpgrades);
            float width = bounds.width;
            float height = bounds.height;
            float rotation = bounds.rotation;
            float originX = bounds.originX;
            float originY = bounds.originY;
            float x = bounds.position.x;
            float y = bounds.position.y;
            setPosition(x - originX, y - originY);
            setSize(width, height);
            setOrigin(originX, originY);
            setRotation(rotation);
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        updateBounds();
    }

    public WorldViewer getWorldViewer() {
        return this.parent;
    }

    public CarEntity getCarEntity() {
        return this.carEntity;
    }

    public CarBounds getBounds() {
        return this.bounds;
    }
}
