package mobi.sr.game.ui.header;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import mobi.sr.game.ColorSchema;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Button;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.utils.SRUtils;

/* JADX INFO: loaded from: classes3.dex */
public class HeaderCurrencyButton extends HeaderButton {
    private int gold;
    private Image goldIcon;
    private AdaptiveLabel goldLabel;
    private int money;
    private Image moneyIcon;
    private AdaptiveLabel moneyLabel;

    public HeaderCurrencyButton(TextureAtlas atlas, Button.ButtonStyle style) {
        super(style);
        this.money = 0;
        this.gold = 0;
        this.moneyIcon = new Image(atlas.findRegion("icon_money_active_32px"));
        this.goldIcon = new Image(atlas.findRegion("icon_dollar_active_32px"));
        this.moneyLabel = AdaptiveLabel.newInstance("--", SRGame.getInstance().getFontSairaExtraCondencedSemiBold(), ColorSchema.MONEY_COLOR, 38.0f);
        this.moneyLabel.setAlignment(16);
        this.goldLabel = AdaptiveLabel.newInstance("--", SRGame.getInstance().getFontSairaExtraCondencedSemiBold(), ColorSchema.GOLD_COLOR, 38.0f);
        this.goldLabel.setAlignment(16);
        add(this.moneyIcon).padLeft(26.0f).bottom();
        add(this.moneyLabel).growX().padRight(20.0f).bottom().row();
        add(this.goldIcon).padLeft(26.0f).top();
        add(this.goldLabel).growX().padRight(20.0f).top();
    }

    public void updateMoney(int money, int gold) {
        if (this.money != money || this.gold != gold) {
            this.money = money;
            this.gold = gold;
            updateLabel();
        }
    }

    @Override // mobi.sr.game.ui.header.HeaderButton
    protected void updateLabel() {
        if (isVisible()) {
            this.moneyLabel.setText(SRUtils.formatNumber(this.money));
            this.goldLabel.setText(SRUtils.formatNumber(this.gold));
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Table
    public void reset() {
        this.money = 0;
        this.gold = 0;
        this.moneyLabel.setText("--");
        this.goldLabel.setText("--");
    }

    public static HeaderCurrencyButton newInstance(TextureAtlas atlas) {
        Button.ButtonStyle style = new Button.ButtonStyle(new NinePatchDrawable(atlas.createPatch("header_money_button_active")), new NinePatchDrawable(atlas.createPatch("header_money_button_down")), new NinePatchDrawable(atlas.createPatch("header_money_button_active")));
        HeaderCurrencyButton instance = new HeaderCurrencyButton(atlas, style);
        return instance;
    }

    @Override // mobi.sr.game.ui.header.HeaderButton, com.badlogic.gdx.scenes.scene2d.Actor
    public float getWidth() {
        return (isVisible() && isShown()) ? 252.0f : 0.0f;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Button, com.badlogic.gdx.scenes.scene2d.ui.Table, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return getWidth();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Actor
    public float getHeight() {
        return 94.0f;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Button, com.badlogic.gdx.scenes.scene2d.ui.Table, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return getHeight();
    }
}
