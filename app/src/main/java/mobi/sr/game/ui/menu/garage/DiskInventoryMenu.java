package mobi.sr.game.ui.menu.garage;

import java.util.ArrayList;
import java.util.List;
import mobi.sr.game.SRGame;
import mobi.sr.game.stages.GameStage;
import mobi.sr.game.ui.UpgradeFrameDescription;
import mobi.sr.game.ui.UpgradeWidget;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.frame.UpgradeFrame;
import mobi.sr.game.ui.itemlist.WidgetContainer;
import mobi.sr.game.ui.itemlist.sorter.RadiusSorter;
import mobi.sr.game.utils.SRUtils;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.base.BaseDisk;
import mobi.sr.logic.car.base.BaseTires;
import mobi.sr.logic.car.upgrades.CarUpgrade;
import mobi.sr.logic.car.upgrades.Upgrade;
import mobi.sr.logic.car.upgrades.UpgradeSlot;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.car.upgrades.UpgradeType;

/* JADX INFO: loaded from: classes3.dex */
public class DiskInventoryMenu extends InventoryMenu implements RadiusSorter.RadiusSorterListener {
    private float currentRadius;
    private UpgradeFrameDescription<Upgrade> frameDescription;
    private final IObserver frameObserver;
    private SlotInventoryMenu.SlotInventoryMenuListener listener;
    private UpgradeSlotType slotType;
    private RadiusSorter sorter;
    private final UpgradeWidget.UpgradeComparatorSource upgradeComparatorSource;
    private UpgradeType upgradeType;

    public DiskInventoryMenu(GameStage stage) {
        super(stage);
        this.currentRadius = 0.0f;
        this.frameObserver = new IObserver() { // from class: mobi.sr.game.ui.menu.garage.DiskInventoryMenu.1
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object object, int event, Object... params) {
                if (event == 0) {
                    UserCar car = SRGame.getInstance().getUser().getGarage().getCurrentCar();
                    UpgradeFrame<?> frame = (UpgradeFrame) object;
                    CarUpgrade carUpgrade = frame.getCarUpgrade();
                    UpgradeSlot<?> slot = car.getUpgradeSlot(frame.getSlotType());
                    if (!SRUtils.isAlreadyInstalled(slot, carUpgrade) && DiskInventoryMenu.this.listener != null) {
                        DiskInventoryMenu.this.listener.installUpgrade(DiskInventoryMenu.this.slotType, carUpgrade);
                    }
                }
            }
        };
        this.upgradeComparatorSource = new UpgradeWidget.UpgradeComparatorSource() { // from class: mobi.sr.game.ui.menu.garage.DiskInventoryMenu.2
            @Override // mobi.sr.game.ui.UpgradeWidget.UpgradeComparatorSource
            public UpgradeWidget<?> getCompareSource(UpgradeWidget<?> asked) {
                UpgradeFrame<Upgrade> frame = DiskInventoryMenu.this.frameDescription.getFrame();
                UpgradeWidget<?> upgradeWidget = frame.getUpgradeWidget();
                if (asked == upgradeWidget) {
                    return null;
                }
                if (upgradeWidget == null) {
                    UpgradeWidget<?> baseUpgradeWidget = frame.getBaseUpgradeWidget();
                    if (asked != baseUpgradeWidget && baseUpgradeWidget != null) {
                        return baseUpgradeWidget;
                    }
                    return null;
                }
                return upgradeWidget;
            }
        };
        this.frameDescription = UpgradeFrameDescription.newInstance();
        this.frameDescription.getFrame().setChecker(UpgradeFrame.CURRENT_CAR_CHECKER);
        this.frameDescription.getFrame().setVisibleStroke(true);
        addActor(this.frameDescription);
        this.sorter = RadiusSorter.newInstance();
        this.sorter.setFillParent(true);
        this.sorter.setListener(this);
        this.inventory.setSorter(this.sorter);
        addListeners();
    }

    private void addListeners() {
        this.frameDescription.setListener(new UpgradeFrameDescription.UpgradeFrameDescriptionListener() { // from class: mobi.sr.game.ui.menu.garage.DiskInventoryMenu.3
            @Override // mobi.sr.game.ui.UpgradeFrameDescription.UpgradeFrameDescriptionListener
            public void improveClicked(UpgradeFrameDescription sender) {
                CarUpgrade carUpgrade = DiskInventoryMenu.this.frameDescription.getFrame().getCarUpgrade();
                if (carUpgrade != null && DiskInventoryMenu.this.listener != null) {
                    DiskInventoryMenu.this.listener.improveClicked(carUpgrade);
                }
            }
        });
        this.frameDescription.getFrame().addObserver(this.frameObserver);
    }

    @Override // mobi.sr.game.ui.menu.garage.InventoryMenu, mobi.sr.game.ui.menu.BackgroundMenuBase, mobi.sr.game.ui.menu.MenuBase
    public void show(CompleteHandler handler) {
        loadInventory();
        super.show(handler);
        float width = getWidth();
        float height = getHeight();
        this.frameDescription.setPosition((width - this.frameDescription.getWidth()) * 0.5f, (-this.frameDescription.getHeight()) - 48.0f);
        this.frameDescription.addAction(moveToAction((width - this.frameDescription.getWidth()) * 0.5f, (this.inventory.getHeight() + (((height - this.inventory.getHeight()) - this.frameDescription.getHeight()) * 0.5f)) - 48.0f));
    }

    @Override // mobi.sr.game.ui.menu.garage.InventoryMenu, mobi.sr.game.ui.menu.BackgroundMenuBase, mobi.sr.game.ui.menu.MenuBase
    public void hide(CompleteHandler handler) {
        super.hide(handler);
        float width = getWidth();
        this.frameDescription.addAction(moveToAction((width - this.frameDescription.getWidth()) * 0.5f, (-this.frameDescription.getHeight()) - 48.0f));
    }

    @Override // mobi.sr.game.ui.itemlist.sorter.RadiusSorter.RadiusSorterListener
    public void showItemByRadius(float radius) {
        BaseTires upgrade;
        this.inventory.clearUpgradeWidgets();
        for (WidgetContainer<UpgradeWidget<?>> container : this.inventory.getUpgradeWidgets()) {
            CarUpgrade carUpgrade = ((UpgradeWidget) container.getWidget()).getCarUpgrade();
            if (carUpgrade.getType() == this.upgradeType) {
                if (carUpgrade.getType() == UpgradeType.DISK) {
                    BaseDisk upgrade2 = (BaseDisk) carUpgrade.getBaseUpgrade();
                    if (upgrade2 != null && upgrade2.getRadius() == radius) {
                        this.inventory.addUpgradeWidget(container, this.slotType);
                    }
                } else if (carUpgrade.getType() == UpgradeType.TIRES && (upgrade = (BaseTires) carUpgrade.getBaseUpgrade()) != null && upgrade.getRadius() == radius) {
                    this.inventory.addUpgradeWidget(container, this.slotType);
                }
            }
        }
    }

    private void loadInventory() {
        List<CarUpgrade> list = SRGame.getInstance().getUser().getInventory().getUpgrades(this.upgradeType, SRGame.getInstance().getUser().getGarage().getCurrentCarId());
        final List<WidgetContainer<UpgradeWidget<?>>> widgets = new ArrayList<>(list.size() + 1);
        for (CarUpgrade carUpgrade : list) {
            UpgradeWidget<?> widget = UpgradeWidget.newInstance(carUpgrade);
            widget.setUpOnly(true);
            widget.setComparatorSource(this.upgradeComparatorSource);
            WidgetContainer<UpgradeWidget<?>> container = new WidgetContainer<>(widget);
            widgets.add(container);
        }
        UserCar car = SRGame.getInstance().getUser().getGarage().getCurrentCar();
        UpgradeSlot<?> slot = car.getUpgradeSlot(this.slotType);
        UpgradeFrame<Upgrade> frame = this.frameDescription.getFrame();
        UpgradeWidget.UpgradeWidgetCreator creator = new UpgradeWidget.UpgradeWidgetCreator() { // from class: mobi.sr.game.ui.menu.garage.DiskInventoryMenu.4
            @Override // mobi.sr.game.ui.UpgradeWidget.UpgradeWidgetCreator
            public UpgradeWidget<?> createUpgradeWidget(CarUpgrade carUpgrade2) {
                UpgradeWidget<?> widget2 = UpgradeWidget.newInstance(carUpgrade2);
                widget2.setUpOnly(false);
                widget2.setComparatorSource(DiskInventoryMenu.this.upgradeComparatorSource);
                WidgetContainer<UpgradeWidget<?>> container2 = new WidgetContainer<>(widget2);
                container2.setPrefWidth(0.0f);
                widgets.add(container2);
                return widget2;
            }

            @Override // mobi.sr.game.ui.UpgradeWidget.UpgradeWidgetCreator
            public UpgradeWidget<?> createUpgradeWidget(Upgrade upgrade) {
                UpgradeWidget<?> widget2 = UpgradeWidget.newInstance(upgrade);
                widget2.setBase(true);
                widget2.setComparatorSource(DiskInventoryMenu.this.upgradeComparatorSource);
                return widget2;
            }
        };
        frame.bind(car, slot, creator);
        this.inventory.setUpgradeWidgets(widgets, this.slotType);
        this.sorter.init(widgets, this.upgradeType);
        this.sorter.showFirstRadius();
        addDragAndDrop();
    }

    @Override // mobi.sr.game.ui.menu.garage.InventoryMenu
    protected void addDragAndDrop() {
        super.addDragAndDrop();
        if (this.frameDescription.getFrame().getUpgrade() != null) {
            this.dragAndDrop.addSource(new UpgradeWidget.UpgradeWidgetDADSource(this.dragAndDrop, this.frameDescription.getFrame().getUpgradeWidget(), false));
        }
        this.dragAndDrop.addTarget(new InventoryMenu.UpgradeFrameDADTarget(this.dragAndDrop, this.inventory, this.frameDescription.getFrame()));
    }

    @Override // mobi.sr.game.ui.menu.garage.InventoryMenu, mobi.sr.game.ui.base.Container, mobi.sr.game.ui.base.IUpdatableWidget
    public void updateWidget() {
        super.updateWidget();
        UpgradeFrame<Upgrade> frame = this.frameDescription.getFrame();
        frame.sync(this.inventory);
    }

    public void setListener(SlotInventoryMenu.SlotInventoryMenuListener listener) {
        super.setListener((InventoryMenu.InventoryMenuListener) listener);
        this.listener = listener;
    }

    public UpgradeType getUpgradeType() {
        return this.upgradeType;
    }

    public UpgradeSlotType getSlotType() {
        return this.slotType;
    }

    public void setSlotType(UpgradeSlotType slotType) {
        this.slotType = slotType;
        this.upgradeType = SRUtils.getUpgradeType(slotType);
    }

    public void selectRadius(float radius) {
        this.sorter.showRadius(radius);
        this.currentRadius = radius;
    }

    public float getCurrentRadius() {
        return this.currentRadius;
    }
}
