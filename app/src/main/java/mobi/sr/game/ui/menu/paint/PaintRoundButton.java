package mobi.sr.game.ui.menu.paint;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.buttons.RoundButtonStyle;
import mobi.sr.game.ui.base.buttons.SRRoundButton;

/* JADX INFO: loaded from: classes3.dex */
public class PaintRoundButton extends SRRoundButton {
    protected PaintRoundButton(String text, RoundButtonStyle style) {
        super(text, style);
        setState(SRRoundButton.RoundButtonState.DISABLED);
    }

    public static PaintRoundButton newInstancePlus() {
        TextureAtlas atlas = SRGame.getInstance().getAtlas("atlas/Paint.pack");
        RoundButtonStyle style = new RoundButtonStyle();
        style.icon = new TextureRegionDrawable(atlas.findRegion("icon_plus"));
        style.iconActive = new TextureRegionDrawable(atlas.findRegion("icon_plus"));
        style.isLine = false;
        style.shaderEffect = false;
        PaintRoundButton instance = new PaintRoundButton("", style);
        return instance;
    }

    public static PaintRoundButton newInstanceMinus() {
        TextureAtlas atlas = SRGame.getInstance().getAtlas("atlas/Paint.pack");
        RoundButtonStyle style = new RoundButtonStyle();
        style.icon = new TextureRegionDrawable(atlas.findRegion("icon_minus"));
        style.iconActive = new TextureRegionDrawable(atlas.findRegion("icon_minus"));
        style.isLine = false;
        style.shaderEffect = false;
        PaintRoundButton instance = new PaintRoundButton("", style);
        return instance;
    }

    public static PaintRoundButton newInstanceRotateLeft() {
        TextureAtlas atlas = SRGame.getInstance().getAtlas("atlas/Paint.pack");
        RoundButtonStyle style = new RoundButtonStyle();
        style.icon = new TextureRegionDrawable(atlas.findRegion("icon_rotate_left"));
        style.iconActive = new TextureRegionDrawable(atlas.findRegion("icon_rotate_left"));
        style.isLine = false;
        style.shaderEffect = false;
        PaintRoundButton instance = new PaintRoundButton("", style);
        return instance;
    }

    public static PaintRoundButton newInstanceRotateRight() {
        TextureAtlas atlas = SRGame.getInstance().getAtlas("atlas/Paint.pack");
        RoundButtonStyle style = new RoundButtonStyle();
        style.icon = new TextureRegionDrawable(atlas.findRegion("icon_rotate_right"));
        style.iconActive = new TextureRegionDrawable(atlas.findRegion("icon_rotate_right"));
        style.isLine = false;
        style.shaderEffect = false;
        PaintRoundButton instance = new PaintRoundButton("", style);
        return instance;
    }

    public static PaintRoundButton newInstanceUp() {
        TextureAtlas atlas = SRGame.getInstance().getAtlas("atlas/Paint.pack");
        RoundButtonStyle style = new RoundButtonStyle();
        style.icon = new TextureRegionDrawable(atlas.findRegion("icon_up"));
        style.iconActive = new TextureRegionDrawable(atlas.findRegion("icon_up"));
        style.isLine = false;
        style.shaderEffect = false;
        PaintRoundButton instance = new PaintRoundButton("", style);
        return instance;
    }

    public static PaintRoundButton newInstanceDown() {
        TextureAtlas atlas = SRGame.getInstance().getAtlas("atlas/Paint.pack");
        RoundButtonStyle style = new RoundButtonStyle();
        style.icon = new TextureRegionDrawable(atlas.findRegion("icon_down"));
        style.iconActive = new TextureRegionDrawable(atlas.findRegion("icon_down"));
        style.isLine = false;
        style.shaderEffect = false;
        PaintRoundButton instance = new PaintRoundButton("", style);
        return instance;
    }

    public static PaintRoundButton newInstanceLeft() {
        TextureAtlas atlas = SRGame.getInstance().getAtlas("atlas/Paint.pack");
        RoundButtonStyle style = new RoundButtonStyle();
        style.icon = new TextureRegionDrawable(atlas.findRegion("icon_left"));
        style.iconActive = new TextureRegionDrawable(atlas.findRegion("icon_left"));
        style.isLine = false;
        style.shaderEffect = false;
        PaintRoundButton instance = new PaintRoundButton("", style);
        return instance;
    }

    public static PaintRoundButton newInstanceRight() {
        TextureAtlas atlas = SRGame.getInstance().getAtlas("atlas/Paint.pack");
        RoundButtonStyle style = new RoundButtonStyle();
        style.icon = new TextureRegionDrawable(atlas.findRegion("icon_right"));
        style.iconActive = new TextureRegionDrawable(atlas.findRegion("icon_right"));
        style.isLine = false;
        style.shaderEffect = false;
        PaintRoundButton instance = new PaintRoundButton("", style);
        return instance;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Actor
    public float getWidth() {
        return 233.0f;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Actor
    public float getHeight() {
        return 233.0f;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Button, com.badlogic.gdx.scenes.scene2d.ui.Table, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return getWidth();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Button, com.badlogic.gdx.scenes.scene2d.ui.Table, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return getHeight();
    }
}
