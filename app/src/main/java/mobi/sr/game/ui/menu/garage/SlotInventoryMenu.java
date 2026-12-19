package mobi.sr.game.ui.menu.garage;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import mobi.sr.game.SRGame;
import mobi.sr.game.stages.GameStage;
import mobi.sr.game.ui.UpgradeFrameDescription;
import mobi.sr.game.ui.UpgradeWidget;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.frame.UpgradeFrame;
import mobi.sr.game.ui.itemlist.WidgetContainer;
import mobi.sr.game.ui.itemlist.sorter.InventorySorter;
import mobi.sr.game.utils.SRUtils;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.upgrades.CarUpgrade;
import mobi.sr.logic.car.upgrades.Upgrade;
import mobi.sr.logic.car.upgrades.UpgradeGrade;
import mobi.sr.logic.car.upgrades.UpgradeSlot;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.car.upgrades.UpgradeType;

/* JADX INFO: loaded from: classes3.dex */
public class SlotInventoryMenu extends InventoryMenu implements InventorySorter.InventorySorterListener {
    private UpgradeFrameDescription<Upgrade> frameDescription;
    private final IObserver frameObserver;
    private SlotInventoryMenuListener listener;
    private UpgradeSlotType slotType;
    private InventorySorter sorter;
    private final UpgradeWidget.UpgradeComparatorSource upgradeComparatorSource;
    private UpgradeType upgradeType;
    private static final Comparator<WidgetContainer<UpgradeWidget<?>>> COMPARATOR_ALL = new Comparator<WidgetContainer<UpgradeWidget<?>>>() { // from class: mobi.sr.game.ui.menu.garage.SlotInventoryMenu.2
        @Override // java.util.Comparator
        public int compare(WidgetContainer<UpgradeWidget<?>> o1, WidgetContainer<UpgradeWidget<?>> o2) {
            float m1 = ((UpgradeWidget) o1.getWidget()).getCarUpgrade().getType().ordinal();
            float m2 = ((UpgradeWidget) o2.getWidget()).getCarUpgrade().getType().ordinal();
            if (m1 < m2) {
                return -1;
            }
            if (m2 > m1) {
                return 1;
            }
            return 0;
        }
    };
    private static final Comparator<WidgetContainer<UpgradeWidget<?>>> COMPARATOR_NAME = new Comparator<WidgetContainer<UpgradeWidget<?>>>() { // from class: mobi.sr.game.ui.menu.garage.SlotInventoryMenu.3
        @Override // java.util.Comparator
        public int compare(WidgetContainer<UpgradeWidget<?>> o1, WidgetContainer<UpgradeWidget<?>> o2) {
            String name1 = SRGame.getInstance().getUpgradeName(((UpgradeWidget) o1.getWidget()).getCarUpgrade().getType(), ((UpgradeWidget) o1.getWidget()).getCarUpgrade().getBaseId());
            String name2 = SRGame.getInstance().getUpgradeName(((UpgradeWidget) o2.getWidget()).getCarUpgrade().getType(), ((UpgradeWidget) o2.getWidget()).getCarUpgrade().getBaseId());
            return Collator.getInstance().compare(name1, name2);
        }
    };
    private static final Comparator<WidgetContainer<UpgradeWidget<?>>> COMPARATOR_GRADE = new Comparator<WidgetContainer<UpgradeWidget<?>>>() { // from class: mobi.sr.game.ui.menu.garage.SlotInventoryMenu.4
        @Override // java.util.Comparator
        public int compare(WidgetContainer<UpgradeWidget<?>> o1, WidgetContainer<UpgradeWidget<?>> o2) {
            UpgradeGrade grade1 = ((UpgradeWidget) o1.getWidget()).getCarUpgrade().getBaseUpgrade().getGrade();
            UpgradeGrade grade2 = ((UpgradeWidget) o2.getWidget()).getCarUpgrade().getBaseUpgrade().getGrade();
            float m1 = grade1.getMultipler();
            float m2 = grade2.getMultipler();
            if (m1 < m2) {
                return -1;
            }
            if (m2 > m1) {
                return 1;
            }
            return 0;
        }
    };

    public static abstract class SlotInventoryMenuListener extends InventoryMenu.InventoryMenuListener {
        public abstract void improveClicked(CarUpgrade carUpgrade);

        public abstract void installUpgrade(UpgradeSlotType upgradeSlotType, CarUpgrade carUpgrade);
    }

    public SlotInventoryMenu(GameStage stage) {
        super(stage);
        this.frameObserver = new IObserver() { // from class: mobi.sr.game.ui.menu.garage.SlotInventoryMenu.1
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object object, int event, Object... params) {
                if (event == 0) {
                    UserCar car = SRGame.getInstance().getUser().getGarage().getCurrentCar();
                    UpgradeFrame<?> frame = (UpgradeFrame) object;
                    CarUpgrade carUpgrade = frame.getCarUpgrade();
                    UpgradeSlot<?> slot = car.getUpgradeSlot(frame.getSlotType());
                    if (!SRUtils.isAlreadyInstalled(slot, carUpgrade) && SlotInventoryMenu.this.listener != null) {
                        SlotInventoryMenu.this.listener.installUpgrade(SlotInventoryMenu.this.slotType, carUpgrade);
                    }
                }
            }
        };
        this.upgradeComparatorSource = new UpgradeWidget.UpgradeComparatorSource() { // from class: mobi.sr.game.ui.menu.garage.SlotInventoryMenu.5
            @Override // mobi.sr.game.ui.UpgradeWidget.UpgradeComparatorSource
            public UpgradeWidget<?> getCompareSource(UpgradeWidget<?> asked) {
                UpgradeFrame<Upgrade> frame = SlotInventoryMenu.this.frameDescription.getFrame();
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
        this.sorter = InventorySorter.newInstance();
        this.sorter.setFillParent(true);
        this.sorter.setListener(this);
        this.inventory.setSorter(this.sorter);
        addListeners();
    }

    private void addListeners() {
        this.frameDescription.setListener(new UpgradeFrameDescription.UpgradeFrameDescriptionListener() { // from class: mobi.sr.game.ui.menu.garage.SlotInventoryMenu.6
            @Override // mobi.sr.game.ui.UpgradeFrameDescription.UpgradeFrameDescriptionListener
            public void improveClicked(UpgradeFrameDescription sender) {
                CarUpgrade carUpgrade = SlotInventoryMenu.this.frameDescription.getFrame().getCarUpgrade();
                if (carUpgrade != null && SlotInventoryMenu.this.listener != null) {
                    SlotInventoryMenu.this.listener.improveClicked(carUpgrade);
                }
            }
        });
        this.frameDescription.getFrame().addObserver(this.frameObserver);
    }

    @Override // mobi.sr.game.ui.itemlist.sorter.InventorySorter.InventorySorterListener
    public void sortByAll() {
        this.inventory.clearUpgradeWidgets();
        Collections.sort(this.inventory.getUpgradeWidgets(), COMPARATOR_ALL);
        for (WidgetContainer<UpgradeWidget<?>> upgrade : this.inventory.getUpgradeWidgets()) {
            this.inventory.addUpgradeWidget(upgrade, this.slotType);
        }
    }

    @Override // mobi.sr.game.ui.itemlist.sorter.InventorySorter.InventorySorterListener
    public void sortByNew() {
        this.inventory.clearUpgradeWidgets();
        for (WidgetContainer<UpgradeWidget<?>> upgrade : this.inventory.getUpgradeWidgets()) {
            if (((UpgradeWidget) upgrade.getWidget()).getCarUpgrade().isPacked()) {
                this.inventory.addUpgradeWidget(upgrade, this.slotType);
            }
        }
    }

    @Override // mobi.sr.game.ui.itemlist.sorter.InventorySorter.InventorySorterListener
    public void sortByName() {
        this.inventory.clearUpgradeWidgets();
        Collections.sort(this.inventory.getUpgradeWidgets(), COMPARATOR_NAME);
        for (WidgetContainer<UpgradeWidget<?>> upgrade : this.inventory.getUpgradeWidgets()) {
            this.inventory.addUpgradeWidget(upgrade, this.slotType);
        }
    }

    @Override // mobi.sr.game.ui.itemlist.sorter.InventorySorter.InventorySorterListener
    public void sortByGrade() {
        this.inventory.clearUpgradeWidgets();
        Collections.sort(this.inventory.getUpgradeWidgets(), COMPARATOR_GRADE);
        for (WidgetContainer<UpgradeWidget<?>> upgrade : this.inventory.getUpgradeWidgets()) {
            this.inventory.addUpgradeWidget(upgrade, this.slotType);
        }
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
        UpgradeWidget.UpgradeWidgetCreator creator = new UpgradeWidget.UpgradeWidgetCreator() { // from class: mobi.sr.game.ui.menu.garage.SlotInventoryMenu.7
            @Override // mobi.sr.game.ui.UpgradeWidget.UpgradeWidgetCreator
            public UpgradeWidget<?> createUpgradeWidget(CarUpgrade carUpgrade2) {
                UpgradeWidget<?> widget2 = UpgradeWidget.newInstance(carUpgrade2);
                widget2.setUpOnly(false);
                widget2.setComparatorSource(SlotInventoryMenu.this.upgradeComparatorSource);
                WidgetContainer<UpgradeWidget<?>> container2 = new WidgetContainer<>(widget2);
                container2.setPrefWidth(0.0f);
                widgets.add(container2);
                return widget2;
            }

            @Override // mobi.sr.game.ui.UpgradeWidget.UpgradeWidgetCreator
            public UpgradeWidget<?> createUpgradeWidget(Upgrade upgrade) {
                UpgradeWidget<?> widget2 = UpgradeWidget.newInstance(upgrade);
                widget2.setBase(true);
                widget2.setComparatorSource(SlotInventoryMenu.this.upgradeComparatorSource);
                return widget2;
            }
        };
        frame.bind(car, slot, creator);
        this.inventory.setUpgradeWidgets(widgets, this.slotType);
        if (!this.sorter.isCheckedSortByAll()) {
            this.sorter.setCheckedSortByAll();
        } else {
            sortByAll();
        }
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

    public void setListener(SlotInventoryMenuListener listener) {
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
}
