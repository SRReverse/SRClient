package mobi.sr.game.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.utils.Scaling;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.base.Popup;
import mobi.sr.game.ui.frame.UpgradeFrame;
import mobi.sr.game.ui.itemlist.DragUpScrollPane;
import mobi.sr.game.ui.itemlist.WidgetContainer;
import mobi.sr.game.ui.utils.OneTouchListener;
import mobi.sr.logic.car.upgrades.CarUpgrade;
import mobi.sr.logic.car.upgrades.Upgrade;
import mobi.sr.logic.car.upgrades.UpgradeGrade;
import mobi.sr.logic.car.upgrades.UpgradeType;
import org.apache.commons.lang3.StringUtils;

/* JADX INFO: loaded from: classes3.dex */
public class UpgradeWidget<T extends Upgrade> extends Container implements Containerable<WidgetContainer<?>>, IDragable {
    private static final float EXPAND = 1.1f;
    private Image background;
    private boolean base;
    private CarUpgrade carUpgrade;
    private UpgradeComparatorSource comparatorSource;
    private WidgetContainer<UpgradeWidget<T>> container;
    private boolean dirty;
    private Image emptyIcon;
    private UpgradeIcon icon;
    private boolean isCompatible;
    private boolean isHorizontalOnly;
    private boolean isSellPrice;
    private boolean isShowPopup;
    private boolean isUpOnly;
    private Image packed;
    private Popup popup;
    private PopupUpgradeInfo popupUpgradeInfo;
    private AdaptiveLabel reason;
    private T upgrade;
    private UpgradeType upgradeType;

    public interface UpgradeComparatorSource {
        UpgradeWidget<?> getCompareSource(UpgradeWidget<?> upgradeWidget);
    }

    public interface UpgradeWidgetCreator {
        UpgradeWidget<?> createUpgradeWidget(CarUpgrade carUpgrade);

        UpgradeWidget<?> createUpgradeWidget(Upgrade upgrade);
    }

    public interface UpgradeWidgetList {
        UpgradeWidget<?> findUpgradeWidgetById(long j);
    }

    public enum SlotColor {
        BLUE("slot_bg_blue"),
        GREEN("slot_bg_green"),
        ORANGE("slot_bg_orange"),
        PURPLE("slot_bg_purple"),
        RED("slot_bg_red"),
        WHITE("slot_bg_white"),
        YELLOW("slot_bg_yellow");

        public final String name;

        SlotColor(String name) {
            this.name = name;
        }
    }

    protected UpgradeWidget() {
        TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
        this.background = new Image();
        this.background.setRegion(atlasCommon.findRegion(SlotColor.WHITE.name));
        this.background.setFillParent(true);
        addActor(this.background);
        this.emptyIcon = new Image();
        this.emptyIcon.setScaling(Scaling.fit);
        addActor(this.emptyIcon);
        this.icon = UpgradeIcon.newInstance();
        addActor(this.icon);
        this.packed = new Image();
        this.packed.setRegion(atlasCommon.findRegion("upgrade_packed"));
        this.packed.setScaling(Scaling.fill);
        addActor(this.packed);
        this.popupUpgradeInfo = PopupUpgradeInfo.newInstance(this);
        this.dirty = false;
        this.upgrade = null;
        this.carUpgrade = null;
        setBase(false);
        this.isUpOnly = false;
        this.isHorizontalOnly = false;
        this.isShowPopup = false;
        this.isSellPrice = true;
        this.isCompatible = true;
        this.popup = Popup.from(this.popupUpgradeInfo).anchor(this);
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        AdaptiveLabel.AdaptiveLabelStyle styleLevel = new AdaptiveLabel.AdaptiveLabelStyle();
        styleLevel.font = fontTahoma;
        styleLevel.fontColor = Color.WHITE;
        styleLevel.fontSize = 34.0f;
        NinePatchDrawable levelBg = new NinePatchDrawable(atlasCommon.createPatch("popup_info_bg"));
        styleLevel.background = levelBg;
        this.reason = AdaptiveLabel.newInstance(styleLevel);
        this.reason.setAlignment(1);
        addActor(this.reason);
        hideReason();
        pack();
        addListeners();
    }

    protected UpgradeWidget(T upgrade) {
        this();
        setUpgrade(upgrade);
    }

    protected UpgradeWidget(CarUpgrade upgrade) {
        this();
        setCarUpgrade(upgrade);
    }

    private void addListeners() {
        addListener(new OneTouchListener() { // from class: mobi.sr.game.ui.UpgradeWidget.1
            @Override // mobi.sr.game.ui.utils.OneTouchListener
            public boolean touchDown(InputEvent event, float x, float y, int button) {
                if (UpgradeWidget.this.upgrade != null) {
                    UpgradeWidget.this.showPopup(x, y);
                    return true;
                }
                return true;
            }

            @Override // mobi.sr.game.ui.utils.OneTouchListener
            public void touchDragged(InputEvent event, float x, float y) {
                float dx = Math.abs(getTouchX() - x);
                float dy = Math.abs(getTouchY() - y);
                float ds = Math.max(dx, dy);
                if (UpgradeWidget.this.isShowPopup() && ds >= 40.0f) {
                    UpgradeWidget.this.hidePopup();
                }
            }

            @Override // mobi.sr.game.ui.utils.OneTouchListener
            public void touchUp(InputEvent event, float x, float y, int button) {
                if (UpgradeWidget.this.isShowPopup()) {
                    UpgradeWidget.this.hidePopup();
                }
            }
        });
    }

    public static <T extends Upgrade> UpgradeWidget<T> newInstance() {
        UpgradeWidget<T> instance = new UpgradeWidget<>();
        return instance;
    }

    public static <T extends Upgrade> UpgradeWidget<T> newInstance(T upgrade) {
        UpgradeWidget<T> instance = new UpgradeWidget<>(upgrade);
        return instance;
    }

    public static <T extends Upgrade> UpgradeWidget<T> newInstance(CarUpgrade upgrade) {
        UpgradeWidget<T> instance = new UpgradeWidget<>(upgrade);
        return instance;
    }

    public static SlotColor toSlotColor(UpgradeGrade grade) {
        switch (grade) {
            case BLUE:
                return SlotColor.BLUE;
            case GREEN:
                return SlotColor.GREEN;
            case ORANGE:
                return SlotColor.ORANGE;
            case RED:
                return SlotColor.RED;
            case VIOLET:
                return SlotColor.PURPLE;
            case WHITE:
                return SlotColor.WHITE;
            case YELLOW:
                return SlotColor.YELLOW;
            default:
                return null;
        }
    }

    @Override // mobi.sr.game.ui.base.Container, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        super.act(delta);
        if (this.dirty) {
            this.dirty = false;
            updateWidget();
        }
    }

    public UpgradeWidget<T> newCopy() {
        UpgradeWidget<T> widget;
        if (isCarUpgrade()) {
            widget = new UpgradeWidget<>(this.carUpgrade);
        } else {
            widget = new UpgradeWidget<>(this.upgrade);
        }
        widget.setX(getX());
        widget.setY(getY());
        widget.setWidth(getWidth());
        widget.setHeight(getHeight());
        widget.setSellPrice(isSellPrice());
        return widget;
    }

    public boolean isShowPopup() {
        return this.isShowPopup;
    }

    public void showPopup(float localX, float localY) {
        if (!this.isShowPopup && getStage() != null) {
            this.isShowPopup = true;
            this.popupUpgradeInfo.updateWidget();
            this.popupUpgradeInfo.pack();
            this.popup.show();
        }
    }

    public void hidePopup() {
        if (this.isShowPopup) {
            this.isShowPopup = false;
            this.popup.hide();
        }
    }

    @Override // mobi.sr.game.ui.base.Container, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    protected void setStage(Stage stage) {
        super.setStage(stage);
        if (stage == null && isShowPopup()) {
            this.popup.hide().dispose();
        }
    }

    public void setUpgradeType(UpgradeType upgradeType) {
        this.upgradeType = upgradeType;
        this.dirty = true;
    }

    public UpgradeType getUpgradeType() {
        return this.upgradeType;
    }

    /* JADX WARN: Multi-variable type inference failed */
    public void setUpgrade(Upgrade upgrade) {
        if (upgrade != 0) {
            this.upgrade = upgrade;
            this.upgradeType = upgrade.getType();
        } else {
            this.upgrade = null;
        }
        this.carUpgrade = null;
        this.dirty = true;
    }

    public Upgrade getUpgrade() {
        return this.upgrade;
    }

    public boolean isCarUpgrade() {
        return this.carUpgrade != null;
    }

    public void setCarUpgrade(CarUpgrade carUpgrade) {
        if (carUpgrade != null) {
            this.upgrade = (T) carUpgrade.getBaseUpgrade();
            this.upgradeType = carUpgrade.getType();
        } else {
            this.upgrade = null;
        }
        this.carUpgrade = carUpgrade;
        this.dirty = true;
    }

    @Override // mobi.sr.game.ui.base.Container, mobi.sr.game.ui.base.IUpdatableWidget
    public void updateWidget() {
        if (this.isCompatible) {
            setAlpha(1.0f);
        } else {
            setAlpha(0.9f);
        }
        if (this.upgrade == null) {
            TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
            TextureAtlas atlasUpgradeIcons = SRGame.getInstance().getAtlasUpgradeIcons();
            this.background.setRegion(atlasCommon.findRegion(SlotColor.WHITE.name));
            this.icon.setIcon(null);
            String icon = EmptyIcons.getName(this.upgradeType);
            if (this.upgradeType != null && icon != null) {
                this.emptyIcon.setVisible(true);
                this.emptyIcon.setSprite(atlasUpgradeIcons.createSprite(icon));
            } else {
                this.emptyIcon.setVisible(false);
            }
            this.packed.setVisible(false);
        } else {
            TextureAtlas atlasCommon2 = SRGame.getInstance().getAtlasCommon();
            SlotColor color = this.upgrade.getGrade() != null ? toSlotColor(this.upgrade.getGrade()) : SlotColor.WHITE;
            this.background.setRegion(atlasCommon2.findRegion(color.name));
            this.emptyIcon.setVisible(false);
            this.icon.setIcon(this.upgrade.getIcon());
            CarUpgrade carUpgrade = this.carUpgrade;
            if (carUpgrade != null && carUpgrade.isPacked()) {
                this.packed.setVisible(true);
            } else {
                this.packed.setVisible(false);
            }
        }
        this.popupUpgradeInfo.updateWidget();
    }

    public void setReason(String text) {
        this.reason.setFormatText(text, new Object[0]);
        this.reason.setVisible(true);
        float width = getWidth() - 20.0f;
        float height = getHeight() - 40.0f;
        this.reason.setBounds(10.0f, 20.0f, width, height);
    }

    public void hideReason() {
        this.reason.setVisible(false);
    }

    public CarUpgrade getCarUpgrade() {
        return this.carUpgrade;
    }

    public UpgradeIcon getUpgradeIcon() {
        return this.icon;
    }

    @Override // mobi.sr.game.ui.Containerable
    public WidgetContainer<UpgradeWidget<T>> getContainer() {
        return this.container;
    }

    /* JADX WARN: Multi-variable type inference failed */
    @Override // mobi.sr.game.ui.Containerable
    public void setContainer(WidgetContainer<?> widgetContainer) {
        this.container = widgetContainer;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        float width = getWidth();
        float height = getHeight();
        this.emptyIcon.setBounds(width * 0.056f, height * 0.135f, 0.884f * width, height * 0.722f);
        this.icon.setBounds(width * 0.056f, height * 0.135f, 0.884f * width, height * 0.722f);
        this.packed.setSize(width * 0.3f, width * 0.3f);
        this.packed.setPosition((width * 0.015f) + width, (width * 0.015f) + height, 18);
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return this.background.getPrefWidth();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return this.background.getPrefHeight();
    }

    public boolean isBase() {
        return this.base;
    }

    public void setBase(boolean base) {
        this.base = base;
        this.icon.setBase(base);
        this.dirty = true;
    }

    @Override // mobi.sr.game.ui.IDragable
    public boolean isUpOnly() {
        return this.isUpOnly;
    }

    @Override // mobi.sr.game.ui.IDragable
    public void setUpOnly(boolean isUpOnly) {
        this.isHorizontalOnly = false;
        this.isUpOnly = isUpOnly;
    }

    @Override // mobi.sr.game.ui.IDragable
    public boolean isHorizontalOnly() {
        return this.isHorizontalOnly;
    }

    @Override // mobi.sr.game.ui.IDragable
    public void setHorizontalOnly(boolean isHorizontalOnly) {
        this.isUpOnly = false;
        this.isHorizontalOnly = isHorizontalOnly;
    }

    public boolean isSellPrice() {
        return this.isSellPrice;
    }

    public void setSellPrice(boolean isSellPrice) {
        this.isSellPrice = isSellPrice;
        this.dirty = true;
    }

    public boolean isCompatible() {
        return this.isCompatible;
    }

    public void setCompatible(boolean isCompatible) {
        this.isCompatible = isCompatible;
        this.dirty = true;
    }

    public UpgradeComparatorSource getComparatorSource() {
        return this.comparatorSource;
    }

    public void setComparatorSource(UpgradeComparatorSource comparatorSource) {
        this.comparatorSource = comparatorSource;
    }

    public String getDebugInfo() {
        StringBuilder builder = new StringBuilder();
        if (this.carUpgrade != null) {
            builder.append("CarUpgrade").append(StringUtils.LF);
            builder.append("packed: ").append(this.carUpgrade.isPacked()).append(StringUtils.LF);
            builder.append("id: ").append(this.carUpgrade.getId()).append(StringUtils.LF);
            builder.append("baseId: ").append(this.carUpgrade.getBaseId()).append(StringUtils.LF);
            builder.append("type: ").append(this.carUpgrade.getType()).append(StringUtils.LF);
        } else if (this.upgrade != null) {
            builder.append("Upgrade").append(StringUtils.LF);
            builder.append("baseId: ").append(this.upgrade.getBaseId()).append(StringUtils.LF);
            builder.append("type: ").append(this.upgrade.getType()).append(StringUtils.LF);
        } else {
            builder.append("null");
        }
        return builder.toString();
    }

    public static class UpgradeWidgetDADSource extends DragAndDrop.Source {
        private final boolean copyable;
        private float offsetX;
        private float offsetY;
        private float oldHeight;
        private float oldWidth;
        private final DragAndDrop parent;
        private final UpgradeWidget<?> widget;

        public UpgradeWidgetDADSource(DragAndDrop parent, UpgradeWidget<?> widget, boolean copyable) {
            super(widget);
            if (parent == null) {
                throw new IllegalArgumentException("parent cannot be null");
            }
            this.parent = parent;
            this.widget = widget;
            this.copyable = copyable;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop.Source
        public DragAndDrop.Payload dragStart(InputEvent event, float x, float y, int pointer) {
            UpgradeWidget<?> dragWidget;
            DragAndDrop.Payload payload = null;
            if (this.widget.isCompatible() && (!isUpOnly() || DragUpScrollPane.testUpOnly(this.widget, event, x, y))) {
                payload = new DragAndDrop.Payload();
                if (this.copyable) {
                    UpgradeWidget<?> copy = this.widget.newCopy();
                    this.parent.addSource(new UpgradeWidgetDADSource(this.parent, copy, false));
                    dragWidget = copy;
                } else {
                    dragWidget = this.widget;
                }
                dragWidget.setScale(1.0f);
                payload.setDragActor(dragWidget);
                this.oldWidth = dragWidget.getPrefWidth();
                this.oldHeight = dragWidget.getPrefHeight();
                float newWidth = this.oldWidth * 1.1f;
                float newHeight = this.oldHeight * 1.1f;
                this.offsetX = (this.oldWidth - newWidth) * 0.5f;
                this.offsetY = (this.oldHeight - newHeight) * 0.5f;
                dragWidget.setSize(newWidth, newHeight);
                dragWidget.moveBy(this.offsetX, this.offsetY);
                dragWidget.showPopup(x, y);
                this.parent.setDragActorPosition(getActor().getWidth() * 0.5f, (-getActor().getHeight()) * 0.5f);
            }
            return payload;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.utils.DragAndDrop.Source
        public void dragStop(InputEvent event, float x, float y, int pointer, DragAndDrop.Payload payload, DragAndDrop.Target target) {
            super.dragStop(event, x, y, pointer, payload, target);
            UpgradeWidget<?> dragWidget = (UpgradeWidget) payload.getDragActor();
            dragWidget.setSize(this.oldWidth, this.oldHeight);
            dragWidget.moveBy(-this.offsetX, -this.offsetY);
            if (target != null && (target.getActor() instanceof UpgradeFrame)) {
                dragWidget.setUpOnly(false);
                return;
            }
            if (!this.copyable) {
                dragWidget.setUpOnly(true);
                if (dragWidget.getContainer() != null) {
                    if (dragWidget.getContainer().getParent() != null) {
                        dragWidget.getContainer().moveToContainer();
                    } else {
                        dragWidget.getContainer().setToContainer();
                    }
                }
                payload.setDragActor(null);
            }
        }

        public boolean isUpOnly() {
            return this.widget.isUpOnly();
        }
    }
}
