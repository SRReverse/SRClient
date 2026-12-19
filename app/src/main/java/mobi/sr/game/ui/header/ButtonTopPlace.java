package mobi.sr.game.ui.header;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.game.ColorSchema;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Button;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.utils.SRUtils;

/* JADX INFO: loaded from: classes3.dex */
public class ButtonTopPlace extends HeaderButton {
    private Image icon;
    private AdaptiveLabel label;
    private int place;

    private ButtonTopPlace(TextureAtlas atlas, Button.ButtonStyle style) {
        super(style);
        this.icon = new Image(atlas.findRegion("icon_position_active"));
        add(this.icon).padLeft(10.0f);
        this.label = AdaptiveLabel.newInstance("--", SRGame.getInstance().getFontSairaExtraCondencedSemiBold(), ColorSchema.HEADER_WHITE_COLOR, 54.0f);
        this.label.setAlignment(16);
        add(this.label).growX().padRight(20.0f);
    }

    public void setPlace(int place) {
        if (this.place != place) {
            this.place = place;
            updateLabel();
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Table
    public void reset() {
        this.place = 0;
        this.label.setText("--");
    }

    @Override // mobi.sr.game.ui.header.HeaderButton
    protected void updateLabel() {
        if (isVisible()) {
            if (this.place > 0) {
                this.label.setText(SRUtils.formatNumber(this.place));
            } else {
                reset();
            }
        }
    }

    public Image getIcon() {
        return this.icon;
    }

    public static ButtonTopPlace newInstance(TextureAtlas atlas) {
        Button.ButtonStyle style = new Button.ButtonStyle();
        style.up = new TextureRegionDrawable(atlas.findRegion("header_right_panel_button_active"));
        style.down = new TextureRegionDrawable(atlas.findRegion("header_right_panel_button_down"));
        style.disabled = new TextureRegionDrawable(atlas.findRegion("header_right_panel_button_active"));
        ButtonTopPlace instance = new ButtonTopPlace(atlas, style);
        return instance;
    }
}
