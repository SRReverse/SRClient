package mobi.sr.game.ui.menu.garage;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.game.stages.GameStage;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.base.buttons.SRSquareButton;
import mobi.sr.game.ui.base.buttons.SquareButtonStyle;
import mobi.sr.game.ui.menu.MenuBase;

/* JADX INFO: loaded from: classes3.dex */
public class CarUpgradeSelectMenu extends MenuBase {
    private Image bg;
    private SRSquareButton bodyButton;
    private SRSquareButton configButton;
    private Table content;
    private SRSquareButton engineButton;
    private SRSquareButton exhaustButton;
    private CarUpgradeSelectMenuListener listener;
    private SRSquareButton suspensionButton;
    private SRSquareButton turboButton;

    public interface CarUpgradeSelectMenuListener extends MenuBase.MenuBaseListener {
        void configSuspensionClicked();

        void upgradeBodyClicked();

        void upgradeEngineClicked();

        void upgradeExhaustClicked();

        void upgradeSuspensionClicked();

        void upgradeTurboClicked();
    }

    public CarUpgradeSelectMenu(GameStage stage) {
        super(stage, false);
        TextureAtlas atlas = SRGame.getInstance().getAtlasByName("Garage");
        TextureAtlas base = SRGame.getInstance().getAtlasByName("Base");
        this.bg = new Image(base.findRegion("shading"));
        addActor(this.bg);
        this.content = new Table();
        this.content.defaults();
        SquareButtonStyle engineStyle = new SquareButtonStyle();
        engineStyle.fontSize = 48.0f;
        engineStyle.font = SRGame.getInstance().getFontTahoma();
        engineStyle.fontColor = Color.WHITE;
        engineStyle.image = new TextureRegionDrawable(atlas.findRegion("improve_engine_active"));
        engineStyle.clicked = new TextureRegionDrawable(atlas.findRegion("improve_engine_down"));
        engineStyle.disabled = new TextureRegionDrawable(atlas.findRegion("improve_engine_disabled"));
        engineStyle.paddingTop = 30.0f;
        this.engineButton = SRSquareButton.newInstance(SRGame.getInstance().getString("L_ENGINE_UPGRADE", new Object[0]), engineStyle);
        this.content.add(this.engineButton).width(this.engineButton.getWidth()).height(this.engineButton.getHeight());
        SquareButtonStyle turboStyle = new SquareButtonStyle();
        turboStyle.fontSize = 48.0f;
        turboStyle.font = SRGame.getInstance().getFontTahoma();
        turboStyle.fontColor = Color.WHITE;
        turboStyle.image = new TextureRegionDrawable(atlas.findRegion("improve_turbo_active"));
        turboStyle.clicked = new TextureRegionDrawable(atlas.findRegion("improve_turbo_down"));
        turboStyle.disabled = new TextureRegionDrawable(atlas.findRegion("improve_turbo_disabled"));
        turboStyle.paddingTop = 30.0f;
        this.turboButton = SRSquareButton.newInstance(SRGame.getInstance().getString("L_TURBO_UPGRADE", new Object[0]), turboStyle);
        this.content.add(this.turboButton).width(this.turboButton.getWidth()).height(this.turboButton.getHeight());
        SquareButtonStyle exhaustStyle = new SquareButtonStyle();
        exhaustStyle.fontSize = 48.0f;
        exhaustStyle.font = SRGame.getInstance().getFontTahoma();
        exhaustStyle.fontColor = Color.WHITE;
        exhaustStyle.image = new TextureRegionDrawable(atlas.findRegion("improve_exhaust_active"));
        exhaustStyle.clicked = new TextureRegionDrawable(atlas.findRegion("improve_exhaust_down"));
        exhaustStyle.disabled = new TextureRegionDrawable(atlas.findRegion("improve_exhaust_disabled"));
        exhaustStyle.paddingTop = 30.0f;
        this.exhaustButton = SRSquareButton.newInstance(SRGame.getInstance().getString("L_EXHAUST_UPGRADE", new Object[0]), exhaustStyle);
        this.content.add(this.exhaustButton).width(this.exhaustButton.getWidth()).height(this.exhaustButton.getHeight()).row();
        SquareButtonStyle suspensionStyle = new SquareButtonStyle();
        suspensionStyle.fontSize = 48.0f;
        suspensionStyle.font = SRGame.getInstance().getFontTahoma();
        suspensionStyle.fontColor = Color.WHITE;
        suspensionStyle.image = new TextureRegionDrawable(atlas.findRegion("improve_suspension_active"));
        suspensionStyle.clicked = new TextureRegionDrawable(atlas.findRegion("improve_suspension_down"));
        suspensionStyle.disabled = new TextureRegionDrawable(atlas.findRegion("improve_suspension_disabled"));
        suspensionStyle.paddingTop = 30.0f;
        this.suspensionButton = SRSquareButton.newInstance(SRGame.getInstance().getString("L_SUSPENSION_UPGRADE", new Object[0]), suspensionStyle);
        this.content.add(this.suspensionButton).width(this.suspensionButton.getWidth()).height(this.suspensionButton.getHeight());
        SquareButtonStyle bodyStyle = new SquareButtonStyle();
        bodyStyle.fontSize = 48.0f;
        bodyStyle.font = SRGame.getInstance().getFontTahoma();
        bodyStyle.fontColor = Color.WHITE;
        bodyStyle.image = new TextureRegionDrawable(atlas.findRegion("improve_body_active"));
        bodyStyle.clicked = new TextureRegionDrawable(atlas.findRegion("improve_body_down"));
        bodyStyle.disabled = new TextureRegionDrawable(atlas.findRegion("improve_body_disabled"));
        bodyStyle.paddingTop = 30.0f;
        this.bodyButton = SRSquareButton.newInstance(SRGame.getInstance().getString("L_BODY_UPGRADE", new Object[0]), bodyStyle);
        this.content.add(this.bodyButton).width(this.bodyButton.getWidth()).height(this.bodyButton.getHeight());
        SquareButtonStyle configStyle = new SquareButtonStyle();
        configStyle.fontSize = 48.0f;
        configStyle.font = SRGame.getInstance().getFontTahoma();
        configStyle.fontColor = Color.WHITE;
        configStyle.image = new TextureRegionDrawable(atlas.findRegion("improve_tuning_active"));
        configStyle.clicked = new TextureRegionDrawable(atlas.findRegion("improve_tuning_down"));
        configStyle.disabled = new TextureRegionDrawable(atlas.findRegion("improve_tuning_disabled"));
        configStyle.paddingTop = 30.0f;
        this.configButton = SRSquareButton.newInstance(SRGame.getInstance().getString("L_TUNING_UPGRADE", new Object[0]), configStyle);
        this.content.add(this.configButton).width(this.configButton.getWidth()).height(this.configButton.getHeight());
        this.content.pack();
        addActor(this.content);
        addListeners();
    }

    private void addListeners() {
        this.engineButton.setListener(new SRSquareButton.SquareButtonListener() { // from class: mobi.sr.game.ui.menu.garage.CarUpgradeSelectMenu.1
            @Override // mobi.sr.game.ui.base.buttons.SRSquareButton.SquareButtonListener
            public void clicked() {
                if (CarUpgradeSelectMenu.this.listener != null) {
                    CarUpgradeSelectMenu.this.listener.upgradeEngineClicked();
                }
            }
        });
        this.suspensionButton.setListener(new SRSquareButton.SquareButtonListener() { // from class: mobi.sr.game.ui.menu.garage.CarUpgradeSelectMenu.2
            @Override // mobi.sr.game.ui.base.buttons.SRSquareButton.SquareButtonListener
            public void clicked() {
                if (CarUpgradeSelectMenu.this.listener != null) {
                    CarUpgradeSelectMenu.this.listener.upgradeSuspensionClicked();
                }
            }
        });
        this.turboButton.setListener(new SRSquareButton.SquareButtonListener() { // from class: mobi.sr.game.ui.menu.garage.CarUpgradeSelectMenu.3
            @Override // mobi.sr.game.ui.base.buttons.SRSquareButton.SquareButtonListener
            public void clicked() {
                if (CarUpgradeSelectMenu.this.listener != null) {
                    CarUpgradeSelectMenu.this.listener.upgradeTurboClicked();
                }
            }
        });
        this.bodyButton.setListener(new SRSquareButton.SquareButtonListener() { // from class: mobi.sr.game.ui.menu.garage.CarUpgradeSelectMenu.4
            @Override // mobi.sr.game.ui.base.buttons.SRSquareButton.SquareButtonListener
            public void clicked() {
                if (CarUpgradeSelectMenu.this.listener != null) {
                    CarUpgradeSelectMenu.this.listener.upgradeBodyClicked();
                }
            }
        });
        this.exhaustButton.setListener(new SRSquareButton.SquareButtonListener() { // from class: mobi.sr.game.ui.menu.garage.CarUpgradeSelectMenu.5
            @Override // mobi.sr.game.ui.base.buttons.SRSquareButton.SquareButtonListener
            public void clicked() {
                if (CarUpgradeSelectMenu.this.listener != null) {
                    CarUpgradeSelectMenu.this.listener.upgradeExhaustClicked();
                }
            }
        });
        this.configButton.setListener(new SRSquareButton.SquareButtonListener() { // from class: mobi.sr.game.ui.menu.garage.CarUpgradeSelectMenu.6
            @Override // mobi.sr.game.ui.base.buttons.SRSquareButton.SquareButtonListener
            public void clicked() {
                if (CarUpgradeSelectMenu.this.listener != null) {
                    CarUpgradeSelectMenu.this.listener.configSuspensionClicked();
                }
            }
        });
    }

    public void setListener(CarUpgradeSelectMenuListener listener) {
        super.setListener((MenuBase.MenuBaseListener) listener);
        this.listener = listener;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        float width = getWidth();
        float height = getHeight();
        this.content.setPosition((width * 0.5f) - (this.content.getWidth() * 0.5f), (height * 0.5f) - (this.content.getHeight() * 0.5f));
        this.bg.setSize(this.content.getWidth(), this.content.getHeight());
        this.bg.setPosition(this.content.getX(), this.content.getY());
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void show(CompleteHandler handler) {
        super.show(handler);
        this.content.clearActions();
        this.content.getColor().a = 0.0f;
        this.content.addAction(Actions.alpha(1.0f, 0.2f, Interpolation.linear));
        this.bg.clearActions();
        this.bg.setAlpha(0.0f);
        this.bg.addAction(Actions.alpha(1.0f, 0.2f, Interpolation.linear));
        this.engineButton.show(0.010000001f);
        this.suspensionButton.show(0.020000001f);
        this.turboButton.show(0.030000001f);
        this.bodyButton.show(0.040000003f);
        this.exhaustButton.show(0.05f);
        this.configButton.show(0.060000002f);
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void hide(CompleteHandler handler) {
        super.hide(handler);
        this.content.clearActions();
        this.content.addAction(Actions.alpha(0.0f, 0.2f, Interpolation.linear));
        this.bg.clearActions();
        this.bg.addAction(Actions.alpha(0.0f, 0.2f, Interpolation.linear));
        this.engineButton.hide();
        this.suspensionButton.hide();
        this.turboButton.hide();
        this.bodyButton.hide();
        this.exhaustButton.hide();
        this.configButton.hide();
    }
}
