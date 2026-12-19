package mobi.sr.game.ui;

import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.itemlist.WidgetContainer;
import mobi.sr.logic.car.upgrades.CarUpgrade;
import mobi.sr.logic.car.upgrades.Upgrade;

/* JADX INFO: loaded from: classes3.dex */
public class UpgradePrice extends Container implements Containerable<WidgetContainer<?>> {
    private Cell<UpgradeWidget> cellUpgradeWidget;
    private WidgetContainer<UpgradePrice> container;
    private MoneyWidget price;
    private Table root;
    private UpgradeWidget upgradeWidget;

    public UpgradePrice(Upgrade upgrade) {
        init();
        this.upgradeWidget = UpgradeWidget.newInstance(upgrade);
        this.upgradeWidget.setSellPrice(false);
        this.price = MoneyWidget.newInstance(upgrade.getPrice());
        this.price.center();
        this.price.setCheckMoney(true);
        Table t = this.root;
        this.cellUpgradeWidget = t.add(this.upgradeWidget).padBottom(6.0f);
        this.cellUpgradeWidget.row();
        t.add(this.price).height(37.0f).padBottom(6.0f);
    }

    public UpgradePrice(CarUpgrade upgrade, boolean sale) {
        init();
        this.upgradeWidget = UpgradeWidget.newInstance(upgrade);
        this.price = MoneyWidget.newInstance(sale ? upgrade.getSellPrice() : upgrade.getBaseUpgrade().getPrice());
        this.price.center();
        Table t = this.root;
        this.cellUpgradeWidget = t.add(this.upgradeWidget).padBottom(6.0f);
        this.cellUpgradeWidget.row();
        t.add(this.price).height(60.0f).padBottom(6.0f);
    }

    private void init() {
        this.root = new Table();
        this.root.setFillParent(true);
        addActor(this.root);
        Table t = this.root;
        t.padLeft(4.0f).padRight(4.0f);
    }

    public static UpgradePrice newInstance(CarUpgrade upgrade, boolean sale) {
        UpgradePrice instance = new UpgradePrice(upgrade, sale);
        return instance;
    }

    public static UpgradePrice newInstance(Upgrade upgrade) {
        UpgradePrice instance = new UpgradePrice(upgrade);
        return instance;
    }

    public Cell<UpgradeWidget> getCellUpgradeWidget() {
        return this.cellUpgradeWidget;
    }

    public UpgradeWidget<?> getUpgradeWidget() {
        return this.upgradeWidget;
    }

    public Upgrade getUpgrade() {
        if (this.upgradeWidget != null) {
            return this.upgradeWidget.getUpgrade();
        }
        return null;
    }

    public CarUpgrade getCarUpgrade() {
        if (this.upgradeWidget != null) {
            return this.upgradeWidget.getCarUpgrade();
        }
        return null;
    }

    public MoneyWidget getPrice() {
        return this.price;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        getWidth();
        getHeight();
    }

    public boolean isUpOnly() {
        return this.upgradeWidget.isUpOnly();
    }

    public void setUpOnly(boolean upOnly) {
        this.upgradeWidget.setUpOnly(upOnly);
    }

    public boolean isHorizontalOnly() {
        return this.upgradeWidget.isHorizontalOnly();
    }

    public void setHorizontalOnly(boolean isHorizontalOnly) {
        this.upgradeWidget.setHorizontalOnly(isHorizontalOnly);
    }

    public boolean isCompatible() {
        return this.upgradeWidget.isCompatible();
    }

    public void setCompatible(boolean isCompatible) {
        this.upgradeWidget.setCompatible(isCompatible);
    }

    public void setReason(String reason) {
        this.upgradeWidget.setReason(reason);
    }

    public void hideReason() {
        this.upgradeWidget.hideReason();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return this.root.getPrefWidth();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return this.root.getPrefHeight();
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
