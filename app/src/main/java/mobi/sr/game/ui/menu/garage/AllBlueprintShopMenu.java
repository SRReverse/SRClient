package mobi.sr.game.ui.menu.garage;

import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.utils.Array;
import java.util.List;
import mobi.square.common.exception.GameException;
import mobi.square.common.net.Pack;
import mobi.square.net.GdxPackListener;
import mobi.sr.game.SRGame;
import mobi.sr.game.stages.GameStage;
import mobi.sr.game.ui.AnimationVisibleManager;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.garage.ShopBlueprintWidget;
import mobi.sr.game.ui.garage.ShopBlueprintsLeftPanel;
import mobi.sr.game.ui.itemlist.DragHorizontalScrollPane;
import mobi.sr.game.ui.itemlist.vertical.AllVerticalItemList;
import mobi.sr.game.ui.menu.MenuBase;
import mobi.sr.game.ui.windows.garage.all.BuyBlueprintWindow;
import mobi.sr.game.utils.SRUtils;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.car.upgrades.UpgradeType;
import mobi.sr.logic.inventory.Inventory;
import mobi.sr.logic.items.IItem;
import mobi.sr.logic.items.ItemType;
import mobi.sr.logic.items.base.BaseBlueprint;
import mobi.sr.logic.items.wrappers.Blueprint;
import mobi.sr.logic.money.Money;
import mobi.sr.logic.shop.Shop;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class AllBlueprintShopMenu extends MenuBase implements IObserver {
    private AnimationVisibleManager aAllVerticalItemListBlueprint;
    private AnimationVisibleManager aShopBlueprintsLeftPanel;
    private AllVerticalItemList<ShopBlueprintWidget> allVerticalItemListBlueprint;
    private BuyBlueprintWindow buyBlueprintWindow;
    private AllBlueprintShopMenuListener listener;
    private Array<ShopBlueprintWidget> shopBlueprintWidgets;
    private ShopBlueprintsLeftPanel shopBlueprintsLeftPanel;
    private Blueprint target;

    public static abstract class AllBlueprintShopMenuListener extends MenuBase.AbstractMenuBaseListener {
    }

    public AllBlueprintShopMenu(GameStage stage) {
        super(stage, false);
        this.shopBlueprintsLeftPanel = ShopBlueprintsLeftPanel.newInstance();
        this.shopBlueprintsLeftPanel.setVisible(false);
        addActor(this.shopBlueprintsLeftPanel);
        this.aShopBlueprintsLeftPanel = new AnimationVisibleManager(this.shopBlueprintsLeftPanel);
        this.allVerticalItemListBlueprint = AllVerticalItemList.newInstance();
        this.allVerticalItemListBlueprint.setVisible(false);
        addActor(this.allVerticalItemListBlueprint);
        this.aAllVerticalItemListBlueprint = new AnimationVisibleManager(this.allVerticalItemListBlueprint);
        this.buyBlueprintWindow = BuyBlueprintWindow.newInstance();
        stage.addActor(this.buyBlueprintWindow);
        this.shopBlueprintWidgets = new Array<>();
        addListeners();
    }

    private void addListeners() {
        AnimationVisibleManager.Animator aLeftPanel = new AnimationVisibleManager.Animator() { // from class: mobi.sr.game.ui.menu.garage.AllBlueprintShopMenu.1
            @Override // mobi.sr.game.ui.AnimationVisibleManager.Animator
            public Action obtainShowAction(Actor actor) {
                return Actions.sequence(Actions.moveTo(-actor.getWidth(), 0.0f), MenuBase.moveToAction(0.0f, 0.0f));
            }

            @Override // mobi.sr.game.ui.AnimationVisibleManager.Animator
            public Action obtainHideAction(Actor actor) {
                return MenuBase.moveToAction(-actor.getWidth(), 0.0f);
            }
        };
        AnimationVisibleManager.Animator aMiddlePanel = new AnimationVisibleManager.Animator() { // from class: mobi.sr.game.ui.menu.garage.AllBlueprintShopMenu.2
            @Override // mobi.sr.game.ui.AnimationVisibleManager.Animator
            public Action obtainShowAction(Actor actor) {
                return Actions.sequence(Actions.parallel(Actions.alpha(0.0f)), MenuBase.transparent000Action());
            }

            @Override // mobi.sr.game.ui.AnimationVisibleManager.Animator
            public Action obtainHideAction(Actor actor) {
                return MenuBase.transparent100Action();
            }
        };
        this.aShopBlueprintsLeftPanel.setAnimator(aLeftPanel);
        this.shopBlueprintsLeftPanel.setListener(new ShopBlueprintsLeftPanel.ShopBlueprintsLeftPanelListener() { // from class: mobi.sr.game.ui.menu.garage.AllBlueprintShopMenu.3
            @Override // mobi.sr.game.ui.garage.ShopBlueprintsLeftPanel.ShopBlueprintsLeftPanelListener
            public void buyClicked() {
                Blueprint blueprint = AllBlueprintShopMenu.this.shopBlueprintsLeftPanel.getBlueprint();
                BaseBlueprint baseBlueprint = AllBlueprintShopMenu.this.shopBlueprintsLeftPanel.getBaseBlueprint();
                int count = AllBlueprintShopMenu.this.shopBlueprintsLeftPanel.getBuyCount();
                if (count > 0) {
                    if (blueprint != null) {
                        AllBlueprintShopMenu.this.buyBlueprintWindow.setBlueprint(blueprint, count);
                        AllBlueprintShopMenu.this.buyBlueprintWindow.show();
                    } else if (baseBlueprint != null) {
                        AllBlueprintShopMenu.this.buyBlueprintWindow.setBaseBlueprint(baseBlueprint, count);
                        AllBlueprintShopMenu.this.buyBlueprintWindow.show();
                    }
                }
            }

            @Override // mobi.sr.game.ui.garage.allsale.LeftPanelBase.LeftPanelBaseListener
            public void backClicked() {
                if (AllBlueprintShopMenu.this.listener != null) {
                    AllBlueprintShopMenu.this.listener.backClicked();
                }
            }
        });
        this.aAllVerticalItemListBlueprint.setAnimator(aMiddlePanel);
        this.allVerticalItemListBlueprint.setListener(new AllVerticalItemList.AllVerticalItemListListener<ShopBlueprintWidget>() { // from class: mobi.sr.game.ui.menu.garage.AllBlueprintShopMenu.4
            @Override // mobi.sr.game.ui.itemlist.vertical.AllVerticalItemList.AllVerticalItemListListener
            public void checked(ShopBlueprintWidget item) {
                if (item == null) {
                    AllBlueprintShopMenu.this.shopBlueprintsLeftPanel.setEmpty();
                } else if (item.getBlueprint() != null) {
                    AllBlueprintShopMenu.this.shopBlueprintsLeftPanel.setBlueprint(item.getBlueprint());
                } else {
                    AllBlueprintShopMenu.this.shopBlueprintsLeftPanel.setBaseBlueprint(item.getBaseBlueprint());
                }
            }
        });
        this.buyBlueprintWindow.setListener(new BuyBlueprintWindow.BuyBlueprintWindowListener() { // from class: mobi.sr.game.ui.menu.garage.AllBlueprintShopMenu.5
            @Override // mobi.sr.game.ui.windows.garage.all.BuyBlueprintWindow.BuyBlueprintWindowListener
            public void buyClicked() {
                AllBlueprintShopMenu.this.buyBlueprintWindow.hide();
                BaseBlueprint baseBlueprint = AllBlueprintShopMenu.this.shopBlueprintsLeftPanel.getBaseBlueprint();
                int count = AllBlueprintShopMenu.this.shopBlueprintsLeftPanel.getBuyCount();
                if (baseBlueprint != null && count > 0) {
                    Money price = baseBlueprint.getPrice().multiple(count);
                    User user = SRGame.getInstance().getUser();
                    if (user.getMoney().checkMoney(price)) {
                        AllBlueprintShopMenu.this.stage.showLoading(null);
                        try {
                            SRGame.getInstance().getController().buyItem(baseBlueprint.getBaseId(), count, ItemType.BLUEPRINT, new GdxPackListener() { // from class: mobi.sr.game.ui.menu.garage.AllBlueprintShopMenu.5.1
                                @Override // mobi.square.net.IGdxPackListener
                                public void onReceive(Pack pack) {
                                    AllBlueprintShopMenu.this.stage.hideLoading();
                                    if (pack.isOk()) {
                                        try {
                                            IItem item = SRGame.getInstance().getController().handleBuyItem(pack);
                                            if (item != null) {
                                                Blueprint wrapped = Blueprint.wrapItem(item);
                                                IItem inventoryItem = SRGame.getInstance().getUser().getInventory().getItem(wrapped.getBaseId(), wrapped.getType());
                                                if (inventoryItem != null) {
                                                    AllBlueprintShopMenu.this.updateBlueprint(Blueprint.wrapItem(inventoryItem));
                                                }
                                            }
                                        } catch (GameException ex) {
                                            AllBlueprintShopMenu.this.stage.handleGameException(ex);
                                        }
                                    }
                                }
                            });
                            return;
                        } catch (GameException ex) {
                            AllBlueprintShopMenu.this.stage.hideLoading();
                            AllBlueprintShopMenu.this.stage.handleGameException(ex);
                            return;
                        }
                    }
                    if (SRUtils.moneyIsNotEnoughDollar(user, price)) {
                        AllBlueprintShopMenu.this.stage.showNotEnoughMoney(price);
                    }
                }
            }

            @Override // mobi.sr.game.ui.windows.WindowBase.WindowBaseListener
            public void closeClicked() {
            }
        });
    }

    private void fillAllBlueprints() {
        this.allVerticalItemListBlueprint.clearItems();
        for (ShopBlueprintWidget widget : this.shopBlueprintWidgets) {
            this.allVerticalItemListBlueprint.addItem(widget);
        }
        this.allVerticalItemListBlueprint.composition(false);
    }

    private void fillBlueprints(UpgradeType type) {
        this.allVerticalItemListBlueprint.clearItems();
        for (ShopBlueprintWidget widget : this.shopBlueprintWidgets) {
            if (widget.getBaseBlueprint().getUpgradeType() == type) {
                this.allVerticalItemListBlueprint.addItem(widget);
            }
        }
        this.allVerticalItemListBlueprint.composition(false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateBlueprint(Blueprint blueprint) {
        if (blueprint == null) {
            this.shopBlueprintsLeftPanel.setEmpty();
            return;
        }
        if (this.shopBlueprintsLeftPanel.getBaseBlueprint() != null && this.shopBlueprintsLeftPanel.getBaseBlueprint().getBaseId() == blueprint.getBaseId()) {
            this.shopBlueprintsLeftPanel.setBlueprint(blueprint);
        }
        for (ShopBlueprintWidget shopBlueprintWidget : this.shopBlueprintWidgets) {
            if (shopBlueprintWidget.getBaseBlueprint() != null && shopBlueprintWidget.getBaseBlueprint().getBaseId() == blueprint.getBaseId()) {
                shopBlueprintWidget.setBlueprint(blueprint);
                return;
            }
        }
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void show(CompleteHandler handler) {
        super.show(handler);
        float width = getWidth();
        float height = getHeight();
        this.shopBlueprintsLeftPanel.setSize(this.shopBlueprintsLeftPanel.getPrefWidth(), height);
        this.allVerticalItemListBlueprint.setSize(width - this.shopBlueprintsLeftPanel.getWidth(), height);
        this.allVerticalItemListBlueprint.setPosition(this.shopBlueprintsLeftPanel.getWidth(), 0.0f);
        fillAllBlueprints();
        this.allVerticalItemListBlueprint.composition(false);
        if (this.target != null) {
            BaseBlueprint base = this.target.getBaseItem();
            for (ShopBlueprintWidget shopBlueprintWidget : this.allVerticalItemListBlueprint.getItems()) {
                BaseBlueprint baseBlueprint = shopBlueprintWidget.getBaseBlueprint();
                if (base.getBaseId() == baseBlueprint.getBaseId()) {
                    shopBlueprintWidget.setChecked(true);
                    DragHorizontalScrollPane pane = this.allVerticalItemListBlueprint.getPane();
                    pane.scrollTo(shopBlueprintWidget.getX(1) - (pane.getScrollWidth() * 0.5f), shopBlueprintWidget.getY(1) - (pane.getScrollHeight() * 0.5f), pane.getScrollWidth(), pane.getScrollHeight());
                    break;
                }
            }
        }
        this.aShopBlueprintsLeftPanel.show();
        this.aAllVerticalItemListBlueprint.show();
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void hide(CompleteHandler handler) {
        super.hide(handler);
        getWidth();
        this.aShopBlueprintsLeftPanel.hide();
        this.aAllVerticalItemListBlueprint.hide();
    }

    public void loadShop(int shopIndex) {
        List<BaseBlueprint> list = Shop.getInstance().getBlueprints(shopIndex);
        Inventory inventory = SRGame.getInstance().getUser().getInventory();
        this.shopBlueprintWidgets.clear();
        for (BaseBlueprint baseBlueprint : list) {
            IItem item = inventory.getItem(baseBlueprint.getBaseId(), ItemType.BLUEPRINT);
            if (item != null) {
                ShopBlueprintWidget shopBlueprintWidget = ShopBlueprintWidget.newInstance(Blueprint.wrapItem(item));
                this.shopBlueprintWidgets.add(shopBlueprintWidget);
            } else {
                ShopBlueprintWidget shopBlueprintWidget2 = ShopBlueprintWidget.newInstance(baseBlueprint);
                this.shopBlueprintWidgets.add(shopBlueprintWidget2);
            }
        }
    }

    @Override // mobi.sr.game.utils.observer.IObserver
    public void onEvent(Object sender, int event, Object... objects) {
        if (isVisible()) {
            this.shopBlueprintsLeftPanel.updateButtonBuy();
            if (this.buyBlueprintWindow.isVisible()) {
                this.buyBlueprintWindow.updateWidget();
            }
        }
    }

    public void setBlueprint(Blueprint blueprint) {
        this.target = blueprint;
    }

    public void setListener(AllBlueprintShopMenuListener listener) {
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
