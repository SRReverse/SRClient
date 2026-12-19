package mobi.sr.game.ui.paint;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.utils.Scaling;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.logic.car.base.BaseDecal;

/* JADX INFO: loaded from: classes3.dex */
public class DecalIcon extends Container {
    private BaseDecal baseDecal;
    private Image icon;

    protected DecalIcon() {
        this(null);
    }

    protected DecalIcon(String icon) {
        this.icon = new Image();
        this.icon.setScaling(Scaling.fit);
        this.icon.setFillParent(true);
        addActor(this.icon);
        setIcon(icon);
    }

    public static DecalIcon newInstance() {
        DecalIcon instance = new DecalIcon();
        return instance;
    }

    public static DecalIcon newInstance(String icon) {
        DecalIcon instance = new DecalIcon(icon);
        return instance;
    }

    private void setIcon(String icon) {
        if (icon != null && !icon.isEmpty()) {
            TextureAtlas atlasDecalIcons = SRGame.getInstance().getAtlas("atlas/DecalIcons.pack");
            this.icon.setSprite(atlasDecalIcons.createSprite(icon));
        } else {
            this.icon.setEmpty();
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void draw(Batch batch, float parentAlpha) {
        if (this.icon.getDrawable() != null) {
            super.draw(batch, parentAlpha);
        }
    }

    public BaseDecal getBaseDecal() {
        return this.baseDecal;
    }

    public void setBaseDecal(BaseDecal baseDecal) {
        this.baseDecal = baseDecal;
        setIcon(baseDecal != null ? baseDecal.getIcon() : null);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getMinWidth() {
        return 0.0f;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getMinHeight() {
        return 0.0f;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return this.icon.getPrefWidth();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return this.icon.getPrefHeight();
    }
}
