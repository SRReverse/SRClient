package mobi.sr.game.ui.menu.dyno;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.game.res.SRAtlasNames;
import mobi.sr.game.ui.base.buttons.RoundButtonStyle;
import mobi.sr.game.ui.base.buttons.SRRoundButton;

/* JADX INFO: loaded from: classes3.dex */
class TransmissionConfigButton extends SRRoundButton {
    private ConfigTransmissionButtonListener listener;

    interface ConfigTransmissionButtonListener extends SRRoundButton.RoundButtonListener {
    }

    private TransmissionConfigButton(String text, RoundButtonStyle style) {
        super(text, style);
        setState(SRRoundButton.RoundButtonState.NORMAL);
    }

    public static TransmissionConfigButton newInstance() {
        TextureAtlas atlas = SRGame.getInstance().getAtlas(SRAtlasNames.DYNO);
        RoundButtonStyle style = new RoundButtonStyle(true);
        style.icon = new TextureRegionDrawable(atlas.findRegion("icon_transmission_config"));
        style.iconActive = new TextureRegionDrawable(atlas.findRegion("icon_transmission_config"));
        style.angle = 110.0f;
        TransmissionConfigButton instance = new TransmissionConfigButton(SRGame.getInstance().getString("L_SHOW_TRANSMISSION_CONFIG", new Object[0]), style);
        return instance;
    }

    public void setListener(ConfigTransmissionButtonListener listener) {
        super.setListener((SRRoundButton.RoundButtonListener) listener);
        this.listener = listener;
    }
}
