package mobi.sr.game.ui.race.control;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.game.res.SRAtlasNames;
import mobi.sr.game.ui.base.buttons.RoundButtonStyle;
import mobi.sr.game.ui.base.buttons.SRRoundButton;

/* JADX INFO: loaded from: classes3.dex */
public class GearSelectButton extends SRRoundButton {
    protected GearSelectButton(String text, RoundButtonStyle style) {
        super(text, style);
        setState(SRRoundButton.RoundButtonState.NORMAL);
    }

    public static GearSelectButton newInstance() {
        TextureAtlas atlas = SRGame.getInstance().getAtlas(SRAtlasNames.RACE);
        RoundButtonStyle style = new RoundButtonStyle();
        style.locked = new TextureRegionDrawable(atlas.findRegion("gear_select_button_up"));
        style.active = new TextureRegionDrawable(atlas.findRegion("gear_select_button_up"));
        style.normal = new TextureRegionDrawable(atlas.findRegion("gear_select_button_up"));
        style.isLine = false;
        style.width = 124.0f;
        style.height = 124.0f;
        GearSelectButton instance = new GearSelectButton("", style);
        return instance;
    }
}
