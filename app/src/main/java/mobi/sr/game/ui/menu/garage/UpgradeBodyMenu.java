package mobi.sr.game.ui.menu.garage;

import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Array;
import mobi.sr.game.SRGame;
import mobi.sr.game.stages.GameStage;
import mobi.sr.game.ui.UpgradeWidget;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.frame.FrameBase;
import mobi.sr.game.ui.frame.UpgradeFrame;
import mobi.sr.game.ui.menu.MenuBase;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.base.BasePart;
import mobi.sr.logic.car.base.BaseTuning;
import mobi.sr.logic.car.upgrades.UpgradeSlot;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class UpgradeBodyMenu extends MenuBase implements IObserver {
    private UpgradeFrame<BaseTuning> frameCenterBumper;
    private UpgradeFrame<BasePart> frameFramePart;
    private UpgradeFrame<BaseTuning> frameFrontBumper;
    private UpgradeFrame<BasePart> frameFrontWheelPart;
    private UpgradeFrame<BaseTuning> frameHeadlight;
    private UpgradeFrame<BasePart> frameHoodPart;
    private UpgradeFrame<BaseTuning> frameNeon;
    private UpgradeFrame<BaseTuning> frameNeonDisk;
    private UpgradeFrame<BaseTuning> frameRearBumper;
    private UpgradeFrame<BasePart> frameRoofPart;
    private UpgradeFrame<BaseTuning> frameSpoiler;
    private UpgradeFrame<BasePart> frameTrunkPart;
    private UpgradeFrame<BasePart> frameWheelPart;
    private Array<UpgradeFrame<?>> frames;
    private UpgradeBodyMenuListener listener;
    private Table tableBottom;
    private Table tableLeft;
    private Table tableRight;
    private Table tableTop;

    public static abstract class UpgradeBodyMenuListener extends MenuBase.AbstractMenuBaseListener {
        public abstract void upgradeClicked(UpgradeSlotType upgradeSlotType);
    }

    public UpgradeBodyMenu(GameStage stage) {
        super(stage, false);
        this.frameHoodPart = UpgradeFrame.newInstance();
        this.frameHoodPart.setSlotType(UpgradeSlotType.HOOD_SLOT);
        this.frameHoodPart.setEditable(false);
        this.frameTrunkPart = UpgradeFrame.newInstance();
        this.frameTrunkPart.setSlotType(UpgradeSlotType.TRUNK_SLOT);
        this.frameTrunkPart.setEditable(false);
        this.frameRoofPart = UpgradeFrame.newInstance();
        this.frameRoofPart.setSlotType(UpgradeSlotType.ROOF_SLOT);
        this.frameRoofPart.setEditable(false);
        this.frameWheelPart = UpgradeFrame.newInstance();
        this.frameWheelPart.setSlotType(UpgradeSlotType.WHEEL_SLOT);
        this.frameWheelPart.setEditable(false);
        this.frameFrontWheelPart = UpgradeFrame.newInstance();
        this.frameFrontWheelPart.setSlotType(UpgradeSlotType.FRONT_WHEEL_SLOT);
        this.frameFrontWheelPart.setEditable(false);
        this.frameFramePart = UpgradeFrame.newInstance();
        this.frameFramePart.setSlotType(UpgradeSlotType.FRAME_SLOT);
        this.frameFramePart.setEditable(false);
        this.frameFrontBumper = UpgradeFrame.newInstance();
        this.frameFrontBumper.setSlotType(UpgradeSlotType.FRONT_BUMPER_SLOT);
        this.frameFrontBumper.setEditable(false);
        this.frameRearBumper = UpgradeFrame.newInstance();
        this.frameRearBumper.setSlotType(UpgradeSlotType.REAR_BUMPER_SLOT);
        this.frameRearBumper.setEditable(false);
        this.frameCenterBumper = UpgradeFrame.newInstance();
        this.frameCenterBumper.setSlotType(UpgradeSlotType.CENTER_BUMPER_SLOT);
        this.frameCenterBumper.setEditable(false);
        this.frameSpoiler = UpgradeFrame.newInstance();
        this.frameSpoiler.setSlotType(UpgradeSlotType.SPOILER_SLOT);
        this.frameSpoiler.setEditable(false);
        this.frameHeadlight = UpgradeFrame.newInstance();
        this.frameHeadlight.setSlotType(UpgradeSlotType.HEADLIGHT_SLOT);
        this.frameHeadlight.setEditable(false);
        this.frameNeon = UpgradeFrame.newInstance();
        this.frameNeon.setSlotType(UpgradeSlotType.NEON_SLOT);
        this.frameNeon.setEditable(false);
        this.frameNeonDisk = UpgradeFrame.newInstance();
        this.frameNeonDisk.setSlotType(UpgradeSlotType.NEON_DISK_SLOT);
        this.frameNeonDisk.setEditable(false);
        this.frames = new Array<>();
        this.frames.add(this.frameHoodPart);
        this.frames.add(this.frameTrunkPart);
        this.frames.add(this.frameRoofPart);
        this.frames.add(this.frameWheelPart);
        this.frames.add(this.frameFrontWheelPart);
        this.frames.add(this.frameFramePart);
        this.frames.add(this.frameFrontBumper);
        this.frames.add(this.frameRearBumper);
        this.frames.add(this.frameCenterBumper);
        this.frames.add(this.frameSpoiler);
        this.frames.add(this.frameHeadlight);
        this.frames.add(this.frameNeon);
        this.frames.add(this.frameNeonDisk);
        this.tableLeft = new Table();
        this.tableLeft.defaults().pad(24.0f);
        this.tableLeft.add(this.frameHoodPart).row();
        this.tableLeft.add(this.frameTrunkPart).row();
        this.tableLeft.pack();
        addActor(this.tableLeft);
        this.tableRight = new Table();
        this.tableRight.defaults().pad(24.0f);
        this.tableRight.add(this.frameFrontBumper).row();
        this.tableRight.add(this.frameRearBumper).row();
        this.tableRight.add(this.frameCenterBumper);
        this.tableRight.pack();
        addActor(this.tableRight);
        this.tableTop = new Table();
        this.tableTop.defaults().pad(24.0f);
        this.tableTop.add(this.frameRoofPart);
        this.tableTop.add(this.frameWheelPart);
        this.tableTop.add(this.frameFrontWheelPart);
        this.tableTop.add(this.frameFramePart);
        this.tableTop.pack();
        addActor(this.tableTop);
        this.tableBottom = new Table();
        this.tableBottom.defaults().pad(24.0f);
        this.tableBottom.add(this.frameSpoiler);
        this.tableBottom.add(this.frameHeadlight);
        this.tableBottom.add(this.frameNeon);
        this.tableBottom.pack();
        addActor(this.tableBottom);
        addListeners();
    }

    private void addListeners() {
        for (UpgradeFrame<?> upgradeFrame : this.frames) {
            upgradeFrame.setClickable(true);
            upgradeFrame.setClickListener(new FrameBase.FrameClickListener() { // from class: mobi.sr.game.ui.menu.garage.UpgradeBodyMenu.1
                @Override // mobi.sr.game.ui.frame.FrameBase.FrameClickListener
                public void clicked(FrameBase sender) {
                    if (UpgradeBodyMenu.this.listener != null) {
                        UpgradeBodyMenu.this.listener.upgradeClicked(((UpgradeFrame) sender).getSlotType());
                    }
                }
            });
        }
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void show(CompleteHandler handler) {
        updateWidget();
        super.show(handler);
        float width = getWidth();
        float height = getHeight();
        this.tableLeft.setPosition(-this.tableLeft.getWidth(), (height - this.tableLeft.getHeight()) * 0.5f);
        this.tableRight.setPosition(width, (height - this.tableRight.getHeight()) * 0.5f);
        this.tableTop.setPosition((width - this.tableTop.getWidth()) * 0.5f, height);
        this.tableBottom.setPosition((width - this.tableBottom.getWidth()) * 0.5f, -this.tableBottom.getHeight());
        this.tableLeft.addAction(moveToAction(24.0f, (height - this.tableLeft.getHeight()) * 0.5f));
        this.tableRight.addAction(moveToAction((width - this.tableRight.getWidth()) - 24.0f, (height - this.tableRight.getHeight()) * 0.5f));
        this.tableTop.addAction(moveToAction((width - this.tableTop.getWidth()) * 0.5f, (height - this.tableTop.getHeight()) - 24.0f));
        this.tableBottom.addAction(moveToAction((width - this.tableBottom.getWidth()) * 0.5f, 24.0f));
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void hide(CompleteHandler handler) {
        super.hide(handler);
        float width = getWidth();
        float height = getHeight();
        this.tableLeft.addAction(moveToAction(-this.tableLeft.getWidth(), (height - this.tableLeft.getHeight()) * 0.5f));
        this.tableRight.addAction(moveToAction(width, (height - this.tableRight.getHeight()) * 0.5f));
        this.tableTop.addAction(moveToAction((width - this.tableTop.getWidth()) * 0.5f, height));
        this.tableBottom.addAction(moveToAction((width - this.tableBottom.getWidth()) * 0.5f, -this.tableBottom.getHeight()));
    }

    @Override // mobi.sr.game.ui.base.Container, mobi.sr.game.ui.base.IUpdatableWidget
    public void updateWidget() {
        UserCar userCar = SRGame.getInstance().getUser().getGarage().getCurrentCar();
        for (UpgradeFrame<?> upgradeFrame : this.frames) {
            UpgradeSlotType slotType = upgradeFrame.getSlotType();
            UpgradeSlot<?> upgradeSlot = userCar.getUpgradeSlot(slotType);
            if (upgradeSlot.isEmpty()) {
                upgradeFrame.setUpgradeWidget(null);
            } else {
                UpgradeWidget<?> upgradeWidget = UpgradeWidget.newInstance(upgradeSlot.getUpgrade());
                upgradeFrame.setUpgradeWidget(upgradeWidget);
            }
        }
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public float getBorderLeft() {
        return this.tableLeft.getWidth() + 24.0f;
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public float getBorderRight() {
        return (getWidth() - this.tableRight.getWidth()) - 24.0f;
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public float getBorderBottom() {
        return this.tableBottom.getHeight() + 24.0f;
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public float getBorderTop() {
        return (getHeight() - this.tableTop.getHeight()) - 24.0f;
    }

    @Override // mobi.sr.game.utils.observer.IObserver
    public void onEvent(Object sender, int event, Object... objects) {
        if (sender instanceof User) {
            updateWidget();
        }
    }

    public void setListener(UpgradeBodyMenuListener listener) {
        super.setListener((MenuBase.MenuBaseListener) listener);
        this.listener = listener;
    }
}
