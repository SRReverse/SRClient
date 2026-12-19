package mobi.sr.game.ui.frame;

import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop;
import mobi.sr.game.SRGame;
import mobi.sr.game.res.SRSounds;
import mobi.sr.game.ui.EmptyIcons;
import mobi.sr.game.ui.UpgradeWidget;
import mobi.sr.game.ui.base.EventDropTarget;
import mobi.sr.game.utils.SRUtils;
import mobi.sr.game.utils.observer.IObservable;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.game.utils.observer.Observable;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.upgrades.CarUpgrade;
import mobi.sr.logic.car.upgrades.Upgrade;
import mobi.sr.logic.car.upgrades.UpgradeSlot;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.car.upgrades.UpgradeType;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
@IObservable.RaiseEvents(events = {3, 4, 5, 0})
public class UpgradeFrame<T extends Upgrade> extends FrameBase implements IObservable {
    private UpgradeWidget<T> baseUpgrade;
    private UpgradeFrameChecker checker;
    private FrameBase.FrameContainer<UpgradeWidget<T>> container;
    private Observable observable;
    private UpgradeSlot<?> slot;
    private UpgradeWidget<T> upgrade;
    private static final String TAG = UpgradeFrame.class.getSimpleName();
    public static final UpgradeFrameChecker CURRENT_CAR_CHECKER = new UpgradeFrameChecker() { // from class: mobi.sr.game.ui.frame.UpgradeFrame.1
        @Override // mobi.sr.game.ui.frame.UpgradeFrame.UpgradeFrameChecker
        public boolean isCanInstallUpgrade(UpgradeWidget<?> widget, UpgradeSlotType slotType) {
            UserCar car;
            User user = SRGame.getInstance().getUser();
            if (user != null && (car = user.getGarage().getCurrentCar()) != null) {
                if (widget == null || widget.getUpgrade() == null) {
                    return true;
                }
                return widget.getUpgrade().checkUpgrade(car, slotType);
            }
            return false;
        }
    };
    public static final UpgradeFrameChecker SHOP_CHECKER = new UpgradeFrameChecker() { // from class: mobi.sr.game.ui.frame.UpgradeFrame.2
        @Override // mobi.sr.game.ui.frame.UpgradeFrame.UpgradeFrameChecker
        public boolean isCanInstallUpgrade(UpgradeWidget<?> widget, UpgradeSlotType slotType) {
            UserCar car;
            User user = SRGame.getInstance().getUser();
            if (user == null || (car = user.getGarage().getCurrentCar()) == null) {
                return false;
            }
            if (widget == null || widget.getUpgrade() == null) {
                return true;
            }
            Upgrade upgrade = widget.getUpgrade();
            return upgrade.checkUpgrade(car, slotType) && upgrade.getLevel() <= user.getLevel();
        }
    };
    private Sound soundInstall = SRGame.getInstance().getSound(SRSounds.INSTALL_UPGRADE);
    private Sound soundUninstall = SRGame.getInstance().getSound(SRSounds.UNINSTALL_UPGRADE);
    private UpgradeSlotType slotType = null;
    private UpgradeType type = null;
    private FrameBase.FrameContainer<UpgradeWidget<T>> baseContainer = new FrameBase.FrameContainer<>();

    public interface UpgradeFrameChecker {
        boolean isCanInstallUpgrade(UpgradeWidget<?> upgradeWidget, UpgradeSlotType upgradeSlotType);
    }

    public UpgradeFrame() {
        this.baseContainer.setFillParent(true);
        addToContainer(this.baseContainer);
        this.container = new FrameBase.FrameContainer<>();
        this.container.setListener(new FrameBase.FrameContainer.FrameContainerListener<UpgradeWidget<T>>() { // from class: mobi.sr.game.ui.frame.UpgradeFrame.3
            @Override // mobi.sr.game.ui.frame.FrameBase.FrameContainer.FrameContainerListener
            public void removed(UpgradeWidget<T> widget) {
                if (widget == UpgradeFrame.this.upgrade) {
                    if (UpgradeFrame.this.soundUninstall != null) {
                        UpgradeFrame.this.soundUninstall.play();
                    }
                    UpgradeFrame.this.upgrade = null;
                    UpgradeFrame.this.notifyEvent(UpgradeFrame.this, 0, new Object[0]);
                }
            }
        });
        this.container.setTouchable(Touchable.childrenOnly);
        this.container.setFillParent(true);
        addToContainer(this.container);
        this.observable = new Observable();
        this.checker = null;
        reset();
    }

    public static <T extends Upgrade> UpgradeFrame<T> newInstance() {
        UpgradeFrame<T> instance = new UpgradeFrame<>();
        return instance;
    }

    @Override // mobi.sr.game.utils.observer.IObservable
    public void addObserver(IObserver observer) {
        this.observable.addObserver(observer);
    }

    @Override // mobi.sr.game.utils.observer.IObservable
    public void removeObserver(IObserver observer) {
        this.observable.removeObserver(observer);
    }

    @Override // mobi.sr.game.utils.observer.IObservable
    public void notifyEvent(Object obj, int event, Object... args) {
        this.observable.notifyEvent(obj, event);
    }

    public void reset() {
        this.slot = null;
        this.slotType = null;
        this.type = null;
        this.upgrade = null;
        this.container.clear();
        this.baseUpgrade = null;
        this.baseContainer.clear();
    }

    public boolean isCanInstallUpgrade(UpgradeWidget<?> upgrade) {
        if (upgrade == null) {
            return true;
        }
        if (upgrade.getUpgrade() != null && upgrade.getUpgrade().getType() == this.type) {
            if (this.checker != null) {
                return this.checker.isCanInstallUpgrade(upgrade, this.slotType);
            }
            return true;
        }
        return false;
    }

    public Upgrade getActiveUpgrade() {
        if (this.upgrade != null && this.upgrade.getUpgrade() != null) {
            return this.upgrade.getUpgrade();
        }
        if (this.baseUpgrade != null && this.baseUpgrade.getUpgrade() != null) {
            return this.baseUpgrade.getUpgrade();
        }
        return null;
    }

    public CarUpgrade getCarUpgrade() {
        if (this.upgrade != null) {
            return this.upgrade.getCarUpgrade();
        }
        return null;
    }

    public Upgrade getUpgrade() {
        if (this.upgrade != null) {
            return this.upgrade.getUpgrade();
        }
        return null;
    }

    public void setSlotType(UpgradeSlotType slotType) {
        this.slotType = slotType;
        this.type = SRUtils.getUpgradeType(slotType);
        String icon = EmptyIcons.getName(this.type);
        if (icon != null) {
            TextureAtlas atlasUpgradeIcons = SRGame.getInstance().getAtlasUpgradeIcons();
            setVisibleSlotIcon(true);
            setSlotIcon(atlasUpgradeIcons.createSprite(icon));
        } else {
            setVisibleSlotIcon(false);
            setSlotIconEmpty();
        }
    }

    public UpgradeType getType() {
        return this.type;
    }

    public UpgradeSlotType getSlotType() {
        return this.slotType;
    }

    public void setUpgradeWidget(UpgradeWidget<?> upgrade) {
        setUpgradeWidget(upgrade, true, 0);
    }

    public void setBaseUpgradeWidget(UpgradeWidget<?> upgrade) {
        setBaseUpgradeWidget(upgrade, true, 0);
    }

    private void setUpgradeWidgets(UpgradeWidget<?> upgrade, UpgradeWidget<?> baseUpgrade, int event) {
        setBaseUpgradeWidget(baseUpgrade, false, event);
        setUpgradeWidget(upgrade, true, event);
    }

    public void setUpgradeWidgets(UpgradeWidget<?> upgrade, UpgradeWidget<?> baseUpgrade) {
        setUpgradeWidgets(upgrade, baseUpgrade, 0);
    }

    /* JADX WARN: Multi-variable type inference failed */
    protected void setUpgradeWidget(UpgradeWidget<?> upgradeWidget, boolean notify, int event) {
        if (this.upgrade != upgradeWidget) {
            if (this.upgrade != null) {
                UpgradeWidget<T> upgradeWidget2 = this.upgrade;
                this.upgrade = null;
                upgradeWidget2.remove();
            }
            if (upgradeWidget != 0) {
                this.upgrade = upgradeWidget;
                this.container.setWidget(this.upgrade);
                this.upgrade.setX(33.0f);
                this.upgrade.setY(36.0f);
            }
            if (notify) {
                notifyEvent(this, event, new Object[0]);
            }
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    protected void setBaseUpgradeWidget(UpgradeWidget<?> upgradeWidget, boolean notify, int event) {
        if (this.baseUpgrade != upgradeWidget) {
            if (this.baseUpgrade != null) {
                UpgradeWidget<T> upgradeWidget2 = this.baseUpgrade;
                this.baseUpgrade = null;
                upgradeWidget2.remove();
            }
            if (upgradeWidget != 0) {
                this.baseUpgrade = upgradeWidget;
                this.baseContainer.setWidget(this.baseUpgrade);
                this.baseUpgrade.setBase(true);
                this.baseUpgrade.setX(33.0f);
                this.baseUpgrade.setY(36.0f);
            }
            if (this.upgrade == null && notify) {
                notifyEvent(this, event, new Object[0]);
            }
        }
    }

    public UpgradeWidget<T> getUpgradeWidget() {
        return this.upgrade;
    }

    public UpgradeWidget<T> getBaseUpgradeWidget() {
        return this.baseUpgrade;
    }

    public void bind(UserCar car, UpgradeSlot<?> slot, UpgradeWidget.UpgradeWidgetCreator creator) {
        if (slot == null) {
            throw new IllegalArgumentException("slot cannot be null");
        }
        if (isBinded()) {
            unbind();
        }
        setSlot(slot);
        setSlotType(slot != null ? slot.getSlot() : null);
        UpgradeWidget<?> upgradeWidget = null;
        if (!slot.isEmpty()) {
            upgradeWidget = creator.createUpgradeWidget(slot.getUpgrade());
            upgradeWidget.setUpOnly(false);
        }
        Upgrade baseUpgrade = SRUtils.getBaseUpgrade(car, getSlotType());
        UpgradeWidget<?> baseUpgradeWidget = null;
        if (baseUpgrade != null) {
            baseUpgradeWidget = creator.createUpgradeWidget(baseUpgrade);
            baseUpgradeWidget.setBase(true);
        }
        setUpgradeWidget(upgradeWidget, false, 0);
        setBaseUpgradeWidget(baseUpgradeWidget, false, 0);
        notifyEvent(this, 3, new Object[0]);
    }

    public boolean isBinded() {
        return getSlot() != null;
    }

    protected void setSlot(UpgradeSlot<?> slot) {
        this.slot = slot;
    }

    public UpgradeSlot<?> getSlot() {
        return this.slot;
    }

    public void sync(UpgradeWidget.UpgradeWidgetList list) {
        if (!isBinded()) {
            throw new IllegalStateException("slot is not binded");
        }
        if (this.slot.isEmpty()) {
            if (getCarUpgrade() != null) {
                UpgradeWidget<T> upgradeWidget = getUpgradeWidget();
                this.upgrade = null;
                upgradeWidget.setUpOnly(true);
                if (upgradeWidget.getContainer().getParent() != null) {
                    upgradeWidget.getContainer().moveToContainer();
                } else {
                    upgradeWidget.getContainer().setToContainer();
                }
                notifyEvent(this, 5, new Object[0]);
                return;
            }
            return;
        }
        if (isEmpty() || getCarUpgrade().getId() != this.slot.getUpgrade().getId()) {
            if (!isEmpty()) {
                UpgradeWidget<T> upgradeWidget2 = getUpgradeWidget();
                this.upgrade = null;
                upgradeWidget2.setUpOnly(true);
                if (upgradeWidget2.getContainer().getParent() != null) {
                    upgradeWidget2.getContainer().moveToContainer();
                } else {
                    upgradeWidget2.getContainer().setToContainer();
                }
                notifyEvent(this, 5, new Object[0]);
            }
            UpgradeWidget<?> widget = list.findUpgradeWidgetById(this.slot.getUpgrade().getId());
            if (widget != null) {
                if (widget.getContainer() != null) {
                    widget.getContainer().setPrefWidth(0.0f);
                }
                setUpgradeWidget(widget, true, 5);
            }
        }
    }

    public void unbind() {
        if (!isBinded()) {
            throw new IllegalStateException("slot is not binded");
        }
        reset();
        notifyEvent(this, 4, new Object[0]);
    }

    public void installUpgrade(UpgradeWidget<?> upgrade) {
        if (this.soundInstall != null) {
            this.soundInstall.play();
        }
        setUpgradeWidget(upgrade);
    }

    public UpgradeWidget<?> uninstallUpgrade() {
        if (this.soundUninstall != null) {
            this.soundUninstall.play();
        }
        UpgradeWidget<T> upgradeWidget = getUpgradeWidget();
        setUpgradeWidget(null);
        return upgradeWidget;
    }

    public boolean isEmpty() {
        return getUpgradeWidget() == null;
    }

    public void setChecker(UpgradeFrameChecker checker) {
        this.checker = checker;
    }

    public static class UpgradeFrameDADTarget extends EventDropTarget {
        private final UpgradeFrame<?> frame;
        private final DragAndDrop parent;

        public UpgradeFrameDADTarget(DragAndDrop parent, UpgradeFrame<?> frame) {
            super(frame);
            if (parent == null) {
                throw new IllegalArgumentException("parent cannot be null");
            }
            this.parent = parent;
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

        @Override // mobi.sr.game.ui.base.EventDropTarget, com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop.Target
        public void drop(DragAndDrop.Source source, DragAndDrop.Payload payload, float x, float y, int pointer) {
            super.drop(source, payload, x, y, pointer);
            UpgradeWidget<?> widget = (UpgradeWidget) payload.getDragActor();
            this.frame.installUpgrade(widget);
        }
    }
}
