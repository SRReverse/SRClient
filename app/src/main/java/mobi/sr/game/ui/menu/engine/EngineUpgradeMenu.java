package mobi.sr.game.ui.menu.engine;

import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import mobi.sr.game.SRGame;
import mobi.sr.game.res.SRSounds;
import mobi.sr.game.stages.GameStage;
import mobi.sr.game.ui.UpgradeWidget;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.effects.FlashAnimation;
import mobi.sr.game.ui.frame.UpgradeFrame;
import mobi.sr.game.ui.menu.MenuBase;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.car.ACar;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.base.BaseDifferential;
import mobi.sr.logic.car.base.BaseTransmission;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.car.upgrades.UpgradeType;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class EngineUpgradeMenu extends MenuBase implements IObserver {
    private Image bottomBackground;
    private UpgradeFrame<BaseDifferential> frameDifferential;
    private UpgradeFrame<BaseTransmission> frameTransmission;
    private Listener listener;
    private Sound soundClick;
    private Image topBackground;
    private EngineUgradeWidget upgradeCamshaft;
    private EngineUgradeWidget upgradeCandle;
    private EngineUgradeWidget upgradeCylinderHead;
    private EngineUgradeWidget upgradeExhaust;
    private EngineUgradeWidget upgradeFuelPump;
    private EngineUgradeWidget upgradeGear;
    private EngineUgradeWidget upgradePiston;
    private EngineUgradeWidget upgradeRod;
    private final EngineUgradeWidget.Listener widgetListener;

    public interface Listener extends MenuBase.MenuBaseListener {
        void upgradeCamshaftClicked();

        void upgradeDifferentialClicked();

        void upgradeEcuClicked();

        void upgradeEngineClicked(ACar.EngineUpgradeType engineUpgradeType);

        void upgradeTimingGearClicked();

        void upgradeTransmissionClicked();
    }

    /* JADX INFO: renamed from: mobi.sr.game.ui.menu.engine.EngineUpgradeMenu$4, reason: invalid class name */
    static /* synthetic */ class AnonymousClass4 {
        static final /* synthetic */ int[] $SwitchMap$mobi$sr$logic$car$upgrades$UpgradeType = new int[UpgradeType.values().length];

        static {
            try {
                $SwitchMap$mobi$sr$logic$car$upgrades$UpgradeType[UpgradeType.ECU.ordinal()] = 1;
            } catch (NoSuchFieldError e) {
            }
            try {
                $SwitchMap$mobi$sr$logic$car$upgrades$UpgradeType[UpgradeType.TIMING_GEAR.ordinal()] = 2;
            } catch (NoSuchFieldError e2) {
            }
            try {
                $SwitchMap$mobi$sr$logic$car$upgrades$UpgradeType[UpgradeType.CAMSHAFTS.ordinal()] = 3;
            } catch (NoSuchFieldError e3) {
            }
        }
    }

    public EngineUpgradeMenu(GameStage stage) {
        super(stage, false);
        this.widgetListener = new EngineUgradeWidget.Listener() { // from class: mobi.sr.game.ui.menu.engine.EngineUpgradeMenu.1
            @Override // mobi.sr.game.ui.menu.engine.EngineUgradeWidget.Listener
            public void clicked(EngineUgradeWidget sender) {
                if (EngineUpgradeMenu.this.listener != null) {
                    if (sender.isFlareEffect()) {
                        FlashAnimation flashAnimation = FlashAnimation.newInstance();
                        flashAnimation.setSize(sender.getWidth(), sender.getHeight());
                        Vector2 vector = new Vector2();
                        vector.x = sender.getWidth() * 0.5f;
                        vector.y = sender.getHeight() * 0.5f;
                        Vector2 coord = sender.localToStageCoordinates(vector);
                        flashAnimation.setPosition(coord.x, coord.y, 1);
                        flashAnimation.play(null, new Object[0]);
                        EngineUpgradeMenu.this.getStage().addActor(flashAnimation);
                    }
                    EngineUpgradeMenu.this.listener.upgradeEngineClicked(sender.getType());
                }
            }

            @Override // mobi.sr.game.ui.menu.engine.EngineUgradeWidget.Listener
            public void upgradeSlotClicked(EngineUpgradeSlot sender) {
                if (EngineUpgradeMenu.this.listener != null) {
                    UpgradeType type = sender.getSlot().getType();
                    switch (AnonymousClass4.$SwitchMap$mobi$sr$logic$car$upgrades$UpgradeType[type.ordinal()]) {
                        case 1:
                            EngineUpgradeMenu.this.listener.upgradeEcuClicked();
                            break;
                        case 2:
                            EngineUpgradeMenu.this.listener.upgradeTimingGearClicked();
                            break;
                        case 3:
                            EngineUpgradeMenu.this.listener.upgradeCamshaftClicked();
                            break;
                    }
                }
            }
        };
        TextureAtlas base = SRGame.getInstance().getAtlasBase();
        this.soundClick = SRGame.getInstance().getSound(SRSounds.BUTTON_CLICK);
        this.topBackground = new Image(base.findRegion("shading"));
        this.bottomBackground = new Image(base.findRegion("shading"));
        addActor(this.topBackground);
        addActor(this.bottomBackground);
        this.frameTransmission = UpgradeFrame.newInstance();
        this.frameTransmission.setSlotType(UpgradeSlotType.TRANSMISSION_SLOT);
        this.frameTransmission.setEditable(false);
        this.frameDifferential = UpgradeFrame.newInstance();
        this.frameDifferential.setSlotType(UpgradeSlotType.DIFFERENTIAL_SLOT);
        this.frameDifferential.setEditable(false);
        addActor(this.frameTransmission);
        addActor(this.frameDifferential);
        UserCar car = SRGame.getInstance().getUser().getGarage().getCurrentCar();
        this.upgradeGear = new EngineUgradeWidget(ACar.EngineUpgradeType.GEARS, null);
        this.upgradeExhaust = new EngineUgradeWidget(ACar.EngineUpgradeType.EXHAUST, car.getEcuSlot());
        this.upgradeCandle = new EngineUgradeWidget(ACar.EngineUpgradeType.CANDLE, null);
        this.upgradePiston = new EngineUgradeWidget(ACar.EngineUpgradeType.PISTON, null);
        this.upgradeRod = new EngineUgradeWidget(ACar.EngineUpgradeType.ROD, null);
        this.upgradeCylinderHead = new EngineUgradeWidget(ACar.EngineUpgradeType.CYLINDER_HEAD, null);
        this.upgradeCamshaft = new EngineUgradeWidget(ACar.EngineUpgradeType.CAMSHAFT, car.getCamshaftSlot());
        this.upgradeFuelPump = new EngineUgradeWidget(ACar.EngineUpgradeType.FUEL_PUMP, null);
        addActor(this.upgradeGear);
        addActor(this.upgradeExhaust);
        addActor(this.upgradeCandle);
        addActor(this.upgradePiston);
        addActor(this.upgradeRod);
        addActor(this.upgradeCylinderHead);
        addActor(this.upgradeCamshaft);
        addActor(this.upgradeFuelPump);
        addListeners();
    }

    private void addListeners() {
        this.upgradeGear.setListener(this.widgetListener);
        this.upgradeExhaust.setListener(this.widgetListener);
        this.upgradeCandle.setListener(this.widgetListener);
        this.upgradePiston.setListener(this.widgetListener);
        this.upgradeRod.setListener(this.widgetListener);
        this.upgradeCylinderHead.setListener(this.widgetListener);
        this.upgradeCamshaft.setListener(this.widgetListener);
        this.upgradeFuelPump.setListener(this.widgetListener);
        this.frameTransmission.addListener(new ClickListener() { // from class: mobi.sr.game.ui.menu.engine.EngineUpgradeMenu.2
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
            public void clicked(InputEvent event, float x, float y) {
                super.clicked(event, x, y);
                if (EngineUpgradeMenu.this.soundClick != null) {
                    EngineUpgradeMenu.this.soundClick.play();
                }
                if (EngineUpgradeMenu.this.listener != null) {
                    EngineUpgradeMenu.this.listener.upgradeTransmissionClicked();
                }
            }
        });
        this.frameDifferential.addListener(new ClickListener() { // from class: mobi.sr.game.ui.menu.engine.EngineUpgradeMenu.3
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
            public void clicked(InputEvent event, float x, float y) {
                super.clicked(event, x, y);
                if (EngineUpgradeMenu.this.soundClick != null) {
                    EngineUpgradeMenu.this.soundClick.play();
                }
                if (EngineUpgradeMenu.this.listener != null) {
                    EngineUpgradeMenu.this.listener.upgradeDifferentialClicked();
                }
            }
        });
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void show(CompleteHandler handler) {
        update(SRGame.getInstance().getUser(), true);
        super.show(handler);
        float width = getWidth();
        float height = getHeight();
        this.topBackground.setSize(width, 420.0f);
        this.topBackground.setPosition(0.0f, (height - this.topBackground.getHeight()) - (150.0f * 0.5f));
        this.topBackground.setAlpha(0.0f);
        this.topBackground.addAction(Actions.alpha(1.0f, 0.2f));
        this.bottomBackground.setSize(width, 420.0f);
        this.bottomBackground.setPosition(0.0f, 30.0f);
        this.bottomBackground.setAlpha(0.0f);
        this.bottomBackground.addAction(Actions.alpha(1.0f, 0.2f));
        float topCenter = this.topBackground.getY() + (this.topBackground.getHeight() * 0.5f);
        float bottomCenter = this.bottomBackground.getY() + (this.bottomBackground.getHeight() * 0.5f);
        float deltaX = (((width - 50.0f) - this.frameTransmission.getWidth()) * 0.25f) - 20.0f;
        float padX = (50.0f + this.frameTransmission.getWidth()) - this.upgradeGear.getWidth();
        this.frameTransmission.setPosition(-this.frameTransmission.getWidth(), topCenter - (this.frameTransmission.getHeight() * 0.5f));
        this.frameTransmission.addAction(moveToAction(50.0f, this.frameTransmission.getY()));
        this.frameDifferential.setPosition(-this.frameDifferential.getWidth(), bottomCenter - (this.frameDifferential.getHeight() * 0.5f));
        this.frameDifferential.addAction(moveToAction(50.0f, this.frameDifferential.getY()));
        float upgradeTop = topCenter - (this.upgradeGear.getHeight() * 0.5f);
        this.upgradeGear.setPosition(100.0f + width, upgradeTop);
        this.upgradeExhaust.setPosition(100.0f + width, upgradeTop);
        this.upgradeCandle.setPosition(100.0f + width, upgradeTop);
        this.upgradePiston.setPosition(100.0f + width, upgradeTop);
        this.upgradeGear.addAction(moveToAction(padX + deltaX, upgradeTop));
        this.upgradeExhaust.addAction(moveToAction((2.0f * deltaX) + padX, upgradeTop));
        this.upgradeCandle.addAction(moveToAction((3.0f * deltaX) + padX, upgradeTop));
        this.upgradePiston.addAction(moveToAction((4.0f * deltaX) + padX, upgradeTop));
        float upgradeBottom = bottomCenter - (this.upgradeGear.getHeight() * 0.5f);
        this.upgradeRod.setPosition(100.0f + width, upgradeBottom);
        this.upgradeCylinderHead.setPosition(100.0f + width, upgradeBottom);
        this.upgradeCamshaft.setPosition(100.0f + width, upgradeBottom);
        this.upgradeFuelPump.setPosition(100.0f + width, upgradeBottom);
        this.upgradeRod.addAction(moveToAction(padX + deltaX, upgradeBottom));
        this.upgradeCylinderHead.addAction(moveToAction((2.0f * deltaX) + padX, upgradeBottom));
        this.upgradeCamshaft.addAction(moveToAction((3.0f * deltaX) + padX, upgradeBottom));
        this.upgradeFuelPump.addAction(moveToAction((4.0f * deltaX) + padX, upgradeBottom));
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void hide(CompleteHandler handler) {
        super.hide(handler);
        this.topBackground.addAction(Actions.alpha(0.0f, 0.2f));
        this.bottomBackground.addAction(Actions.alpha(0.0f, 0.2f));
        this.frameTransmission.addAction(moveToAction(-this.frameTransmission.getWidth(), this.frameTransmission.getY()));
        this.frameDifferential.addAction(moveToAction(-this.frameDifferential.getWidth(), this.frameDifferential.getY()));
        float width = getWidth();
        this.upgradeGear.addAction(moveToAction(width + 100.0f, this.upgradeGear.getY()));
        this.upgradeExhaust.addAction(moveToAction(width + 100.0f, this.upgradeExhaust.getY()));
        this.upgradeCandle.addAction(moveToAction(width + 100.0f, this.upgradeCandle.getY()));
        this.upgradePiston.addAction(moveToAction(width + 100.0f, this.upgradePiston.getY()));
        this.upgradeRod.addAction(moveToAction(width + 100.0f, this.upgradeRod.getY()));
        this.upgradeCylinderHead.addAction(moveToAction(width + 100.0f, this.upgradeCylinderHead.getY()));
        this.upgradeCamshaft.addAction(moveToAction(width + 100.0f, this.upgradeCamshaft.getY()));
        this.upgradeFuelPump.addAction(moveToAction(width + 100.0f, this.upgradeFuelPump.getY()));
    }

    @Override // mobi.sr.game.utils.observer.IObserver
    public void onEvent(Object sender, int event, Object... objects) {
        if (isVisible() && (sender instanceof User)) {
            User user = (User) sender;
            update(user, false);
        }
    }

    public void update(User user, boolean fast) {
        UserCar userCar = user.getGarage().getCurrentCar();
        this.upgradeGear.update(userCar, fast, null);
        this.upgradeExhaust.update(userCar, fast, userCar.getEcuSlot());
        this.upgradeCandle.update(userCar, fast, null);
        this.upgradePiston.update(userCar, fast, null);
        this.upgradeRod.update(userCar, fast, null);
        this.upgradeCylinderHead.update(userCar, fast, null);
        this.upgradeCamshaft.update(userCar, fast, userCar.getCamshaftSlot());
        this.upgradeFuelPump.update(userCar, fast, null);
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
    }

    public void setListener(Listener listener) {
        super.setListener((MenuBase.MenuBaseListener) listener);
        this.listener = listener;
    }
}
