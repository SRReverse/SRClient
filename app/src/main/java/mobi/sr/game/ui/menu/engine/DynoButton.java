package mobi.sr.game.ui.menu.engine;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.buttons.RoundButtonStyle;
import mobi.sr.game.ui.base.buttons.SRRoundButton;

/* JADX INFO: loaded from: classes3.dex */
public class DynoButton extends SRRoundButton {
    private DynoButtonListener listener;

    public interface DynoButtonListener extends SRRoundButton.RoundButtonListener {
    }

    private DynoButton(String text, RoundButtonStyle style) {
        super(text, style);
        setState(SRRoundButton.RoundButtonState.NORMAL);
    }

    public static DynoButton newInstance() {
        TextureAtlas atlas = SRGame.getInstance().getAtlas("atlas/Garage.pack");
        RoundButtonStyle style = new RoundButtonStyle();
        style.icon = new TextureRegionDrawable(atlas.findRegion("icon_engine_menu_dyno"));
        style.iconActive = new TextureRegionDrawable(atlas.findRegion("icon_engine_menu_dyno"));
        style.isLine = false;
        DynoButton instance = new DynoButton(SRGame.getInstance().getString("L_SHOW_DYNO_STAND", new Object[0]), style);
        return instance;
    }

    public void setListener(DynoButtonListener listener) {
        super.setListener((SRRoundButton.RoundButtonListener) listener);
        this.listener = listener;
    }
}
