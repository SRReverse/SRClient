package mobi.sr.game.ui.itemlist;

import java.util.ArrayList;
import java.util.List;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.UpgradeWidget;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;

/* JADX INFO: loaded from: classes3.dex */
public class UpgradeListInventory extends InventoryItemListBase implements UpgradeWidget.UpgradeWidgetList {
    private UpgradeSlotType slotType = UpgradeSlotType.NONE;
    private List<WidgetContainer<UpgradeWidget<?>>> widgets = new ArrayList();
    private boolean needsUpdateCompatible = true;

    public static UpgradeListInventory newInstance() {
        UpgradeListInventory instance = new UpgradeListInventory();
        return instance;
    }

    @Override // mobi.sr.game.ui.base.Container, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        super.act(delta);
        if (this.needsUpdateCompatible) {
            this.needsUpdateCompatible = false;
            updateCompatible();
        }
    }

    @Override // mobi.sr.game.ui.base.Container, mobi.sr.game.ui.base.IUpdatableWidget
    public void updateWidget() {
        for (WidgetContainer<UpgradeWidget<?>> widget : this.widgets) {
            ((UpgradeWidget) widget.getWidget()).updateWidget();
        }
        this.needsUpdateCompatible = true;
    }

    private void updateCompatible() {
        UserCar userCar = SRGame.getInstance().getUser().getGarage().getCurrentCar();
        for (WidgetContainer<UpgradeWidget<?>> container : this.widgets) {
            UpgradeWidget<?> widget = (UpgradeWidget) container.getWidget();
            widget.hideReason();
            if (userCar != null) {
                if (widget.getUpgrade() != null && widget.getUpgrade().checkUpgrade(userCar, this.slotType)) {
                    widget.setCompatible(true);
                } else {
                    widget.setCompatible(false);
                    widget.setReason(SRGame.getInstance().getString("L_UPGRADE_CANT_BE_INSTALLED", new Object[0]));
                }
            } else {
                widget.setCompatible(true);
            }
        }
    }

    @Override // mobi.sr.game.ui.UpgradeWidget.UpgradeWidgetList
    public UpgradeWidget<?> findUpgradeWidgetById(long id) {
        if (this.widgets == null) {
            return null;
        }
        for (WidgetContainer<UpgradeWidget<?>> widget : this.widgets) {
            if (((UpgradeWidget) widget.getWidget()).getCarUpgrade().getId() == id) {
                return (UpgradeWidget) widget.getWidget();
            }
        }
        return null;
    }

    public void clearUpgradeWidgets() {
        getTableList().clear();
        this.needsUpdateCompatible = true;
    }

    public void addUpgradeWidget(WidgetContainer<UpgradeWidget<?>> widget, UpgradeSlotType slotType) {
        this.slotType = slotType;
        getTableList().add(widget);
        this.needsUpdateCompatible = true;
    }

    public List<WidgetContainer<UpgradeWidget<?>>> getUpgradeWidgets() {
        return this.widgets;
    }

    public void setUpgradeWidgets(List<WidgetContainer<UpgradeWidget<?>>> widgets, UpgradeSlotType slotType) {
        this.slotType = slotType;
        if (widgets == null) {
            throw new IllegalArgumentException("upgrades cannot be null");
        }
        getTableList().clear();
        this.widgets = widgets;
        this.needsUpdateCompatible = true;
    }

    public boolean inList(UpgradeWidget<?> widget) {
        return widget.getContainer() != null && getTableList().getChildren().contains(widget.getContainer(), true);
    }
}
