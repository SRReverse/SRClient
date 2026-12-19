package mobi.sr.game.ui.base;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;

/* JADX INFO: loaded from: classes3.dex */
public class BackgroundTable extends Container {
    private float prefHeight;
    private float prefWidth;
    private Table root;
    private Image background = new Image();

    public BackgroundTable() {
        this.background.setFillParent(true);
        this.background.setMinPref(true);
        addActor(this.background);
        this.root = new Table();
        this.root.setFillParent(true);
        addActor(this.root);
        this.prefWidth = 0.0f;
        this.prefHeight = 0.0f;
    }

    public void setEmpty() {
        this.background.setEmpty();
    }

    public void setRegion(TextureRegion region) {
        this.background.setRegion(region);
    }

    public void setPatch(NinePatch patch) {
        this.background.setPatch(patch);
    }

    public void setTexture(Texture texture) {
        this.background.setTexture(texture);
    }

    public void setSprite(Sprite sprite) {
        this.background.setSprite(sprite);
    }

    public void setDrawable(Drawable drawable) {
        this.background.setDrawable(drawable);
    }

    public Drawable getDrawable() {
        return this.background.getDrawable();
    }

    public Image getBackground() {
        return this.background;
    }

    public Table getRoot() {
        return this.root;
    }

    public void setPrefWidth(float prefWidth) {
        this.prefWidth = prefWidth;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        float widgetPrefWidth = Math.max(this.background.getPrefWidth(), this.root.getPrefWidth());
        return Math.max(this.prefWidth, widgetPrefWidth);
    }

    public void setPrefHeight(float prefHeight) {
        this.prefHeight = prefHeight;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        float widgetPrefHeight = Math.max(this.background.getPrefHeight(), this.root.getPrefHeight());
        return Math.max(this.prefHeight, widgetPrefHeight);
    }
}
