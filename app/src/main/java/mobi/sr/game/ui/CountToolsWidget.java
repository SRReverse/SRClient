package mobi.sr.game.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.BackgroundTable;
import mobi.sr.game.ui.base.VExpandableContainer;
import mobi.sr.logic.items.wrappers.Tools;

/* JADX INFO: loaded from: classes3.dex */
public class CountToolsWidget extends BackgroundTable implements Containerable<VExpandableContainer> {
    private AdaptiveLabel labelCount;
    private VExpandableContainer parent;
    private ToolsWidget toolsWidget;
    private int used;

    private CountToolsWidget(Tools tools) {
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        this.toolsWidget = ToolsWidget.newInstance();
        AdaptiveLabel.AdaptiveLabelStyle styleCount = new AdaptiveLabel.AdaptiveLabelStyle();
        styleCount.font = fontTahoma;
        styleCount.fontColor = Color.WHITE;
        styleCount.fontSize = 24.0f;
        this.labelCount = AdaptiveLabel.newInstance(styleCount);
        Table root = getRoot();
        root.add(this.toolsWidget).size(200.0f).padBottom(8.0f).row();
        root.add(this.labelCount).row();
        setTools(tools);
    }

    public static CountToolsWidget newInstance() {
        return newInstance(null);
    }

    public static CountToolsWidget newInstance(Tools tools) {
        CountToolsWidget instance = new CountToolsWidget(tools);
        return instance;
    }

    @Override // mobi.sr.game.ui.base.Container, mobi.sr.game.ui.base.IUpdatableWidget
    public void updateWidget() {
        super.updateWidget();
        Tools tools = this.toolsWidget.getTools();
        if (tools != null) {
            int count = tools.getCount() - this.used;
            this.labelCount.setFormatText("%d %s", Integer.valueOf(count), SRGame.getInstance().getString("L_COUNT_TOOLS_WIDGET_EA", new Object[0]));
        } else {
            this.labelCount.setEmptyText();
        }
    }

    public boolean isAllUsed() {
        int used = getUsed();
        int count = getCount();
        return used > 0 && used == count;
    }

    public int getUsed() {
        return this.used;
    }

    public void setUsed(int used) {
        this.used = used;
    }

    public int getCount() {
        Tools tools = this.toolsWidget.getTools();
        if (tools != null) {
            return tools.getCount();
        }
        return 0;
    }

    public void setTools(Tools tools) {
        this.toolsWidget.setTools(tools);
        updateWidget();
    }

    public Tools getTools() {
        return this.toolsWidget.getTools();
    }

    public ToolsWidget getToolsWidget() {
        return this.toolsWidget;
    }

    @Override // mobi.sr.game.ui.Containerable
    public VExpandableContainer getContainer() {
        return this.parent;
    }

    @Override // mobi.sr.game.ui.Containerable
    public void setContainer(VExpandableContainer parent) {
        this.parent = parent;
    }

    public boolean isVisibleToolsWidget() {
        return this.toolsWidget.isVisible();
    }

    public void setVisibleToolsWidget(boolean visible) {
        this.toolsWidget.setVisible(visible);
    }
}
