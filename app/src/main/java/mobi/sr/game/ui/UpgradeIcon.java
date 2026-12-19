package mobi.sr.game.ui;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.utils.Scaling;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;

/* JADX INFO: loaded from: classes3.dex */
public class UpgradeIcon extends Container {
    private boolean base;
    private Image icon;
    private EffectImage light;
    private ShaderProgram shaderGray;

    public UpgradeIcon() {
        this(null);
    }

    public UpgradeIcon(String icon) {
        this.icon = new Image();
        this.icon.setScaling(Scaling.fit);
        this.icon.setFillParent(true);
        addActor(this.icon);
        this.light = new EffectImage();
        this.light.setFillParent(true);
        this.light.setScaling(Scaling.fit);
        this.light.setEffectType(EffectImageType.SCREEN);
        addActor(this.light);
        this.base = false;
        this.shaderGray = SRGame.getInstance().getShaderGray();
        setIcon(icon);
    }

    public static UpgradeIcon newInstance() {
        UpgradeIcon instance = new UpgradeIcon();
        return instance;
    }

    public static UpgradeIcon newInstance(String icon) {
        UpgradeIcon instance = new UpgradeIcon(icon);
        return instance;
    }

    public void setIcon(String icon) {
        if (icon != null && !icon.isEmpty()) {
            TextureAtlas atlas = SRGame.getInstance().getAtlasUpgradeIcons();
            this.icon.setSprite(atlas.createSprite(icon + "_icon"));
            this.light.setSprite(atlas.createSprite(icon + "_light"));
        } else {
            this.icon.setEmpty();
            this.light.setEmpty();
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void draw(Batch batch, float parentAlpha) {
        if (this.icon.getDrawable() != null) {
            if (this.base) {
                batch.setShader(this.shaderGray);
                super.draw(batch, parentAlpha * 0.85f);
                batch.setShader(null);
                return;
            }
            super.draw(batch, parentAlpha);
        }
    }

    public boolean isBase() {
        return this.base;
    }

    public void setBase(boolean base) {
        this.base = base;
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
