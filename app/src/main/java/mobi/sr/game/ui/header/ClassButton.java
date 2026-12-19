package mobi.sr.game.ui.header;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.Button;
import mobi.sr.game.ui.base.Image;

/* JADX INFO: loaded from: classes3.dex */
public class ClassButton extends HeaderButton {
    private String carClass;
    private Image icon;

    private ClassButton(TextureAtlas atlas, Button.ButtonStyle style) {
        super(style);
        this.carClass = "a";
        this.icon = new Image(atlas.findRegion("car_class_a_large"));
        add(this.icon).width(70.0f).height(70.0f);
        showCorner(false);
    }

    public static ClassButton newInstance(TextureAtlas atlas) {
        Button.ButtonStyle style = new Button.ButtonStyle();
        style.up = new TextureRegionDrawable(atlas.findRegion("header_left_panel_button_active"));
        style.down = new TextureRegionDrawable(atlas.findRegion("header_left_panel_button_down"));
        style.disabled = new TextureRegionDrawable(atlas.findRegion("header_left_panel_button_active"));
        ClassButton instance = new ClassButton(atlas, style);
        return instance;
    }

    public void update(String carClass) {
        this.carClass = carClass;
        updateLabel();
    }

    @Override // mobi.sr.game.ui.header.HeaderButton
    protected void updateLabel() {
        if (isVisible()) {
            TextureAtlas atlas = SRGame.getInstance().getAtlasCommon();
            this.icon.setDrawable(new TextureRegionDrawable(atlas.findRegion("car_class_" + this.carClass.toLowerCase() + "_large")));
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Table
    public void reset() {
        this.carClass = "a";
        updateLabel();
    }
}
