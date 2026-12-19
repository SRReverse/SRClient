package mobi.sr.game.ui.header;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.game.ui.base.Button;
import mobi.sr.game.ui.base.Image;

/* JADX INFO: loaded from: classes3.dex */
public class GarageButton extends HeaderButton {
    protected GarageButton(TextureAtlas atlas, Button.ButtonStyle style) {
        super(style);
        Image icon = new Image(atlas.findRegion("icon_garage_active"));
        icon.setTouchable(Touchable.disabled);
        addActor(icon);
        icon.setFillParent(true);
        showCorner(false);
    }

    public static GarageButton newInstance(TextureAtlas atlas) {
        Button.ButtonStyle style = new Button.ButtonStyle();
        style.up = new TextureRegionDrawable(atlas.findRegion("header_left_panel_button_active"));
        style.down = new TextureRegionDrawable(atlas.findRegion("header_left_panel_button_down"));
        style.disabled = new TextureRegionDrawable(atlas.findRegion("header_left_panel_button_active"));
        GarageButton instance = new GarageButton(atlas, style);
        return instance;
    }
}
