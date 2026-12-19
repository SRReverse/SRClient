package mobi.sr.game.ui.menu.garage;

import java.util.ArrayList;
import java.util.List;
import mobi.sr.game.SRGame;
import mobi.sr.game.stages.GameStage;
import mobi.sr.game.ui.UpgradePrice;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.frame.ShopUpgradeFrame;
import mobi.sr.game.ui.frame.UpgradeFrame;
import mobi.sr.game.ui.itemlist.sorter.WheelSorter;
import mobi.sr.game.utils.SRUtils;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.base.BaseDisk;
import mobi.sr.logic.car.base.BaseTires;
import mobi.sr.logic.car.upgrades.Upgrade;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.car.upgrades.UpgradeType;

/* JADX INFO: loaded from: classes.dex */
@Deprecated
public class WheelUpgradeShopMenu extends UpgradeShopMenu {
    private ShopUpgradeFrame<Upgrade> frameDisk;
    private ShopUpgradeFrame<Upgrade> frameTires;
    private WheelSorter wheelSorter;

    public WheelUpgradeShopMenu(GameStage stage) {
        super(stage);
        this.frameDisk = ShopUpgradeFrame.newInstance();
        this.frameDisk.setChecker(UpgradeFrame.SHOP_CHECKER);
        this.frameDisk.setSlotType(UpgradeSlotType.DISK_SLOT);
        this.frameTires = ShopUpgradeFrame.newInstance();
        this.frameTires.setChecker(UpgradeFrame.SHOP_CHECKER);
        this.frameTires.setSlotType(UpgradeSlotType.TIRES_SLOT);
        addFrame(this.frameDisk);
        addFrame(this.frameTires);
        this.wheelSorter = new WheelSorter();
        this.wheelSorter.setFillParent(true);
        this.shopUpgradeList.setSorter(this.wheelSorter);
        addListeners();
    }

    private void hideAll() {
        this.frameDisk.setVisible(false);
        this.frameTires.setVisible(false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showDiskFrame() {
        hideAll();
        this.frameDisk.setVisible(true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showTiresFrame() {
        hideAll();
        this.frameTires.setVisible(true);
    }

    private void addListeners() {
        this.frameDisk.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.garage.WheelUpgradeShopMenu.1
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object object, int event, Object... params) {
                Upgrade upgrade = WheelUpgradeShopMenu.this.frameDisk.getActiveUpgrade();
                if (upgrade != null) {
                    WheelUpgradeShopMenu.this.wheelSorter.selectTires(((BaseDisk) upgrade).getRadius());
                } else {
                    WheelUpgradeShopMenu.this.wheelSorter.selectTires(0.0f);
                }
            }
        });
        this.wheelSorter.setListener(new WheelSorter.WheelSorterListener() { // from class: mobi.sr.game.ui.menu.garage.WheelUpgradeShopMenu.2
            @Override // mobi.sr.game.ui.itemlist.sorter.WheelSorter.WheelSorterListener
            public void showTires(float radius) {
                WheelUpgradeShopMenu.this.showTiresFrame();
                WheelUpgradeShopMenu.this.shopUpgradeList.clearUpgradeWidgets();
                for (UpgradePrice widget : WheelUpgradeShopMenu.this.shopUpgradeList.getUpgradeWidgets()) {
                    Upgrade upgrade = widget.getUpgrade();
                    if (upgrade.getType() == UpgradeType.TIRES) {
                        BaseTires tires = (BaseTires) upgrade;
                        if (tires.getRadius() == radius) {
                            WheelUpgradeShopMenu.this.shopUpgradeList.addUpgradeWidget(widget);
                        }
                    }
                }
            }

            @Override // mobi.sr.game.ui.itemlist.sorter.WheelSorter.WheelSorterListener
            public void showDisks(float radius) {
                WheelUpgradeShopMenu.this.showDiskFrame();
                WheelUpgradeShopMenu.this.shopUpgradeList.clearUpgradeWidgets();
                for (UpgradePrice widget : WheelUpgradeShopMenu.this.shopUpgradeList.getUpgradeWidgets()) {
                    Upgrade upgrade = widget.getUpgrade();
                    if (upgrade.getType() == UpgradeType.DISK) {
                        BaseDisk disk = (BaseDisk) upgrade;
                        if (disk.getRadius() == radius) {
                            WheelUpgradeShopMenu.this.shopUpgradeList.addUpgradeWidget(widget);
                        }
                    }
                }
            }
        });
    }

    public void loadDiskAndTiresList(int shopIndex) {
        UserCar userCar = SRGame.getInstance().getUser().getGarage().getCurrentCar();
        List<? extends Upgrade> list1 = SRUtils.getUpgradeShopList(shopIndex, UpgradeType.DISK, userCar.getBaseCar(), null);
        List<? extends Upgrade> list2 = SRUtils.getUpgradeShopList(shopIndex, UpgradeType.TIRES, userCar.getBaseCar(), null);
        ArrayList<Upgrade> upgrades = new ArrayList<>(list1.size() + list2.size());
        upgrades.addAll(list1);
        upgrades.addAll(list2);
        this.shopUpgradeList.setUpgrades(upgrades, UpgradeSlotType.DISK_SLOT);
        this.wheelSorter.init(upgrades);
        addDragAndDropAndComparatorSource();
        bind();
    }

    @Override // mobi.sr.game.ui.menu.garage.UpgradeShopMenu, mobi.sr.game.ui.menu.MenuBase
    public void show(CompleteHandler handler) {
        super.show(handler);
        this.frameDisk.setPosition(-this.frameDisk.getWidth(), this.shopUpgradeList.getHeight() + 60.0f);
        this.frameTires.setPosition(-this.frameDisk.getWidth(), this.shopUpgradeList.getHeight() + 60.0f);
        this.frameDisk.addAction(moveToAction(16.0f, this.shopUpgradeList.getHeight() + 60.0f));
        this.frameTires.addAction(moveToAction(16.0f, this.shopUpgradeList.getHeight() + 60.0f));
    }

    @Override // mobi.sr.game.ui.menu.garage.UpgradeShopMenu, mobi.sr.game.ui.menu.MenuBase
    public void hide(CompleteHandler handler) {
        super.hide(handler);
        this.frameDisk.addAction(moveToAction(-this.frameDisk.getWidth(), this.shopUpgradeList.getHeight() + 60.0f));
        this.frameTires.addAction(moveToAction(-this.frameDisk.getWidth(), this.shopUpgradeList.getHeight() + 60.0f));
    }

    public void setCheckedDisk() {
        this.wheelSorter.setCheckedDisk();
        showDiskFrame();
    }

    public void setCheckedTires() {
        this.wheelSorter.setCheckedTires();
        showTiresFrame();
    }
}
