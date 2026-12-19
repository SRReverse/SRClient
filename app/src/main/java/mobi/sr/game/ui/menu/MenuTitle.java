package mobi.sr.game.ui.menu;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.AdaptiveLabel;

/* JADX INFO: loaded from: classes3.dex */
public class MenuTitle extends AdaptiveLabel {
    public static final float FILL_X = 0.6f;

    public enum MenuTitleColor {
        ORANGE("menu_title_bg_orange", new Color(-961936897)),
        BLUE("menu_title_bg_blue", Color.WHITE),
        GRAY("menu_title_bg_gray", Color.WHITE),
        LIGHT_GREEN("menu_title_bg_light_green", Color.WHITE);

        public final Color color;
        public final String region;

        MenuTitleColor(String region, Color color) {
            this.region = region;
            this.color = color;
        }
    }

    private MenuTitle(CharSequence text, AdaptiveLabel.AdaptiveLabelStyle style) {
        super(text, style);
    }

    public static MenuTitle newInstance(MenuTitleColor color, String text) {
        AdaptiveLabel.AdaptiveLabelStyle style = new AdaptiveLabel.AdaptiveLabelStyle();
        style.font = SRGame.getInstance().getFontNeuropol();
        style.fontSize = 24.0f;
        style.fontColor = color.color;
        style.background = new NinePatchDrawable(SRGame.getInstance().getAtlasCommon().createPatch(color.region));
        MenuTitle instance = new MenuTitle(text, style);
        instance.setAlignment(1);
        return instance;
    }

    @Override // mobi.sr.game.ui.base.AdaptiveLabel, com.badlogic.gdx.scenes.scene2d.ui.Label, com.badlogic.gdx.scenes.scene2d.ui.Widget, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return Math.max(super.getPrefHeight(), 120.0f);
    }
}
