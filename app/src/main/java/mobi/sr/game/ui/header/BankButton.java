package mobi.sr.game.ui.header;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.game.ui.base.Button;

/* JADX INFO: loaded from: classes3.dex */
public class BankButton extends HeaderButton {
    private BankButton(Button.ButtonStyle style) {
        super(style);
        showCorner(false);
    }

    public static BankButton newInstance(TextureAtlas atlas) {
        Button.ButtonStyle style = new Button.ButtonStyle(new TextureRegionDrawable(atlas.findRegion("button_bank_active")), new TextureRegionDrawable(atlas.findRegion("button_bank_down")), new TextureRegionDrawable(atlas.findRegion("button_bank_active")));
        style.disabled = new TextureRegionDrawable(atlas.findRegion("button_bank_disabled"));
        BankButton instance = new BankButton(style);
        return instance;
    }
}
