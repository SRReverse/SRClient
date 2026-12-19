package mobi.sr.game.ui;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.utils.ActorGestureListener;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Scaling;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.base.ScaleContainer;

/* JADX INFO: loaded from: classes3.dex */
public class SelectScrollPane extends Container {
    private float itemSpace;
    private SelectScrollPaneListener listener;
    private Array<ItemContainer> items = new Array<>();

    public interface SelectScrollPaneListener {
        void clicked(Container container);
    }

    public SelectScrollPane() {
        for (int i = 0; i < 32; i++) {
            addItem(new TestItem());
        }
        this.itemSpace = 64.0f;
        addListener(new ActorGestureListener() { // from class: mobi.sr.game.ui.SelectScrollPane.1
        });
    }

    public void addItem(Container widget) {
        ItemContainer container = new ItemContainer(widget);
        container.pack();
        this.items.add(container);
        addActor(container);
    }

    private static class ItemContainer extends ScaleContainer<Container> {
        public ItemContainer(Container widget) {
            super(widget);
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        float width = getWidth();
        float height = getHeight();
        float centerX = width * 0.5f;
        float centerY = height * 0.5f;
        float offsetY = centerY;
        for (int i = 0; i < this.items.size; i++) {
            ItemContainer container = this.items.get(i);
            container.setX(centerX - (container.getWidth() * 0.5f));
            container.setY(offsetY - container.getHeight());
            offsetY -= container.getHeight() + this.itemSpace;
        }
    }

    public static class TestItem extends Container {
        private Image image;

        public TestItem() {
            TextureAtlas atlas = (TextureAtlas) SRGame.getInstance().getResource().get("atlas/Common.pack");
            this.image = new Image();
            this.image.setFillParent(true);
            this.image.setRegion(atlas.findRegion("buy_upgrade_button"));
            this.image.setScaling(Scaling.stretch);
            addActor(this.image);
            pack();
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefWidth() {
            return 600.0f;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefHeight() {
            return 150.0f;
        }
    }
}
