package mobi.sr.game.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.help.HelpConfig;
import mobi.sr.game.ui.help.HelpTarget;
import mobi.sr.logic.items.base.BaseBlueprint;
import mobi.sr.logic.items.wrappers.Blueprint;

/* JADX INFO: loaded from: classes3.dex */
public class BlueprintWidget extends ItemWidgetBase implements HelpTarget {
    private BaseBlueprint baseBlueprint;
    private Blueprint blueprint;
    private int count;
    private Image icon;
    private boolean isVisibleCount;
    private AdaptiveLabel labelCount;

    private BlueprintWidget() {
        TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        this.icon = new Image();
        this.icon.setFillParent(true);
        addActor(this.icon);
        AdaptiveLabel.AdaptiveLabelStyle styleCount = new AdaptiveLabel.AdaptiveLabelStyle();
        styleCount.font = fontTahoma;
        styleCount.fontColor = Color.BLACK;
        styleCount.fontSize = 32.0f;
        NinePatchDrawable countBg = new NinePatchDrawable(atlasCommon.createPatch("blueprint_count_bg"));
        countBg.setTopHeight(4.0f);
        countBg.setBottomHeight(5.0f);
        countBg.setLeftWidth(8.0f);
        countBg.setRightWidth(8.0f);
        styleCount.background = countBg;
        this.labelCount = AdaptiveLabel.newInstance(styleCount);
        this.labelCount.setAlignment(1);
        this.labelCount.setVisible(false);
        addActor(this.labelCount);
        this.isVisibleCount = false;
        updateWidget();
    }

    public static BlueprintWidget newInstance() {
        BlueprintWidget instance = new BlueprintWidget();
        return instance;
    }

    public static BlueprintWidget newInstance(Blueprint blueprint) {
        BlueprintWidget instance = new BlueprintWidget();
        instance.setBlueprint(blueprint);
        return instance;
    }

    public static BlueprintWidget newInstance(BaseBlueprint baseBlueprint) {
        BlueprintWidget instance = new BlueprintWidget();
        instance.setBaseBlueprint(baseBlueprint);
        return instance;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        float width = getWidth();
        getHeight();
        this.labelCount.pack();
        this.labelCount.setPosition(width - this.labelCount.getWidth(), 0.0f);
    }

    @Override // mobi.sr.game.ui.base.Container, mobi.sr.game.ui.base.IUpdatableWidget
    public void updateWidget() {
        Blueprint blueprint = this.blueprint;
        BaseBlueprint base = this.baseBlueprint;
        if (blueprint != null) {
            this.count = blueprint.getCount();
        }
        if (this.isVisibleCount && (this.count > 0 || blueprint != null)) {
            this.labelCount.setValueFormat(this.count);
            this.labelCount.setVisible(true);
        } else {
            this.labelCount.setVisible(false);
        }
        SRGame.getInstance().getAtlasCommon();
        if (base != null) {
            TextureAtlas atlasUpgradeIcons = SRGame.getInstance().getAtlasUpgradeIcons();
            this.icon.setSprite(atlasUpgradeIcons.createSprite(base.getIcon()));
        } else {
            this.icon.setEmpty();
        }
    }

    public void setEmpty() {
        this.blueprint = null;
        this.baseBlueprint = null;
        updateWidget();
    }

    public boolean isBase() {
        return this.baseBlueprint != null && this.blueprint == null;
    }

    public Blueprint getBlueprint() {
        return this.blueprint;
    }

    public void setBlueprint(Blueprint blueprint) {
        this.blueprint = blueprint;
        this.baseBlueprint = blueprint != null ? blueprint.getBaseItem() : null;
        this.count = blueprint != null ? blueprint.getCount() : 0;
        updateWidget();
    }

    public BaseBlueprint getBaseBlueprint() {
        return this.baseBlueprint;
    }

    public void setBaseBlueprint(BaseBlueprint baseBlueprint) {
        this.blueprint = null;
        this.baseBlueprint = baseBlueprint;
        this.count = 0;
        updateWidget();
    }

    public boolean isVisibleCount() {
        return this.isVisibleCount;
    }

    public void setVisibleCount(boolean isVisibleCount) {
        if (this.isVisibleCount != isVisibleCount) {
            this.isVisibleCount = isVisibleCount;
            updateWidget();
        }
    }

    public int getCount() {
        return this.count;
    }

    public void setCount(int count) {
        if (this.count != count) {
            this.count = count;
            updateWidget();
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return 237.0f;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return 237.0f;
    }

    @Override // mobi.sr.game.ui.help.HelpTarget
    public HelpConfig getHelpConfig() {
        return HelpConfig.from(this, "blueprint");
    }
}
