package mobi.sr.game.ui;

import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.itemlist.WidgetContainer;
import mobi.sr.logic.items.base.BaseBlueprint;
import mobi.sr.logic.items.wrappers.Blueprint;
import mobi.sr.logic.money.Money;

/* JADX INFO: loaded from: classes3.dex */
public class BlueprintPrice extends Container implements Containerable<WidgetContainer<?>> {
    private BlueprintWidget blueprintWidget;
    private Cell<BlueprintWidget> cellBlueprintWidget;
    private WidgetContainer<BlueprintPrice> container;
    private boolean isSellPrice;
    private MoneyWidget price;
    private Table root;

    public BlueprintPrice() {
        init();
        setSellPrice(false);
    }

    public BlueprintPrice(BaseBlueprint baseBlueprint) {
        init();
        setSellPrice(false);
        setBaseBlueprint(baseBlueprint);
    }

    public BlueprintPrice(Blueprint blueprint, boolean sale) {
        init();
        setSellPrice(sale);
        setBlueprint(blueprint);
    }

    private void init() {
        this.root = new Table();
        this.root.setFillParent(true);
        addActor(this.root);
        this.blueprintWidget = BlueprintWidget.newInstance();
        this.blueprintWidget.setVisibleCount(true);
        this.price = MoneyWidget.newInstance();
        this.price.center();
        this.price.setCheckMoney(true);
        Table t = this.root;
        t.padLeft(4.0f).padRight(4.0f);
        this.cellBlueprintWidget = t.add(this.blueprintWidget).padBottom(6.0f);
        this.cellBlueprintWidget.row();
        t.add(this.price).height(37.0f).padBottom(6.0f);
    }

    public static BlueprintPrice newInstance() {
        BlueprintPrice instance = new BlueprintPrice();
        return instance;
    }

    public static BlueprintPrice newInstance(Blueprint blueprint, boolean sale) {
        BlueprintPrice instance = new BlueprintPrice(blueprint, sale);
        return instance;
    }

    public static BlueprintPrice newInstance(BaseBlueprint baseBlueprint) {
        BlueprintPrice instance = new BlueprintPrice(baseBlueprint);
        return instance;
    }

    public Cell<BlueprintWidget> getCellBlueprintWidget() {
        return this.cellBlueprintWidget;
    }

    public BlueprintWidget getBlueprintWidget() {
        return this.blueprintWidget;
    }

    public BaseBlueprint getBaseBlueprint() {
        if (this.blueprintWidget != null) {
            return this.blueprintWidget.getBaseBlueprint();
        }
        return null;
    }

    public void setBaseBlueprint(BaseBlueprint baseBlueprint) {
        this.blueprintWidget.setBaseBlueprint(baseBlueprint);
        updateWidget();
    }

    public Blueprint getBlueprint() {
        if (this.blueprintWidget != null) {
            return this.blueprintWidget.getBlueprint();
        }
        return null;
    }

    public void setBlueprint(Blueprint blueprint) {
        this.blueprintWidget.setBlueprint(blueprint);
        updateWidget();
    }

    public MoneyWidget getPrice() {
        return this.price;
    }

    @Override // mobi.sr.game.ui.base.Container, mobi.sr.game.ui.base.IUpdatableWidget
    public void updateWidget() {
        super.updateWidget();
        this.blueprintWidget.updateWidget();
        BaseBlueprint baseBlueprint = getBaseBlueprint();
        Blueprint blueprint = getBlueprint();
        if (baseBlueprint != null) {
            if (blueprint != null) {
                this.price.setPrice(this.isSellPrice ? blueprint.getSellPrice(1) : baseBlueprint.getPrice());
                this.price.setCheckMoney(!this.isSellPrice);
                return;
            } else {
                this.price.setPrice(baseBlueprint.getPrice());
                this.price.setCheckMoney(true);
                return;
            }
        }
        this.price.setPrice(Money.EMPTY);
        this.price.setCheckMoney(false);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return this.root.getPrefWidth();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return this.root.getPrefHeight();
    }

    public boolean isSellPrice() {
        return this.isSellPrice;
    }

    public void setSellPrice(boolean isSellPrice) {
        this.isSellPrice = isSellPrice;
        needsUpdate();
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // mobi.sr.game.ui.Containerable
    public void setContainer(WidgetContainer<?> widgetContainer) {
        this.container = widgetContainer;
    }

    @Override // mobi.sr.game.ui.Containerable
    public WidgetContainer<?> getContainer() {
        return this.container;
    }
}
