package mobi.sr.game.ui.garage.main;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import java.util.List;
import mobi.square.common.exception.GameException;
import mobi.sr.game.SRGame;
import mobi.sr.game.event.CanUpgradeCarPartEvent;
import mobi.sr.game.stages.SRStageBase;
import mobi.sr.game.ui.base.buttons.RoundButtonStyle;
import mobi.sr.game.ui.base.buttons.SRRoundButton;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.upgrades.CarUpgrade;
import mobi.sr.logic.car.upgrades.UpgradeSlot;
import mobi.sr.logic.craft.CraftController;
import mobi.sr.logic.items.wrappers.Blueprint;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class UpgradeWindowButton extends SRRoundButton {
    private UpgradeWindowButtonListener listener;

    public interface UpgradeWindowButtonListener extends SRRoundButton.RoundButtonListener {
    }

    private UpgradeWindowButton(String text, RoundButtonStyle style) {
        super(text, style);
        setState(SRRoundButton.RoundButtonState.NORMAL);
    }

    public static UpgradeWindowButton newInstance() {
        TextureAtlas atlas = SRGame.getInstance().getAtlas("atlas/Garage.pack");
        RoundButtonStyle style = new RoundButtonStyle();
        style.icon = new TextureRegionDrawable(atlas.findRegion("icon_main_menu_upgrade_list"));
        style.iconActive = new TextureRegionDrawable(atlas.findRegion("icon_main_menu_upgrade_list_active"));
        style.isLine = true;
        style.isDown = true;
        UpgradeWindowButton instance = new UpgradeWindowButton(SRGame.getInstance().getString("L_SHOW_UPGRADE_WINDOW", new Object[0]), style);
        return instance;
    }

    public void update(UserCar car) {
        User user = SRGame.getInstance().getUser();
        if (user != null && car != null) {
            setState(SRRoundButton.RoundButtonState.NORMAL);
            CraftController craftController = new CraftController(user);
            List<UpgradeSlot<?>> list = car.getSlotsList();
            for (UpgradeSlot<?> upgradeSlot : list) {
                if (!upgradeSlot.isEmpty()) {
                    try {
                        CarUpgrade upgrade = upgradeSlot.getUpgrade();
                        Blueprint blueprint = craftController.getBlueprint(upgrade);
                        if (upgrade.getGrade().isHasNext() && blueprint != null && blueprint.getCount() >= blueprint.getTotalCount()) {
                            setState(SRRoundButton.RoundButtonState.ACTIVE);
                            if (getStage() instanceof SRStageBase) {
                                ((SRStageBase) getStage()).post(new CanUpgradeCarPartEvent(car));
                                return;
                            }
                            return;
                        }
                    } catch (GameException e) {
                        e.printStackTrace();
                    }
                }
            }
            return;
        }
        setState(SRRoundButton.RoundButtonState.DISABLED);
    }

    @Override // mobi.sr.game.ui.base.buttons.SRRoundButton, mobi.sr.game.ui.base.Button, com.badlogic.gdx.scenes.scene2d.ui.Button, com.badlogic.gdx.scenes.scene2d.ui.Table, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void draw(Batch batch, float parentAlpha) {
        super.draw(batch, parentAlpha);
    }

    public void setListener(UpgradeWindowButtonListener listener) {
        super.setListener((SRRoundButton.RoundButtonListener) listener);
        this.listener = listener;
    }
}
