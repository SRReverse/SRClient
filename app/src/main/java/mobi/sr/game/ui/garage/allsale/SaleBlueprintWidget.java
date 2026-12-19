package mobi.sr.game.ui.garage.allsale;

import mobi.sr.game.ui.BlueprintPrice;
import mobi.sr.game.ui.garage.AllItemWidgetBase;
import mobi.sr.logic.items.wrappers.Blueprint;

/* JADX INFO: loaded from: classes3.dex */
public class SaleBlueprintWidget extends AllItemWidgetBase {
    private BlueprintPrice blueprintPrice;

    private SaleBlueprintWidget(Blueprint blueprint) {
        this.blueprintPrice = BlueprintPrice.newInstance(blueprint, true);
        this.blueprintPrice.getCellBlueprintWidget().size(150.0f);
        add(this.blueprintPrice);
    }

    public static SaleBlueprintWidget newInstance(Blueprint blueprint) {
        SaleBlueprintWidget instance = new SaleBlueprintWidget(blueprint);
        return instance;
    }

    @Override // mobi.sr.game.ui.garage.AllItemWidgetBase, mobi.sr.game.ui.base.IUpdatableWidget
    public void updateWidget() {
        super.updateWidget();
        this.blueprintPrice.updateWidget();
    }

    public Blueprint getBlueprint() {
        return this.blueprintPrice.getBlueprint();
    }
}
