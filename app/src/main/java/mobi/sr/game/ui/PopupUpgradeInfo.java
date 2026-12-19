package mobi.sr.game.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.logic.car.upgrades.CarUpgrade;
import mobi.sr.logic.car.upgrades.Upgrade;

/* JADX INFO: loaded from: classes3.dex */
public class PopupUpgradeInfo extends UpgradeDescriptionWidget {
    private final UpgradeWidget<? extends Upgrade> parent;

    protected PopupUpgradeInfo(UpgradeWidget<? extends Upgrade> parent) {
        if (parent == null) {
            throw new IllegalArgumentException("parent cannot be null");
        }
        TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        this.parent = parent;
        setPatch(atlasCommon.createPatch("popup_info_bg"));
        AdaptiveLabel.AdaptiveLabelStyle styleTitle = new AdaptiveLabel.AdaptiveLabelStyle();
        styleTitle.font = fontTahoma;
        styleTitle.fontColor = Color.WHITE;
        styleTitle.fontSize = 40.0f;
        getTitleLabel().setStyle(styleTitle);
        AdaptiveLabel.AdaptiveLabelStyle styleDesc = new AdaptiveLabel.AdaptiveLabelStyle();
        styleDesc.font = fontTahoma;
        styleDesc.fontColor = Color.valueOf("b8ffc2");
        styleDesc.fontSize = 28.0f;
        getDescLabel().setStyle(styleDesc);
        setPrefWidth(430.0f);
        setPrefHeight(150.0f);
        getRoot().pad(20.0f);
        updateWidget();
    }

    public static PopupUpgradeInfo newInstance(UpgradeWidget<? extends Upgrade> parent) {
        PopupUpgradeInfo instance = new PopupUpgradeInfo(parent);
        return instance;
    }

    @Override // mobi.sr.game.ui.UpgradeDescriptionWidget, mobi.sr.game.ui.base.Container, mobi.sr.game.ui.base.IUpdatableWidget
    public void updateWidget() {
        UpgradeWidget<?> source;
        CarUpgrade carUpgrade = this.parent.getCarUpgrade();
        Upgrade upgrade = this.parent.getUpgrade();
        if (carUpgrade != null) {
            setCarUpgrade(carUpgrade);
        } else if (upgrade != null) {
            setUpgrade(upgrade);
        } else {
            setUpgrade(null);
        }
        UpgradeWidget.UpgradeComparatorSource comparatorSource = this.parent.getComparatorSource();
        if (comparatorSource != null && (source = comparatorSource.getCompareSource(this.parent)) != null && source != this.parent && source.getUpgradeType() == this.parent.getUpgradeType()) {
            setDifference(source.getUpgrade());
        } else {
            setDifference(null);
        }
        setAddPrice(false);
        setSellPrice(this.parent.isSellPrice());
        super.updateWidget();
        if (getUpgrade() != null) {
            setVisibleDesc(true);
            setDesc(SRGame.getInstance().getUpgradeDesc(getUpgrade()));
        }
    }
}
