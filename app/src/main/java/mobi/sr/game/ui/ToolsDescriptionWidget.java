package mobi.sr.game.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.logic.items.base.BaseTools;

/* JADX INFO: loaded from: classes3.dex */
public class ToolsDescriptionWidget extends DescriptionWidget {
    private BaseTools baseTools;
    private AdaptiveLabel labelPercent;

    protected ToolsDescriptionWidget() {
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        getTable().defaults().padTop(4.0f).padBottom(4.0f).growX();
        AdaptiveLabel.AdaptiveLabelStyle stylePercent = new AdaptiveLabel.AdaptiveLabelStyle();
        stylePercent.font = fontTahoma;
        stylePercent.fontColor = Color.WHITE;
        stylePercent.fontSize = 36.0f;
        this.labelPercent = AdaptiveLabel.newInstance(stylePercent);
        this.labelPercent.setAlignment(8);
        this.labelPercent.setWrap(true);
        Table table = getTable();
        table.add(this.labelPercent).growX();
    }

    public static ToolsDescriptionWidget newInstance() {
        ToolsDescriptionWidget instance = new ToolsDescriptionWidget();
        return instance;
    }

    @Override // mobi.sr.game.ui.base.Container, mobi.sr.game.ui.base.IUpdatableWidget
    public void updateWidget() {
        super.updateWidget();
        if (this.baseTools != null) {
            setTitle(SRGame.getInstance().getToolsName(this.baseTools));
            this.labelPercent.setFormatText("%s %.0f%%", SRGame.getInstance().getString("L_TOOLS_DESCRIPTION_WIDGET_DESC_PERCENT", new Object[0]), Float.valueOf(this.baseTools.getBonus()));
        } else {
            setTitle("");
            this.labelPercent.setEmptyText();
        }
    }

    public BaseTools getBaseTools() {
        return this.baseTools;
    }

    public void setBaseTools(BaseTools baseTools) {
        this.baseTools = baseTools;
        updateWidget();
    }
}
