package mobi.sr.game.ui;

import com.badlogic.gdx.scenes.scene2d.ui.Table;
import mobi.sr.game.ui.base.BackgroundTable;
import mobi.sr.game.ui.base.VExpandableContainer;
import mobi.sr.logic.items.base.BaseTools;

/* JADX INFO: loaded from: classes3.dex */
public class PriceToolsWidget extends BackgroundTable implements Containerable<VExpandableContainer> {
    private VExpandableContainer parent;
    private ToolsWidget toolsWidget = ToolsWidget.newInstance();
    private MoneyWidget price = MoneyWidget.newInstance(true);

    private PriceToolsWidget(BaseTools baseTools) {
        Table root = getRoot();
        root.add(this.toolsWidget).size(200.0f).padBottom(8.0f).row();
        root.add(this.price).row();
        setBaseTools(baseTools);
    }

    public static PriceToolsWidget newInstance() {
        return newInstance(null);
    }

    public static PriceToolsWidget newInstance(BaseTools baseTools) {
        PriceToolsWidget instance = new PriceToolsWidget(baseTools);
        return instance;
    }

    @Override // mobi.sr.game.ui.base.Container, mobi.sr.game.ui.base.IUpdatableWidget
    public void updateWidget() {
        super.updateWidget();
        BaseTools baseTools = this.toolsWidget.getBaseTools();
        if (baseTools != null) {
            this.price.setPrice(baseTools.getPrice());
        } else {
            this.price.setEmpty();
        }
    }

    public BaseTools getBaseTools() {
        return this.toolsWidget.getBaseTools();
    }

    public void setBaseTools(BaseTools baseTools) {
        this.toolsWidget.setBaseTools(baseTools);
        updateWidget();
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
}
