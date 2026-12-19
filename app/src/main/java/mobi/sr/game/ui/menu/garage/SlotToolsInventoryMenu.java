package mobi.sr.game.ui.menu.garage;

import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop;
import com.badlogic.gdx.utils.LongMap;
import java.util.HashMap;
import java.util.List;
import mobi.sr.game.SRGame;
import mobi.sr.game.stages.GameStage;
import mobi.sr.game.ui.CountToolsWidget;
import mobi.sr.game.ui.ToolsFrameDescription;
import mobi.sr.game.ui.ToolsWidget;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.base.EventDropTarget;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.ui.base.VExpandableContainer;
import mobi.sr.game.ui.frame.ToolsFrame;
import mobi.sr.game.ui.itemlist.DragUpScrollPane;
import mobi.sr.game.ui.itemlist.InventoryItemListBase;
import mobi.sr.game.ui.itemlist.ToolsInventoryItemList;
import mobi.sr.game.ui.itemlist.sorter.AllSorter;
import mobi.sr.game.ui.menu.BackgroundMenuBase;
import mobi.sr.game.ui.menu.MenuBase;
import mobi.sr.game.utils.ToolsStore;
import mobi.sr.logic.inventory.Inventory;
import mobi.sr.logic.items.IItem;
import mobi.sr.logic.items.ItemType;
import mobi.sr.logic.items.wrappers.Tools;

/* JADX INFO: loaded from: classes3.dex */
public class SlotToolsInventoryMenu extends BackgroundMenuBase {
    public static final float EXPAND = 1.1f;
    private AllSorter allSorter;
    private SRTextButton buttonSale;
    private LongMap<VExpandableContainer<CountToolsWidget>> containers;
    protected DragAndDrop dragAndDrop;
    private ToolsFrameDescription frameDescription;
    private SlotToolsInventoryMenuListener listener;
    private HashMap<ToolsWidget, DragAndDrop.Source> sources;
    private ToolsStore store;
    protected ToolsInventoryItemList toolsInventoryItemList;
    private LongMap<CountToolsWidget> widgets;
    private static final String TAG = InventoryMenu.class.getSimpleName();

    public static abstract class SlotToolsInventoryMenuListener extends MenuBase.AbstractMenuBaseListener {
        public void saleClicked() {
        }

        public void buyClicked() {
        }
    }

    public SlotToolsInventoryMenu(GameStage stage) {
        super(stage, false);
        setBackground(BackgroundMenuBase.BackgroundMenuColor.BLUE);
        this.buttonSale = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, SRGame.getInstance().getString("L_INVENTORY_MENU_SALE", new Object[0]));
        this.buttonSale.setSize(this.buttonSale.getPrefWidth(), this.buttonSale.getPrefHeight());
        this.buttonSale.setVisible(false);
        addActor(this.buttonSale);
        this.frameDescription = ToolsFrameDescription.newInstance();
        addActor(this.frameDescription);
        this.toolsInventoryItemList = ToolsInventoryItemList.newInstance();
        this.toolsInventoryItemList.setPosition(0.0f, 0.0f);
        this.allSorter = AllSorter.newInstance();
        this.allSorter.setFillParent(true);
        this.toolsInventoryItemList.setSorter(this.allSorter);
        addActor(this.toolsInventoryItemList);
        this.dragAndDrop = new DragAndDrop();
        this.dragAndDrop.setKeepWithinStage(false);
        this.dragAndDrop.setCancelTouchFocus(false);
        this.dragAndDrop.setTapSquareSize(18.0f);
        this.dragAndDrop.setDragTime(80);
        this.widgets = new LongMap<>();
        this.containers = new LongMap<>();
        this.sources = new HashMap<>();
        addListeners();
    }

    private void addListeners() {
        this.buttonSale.addListener(new ClickListener() { // from class: mobi.sr.game.ui.menu.garage.SlotToolsInventoryMenu.1
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
            public void clicked(InputEvent event, float x, float y) {
                super.clicked(event, x, y);
                if (SlotToolsInventoryMenu.this.listener != null) {
                    SlotToolsInventoryMenu.this.listener.saleClicked();
                }
            }
        });
        this.toolsInventoryItemList.setListener(new InventoryItemListBase.InventoryItemListBaseListener() { // from class: mobi.sr.game.ui.menu.garage.SlotToolsInventoryMenu.2
            @Override // mobi.sr.game.ui.itemlist.InventoryItemListBase.InventoryItemListBaseListener
            public void buyClicked() {
                if (SlotToolsInventoryMenu.this.listener != null) {
                    SlotToolsInventoryMenu.this.listener.buyClicked();
                }
            }
        });
        this.frameDescription.setListener(new ToolsFrameDescription.ToolsFrameDescriptionListener() { // from class: mobi.sr.game.ui.menu.garage.SlotToolsInventoryMenu.3
            @Override // mobi.sr.game.ui.ToolsFrameDescription.ToolsFrameDescriptionListener
            public void changed(ToolsFrameDescription sender) {
                Tools tools = sender.getTools();
                if (tools != null) {
                    SlotToolsInventoryMenu.this.store.push(Long.valueOf(tools.getId()));
                } else {
                    SlotToolsInventoryMenu.this.store.clear();
                }
            }
        });
    }

    @Override // mobi.sr.game.ui.menu.BackgroundMenuBase, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        float width = getWidth();
        this.toolsInventoryItemList.setSize(width, this.toolsInventoryItemList.getPrefHeight());
    }

    @Override // mobi.sr.game.ui.menu.BackgroundMenuBase, mobi.sr.game.ui.menu.MenuBase
    public void show(CompleteHandler handler) {
        loadInventory();
        super.show(handler);
        float width = getWidth();
        float height = getHeight();
        this.buttonSale.setPosition(width, height - 150.0f);
        this.toolsInventoryItemList.setSize(width, this.toolsInventoryItemList.getPrefHeight());
        this.toolsInventoryItemList.setPosition(0.0f, -this.toolsInventoryItemList.getHeight());
        this.buttonSale.addAction(moveToAction((width - this.buttonSale.getWidth()) - 4.0f, height - 150.0f));
        this.toolsInventoryItemList.addAction(moveToAction(0.0f, 0.0f));
        this.frameDescription.setPosition((width - this.frameDescription.getWidth()) * 0.5f, (-this.frameDescription.getHeight()) - 48.0f);
        this.frameDescription.addAction(moveToAction((width - this.frameDescription.getWidth()) * 0.5f, (this.toolsInventoryItemList.getHeight() + (((height - this.toolsInventoryItemList.getHeight()) - this.frameDescription.getHeight()) * 0.5f)) - 48.0f));
    }

    @Override // mobi.sr.game.ui.menu.BackgroundMenuBase, mobi.sr.game.ui.menu.MenuBase
    public void hide(CompleteHandler handler) {
        super.hide(handler);
        float width = getWidth();
        float height = getHeight();
        this.buttonSale.addAction(moveToAction(width, height - 150.0f));
        this.toolsInventoryItemList.addAction(moveToAction(0.0f, -this.toolsInventoryItemList.getHeight()));
        this.frameDescription.addAction(moveToAction((width - this.frameDescription.getWidth()) * 0.5f, (-this.frameDescription.getHeight()) - 48.0f));
    }

    protected void addDragAndDrop() {
        DragAndDrop dad = this.dragAndDrop;
        this.sources.clear();
        dad.clear();
        for (CountToolsWidget countToolsWidget : this.widgets.values()) {
            ToolsWidget toolsWidget = countToolsWidget.getToolsWidget();
            DragAndDrop.Source source = new ToolsWidgetDADSource(countToolsWidget.getToolsWidget(), false);
            this.sources.put(toolsWidget, source);
            dad.addSource(source);
        }
        ToolsWidget toolsWidget2 = this.frameDescription.getToolsWidget();
        if (toolsWidget2 != null) {
            DragAndDrop.Source source2 = new ToolsWidgetDADSource(toolsWidget2, true);
            this.sources.put(toolsWidget2, source2);
            dad.addSource(source2);
        }
        dad.addTarget(new ToolsInventoryItemListDADTarget(this.toolsInventoryItemList));
        dad.addTarget(new ToolsFrameDADTarget(this.frameDescription.getFrame()));
    }

    private void loadInventory() {
        Inventory inventory = SRGame.getInstance().getUser().getInventory();
        List<IItem> list = inventory.getItems(ItemType.TOOLS);
        long storedId = (this.store == null || !this.store.isStored()) ? -1L : this.store.getStoredObject().longValue();
        if (storedId != -1) {
            IItem item = inventory.getItem(storedId, ItemType.TOOLS);
            if (item != null && item.getCount() > 0) {
                ToolsWidget widget = ToolsWidget.newInstance(Tools.wrapItem(item));
                widget.setUpOnly(false);
                this.frameDescription.setToolsWidget(widget);
            } else {
                this.store.clear();
                storedId = -1;
                this.frameDescription.setToolsWidget(null);
            }
        }
        for (IItem item2 : list) {
            if (item2.getCount() > 0) {
                Tools tools = Tools.wrapItem(item2);
                CountToolsWidget countToolsWidget = CountToolsWidget.newInstance(tools);
                countToolsWidget.getToolsWidget().setUpOnly(true);
                VExpandableContainer<CountToolsWidget> container = new VExpandableContainer<>(countToolsWidget);
                container.setDuration(0.15f);
                this.widgets.put(item2.getId(), countToolsWidget);
                this.containers.put(item2.getId(), container);
            }
        }
        Table tableList = this.toolsInventoryItemList.getTableList();
        tableList.clear();
        if (storedId == -1) {
            this.frameDescription.setToolsWidget(null);
        }
        for (VExpandableContainer<CountToolsWidget> container2 : this.containers.values()) {
            CountToolsWidget countToolsWidget2 = container2.getWidget();
            if (countToolsWidget2.getTools().getId() == storedId) {
                countToolsWidget2.setUsed(1);
                if (countToolsWidget2.isAllUsed()) {
                    countToolsWidget2.setVisible(false);
                    countToolsWidget2.setVisibleToolsWidget(false);
                    container2.fold();
                }
                countToolsWidget2.updateWidget();
            }
            tableList.add(container2);
        }
        addDragAndDrop();
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public float getBorderBottom() {
        return this.toolsInventoryItemList.getPrefHeight() + 16.0f;
    }

    public void setListener(SlotToolsInventoryMenuListener listener) {
        super.setListener((MenuBase.MenuBaseListener) listener);
        this.listener = listener;
    }

    public ToolsStore getStore() {
        return this.store;
    }

    public void setStore(ToolsStore store) {
        this.store = store;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void returnToContainer(ToolsWidget widget) {
        Vector2 vector = new Vector2();
        if (widget.getStage() != null && widget.getParent() != getStage().getRoot()) {
            vector.x = 0.0f;
            vector.y = 0.0f;
            widget.localToStageCoordinates(vector);
            widget.setX(vector.x);
            widget.setY(vector.y);
        }
        long toolsId = widget.getTools().getId();
        final CountToolsWidget countToolsWidget = this.widgets.get(toolsId);
        VExpandableContainer<CountToolsWidget> vExpandableContainer = this.containers.get(toolsId);
        final boolean isAllUsed = countToolsWidget.isAllUsed();
        countToolsWidget.setUsed(countToolsWidget.getUsed() - 1);
        countToolsWidget.updateWidget();
        if (isAllUsed) {
            if (vExpandableContainer.isFolded()) {
                vExpandableContainer.expandAnimate();
            }
            countToolsWidget.setVisible(true);
            countToolsWidget.setVisibleToolsWidget(false);
        }
        float newWidth = countToolsWidget.getToolsWidget().getWidth();
        float newHeight = countToolsWidget.getToolsWidget().getHeight();
        float oldWidth = widget.getWidth();
        float oldHeight = widget.getHeight();
        widget.setWidth(newWidth);
        widget.setHeight(newHeight);
        widget.setX(widget.getX() + ((oldWidth - newWidth) * 0.5f));
        widget.setY(widget.getY() + ((oldHeight - newHeight) * 0.5f));
        vector.x = countToolsWidget.getToolsWidget().getX();
        vector.y = countToolsWidget.getToolsWidget().getY();
        countToolsWidget.localToStageCoordinates(vector);
        widget.addAction(Actions.sequence(Actions.moveTo(vector.x, vector.y, vExpandableContainer.getDuration(), Interpolation.linear), Actions.run(new Runnable() { // from class: mobi.sr.game.ui.menu.garage.SlotToolsInventoryMenu.4
            @Override // java.lang.Runnable
            public void run() {
                if (isAllUsed) {
                    countToolsWidget.setVisibleToolsWidget(true);
                }
            }
        }), Actions.removeActor()));
        getStage().addActor(widget);
        DragAndDrop.Source source = this.sources.remove(widget);
        if (source != null) {
            this.dragAndDrop.removeSource(source);
        }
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
                CountToolsWidget countToolsWidget = (CountToolsWidget) SlotToolsInventoryMenu.this.widgets.get(this.widget.getTools().getId());
                countToolsWidget.setUsed(countToolsWidget.getUsed() + 1);
                countToolsWidget.updateWidget();
                if (countToolsWidget.isAllUsed()) {
                    countToolsWidget.setVisible(false);
                    countToolsWidget.setVisibleToolsWidget(false);
                }
                widget = this.widget.newCopy();
                ToolsWidgetDADSource toolsWidgetDADSource = SlotToolsInventoryMenu.this.new ToolsWidgetDADSource(widget, true);
                SlotToolsInventoryMenu.this.dragAndDrop.addSource(toolsWidgetDADSource);
                SlotToolsInventoryMenu.this.sources.put(widget, toolsWidgetDADSource);
            } else {
                widget = this.widget;
            }
            widget.setScale(1.0f);
            payload.setDragActor(widget);
            SlotToolsInventoryMenu.this.dragAndDrop.setDragActorPosition(this.widget.getWidth() * 0.5f, (-this.widget.getHeight()) * 0.5f);
            return payload;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop.Source
        public void dragStop(InputEvent event, float x, float y, int pointer, DragAndDrop.Payload payload, DragAndDrop.Target target) {
            super.dragStop(event, x, y, pointer, payload, target);
            if (target != null && (target.getActor() instanceof ToolsFrame)) {
                ToolsFrame toolsFrame = (ToolsFrame) target.getActor();
                ToolsWidget toolsWidget = (ToolsWidget) payload.getDragActor();
                ToolsWidget oldToolsWidget = toolsFrame.getToolsWidget();
                if (oldToolsWidget != null) {
                    SlotToolsInventoryMenu.this.returnToContainer(oldToolsWidget);
                }
                toolsFrame.setToolsWidget(toolsWidget);
                return;
            }
            ToolsWidget widget = (ToolsWidget) payload.getDragActor();
            SlotToolsInventoryMenu.this.returnToContainer(widget);
            payload.setDragActor(null);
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

    public class ToolsInventoryItemListDADTarget extends EventDropTarget {
        private boolean expanded;

        public ToolsInventoryItemListDADTarget(ToolsInventoryItemList target) {
            super(target);
            this.expanded = false;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop.Target
        public boolean drag(DragAndDrop.Source source, DragAndDrop.Payload payload, float x, float y, int pointer) {
            if (!this.expanded) {
                this.expanded = true;
                ToolsWidget widget = (ToolsWidget) payload.getDragActor();
                long toolsId = widget.getTools().getId();
                VExpandableContainer container = (VExpandableContainer) SlotToolsInventoryMenu.this.containers.get(toolsId);
                CountToolsWidget countToolsWidget = (CountToolsWidget) SlotToolsInventoryMenu.this.widgets.get(toolsId);
                if (countToolsWidget.isAllUsed()) {
                    container.expandAnimate();
                }
            }
            return true;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop.Target
        public void reset(DragAndDrop.Source source, DragAndDrop.Payload payload) {
            super.reset(source, payload);
            if (this.expanded) {
                this.expanded = false;
                ToolsWidget widget = (ToolsWidget) payload.getDragActor();
                if (widget != null) {
                    long toolsId = widget.getTools().getId();
                    VExpandableContainer container = (VExpandableContainer) SlotToolsInventoryMenu.this.containers.get(toolsId);
                    CountToolsWidget countToolsWidget = (CountToolsWidget) SlotToolsInventoryMenu.this.widgets.get(toolsId);
                    if (countToolsWidget.isAllUsed()) {
                        container.foldAnimate();
                    }
                }
            }
        }

        @Override // mobi.sr.game.ui.base.EventDropTarget, com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop.Target
        public void drop(DragAndDrop.Source source, DragAndDrop.Payload payload, float x, float y, int pointer) {
            super.drop(source, payload, x, y, pointer);
        }
    }
}
