package mobi.sr.game.ui.menu.garage;

import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop;
import com.badlogic.gdx.utils.Array;
import mobi.square.common.exception.GameException;
import mobi.square.common.net.Pack;
import mobi.square.net.GdxPackListener;
import mobi.sr.game.SRGame;
import mobi.sr.game.stages.GameStage;
import mobi.sr.game.ui.HintLine;
import mobi.sr.game.ui.UpgradePrice;
import mobi.sr.game.ui.UpgradeWidget;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.frame.ShopUpgradeFrame;
import mobi.sr.game.ui.frame.UpgradeFrame;
import mobi.sr.game.ui.itemlist.ShopUpgradeList;
import mobi.sr.game.ui.menu.MenuBase;
import mobi.sr.game.utils.SRUtils;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.upgrades.CarUpgrade;
import mobi.sr.logic.car.upgrades.Upgrade;
import mobi.sr.logic.car.upgrades.UpgradeSlot;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.money.Money;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public abstract class UpgradeShopMenu extends MenuBase implements IObserver {
    protected final DragAndDrop dragAndDrop;
    private Array<ShopUpgradeFrame<?>> frames;
    private HintLine hintLine;
    protected UpgradeShopMenuBaseListener listener;
    protected final ShopUpgradeList shopUpgradeList;
    private final UpgradeWidget.UpgradeComparatorSource upgradeComparatorSource;

    public interface UpgradeShopMenuBaseListener extends MenuBase.MenuBaseListener {
        void bought();

        void installDummyUpgrade(UpgradeSlotType upgradeSlotType, CarUpgrade carUpgrade, boolean z);

        void installUpgrade(UpgradeSlotType upgradeSlotType, CarUpgrade carUpgrade, boolean z);
    }

    public UpgradeShopMenu(GameStage stage) {
        super(stage, false);
        this.upgradeComparatorSource = new UpgradeWidget.UpgradeComparatorSource() { // from class: mobi.sr.game.ui.menu.garage.UpgradeShopMenu.1
            @Override // mobi.sr.game.ui.UpgradeWidget.UpgradeComparatorSource
            public UpgradeWidget<?> getCompareSource(UpgradeWidget<?> asked) {
                UpgradeWidget<?> upgradeWidget;
                if (asked == null) {
                    return null;
                }
                UpgradeFrame<?> frame = null;
                for (UpgradeFrame<?> f : UpgradeShopMenu.this.frames) {
                    if (f.getType() == asked.getUpgradeType()) {
                        frame = f;
                        break;
                    }
                }
                if (frame != null && asked != (upgradeWidget = frame.getUpgradeWidget())) {
                    if (upgradeWidget == null) {
                        UpgradeWidget<?> baseUpgradeWidget = frame.getBaseUpgradeWidget();
                        if (asked != baseUpgradeWidget && baseUpgradeWidget != null) {
                            return baseUpgradeWidget;
                        }
                        return null;
                    }
                    return upgradeWidget;
                }
                return null;
            }
        };
        TextureAtlas atlas = SRGame.getInstance().getAtlasCommon();
        DistanceFieldFont font = SRGame.getInstance().getFontTahoma();
        this.hintLine = HintLine.newInstance(atlas, HintLine.HintOrientation.VERTICAL, HintLine.HintColor.WHITE, font, SRGame.getInstance().getString("M_UPGRADE_SHOP_MENU_HINT", new Object[0]));
        this.hintLine.setVisible(false);
        addActor(this.hintLine);
        this.shopUpgradeList = ShopUpgradeList.newInstance();
        addActor(this.shopUpgradeList);
        this.dragAndDrop = new DragAndDrop();
        this.dragAndDrop.setKeepWithinStage(false);
        this.dragAndDrop.setCancelTouchFocus(false);
        this.dragAndDrop.setTapSquareSize(18.0f);
        this.dragAndDrop.setDragTime(80);
        this.frames = new Array<>();
        addListeners();
    }

    protected void bind() {
        UserCar userCar = SRGame.getInstance().getUser().getGarage().getCurrentCar();
        if (userCar != null) {
            int size = this.frames.size;
            for (int i = 0; i < size; i++) {
                ShopUpgradeFrame<?> frame = this.frames.get(i);
                if (!frame.isInactive()) {
                    if (frame.isStored()) {
                        frame.pop();
                    }
                    frame.setUpgradeWidget(null);
                    UpgradeSlot<?> slot = userCar.getUpgradeSlot(frame.getSlotType());
                    frame.push(slot.getUpgrade());
                    UpgradeWidget<?> upgradeWidget = null;
                    if (!slot.isEmpty()) {
                        upgradeWidget = UpgradeWidget.newInstance(slot.getUpgrade());
                    } else {
                        Upgrade baseUpgrade = SRUtils.getBaseUpgrade(userCar, frame.getSlotType());
                        if (baseUpgrade != null) {
                            upgradeWidget = UpgradeWidget.newInstance(baseUpgrade);
                        }
                    }
                    frame.setBaseUpgradeWidget(upgradeWidget);
                }
            }
        }
    }

    protected void sync() {
        UserCar userCar = SRGame.getInstance().getUser().getGarage().getCurrentCar();
        if (userCar != null) {
            int size = this.frames.size;
            for (int i = 0; i < size; i++) {
                ShopUpgradeFrame<?> frame = this.frames.get(i);
                if (!frame.isInactive()) {
                    UpgradeSlot<?> slot = userCar.getUpgradeSlot(frame.getSlotType());
                    if (slot.isEmpty() && !frame.isEmpty()) {
                        frame.setUpgradeWidget(null);
                    }
                }
            }
        }
    }

    protected void addFrame(final ShopUpgradeFrame<?> frame) {
        frame.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.garage.UpgradeShopMenu.2
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object object, int event, Object... params) {
                if (!frame.isInactive()) {
                    Upgrade upgrade = frame.getUpgrade();
                    UpgradeSlotType slotType = frame.getSlotType();
                    UserCar car = SRGame.getInstance().getUser().getGarage().getCurrentCar();
                    UpgradeShopMenu.this.updatePrice();
                    if (upgrade != null) {
                        CarUpgrade dummy = new CarUpgrade(-1L, upgrade.getBaseId(), upgrade.getType());
                        if (UpgradeShopMenu.this.listener != null) {
                            UpgradeShopMenu.this.listener.installDummyUpgrade(slotType, dummy, true);
                            UpgradeShopMenu.this.sync();
                            return;
                        }
                        return;
                    }
                    if (frame.isStored()) {
                        if ((frame.getStoredObject() == null || frame.getStoredObject().getBaseUpgrade().checkUpgrade(car, frame.getSlotType())) && !SRUtils.isAlreadyInstalled(car.getUpgradeSlot(slotType), frame.getStoredObject()) && UpgradeShopMenu.this.listener != null) {
                            UpgradeShopMenu.this.listener.installDummyUpgrade(slotType, frame.getStoredObject(), true);
                            UpgradeShopMenu.this.sync();
                        }
                    }
                }
            }
        });
        this.frames.add(frame);
        addActor(frame);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void buyBegin() {
        this.stage.showLoading(SRGame.getInstance().getBaseString("L_LOADING_WIDGET_BUY"));
        int size = this.frames.size;
        for (int i = 0; i < size; i++) {
            ShopUpgradeFrame<?> frame = this.frames.get(i);
            if (frame.isActive() && frame.isStored() && this.listener != null) {
                this.listener.installDummyUpgrade(frame.getSlotType(), frame.pop(), false);
            }
        }
        buyNext(0);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void buyNext(final int index) {
        if (index >= this.frames.size) {
            buyEnd();
            return;
        }
        final ShopUpgradeFrame<?> frame = this.frames.get(index);
        if (frame.isInactive()) {
            buyNext(index + 1);
            return;
        }
        Upgrade upgrade = frame.getUpgrade();
        if (upgrade == null) {
            buyNext(index + 1);
            return;
        }
        GdxPackListener listener = new GdxPackListener() { // from class: mobi.sr.game.ui.menu.garage.UpgradeShopMenu.3
            @Override // mobi.square.net.IGdxPackListener
            public void onReceive(Pack pack) {
                CarUpgrade carUpgrade = CarUpgrade.valueOf(pack.readBytes());
                if (carUpgrade != null) {
                    try {
                        SRGame.getInstance().getController().addBoughtUpgrade(carUpgrade);
                        if (UpgradeShopMenu.this.listener != null) {
                            UpgradeShopMenu.this.listener.installUpgrade(frame.getSlotType(), carUpgrade, false);
                        }
                    } catch (GameException e) {
                        e.printStackTrace();
                    }
                    UpgradeShopMenu.this.buyNext(index + 1);
                }
            }
        };
        try {
            SRGame.getInstance().getController().buyUpgrade(upgrade.getBaseId(), upgrade.getType(), listener);
        } catch (GameException e) {
            e.printStackTrace();
            buyNext(index + 1);
        }
    }

    private void buyEnd() {
        this.stage.hideLoading();
        if (this.listener != null) {
            this.listener.bought();
        }
    }

    private void addListeners() {
        this.shopUpgradeList.setListener(new ShopUpgradeList.UpgradeListShopListener() { // from class: mobi.sr.game.ui.menu.garage.UpgradeShopMenu.4
            @Override // mobi.sr.game.ui.itemlist.ShopItemListBase.ShopItemListBaseListener
            public void buyClicked() {
                User user = SRGame.getInstance().getUser();
                if (user.getMoney().checkMoney(UpgradeShopMenu.this.shopUpgradeList.getPrice())) {
                    UpgradeShopMenu.this.buyBegin();
                } else if (SRUtils.moneyIsNotEnoughDollar(UpgradeShopMenu.this.shopUpgradeList.getPrice())) {
                    UpgradeShopMenu.this.stage.showNotEnoughMoney(UpgradeShopMenu.this.shopUpgradeList.getPrice());
                }
            }
        });
        super.setListener(new MenuBase.MenuBaseListener() { // from class: mobi.sr.game.ui.menu.garage.UpgradeShopMenu.5
            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onShow() {
                if (UpgradeShopMenu.this.listener != null) {
                    UpgradeShopMenu.this.listener.onShow();
                }
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onPreShow() {
                if (UpgradeShopMenu.this.listener != null) {
                    UpgradeShopMenu.this.listener.onPreShow();
                }
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onHide() {
                if (UpgradeShopMenu.this.listener != null) {
                    UpgradeShopMenu.this.listener.onHide();
                }
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void backClicked() {
                UserCar car = SRGame.getInstance().getUser().getGarage().getCurrentCar();
                int size = UpgradeShopMenu.this.frames.size;
                for (int i = 0; i < size; i++) {
                    ShopUpgradeFrame<?> frame = (ShopUpgradeFrame) UpgradeShopMenu.this.frames.get(i);
                    if (!frame.isInactive() && frame.isStored()) {
                        UpgradeSlot<?> slot = car.getUpgradeSlot(frame.getSlotType());
                        if (slot.getUpgrade() != frame.getStoredObject() && UpgradeShopMenu.this.listener != null) {
                            UpgradeShopMenu.this.listener.installDummyUpgrade(frame.getSlotType(), frame.pop(), true);
                        }
                    }
                }
                if (UpgradeShopMenu.this.listener != null) {
                    UpgradeShopMenu.this.listener.backClicked();
                }
            }
        });
    }

    protected void updatePrice() {
        Money money = Money.newInstance();
        int size = this.frames.size;
        for (int i = 0; i < size; i++) {
            ShopUpgradeFrame<?> frame = this.frames.get(i);
            if (frame.getUpgrade() != null) {
                money.deposit(frame.getUpgrade().getPrice());
            }
        }
        this.shopUpgradeList.setPrice(money);
    }

    protected void addDragAndDropAndComparatorSource() {
        this.dragAndDrop.clear();
        for (UpgradePrice slotPrice : this.shopUpgradeList.getUpgradeWidgets()) {
            slotPrice.getUpgradeWidget().setComparatorSource(this.upgradeComparatorSource);
            this.dragAndDrop.addSource(new UpgradeWidget.UpgradeWidgetDADSource(this.dragAndDrop, slotPrice.getUpgradeWidget(), true));
        }
        int size = this.frames.size;
        for (int i = 0; i < size; i++) {
            this.dragAndDrop.addTarget(new UpgradeFrame.UpgradeFrameDADTarget(this.dragAndDrop, this.frames.get(i)));
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        float width = getWidth();
        this.shopUpgradeList.setSize(width, 420.0f);
        this.hintLine.setSize(900.0f, this.hintLine.getPrefHeight());
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void show(CompleteHandler handler) {
        super.show(handler);
        float width = getWidth();
        this.shopUpgradeList.setPosition(0.0f, -this.shopUpgradeList.getHeight());
        this.hintLine.setPosition((width - this.hintLine.getWidth()) * 0.5f, -this.hintLine.getHeight());
        this.shopUpgradeList.addAction(moveToAction(0.0f, 0.0f));
        this.hintLine.addAction(moveToAction((width - this.hintLine.getWidth()) * 0.5f, this.shopUpgradeList.getHeight() + 16.0f));
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void hide(CompleteHandler handler) {
        super.hide(handler);
        float width = getWidth();
        this.shopUpgradeList.addAction(moveToAction(0.0f, -this.shopUpgradeList.getHeight()));
        this.hintLine.addAction(moveToAction((width - this.hintLine.getWidth()) * 0.5f, -this.hintLine.getHeight()));
    }

    @Override // mobi.sr.game.utils.observer.IObserver
    public void onEvent(Object object, int event, Object... params) {
        if (isVisible() && (object instanceof User)) {
            this.shopUpgradeList.updateWidget();
        }
    }

    public Array<ShopUpgradeFrame<?>> getFrames() {
        return this.frames;
    }

    public void setListener(UpgradeShopMenuBaseListener listener) {
        this.listener = listener;
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public float getBorderBottom() {
        return this.shopUpgradeList.getPrefHeight();
    }
}
