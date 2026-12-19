package mobi.sr.game.ui.windows.upgrades;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.BlueprintWidget;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Container;
import mobi.sr.logic.car.upgrades.CarUpgrade;
import mobi.sr.logic.items.wrappers.Blueprint;
import org.apache.commons.lang3.StringUtils;

/* JADX INFO: loaded from: classes3.dex */
public class UpgradeWidget extends Container {
    private BlueprintWidget blueprintWidget;
    private AdaptiveLabel blueprintsCount;
    private UpgradeWindowControl control;
    private Listener listener;
    private Table root;
    private AdaptiveLabel upgradeName;
    private mobi.sr.game.ui.UpgradeWidget<?> upgradeWidget;
    private final TextureAtlas atlas = SRGame.getInstance().getAtlasCommon();
    private final TextureAtlas atlasUpgrade = SRGame.getInstance().getAtlas("atlas/UpgradeIcons.pack");

    interface Listener extends UpgradeWindowControl.Listener {
    }

    UpgradeWidget(CarUpgrade upgrade, Blueprint blueprint) {
        DistanceFieldFont font = SRGame.getInstance().getFontTahoma();
        AdaptiveLabel.AdaptiveLabelStyle styleName = new AdaptiveLabel.AdaptiveLabelStyle();
        styleName.font = font;
        styleName.fontColor = Color.valueOf("ffd67c");
        styleName.fontSize = 52.0f;
        this.upgradeName = AdaptiveLabel.newInstance(SRGame.getInstance().getUpgradeName(upgrade), styleName);
        AdaptiveLabel.AdaptiveLabelStyle styleCount = new AdaptiveLabel.AdaptiveLabelStyle();
        styleCount.font = font;
        styleCount.fontColor = Color.valueOf("cbdefc");
        if (blueprint.getCount() >= blueprint.getTotalCount()) {
            styleCount.fontColor = Color.valueOf("c5fe63");
        }
        styleCount.fontSize = 36.0f;
        StringBuilder sb = new StringBuilder();
        sb.append(blueprint.getCount()).append(StringUtils.SPACE);
        sb.append(SRGame.getInstance().getString("L_OF", new Object[0])).append(StringUtils.SPACE);
        sb.append(blueprint.getTotalCount());
        this.blueprintsCount = AdaptiveLabel.newInstance(sb.toString(), styleCount);
        this.root = new Table();
        this.root.setFillParent(true);
        this.root.setBackground(new TextureRegionDrawable(this.atlas.findRegion("quest_bg")));
        addActor(this.root);
        this.upgradeWidget = mobi.sr.game.ui.UpgradeWidget.newInstance(upgrade);
        this.root.add(this.upgradeWidget).padLeft(16.0f).padRight(16.0f).left().size(180.0f);
        Table tInfo = new Table();
        tInfo.add(this.upgradeName).colspan(3).padLeft(16.0f).left().growY().row();
        this.blueprintWidget = BlueprintWidget.newInstance(blueprint);
        this.blueprintWidget.setVisibleCount(false);
        tInfo.add(this.blueprintWidget).size(100.0f).left();
        tInfo.add(this.blueprintsCount).growX().left();
        this.control = new UpgradeWindowControl();
        this.control.update(upgrade, blueprint);
        tInfo.add(this.control).padRight(16.0f).padTop(5.0f).center();
        this.root.add(tInfo).growX();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return this.root.getPrefWidth();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return this.root.getPrefHeight();
    }

    public void setListener(Listener listener) {
        this.control.setListener(listener);
        this.listener = listener;
    }

    public boolean isCanUpgrade() {
        return this.control.isCanUpgrade();
    }
}
