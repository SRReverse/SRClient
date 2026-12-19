package mobi.sr.game.ui.menu.garage;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop;
import mobi.sr.game.SRGame;
import mobi.sr.game.stages.GameStage;
import mobi.sr.game.ui.UpgradeWidget;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.base.EventDropTarget;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.ui.frame.UpgradeFrame;
import mobi.sr.game.ui.itemlist.InventoryItemListBase;
import mobi.sr.game.ui.itemlist.UpgradeListInventory;
import mobi.sr.game.ui.itemlist.WidgetContainer;
import mobi.sr.game.ui.menu.BackgroundMenuBase;
import mobi.sr.game.ui.menu.MenuBase;
import mobi.sr.game.ui.windows.YesNoWindow;
import mobi.sr.game.ui.windows.YesNoWindowBase;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.car.upgrades.CarUpgrade;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public abstract class InventoryMenu extends BackgroundMenuBase implements IObserver {
    private SRTextButton buttonSale;
    private ConfirmUnpackWindow confirmUnpackWindow;
    protected DragAndDrop dragAndDrop;
    protected UpgradeListInventory inventory;
    private InventoryMenuListener listener;
    private static final String TAG = InventoryMenu.class.getSimpleName();

    public static abstract class InventoryMenuListener extends MenuBase.AbstractMenuBaseListener {
        public abstract void buyClicked();

        public abstract void saleClicked();
    }

    public InventoryMenu(GameStage stage) {
        super(stage, false);
        setBackground(BackgroundMenuBase.BackgroundMenuColor.BLUE);
        this.buttonSale = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, SRGame.getInstance().getString("L_INVENTORY_MENU_SALE", new Object[0]));
        this.buttonSale.setSize(this.buttonSale.getPrefWidth(), this.buttonSale.getPrefHeight());
        addActor(this.buttonSale);
        this.inventory = UpgradeListInventory.newInstance();
        this.inventory.setPosition(0.0f, 0.0f);
        addActor(this.inventory);
        this.dragAndDrop = new DragAndDrop();
        this.dragAndDrop.setKeepWithinStage(false);
        this.dragAndDrop.setCancelTouchFocus(false);
        this.dragAndDrop.setTapSquareSize(18.0f);
        this.dragAndDrop.setDragTime(80);
        this.confirmUnpackWindow = new ConfirmUnpackWindow();
        this.stage.addActor(this.confirmUnpackWindow);
        addListeners();
    }

    private void addListeners() {
        this.buttonSale.addListener(new ClickListener() { // from class: mobi.sr.game.ui.menu.garage.InventoryMenu.1
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
            public void clicked(InputEvent event, float x, float y) {
                super.clicked(event, x, y);
                if (InventoryMenu.this.listener != null) {
                    InventoryMenu.this.listener.saleClicked();
                }
            }
        });
        this.inventory.setListener(new InventoryItemListBase.InventoryItemListBaseListener() { // from class: mobi.sr.game.ui.menu.garage.InventoryMenu.2
            @Override // mobi.sr.game.ui.itemlist.InventoryItemListBase.InventoryItemListBaseListener
            public void buyClicked() {
                if (InventoryMenu.this.listener != null) {
                    InventoryMenu.this.listener.buyClicked();
                }
            }
        });
    }

    @Override // mobi.sr.game.ui.menu.BackgroundMenuBase, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        float width = getWidth();
        this.inventory.setSize(width, this.inventory.getPrefHeight());
    }

    @Override // mobi.sr.game.ui.menu.BackgroundMenuBase, mobi.sr.game.ui.menu.MenuBase
    public void show(CompleteHandler handler) {
        super.show(handler);
        float width = getWidth();
        float posY = getHeight() - 150.0f;
        this.buttonSale.setPosition(width, posY);
        this.inventory.setPosition(0.0f, -this.inventory.getHeight());
        this.buttonSale.addAction(moveToAction((width - this.buttonSale.getWidth()) - 4.0f, posY));
        this.inventory.addAction(moveToAction(0.0f, 0.0f));
    }

    @Override // mobi.sr.game.ui.menu.BackgroundMenuBase, mobi.sr.game.ui.menu.MenuBase
    public void hide(CompleteHandler handler) {
        super.hide(handler);
        float width = getWidth();
        float posY = getHeight() - 150.0f;
        this.buttonSale.addAction(moveToAction(width, posY));
        this.inventory.addAction(moveToAction(0.0f, -this.inventory.getHeight()));
    }

    protected void addDragAndDrop() {
        this.dragAndDrop.clear();
        for (WidgetContainer<UpgradeWidget<?>> container : this.inventory.getUpgradeWidgets()) {
            this.dragAndDrop.addSource(new UpgradeWidget.UpgradeWidgetDADSource(this.dragAndDrop, (UpgradeWidget) container.getWidget(), false));
        }
        this.dragAndDrop.addTarget(new InventoryItemListBase.InventoryItemListBaseDADTarget(this.inventory));
    }

    @Override // mobi.sr.game.utils.observer.IObserver
    public void onEvent(Object object, int event, Object... params) {
        if (isVisible()) {
            Gdx.app.debug(TAG, "onEvent");
            if (object instanceof User) {
                updateWidget();
            }
        }
    }

    @Override // mobi.sr.game.ui.base.Container, mobi.sr.game.ui.base.IUpdatableWidget
    public void updateWidget() {
        this.inventory.updateWidget();
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public float getBorderBottom() {
        return this.inventory.getPrefHeight() + 16.0f;
    }

    protected void setListener(InventoryMenuListener listener) {
        super.setListener((MenuBase.MenuBaseListener) listener);
        this.listener = listener;
    }

    public class UpgradeFrameDADTarget extends EventDropTarget {
        private final UpgradeFrame<?> frame;
        private final UpgradeListInventory list;
        private final DragAndDrop parent;

        public UpgradeFrameDADTarget(DragAndDrop parent, UpgradeListInventory list, UpgradeFrame<?> frame) {
            super(frame);
            if (parent == null) {
                throw new IllegalArgumentException("parent cannot be null");
            }
            this.parent = parent;
            this.list = list;
            this.frame = frame;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop.Target
        public boolean drag(DragAndDrop.Source source, DragAndDrop.Payload payload, float x, float y, int pointer) {
            UpgradeWidget<?> widget = (UpgradeWidget) payload.getDragActor();
            if (!this.frame.isCanInstallUpgrade(widget)) {
                return false;
            }
            this.frame.setOpened(true);
            return true;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop.Target
        public void reset(DragAndDrop.Source source, DragAndDrop.Payload payload) {
            super.reset(source, payload);
            this.frame.setOpened(false);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void installWidget(UpgradeWidget<?> widget, UpgradeWidget<?> widgetOld) {
            if (widget.getParent() != null) {
                widget.remove();
            }
            if (widgetOld != null) {
                Vector2 coord = new Vector2();
                coord.x = widgetOld.getX();
                coord.y = widgetOld.getY();
                widgetOld.localToStageCoordinates(coord);
                widgetOld.setPosition(coord.x, coord.y - widgetOld.getHeight());
                this.frame.installUpgrade(widget);
                if (this.list.inList(widgetOld)) {
                    widgetOld.getContainer().moveToContainer();
                    return;
                } else {
                    widgetOld.getContainer().setToContainer();
                    return;
                }
            }
            this.frame.installUpgrade(widget);
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void cancelInstallWidget(UpgradeWidget<?> widget) {
            widget.getContainer().moveToContainer();
        }

        @Override // mobi.sr.game.ui.base.EventDropTarget, com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop.Target
        public void drop(DragAndDrop.Source source, DragAndDrop.Payload payload, float x, float y, int pointer) {
            super.drop(source, payload, x, y, pointer);
            final UpgradeWidget<?> widget = (UpgradeWidget) payload.getDragActor();
            final UpgradeWidget<?> widgetOld = this.frame.getUpgradeWidget();
            CarUpgrade carUpgrade = widget.getCarUpgrade();
            if (carUpgrade != null && carUpgrade.isPacked()) {
                InventoryMenu.this.stage.addActor(widget);
                InventoryMenu.this.confirmUnpackWindow.show();
                InventoryMenu.this.confirmUnpackWindow.setListener(new YesNoWindowBase.YesNoWindowListener() { // from class: mobi.sr.game.ui.menu.garage.InventoryMenu.UpgradeFrameDADTarget.1
                    @Override // mobi.sr.game.ui.windows.WindowBase.WindowBaseListener
                    public void closeClicked() {
                        UpgradeFrameDADTarget.this.cancelInstallWidget(widget);
                    }

                    @Override // mobi.sr.game.ui.windows.YesNoWindowBase.YesNoWindowListener
                    public void yesClicked() {
                        InventoryMenu.this.confirmUnpackWindow.hide();
                        UpgradeFrameDADTarget.this.installWidget(widget, widgetOld);
                    }

                    @Override // mobi.sr.game.ui.windows.YesNoWindowBase.YesNoWindowListener
                    public void noClicked() {
                        InventoryMenu.this.confirmUnpackWindow.hide();
                        UpgradeFrameDADTarget.this.cancelInstallWidget(widget);
                    }
                });
                return;
            }
            installWidget(widget, widgetOld);
        }
    }

    public static class ConfirmUnpackWindow extends YesNoWindow {
        public ConfirmUnpackWindow() {
            super(SRGame.getInstance().getString("L_INVENTORY_MENU_CONFIRM_UNPACK_TITLE", new Object[0]), SRGame.getInstance().getString("L_INVENTORY_MENU_CONFIRM_UNPACK_MSG", new Object[0]));
        }
    }
}
