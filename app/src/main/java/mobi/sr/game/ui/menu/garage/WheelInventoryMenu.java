package mobi.sr.game.ui.menu.garage;

import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import java.util.ArrayList;
import java.util.List;
import mobi.sr.game.SRGame;
import mobi.sr.game.stages.GameStage;
import mobi.sr.game.ui.UpgradeFrameDescription;
import mobi.sr.game.ui.UpgradeWidget;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.frame.UpgradeFrame;
import mobi.sr.game.ui.itemlist.WidgetContainer;
import mobi.sr.game.ui.itemlist.sorter.WheelSorter;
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

/* JADX INFO: loaded from: classes.dex */
@Deprecated
public class WheelInventoryMenu extends InventoryMenu implements WheelSorter.WheelSorterListener {
    private final TextureAtlas atlas;
    private final DistanceFieldFont font;
    private UpgradeFrameDescription<BaseDisk> frameDisk;
    private UpgradeFrameDescription<BaseTires> frameTires;
    private WheelInventoryMenuListener listener;
    private final UpgradeWidget.UpgradeComparatorSource upgradeComparatorSource;
    private WheelSorter wheelSorter;

    /* JADX INFO: loaded from: classes3.dex */
    public static abstract class WheelInventoryMenuListener extends InventoryMenu.InventoryMenuListener {
        public abstract void improveClicked(CarUpgrade carUpgrade);

        public abstract void installDiskUpgrade(CarUpgrade carUpgrade);

        public abstract void installTiresUpgrade(CarUpgrade carUpgrade);
    }

    public WheelInventoryMenu(GameStage stage, UpgradeSlotType diskSlot, UpgradeSlotType tiresSlot) {
        super(stage);
        this.upgradeComparatorSource = new UpgradeWidget.UpgradeComparatorSource() { // from class: mobi.sr.game.ui.menu.garage.WheelInventoryMenu.1
            @Override // mobi.sr.game.ui.UpgradeWidget.UpgradeComparatorSource
            public UpgradeWidget<?> getCompareSource(UpgradeWidget<?> asked) {
                UpgradeFrame<?> frame;
                if (asked == null) {
                    return null;
                }
                if (asked.getUpgradeType() == UpgradeType.DISK) {
                    frame = WheelInventoryMenu.this.frameDisk.getFrame();
                } else {
                    if (asked.getUpgradeType() != UpgradeType.TIRES) {
                        return null;
                    }
                    frame = WheelInventoryMenu.this.frameTires.getFrame();
                }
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
        getBackground().setVisible(false);
        this.atlas = (TextureAtlas) SRGame.getInstance().getResource().get("atlas/Common.pack");
        this.font = (DistanceFieldFont) SRGame.getInstance().getResource().get("fonts/tahoma.fnt");
        this.frameDisk = UpgradeFrameDescription.newInstance(false);
        this.frameDisk.setSlotType(diskSlot);
        this.frameDisk.getFrame().setChecker(UpgradeFrame.CURRENT_CAR_CHECKER);
        addActor(this.frameDisk);
        this.frameTires = UpgradeFrameDescription.newInstance(true);
        this.frameTires.setSlotType(tiresSlot);
        this.frameTires.getFrame().setChecker(UpgradeFrame.CURRENT_CAR_CHECKER);
        addActor(this.frameTires);
        this.wheelSorter = new WheelSorter();
        this.wheelSorter.setFillParent(true);
        this.inventory.setSorter(this.wheelSorter);
        addListeners();
    }

    private void addListeners() {
        this.frameDisk.setListener(new UpgradeFrameDescription.UpgradeFrameDescriptionListener() { // from class: mobi.sr.game.ui.menu.garage.WheelInventoryMenu.2
            @Override // mobi.sr.game.ui.UpgradeFrameDescription.UpgradeFrameDescriptionListener
            public void improveClicked(UpgradeFrameDescription sender) {
                CarUpgrade carUpgrade = WheelInventoryMenu.this.frameDisk.getFrame().getCarUpgrade();
                if (carUpgrade != null && WheelInventoryMenu.this.listener != null) {
                    WheelInventoryMenu.this.listener.improveClicked(carUpgrade);
                }
            }
        });
        this.frameTires.setListener(new UpgradeFrameDescription.UpgradeFrameDescriptionListener() { // from class: mobi.sr.game.ui.menu.garage.WheelInventoryMenu.3
            @Override // mobi.sr.game.ui.UpgradeFrameDescription.UpgradeFrameDescriptionListener
            public void improveClicked(UpgradeFrameDescription sender) {
                CarUpgrade carUpgrade = WheelInventoryMenu.this.frameTires.getFrame().getCarUpgrade();
                if (carUpgrade != null && WheelInventoryMenu.this.listener != null) {
                    WheelInventoryMenu.this.listener.improveClicked(carUpgrade);
                }
            }
        });
        this.frameDisk.getFrame().addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.garage.WheelInventoryMenu.4
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object object, int event, Object... params) {
                Upgrade activeUpgrade = WheelInventoryMenu.this.frameDisk.getFrame().getActiveUpgrade();
                if (activeUpgrade != null) {
                    WheelInventoryMenu.this.wheelSorter.selectTires(((BaseDisk) activeUpgrade).getRadius());
                }
                if (event == 0) {
                    UserCar car = SRGame.getInstance().getUser().getGarage().getCurrentCar();
                    UpgradeFrame<?> frame = (UpgradeFrame) object;
                    CarUpgrade carUpgrade = frame.getCarUpgrade();
                    UpgradeSlot<?> slot = car.getUpgradeSlot(frame.getSlotType());
                    if (!SRUtils.isAlreadyInstalled(slot, carUpgrade) && WheelInventoryMenu.this.listener != null) {
                        WheelInventoryMenu.this.listener.installDiskUpgrade(carUpgrade);
                    }
                }
            }
        });
        this.frameTires.getFrame().addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.garage.WheelInventoryMenu.5
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object object, int event, Object... params) {
                if (event == 0) {
                    UserCar car = SRGame.getInstance().getUser().getGarage().getCurrentCar();
                    UpgradeFrame<?> frame = (UpgradeFrame) object;
                    CarUpgrade carUpgrade = frame.getCarUpgrade();
                    UpgradeSlot<?> slot = car.getUpgradeSlot(frame.getSlotType());
                    if (!SRUtils.isAlreadyInstalled(slot, carUpgrade) && WheelInventoryMenu.this.listener != null) {
                        WheelInventoryMenu.this.listener.installTiresUpgrade(carUpgrade);
                    }
                }
            }
        });
        this.wheelSorter.setListener(this);
    }

    @Override // mobi.sr.game.ui.itemlist.sorter.WheelSorter.WheelSorterListener
    public void showDisks(float radius) {
        BaseDisk disk;
        this.inventory.clearUpgradeWidgets();
        for (WidgetContainer<UpgradeWidget<?>> container : this.inventory.getUpgradeWidgets()) {
            CarUpgrade carUpgrade = ((UpgradeWidget) container.getWidget()).getCarUpgrade();
            if (carUpgrade.getType() != UpgradeType.DISK || (disk = (BaseDisk) carUpgrade.getBaseUpgrade()) == null || disk.getRadius() == radius) {
            }
        }
    }

    @Override // mobi.sr.game.ui.itemlist.sorter.WheelSorter.WheelSorterListener
    public void showTires(float radius) {
        BaseTires tires;
        this.inventory.clearUpgradeWidgets();
        for (WidgetContainer<UpgradeWidget<?>> container : this.inventory.getUpgradeWidgets()) {
            CarUpgrade carUpgrade = ((UpgradeWidget) container.getWidget()).getCarUpgrade();
            if (carUpgrade.getType() != UpgradeType.TIRES || (tires = (BaseTires) carUpgrade.getBaseUpgrade()) == null || tires.getRadius() == radius) {
            }
        }
    }

    @Override // mobi.sr.game.ui.menu.garage.InventoryMenu, mobi.sr.game.ui.menu.BackgroundMenuBase, mobi.sr.game.ui.menu.MenuBase
    public void show(CompleteHandler handler) {
        loadInventory();
        super.show(handler);
        float width = getWidth();
        float height = getHeight();
        this.frameDisk.setPosition(-this.frameDisk.getWidth(), (this.inventory.getHeight() + (((height - this.inventory.getHeight()) - this.frameDisk.getHeight()) * 0.5f)) - 48.0f);
        this.frameTires.setPosition(width, (this.inventory.getHeight() + (((height - this.inventory.getHeight()) - this.frameTires.getHeight()) * 0.5f)) - 48.0f);
        this.frameDisk.addAction(moveToAction(4.0f, (this.inventory.getHeight() + (((height - this.inventory.getHeight()) - this.frameDisk.getHeight()) * 0.5f)) - 48.0f));
        this.frameTires.addAction(moveToAction((width - this.frameTires.getWidth()) - 4.0f, (this.inventory.getHeight() + (((height - this.inventory.getHeight()) - this.frameTires.getHeight()) * 0.5f)) - 48.0f));
    }

    @Override // mobi.sr.game.ui.menu.garage.InventoryMenu, mobi.sr.game.ui.menu.BackgroundMenuBase, mobi.sr.game.ui.menu.MenuBase
    public void hide(CompleteHandler handler) {
        super.hide(handler);
        float width = getWidth();
        float height = getHeight();
        this.frameDisk.addAction(moveToAction(-this.frameDisk.getWidth(), (this.inventory.getHeight() + (((height - this.inventory.getHeight()) - this.frameDisk.getHeight()) * 0.5f)) - 48.0f));
        this.frameTires.addAction(moveToAction(width, (this.inventory.getHeight() + (((height - this.inventory.getHeight()) - this.frameTires.getHeight()) * 0.5f)) - 48.0f));
    }

    private void loadInventory() {
        List<CarUpgrade> list = new ArrayList<>();
        list.addAll(SRGame.getInstance().getUser().getInventory().getUpgrades(UpgradeType.DISK, SRGame.getInstance().getUser().getGarage().getCurrentCarId()));
        list.addAll(SRGame.getInstance().getUser().getInventory().getUpgrades(UpgradeType.TIRES, SRGame.getInstance().getUser().getGarage().getCurrentCarId()));
        final List<WidgetContainer<UpgradeWidget<?>>> widgets = new ArrayList<>(list.size() + 1);
        for (CarUpgrade carUpgrade : list) {
            UpgradeWidget<?> widget = UpgradeWidget.newInstance(carUpgrade);
            widget.setUpOnly(true);
            widget.setComparatorSource(this.upgradeComparatorSource);
            WidgetContainer<UpgradeWidget<?>> container = new WidgetContainer<>(widget);
            widgets.add(container);
        }
        UpgradeWidget.UpgradeWidgetCreator creator = new UpgradeWidget.UpgradeWidgetCreator() { // from class: mobi.sr.game.ui.menu.garage.WheelInventoryMenu.6
            @Override // mobi.sr.game.ui.UpgradeWidget.UpgradeWidgetCreator
            public UpgradeWidget<?> createUpgradeWidget(CarUpgrade carUpgrade2) {
                UpgradeWidget<?> widget2 = UpgradeWidget.newInstance(carUpgrade2);
                widget2.setUpOnly(false);
                widget2.setComparatorSource(WheelInventoryMenu.this.upgradeComparatorSource);
                WidgetContainer<UpgradeWidget<?>> container2 = new WidgetContainer<>(widget2);
                container2.setPrefWidth(0.0f);
                widgets.add(container2);
                return widget2;
            }

            @Override // mobi.sr.game.ui.UpgradeWidget.UpgradeWidgetCreator
            public UpgradeWidget<?> createUpgradeWidget(Upgrade upgrade) {
                UpgradeWidget<?> widget2 = UpgradeWidget.newInstance(upgrade);
                widget2.setBase(true);
                widget2.setComparatorSource(WheelInventoryMenu.this.upgradeComparatorSource);
                return widget2;
            }
        };
        UserCar car = SRGame.getInstance().getUser().getGarage().getCurrentCar();
        if (this.frameDisk.getSlotType() == UpgradeSlotType.DISK_SLOT) {
            this.frameDisk.bind(car, car.getDiskSlot(), creator);
        } else {
            this.frameDisk.bind(car, car.getFrontDiskSlot(), creator);
        }
        if (this.frameTires.getSlotType() == UpgradeSlotType.TIRES_SLOT) {
            this.frameTires.bind(car, car.getTiresSlot(), creator);
        } else {
            this.frameTires.bind(car, car.getFrontTiresSlot(), creator);
        }
        this.wheelSorter.init(widgets);
        Upgrade upgrade = this.frameDisk.getFrame().getActiveUpgrade();
        if (upgrade != null) {
            this.wheelSorter.selectTires(((BaseDisk) upgrade).getRadius());
        } else {
            this.wheelSorter.selectTires(0.0f);
        }
        addDragAndDrop();
    }

    @Override // mobi.sr.game.ui.menu.garage.InventoryMenu
    protected void addDragAndDrop() {
        super.addDragAndDrop();
        this.dragAndDrop.addTarget(new InventoryMenu.UpgradeFrameDADTarget(this.dragAndDrop, this.inventory, this.frameDisk.getFrame()));
        this.dragAndDrop.addTarget(new InventoryMenu.UpgradeFrameDADTarget(this.dragAndDrop, this.inventory, this.frameTires.getFrame()));
    }

    public boolean isCheckedDisk() {
        return this.wheelSorter.isCheckedDisk();
    }

    public void setCheckedDisk() {
        this.wheelSorter.setCheckedDisk();
    }

    public boolean isCheckedTires() {
        return this.wheelSorter.isCheckedTires();
    }

    public void setCheckedTires() {
        this.wheelSorter.setCheckedTires();
    }

    @Override // mobi.sr.game.ui.menu.garage.InventoryMenu, mobi.sr.game.ui.base.Container, mobi.sr.game.ui.base.IUpdatableWidget
    public void updateWidget() {
        super.updateWidget();
        this.frameDisk.sync(this.inventory);
        this.frameTires.sync(this.inventory);
    }

    public void setListener(WheelInventoryMenuListener listener) {
        super.setListener((InventoryMenu.InventoryMenuListener) listener);
        this.listener = listener;
    }
}
