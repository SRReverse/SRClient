package mobi.sr.game.ui.menu;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Scaling;
import mobi.sr.game.SRGame;
import mobi.sr.game.stages.GameStage;
import mobi.sr.game.ui.UIUtils;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.base.Image;

/* JADX INFO: loaded from: classes3.dex */
public class BackgroundMenuBase extends MenuBase {
    private Image background;
    private MenuTitle menuTitle;
    private Image shadow;

    public enum BackgroundMenuColor {
        BLUE("menu_bg_blue"),
        GRAY("menu_bg_gray"),
        GREEN("menu_bg_green"),
        RED("menu_bg_red");

        public final String region;

        BackgroundMenuColor(String region) {
            this.region = region;
        }
    }

    public BackgroundMenuBase(GameStage stage) {
        super(stage);
        init();
    }

    public BackgroundMenuBase(GameStage stage, boolean buttonBack) {
        super(stage, buttonBack);
        init();
    }

    private void init() {
        TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
        this.background = new Image();
        this.background.setFillParent(true);
        this.background.setScaling(Scaling.stretch);
        addActorAt(0, this.background);
        this.shadow = new Image();
        this.shadow.setScaling(Scaling.stretch);
        this.shadow.setRegion(atlasCommon.findRegion("header_shadow"));
        addActorAfter(this.background, this.shadow);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        float width = getWidth();
        float height = getHeight();
        this.shadow.setSize(width, this.shadow.getPrefHeight());
        this.shadow.setPosition(0.0f, height - this.shadow.getHeight());
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void show(CompleteHandler handler) {
        super.show(handler);
        this.background.setColor(UIUtils.COLOR_TRANSPARENT_100);
        this.shadow.setColor(UIUtils.COLOR_TRANSPARENT_100);
        this.background.addAction(transparent000Action());
        this.shadow.addAction(transparent000Action());
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void hide(CompleteHandler handler) {
        super.hide(handler);
        this.background.addAction(transparent100Action());
        this.shadow.addAction(transparent100Action());
    }

    public boolean isVisibleShadow() {
        return this.shadow.isVisible();
    }

    public void setVisibleShadow(boolean visible) {
        this.shadow.setVisible(visible);
    }

    public Image getBackground() {
        return this.background;
    }

    public void setBackgroundEmpty() {
        this.background.setEmpty();
    }

    public void setBackground(BackgroundMenuColor color) {
        if (color != null) {
            TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
            this.background.setRegion(atlasCommon != null ? atlasCommon.findRegion(color.region) : null);
        } else {
            this.background.setEmpty();
        }
    }

    public void setBackgroundRegion(TextureRegion region) {
        this.background.setRegion(region);
    }

    public void setBackgroundPatch(NinePatch patch) {
        this.background.setPatch(patch);
    }

    public void setBackgroundTexture(Texture texture) {
        this.background.setTexture(texture);
    }

    public void setBackgroundSprite(Sprite sprite) {
        this.background.setSprite(sprite);
    }

    public void setMenuTitle(MenuTitle menuTitle) {
    }
}
