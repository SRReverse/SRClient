package mobi.sr.game.ui.garage.improve;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.UpgradeDescriptionWidget;
import mobi.sr.game.ui.UpgradeWidget;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.BackgroundTable;
import mobi.sr.game.ui.frame.UpgradeFrame;
import mobi.sr.game.utils.SRUtils;
import mobi.sr.logic.car.upgrades.CarUpgrade;

/* JADX INFO: loaded from: classes3.dex */
public class ImprovedUpgradeFrameWidget extends BackgroundTable {
    private AdaptiveLabel labelChance;
    private AdaptiveLabel labelChanceValue;
    private AdaptiveLabel labelMax;
    private AdaptiveLabel labelNoBlueprints;
    private Table tableChance;
    private UpgradeDescriptionWidget upgradeDescriptionWidget;
    private UpgradeFrame<?> upgradeFrame;
    private UpgradeWidget<?> upgradeWidget;

    private ImprovedUpgradeFrameWidget() {
        TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        setPatch(atlasCommon.createPatch("frame_blue_bg"));
        setPrefWidth(880.0f);
        setPrefHeight(426.0f);
        getRoot().pad(12.0f);
        pack();
        this.upgradeWidget = UpgradeWidget.newInstance();
        this.upgradeFrame = UpgradeFrame.newInstance();
        this.upgradeFrame.setUpgradeWidget(this.upgradeWidget);
        this.upgradeDescriptionWidget = UpgradeDescriptionWidget.newInstance();
        this.upgradeDescriptionWidget.setVisibleTitle(false);
        this.upgradeDescriptionWidget.setAddPrice(false);
        this.tableChance = new Table();
        AdaptiveLabel.AdaptiveLabelStyle styleLabel = new AdaptiveLabel.AdaptiveLabelStyle();
        styleLabel.font = fontTahoma;
        styleLabel.fontColor = Color.WHITE;
        styleLabel.fontSize = 32.0f;
        this.labelChance = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_IMPROVED_UPGRADE_FRAME_WIDGET_SUCCESS_PERCENT", new Object[0]), styleLabel);
        AdaptiveLabel.AdaptiveLabelStyle styleChanceValue = new AdaptiveLabel.AdaptiveLabelStyle();
        styleChanceValue.font = fontTahoma;
        styleChanceValue.fontColor = new Color(-19499009);
        styleChanceValue.fontSize = 64.0f;
        this.labelChanceValue = AdaptiveLabel.newInstance(styleChanceValue);
        this.tableChance.add(this.labelChance).padBottom(12.0f).row();
        this.tableChance.add(this.labelChanceValue);
        this.labelNoBlueprints = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_IMPROVED_UPGRADE_FRAME_WIDGET_NO_BLUEPRINT", new Object[0]), styleLabel);
        this.labelNoBlueprints.setAlignment(1);
        this.labelMax = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_IMPROVED_UPGRADE_FRAME_WIDGET_MAX", new Object[0]), styleLabel);
        this.labelMax.setAlignment(1);
    }

    public static ImprovedUpgradeFrameWidget newInstance() {
        ImprovedUpgradeFrameWidget instance = new ImprovedUpgradeFrameWidget();
        return instance;
    }

    public void showEmpty() {
        Table root = getRoot();
        root.clear();
    }

    public void showNextCarUpgrade(CarUpgrade carUpgrade, CarUpgrade nextCarUpgrade, float chance) {
        Table root = getRoot();
        root.clear();
        this.upgradeWidget.setCarUpgrade(nextCarUpgrade);
        this.upgradeDescriptionWidget.setCarUpgrade(nextCarUpgrade);
        this.upgradeDescriptionWidget.setDifference(carUpgrade.getBaseUpgrade());
        this.upgradeDescriptionWidget.updateWidget();
        root.top();
        root.add(this.upgradeFrame).size(250.0f).top();
        root.add(this.upgradeDescriptionWidget).growX().top().row();
        if (chance > 0.0f) {
            this.labelChanceValue.setText(SRUtils.formatFloat0(100.0f * chance) + "%");
            root.add(this.tableChance);
        }
    }

    public void showNoBlueprints() {
        Table root = getRoot();
        root.clear();
        root.center();
        root.add(this.labelNoBlueprints);
    }

    public void showMax() {
        Table root = getRoot();
        root.clear();
        root.center();
        root.add(this.labelMax);
    }

    public UpgradeDescriptionWidget getUpgradeDescriptionWidget() {
        return this.upgradeDescriptionWidget;
    }

    public void setComparatorSource(UpgradeWidget.UpgradeComparatorSource comparatorSource) {
        this.upgradeWidget.setComparatorSource(comparatorSource);
    }
}
