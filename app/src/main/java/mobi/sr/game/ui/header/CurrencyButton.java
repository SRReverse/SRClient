package mobi.sr.game.ui.header;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.facebook.appevents.AppEventsConstants;
import mobi.sr.game.ColorSchema;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Button;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.utils.SRUtils;

/* JADX INFO: loaded from: classes3.dex */
public class CurrencyButton extends HeaderButton {
    private Image icon;
    private AdaptiveLabel label;
    private int value;

    private CurrencyButton(TextureAtlas atlas, String iconName, Button.ButtonStyle style) {
        super(style);
        this.value = 0;
        this.icon = new Image(atlas.findRegion(iconName));
        this.label = AdaptiveLabel.newInstance(AppEventsConstants.EVENT_PARAM_VALUE_NO, SRGame.getInstance().getFontSairaExtraCondencedSemiBold(), ColorSchema.HEADER_WHITE_COLOR, 54.0f);
        this.label.setAlignment(16);
        add(this.icon).padLeft(15.0f);
        add(this.label).growX().padRight(15.0f);
    }

    public static CurrencyButton newInstance(TextureAtlas atlas, String icon) {
        Button.ButtonStyle style = new Button.ButtonStyle();
        style.up = new NinePatchDrawable(atlas.createPatch("header_money_button_active"));
        style.down = new NinePatchDrawable(atlas.createPatch("header_money_button_down"));
        style.disabled = new NinePatchDrawable(atlas.createPatch("header_money_button_active"));
        CurrencyButton instance = new CurrencyButton(atlas, icon, style);
        return instance;
    }

    public void setValue(int value) {
        if (this.value != value) {
            this.value = value;
            updateLabel();
        }
    }

    @Override // mobi.sr.game.ui.header.HeaderButton
    protected void updateLabel() {
        if (isVisible()) {
            this.label.setText(SRUtils.formatNumber(this.value));
        }
    }

    public void setTextColor(Color color) {
        this.label.getStyle().fontColor = color;
    }
}
