package mobi.sr.game.ui.menu.paint;

import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import mobi.square.common.exception.GameException;
import mobi.square.common.net.Pack;
import mobi.square.net.GdxPackListener;
import mobi.sr.common.errors.Error;
import mobi.sr.game.SRGame;
import mobi.sr.game.stages.PaintStage;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.ui.menu.MenuBase;
import mobi.sr.game.ui.paint.PaintPanel;
import mobi.sr.game.ui.paint.PaintsList;
import mobi.sr.game.ui.paint.PriceWidget;
import mobi.sr.game.ui.windows.OkWindow;
import mobi.sr.game.ui.windows.OkWindowBase;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.car.CarVisual;
import mobi.sr.logic.car.base.BaseColor;
import mobi.sr.logic.car.paint.PaintCmdType;
import mobi.sr.logic.car.paint.PaintItem;
import mobi.sr.logic.money.Money;
import mobi.sr.logic.shop.Shop;

/* JADX INFO: loaded from: classes3.dex */
public class PaintMenu extends MenuBase {
    private SRTextButton buttonApply;
    private PaintMenuListener listener;
    private PaintPanel paintPanel;
    private final PaintStage stage;
    private PriceWidget totalPrice;

    public interface PaintMenuListener extends MenuBase.MenuBaseListener {
        void applyClicked();

        void decalsClicked();

        void paintClicked(long j);

        void paintPart(PaintCmdType paintCmdType, BaseColor baseColor);
    }

    public PaintMenu(PaintStage stage, int carShopIndex, int diskShopIndex, int tintShopIndex) {
        super(stage, false);
        this.stage = stage;
        TextureAtlas atlasPaint = (TextureAtlas) SRGame.getInstance().getResource().get("atlas/Paint.pack");
        this.totalPrice = PriceWidget.newInstance(atlasPaint);
        this.totalPrice.setCheckMoney(true);
        addActor(this.totalPrice);
        this.buttonApply = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, SRGame.getInstance().getString("L_PAINT_MENU_APPLY", new Object[0]), 24.0f);
        this.buttonApply.setDisabled(true);
        addActor(this.buttonApply);
        this.paintPanel = PaintPanel.newInstance(atlasPaint);
        this.paintPanel.setCarColors(Shop.getInstance().getColors(carShopIndex));
        this.paintPanel.setDiskColors(Shop.getInstance().getColors(diskShopIndex));
        this.paintPanel.setTintColors(Shop.getInstance().getColors(tintShopIndex));
        this.paintPanel.showCarColors();
        CarVisual visual = SRGame.getInstance().getUser().getGarage().getCurrentCar().getVisual();
        this.paintPanel.setVisibleRearBumper(visual.REAR_BUMPER_PAINTING);
        this.paintPanel.setVisibleCenterBumper(visual.CENTER_BUMPER_PAINTING);
        this.paintPanel.setVisibleFrontBumper(visual.FRONT_BUMPER_PAINTING);
        this.paintPanel.setVisibleRims(visual.RIM_INSTALLED.booleanValue());
        this.paintPanel.setVisibleRimsFront(visual.FRONT_RIM_INSTALLED.booleanValue());
        this.paintPanel.pack();
        addActor(this.paintPanel);
        addListeners();
    }

    /* JADX INFO: renamed from: mobi.sr.game.ui.menu.paint.PaintMenu$1, reason: invalid class name */
    class AnonymousClass1 implements PaintPanel.PaintPanelListener {
        AnonymousClass1() {
        }

        @Override // mobi.sr.game.ui.paint.PaintPanel.PaintPanelListener
        public void decalsClicked() {
            if (PaintMenu.this.listener != null) {
                PaintMenu.this.listener.decalsClicked();
            }
        }

        @Override // mobi.sr.game.ui.paint.PaintPanel.PaintPanelListener
        public void colorClicked(PaintPanel.Tab.TabType tab, BaseColor baseColor) {
            PaintMenu.this.colorClicked(tab, baseColor);
        }

        @Override // mobi.sr.game.ui.paint.PaintPanel.PaintPanelListener
        public void tabClicked(PaintPanel.Tab.TabType tab) {
            PaintMenu.this.tabClicked(tab);
        }

        @Override // mobi.sr.game.ui.paint.PaintPanel.PaintPanelListener
        public void paintClicked(long paintId) {
            if (PaintMenu.this.listener != null) {
                PaintMenu.this.listener.paintClicked(paintId);
            }
        }

        @Override // mobi.sr.game.ui.paint.PaintPanel.PaintPanelListener
        public void deleteClicked(long paintId) {
            SRGame.getInstance().getController().deletePaint(paintId);
            PaintMenu.this.paintPanel.updatePaintsList();
        }

        @Override // mobi.sr.game.ui.paint.PaintPanel.PaintPanelListener
        public void renameClicked(long paintId, String name) {
            try {
                SRGame.getInstance().getController().renamePaint(paintId, name);
                PaintMenu.this.paintPanel.updatePaintsList();
            } catch (GameException e) {
                PaintMenu.this.getStage().handleGameException(e);
            }
        }

        @Override // mobi.sr.game.ui.paint.PaintPanel.PaintPanelListener
        public void saveClicked() {
            PaintMenu.this.getStage().showLoading(null);
            long carId = SRGame.getInstance().getUser().getGarage().getCurrentCarId();
            SRGame.getInstance().getController().saveCurrentPaint(carId, new GdxPackListener() { // from class: mobi.sr.game.ui.menu.paint.PaintMenu.1.1
                @Override // mobi.square.net.IGdxPackListener
                public void onReceive(Pack pack) {
                    PaintMenu.this.getStage().hideLoading();
                    try {
                        SRGame.getInstance().getController().handleOnPaintSaved(pack);
                        PaintMenu.this.paintPanel.updatePaintsList();
                    } catch (GameException e) {
                        PaintMenu.this.getStage().handleGameException(e);
                    }
                }
            });
        }

        @Override // mobi.sr.game.ui.paint.PaintPanel.PaintPanelListener
        public void shareClicked(long paintId) {
            try {
                SRGame.getInstance().getController().sharePaint(paintId);
                PaintMenu.this.paintPanel.updatePaintsList();
            } catch (GameException e) {
                PaintMenu.this.getStage().handleGameException(e);
            }
        }

        @Override // mobi.sr.game.ui.paint.PaintPanel.PaintPanelListener
        public void unshareClicked(long paintId) {
            try {
                SRGame.getInstance().getController().unSharePaint(paintId);
                PaintMenu.this.paintPanel.updatePaintsList();
            } catch (GameException e) {
                PaintMenu.this.getStage().handleGameException(e);
            }
        }

        @Override // mobi.sr.game.ui.paint.PaintPanel.PaintPanelListener
        public void loadClicked() {
            final OkWindow okWindow = new OkWindow(SRGame.getInstance().getBaseString("L_APP_TITLE"), SRGame.getInstance().getString("L_NEW_PAINT_ADDED", new Object[0]));
            okWindow.setAutoHide(true);
            okWindow.setAutoRemove(true);
            okWindow.setListener(new OkWindowBase.OkWindowListener() { // from class: mobi.sr.game.ui.menu.paint.PaintMenu.1.2
                @Override // mobi.sr.game.ui.windows.OkWindowBase.OkWindowListener
                public void okClicked() {
                    okWindow.hide();
                }

                @Override // mobi.sr.game.ui.windows.WindowBase.WindowBaseListener
                public void closeClicked() {
                    okWindow.hide();
                }
            });
            final PaintsList.RenameWindow renameWindow = new PaintsList.RenameWindow(SRGame.getInstance().getBaseString("L_APP_TITLE"), SRGame.getInstance().getString("L_LOAD_PAINT_DESC", new Object[0]), "");
            renameWindow.setAutoHide(true);
            renameWindow.setAutoRemove(true);
            renameWindow.setListener(new PaintsList.RenameWindow.RenameWindowListener() { // from class: mobi.sr.game.ui.menu.paint.PaintMenu.1.3
                @Override // mobi.sr.game.ui.paint.PaintsList.RenameWindow.RenameWindowListener
                public void rename(String name) {
                    renameWindow.hide();
                    String strId = name.replaceAll("[^\\d.]", "");
                    if (strId != null && !strId.isEmpty()) {
                        try {
                            Long paintId = Long.valueOf(strId);
                            PaintMenu.this.getStage().showLoading(null);
                            SRGame.getInstance().getController().obtainPaint(paintId.longValue(), new GdxPackListener() { // from class: mobi.sr.game.ui.menu.paint.PaintMenu.1.3.1
                                @Override // mobi.square.net.IGdxPackListener
                                public void onReceive(Pack pack) {
                                    PaintMenu.this.getStage().hideLoading();
                                    try {
                                        PaintItem paint = SRGame.getInstance().getController().handleObtainPaint(pack);
                                        PaintMenu.this.paintPanel.updatePaintsList();
                                        if (PaintMenu.this.getStage() != null && paint != null) {
                                            String message = SRGame.getInstance().getString("L_NEW_PAINT_ADDED", new Object[0]);
                                            if (paint.getName() != null && paint.getName().isEmpty()) {
                                                message = message + "\n\n" + paint.getName();
                                            }
                                            okWindow.setMessage(message);
                                            okWindow.showInStage(PaintMenu.this.getStage());
                                        }
                                    } catch (GameException e) {
                                        PaintMenu.this.getStage().handleGameException(e);
                                    }
                                }
                            });
                        } catch (Exception e) {
                            PaintMenu.this.getStage().hideLoading();
                            PaintMenu.this.getStage().handleGameException(new GameException(Error.INVALID_PAINT_ID));
                        }
                    }
                }
            });
            if (PaintMenu.this.getStage() != null) {
                renameWindow.showInStage(PaintMenu.this.getStage());
            }
        }
    }

    private void addListeners() {
        this.paintPanel.setListener(new AnonymousClass1());
        this.buttonApply.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.paint.PaintMenu.2
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && PaintMenu.this.listener != null) {
                    PaintMenu.this.listener.applyClicked();
                }
            }
        });
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void show(CompleteHandler handler) {
        super.show(handler);
        float width = getWidth();
        float height = getHeight();
        float ph = height - 150.0f;
        this.buttonApply.setPosition(-this.buttonApply.getWidth(), ph);
        this.totalPrice.setSize(this.buttonApply.getWidth() * 0.9f, this.totalPrice.getPrefHeight());
        this.totalPrice.setPosition(-this.totalPrice.getWidth(), (this.buttonApply.getY() - this.totalPrice.getHeight()) + 32.0f);
        this.paintPanel.setSize(this.paintPanel.getPrefWidth(), height);
        this.paintPanel.setPosition(width, 0.0f);
        this.buttonApply.addAction(moveToAction(4.0f, ph));
        this.totalPrice.addAction(moveToAction(((this.buttonApply.getWidth() - this.totalPrice.getWidth()) * 0.5f) + 4.0f, (this.buttonApply.getY() - this.totalPrice.getHeight()) + 32.0f));
        this.paintPanel.addAction(moveToAction(width - this.paintPanel.getWidth(), 0.0f));
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void hide(CompleteHandler handler) {
        super.hide(handler);
        float width = getWidth();
        float ph = getHeight() - 150.0f;
        this.buttonApply.addAction(moveToAction(-this.buttonApply.getWidth(), ph));
        this.totalPrice.addAction(moveToAction(-this.totalPrice.getWidth(), (this.buttonApply.getY() - this.totalPrice.getHeight()) + 32.0f));
        this.paintPanel.addAction(moveToAction(width, 0.0f));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void colorClicked(PaintPanel.Tab.TabType tab, BaseColor baseColor) {
        this.paintPanel.setColorPrice(baseColor == null ? Money.EMPTY : baseColor.getPrice());
        if (this.listener != null) {
            this.listener.paintPart(tab.paintCmdType, baseColor);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void tabClicked(PaintPanel.Tab.TabType tab) {
        switch (tab) {
            case TINTING:
                this.paintPanel.showTintColors();
                break;
            case DISK:
            case DISK_FRONT:
            case RIM:
            case RIM_FRONT:
                this.paintPanel.showDiskColors();
                break;
            case PAINTS_SELECT:
                this.paintPanel.showPaintsList();
                break;
            default:
                this.paintPanel.showCarColors();
                break;
        }
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public float getBorderLeft() {
        return 228.0f;
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public float getBorderRight() {
        return getWidth() - this.paintPanel.getPrefWidth();
    }

    public void reset() {
        this.paintPanel.reset();
    }

    public void setListener(PaintMenuListener listener) {
        super.setListener((MenuBase.MenuBaseListener) listener);
        this.listener = listener;
    }

    public void setTotalPrice(Money totalPrice) {
        this.totalPrice.setPrice(totalPrice);
        this.buttonApply.setDisabled(this.stage.getPaintWrapper().isEmpty());
        this.paintPanel.setSavePaintButtonDisabled(!this.stage.getPaintWrapper().isEmpty());
    }
}
