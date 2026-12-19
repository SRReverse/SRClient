package mobi.sr.game.ui.menu.engine;

import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import mobi.sr.game.SRGame;
import mobi.sr.game.res.SRSounds;
import mobi.sr.game.stages.GameStage;
import mobi.sr.game.ui.UpgradeWidget;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.frame.UpgradeFrame;
import mobi.sr.game.ui.garage.EngineUpgradeWidget;
import mobi.sr.game.ui.menu.MenuBase;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.car.ACar;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.base.BaseCamshaft;
import mobi.sr.logic.car.base.BaseDifferential;
import mobi.sr.logic.car.base.BaseECU;
import mobi.sr.logic.car.base.BaseTimingGear;
import mobi.sr.logic.car.base.BaseTransmission;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes.dex */
@Deprecated
public class UpgradeEngineMenu extends MenuBase implements IObserver {
    private DynoButton dynoButton;
    private EngineUpgradeWidget engineUpgradeCamshaft;
    private EngineUpgradeWidget engineUpgradeCandle;
    private EngineUpgradeWidget engineUpgradeCylinderHead;
    private EngineUpgradeWidget engineUpgradeExhaust;
    private EngineUpgradeWidget engineUpgradeFuelPump;
    private EngineUpgradeWidget engineUpgradeGears;
    private EngineUpgradeWidget engineUpgradePiston;
    private EngineUpgradeWidget engineUpgradeRod;
    private final EngineUpgradeWidget.EngineUpgradeWidgetListener engineUpgradeWidgetListener;
    private UpgradeFrame<BaseCamshaft> frameCamshaft;
    private UpgradeFrame<BaseDifferential> frameDifferential;
    private UpgradeFrame<BaseECU> frameEcu;
    private UpgradeFrame<BaseTimingGear> frameTimingGear;
    private UpgradeFrame<BaseTransmission> frameTransmission;
    private UpgradeEngineMenuListener listener;
    private Sound soundClick;
    private Table tableBottom;
    private Table tableLeft;
    private Table tableRight;
    private Table tableTop;

    /* JADX INFO: loaded from: classes3.dex */
    public interface UpgradeEngineMenuListener extends MenuBase.MenuBaseListener {
        void dynoButtonClicked();

        void upgradeCamshaftClicked();

        void upgradeDifferentialClicked();

        void upgradeEcuClicked();

        void upgradeEngineClicked(ACar.EngineUpgradeType engineUpgradeType);

        void upgradeTimingGearClicked();

        void upgradeTransmissionClicked();
    }

    public UpgradeEngineMenu(GameStage stage) {
        super(stage, true);
        this.engineUpgradeWidgetListener = new EngineUpgradeWidget.EngineUpgradeWidgetListener() { // from class: mobi.sr.game.ui.menu.engine.UpgradeEngineMenu.1
            @Override // mobi.sr.game.ui.garage.EngineUpgradeWidget.EngineUpgradeWidgetListener
            public void clicked(EngineUpgradeWidget sender) {
                if (UpgradeEngineMenu.this.listener != null) {
                    UpgradeEngineMenu.this.listener.upgradeEngineClicked(sender.getType());
                }
            }
        };
        this.soundClick = SRGame.getInstance().getSound(SRSounds.BUTTON_CLICK);
        this.engineUpgradeGears = EngineUpgradeWidget.newInstance(ACar.EngineUpgradeType.GEARS);
        this.engineUpgradeExhaust = EngineUpgradeWidget.newInstance(ACar.EngineUpgradeType.EXHAUST);
        this.engineUpgradeCandle = EngineUpgradeWidget.newInstance(ACar.EngineUpgradeType.CANDLE);
        this.engineUpgradePiston = EngineUpgradeWidget.newInstance(ACar.EngineUpgradeType.PISTON);
        this.engineUpgradeRod = EngineUpgradeWidget.newInstance(ACar.EngineUpgradeType.ROD);
        this.engineUpgradeCylinderHead = EngineUpgradeWidget.newInstance(ACar.EngineUpgradeType.CYLINDER_HEAD);
        this.engineUpgradeCamshaft = EngineUpgradeWidget.newInstance(ACar.EngineUpgradeType.CAMSHAFT);
        this.engineUpgradeFuelPump = EngineUpgradeWidget.newInstance(ACar.EngineUpgradeType.FUEL_PUMP);
        this.tableLeft = new Table();
        this.tableLeft.defaults();
        Table t = this.tableLeft;
        t.add(this.engineUpgradeGears);
        t.add(this.engineUpgradeExhaust).row();
        t.add(this.engineUpgradeCandle);
        t.add(this.engineUpgradePiston);
        t.pack();
        addActor(this.tableLeft);
        this.tableRight = new Table();
        this.tableRight.defaults();
        Table t2 = this.tableRight;
        t2.add(this.engineUpgradeRod);
        t2.add(this.engineUpgradeCylinderHead).row();
        t2.add(this.engineUpgradeCamshaft);
        t2.add(this.engineUpgradeFuelPump);
        t2.pack();
        addActor(this.tableRight);
        this.frameTransmission = UpgradeFrame.newInstance();
        this.frameTransmission.setSlotType(UpgradeSlotType.TRANSMISSION_SLOT);
        this.frameTransmission.setEditable(false);
        this.frameDifferential = UpgradeFrame.newInstance();
        this.frameDifferential.setSlotType(UpgradeSlotType.DIFFERENTIAL_SLOT);
        this.frameDifferential.setEditable(false);
        this.frameEcu = UpgradeFrame.newInstance();
        this.frameEcu.setSlotType(UpgradeSlotType.ECU_SLOT);
        this.frameEcu.setEditable(false);
        this.frameCamshaft = UpgradeFrame.newInstance();
        this.frameCamshaft.setSlotType(UpgradeSlotType.CAMSHAFT_SLOT);
        this.frameCamshaft.setEditable(false);
        this.frameTimingGear = UpgradeFrame.newInstance();
        this.frameTimingGear.setSlotType(UpgradeSlotType.TIMING_GEAR_SLOT);
        this.frameTimingGear.setEditable(false);
        this.tableBottom = new Table();
        this.tableBottom.add(this.frameTransmission);
        this.tableBottom.add(this.frameDifferential);
        this.tableBottom.pack();
        addActor(this.tableBottom);
        this.tableTop = new Table();
        this.tableTop.add(this.frameEcu);
        this.tableTop.add(this.frameCamshaft);
        this.tableTop.add(this.frameTimingGear);
        this.tableTop.pack();
        addActor(this.tableTop);
        this.dynoButton = DynoButton.newInstance();
        addActor(this.dynoButton);
        addListeners();
    }

    private void addListeners() {
        this.engineUpgradeGears.setListener(this.engineUpgradeWidgetListener);
        this.engineUpgradeExhaust.setListener(this.engineUpgradeWidgetListener);
        this.engineUpgradeCandle.setListener(this.engineUpgradeWidgetListener);
        this.engineUpgradePiston.setListener(this.engineUpgradeWidgetListener);
        this.engineUpgradeRod.setListener(this.engineUpgradeWidgetListener);
        this.engineUpgradeCylinderHead.setListener(this.engineUpgradeWidgetListener);
        this.engineUpgradeCamshaft.setListener(this.engineUpgradeWidgetListener);
        this.engineUpgradeFuelPump.setListener(this.engineUpgradeWidgetListener);
        this.frameTransmission.addListener(new ClickListener() { // from class: mobi.sr.game.ui.menu.engine.UpgradeEngineMenu.2
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
            public void clicked(InputEvent event, float x, float y) {
                super.clicked(event, x, y);
                if (UpgradeEngineMenu.this.soundClick != null) {
                    UpgradeEngineMenu.this.soundClick.play();
                }
                if (UpgradeEngineMenu.this.listener != null) {
                    UpgradeEngineMenu.this.listener.upgradeTransmissionClicked();
                }
            }
        });
        this.frameDifferential.addListener(new ClickListener() { // from class: mobi.sr.game.ui.menu.engine.UpgradeEngineMenu.3
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
            public void clicked(InputEvent event, float x, float y) {
                super.clicked(event, x, y);
                if (UpgradeEngineMenu.this.soundClick != null) {
                    UpgradeEngineMenu.this.soundClick.play();
                }
                if (UpgradeEngineMenu.this.listener != null) {
                    UpgradeEngineMenu.this.listener.upgradeDifferentialClicked();
                }
            }
        });
        this.frameEcu.addListener(new ClickListener() { // from class: mobi.sr.game.ui.menu.engine.UpgradeEngineMenu.4
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
            public void clicked(InputEvent event, float x, float y) {
                super.clicked(event, x, y);
                if (UpgradeEngineMenu.this.soundClick != null) {
                    UpgradeEngineMenu.this.soundClick.play();
                }
                if (UpgradeEngineMenu.this.listener != null) {
                    UpgradeEngineMenu.this.listener.upgradeEcuClicked();
                }
            }
        });
        this.frameCamshaft.addListener(new ClickListener() { // from class: mobi.sr.game.ui.menu.engine.UpgradeEngineMenu.5
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
            public void clicked(InputEvent event, float x, float y) {
                super.clicked(event, x, y);
                if (UpgradeEngineMenu.this.soundClick != null) {
                    UpgradeEngineMenu.this.soundClick.play();
                }
                if (UpgradeEngineMenu.this.listener != null) {
                    UpgradeEngineMenu.this.listener.upgradeCamshaftClicked();
                }
            }
        });
        this.frameTimingGear.addListener(new ClickListener() { // from class: mobi.sr.game.ui.menu.engine.UpgradeEngineMenu.6
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
            public void clicked(InputEvent event, float x, float y) {
                super.clicked(event, x, y);
                if (UpgradeEngineMenu.this.soundClick != null) {
                    UpgradeEngineMenu.this.soundClick.play();
                }
                if (UpgradeEngineMenu.this.listener != null) {
                    UpgradeEngineMenu.this.listener.upgradeTimingGearClicked();
                }
            }
        });
        this.dynoButton.setListener(new DynoButton.DynoButtonListener() { // from class: mobi.sr.game.ui.menu.engine.UpgradeEngineMenu.7
            @Override // mobi.sr.game.ui.base.buttons.SRRoundButton.RoundButtonListener
            public void clicked() {
                if (UpgradeEngineMenu.this.listener != null) {
                    UpgradeEngineMenu.this.listener.dynoButtonClicked();
                }
            }
        });
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        this.dynoButton.setPosition((getWidth() * 0.5f) - (this.dynoButton.getWidth() * 0.5f), (getHeight() * 0.5f) - (this.dynoButton.getHeight() * 0.5f));
    }

    public void update(User user) {
        UserCar userCar = user.getGarage().getCurrentCar();
        this.engineUpgradeGears.update(userCar);
        this.engineUpgradeExhaust.update(userCar);
        this.engineUpgradeCandle.update(userCar);
        this.engineUpgradePiston.update(userCar);
        this.engineUpgradeRod.update(userCar);
        this.engineUpgradeCylinderHead.update(userCar);
        this.engineUpgradeCamshaft.update(userCar);
        this.engineUpgradeFuelPump.update(userCar);
        if (userCar.getTransmissionSlot().isEmpty()) {
            this.frameTransmission.setUpgradeWidget(null);
        } else {
            this.frameTransmission.setUpgradeWidget(UpgradeWidget.newInstance(userCar.getTransmissionSlot().getUpgrade()));
        }
        if (userCar.getDifferentialSlot().isEmpty()) {
            this.frameDifferential.setUpgradeWidget(null);
        } else {
            this.frameDifferential.setUpgradeWidget(UpgradeWidget.newInstance(userCar.getDifferentialSlot().getUpgrade()));
        }
        if (userCar.getEcuSlot().isEmpty()) {
            this.frameEcu.setUpgradeWidget(null);
        } else {
            this.frameEcu.setUpgradeWidget(UpgradeWidget.newInstance(userCar.getEcuSlot().getUpgrade()));
        }
        if (userCar.getCamshaftSlot().isEmpty()) {
            this.frameCamshaft.setUpgradeWidget(null);
        } else {
            this.frameCamshaft.setUpgradeWidget(UpgradeWidget.newInstance(userCar.getCamshaftSlot().getUpgrade()));
        }
        if (userCar.getTimingGearSlot().isEmpty()) {
            this.frameTimingGear.setUpgradeWidget(null);
        } else {
            this.frameTimingGear.setUpgradeWidget(UpgradeWidget.newInstance(userCar.getTimingGearSlot().getUpgrade()));
        }
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void show(CompleteHandler handler) {
        update(SRGame.getInstance().getUser());
        super.show(handler);
        float width = getWidth();
        float height = getHeight();
        this.tableTop.setPosition((width - this.tableTop.getWidth()) * 0.5f, height);
        this.tableBottom.setPosition((width - this.tableBottom.getWidth()) * 0.5f, -this.tableBottom.getHeight());
        this.tableLeft.setPosition(-this.tableLeft.getWidth(), (height - this.tableLeft.getHeight()) * 0.5f);
        this.tableRight.setPosition(width, (height - this.tableRight.getHeight()) * 0.5f);
        this.tableTop.addAction(moveToAction((width - this.tableTop.getWidth()) * 0.5f, getButtonBack().getTop() - this.tableTop.getHeight()));
        this.tableBottom.addAction(moveToAction((width - this.tableBottom.getWidth()) * 0.5f, height - getButtonBack().getTop()));
        this.tableLeft.addAction(moveToAction(16.0f, (height - this.tableLeft.getHeight()) * 0.5f));
        this.tableRight.addAction(moveToAction((width - this.tableRight.getWidth()) - 16.0f, (height - this.tableRight.getHeight()) * 0.5f));
        this.dynoButton.show();
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void hide(CompleteHandler handler) {
        super.hide(handler);
        float width = getWidth();
        float height = getHeight();
        this.tableTop.addAction(moveToAction((width - this.tableTop.getWidth()) * 0.5f, height));
        this.tableBottom.addAction(moveToAction((width - this.tableBottom.getWidth()) * 0.5f, -this.tableBottom.getHeight()));
        this.tableLeft.addAction(moveToAction(-this.tableLeft.getWidth(), (height - this.tableLeft.getHeight()) * 0.5f));
        this.tableRight.addAction(moveToAction(width, (height - this.tableRight.getHeight()) * 0.5f));
        this.dynoButton.hide();
    }

    @Override // mobi.sr.game.utils.observer.IObserver
    public void onEvent(Object object, int event, Object... params) {
        if (isVisible() && (object instanceof User)) {
            User user = (User) object;
            update(user);
        }
    }

    public void setListener(UpgradeEngineMenuListener listener) {
        super.setListener((MenuBase.MenuBaseListener) listener);
        this.listener = listener;
    }
}
