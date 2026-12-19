package mobi.sr.game.ui.carinfo;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import mobi.sr.game.ColorSchema;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Image;

/* JADX INFO: loaded from: classes3.dex */
public class GearItem extends Table {
    private AdaptiveLabel gear;
    private Image gearboxImage;

    public GearItem() {
        TextureAtlas common = SRGame.getInstance().getAtlasCommon();
        Image bg = new Image(common.findRegion("car_main_info_item_bg"));
        bg.setFillParent(true);
        addActor(bg);
        this.gearboxImage = new Image(common.findRegion("icon_gearbox"));
        this.gear = AdaptiveLabel.newInstance("--", SRGame.getInstance().getFontSairaExtraCondencedSemiBold(), ColorSchema.HEADER_WHITE_COLOR, 54.0f);
        this.gear.setAlignment(8);
        padLeft(10.0f);
        add(this.gearboxImage).right();
        add(this.gear).width(50.0f);
    }

    public void setGears(int gears) {
        this.gear.setText(String.valueOf(gears));
    }
}
