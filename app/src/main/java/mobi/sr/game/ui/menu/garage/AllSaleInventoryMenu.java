package mobi.sr.game.ui.menu.garage;

import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.utils.Array;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import mobi.square.common.exception.GameException;
import mobi.sr.game.SRGame;
import mobi.sr.game.stages.GameStage;
import mobi.sr.game.ui.AnimationVisibleManager;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.garage.allsale.BlueprintsLeftPanel;
import mobi.sr.game.ui.garage.allsale.RightPanel;
import mobi.sr.game.ui.garage.allsale.SaleBlueprintWidget;
import mobi.sr.game.ui.garage.allsale.SaleUpgradeWidget;
import mobi.sr.game.ui.garage.allsale.UpgradeLeftPanel;
import mobi.sr.game.ui.itemlist.sorter.AllSaleVerticalSorter;
import mobi.sr.game.ui.itemlist.vertical.AllVerticalItemList;
import mobi.sr.game.ui.menu.MenuBase;
import mobi.sr.game.ui.windows.garage.all.SaleBlueprintWindow;
import mobi.sr.logic.car.upgrades.CarUpgrade;
import mobi.sr.logic.car.upgrades.UpgradeType;
import mobi.sr.logic.items.IItem;
import mobi.sr.logic.items.ItemType;
import mobi.sr.logic.items.wrappers.Blueprint;

/* JADX INFO: loaded from: classes3.dex */
public class AllSaleInventoryMenu extends MenuBase {
    private AnimationVisibleManager aBlueprintsLeftPanel;
    private AnimationVisibleManager aSaleVerticalItemListBlueprint;
    private AnimationVisibleManager aSaleVerticalItemListUpgrade;
    private AnimationVisibleManager aUpgradeLeftPanel;
    private BlueprintsLeftPanel blueprintsLeftPanel;
    private AllSaleInventoryMenuListener listener;
    private RightPanel rightPanel;
    private Array<SaleBlueprintWidget> saleBlueprintWidgets;
    private SaleBlueprintWindow saleBlueprintWindow;
    private Array<SaleUpgradeWidget> saleUpgradeWidgets;
    private AllVerticalItemList<SaleBlueprintWidget> saleVerticalItemListBlueprint;
    private AllVerticalItemList<SaleUpgradeWidget> saleVerticalItemListUpgrade;
    private UpgradeLeftPanel upgradeLeftPanel;

    public static abstract class AllSaleInventoryMenuListener extends MenuBase.AbstractMenuBaseListener {
    }

    public AllSaleInventoryMenu(GameStage stage) {
        super(stage, false);
        this.upgradeLeftPanel = UpgradeLeftPanel.newInstance();
        this.upgradeLeftPanel.setVisible(false);
        addActor(this.upgradeLeftPanel);
        this.aUpgradeLeftPanel = new AnimationVisibleManager(this.upgradeLeftPanel);
        this.blueprintsLeftPanel = BlueprintsLeftPanel.newInstance();
        this.blueprintsLeftPanel.setVisible(false);
        addActor(this.blueprintsLeftPanel);
        this.aBlueprintsLeftPanel = new AnimationVisibleManager(this.blueprintsLeftPanel);
        this.saleVerticalItemListUpgrade = AllVerticalItemList.newInstance();
        this.saleVerticalItemListUpgrade.setVisible(false);
        addActor(this.saleVerticalItemListUpgrade);
        this.aSaleVerticalItemListUpgrade = new AnimationVisibleManager(this.saleVerticalItemListUpgrade);
        this.saleVerticalItemListBlueprint = AllVerticalItemList.newInstance();
        this.saleVerticalItemListBlueprint.setVisible(false);
        addActor(this.saleVerticalItemListBlueprint);
        this.aSaleVerticalItemListBlueprint = new AnimationVisibleManager(this.saleVerticalItemListBlueprint);
        this.rightPanel = RightPanel.newInstance();
        addActor(this.rightPanel);
        this.saleBlueprintWindow = SaleBlueprintWindow.newInstance();
        stage.addActor(this.saleBlueprintWindow);
        this.saleUpgradeWidgets = new Array<>();
        this.saleBlueprintWidgets = new Array<>();
        addListeners();
    }

    private void addListeners() {
        AnimationVisibleManager.Animator aLeftPanel = new AnimationVisibleManager.Animator() { // from class: mobi.sr.game.ui.menu.garage.AllSaleInventoryMenu.1
            @Override // mobi.sr.game.ui.AnimationVisibleManager.Animator
            public Action obtainShowAction(Actor actor) {
                return Actions.sequence(Actions.moveTo(-actor.getWidth(), 0.0f), MenuBase.moveToAction(0.0f, 0.0f));
            }

            @Override // mobi.sr.game.ui.AnimationVisibleManager.Animator
            public Action obtainHideAction(Actor actor) {
                return MenuBase.moveToAction(-actor.getWidth(), 0.0f);
            }
        };
        AnimationVisibleManager.Animator aMiddlePanel = new AnimationVisibleManager.Animator() { // from class: mobi.sr.game.ui.menu.garage.AllSaleInventoryMenu.2
            @Override // mobi.sr.game.ui.AnimationVisibleManager.Animator
            public Action obtainShowAction(Actor actor) {
                return Actions.sequence(Actions.parallel(Actions.alpha(0.0f)), MenuBase.transparent000Action());
            }

            @Override // mobi.sr.game.ui.AnimationVisibleManager.Animator
            public Action obtainHideAction(Actor actor) {
                return MenuBase.transparent100Action();
            }
        };
        this.aUpgradeLeftPanel.setAnimator(aLeftPanel);
        this.upgradeLeftPanel.setListener(new UpgradeLeftPanel.UpgradeLeftPanelListener() { // from class: mobi.sr.game.ui.menu.garage.AllSaleInventoryMenu.3
            @Override // mobi.sr.game.ui.garage.allsale.UpgradeLeftPanel.UpgradeLeftPanelListener
            public void saleClicked() {
                try {
                    CarUpgrade carUpgrade = AllSaleInventoryMenu.this.upgradeLeftPanel.getCarUpgrade();
                    if (carUpgrade != null) {
                        SRGame.getInstance().getController().sellUpgrades(carUpgrade.getId());
                        AllSaleInventoryMenu.this.removeUpgrade(carUpgrade.getId());
                    }
                } catch (GameException ex) {
                    AllSaleInventoryMenu.this.stage.handleGameException(ex);
                    if (AllSaleInventoryMenu.this.listener != null) {
                        AllSaleInventoryMenu.this.listener.backClicked();
                    }
                }
            }

            @Override // mobi.sr.game.ui.garage.allsale.LeftPanelBase.LeftPanelBaseListener
            public void backClicked() {
                if (AllSaleInventoryMenu.this.listener != null) {
                    AllSaleInventoryMenu.this.listener.backClicked();
                }
            }
        });
        this.aBlueprintsLeftPanel.setAnimator(aLeftPanel);
        this.blueprintsLeftPanel.setListener(new BlueprintsLeftPanel.BlueprintsLeftPanelListener() { // from class: mobi.sr.game.ui.menu.garage.AllSaleInventoryMenu.4
            @Override // mobi.sr.game.ui.garage.allsale.BlueprintsLeftPanel.BlueprintsLeftPanelListener
            public void saleClicked() {
                Blueprint blueprint = AllSaleInventoryMenu.this.blueprintsLeftPanel.getBlueprint();
                int count = AllSaleInventoryMenu.this.blueprintsLeftPanel.getSellCount();
                if (blueprint != null && count > 0) {
                    try {
                        int blueprintCount = blueprint.getCount();
                        SRGame.getInstance().getController().sellItem(blueprint.getId(), count);
                        if (blueprintCount <= count) {
                            AllSaleInventoryMenu.this.removeBlueprint(blueprint.getId());
                        } else {
                            AllSaleInventoryMenu.this.updateBlueprint(blueprint.getId());
                        }
                        AllSaleInventoryMenu.this.saleVerticalItemListBlueprint.selectFirst();
                    } catch (GameException ex) {
                        AllSaleInventoryMenu.this.stage.handleGameException(ex);
                        if (AllSaleInventoryMenu.this.listener != null) {
                            AllSaleInventoryMenu.this.listener.backClicked();
                        }
                    }
                }
            }

            @Override // mobi.sr.game.ui.garage.allsale.LeftPanelBase.LeftPanelBaseListener
            public void backClicked() {
                if (AllSaleInventoryMenu.this.listener != null) {
                    AllSaleInventoryMenu.this.listener.backClicked();
                }
            }
        });
        this.aSaleVerticalItemListUpgrade.setAnimator(aMiddlePanel);
        this.saleVerticalItemListUpgrade.setListener(new AllVerticalItemList.AllVerticalItemListListener<SaleUpgradeWidget>() { // from class: mobi.sr.game.ui.menu.garage.AllSaleInventoryMenu.5
            @Override // mobi.sr.game.ui.itemlist.vertical.AllVerticalItemList.AllVerticalItemListListener
            public void checked(SaleUpgradeWidget item) {
                AllSaleInventoryMenu.this.upgradeLeftPanel.setCarUpgrade(item != null ? item.getCarUpgrade() : null);
            }
        });
        this.aSaleVerticalItemListBlueprint.setAnimator(aMiddlePanel);
        this.saleVerticalItemListBlueprint.setListener(new AllVerticalItemList.AllVerticalItemListListener<SaleBlueprintWidget>() { // from class: mobi.sr.game.ui.menu.garage.AllSaleInventoryMenu.6
            @Override // mobi.sr.game.ui.itemlist.vertical.AllVerticalItemList.AllVerticalItemListListener
            public void checked(SaleBlueprintWidget item) {
                AllSaleInventoryMenu.this.blueprintsLeftPanel.setBlueprint(item != null ? item.getBlueprint() : null);
            }
        });
        this.rightPanel.setListener(new AllSaleVerticalSorter.AllSaleVerticalSorterListener() { // from class: mobi.sr.game.ui.menu.garage.AllSaleInventoryMenu.7
            @Override // mobi.sr.game.ui.itemlist.sorter.AllSaleVerticalSorter.AllSaleVerticalSorterListener
            public void blueprintsChecked() {
                AllSaleInventoryMenu.this.aBlueprintsLeftPanel.show();
                AllSaleInventoryMenu.this.aUpgradeLeftPanel.hide();
                if (AllSaleInventoryMenu.this.blueprintsLeftPanel.getZIndex() < AllSaleInventoryMenu.this.upgradeLeftPanel.getZIndex()) {
                    AllSaleInventoryMenu.this.swapActor(AllSaleInventoryMenu.this.blueprintsLeftPanel, AllSaleInventoryMenu.this.upgradeLeftPanel);
                }
                AllSaleInventoryMenu.this.aSaleVerticalItemListUpgrade.hide();
                AllSaleInventoryMenu.this.aSaleVerticalItemListBlueprint.show();
                if (AllSaleInventoryMenu.this.saleVerticalItemListBlueprint.getZIndex() < AllSaleInventoryMenu.this.saleVerticalItemListUpgrade.getZIndex()) {
                    AllSaleInventoryMenu.this.swapActor(AllSaleInventoryMenu.this.saleVerticalItemListBlueprint, AllSaleInventoryMenu.this.saleVerticalItemListUpgrade);
                }
                AllSaleInventoryMenu.this.fillBlueprints();
            }

            @Override // mobi.sr.game.ui.itemlist.sorter.AllSaleVerticalSorter.AllSaleVerticalSorterListener
            public void allChecked() {
                AllSaleInventoryMenu.this.aUpgradeLeftPanel.show();
                AllSaleInventoryMenu.this.aBlueprintsLeftPanel.hide();
                if (AllSaleInventoryMenu.this.upgradeLeftPanel.getZIndex() < AllSaleInventoryMenu.this.blueprintsLeftPanel.getZIndex()) {
                    AllSaleInventoryMenu.this.swapActor(AllSaleInventoryMenu.this.blueprintsLeftPanel, AllSaleInventoryMenu.this.upgradeLeftPanel);
                }
                AllSaleInventoryMenu.this.aSaleVerticalItemListUpgrade.show();
                AllSaleInventoryMenu.this.aSaleVerticalItemListBlueprint.hide();
                if (AllSaleInventoryMenu.this.saleVerticalItemListUpgrade.getZIndex() < AllSaleInventoryMenu.this.saleVerticalItemListBlueprint.getZIndex()) {
                    AllSaleInventoryMenu.this.swapActor(AllSaleInventoryMenu.this.saleVerticalItemListBlueprint, AllSaleInventoryMenu.this.saleVerticalItemListUpgrade);
                }
                AllSaleInventoryMenu.this.fillAllUpgrades();
            }

            @Override // mobi.sr.game.ui.itemlist.sorter.AllSaleVerticalSorter.AllSaleVerticalSorterListener
            public void upgradeChecked(UpgradeType type) {
                AllSaleInventoryMenu.this.aUpgradeLeftPanel.show();
                AllSaleInventoryMenu.this.aBlueprintsLeftPanel.hide();
                if (AllSaleInventoryMenu.this.upgradeLeftPanel.getZIndex() < AllSaleInventoryMenu.this.blueprintsLeftPanel.getZIndex()) {
                    AllSaleInventoryMenu.this.swapActor(AllSaleInventoryMenu.this.blueprintsLeftPanel, AllSaleInventoryMenu.this.upgradeLeftPanel);
                }
                AllSaleInventoryMenu.this.aSaleVerticalItemListUpgrade.show();
                AllSaleInventoryMenu.this.aSaleVerticalItemListBlueprint.hide();
                if (AllSaleInventoryMenu.this.saleVerticalItemListUpgrade.getZIndex() < AllSaleInventoryMenu.this.saleVerticalItemListBlueprint.getZIndex()) {
                    AllSaleInventoryMenu.this.swapActor(AllSaleInventoryMenu.this.saleVerticalItemListBlueprint, AllSaleInventoryMenu.this.saleVerticalItemListUpgrade);
                }
                AllSaleInventoryMenu.this.fillUpgrades(type);
            }
        });
        this.saleBlueprintWindow.setListener(new SaleBlueprintWindow.SaleBlueprintWindowListener() { // from class: mobi.sr.game.ui.menu.garage.AllSaleInventoryMenu.8
            @Override // mobi.sr.game.ui.windows.garage.all.SaleBlueprintWindow.SaleBlueprintWindowListener
            public void saleClicked() {
                AllSaleInventoryMenu.this.saleBlueprintWindow.hide(new CompleteHandler() { // from class: mobi.sr.game.ui.menu.garage.AllSaleInventoryMenu.8.1
                    @Override // mobi.sr.game.ui.base.CompleteHandler
                    public void onComplete() {
                        Blueprint blueprint = AllSaleInventoryMenu.this.saleBlueprintWindow.getBlueprint();
                        int count = AllSaleInventoryMenu.this.saleBlueprintWindow.getCount();
                        if (blueprint != null && count > 0) {
                            try {
                                int blueprintCount = blueprint.getCount();
                                SRGame.getInstance().getController().sellItem(blueprint.getId(), count);
                                if (blueprintCount <= count) {
                                    AllSaleInventoryMenu.this.removeBlueprint(blueprint.getId());
                                } else {
                                    AllSaleInventoryMenu.this.updateBlueprint(blueprint.getId());
                                }
                            } catch (GameException ex) {
                                AllSaleInventoryMenu.this.stage.handleGameException(ex);
                                if (AllSaleInventoryMenu.this.listener != null) {
                                    AllSaleInventoryMenu.this.listener.backClicked();
                                }
                            }
                        }
                    }
                });
            }

            @Override // mobi.sr.game.ui.windows.WindowBase.WindowBaseListener
            public void closeClicked() {
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void fillAllUpgrades() {
        this.saleVerticalItemListUpgrade.clearItems();
        for (SaleUpgradeWidget saleUpgradeWidget : this.saleUpgradeWidgets) {
            this.saleVerticalItemListUpgrade.addItem(saleUpgradeWidget);
        }
        this.saleVerticalItemListUpgrade.composition(false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void fillUpgrades(UpgradeType type) {
        this.saleVerticalItemListUpgrade.clearItems();
        for (SaleUpgradeWidget saleUpgradeWidget : this.saleUpgradeWidgets) {
            if (saleUpgradeWidget.getCarUpgrade().getType() == type) {
                this.saleVerticalItemListUpgrade.addItem(saleUpgradeWidget);
            }
        }
        this.saleVerticalItemListUpgrade.composition(false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void fillBlueprints() {
        this.saleVerticalItemListBlueprint.clearItems();
        for (SaleBlueprintWidget saleBlueprintWidget : this.saleBlueprintWidgets) {
            this.saleVerticalItemListBlueprint.addItem(saleBlueprintWidget);
        }
        this.saleVerticalItemListBlueprint.composition(false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void removeUpgrade(long id) {
        if (this.upgradeLeftPanel.getCarUpgrade() != null && this.upgradeLeftPanel.getCarUpgrade().getId() == id) {
            this.upgradeLeftPanel.setCarUpgrade(null);
        }
        int size = this.saleUpgradeWidgets.size;
        for (int i = 0; i < size; i++) {
            SaleUpgradeWidget widget = this.saleUpgradeWidgets.get(i);
            if (widget.getCarUpgrade() != null && widget.getCarUpgrade().getId() == id) {
                this.saleUpgradeWidgets.removeIndex(i);
                if (this.saleVerticalItemListUpgrade.containsItem(widget)) {
                    this.saleVerticalItemListUpgrade.removeItem(widget);
                    return;
                }
                return;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateBlueprint(long id) {
        if (this.blueprintsLeftPanel.getBlueprint() != null && this.blueprintsLeftPanel.getBlueprint().getId() == id) {
            this.blueprintsLeftPanel.updateWidget();
        }
        int size = this.saleBlueprintWidgets.size;
        for (int i = 0; i < size; i++) {
            SaleBlueprintWidget widget = this.saleBlueprintWidgets.get(i);
            if (widget.getBlueprint() != null && widget.getBlueprint().getId() == id) {
                widget.updateWidget();
                return;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void removeBlueprint(long id) {
        if (this.blueprintsLeftPanel.getBlueprint() != null && this.blueprintsLeftPanel.getBlueprint().getId() == id) {
            this.blueprintsLeftPanel.setBlueprint(null);
        }
        int size = this.saleBlueprintWidgets.size;
        for (int i = 0; i < size; i++) {
            SaleBlueprintWidget widget = this.saleBlueprintWidgets.get(i);
            if (widget.getBlueprint() != null && widget.getBlueprint().getId() == id) {
                this.saleBlueprintWidgets.removeIndex(i);
                if (this.saleVerticalItemListBlueprint.containsItem(widget)) {
                    this.saleVerticalItemListBlueprint.removeItem(widget);
                    return;
                }
                return;
            }
        }
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void show(CompleteHandler handler) {
        loadInventory();
        super.show(handler);
        float width = getWidth();
        float height = getHeight();
        this.upgradeLeftPanel.setSize(this.upgradeLeftPanel.getPrefWidth(), height);
        this.blueprintsLeftPanel.setSize(this.blueprintsLeftPanel.getPrefWidth(), height);
        this.rightPanel.setSize(this.rightPanel.getPrefWidth(), height);
        this.saleVerticalItemListUpgrade.setSize((width - this.upgradeLeftPanel.getWidth()) - this.rightPanel.getWidth(), height);
        this.saleVerticalItemListUpgrade.setPosition(this.upgradeLeftPanel.getWidth(), 0.0f);
        this.saleVerticalItemListBlueprint.setSize((width - this.blueprintsLeftPanel.getWidth()) - this.rightPanel.getWidth(), height);
        this.saleVerticalItemListBlueprint.setPosition(this.blueprintsLeftPanel.getWidth(), 0.0f);
        this.rightPanel.setPosition(width, 0.0f);
        this.rightPanel.addAction(moveToAction(width - this.rightPanel.getWidth(), 0.0f));
        if (this.rightPanel.isAllChecked()) {
            fillAllUpgrades();
        } else {
            this.rightPanel.setAllChecked();
        }
        this.aUpgradeLeftPanel.show();
        this.aSaleVerticalItemListUpgrade.show();
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void hide(CompleteHandler handler) {
        super.hide(handler);
        float width = getWidth();
        if (this.aBlueprintsLeftPanel.isShown()) {
            this.aBlueprintsLeftPanel.hide();
        }
        if (this.aUpgradeLeftPanel.isShown()) {
            this.aUpgradeLeftPanel.hide();
        }
        if (this.aSaleVerticalItemListUpgrade.isShown()) {
            this.aSaleVerticalItemListUpgrade.hide();
        }
        if (this.aSaleVerticalItemListBlueprint.isShown()) {
            this.aSaleVerticalItemListBlueprint.hide();
        }
        this.rightPanel.addAction(moveToAction(width, 0.0f));
    }

    private void loadInventory() {
        List<CarUpgrade> upgrades = SRGame.getInstance().getUser().getInventory().getUpgrades();
        List<IItem> blueprints = SRGame.getInstance().getUser().getInventory().getItems(ItemType.BLUEPRINT);
        Collections.sort(blueprints, new Comparator<IItem>() { // from class: mobi.sr.game.ui.menu.garage.AllSaleInventoryMenu.9
            @Override // java.util.Comparator
            public int compare(IItem o1, IItem o2) {
                Blueprint item1 = Blueprint.wrapItem(o1);
                Blueprint item2 = Blueprint.wrapItem(o2);
                if (item1.getBaseItem().getGrade().getIndex() > item2.getBaseItem().getGrade().getIndex()) {
                    return 1;
                }
                if (item1.getBaseItem().getGrade().getIndex() < item2.getBaseItem().getGrade().getIndex()) {
                    return -1;
                }
                if (item1.getBaseItem().getUpgradeType().getIndex() > item2.getBaseItem().getUpgradeType().getIndex()) {
                    return 1;
                }
                return item1.getBaseItem().getUpgradeType().getIndex() < item2.getBaseItem().getUpgradeType().getIndex() ? -1 : 0;
            }
        });
        this.saleUpgradeWidgets.clear();
        for (CarUpgrade carUpgrade : upgrades) {
            if (carUpgrade.getBaseUpgrade() != null) {
                SaleUpgradeWidget saleUpgradeWidget = SaleUpgradeWidget.newInstance(carUpgrade);
                this.saleUpgradeWidgets.add(saleUpgradeWidget);
            }
        }
        this.saleBlueprintWidgets.clear();
        for (IItem item : blueprints) {
            if (item.getBaseItem() != null) {
                SaleBlueprintWidget saleBlueprintWidget = SaleBlueprintWidget.newInstance(Blueprint.wrapItem(item));
                this.saleBlueprintWidgets.add(saleBlueprintWidget);
            }
        }
    }

    public void setListener(AllSaleInventoryMenuListener listener) {
        super.setListener((MenuBase.MenuBaseListener) listener);
        this.listener = listener;
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void hardwareBackPressed() {
        if (isShown() && this.listener != null) {
            this.listener.backClicked();
        }
    }
}
