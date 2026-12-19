package mobi.sr.game.ui.header;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.game.ColorSchema;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Button;
import mobi.sr.game.utils.SRUtils;

/* JADX INFO: loaded from: classes3.dex */
public class HPButton extends HeaderButton {
    private int hp;
    private AdaptiveLabel label;
    private AdaptiveLabel labelHP;

    private HPButton(Button.ButtonStyle style) {
        super(style);
        this.hp = 0;
        Table t = new Table();
        t.setFillParent(true);
        t.setTouchable(Touchable.enabled);
        this.label = AdaptiveLabel.newInstance("--", SRGame.getInstance().getFontSairaExtraCondencedSemiBold(), ColorSchema.HEADER_WHITE_COLOR, 54.0f);
        this.label.setAlignment(16);
        t.add(this.label).growX().bottom();
        this.labelHP = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_HEADER_HP", new Object[0]), SRGame.getInstance().getFontCenturyGothicRegular(), ColorSchema.HEADER_WHITE_COLOR, 32.0f);
        this.labelHP.setAlignment(8);
        t.add(this.labelHP).growX().padLeft(10.0f).bottom();
        add(t).grow();
    }

    public void updateHp(float value) {
        this.hp = Math.round(value);
        updateLabel();
    }

    @Override // mobi.sr.game.ui.header.HeaderButton
    protected void updateLabel() {
        if (isVisible()) {
            this.label.setText(SRUtils.formatNumber(this.hp));
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Table
    public void reset() {
        this.label.setText("--");
    }

    public static HPButton newInstance(TextureAtlas atlas) {
        Button.ButtonStyle style = new Button.ButtonStyle();
        style.up = new TextureRegionDrawable(atlas.findRegion("button_hp_active"));
        style.down = new TextureRegionDrawable(atlas.findRegion("button_hp_down"));
        style.disabled = new TextureRegionDrawable(atlas.findRegion("button_hp_active"));
        HPButton instance = new HPButton(style);
        return instance;
    }

    @Override // mobi.sr.game.ui.header.HeaderButton, com.badlogic.gdx.scenes.scene2d.Actor
    public float getWidth() {
        return (isVisible() && isShown()) ? 180.0f : 0.0f;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Button, com.badlogic.gdx.scenes.scene2d.ui.Table, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return getWidth();
    }
}
