package mobi.sr.game.ui.header;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.game.ui.base.Button;

/* JADX INFO: loaded from: classes3.dex */
public class BackButton extends HeaderButton {
    private BackButton(Button.ButtonStyle style) {
        super(style);
        showCorner(false);
    }

    public static BackButton newInstance(TextureAtlas atlas) {
        Button.ButtonStyle style = new Button.ButtonStyle();
        style.up = new TextureRegionDrawable(atlas.findRegion("button_back_active"));
        style.down = new TextureRegionDrawable(atlas.findRegion("button_back_down"));
        style.disabled = new TextureRegionDrawable(atlas.findRegion("button_back_disabled"));
        BackButton instance = new BackButton(style);
        return instance;
    }
}
