package mobi.sr.game.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.utils.Scaling;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Image;
import mobi.sr.logic.items.base.BaseTools;
import mobi.sr.logic.items.wrappers.Tools;

/* JADX INFO: loaded from: classes3.dex */
public class ToolsWidget extends ItemWidgetBase implements IDragable {
    private BaseTools baseTools;
    private int count;
    private Image icon;
    private boolean isHorizontalOnly;
    private boolean isUpOnly;
    private boolean isVisibleCount;
    private AdaptiveLabel labelCount;
    private Tools tools;

    private ToolsWidget() {
        init();
    }

    private ToolsWidget(BaseTools baseTools) {
        init();
        setBaseTools(baseTools);
    }

    private ToolsWidget(Tools tools) {
        init();
        setTools(tools);
    }

    private void init() {
        TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        this.icon = new Image();
        this.icon.setFillParent(true);
        this.icon.setScaling(Scaling.fit);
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
        this.tools = null;
        this.baseTools = null;
        this.count = 0;
        this.isUpOnly = false;
        this.isHorizontalOnly = false;
        pack();
    }

    public static ToolsWidget newInstance() {
        ToolsWidget instance = new ToolsWidget();
        return instance;
    }

    public static ToolsWidget newInstance(Tools tools) {
        ToolsWidget instance = new ToolsWidget(tools);
        return instance;
    }

    public static ToolsWidget newInstance(BaseTools baseTools) {
        ToolsWidget instance = new ToolsWidget(baseTools);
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

    public ToolsWidget newCopy() {
        if (this.tools != null) {
            return newInstance(this.tools);
        }
        if (this.baseTools != null) {
            return newInstance(this.baseTools);
        }
        return newInstance();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return 237.0f;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return 237.0f;
    }

    @Override // mobi.sr.game.ui.base.Container, mobi.sr.game.ui.base.IUpdatableWidget
    public void updateWidget() {
        super.updateWidget();
        if (this.isVisibleCount && (this.count > 0 || this.tools != null)) {
            this.labelCount.setValueFormat(this.count);
            this.labelCount.setVisible(true);
        } else {
            this.labelCount.setVisible(false);
        }
        if (this.baseTools != null) {
            TextureAtlas atlasUpgradeIcons = SRGame.getInstance().getAtlasUpgradeIcons();
            this.icon.setSprite(atlasUpgradeIcons.createSprite(this.baseTools.getIcon()));
        } else {
            this.icon.setEmpty();
        }
    }

    public boolean isBase() {
        return this.tools == null && this.baseTools != null;
    }

    public Tools getTools() {
        return this.tools;
    }

    public void setTools(Tools tools) {
        this.tools = tools;
        this.baseTools = tools != null ? tools.getBaseItem() : null;
        this.count = tools != null ? tools.getCount() : 0;
        updateWidget();
    }

    public BaseTools getBaseTools() {
        return this.baseTools;
    }

    public void setBaseTools(BaseTools baseTools) {
        this.tools = null;
        this.baseTools = baseTools;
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

    @Override // mobi.sr.game.ui.IDragable
    public boolean isUpOnly() {
        return this.isUpOnly;
    }

    @Override // mobi.sr.game.ui.IDragable
    public void setUpOnly(boolean isUpOnly) {
        this.isHorizontalOnly = false;
        this.isUpOnly = isUpOnly;
    }

    @Override // mobi.sr.game.ui.IDragable
    public boolean isHorizontalOnly() {
        return this.isHorizontalOnly;
    }

    @Override // mobi.sr.game.ui.IDragable
    public void setHorizontalOnly(boolean isHorizontalOnly) {
        this.isUpOnly = false;
        this.isHorizontalOnly = isHorizontalOnly;
    }
}
