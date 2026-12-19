package mobi.sr.game.ui.menu.garage;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.ButtonGroup;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import java.util.Iterator;
import mobi.sr.game.SRGame;
import mobi.sr.game.res.SRSounds;
import mobi.sr.game.stages.GameStage;
import mobi.sr.game.ui.PneumoTune;
import mobi.sr.game.ui.SliderBar;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.ui.menu.MenuBase;
import mobi.sr.game.ui.windows.OkWindow;
import mobi.sr.game.ui.windows.OkWindowBase;
import mobi.sr.logic.car.CarSettings;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.car.upgrades.slots.FrontSpringSlot;
import mobi.sr.logic.car.upgrades.slots.FrontSuspensionSlot;
import mobi.sr.logic.car.upgrades.slots.PneumoSlot;
import mobi.sr.logic.car.upgrades.slots.RearSpringSlot;
import mobi.sr.logic.car.upgrades.slots.RearSuspensionSlot;

/* JADX INFO: loaded from: classes3.dex */
public class TuningMenu extends MenuBase {
    private ButtonGroup<SRTextButton> buttonGroupSettings;
    private SRTextButton buttonSave;
    private SRTextButton buttonTest;
    private boolean changed;
    private SliderBar frontSpring;
    private SliderBar frontSuspension;
    private Table frontTune;
    private TuningMenuListener listener;
    private PneumoTune pneumoTune;
    private SliderBar rearSpring;
    private SliderBar rearSuspension;
    private Table rearTune;
    private OkWindow reqUpgradeWindow;
    private Table tableSettings;

    public interface TuningMenuListener extends MenuBase.MenuBaseListener {
        void buyUpgradeClicked(UpgradeSlotType upgradeSlotType);

        void changeFrontSpringSetting(float f);

        void changeFrontSuspensionSetting(float f);

        void changePneumoSetting(float f);

        void changeRearSpringSetting(float f);

        void changeRearSuspensionSetting(float f);

        void loadSetting(int i);

        void restoreSetting(int i);

        void saveSetting(float f, float f2, float f3, float f4, float f5);

        void testClicked();
    }

    public TuningMenu(GameStage stage) {
        super(stage, false);
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        TextureAtlas atlasGarage = SRGame.getInstance().getAtlas("atlas/Garage.pack");
        this.tableSettings = new Table();
        this.tableSettings.defaults().padLeft(4.0f).padRight(4.0f);
        addActor(this.tableSettings);
        this.buttonGroupSettings = new ButtonGroup<>();
        this.buttonGroupSettings.setMaxCheckCount(1);
        this.buttonGroupSettings.setMinCheckCount(1);
        this.buttonSave = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, SRGame.getInstance().getString("L_TUNING_MENU_SAVE", new Object[0]), 26.0f);
        this.buttonTest = SRTextButton.newButton(SRTextButton.ButtonColor.YELLOW, SRGame.getInstance().getString("L_TUNING_MENU_TEST", new Object[0]));
        addActor(this.buttonTest);
        this.pneumoTune = PneumoTune.newInstance(atlasGarage, fontTahoma);
        addActor(this.pneumoTune);
        this.rearSpring = SliderBar.newInstance(atlasGarage, fontTahoma, SRGame.getInstance().getString("L_TUNING_MENU_SPRING", new Object[0]));
        this.rearSuspension = SliderBar.newInstance(atlasGarage, fontTahoma, SRGame.getInstance().getString("L_TUNING_MENU_SUSPENSION", new Object[0]));
        this.frontSpring = SliderBar.newInstance(atlasGarage, fontTahoma, SRGame.getInstance().getString("L_TUNING_MENU_SPRING", new Object[0]));
        this.frontSuspension = SliderBar.newInstance(atlasGarage, fontTahoma, SRGame.getInstance().getString("L_TUNING_MENU_SUSPENSION", new Object[0]));
        this.rearTune = new Table();
        this.rearTune.add(this.rearSpring);
        this.rearTune.add(this.rearSuspension);
        this.rearTune.pack();
        addActor(this.rearTune);
        this.frontTune = new Table();
        this.frontTune.add(this.frontSpring);
        this.frontTune.add(this.frontSuspension);
        this.frontTune.pack();
        addActor(this.frontTune);
        this.changed = false;
        this.buttonSave.setDisabled(true);
        this.reqUpgradeWindow = new OkWindow(SRGame.getInstance().getString("L_TUNING_MENU_REQ_UPGRADE_TITLE", new Object[0]), "");
        this.stage.addActor(this.reqUpgradeWindow);
        addListeners();
    }

    private void addListeners() {
        setListener(new MenuBase.MenuBaseListener() { // from class: mobi.sr.game.ui.menu.garage.TuningMenu.1
            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onShow() {
                if (TuningMenu.this.listener != null) {
                    TuningMenu.this.listener.onShow();
                }
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onPreShow() {
                if (TuningMenu.this.listener != null) {
                    TuningMenu.this.listener.onPreShow();
                }
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onHide() {
                if (TuningMenu.this.listener != null) {
                    TuningMenu.this.listener.onHide();
                }
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void backClicked() {
                if (TuningMenu.this.changed) {
                    TuningMenu.this.changed = false;
                    TuningMenu.this.buttonSave.setDisabled(true);
                    if (TuningMenu.this.listener != null) {
                        TuningMenu.this.listener.restoreSetting(TuningMenu.this.getCurrentSetting().getId());
                    }
                }
                if (TuningMenu.this.listener != null) {
                    TuningMenu.this.listener.backClicked();
                }
            }
        });
        this.rearSpring.setListener(new SliderBar.SliderBarListener() { // from class: mobi.sr.game.ui.menu.garage.TuningMenu.2
            @Override // mobi.sr.game.ui.SliderBar.SliderBarListener
            public void changeValue(SliderBar sender, float value) {
                TuningMenu.this.changed = true;
                TuningMenu.this.buttonSave.setDisabled(false);
                if (TuningMenu.this.listener != null) {
                    TuningMenu.this.listener.changeRearSpringSetting(value);
                }
            }

            @Override // mobi.sr.game.ui.SliderBar.SliderBarListener
            public void disableClicked(SliderBar sender) {
                TuningMenu.this.showReqWindow(UpgradeSlotType.REAR_SPRING_SLOT);
            }
        });
        this.rearSuspension.setListener(new SliderBar.SliderBarListener() { // from class: mobi.sr.game.ui.menu.garage.TuningMenu.3
            @Override // mobi.sr.game.ui.SliderBar.SliderBarListener
            public void changeValue(SliderBar sender, float value) {
                TuningMenu.this.changed = true;
                TuningMenu.this.buttonSave.setDisabled(false);
                if (TuningMenu.this.listener != null) {
                    TuningMenu.this.listener.changeRearSuspensionSetting(value);
                }
            }

            @Override // mobi.sr.game.ui.SliderBar.SliderBarListener
            public void disableClicked(SliderBar sender) {
                TuningMenu.this.showReqWindow(UpgradeSlotType.REAR_SUSPENSION_SLOT);
            }
        });
        this.frontSpring.setListener(new SliderBar.SliderBarListener() { // from class: mobi.sr.game.ui.menu.garage.TuningMenu.4
            @Override // mobi.sr.game.ui.SliderBar.SliderBarListener
            public void changeValue(SliderBar sender, float value) {
                TuningMenu.this.changed = true;
                TuningMenu.this.buttonSave.setDisabled(false);
                if (TuningMenu.this.listener != null) {
                    TuningMenu.this.listener.changeFrontSpringSetting(value);
                }
            }

            @Override // mobi.sr.game.ui.SliderBar.SliderBarListener
            public void disableClicked(SliderBar sender) {
                TuningMenu.this.showReqWindow(UpgradeSlotType.FRONT_SPRING_SLOT);
            }
        });
        this.frontSuspension.setListener(new SliderBar.SliderBarListener() { // from class: mobi.sr.game.ui.menu.garage.TuningMenu.5
            @Override // mobi.sr.game.ui.SliderBar.SliderBarListener
            public void changeValue(SliderBar sender, float value) {
                TuningMenu.this.changed = true;
                TuningMenu.this.buttonSave.setDisabled(false);
                if (TuningMenu.this.listener != null) {
                    TuningMenu.this.listener.changeFrontSuspensionSetting(value);
                }
            }

            @Override // mobi.sr.game.ui.SliderBar.SliderBarListener
            public void disableClicked(SliderBar sender) {
                TuningMenu.this.showReqWindow(UpgradeSlotType.FRONT_SUSPENSION_SLOT);
            }
        });
        this.pneumoTune.setListener(new PneumoTune.PneumoTuneListener() { // from class: mobi.sr.game.ui.menu.garage.TuningMenu.6
            @Override // mobi.sr.game.ui.PneumoTune.PneumoTuneListener
            public void changeValue(PneumoTune sender, float newValue) {
                TuningMenu.this.changed = true;
                TuningMenu.this.buttonSave.setDisabled(false);
                if (TuningMenu.this.listener != null) {
                    TuningMenu.this.listener.changePneumoSetting(newValue);
                }
            }
        });
        this.buttonSave.addListener(new ClickListener() { // from class: mobi.sr.game.ui.menu.garage.TuningMenu.7
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
            public void clicked(InputEvent event, float x, float y) {
                float frontSpringValue;
                float frontSuspensionValue;
                float rearSpringValue;
                float rearSuspensionValue;
                float clirenceValue;
                super.clicked(event, x, y);
                if (!TuningMenu.this.buttonSave.isDisabled()) {
                    CarSettings.Setting setting = TuningMenu.this.getCurrentSetting();
                    if (TuningMenu.this.frontSpring.isVisible()) {
                        frontSpringValue = TuningMenu.this.frontSpring.getValue();
                    } else {
                        frontSpringValue = setting.getFrontSpring();
                    }
                    if (TuningMenu.this.frontSuspension.isVisible()) {
                        frontSuspensionValue = TuningMenu.this.frontSuspension.getValue();
                    } else {
                        frontSuspensionValue = setting.getFrontSuspension();
                    }
                    if (TuningMenu.this.rearSpring.isVisible()) {
                        rearSpringValue = TuningMenu.this.rearSpring.getValue();
                    } else {
                        rearSpringValue = setting.getRearSpring();
                    }
                    if (TuningMenu.this.rearSuspension.isVisible()) {
                        rearSuspensionValue = TuningMenu.this.rearSuspension.getValue();
                    } else {
                        rearSuspensionValue = setting.getRearSuspension();
                    }
                    if (TuningMenu.this.pneumoTune.isVisible()) {
                        clirenceValue = TuningMenu.this.pneumoTune.getValue();
                    } else {
                        clirenceValue = setting.getClirence();
                    }
                    TuningMenu.this.changed = false;
                    TuningMenu.this.buttonSave.setDisabled(true);
                    if (TuningMenu.this.listener != null) {
                        TuningMenu.this.listener.saveSetting(frontSpringValue, frontSuspensionValue, rearSpringValue, rearSuspensionValue, clirenceValue);
                    }
                }
            }
        });
        this.buttonTest.addListener(new ClickListener() { // from class: mobi.sr.game.ui.menu.garage.TuningMenu.8
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
            public void clicked(InputEvent event, float x, float y) {
                super.clicked(event, x, y);
                if (TuningMenu.this.listener != null) {
                    TuningMenu.this.listener.testClicked();
                }
            }
        });
    }

    public static CarSettings.Setting getSettingById(CarSettings settings, int settingId) {
        if (settings == null) {
            return null;
        }
        for (CarSettings.Setting setting : settings.getSettingsList()) {
            if (setting.getId() == settingId) {
                return setting;
            }
        }
        return null;
    }

    private void loadSettings() {
        TextureAtlas atlasBase = SRGame.getInstance().getAtlasBase();
        DistanceFieldFont fontTahoma = SRGame.getInstance().getFontTahoma();
        UserCar car = SRGame.getInstance().getUser().getGarage().getCurrentCar();
        CarSettings settings = car.getSetting();
        this.tableSettings.clear();
        this.buttonGroupSettings.clear();
        SRTextButton.TextButtonStyle style = new SRTextButton.TextButtonStyle();
        style.up = new TextureRegionDrawable(atlasBase.findRegion("text_button_small_yellow_up"));
        style.down = new TextureRegionDrawable(atlasBase.findRegion("text_button_small_yellow_down"));
        style.disabled = new TextureRegionDrawable(atlasBase.findRegion("text_button_small_disabled"));
        style.checked = new TextureRegionDrawable(atlasBase.findRegion("text_button_small_green_up"));
        style.font = fontTahoma;
        style.fontColor = Color.BLACK;
        style.fontSize = 48.0f;
        for (CarSettings.Setting setting : settings.getSettingsList()) {
            SRTextButton button = SRTextButton.newInstance(new SRTextButton.TextButtonStyle(style), String.valueOf(setting.getId()));
            button.setSoundClick(SRGame.getInstance().getSound(SRSounds.SELECT_TUNE));
            button.getLabelCell().padBottom(16.0f);
            button.setButtonId(setting.getId());
            button.setChecked(setting.isActive());
            button.setUserObject(setting);
            this.buttonGroupSettings.add(button);
            this.tableSettings.add(button);
        }
        if (this.buttonGroupSettings.getChecked() != null) {
            ((SRTextButton) this.buttonGroupSettings.getChecked()).setTouchable(Touchable.disabled);
        }
        this.tableSettings.add(this.buttonSave);
        Iterator it = this.buttonGroupSettings.getButtons().iterator();
        while (it.hasNext()) {
            ((SRTextButton) it.next()).addListener(new ChangeListener() { // from class: mobi.sr.game.ui.menu.garage.TuningMenu.9
                @Override // com.badlogic.gdx.scenes.scene2d.utils.ChangeListener
                public void changed(ChangeListener.ChangeEvent event, Actor actor) {
                    SRTextButton button2 = (SRTextButton) actor;
                    if (button2.isChecked()) {
                        button2.setTouchable(Touchable.disabled);
                        CarSettings.Setting setting2 = (CarSettings.Setting) button2.getUserObject();
                        TuningMenu.this.initSliders(setting2);
                        if (TuningMenu.this.listener != null) {
                            TuningMenu.this.listener.loadSetting(setting2.getId());
                            return;
                        }
                        return;
                    }
                    button2.setTouchable(Touchable.enabled);
                }
            });
        }
        this.tableSettings.pack();
        if (car.isCanConfigRearSpring()) {
            this.rearSpring.setDisabled(false);
        } else {
            this.rearSpring.setDisabled(false);
        }
        if (car.isCanConfigRearSuspension()) {
            this.rearSuspension.setDisabled(false);
        } else {
            this.rearSuspension.setDisabled(true);
        }
        if (car.isCanConfigFrontSpring()) {
            this.frontSpring.setDisabled(false);
        } else {
            this.frontSpring.setDisabled(true);
        }
        if (car.isCanConfigFrontSuspension()) {
            this.frontSuspension.setDisabled(false);
        } else {
            this.frontSuspension.setDisabled(true);
        }
        if (car.isCanConfigClirence()) {
            this.pneumoTune.setVisible(true);
        } else {
            this.pneumoTune.setVisible(false);
        }
        initSliders(getCurrentSetting());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initSliders(CarSettings.Setting setting) {
        UserCar car = SRGame.getInstance().getUser().getGarage().getCurrentCar();
        if (car.isCanConfigRearSpring()) {
            RearSpringSlot rearSpingSlot = car.getRearSpringSlot();
            this.rearSpring.setDisabled(false);
            this.rearSpring.init(setting.getRearSpring(), rearSpingSlot.getBaseUpgrade().getMin(), rearSpingSlot.getBaseUpgrade().getMax());
        } else {
            this.rearSpring.setDisabled(true);
        }
        if (car.isCanConfigRearSuspension()) {
            RearSuspensionSlot rearSuspensionSlot = car.getRearSuspensionSlot();
            this.rearSuspension.setDisabled(false);
            this.rearSuspension.init(setting.getRearSuspension(), rearSuspensionSlot.getBaseUpgrade().getMin(), rearSuspensionSlot.getBaseUpgrade().getMax());
        } else {
            this.rearSuspension.setDisabled(true);
        }
        if (car.isCanConfigFrontSpring()) {
            FrontSpringSlot frontSpringSlot = car.getFrontSpringSlot();
            this.frontSpring.setDisabled(false);
            this.frontSpring.init(setting.getFrontSpring(), frontSpringSlot.getBaseUpgrade().getMin(), frontSpringSlot.getBaseUpgrade().getMax());
        } else {
            this.frontSpring.setDisabled(true);
        }
        if (car.isCanConfigFrontSuspension()) {
            FrontSuspensionSlot frontSuspensionSlot = car.getFrontSuspensionSlot();
            this.frontSuspension.setDisabled(false);
            this.frontSuspension.init(setting.getFrontSuspension(), frontSuspensionSlot.getBaseUpgrade().getMin(), frontSuspensionSlot.getBaseUpgrade().getMax());
        } else {
            this.frontSuspension.setDisabled(true);
        }
        if (car.isCanConfigClirence()) {
            PneumoSlot pneumoSlot = car.getPneumoSlot();
            this.pneumoTune.init(pneumoSlot, setting);
        }
        this.changed = false;
        this.buttonSave.setDisabled(true);
    }

    public void showReqWindow(final UpgradeSlotType slotType) {
        switch (slotType) {
            case REAR_SPRING_SLOT:
            case FRONT_SPRING_SLOT:
                this.reqUpgradeWindow.setMessage(SRGame.getInstance().getString("L_TUNING_MENU_REQ_SPRING_MSG", new Object[0]));
                break;
            case REAR_SUSPENSION_SLOT:
            case FRONT_SUSPENSION_SLOT:
                this.reqUpgradeWindow.setMessage(SRGame.getInstance().getString("L_TUNING_MENU_REQ_SUSPENSION_MSG", new Object[0]));
                break;
            default:
                return;
        }
        this.reqUpgradeWindow.show();
        this.reqUpgradeWindow.setListener(new OkWindowBase.OkWindowListener() { // from class: mobi.sr.game.ui.menu.garage.TuningMenu.10
            @Override // mobi.sr.game.ui.windows.WindowBase.WindowBaseListener
            public void closeClicked() {
            }

            @Override // mobi.sr.game.ui.windows.OkWindowBase.OkWindowListener
            public void okClicked() {
                TuningMenu.this.reqUpgradeWindow.hide();
                if (TuningMenu.this.listener != null) {
                    TuningMenu.this.listener.buyUpgradeClicked(slotType);
                }
            }
        });
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void show(CompleteHandler handler) {
        loadSettings();
        super.show(handler);
        float width = getWidth();
        float height = getHeight();
        this.tableSettings.setPosition((width - this.tableSettings.getWidth()) * 0.5f, height);
        this.buttonTest.setPosition(width, height - 150.0f);
        this.pneumoTune.setPosition((width - this.pneumoTune.getWidth()) * 0.5f, -this.pneumoTune.getHeight());
        this.rearTune.setPosition(-this.rearTune.getWidth(), 16.0f);
        this.frontTune.setPosition(width, 16.0f);
        this.tableSettings.addAction(moveToAction((width - this.tableSettings.getWidth()) * 0.5f, height - 150.0f));
        this.buttonTest.addAction(moveToAction((width - this.buttonTest.getWidth()) - 4.0f, this.buttonTest.getY()));
        this.pneumoTune.addAction(moveToAction((width - this.pneumoTune.getWidth()) * 0.5f, 36.0f));
        this.rearTune.addAction(moveToAction(16.0f, 16.0f));
        this.frontTune.addAction(moveToAction((width - this.frontTune.getWidth()) - 16.0f, 16.0f));
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void hide(CompleteHandler handler) {
        super.hide(handler);
        float width = getWidth();
        float height = getHeight();
        this.tableSettings.addAction(moveToAction((width - this.tableSettings.getWidth()) * 0.5f, height));
        this.buttonTest.addAction(moveToAction(width, height - 150.0f));
        this.pneumoTune.addAction(moveToAction((width - this.pneumoTune.getWidth()) * 0.5f, -this.pneumoTune.getHeight()));
        this.rearTune.addAction(moveToAction(-this.rearTune.getWidth(), 16.0f));
        this.frontTune.addAction(moveToAction(width, 16.0f));
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public float getBorderLeft() {
        return this.rearTune.getWidth() + 16.0f;
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public float getBorderRight() {
        return (getWidth() - this.frontTune.getWidth()) - 16.0f;
    }

    public CarSettings.Setting getCurrentSetting() {
        SRTextButton button = (SRTextButton) this.buttonGroupSettings.getChecked();
        if (button != null) {
            return (CarSettings.Setting) button.getUserObject();
        }
        return null;
    }

    public void setListener(TuningMenuListener listener) {
        this.listener = listener;
    }
}
