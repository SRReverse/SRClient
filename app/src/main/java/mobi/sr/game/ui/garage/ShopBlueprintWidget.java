package mobi.sr.game.ui.garage;

import mobi.sr.game.ui.BlueprintPrice;
import mobi.sr.logic.items.base.BaseBlueprint;
import mobi.sr.logic.items.wrappers.Blueprint;

/* JADX INFO: loaded from: classes3.dex */
public class ShopBlueprintWidget extends AllItemWidgetBase {
    private BlueprintPrice blueprintPrice = BlueprintPrice.newInstance();

    private ShopBlueprintWidget() {
        this.blueprintPrice.getCellBlueprintWidget().size(150.0f);
        this.blueprintPrice.setSellPrice(false);
        add(this.blueprintPrice);
    }

    public static ShopBlueprintWidget newInstance(Blueprint blueprint) {
        ShopBlueprintWidget instance = new ShopBlueprintWidget();
        instance.setBlueprint(blueprint);
        return instance;
    }

    public static ShopBlueprintWidget newInstance(BaseBlueprint baseBlueprint) {
        ShopBlueprintWidget instance = new ShopBlueprintWidget();
        instance.setBaseBlueprint(baseBlueprint);
        return instance;
    }

    @Override // mobi.sr.game.ui.garage.AllItemWidgetBase, mobi.sr.game.ui.base.IUpdatableWidget
    public void updateWidget() {
        super.updateWidget();
        this.blueprintPrice.updateWidget();
    }

    public BaseBlueprint getBaseBlueprint() {
        return this.blueprintPrice.getBaseBlueprint();
    }

    public void setBaseBlueprint(BaseBlueprint baseBlueprint) {
        this.blueprintPrice.setBaseBlueprint(baseBlueprint);
    }

    public Blueprint getBlueprint() {
        return this.blueprintPrice.getBlueprint();
    }

    public void setBlueprint(Blueprint blueprint) {
        this.blueprintPrice.setBlueprint(blueprint);
    }
}
