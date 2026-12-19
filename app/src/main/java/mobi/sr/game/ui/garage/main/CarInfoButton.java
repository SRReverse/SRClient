package mobi.sr.game.ui.garage.main;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.buttons.RoundButtonStyle;
import mobi.sr.game.ui.base.buttons.SRRoundButton;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class CarInfoButton extends SRRoundButton {
    private CarInfoButtonListener listener;

    public interface CarInfoButtonListener extends SRRoundButton.RoundButtonListener {
    }

    private CarInfoButton(String text, RoundButtonStyle style) {
        super(text, style);
        setState(SRRoundButton.RoundButtonState.NORMAL);
    }

    public static CarInfoButton newInstance() {
        TextureAtlas atlas = SRGame.getInstance().getAtlas("atlas/Garage.pack");
        RoundButtonStyle style = new RoundButtonStyle();
        style.icon = new TextureRegionDrawable(atlas.findRegion("icon_main_menu_info"));
        style.iconActive = new TextureRegionDrawable(atlas.findRegion("icon_main_menu_info"));
        style.isLine = false;
        CarInfoButton instance = new CarInfoButton(SRGame.getInstance().getString("L_SHOW_CAR_INFO", new Object[0]), style);
        return instance;
    }

    public void update(UserCar car) {
        User user = SRGame.getInstance().getUser();
        if (user != null && car != null) {
            setState(SRRoundButton.RoundButtonState.NORMAL);
        } else {
            setState(SRRoundButton.RoundButtonState.DISABLED);
        }
    }

    public void setListener(CarInfoButtonListener listener) {
        super.setListener((SRRoundButton.RoundButtonListener) listener);
        this.listener = listener;
    }
}
