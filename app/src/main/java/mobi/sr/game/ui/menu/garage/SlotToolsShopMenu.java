package mobi.sr.game.ui.menu.garage;

import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop;
import com.badlogic.gdx.utils.IntMap;
import java.util.HashMap;
import java.util.List;
import mobi.square.common.exception.GameException;
import mobi.square.common.net.Pack;
import mobi.square.net.GdxPackListener;
import mobi.sr.game.SRGame;
import mobi.sr.game.stages.GameStage;
import mobi.sr.game.ui.PriceToolsWidget;
import mobi.sr.game.ui.ToolsFrameDescription;
import mobi.sr.game.ui.ToolsWidget;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.base.EventDropTarget;
import mobi.sr.game.ui.frame.ToolsFrame;
import mobi.sr.game.ui.itemlist.DragUpScrollPane;
import mobi.sr.game.ui.itemlist.ToolsShopItemList;
import mobi.sr.game.ui.itemlist.sorter.AllSorter;
import mobi.sr.game.ui.menu.BackgroundMenuBase;
import mobi.sr.game.ui.menu.MenuBase;
import mobi.sr.game.utils.SRUtils;
import mobi.sr.game.utils.ToolsStore;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.items.IItem;
import mobi.sr.logic.items.base.BaseTools;
import mobi.sr.logic.money.Money;
import mobi.sr.logic.shop.Shop;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class SlotToolsShopMenu extends BackgroundMenuBase implements IObserver {
    public static final float EXPAND = 1.1f;
    protected DragAndDrop dragAndDrop;
    private ToolsFrameDescription frameDescription;
    private SlotToolsShopMenuListener listener;
    private AllSorter sorter;
    private HashMap<ToolsWidget, DragAndDrop.Source> sources;
    private ToolsStore store;
    protected ToolsShopItemList toolsShopItemList;
    private IntMap<PriceToolsWidget> widgets;
    private static final String TAG = InventoryMenu.class.getSimpleName();

    public static abstract class SlotToolsShopMenuListener extends MenuBase.AbstractMenuBaseListener {
        public abstract void bought();
    }

    public SlotToolsShopMenu(GameStage stage) {
        super(stage, false);
        setBackground(BackgroundMenuBase.BackgroundMenuColor.BLUE);
        this.frameDescription = ToolsFrameDescription.newInstance();
        addActor(this.frameDescription);
        this.toolsShopItemList = ToolsShopItemList.newInstance();
        this.toolsShopItemList.setPosition(0.0f, 0.0f);
        this.sorter = AllSorter.newInstance();
        this.sorter.setFillParent(true);
        this.toolsShopItemList.setSorter(this.sorter);
        addActor(this.toolsShopItemList);
        this.dragAndDrop = new DragAndDrop();
        this.dragAndDrop.setKeepWithinStage(false);
        this.dragAndDrop.setCancelTouchFocus(false);
        this.dragAndDrop.setTapSquareSize(18.0f);
        this.dragAndDrop.setDragTime(80);
        this.widgets = new IntMap<>();
        this.sources = new HashMap<>();
        addListeners();
    }

    private void addListeners() {
        this.toolsShopItemList.setListener(new ToolsShopItemList.ToolsShopItemListListener() { // from class: mobi.sr.game.ui.menu.garage.SlotToolsShopMenu.1
            @Override // mobi.sr.game.ui.itemlist.ShopItemListBase.ShopItemListBaseListener
            public void buyClicked() {
                User user = SRGame.getInstance().getUser();
                Money price = SlotToolsShopMenu.this.toolsShopItemList.getPrice();
                if (user.getMoney().checkMoney(price)) {
                    BaseTools baseTools = SlotToolsShopMenu.this.frameDescription.getBaseTools();
                    if (baseTools != null) {
                        try {
                            SlotToolsShopMenu.this.stage.showLoading(SRGame.getInstance().getBaseString("L_LOADING_WIDGET_BUY"));
                            SRGame.getInstance().getController().buyItem(baseTools.getBaseId(), 1, baseTools.getType(), new GdxPackListener() { // from class: mobi.sr.game.ui.menu.garage.SlotToolsShopMenu.1.1
                                @Override // mobi.square.net.IGdxPackListener
                                public void onReceive(Pack pack) {
                                    IItem stacked;
                                    SlotToolsShopMenu.this.stage.hideLoading();
                                    if (pack.isOk()) {
                                        try {
                                            IItem item = SRGame.getInstance().getController().handleBuyItem(pack);
                                            if (item != null && (stacked = SRGame.getInstance().getUser().getInventory().getItem(item.getBaseId(), item.getType())) != null) {
                                                SlotToolsShopMenu.this.store.push(Long.valueOf(stacked.getId()));
                                                if (SlotToolsShopMenu.this.listener != null) {
                                                    SlotToolsShopMenu.this.listener.bought();
                                                }
                                            }
                                        } catch (GameException ex) {
                                            SlotToolsShopMenu.this.stage.handleGameException(ex);
                                        }
                                    }
                                }
                            });
                            return;
                        } catch (GameException ex) {
                            SlotToolsShopMenu.this.stage.hideLoading();
                            SlotToolsShopMenu.this.stage.handleGameException(ex);
                            return;
                        }
                    }
                    return;
                }
                if (SRUtils.moneyIsNotEnoughDollar(SlotToolsShopMenu.this.toolsShopItemList.getPrice())) {
                    SlotToolsShopMenu.this.stage.showNotEnoughMoney(SlotToolsShopMenu.this.toolsShopItemList.getPrice());
                }
            }
        });
        this.frameDescription.setListener(new ToolsFrameDescription.ToolsFrameDescriptionListener() { // from class: mobi.sr.game.ui.menu.garage.SlotToolsShopMenu.2
            @Override // mobi.sr.game.ui.ToolsFrameDescription.ToolsFrameDescriptionListener
            public void changed(ToolsFrameDescription sender) {
                BaseTools baseTools = sender.getBaseTools();
                if (baseTools != null) {
                    SlotToolsShopMenu.this.toolsShopItemList.setPrice(baseTools.getPrice());
                } else {
                    SlotToolsShopMenu.this.toolsShopItemList.setPrice(Money.EMPTY);
                }
            }
        });
    }

    @Override // mobi.sr.game.ui.menu.BackgroundMenuBase, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        float width = getWidth();
        this.toolsShopItemList.setSize(width, this.toolsShopItemList.getPrefHeight());
    }

    @Override // mobi.sr.game.ui.menu.BackgroundMenuBase, mobi.sr.game.ui.menu.MenuBase
    public void show(CompleteHandler handler) {
        super.show(handler);
        float width = getWidth();
        float height = getHeight();
        this.toolsShopItemList.setSize(width, this.toolsShopItemList.getPrefHeight());
        this.toolsShopItemList.setPosition(0.0f, -this.toolsShopItemList.getHeight());
        this.toolsShopItemList.addAction(moveToAction(0.0f, 0.0f));
        this.frameDescription.setPosition((width - this.frameDescription.getWidth()) * 0.5f, (-this.frameDescription.getHeight()) - 48.0f);
        this.frameDescription.addAction(moveToAction((width - this.frameDescription.getWidth()) * 0.5f, (this.toolsShopItemList.getHeight() + (((height - this.toolsShopItemList.getHeight()) - this.frameDescription.getHeight()) * 0.5f)) - 48.0f));
    }

    @Override // mobi.sr.game.ui.menu.BackgroundMenuBase, mobi.sr.game.ui.menu.MenuBase
    public void hide(CompleteHandler handler) {
        super.hide(handler);
        float width = getWidth();
        this.toolsShopItemList.addAction(moveToAction(0.0f, -this.toolsShopItemList.getHeight()));
        this.frameDescription.addAction(moveToAction((width - this.frameDescription.getWidth()) * 0.5f, (-this.frameDescription.getHeight()) - 48.0f));
    }

    protected void addDragAndDrop() {
        DragAndDrop dad = this.dragAndDrop;
        this.sources.clear();
        dad.clear();
        for (PriceToolsWidget priceToolsWidget : this.widgets.values()) {
            ToolsWidget toolsWidget = priceToolsWidget.getToolsWidget();
            DragAndDrop.Source source = new ToolsWidgetDADSource(toolsWidget, false);
            this.sources.put(toolsWidget, source);
            dad.addSource(source);
        }
        dad.addTarget(new ToolsFrameDADTarget(this.frameDescription.getFrame()));
    }

    public void loadShopList(int shopIndex) {
        this.frameDescription.setToolsWidget(null);
        Table tableList = this.toolsShopItemList.getTableList();
        tableList.clear();
        List<BaseTools> list = Shop.getInstance().getTools(shopIndex);
        for (BaseTools baseTools : list) {
            PriceToolsWidget priceToolsWidget = PriceToolsWidget.newInstance(baseTools);
            priceToolsWidget.getToolsWidget().setUpOnly(true);
            this.widgets.put(baseTools.getBaseId(), priceToolsWidget);
            tableList.add(priceToolsWidget);
        }
        addDragAndDrop();
    }

    @Override // mobi.sr.game.utils.observer.IObserver
    public void onEvent(Object object, int event, Object... params) {
        if (isVisible() && (object instanceof User)) {
            this.toolsShopItemList.updateWidget();
        }
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public float getBorderBottom() {
        return this.toolsShopItemList.getPrefHeight() + 16.0f;
    }

    public void setListener(SlotToolsShopMenuListener listener) {
        super.setListener((MenuBase.MenuBaseListener) listener);
        this.listener = listener;
    }

    public ToolsStore getStore() {
        return this.store;
    }

    public void setStore(ToolsStore store) {
        this.store = store;
    }

    public class ToolsWidgetDADSource extends DragAndDrop.Source {
        private boolean external;
        private ToolsWidget widget;

        public ToolsWidgetDADSource(ToolsWidget widget, boolean external) {
            super(widget);
            this.widget = widget;
            this.external = external;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop.Source
        public DragAndDrop.Payload dragStart(InputEvent event, float x, float y, int pointer) {
            ToolsWidget widget;
            if (this.widget.isUpOnly() && !DragUpScrollPane.testUpOnly(this.widget, event, x, y)) {
                return null;
            }
            DragAndDrop.Payload payload = new DragAndDrop.Payload();
            if (!this.external) {
                widget = this.widget.newCopy();
                ToolsWidgetDADSource toolsWidgetDADSource = SlotToolsShopMenu.this.new ToolsWidgetDADSource(widget, true);
                SlotToolsShopMenu.this.dragAndDrop.addSource(toolsWidgetDADSource);
                SlotToolsShopMenu.this.sources.put(widget, toolsWidgetDADSource);
            } else {
                widget = this.widget;
            }
            widget.setScale(1.0f);
            payload.setDragActor(widget);
            SlotToolsShopMenu.this.dragAndDrop.setDragActorPosition(this.widget.getWidth() * 0.5f, (-this.widget.getHeight()) * 0.5f);
            return payload;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop.Source
        public void dragStop(InputEvent event, float x, float y, int pointer, DragAndDrop.Payload payload, DragAndDrop.Target target) {
            super.dragStop(event, x, y, pointer, payload, target);
            if (target != null && (target.getActor() instanceof ToolsFrame)) {
                ToolsFrame toolsFrame = (ToolsFrame) target.getActor();
                ToolsWidget toolsWidget = (ToolsWidget) payload.getDragActor();
                toolsFrame.setToolsWidget(toolsWidget);
            } else {
                ToolsWidget widget = (ToolsWidget) payload.getDragActor();
                DragAndDrop.Source source = (DragAndDrop.Source) SlotToolsShopMenu.this.sources.remove(widget);
                if (source != null) {
                    SlotToolsShopMenu.this.dragAndDrop.removeSource(source);
                }
                payload.setDragActor(null);
            }
        }
    }

    public class ToolsFrameDADTarget extends EventDropTarget {
        private ToolsFrame frame;

        public ToolsFrameDADTarget(ToolsFrame frame) {
            super(frame);
            this.frame = frame;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop.Target
        public boolean drag(DragAndDrop.Source source, DragAndDrop.Payload payload, float x, float y, int pointer) {
            this.frame.setOpened(true);
            return true;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop.Target
        public void reset(DragAndDrop.Source source, DragAndDrop.Payload payload) {
            super.reset(source, payload);
            this.frame.setOpened(false);
        }

        @Override // mobi.sr.game.ui.base.EventDropTarget, com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop.Target
        public void drop(DragAndDrop.Source source, DragAndDrop.Payload payload, float x, float y, int pointer) {
            super.drop(source, payload, x, y, pointer);
        }
    }
}
