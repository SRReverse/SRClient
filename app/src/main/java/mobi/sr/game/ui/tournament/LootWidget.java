package mobi.sr.game.ui.tournament;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.BlueprintWidget;
import mobi.sr.game.ui.ToolsWidget;
import mobi.sr.game.ui.UpgradeWidget;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Container;
import mobi.sr.logic.items.ItemType;
import mobi.sr.logic.items.base.BaseBlueprint;
import mobi.sr.logic.items.base.BaseItem;
import mobi.sr.logic.items.base.BaseTools;
import mobi.sr.logic.loot.base.BaseLoot;

/* JADX INFO: loaded from: classes3.dex */
public class LootWidget extends Container {
    private BaseLoot baseLoot;
    private BlueprintWidget blueprintWidget;
    private Cell<?> cellWidget;
    private AdaptiveLabel chance;
    private AdaptiveLabel percent;
    private Table root;
    private ToolsWidget toolsWidget;
    private UpgradeWidget<?> upgradeWidget;

    public LootWidget(float size) {
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        AdaptiveLabel.AdaptiveLabelStyle styleChance = new AdaptiveLabel.AdaptiveLabelStyle();
        styleChance.font = fontTahoma;
        styleChance.fontColor = Color.WHITE;
        styleChance.fontSize = 28.0f;
        AdaptiveLabel.AdaptiveLabelStyle stylePercent = new AdaptiveLabel.AdaptiveLabelStyle();
        stylePercent.font = fontTahoma;
        stylePercent.fontColor = Color.GREEN;
        stylePercent.fontSize = 35.0f;
        this.chance = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_LOOT_CHANCE", new Object[0]), styleChance);
        this.percent = AdaptiveLabel.newInstance(stylePercent);
        this.root = new Table();
        this.root.setFillParent(true);
        this.cellWidget = this.root.add().size(size);
        this.cellWidget.row();
        this.root.add(this.chance).padTop(4.0f).row();
        this.root.add(this.percent).padTop(4.0f);
        addActor(this.root);
        this.upgradeWidget = null;
    }

    public static LootWidget newInstance(BaseLoot loot) {
        LootWidget instance = new LootWidget(100.0f);
        instance.setBaseLoot(loot);
        return instance;
    }

    public static LootWidget newInstance(BaseLoot loot, float size) {
        LootWidget instance = new LootWidget(size);
        instance.setBaseLoot(loot);
        return instance;
    }

    @Override // mobi.sr.game.ui.base.Container, mobi.sr.game.ui.base.IUpdatableWidget
    public void updateWidget() {
        super.updateWidget();
        BaseLoot base = this.baseLoot;
        if (base != null) {
            if (base.getUpgrade() != null) {
                if (this.upgradeWidget == null) {
                    this.upgradeWidget = UpgradeWidget.newInstance();
                }
                this.upgradeWidget.setUpgrade(base.getUpgrade());
                this.cellWidget.setActor(this.upgradeWidget);
            } else if (base.getBaseItem() != null) {
                BaseItem baseItem = base.getBaseItem();
                if (baseItem.getType() == ItemType.BLUEPRINT) {
                    BaseBlueprint baseBlueprint = (BaseBlueprint) baseItem;
                    if (this.blueprintWidget == null) {
                        this.blueprintWidget = BlueprintWidget.newInstance();
                        this.blueprintWidget.setVisibleCount(false);
                    }
                    this.blueprintWidget.setBaseBlueprint(baseBlueprint);
                    this.blueprintWidget.setCount(base.getMaxCount());
                    this.cellWidget.setActor(this.blueprintWidget);
                } else if (baseItem.getType() == ItemType.TOOLS) {
                    BaseTools baseTools = (BaseTools) baseItem;
                    if (this.toolsWidget == null) {
                        this.toolsWidget = ToolsWidget.newInstance();
                    }
                    this.toolsWidget.setBaseTools(baseTools);
                    this.toolsWidget.setCount(base.getMaxCount());
                    this.cellWidget.setActor(this.toolsWidget);
                } else {
                    this.cellWidget.setActor(null);
                }
            } else {
                this.cellWidget.setActor(null);
            }
            this.percent.setFormatText("%.0f%%", Float.valueOf(base.getChance()));
            return;
        }
        this.cellWidget.setActor(null);
        this.percent.setEmptyText();
    }

    public BaseLoot getBaseLoot() {
        return this.baseLoot;
    }

    public void setBaseLoot(BaseLoot baseLoot) {
        if (this.baseLoot != baseLoot) {
            this.baseLoot = baseLoot;
            updateWidget();
        }
    }

    public void hideText() {
        this.root.removeActor(this.chance);
        this.root.removeActor(this.percent);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return this.root.getPrefWidth();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return this.root.getPrefHeight();
    }
}
