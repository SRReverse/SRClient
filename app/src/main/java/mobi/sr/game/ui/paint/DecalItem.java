package mobi.sr.game.ui.paint;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.Scaling;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.logic.car.base.BaseDecal;

/* JADX INFO: loaded from: classes3.dex */
public class DecalItem extends Container implements Disposable {
    private DecalIcon icon;
    private Image selected;
    private Image frame = new Image();

    protected DecalItem(TextureAtlas atlas) {
        this.frame.setScaling(Scaling.stretch);
        this.frame.setRegion(atlas.findRegion("decal_frame"));
        this.frame.setFillParent(true);
        addActor(this.frame);
        this.icon = DecalIcon.newInstance();
        Table t = new Table();
        t.setFillParent(true);
        t.add(this.icon).prefWidth(0.0f).prefHeight(0.0f).pad(8.0f).grow();
        addActor(t);
        this.selected = new Image();
        this.selected.setScaling(Scaling.stretch);
        this.selected.setRegion(atlas.findRegion("decal_frame_selected"));
        this.selected.setFillParent(true);
        this.selected.setVisible(false);
        addActor(this.selected);
    }

    public static DecalItem newInstance(TextureAtlas atlas) {
        return new DecalItem(atlas);
    }

    public boolean isSelected() {
        return this.selected.isVisible();
    }

    public void setSelected(boolean selected) {
        this.selected.setVisible(selected);
    }

    public BaseDecal getBaseDecal() {
        return this.icon.getBaseDecal();
    }

    public void setBaseDecal(BaseDecal baseDecal) {
        this.icon.setBaseDecal(baseDecal);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return this.frame.getPrefWidth();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return this.frame.getPrefHeight();
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
    }
}
