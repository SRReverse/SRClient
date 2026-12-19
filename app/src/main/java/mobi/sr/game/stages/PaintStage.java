package mobi.sr.game.stages;

import com.badlogic.gdx.files.FileHandle;
import mobi.square.common.exception.GameException;
import mobi.square.common.net.Pack;
import mobi.square.net.GdxPackListener;
import mobi.sr.game.SRGame;
import mobi.sr.game.ground.GarageGround;
import mobi.sr.game.logic.GameController;
import mobi.sr.game.platform.v2.content.PlatformContentApi;
import mobi.sr.game.platform.v2.content.RequestImageCallback;
import mobi.sr.game.screens.GarageScreen;
import mobi.sr.game.screens.MapScreen;
import mobi.sr.game.screens.SRScreenBase;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.header.HeaderButtonType;
import mobi.sr.game.ui.menu.paint.ApplyPaintMenu;
import mobi.sr.game.ui.menu.paint.DecalMenu;
import mobi.sr.game.ui.menu.paint.PaintMenu;
import mobi.sr.game.ui.viewer.PaintViewer;
import mobi.sr.game.ui.windows.YesNoWindow;
import mobi.sr.game.ui.windows.YesNoWindowBase;
import mobi.sr.game.utils.SRUtils;
import mobi.sr.logic.car.CarVisual;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.base.BaseColor;
import mobi.sr.logic.car.base.BaseDecal;
import mobi.sr.logic.car.paint.Decal;
import mobi.sr.logic.car.paint.IPaintListener;
import mobi.sr.logic.car.paint.Paint;
import mobi.sr.logic.car.paint.PaintCmd;
import mobi.sr.logic.car.paint.PaintCmdType;
import mobi.sr.logic.car.paint.PaintWrapper;
import mobi.sr.logic.car.paint.commands.CmdAddDecal;
import mobi.sr.logic.car.paint.commands.CmdAddUserDecal;
import mobi.sr.logic.car.paint.commands.CmdInstallTint;
import mobi.sr.logic.car.paint.commands.CmdPaintCenterBumper;
import mobi.sr.logic.car.paint.commands.CmdPaintChassis;
import mobi.sr.logic.car.paint.commands.CmdPaintDecal;
import mobi.sr.logic.car.paint.commands.CmdPaintDisks;
import mobi.sr.logic.car.paint.commands.CmdPaintDisksFront;
import mobi.sr.logic.car.paint.commands.CmdPaintFrontBumper;
import mobi.sr.logic.car.paint.commands.CmdPaintFull;
import mobi.sr.logic.car.paint.commands.CmdPaintRearBumper;
import mobi.sr.logic.car.paint.commands.CmdPaintRims;
import mobi.sr.logic.car.paint.commands.CmdPaintRimsFront;
import mobi.sr.logic.car.paint.commands.CmdRemoveDecal;
import mobi.sr.logic.car.paint.commands.CmdUpdateDecal;
import mobi.sr.logic.car.paint.commands.IDecalCmd;
import mobi.sr.logic.money.Money;
import mobi.sr.logic.user.User;
import mobi.sr.logic.world.TimesOfDay;

/* JADX INFO: loaded from: classes3.dex */
public class PaintStage extends GameStage {
    private YesNoWindowBase applyChangesWindow;
    private ApplyPaintMenu applyPaintMenu;
    private DecalMenu decalMenu;
    private boolean isFirstStart;
    private PaintMenu paintMenu;
    private PaintWrapper paintWrapper;
    private TimesOfDay timesOfDay;
    private PaintViewer viewer;
    private static final String TAG = PaintStage.class.getSimpleName();

    public PaintStage(SRScreenBase parent, TimesOfDay timesOfDay, int carColorShopIndex, int diskColorShopIndex, int tintColorShopIndex, int decalShopIndex, int decalColorShopIndex, boolean isFirstStart) {
        super(parent, true);
        this.timesOfDay = timesOfDay;
        this.isFirstStart = isFirstStart;
        setManuallySetTimeOfDay(true);
        PaintViewer.PaintViewerConfig config = new PaintViewer.PaintViewerConfig();
        config.timesOfDay = timesOfDay;
        this.viewer = new PaintViewer(config);
        this.viewer.setFillParent(true);
        addToContainer(this.viewer);
        this.paintMenu = new PaintMenu(this, carColorShopIndex, diskColorShopIndex, tintColorShopIndex);
        this.paintMenu.setFillParent(true);
        this.paintMenu.setVisible(false);
        addToContainer(this.paintMenu);
        this.decalMenu = new DecalMenu(this, decalShopIndex, decalColorShopIndex);
        this.decalMenu.setFillParent(true);
        this.decalMenu.setVisible(false);
        addToContainer(this.decalMenu);
        this.applyPaintMenu = new ApplyPaintMenu(this);
        this.applyPaintMenu.setFillParent(true);
        this.applyPaintMenu.setVisible(false);
        addToContainer(this.applyPaintMenu);
        this.paintWrapper = null;
        this.applyChangesWindow = new YesNoWindow(SRGame.getInstance().getString("L_PAINT_STAGE_APPLY_CHANGES_TITLE", new Object[0]), SRGame.getInstance().getString("L_PAINT_STAGE_APPLY_CHANGES_MESSAGE", new Object[0]));
        addActor(this.applyChangesWindow);
        addListeners();
        setupHeaderButtons();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setupHeaderButtons() {
        getHeader().hideAllButtons();
        getHeader().showButton(HeaderButtonType.BACK);
        getHeader().showButton(HeaderButtonType.GARAGE);
        getHeader().showButton(HeaderButtonType.CURRENCY);
        getHeader().showButton(HeaderButtonType.BANK);
    }

    private void addListeners() {
        this.paintMenu.setListener(new PaintMenu.PaintMenuListener() { // from class: mobi.sr.game.stages.PaintStage.1
            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onShow() {
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onPreShow() {
                PaintStage.this.viewer.hideLink();
                float offsetX = (PaintStage.this.paintMenu.getBorderCenterX() / PaintStage.this.viewer.getWidth()) * PaintStage.this.viewer.getWorldCamera().getWorldWidth();
                PaintStage.this.cameraAnimMoveTo(GarageGround.SHOW_CAR_POSITION.x - offsetX, PaintStage.this.viewer.getWorldCamera().getWorldY());
                PaintStage.this.setupHeaderButtons();
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onHide() {
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void backClicked() {
                PaintStage.this.paintWrapper.getParent().removeWrapper();
                PaintStage.this.goToBackScreen();
            }

            @Override // mobi.sr.game.ui.menu.paint.PaintMenu.PaintMenuListener
            public void decalsClicked() {
                PaintStage.this.switchMenu(PaintStage.this.decalMenu);
            }

            @Override // mobi.sr.game.ui.menu.paint.PaintMenu.PaintMenuListener
            public void paintPart(PaintCmdType cmdType, BaseColor baseColor) {
                try {
                    if (cmdType == PaintCmdType.PAINT_FRONT_BUMPER) {
                        CmdPaintFrontBumper cmd = new CmdPaintFrontBumper(baseColor.getBaseId());
                        PaintStage.this.paintWrapper.addCommand(cmd);
                        return;
                    }
                    if (cmdType == PaintCmdType.PAINT_CENTER_BUMPER) {
                        CmdPaintCenterBumper cmd2 = new CmdPaintCenterBumper(baseColor.getBaseId());
                        PaintStage.this.paintWrapper.addCommand(cmd2);
                        return;
                    }
                    if (cmdType == PaintCmdType.PAINT_REAR_BUMPER) {
                        CmdPaintRearBumper cmd3 = new CmdPaintRearBumper(baseColor.getBaseId());
                        PaintStage.this.paintWrapper.addCommand(cmd3);
                        return;
                    }
                    if (cmdType == PaintCmdType.PAINT_CHASSIS) {
                        CmdPaintChassis cmd4 = new CmdPaintChassis(baseColor.getBaseId());
                        PaintStage.this.paintWrapper.addCommand(cmd4);
                        return;
                    }
                    if (cmdType == PaintCmdType.PAINT_DISK) {
                        CmdPaintDisks cmd5 = new CmdPaintDisks(baseColor != null ? Integer.valueOf(baseColor.getBaseId()) : null);
                        PaintStage.this.paintWrapper.addCommand(cmd5);
                        return;
                    }
                    if (cmdType == PaintCmdType.PAINT_RIM) {
                        CmdPaintRims cmd6 = new CmdPaintRims(baseColor != null ? Integer.valueOf(baseColor.getBaseId()) : null);
                        PaintStage.this.paintWrapper.addCommand(cmd6);
                        return;
                    }
                    if (cmdType == PaintCmdType.PAINT_DISK_FRONT) {
                        CmdPaintDisksFront cmd7 = new CmdPaintDisksFront(baseColor != null ? Integer.valueOf(baseColor.getBaseId()) : null);
                        PaintStage.this.paintWrapper.addCommand(cmd7);
                        return;
                    }
                    if (cmdType == PaintCmdType.PAINT_RIM_FRONT) {
                        CmdPaintRimsFront cmd8 = new CmdPaintRimsFront(baseColor != null ? Integer.valueOf(baseColor.getBaseId()) : null);
                        PaintStage.this.paintWrapper.addCommand(cmd8);
                    } else if (cmdType == PaintCmdType.INSTALL_TINT) {
                        CmdInstallTint cmd9 = new CmdInstallTint(baseColor.getBaseId());
                        PaintStage.this.paintWrapper.addCommand(cmd9);
                    } else if (cmdType == PaintCmdType.FULL) {
                        CarVisual visual = SRGame.getInstance().getUser().getGarage().getCurrentCar().getVisual();
                        CmdPaintFull cmd10 = new CmdPaintFull(baseColor.getBaseId(), visual.REAR_BUMPER_PAINTING, visual.CENTER_BUMPER_PAINTING, visual.FRONT_BUMPER_PAINTING);
                        PaintStage.this.paintWrapper.addCommand(cmd10);
                    }
                } catch (GameException ex) {
                    PaintStage.this.handleGameException(ex);
                }
            }

            @Override // mobi.sr.game.ui.menu.paint.PaintMenu.PaintMenuListener
            public void applyClicked() {
                PaintStage.this.applyClicked();
            }

            @Override // mobi.sr.game.ui.menu.paint.PaintMenu.PaintMenuListener
            public void paintClicked(long paintId) {
                long carId = SRGame.getInstance().getUser().getGarage().getCurrentCarId();
                try {
                    SRGame.getInstance().getController().applyPaint(paintId, carId);
                    PaintStage.this.createWrapper(false);
                    PaintStage.this.decalMenu.updateDecals();
                    float offsetX = (PaintStage.this.paintMenu.getBorderCenterX() / PaintStage.this.viewer.getWidth()) * PaintStage.this.viewer.getWorldCamera().getWorldWidth();
                    PaintStage.this.cameraAnimMoveTo(GarageGround.SHOW_CAR_POSITION.x - offsetX, PaintStage.this.viewer.getWorldCamera().getWorldY());
                } catch (GameException e) {
                    PaintStage.this.handleGameException(e);
                }
            }
        });
        this.decalMenu.setListener(new DecalMenu.DecalMenuListener() { // from class: mobi.sr.game.stages.PaintStage.2
            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onShow() {
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onPreShow() {
                PaintStage.this.viewer.showLink();
                PaintStage.this.decalMenu.cameraSet();
                PaintStage.this.getViewer().getCarLinkWidget().clearDecals();
                PaintStage.this.getViewer().getCarLinkWidget().updateDecals();
                PaintStage.this.getHeader().hideAllButtons();
                PaintStage.this.getHeader().showButton(HeaderButtonType.BACK);
                PaintStage.this.getHeader().showButton(HeaderButtonType.CURRENCY);
                PaintStage.this.getHeader().showButton(HeaderButtonType.BANK);
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onHide() {
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void backClicked() {
                PaintStage.this.switchLastMenu();
            }

            @Override // mobi.sr.game.ui.menu.paint.DecalMenu.DecalMenuListener
            public void removeDecal(int decalId) {
                try {
                    CmdRemoveDecal cmdRemoveDecal = new CmdRemoveDecal(decalId);
                    PaintStage.this.paintWrapper.addCommand(cmdRemoveDecal);
                } catch (GameException ex) {
                    PaintStage.this.handleGameException(ex);
                }
            }

            @Override // mobi.sr.game.ui.menu.paint.DecalMenu.DecalMenuListener
            public void paintDecal(int decalId, BaseColor baseColor) {
                try {
                    CmdPaintDecal cmdPaintDecal = new CmdPaintDecal(decalId, baseColor.getBaseId());
                    PaintStage.this.paintWrapper.addCommand(cmdPaintDecal);
                } catch (GameException ex) {
                    PaintStage.this.handleGameException(ex);
                }
            }

            @Override // mobi.sr.game.ui.menu.paint.DecalMenu.DecalMenuListener
            public void decalSelected(int decalId, float offset) {
                PaintStage.this.viewer.setSelectedDecalId(decalId);
                Decal decal = PaintStage.this.paintWrapper.getParent().getDecalById(decalId);
                if (decal != null) {
                    PaintStage.this.cameraAnimMoveTo((GarageGround.SHOW_CAR_POSITION.x - (PaintStage.this.viewer.getWorldCamera().getWorldWidth() * 0.5f)) + (decal.getX() * 0.6f), PaintStage.this.viewer.getWorldCamera().getWorldY());
                }
            }

            @Override // mobi.sr.game.ui.menu.paint.DecalMenu.DecalMenuListener
            public void scaleDecal(int decalId, float newScale) {
                try {
                    Decal decal = PaintStage.this.paintWrapper.getParent().getDecalById(decalId);
                    if (decal != null) {
                        CmdUpdateDecal cmdUpdateDecal = new CmdUpdateDecal(decalId, decal.getX(), decal.getY(), newScale, decal.getRotation());
                        PaintStage.this.paintWrapper.addCommand(cmdUpdateDecal);
                    }
                } catch (GameException ex) {
                    PaintStage.this.handleGameException(ex);
                }
            }

            @Override // mobi.sr.game.ui.menu.paint.DecalMenu.DecalMenuListener
            public void rotateDecal(int decalId, float angle) {
                try {
                    Decal decal = PaintStage.this.paintWrapper.getParent().getDecalById(decalId);
                    if (decal != null) {
                        CmdUpdateDecal cmdUpdateDecal = new CmdUpdateDecal(decalId, decal.getX(), decal.getY(), decal.getScale(), angle);
                        PaintStage.this.paintWrapper.addCommand(cmdUpdateDecal);
                    }
                } catch (GameException ex) {
                    PaintStage.this.handleGameException(ex);
                }
            }

            @Override // mobi.sr.game.ui.menu.paint.DecalMenu.DecalMenuListener
            public void moveDecal(int decalId, float dx, float dy) {
                try {
                    Decal decal = PaintStage.this.paintWrapper.getParent().getDecalById(decalId);
                    if (decal != null) {
                        float deltaX = dx / PaintStage.this.viewer.getPointsPerMeterX();
                        float deltaY = dy / PaintStage.this.viewer.getPointsPerMeterY();
                        CmdUpdateDecal cmdUpdateDecal = new CmdUpdateDecal(decalId, decal.getX() + deltaX, decal.getY() + deltaY, decal.getScale(), decal.getRotation());
                        PaintStage.this.paintWrapper.addCommand(cmdUpdateDecal);
                        PaintStage.this.cameraAnimMoveTo((GarageGround.SHOW_CAR_POSITION.x - (PaintStage.this.viewer.getWorldCamera().getWorldWidth() * 0.5f)) + (decal.getX() * 0.6f), PaintStage.this.viewer.getWorldCamera().getWorldY());
                    }
                } catch (GameException ex) {
                    PaintStage.this.handleGameException(ex);
                }
            }
        });
        this.applyPaintMenu.setListener(new ApplyPaintMenu.ApplyPaintMenuListener() { // from class: mobi.sr.game.stages.PaintStage.3
            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onShow() {
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onPreShow() {
                PaintStage.this.viewer.hideLink();
                PaintStage.this.setupHeaderButtons();
                PaintStage.this.getHeader().showCurrency();
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onHide() {
                PaintStage.this.getHeader().showButtons();
            }

            @Override // mobi.sr.game.ui.menu.paint.ApplyPaintMenu.ApplyPaintMenuListener, mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void backClicked() {
                PaintStage.this.switchLastMenu();
                PaintStage.this.paintMenu.reset();
            }

            @Override // mobi.sr.game.ui.menu.paint.ApplyPaintMenu.ApplyPaintMenuListener
            public void refuseClicked() {
                try {
                    PaintStage.this.createWrapper(true);
                    PaintStage.this.switchLastMenu();
                } catch (GameException ex) {
                    PaintStage.this.handleGameException(ex);
                }
            }

            @Override // mobi.sr.game.ui.menu.paint.ApplyPaintMenu.ApplyPaintMenuListener
            public void buyClicked() {
                PaintStage.this.buyClicked();
            }

            @Override // mobi.sr.game.ui.menu.paint.ApplyPaintMenu.ApplyPaintMenuListener
            public void removeCommandClicked(PaintCmd cmd) {
                try {
                    cmd.remove();
                } catch (GameException ex) {
                    PaintStage.this.handleGameException(ex);
                }
            }
        });
        this.viewer.setListener(new PaintViewer.PaintViewerListener() { // from class: mobi.sr.game.stages.PaintStage.4
            @Override // mobi.sr.game.ui.viewer.PaintViewer.PaintViewerListener
            public void addDecal(BaseDecal baseDecal, float x, float y, float scale) {
                try {
                    if (10000 == baseDecal.getBaseId()) {
                        PaintStage.this.handleAddUserDecal(baseDecal, x, y, scale);
                    } else {
                        int decalId = PaintStage.this.paintWrapper.generateDecalId();
                        CmdAddDecal cmdAddDecal = new CmdAddDecal(decalId, baseDecal.getBaseId());
                        PaintStage.this.paintWrapper.addCommand(cmdAddDecal);
                        CmdUpdateDecal cmdUpdateDecal = new CmdUpdateDecal(cmdAddDecal.getDecalId(), x, y, scale, 0.0f);
                        PaintStage.this.paintWrapper.addCommand(cmdUpdateDecal);
                    }
                    PaintStage.this.cameraAnimMoveTo((GarageGround.SHOW_CAR_POSITION.x - (PaintStage.this.viewer.getWorldCamera().getWorldWidth() * 0.5f)) + (0.6f * x), PaintStage.this.viewer.getWorldCamera().getWorldY());
                } catch (GameException ex) {
                    PaintStage.this.handleGameException(ex);
                }
            }

            @Override // mobi.sr.game.ui.viewer.PaintViewer.PaintViewerListener
            public void updatePosition(int decalId, float newX, float newY) {
                try {
                    Decal decal = PaintStage.this.paintWrapper.getParent().getDecalById(decalId);
                    CmdUpdateDecal cmdUpdateDecal = new CmdUpdateDecal(decalId, newX, newY, decal.getScale(), decal.getRotation());
                    PaintStage.this.paintWrapper.addCommand(cmdUpdateDecal);
                } catch (GameException ex) {
                    PaintStage.this.handleGameException(ex);
                }
            }

            @Override // mobi.sr.game.ui.viewer.PaintViewer.PaintViewerListener
            public void updateCameraPoition(int decalId, float newX, float newY) {
                PaintStage.this.cameraAnimMoveTo((GarageGround.SHOW_CAR_POSITION.x - (PaintStage.this.viewer.getWorldCamera().getWorldWidth() * 0.5f)) + (0.6f * newX), PaintStage.this.viewer.getWorldCamera().getWorldY());
            }

            @Override // mobi.sr.game.ui.viewer.PaintViewer.PaintViewerListener
            public void updateScale(int decalId, float newScale) {
                try {
                    Decal decal = PaintStage.this.paintWrapper.getParent().getDecalById(decalId);
                    CmdUpdateDecal cmdUpdateDecal = new CmdUpdateDecal(decalId, decal.getX(), decal.getY(), newScale, decal.getRotation());
                    PaintStage.this.paintWrapper.addCommand(cmdUpdateDecal);
                } catch (GameException ex) {
                    PaintStage.this.handleGameException(ex);
                }
            }

            @Override // mobi.sr.game.ui.viewer.PaintViewer.PaintViewerListener
            public void updateRotation(int decalId, float newRotation) {
                try {
                    Decal decal = PaintStage.this.paintWrapper.getParent().getDecalById(decalId);
                    CmdUpdateDecal cmdUpdateDecal = new CmdUpdateDecal(decalId, decal.getX(), decal.getY(), decal.getScale(), newRotation);
                    PaintStage.this.paintWrapper.addCommand(cmdUpdateDecal);
                } catch (GameException ex) {
                    PaintStage.this.handleGameException(ex);
                }
            }

            @Override // mobi.sr.game.ui.viewer.PaintViewer.PaintViewerListener
            public void selectDecal(int decalId) {
                PaintStage.this.selectDecal(decalId);
            }
        });
    }

    @Override // mobi.sr.game.stages.GameStage, mobi.sr.game.stages.SRStageBase, mobi.square.lifecycle.StageBase
    public void onShow() {
        super.onShow();
        GameController controller = SRGame.getInstance().getController();
        controller.addObserver(this.applyPaintMenu);
        UserCar userCar = controller.getUser().getGarage().getCurrentCar();
        this.viewer.validate();
        this.paintMenu.validate();
        float offsetX = (this.paintMenu.getBorderCenterX() / this.viewer.getWidth()) * this.viewer.getWorldCamera().getWorldWidth() * 1.2f;
        cameraMoveTo(GarageGround.SHOW_CAR_POSITION.x - offsetX, -1.45f);
        try {
            createWrapper(true);
            this.viewer.showCar(userCar, GarageGround.SHOW_CAR_POSITION);
        } catch (GameException ex) {
            handleGameException(ex);
        }
        switchMenu(this.paintMenu);
        setTimesOfDay(this.timesOfDay);
    }

    @Override // mobi.sr.game.stages.GameStage, mobi.square.lifecycle.StageBase
    public void onHide() {
        super.onHide();
        GameController controller = SRGame.getInstance().getController();
        controller.removeObserver(this.applyPaintMenu);
    }

    @Override // mobi.sr.game.stages.GameStage, mobi.sr.game.stages.SRStageBase, com.badlogic.gdx.scenes.scene2d.Stage, com.badlogic.gdx.utils.Disposable
    public void dispose() {
        super.dispose();
        this.viewer.dispose();
        this.decalMenu.dispose();
        this.applyPaintMenu.dispose();
    }

    @Override // mobi.sr.game.stages.SRStageBase
    public String getName() {
        return "paint";
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleAddUserDecal(BaseDecal baseDecal, final float x, final float y, final float scale) {
        PlatformContentApi api = SRGame.getInstance().getPlatformApi().getContentApi();
        long carId = this.viewer.getCarId();
        if (api != null) {
            api.requestImageForDecal(carId, new RequestImageCallback() { // from class: mobi.sr.game.stages.PaintStage.5
                @Override // mobi.sr.game.platform.v2.content.RequestImageCallback
                public void onImageRequested(boolean success, FileHandle image) {
                    if (success && image != null) {
                        PaintStage.this.handle(null);
                        try {
                            int decalId = PaintStage.this.paintWrapper.generateDecalId();
                            byte[] data = image.readBytes();
                            CmdAddUserDecal cmdAddUserDecal = new CmdAddUserDecal(decalId, data, image.nameWithoutExtension());
                            PaintStage.this.paintWrapper.addCommand(cmdAddUserDecal);
                            CmdUpdateDecal cmdUpdateDecal = new CmdUpdateDecal(cmdAddUserDecal.getDecalId(), x, y, scale, 0.0f);
                            PaintStage.this.paintWrapper.addCommand(cmdUpdateDecal);
                            PaintStage.this.cameraAnimMoveTo((GarageGround.SHOW_CAR_POSITION.x - (PaintStage.this.viewer.getWorldCamera().getWorldWidth() * 0.5f)) + (x * 0.6f), PaintStage.this.viewer.getWorldCamera().getWorldY());
                        } catch (GameException e) {
                            String code = e.getErrorMessage();
                            String text = SRGame.getInstance().getError(code);
                            PaintStage.this.showInfoWindow(text);
                        }
                    }
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void createWrapper(boolean resetMenu) throws GameException {
        UserCar userCar = SRGame.getInstance().getUser().getGarage().getCurrentCar();
        if (userCar.getPaint().isWrapped()) {
            userCar.getPaint().removeWrapper();
        }
        this.paintWrapper = userCar.getPaint().createWrapper();
        this.paintWrapper.addPaintListener(new IPaintListener() { // from class: mobi.sr.game.stages.PaintStage.6
            @Override // mobi.sr.logic.car.paint.IPaintListener
            public void onPaintChanged(Paint paint, PaintWrapper wrapper) {
            }

            @Override // mobi.sr.logic.car.paint.IPaintListener
            public void onCommandRemoved(PaintCmd command, PaintWrapper wrapper) {
                if (PaintStage.this.applyPaintMenu.isVisible()) {
                    PaintStage.this.applyPaintMenu.removeCommand(command);
                    PaintStage.this.applyPaintMenu.setTotalPrice(wrapper.getTotalCost());
                }
            }

            @Override // mobi.sr.logic.car.paint.IPaintListener
            public void onCommandAdded(PaintCmd command, PaintWrapper wrapper) {
                PaintStage.this.viewer.getCarEntity().updatePaint(wrapper.getParent());
                PaintStage.this.paintMenu.setTotalPrice(wrapper.getTotalCost());
                PaintCmdType type = command.getType();
                if (type.isDecalCmd()) {
                    IDecalCmd cmd = (IDecalCmd) IDecalCmd.class.cast(command);
                    switch (type) {
                        case ADD_DECAL:
                        case ADD_USER_DECAL:
                            PaintStage.this.decalMenu.addDecal(wrapper.getParent(), cmd.getDecalId());
                            break;
                        case REMOVE_DECAL:
                            PaintStage.this.decalMenu.removeDecal(wrapper.getParent(), cmd.getDecalId());
                            break;
                        case UPDATE_DECAL:
                            PaintStage.this.decalMenu.updateDecal(wrapper.getParent(), cmd.getDecalId());
                            break;
                    }
                }
                if (PaintStage.this.applyPaintMenu.isVisible()) {
                    PaintStage.this.applyPaintMenu.updateCommandList();
                }
            }
        });
        this.paintMenu.setTotalPrice(this.paintWrapper.getTotalCost());
        if (resetMenu) {
            this.paintMenu.reset();
        }
        if (this.viewer.getCarEntity() != null) {
            this.viewer.getCarEntity().updatePaint(this.paintWrapper.getParent());
        }
    }

    public void cameraAnimMoveTo(float x, float y) {
        this.viewer.cameraAnimSetup(x, y, this.viewer.getGround().getPrefCameraHeight() * 1.2f);
    }

    public void cameraMoveTo(float x, float y) {
        this.viewer.cameraSetup(x, y, this.viewer.getGround().getPrefCameraHeight() * 1.2f);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void applyClicked() {
        try {
            if (this.paintWrapper.isEmpty()) {
                this.paintWrapper.getParent().removeWrapper();
                goToBackScreen();
            } else if (this.paintWrapper.isContainsVisual()) {
                switchMenu(this.applyPaintMenu);
            } else {
                showLoading(null);
                long carId = SRGame.getInstance().getUser().getGarage().getCurrentCarId();
                SRGame.getInstance().getController().paintCar(carId, this.paintWrapper.commandsToProto(), new GdxPackListener() { // from class: mobi.sr.game.stages.PaintStage.7
                    @Override // mobi.square.net.IGdxPackListener
                    public void onReceive(Pack pack) {
                        PaintStage.this.hideLoading();
                        try {
                            SRGame.getInstance().getController().handlePaintCar(pack);
                            PaintStage.this.createWrapper(true);
                        } catch (GameException e) {
                            PaintStage.this.handleGameException(e);
                        } finally {
                            PaintStage.this.paintMenu.reset();
                        }
                    }
                });
            }
        } catch (GameException ex) {
            handleGameException(ex);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void buyClicked() {
        try {
            if (this.paintWrapper.isEmpty()) {
                this.paintMenu.reset();
                switchLastMenu();
            } else {
                User user = SRGame.getInstance().getUser();
                Money price = this.paintWrapper.getTotalCost();
                if (user.getMoney().checkMoney(price)) {
                    showLoading(null);
                    long carId = SRGame.getInstance().getUser().getGarage().getCurrentCarId();
                    SRGame.getInstance().getController().paintCar(carId, this.paintWrapper.commandsToProto(), new GdxPackListener() { // from class: mobi.sr.game.stages.PaintStage.8
                        @Override // mobi.square.net.IGdxPackListener
                        public void onReceive(Pack pack) {
                            PaintStage.this.hideLoading();
                            try {
                                SRGame.getInstance().getController().handlePaintCar(pack);
                                PaintStage.this.createWrapper(true);
                            } catch (GameException e) {
                                PaintStage.this.handleGameException(e);
                            } finally {
                                PaintStage.this.switchLastMenu();
                            }
                        }
                    });
                } else if (SRUtils.moneyIsNotEnoughDollar(price)) {
                    showNotEnoughMoney(price);
                }
            }
        } catch (GameException ex) {
            handleGameException(ex);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void goToBackScreen() {
        getCurrentMenu().hide(new CompleteHandler() { // from class: mobi.sr.game.stages.PaintStage.9
            @Override // mobi.sr.game.ui.base.CompleteHandler
            public void onComplete() {
                if (PaintStage.this.isFirstStart) {
                    SRGame.getInstance().loadScreen(new GarageScreen(PaintStage.this.getGame()));
                } else {
                    SRGame.getInstance().loadScreen(new MapScreen(PaintStage.this.getGame()));
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void selectDecal(int decalId) {
        this.decalMenu.selectDecal(decalId);
    }

    public PaintViewer getViewer() {
        return this.viewer;
    }

    public PaintWrapper getPaintWrapper() {
        return this.paintWrapper;
    }
}
