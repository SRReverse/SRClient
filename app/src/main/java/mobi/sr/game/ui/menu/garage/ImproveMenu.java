package mobi.sr.game.ui.menu.garage;

import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.google.protobuf.InvalidProtocolBufferException;
import mobi.square.common.exception.GameException;
import mobi.square.common.net.Pack;
import mobi.square.net.GdxPackListener;
import mobi.sr.game.SRGame;
import mobi.sr.game.stages.GameStage;
import mobi.sr.game.ui.AnimationVisibleManager;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.ui.garage.improve.BlueprintFrameWidget;
import mobi.sr.game.ui.garage.improve.ImproveInfoWidget;
import mobi.sr.game.ui.garage.improve.ToolsFrameWidget;
import mobi.sr.game.ui.menu.BackgroundMenuBase;
import mobi.sr.game.ui.menu.MenuBase;
import mobi.sr.game.ui.windows.garage.improve.ImproveFailedWindow;
import mobi.sr.game.ui.windows.garage.improve.ImproveSuccessWindow;
import mobi.sr.game.utils.ToolsStore;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.car.upgrades.CarUpgrade;
import mobi.sr.logic.craft.CraftResult;
import mobi.sr.logic.items.IItem;
import mobi.sr.logic.items.ItemType;
import mobi.sr.logic.items.wrappers.Blueprint;
import mobi.sr.logic.items.wrappers.Tools;

/* JADX INFO: loaded from: classes3.dex */
public class ImproveMenu extends BackgroundMenuBase {
    private AnimationVisibleManager aBlueprintFrameWidget;
    private AnimationVisibleManager aButtonBlueprints;
    private AnimationVisibleManager aButtonImprove;
    private AnimationVisibleManager aButtonTools;
    private AnimationVisibleManager aToolsFrameWidget;
    private Blueprint blueprint;
    private BlueprintFrameWidget blueprintFrameWidget;
    private SRTextButton buttonBlueprints;
    private SRTextButton buttonImprove;
    private SRTextButton buttonTools;
    private CarUpgrade carUpgrade;
    private ImproveFailedWindow improveFailedWindow;
    private ImproveInfoWidget improveInfoWidget;
    private ImproveSuccessWindow improveSuccessWindow;
    private ImproveMenuListener listener;
    private Tools tools;
    private ToolsFrameWidget toolsFrameWidget;
    private ToolsStore toolsStore;

    public static abstract class ImproveMenuListener extends MenuBase.AbstractMenuBaseListener {
        public abstract void blueprintsClicked(Blueprint blueprint);

        public abstract void improved(CarUpgrade carUpgrade);

        public abstract void toolsClicked();
    }

    public ImproveMenu(GameStage stage) {
        super(stage, false);
        setBackground(BackgroundMenuBase.BackgroundMenuColor.BLUE);
        this.blueprintFrameWidget = BlueprintFrameWidget.newInstance();
        this.blueprintFrameWidget.setVisible(false);
        addActor(this.blueprintFrameWidget);
        this.aBlueprintFrameWidget = new AnimationVisibleManager(this.blueprintFrameWidget);
        this.improveInfoWidget = ImproveInfoWidget.newInstance();
        addActor(this.improveInfoWidget);
        this.toolsFrameWidget = ToolsFrameWidget.newInstance();
        this.toolsFrameWidget.setVisible(false);
        addActor(this.toolsFrameWidget);
        this.aToolsFrameWidget = new AnimationVisibleManager(this.toolsFrameWidget);
        this.buttonBlueprints = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, SRGame.getInstance().getString("L_IMPROVE_MENU_BUTTON_BLUEPRINTS", new Object[0]), 22.0f);
        this.buttonBlueprints.setVisible(false);
        addActor(this.buttonBlueprints);
        this.aButtonBlueprints = new AnimationVisibleManager(this.buttonBlueprints);
        this.buttonImprove = SRTextButton.newButton(SRTextButton.ButtonColor.GREEN, SRGame.getInstance().getString("L_IMPROVE_MENU_BUTTON_IMPROVE", new Object[0]), 22.0f);
        this.buttonImprove.setVisible(false);
        addActor(this.buttonImprove);
        this.aButtonImprove = new AnimationVisibleManager(this.buttonImprove);
        this.buttonTools = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, SRGame.getInstance().getString("L_IMPROVE_MENU_BUTTON_TOOLS", new Object[0]), 20.0f);
        this.buttonTools.setVisible(false);
        addActor(this.buttonTools);
        this.aButtonTools = new AnimationVisibleManager(this.buttonTools);
        this.improveSuccessWindow = new ImproveSuccessWindow();
        stage.addActor(this.improveSuccessWindow);
        this.improveFailedWindow = new ImproveFailedWindow();
        stage.addActor(this.improveFailedWindow);
        addListeners();
    }

    private void addListeners() {
        this.aBlueprintFrameWidget.setAnimator(new AnimationVisibleManager.Animator() { // from class: mobi.sr.game.ui.menu.garage.ImproveMenu.1
            @Override // mobi.sr.game.ui.AnimationVisibleManager.Animator
            public Action obtainShowAction(Actor actor) {
                return Actions.sequence(Actions.moveTo(-ImproveMenu.this.blueprintFrameWidget.getWidth(), (ImproveMenu.this.getHeight() - 32.0f) - ImproveMenu.this.improveInfoWidget.getHeight()), MenuBase.moveToAction(32.0f, (ImproveMenu.this.getHeight() - 32.0f) - ImproveMenu.this.improveInfoWidget.getHeight()));
            }

            @Override // mobi.sr.game.ui.AnimationVisibleManager.Animator
            public Action obtainHideAction(Actor actor) {
                return MenuBase.moveToAction(-ImproveMenu.this.blueprintFrameWidget.getWidth(), (ImproveMenu.this.getHeight() - 32.0f) - ImproveMenu.this.improveInfoWidget.getHeight());
            }
        });
        this.blueprintFrameWidget.setListener(new BlueprintFrameWidget.BlueprintFrameWidgetListener() { // from class: mobi.sr.game.ui.menu.garage.ImproveMenu.2
            @Override // mobi.sr.game.ui.garage.improve.BlueprintFrameWidget.BlueprintFrameWidgetListener
            public void blueprintsClicked() {
                if (ImproveMenu.this.listener != null) {
                    ImproveMenu.this.listener.blueprintsClicked(ImproveMenu.this.blueprint);
                }
            }
        });
        this.aToolsFrameWidget.setAnimator(new AnimationVisibleManager.Animator() { // from class: mobi.sr.game.ui.menu.garage.ImproveMenu.3
            @Override // mobi.sr.game.ui.AnimationVisibleManager.Animator
            public Action obtainShowAction(Actor actor) {
                return Actions.sequence(Actions.moveTo(ImproveMenu.this.getWidth(), (ImproveMenu.this.getHeight() - 32.0f) - ImproveMenu.this.improveInfoWidget.getHeight()), MenuBase.moveToAction((ImproveMenu.this.getWidth() - ImproveMenu.this.toolsFrameWidget.getWidth()) - 32.0f, (ImproveMenu.this.getHeight() - 32.0f) - ImproveMenu.this.improveInfoWidget.getHeight()));
            }

            @Override // mobi.sr.game.ui.AnimationVisibleManager.Animator
            public Action obtainHideAction(Actor actor) {
                return MenuBase.moveToAction(ImproveMenu.this.getWidth(), (ImproveMenu.this.getHeight() - 32.0f) - ImproveMenu.this.improveInfoWidget.getHeight());
            }
        });
        this.toolsFrameWidget.setListener(new ToolsFrameWidget.ToolsFrameWidgetListener() { // from class: mobi.sr.game.ui.menu.garage.ImproveMenu.4
            @Override // mobi.sr.game.ui.garage.improve.ToolsFrameWidget.ToolsFrameWidgetListener
            public void addClicked() {
                if (ImproveMenu.this.listener != null) {
                    ImproveMenu.this.listener.toolsClicked();
                }
            }

            @Override // mobi.sr.game.ui.garage.improve.ToolsFrameWidget.ToolsFrameWidgetListener
            public void toolsClicked() {
                if (ImproveMenu.this.listener != null) {
                    ImproveMenu.this.listener.toolsClicked();
                }
            }
        });
        this.aButtonImprove.setAnimator(new AnimationVisibleManager.Animator() { // from class: mobi.sr.game.ui.menu.garage.ImproveMenu.5
            @Override // mobi.sr.game.ui.AnimationVisibleManager.Animator
            public Action obtainShowAction(Actor actor) {
                return Actions.sequence(Actions.moveTo((ImproveMenu.this.getWidth() - ImproveMenu.this.buttonImprove.getWidth()) * 0.5f, -ImproveMenu.this.buttonImprove.getHeight()), MenuBase.moveToAction((ImproveMenu.this.getWidth() - ImproveMenu.this.buttonImprove.getWidth()) * 0.5f, 16.0f));
            }

            @Override // mobi.sr.game.ui.AnimationVisibleManager.Animator
            public Action obtainHideAction(Actor actor) {
                return MenuBase.moveToAction((ImproveMenu.this.getWidth() - ImproveMenu.this.buttonImprove.getWidth()) * 0.5f, -ImproveMenu.this.buttonImprove.getHeight());
            }
        });
        this.buttonImprove.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.garage.ImproveMenu.6
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                long toolsId;
                if (event == 1) {
                    long carId = ImproveMenu.this.carUpgrade.getCarId();
                    long upgradeId = ImproveMenu.this.carUpgrade.getId();
                    long blueprintId = ImproveMenu.this.blueprint.getId();
                    if (ImproveMenu.this.tools != null) {
                        toolsId = ImproveMenu.this.tools.getId();
                    } else {
                        toolsId = -1;
                    }
                    try {
                        ImproveMenu.this.stage.showLoading(SRGame.getInstance().getBaseString("L_LOADING_WIDGET_CRAFTING"));
                        SRGame.getInstance().getController().craftUpgrade(carId, upgradeId, blueprintId, toolsId, new GdxPackListener() { // from class: mobi.sr.game.ui.menu.garage.ImproveMenu.6.1
                            @Override // mobi.square.net.IGdxPackListener
                            public void onReceive(Pack pack) {
                                ImproveMenu.this.stage.hideLoading();
                                if (pack.isOk()) {
                                    try {
                                        CraftResult result = SRGame.getInstance().getController().handleCraftUpgrade(pack);
                                        if (!result.isSuccess()) {
                                            ImproveMenu.this.improveFailedWindow.show();
                                        } else {
                                            ImproveMenu.this.carUpgrade = result.getUpgrade();
                                            ImproveMenu.this.improveSuccessWindow.setCarUpgrade(result.getUpgrade());
                                            ImproveMenu.this.improveSuccessWindow.show();
                                            if (ImproveMenu.this.listener != null) {
                                                ImproveMenu.this.listener.improved(result.getUpgrade());
                                            }
                                        }
                                        ImproveMenu.this.blueprint = null;
                                        ImproveMenu.this.toolsStore.clear();
                                        ImproveMenu.this.tools = null;
                                        ImproveMenu.this.updateWidget();
                                    } catch (InvalidProtocolBufferException ex) {
                                        ImproveMenu.this.stage.handleException(ex);
                                    } catch (GameException ex2) {
                                        ImproveMenu.this.stage.handleGameException(ex2);
                                    }
                                }
                            }
                        });
                    } catch (GameException ex) {
                        ImproveMenu.this.stage.hideLoading();
                        ImproveMenu.this.stage.handleGameException(ex);
                    }
                }
            }
        });
        this.aButtonBlueprints.setAnimator(new AnimationVisibleManager.Animator() { // from class: mobi.sr.game.ui.menu.garage.ImproveMenu.7
            @Override // mobi.sr.game.ui.AnimationVisibleManager.Animator
            public Action obtainShowAction(Actor actor) {
                return Actions.sequence(Actions.moveTo(((ImproveMenu.this.blueprintFrameWidget.getWidth() - ImproveMenu.this.buttonBlueprints.getWidth()) * 0.5f) + 32.0f, -ImproveMenu.this.buttonBlueprints.getHeight()), MenuBase.moveToAction(ImproveMenu.this.buttonBlueprints.getX(), 16.0f));
            }

            @Override // mobi.sr.game.ui.AnimationVisibleManager.Animator
            public Action obtainHideAction(Actor actor) {
                return MenuBase.moveToAction(((ImproveMenu.this.blueprintFrameWidget.getWidth() - ImproveMenu.this.buttonBlueprints.getWidth()) * 0.5f) + 24.0f, -ImproveMenu.this.buttonBlueprints.getHeight());
            }
        });
        this.buttonBlueprints.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.garage.ImproveMenu.8
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && ImproveMenu.this.listener != null) {
                    ImproveMenu.this.listener.blueprintsClicked(ImproveMenu.this.blueprint);
                }
            }
        });
        this.aButtonTools.setAnimator(new AnimationVisibleManager.Animator() { // from class: mobi.sr.game.ui.menu.garage.ImproveMenu.9
            @Override // mobi.sr.game.ui.AnimationVisibleManager.Animator
            public Action obtainShowAction(Actor actor) {
                return Actions.sequence(Actions.moveTo(((ImproveMenu.this.getWidth() - (ImproveMenu.this.toolsFrameWidget.getWidth() * 0.5f)) - (ImproveMenu.this.buttonTools.getWidth() * 0.5f)) - 32.0f, -ImproveMenu.this.buttonTools.getHeight()), MenuBase.moveToAction(((ImproveMenu.this.getWidth() - (ImproveMenu.this.toolsFrameWidget.getWidth() * 0.5f)) - (ImproveMenu.this.buttonTools.getWidth() * 0.5f)) - 32.0f, 16.0f));
            }

            @Override // mobi.sr.game.ui.AnimationVisibleManager.Animator
            public Action obtainHideAction(Actor actor) {
                return MenuBase.moveToAction(((ImproveMenu.this.getWidth() - (ImproveMenu.this.toolsFrameWidget.getWidth() * 0.5f)) - (ImproveMenu.this.buttonTools.getWidth() * 0.5f)) - 24.0f, -ImproveMenu.this.buttonTools.getHeight());
            }
        });
        this.buttonTools.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.garage.ImproveMenu.10
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && ImproveMenu.this.listener != null) {
                    ImproveMenu.this.listener.toolsClicked();
                }
            }
        });
    }

    @Override // mobi.sr.game.ui.menu.BackgroundMenuBase, mobi.sr.game.ui.menu.MenuBase
    public void show(CompleteHandler handler) {
        super.show(handler);
        float width = getWidth();
        float height = getHeight();
        this.improveInfoWidget.setPosition((width - this.improveInfoWidget.getWidth()) * 0.5f, height);
        this.improveInfoWidget.addAction(moveToAction((width - this.improveInfoWidget.getWidth()) * 0.5f, (height - 32.0f) - this.improveInfoWidget.getHeight()));
        updateWidget();
    }

    @Override // mobi.sr.game.ui.menu.BackgroundMenuBase, mobi.sr.game.ui.menu.MenuBase
    public void hide(CompleteHandler handler) {
        super.hide(handler);
        float width = getWidth();
        float height = getHeight();
        this.improveInfoWidget.addAction(moveToAction((width - this.improveInfoWidget.getWidth()) * 0.5f, height));
        if (this.aButtonBlueprints.isShown()) {
            this.aButtonBlueprints.hide();
        }
        if (this.aButtonTools.isShown()) {
            this.aButtonTools.hide();
        }
        if (this.aBlueprintFrameWidget.isShown()) {
            this.aBlueprintFrameWidget.hide();
        }
        if (this.aToolsFrameWidget.isShown()) {
            this.aToolsFrameWidget.hide();
        }
        if (this.aButtonImprove.isShown()) {
            this.aButtonImprove.hide();
        }
    }

    @Override // mobi.sr.game.ui.base.Container, mobi.sr.game.ui.base.IUpdatableWidget
    public void updateWidget() {
        if (this.carUpgrade == null) {
            if (this.listener != null) {
                this.listener.backClicked();
                return;
            }
            return;
        }
        try {
            if (this.toolsStore.isStored()) {
                long toolsId = this.toolsStore.getStoredObject().longValue();
                IItem item = SRGame.getInstance().getUser().getInventory().getItem(toolsId, ItemType.TOOLS);
                if (item != null && item.getCount() > 0) {
                    this.tools = Tools.wrapItem(item);
                } else {
                    this.tools = null;
                    this.toolsStore.clear();
                }
            } else {
                this.tools = null;
            }
            this.blueprint = SRGame.getInstance().getController().getBlueprint(this.carUpgrade.getCarId(), this.carUpgrade.getId());
            this.blueprintFrameWidget.setBlueprint(this.blueprint);
            if (this.carUpgrade.getGrade().isHasNext()) {
                if (this.blueprint == null) {
                    this.aBlueprintFrameWidget.hide();
                    this.aButtonBlueprints.hide();
                    this.aToolsFrameWidget.hide();
                    this.aButtonTools.hide();
                    this.improveInfoWidget.showNoBlueprints(this.carUpgrade);
                } else {
                    this.improveInfoWidget.showCarUpgrade(this.carUpgrade, this.carUpgrade.getNetxGradeCopy(), this.blueprint != null ? this.blueprint.getChance() : 0.0f);
                    this.aBlueprintFrameWidget.show();
                    this.aButtonBlueprints.show();
                    this.aToolsFrameWidget.show();
                    this.aButtonTools.show();
                }
            } else {
                this.improveInfoWidget.showMax(this.carUpgrade);
                this.aBlueprintFrameWidget.hide();
                this.aButtonBlueprints.hide();
                this.aToolsFrameWidget.hide();
                this.aButtonTools.hide();
            }
            this.toolsFrameWidget.setTools(this.tools);
            if (this.blueprint != null && this.carUpgrade.getGrade().isHasNext()) {
                this.aButtonImprove.show();
                if (this.blueprint != null && this.blueprint.getCount() >= this.blueprint.getTotalCount()) {
                    this.buttonImprove.setDisabled(false);
                    return;
                } else {
                    this.buttonImprove.setDisabled(true);
                    return;
                }
            }
            this.aButtonImprove.hide();
        } catch (GameException ex) {
            this.stage.handleGameException(ex);
        }
    }

    public void setListener(ImproveMenuListener listener) {
        super.setListener((MenuBase.MenuBaseListener) listener);
        this.listener = listener;
    }

    public CarUpgrade getCarUpgrade() {
        return this.carUpgrade;
    }

    public void setCarUpgrade(CarUpgrade carUpgrade) {
        this.carUpgrade = carUpgrade;
    }

    public Tools getTools() {
        return this.tools;
    }

    public void setTools(Tools tools) {
        this.tools = tools;
    }

    public ToolsStore getToolsStore() {
        return this.toolsStore;
    }

    public void setToolsStore(ToolsStore toolsStore) {
        this.toolsStore = toolsStore;
    }
}
