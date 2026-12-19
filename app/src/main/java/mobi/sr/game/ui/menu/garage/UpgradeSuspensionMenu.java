package mobi.sr.game.ui.menu.garage;

import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Array;
import mobi.sr.game.SRGame;
import mobi.sr.game.res.SRSounds;
import mobi.sr.game.stages.GameStage;
import mobi.sr.game.ui.UpgradeWidget;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.base.SRScrollPane;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.ui.frame.FrameBase;
import mobi.sr.game.ui.frame.UpgradeFrame;
import mobi.sr.game.ui.menu.MenuBase;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.base.BaseBrake;
import mobi.sr.logic.car.base.BaseBrakePad;
import mobi.sr.logic.car.base.BaseDisk;
import mobi.sr.logic.car.base.BasePneumo;
import mobi.sr.logic.car.base.BaseSpring;
import mobi.sr.logic.car.base.BaseSuspension;
import mobi.sr.logic.car.base.BaseTires;
import mobi.sr.logic.car.upgrades.UpgradeSlot;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;

/* JADX INFO: loaded from: classes3.dex */
public class UpgradeSuspensionMenu extends MenuBase {
    private SRTextButton buttonTuning;
    private Array<UpgradeFrame<?>> frames;
    private UpgradeSuspensionMenuListener listener;
    private SRScrollPane paneLeft;
    private SRScrollPane paneRight;
    private UpgradeFrame<BaseDisk> slotDisk;
    private UpgradeFrame<BaseBrake> slotFrontBrake;
    private UpgradeFrame<BaseBrakePad> slotFrontBrakePad;
    private UpgradeFrame<BaseDisk> slotFrontDisk;
    private UpgradeFrame<BaseSpring> slotFrontSpring;
    private UpgradeFrame<BaseSuspension> slotFrontSuspension;
    private UpgradeFrame<BaseTires> slotFrontTires;
    private UpgradeFrame<BasePneumo> slotPneumo;
    private UpgradeFrame<BaseBrake> slotRearBrake;
    private UpgradeFrame<BaseBrakePad> slotRearBrakePad;
    private UpgradeFrame<BaseSpring> slotRearSpring;
    private UpgradeFrame<BaseSuspension> slotRearSuspension;
    private UpgradeFrame<BaseTires> slotTires;
    private Sound soundClick;
    private Table tableBottom;
    private Table tableLeft;
    private Table tableRight;

    public interface UpgradeSuspensionMenuListener extends MenuBase.MenuBaseListener {
        void tuningClicked();

        void upgradeClicked(UpgradeSlotType upgradeSlotType);
    }

    public UpgradeSuspensionMenu(GameStage stage) {
        super(stage, false);
        this.soundClick = SRGame.getInstance().getSound(SRSounds.BUTTON_CLICK);
        this.buttonTuning = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, SRGame.getInstance().getString("L_UPGRADE_SUSPENSION_MENU_TUNING", new Object[0]), 24.0f);
        addActor(this.buttonTuning);
        this.tableLeft = new Table();
        this.paneLeft = new SRScrollPane(this.tableLeft);
        addActor(this.paneLeft);
        this.tableRight = new Table();
        this.paneRight = new SRScrollPane(this.tableRight);
        addActor(this.paneRight);
        this.slotDisk = UpgradeFrame.newInstance();
        this.slotDisk.setSlotType(UpgradeSlotType.DISK_SLOT);
        this.slotDisk.setEditable(false);
        this.slotTires = UpgradeFrame.newInstance();
        this.slotTires.setSlotType(UpgradeSlotType.TIRES_SLOT);
        this.slotTires.setEditable(false);
        this.slotRearBrakePad = UpgradeFrame.newInstance();
        this.slotRearBrakePad.setSlotType(UpgradeSlotType.REAR_BRAKE_PAD_SLOT);
        this.slotRearBrakePad.setEditable(false);
        this.slotRearSpring = UpgradeFrame.newInstance();
        this.slotRearSpring.setSlotType(UpgradeSlotType.REAR_SPRING_SLOT);
        this.slotRearSpring.setEditable(false);
        this.slotRearBrake = UpgradeFrame.newInstance();
        this.slotRearBrake.setSlotType(UpgradeSlotType.REAR_BRAKE_SLOT);
        this.slotRearBrake.setEditable(false);
        this.slotRearSuspension = UpgradeFrame.newInstance();
        this.slotRearSuspension.setSlotType(UpgradeSlotType.REAR_SUSPENSION_SLOT);
        this.slotRearSuspension.setEditable(false);
        this.slotFrontDisk = UpgradeFrame.newInstance();
        this.slotFrontDisk.setSlotType(UpgradeSlotType.FRONT_DISK_SLOT);
        this.slotFrontDisk.setEditable(false);
        this.slotFrontTires = UpgradeFrame.newInstance();
        this.slotFrontTires.setSlotType(UpgradeSlotType.FRONT_TIRES_SLOT);
        this.slotFrontTires.setEditable(false);
        this.slotFrontBrakePad = UpgradeFrame.newInstance();
        this.slotFrontBrakePad.setSlotType(UpgradeSlotType.FRONT_BRAKE_PAD_SLOT);
        this.slotFrontBrakePad.setEditable(false);
        this.slotFrontSpring = UpgradeFrame.newInstance();
        this.slotFrontSpring.setSlotType(UpgradeSlotType.FRONT_SPRING_SLOT);
        this.slotFrontSpring.setEditable(false);
        this.slotFrontBrake = UpgradeFrame.newInstance();
        this.slotFrontBrake.setSlotType(UpgradeSlotType.FRONT_BRAKE_SLOT);
        this.slotFrontBrake.setEditable(false);
        this.slotFrontSuspension = UpgradeFrame.newInstance();
        this.slotFrontSuspension.setSlotType(UpgradeSlotType.FRONT_SUSPENSION_SLOT);
        this.slotFrontSuspension.setEditable(false);
        this.slotPneumo = UpgradeFrame.newInstance();
        this.slotPneumo.setSlotType(UpgradeSlotType.PNEUMO_SLOT);
        this.slotPneumo.setEditable(false);
        this.frames = new Array<>();
        this.frames.add(this.slotDisk);
        this.frames.add(this.slotTires);
        this.frames.add(this.slotRearBrakePad);
        this.frames.add(this.slotRearSpring);
        this.frames.add(this.slotRearBrake);
        this.frames.add(this.slotRearSuspension);
        this.frames.add(this.slotPneumo);
        this.frames.add(this.slotFrontDisk);
        this.frames.add(this.slotFrontTires);
        this.frames.add(this.slotFrontBrakePad);
        this.frames.add(this.slotFrontSpring);
        this.frames.add(this.slotFrontBrake);
        this.frames.add(this.slotFrontSuspension);
        Table t = this.tableRight;
        t.defaults().pad(0.0f);
        t.bottom();
        t.add(this.slotFrontDisk);
        t.add(this.slotFrontTires).row();
        t.add(this.slotFrontBrakePad);
        t.add(this.slotFrontSpring).row();
        t.add(this.slotFrontBrake);
        t.add(this.slotFrontSuspension).row();
        t.pack();
        Table t2 = this.tableLeft;
        t2.defaults().pad(0.0f);
        t2.bottom();
        t2.add(this.slotDisk);
        t2.add(this.slotTires).row();
        t2.add(this.slotRearBrakePad);
        t2.add(this.slotRearSpring).row();
        t2.add(this.slotRearBrake);
        t2.add(this.slotRearSuspension).row();
        t2.pack();
        this.tableBottom = new Table();
        this.tableBottom.add(this.slotPneumo);
        this.tableBottom.pack();
        addActor(this.tableBottom);
        addListeners();
    }

    private void addListeners() {
        this.buttonTuning.addListener(new ClickListener() { // from class: mobi.sr.game.ui.menu.garage.UpgradeSuspensionMenu.1
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
            public void clicked(InputEvent event, float x, float y) {
                super.clicked(event, x, y);
                if (UpgradeSuspensionMenu.this.soundClick != null) {
                    UpgradeSuspensionMenu.this.soundClick.play();
                }
                if (UpgradeSuspensionMenu.this.listener != null) {
                    UpgradeSuspensionMenu.this.listener.tuningClicked();
                }
            }
        });
        for (UpgradeFrame<?> upgradeFrame : this.frames) {
            upgradeFrame.setClickable(true);
            upgradeFrame.setClickListener(new FrameBase.FrameClickListener() { // from class: mobi.sr.game.ui.menu.garage.UpgradeSuspensionMenu.2
                @Override // mobi.sr.game.ui.frame.FrameBase.FrameClickListener
                public void clicked(FrameBase sender) {
                    if (UpgradeSuspensionMenu.this.listener != null) {
                        UpgradeSuspensionMenu.this.listener.upgradeClicked(((UpgradeFrame) sender).getSlotType());
                    }
                }
            });
        }
    }

    public void init() {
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

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        float height = getHeight();
        this.paneLeft.setSize(this.tableLeft.getPrefWidth(), height - 180.0f);
        this.paneRight.setSize(this.tableRight.getPrefWidth(), height - 180.0f);
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void show(CompleteHandler handler) {
        super.show(handler);
        float width = getWidth();
        float posY = getHeight() - 150.0f;
        this.buttonTuning.setPosition(width, posY);
        this.paneLeft.setPosition(-this.paneLeft.getWidth(), 0.0f);
        this.paneRight.setPosition(width, 0.0f);
        this.buttonTuning.addAction(Actions.moveTo((width - this.buttonTuning.getWidth()) - 4.0f, posY, 0.2f, VISIBLE_INTERPOLATION));
        this.paneLeft.addAction(Actions.moveTo(0.0f, 0.0f, 0.2f, VISIBLE_INTERPOLATION));
        this.paneRight.addAction(Actions.moveTo(width - this.paneRight.getWidth(), 0.0f, 0.2f, VISIBLE_INTERPOLATION));
        this.tableBottom.setPosition((width - this.tableBottom.getWidth()) * 0.5f, -this.tableBottom.getHeight());
        this.tableBottom.addAction(moveToAction((width - this.tableBottom.getWidth()) * 0.5f, 0.0f));
        init();
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void hide(CompleteHandler handler) {
        super.hide(handler);
        float width = getWidth();
        float posY = getHeight() - 150.0f;
        this.buttonTuning.addAction(Actions.moveTo(width, posY, 0.2f, VISIBLE_INTERPOLATION));
        this.paneLeft.addAction(Actions.moveTo(-this.paneLeft.getWidth(), 0.0f, 0.2f, VISIBLE_INTERPOLATION));
        this.paneRight.addAction(Actions.moveTo(width, 0.0f, 0.2f, VISIBLE_INTERPOLATION));
        this.tableBottom.addAction(moveToAction((width - this.tableBottom.getWidth()) * 0.5f, -this.tableBottom.getHeight()));
    }

    public void setListener(UpgradeSuspensionMenuListener listener) {
        super.setListener((MenuBase.MenuBaseListener) listener);
        this.listener = listener;
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public float getBorderLeft() {
        return this.tableLeft.getWidth() * 0.5f;
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public float getBorderRight() {
        return getWidth() - (this.tableRight.getWidth() * 0.5f);
    }
}
