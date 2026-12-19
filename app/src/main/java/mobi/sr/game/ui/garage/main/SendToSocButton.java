package mobi.sr.game.ui.garage.main;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.buttons.RoundButtonStyle;
import mobi.sr.game.ui.base.buttons.SRRoundButton;

/* JADX INFO: loaded from: classes3.dex */
public class SendToSocButton extends SRRoundButton {
    protected SendToSocButton(String text, RoundButtonStyle style) {
        super(text, style);
        setState(SRRoundButton.RoundButtonState.NORMAL);
    }

    public static SendToSocButton newInstance() {
        TextureAtlas atlas = SRGame.getInstance().getAtlas("atlas/Garage.pack");
        RoundButtonStyle style = new RoundButtonStyle();
        style.icon = new TextureRegionDrawable(atlas.findRegion("icon_main_menu_screenshot_up"));
        style.iconActive = new TextureRegionDrawable(atlas.findRegion("icon_main_menu_screenshot_down"));
        style.isLine = false;
        SendToSocButton instance = new SendToSocButton("", style);
        return instance;
    }
}
