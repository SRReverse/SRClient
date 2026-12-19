package mobi.sr.game.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.logic.money.Money;

/* JADX INFO: loaded from: classes3.dex */
public class ExtendCarInfo extends CarInfo {
    private ExtraInfo extraInfo;

    protected ExtendCarInfo() {
        TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        setSize(getPrefWidth(), getPrefHeight());
        this.extraInfo = ExtraInfo.newInstance(atlasCommon, fontTahoma);
        add(this.extraInfo).padLeft(0.0f).padRight(0.0f).padBottom(32.0f).row();
    }

    protected void setPrice(Money price) {
        this.extraInfo.setPrice(price);
    }

    protected void setCheckMoney(boolean isCheckMoney) {
        this.extraInfo.setCheckMoney(isCheckMoney);
    }

    protected void setReqLevel(int level) {
        this.extraInfo.setRequiredLevel(level);
    }

    protected boolean isVisibleExtraInfo() {
        return this.extraInfo.isVisible();
    }

    protected void setVisibleExtraInfo(boolean visible) {
        this.extraInfo.setVisible(visible);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.Table, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return 956.0f;
    }

    public static class ExtraInfo extends MoneyWidget {
        private AdaptiveLabel labelReqLevel;

        protected ExtraInfo(TextureAtlas atlas, MoneyWidget.MoneyWidgetStyle style) {
            super(style, Money.EMPTY, false);
            DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
            setBackground(new TextureRegionDrawable(atlas.findRegion("extend_car_info_price_bg")));
            columnDefaults(1).expand(0, 0);
            center();
            AdaptiveLabel.AdaptiveLabelStyle styleReqLevel = new AdaptiveLabel.AdaptiveLabelStyle();
            styleReqLevel.font = fontTahoma;
            styleReqLevel.fontColor = Color.WHITE;
            styleReqLevel.fontSize = 36.0f;
            this.labelReqLevel = AdaptiveLabel.newInstance(styleReqLevel);
            this.labelReqLevel.setAlignment(1);
        }

        public static ExtraInfo newInstance(TextureAtlas atlas, DistanceFieldFont font) {
            ExtraInfo instance = new ExtraInfo(atlas, MoneyWidget.MoneyWidgetStyle.newFlatDefault());
            return instance;
        }

        public void setRequiredLevel(int level) {
            clear();
            this.labelReqLevel.setFormatText(SRGame.getInstance().getString("L_EXTEND_CAR_INFO_REQ_LEVEL", new Object[0]), Integer.valueOf(level));
            add(this.labelReqLevel);
        }
    }
}
