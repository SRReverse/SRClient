package mobi.sr.game.ui.menu.engine;

import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import mobi.sr.game.SRGame;
import mobi.sr.game.res.SRSounds;
import mobi.sr.game.stages.GameStage;
import mobi.sr.game.ui.UpgradeWidget;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.frame.FrameConnector;
import mobi.sr.game.ui.frame.FrameConnectorBottomLeft;
import mobi.sr.game.ui.frame.FrameConnectorBottomRight;
import mobi.sr.game.ui.frame.FrameConnectorTopLeft;
import mobi.sr.game.ui.frame.FrameConnectorTopRight;
import mobi.sr.game.ui.frame.UpgradeFrame;
import mobi.sr.game.ui.menu.MenuBase;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.car.base.BaseIntake;
import mobi.sr.logic.car.base.BaseTurbo1;
import mobi.sr.logic.car.base.BaseTurbo2;
import mobi.sr.logic.car.upgrades.UpgradeSlotType;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class IntakeMenu extends MenuBase implements IObserver {
    private int _turboConnectorDelta;
    private Image bonusBg;
    private AdaptiveLabel bonusText;
    private AdaptiveLabel bonusText2;
    private FrameConnector connector1;
    private FrameConnector connector2;
    private FrameConnectorTopLeft connector3;
    private FrameConnectorTopRight connector4;
    private FrameConnectorBottomLeft connector5;
    private FrameConnectorBottomRight connector6;
    private FrameConnector connector7;
    private UpgradeFrame<BaseIntake> frameAirFilter;
    private UpgradeFrame<BaseIntake> frameIntakeMainfold;
    private UpgradeFrame<BaseIntake> frameIntercooler;
    private UpgradeFrame<BaseIntake> framePipes;
    private UpgradeFrame<BaseTurbo1> frameTurbo1;
    private UpgradeFrame<BaseTurbo2> frameTurbo2;
    private UpgradeFrame<BaseIntake> frameWestgate;
    private IntakeMenuListener listener;
    private Sound soundClick;
    private Table tableBonus;
    private Table tableBottom;
    private Table tableLeft;
    private Table tableRight;
    private Table tableTop;

    public interface IntakeMenuListener extends MenuBase.MenuBaseListener {
        void upgradeAirFilterClicked();

        void upgradeIntakeMainfoldClicked();

        void upgradeIntercoolerClicked();

        void upgradePipesClicked();

        void upgradeTurbo1Clicked();

        void upgradeTurbo2Clicked();

        void upgradeWestgateClicked();
    }

    public IntakeMenu(GameStage stage) {
        super(stage, false);
        this._turboConnectorDelta = 60;
        this.soundClick = SRGame.getInstance().getSound(SRSounds.BUTTON_CLICK);
        this.frameTurbo1 = UpgradeFrame.newInstance();
        this.frameTurbo1.setSlotType(UpgradeSlotType.TURBO_1_SLOT);
        this.frameTurbo1.setEditable(false);
        this.frameTurbo1.setVisibleStroke(true);
        this.frameTurbo2 = UpgradeFrame.newInstance();
        this.frameTurbo2.setSlotType(UpgradeSlotType.TURBO_2_SLOT);
        this.frameTurbo2.setEditable(false);
        this.frameTurbo2.setVisibleStroke(true);
        this.frameAirFilter = UpgradeFrame.newInstance();
        this.frameAirFilter.setSlotType(UpgradeSlotType.AIR_FILTER_SLOT);
        this.frameAirFilter.setEditable(false);
        this.frameAirFilter.setVisibleStroke(true);
        this.frameIntercooler = UpgradeFrame.newInstance();
        this.frameIntercooler.setSlotType(UpgradeSlotType.INTERCOOLER_SLOT);
        this.frameIntercooler.setEditable(false);
        this.frameIntercooler.setVisibleStroke(true);
        this.framePipes = UpgradeFrame.newInstance();
        this.framePipes.setSlotType(UpgradeSlotType.PIPE_SLOT);
        this.framePipes.setEditable(false);
        this.framePipes.setVisibleStroke(true);
        this.frameIntakeMainfold = UpgradeFrame.newInstance();
        this.frameIntakeMainfold.setSlotType(UpgradeSlotType.INTAKE_MAINFOLD_SLOT);
        this.frameIntakeMainfold.setEditable(false);
        this.frameIntakeMainfold.setVisibleStroke(true);
        this.frameWestgate = UpgradeFrame.newInstance();
        this.frameWestgate.setSlotType(UpgradeSlotType.WESTGATE_SLOT);
        this.frameWestgate.setEditable(false);
        this.frameWestgate.setVisibleStroke(true);
        this.connector1 = new FrameConnector(60);
        this.connector2 = new FrameConnector(60);
        this.tableLeft = new Table();
        this.tableLeft.add(this.frameAirFilter);
        this.tableLeft.add(this.connector1).width(60.0f).padLeft(-5.0f).padRight(-5.0f);
        this.tableLeft.add(this.frameIntercooler);
        this.tableLeft.add(this.connector2).width(60.0f).padLeft(-5.0f).padRight(-5.0f);
        this.tableLeft.add(this.frameWestgate);
        this.tableLeft.pack();
        addActor(this.tableLeft);
        this.connector7 = new FrameConnector(60);
        this.tableRight = new Table();
        this.tableRight.add(this.framePipes);
        this.tableRight.add(this.connector7).width(60.0f).padLeft(-5.0f).padRight(-5.0f);
        this.tableRight.add(this.frameIntakeMainfold);
        this.tableRight.pack();
        addActor(this.tableRight);
        this.connector3 = new FrameConnectorTopLeft(this._turboConnectorDelta);
        this.connector4 = new FrameConnectorTopRight(this._turboConnectorDelta);
        this.tableTop = new Table();
        this.tableTop.add(this.connector3).padRight(-5.0f).padBottom(47.0f).bottom();
        this.tableTop.add(this.frameTurbo1);
        this.tableTop.add(this.connector4).padLeft(-5.0f).padBottom(47.0f).bottom();
        addActor(this.tableTop);
        this.tableTop.pack();
        this.connector5 = new FrameConnectorBottomLeft(this._turboConnectorDelta);
        this.connector6 = new FrameConnectorBottomRight(this._turboConnectorDelta);
        this.tableBottom = new Table();
        this.tableBottom.add(this.connector5).padRight(-5.0f).padTop(47.0f).top();
        this.tableBottom.add(this.frameTurbo2);
        this.tableBottom.add(this.connector6).padLeft(-5.0f).padTop(47.0f).top();
        addActor(this.tableBottom);
        this.tableBottom.pack();
        TextureAtlas atlas = SRGame.getInstance().getAtlas("atlas/Garage.pack");
        this.bonusBg = new Image(atlas.findRegion("title_line"));
        this.bonusBg.setVisible(false);
        addActor(this.bonusBg);
        AdaptiveLabel.AdaptiveLabelStyle bonusStyle = new AdaptiveLabel.AdaptiveLabelStyle(SRGame.getInstance().getFontTahoma(), Color.valueOf("f1b754"), 48.0f);
        this.bonusText = AdaptiveLabel.newInstance(bonusStyle);
        this.bonusText.setText(SRGame.getInstance().getString("L_INTAKE_SET_BONUS_DESC", new Object[0]));
        AdaptiveLabel.AdaptiveLabelStyle bonusStyle2 = new AdaptiveLabel.AdaptiveLabelStyle(SRGame.getInstance().getFontTahoma(), Color.valueOf("fdfcaa"), 48.0f);
        this.bonusText2 = AdaptiveLabel.newInstance(bonusStyle2);
        this.bonusText2.setText("");
        this.tableBonus = new Table();
        this.tableBonus.add(this.bonusText).padRight(30.0f);
        this.tableBonus.add(this.bonusText2);
        addActor(this.tableBonus);
        this.tableBonus.pack();
        this.tableBonus.setVisible(false);
        addListeners();
    }

    private void addListeners() {
        this.frameTurbo1.addListener(new ClickListener() { // from class: mobi.sr.game.ui.menu.engine.IntakeMenu.1
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
            public void clicked(InputEvent event, float x, float y) {
                super.clicked(event, x, y);
                if (IntakeMenu.this.soundClick != null) {
                    IntakeMenu.this.soundClick.play();
                }
                if (IntakeMenu.this.listener != null) {
                    IntakeMenu.this.listener.upgradeTurbo1Clicked();
                }
            }
        });
        this.frameTurbo2.addListener(new ClickListener() { // from class: mobi.sr.game.ui.menu.engine.IntakeMenu.2
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
            public void clicked(InputEvent event, float x, float y) {
                super.clicked(event, x, y);
                if (IntakeMenu.this.soundClick != null) {
                    IntakeMenu.this.soundClick.play();
                }
                if (IntakeMenu.this.listener != null) {
                    IntakeMenu.this.listener.upgradeTurbo2Clicked();
                }
            }
        });
        this.frameAirFilter.addListener(new ClickListener() { // from class: mobi.sr.game.ui.menu.engine.IntakeMenu.3
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
            public void clicked(InputEvent event, float x, float y) {
                super.clicked(event, x, y);
                if (IntakeMenu.this.soundClick != null) {
                    IntakeMenu.this.soundClick.play();
                }
                if (IntakeMenu.this.listener != null) {
                    IntakeMenu.this.listener.upgradeAirFilterClicked();
                }
            }
        });
        this.frameIntercooler.addListener(new ClickListener() { // from class: mobi.sr.game.ui.menu.engine.IntakeMenu.4
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
            public void clicked(InputEvent event, float x, float y) {
                super.clicked(event, x, y);
                if (IntakeMenu.this.soundClick != null) {
                    IntakeMenu.this.soundClick.play();
                }
                if (IntakeMenu.this.listener != null) {
                    IntakeMenu.this.listener.upgradeIntercoolerClicked();
                }
            }
        });
        this.framePipes.addListener(new ClickListener() { // from class: mobi.sr.game.ui.menu.engine.IntakeMenu.5
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
            public void clicked(InputEvent event, float x, float y) {
                super.clicked(event, x, y);
                if (IntakeMenu.this.soundClick != null) {
                    IntakeMenu.this.soundClick.play();
                }
                if (IntakeMenu.this.listener != null) {
                    IntakeMenu.this.listener.upgradePipesClicked();
                }
            }
        });
        this.frameIntakeMainfold.addListener(new ClickListener() { // from class: mobi.sr.game.ui.menu.engine.IntakeMenu.6
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
            public void clicked(InputEvent event, float x, float y) {
                super.clicked(event, x, y);
                if (IntakeMenu.this.soundClick != null) {
                    IntakeMenu.this.soundClick.play();
                }
                if (IntakeMenu.this.listener != null) {
                    IntakeMenu.this.listener.upgradeIntakeMainfoldClicked();
                }
            }
        });
        this.frameWestgate.addListener(new ClickListener() { // from class: mobi.sr.game.ui.menu.engine.IntakeMenu.7
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
            public void clicked(InputEvent event, float x, float y) {
                super.clicked(event, x, y);
                if (IntakeMenu.this.soundClick != null) {
                    IntakeMenu.this.soundClick.play();
                }
                if (IntakeMenu.this.listener != null) {
                    IntakeMenu.this.listener.upgradeWestgateClicked();
                }
            }
        });
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        this.bonusBg.setWidth(getWidth());
        this.bonusBg.setHeight(110.0f);
        this.bonusBg.setPosition(0.0f, (getHeight() - 150.0f) + 10.0f);
        this.bonusBg.toBack();
    }

    public void update(User user) {
        UserCar userCar = user.getGarage().getCurrentCar();
        if (userCar.getTurbo1Slot().isEmpty()) {
            this.frameTurbo1.setUpgradeWidget(null);
        } else {
            this.frameTurbo1.setUpgradeWidget(UpgradeWidget.newInstance(userCar.getTurbo1Slot().getUpgrade()));
        }
        if (userCar.getTurbo2Slot().isEmpty()) {
            this.frameTurbo2.setUpgradeWidget(null);
        } else {
            this.frameTurbo2.setUpgradeWidget(UpgradeWidget.newInstance(userCar.getTurbo2Slot().getUpgrade()));
        }
        if (userCar.getAirFilterSlot().isEmpty()) {
            this.frameAirFilter.setUpgradeWidget(null);
        } else {
            this.frameAirFilter.setUpgradeWidget(UpgradeWidget.newInstance(userCar.getAirFilterSlot().getUpgrade()));
        }
        if (userCar.getIntercoolerSlot().isEmpty()) {
            this.frameIntercooler.setUpgradeWidget(null);
        } else {
            this.frameIntercooler.setUpgradeWidget(UpgradeWidget.newInstance(userCar.getIntercoolerSlot().getUpgrade()));
        }
        if (userCar.getPipeSlot().isEmpty()) {
            this.framePipes.setUpgradeWidget(null);
        } else {
            this.framePipes.setUpgradeWidget(UpgradeWidget.newInstance(userCar.getPipeSlot().getUpgrade()));
        }
        if (userCar.getIntakeMainfoldSlot().isEmpty()) {
            this.frameIntakeMainfold.setUpgradeWidget(null);
        } else {
            this.frameIntakeMainfold.setUpgradeWidget(UpgradeWidget.newInstance(userCar.getIntakeMainfoldSlot().getUpgrade()));
        }
        if (userCar.getWestgateSlot().isEmpty()) {
            this.frameWestgate.setUpgradeWidget(null);
        } else {
            this.frameWestgate.setUpgradeWidget(UpgradeWidget.newInstance(userCar.getWestgateSlot().getUpgrade()));
        }
        updateFrames();
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void show(CompleteHandler handler) {
        update(SRGame.getInstance().getUser());
        super.show(handler);
        float width = getWidth();
        float height = getHeight();
        float xPos = width * 0.5f;
        this.tableLeft.setPosition(-this.tableLeft.getWidth(), (height * 0.45f) - (this.tableLeft.getHeight() * 0.5f));
        this.tableLeft.addAction(moveToAction((xPos - this.tableLeft.getWidth()) - 16.0f, this.tableLeft.getY()));
        this.tableRight.setPosition(width, (height * 0.45f) - (this.tableRight.getHeight() * 0.5f));
        this.tableRight.addAction(moveToAction(this.frameTurbo1.getWidth() + xPos + 16.0f, this.tableRight.getY()));
        this.tableTop.setPosition(xPos - this._turboConnectorDelta, height);
        this.tableTop.addAction(moveToAction(xPos - this._turboConnectorDelta, (this.tableRight.getY() + this.tableRight.getHeight()) - 50.0f));
        this.tableBottom.setPosition(xPos - this._turboConnectorDelta, -this.frameTurbo2.getHeight());
        this.tableBottom.addAction(moveToAction(xPos - this._turboConnectorDelta, (this.tableRight.getY() - this.frameTurbo2.getHeight()) + 50.0f));
        updateBonusText();
        this.bonusBg.setVisible(true);
        this.bonusBg.setAlpha(0.0f);
        this.bonusBg.addAction(Actions.alpha(1.0f, 0.2f));
        this.tableBonus.setVisible(true);
        this.tableBonus.getColor().a = 0.0f;
        this.tableBonus.addAction(Actions.alpha(1.0f, 0.2f));
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void hide(CompleteHandler handler) {
        super.hide(handler);
        float width = getWidth();
        float height = getHeight();
        float xPos = width * 0.5f;
        this.tableLeft.addAction(moveToAction(-this.tableLeft.getWidth(), this.tableLeft.getY()));
        this.tableRight.addAction(moveToAction(width, this.tableRight.getY()));
        this.tableTop.addAction(moveToAction(xPos - this._turboConnectorDelta, height));
        this.tableBottom.addAction(moveToAction(xPos - this._turboConnectorDelta, -this.frameTurbo2.getHeight()));
        this.bonusBg.addAction(Actions.sequence(Actions.alpha(0.0f, 0.2f), Actions.hide()));
        this.tableBonus.addAction(Actions.sequence(Actions.alpha(0.0f, 0.2f), Actions.hide()));
        disableFrames();
    }

    private void updateBonusText() {
        UserCar car = SRGame.getInstance().getUser().getGarage().getCurrentCar();
        int setBonus = car.getTurboSetBonus();
        if (setBonus != 0) {
            this.bonusText.setText(SRGame.getInstance().getString("L_INTAKE_SET_BONUS", new Object[0]));
            String message = String.format(SRGame.getInstance().getString("L_INTAKE_SET_BONUS_2", new Object[0]), Integer.valueOf(setBonus));
            this.bonusText2.setText(message);
        } else {
            this.bonusText.setText(SRGame.getInstance().getString("L_INTAKE_SET_BONUS_DESC", new Object[0]));
            this.bonusText2.setText("");
        }
        this.tableBonus.pack();
        this.tableBonus.setPosition((getWidth() - this.tableBonus.getWidth()) - 50.0f, (this.bonusBg.getY() + (this.bonusBg.getHeight() * 0.5f)) - (this.tableBonus.getHeight() * 0.5f));
    }

    private void updateFrames() {
        this.frameTurbo1.setStrokeActive(false);
        this.frameTurbo2.setStrokeActive(false);
        this.frameAirFilter.setStrokeActive(false);
        this.frameIntercooler.setStrokeActive(false);
        this.framePipes.setStrokeActive(false);
        this.frameIntakeMainfold.setStrokeActive(false);
        this.frameWestgate.setStrokeActive(false);
        this.connector1.setActive(false);
        this.connector2.setActive(false);
        this.connector3.setActive(false);
        this.connector4.setActive(false);
        this.connector5.setActive(false);
        this.connector6.setActive(false);
        this.connector7.setActive(false);
        if (!this.frameAirFilter.isEmpty() && !this.frameIntercooler.isEmpty()) {
            this.frameAirFilter.setStrokeActive(true);
            this.frameIntercooler.setStrokeActive(true);
            this.connector1.setActive(true);
        }
        if (!this.frameIntercooler.isEmpty() && !this.frameWestgate.isEmpty()) {
            this.frameIntercooler.setStrokeActive(true);
            this.frameWestgate.setStrokeActive(true);
            this.connector2.setActive(true);
        }
        if (!this.frameWestgate.isEmpty() && !this.frameTurbo1.isEmpty()) {
            this.frameWestgate.setStrokeActive(true);
            this.frameTurbo1.setStrokeActive(true);
            this.connector3.setActive(true);
        }
        if (!this.framePipes.isEmpty() && !this.frameTurbo1.isEmpty()) {
            this.framePipes.setStrokeActive(true);
            this.frameTurbo1.setStrokeActive(true);
            this.connector4.setActive(true);
        }
        if (!this.frameWestgate.isEmpty() && !this.frameTurbo2.isEmpty()) {
            this.frameWestgate.setStrokeActive(true);
            this.frameTurbo2.setStrokeActive(true);
            this.connector5.setActive(true);
        }
        if (!this.framePipes.isEmpty() && !this.frameTurbo2.isEmpty()) {
            this.framePipes.setStrokeActive(true);
            this.frameTurbo2.setStrokeActive(true);
            this.connector6.setActive(true);
        }
        if (!this.framePipes.isEmpty() && !this.frameIntakeMainfold.isEmpty()) {
            this.framePipes.setStrokeActive(true);
            this.frameIntakeMainfold.setStrokeActive(true);
            this.connector7.setActive(true);
        }
    }

    private void disableFrames() {
        this.frameTurbo1.setStrokeActive(false);
        this.frameTurbo2.setStrokeActive(false);
        this.frameAirFilter.setStrokeActive(false);
        this.frameIntercooler.setStrokeActive(false);
        this.framePipes.setStrokeActive(false);
        this.frameIntakeMainfold.setStrokeActive(false);
        this.frameWestgate.setStrokeActive(false);
        this.connector1.setActive(false);
        this.connector2.setActive(false);
        this.connector3.setActive(false);
        this.connector4.setActive(false);
        this.connector5.setActive(false);
        this.connector6.setActive(false);
        this.connector7.setActive(false);
    }

    @Override // mobi.sr.game.utils.observer.IObserver
    public void onEvent(Object object, int event, Object... params) {
        if (isVisible() && (object instanceof User)) {
            User user = (User) object;
            update(user);
        }
    }

    public void setListener(IntakeMenuListener listener) {
        super.setListener((MenuBase.MenuBaseListener) listener);
        this.listener = listener;
    }
}
