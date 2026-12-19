package mobi.sr.game.ui.menu.gai;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import mobi.sr.game.SRGame;
import mobi.sr.game.stages.GameStage;
import mobi.sr.game.ui.UIUtils;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.base.ScaleButton;
import mobi.sr.game.ui.menu.MenuBase;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.garage.Garage;

/* JADX INFO: loaded from: classes3.dex */
public class GaiMenu extends MenuBase {
    private Image background;
    private ScaleButton buttonNumberShop;
    private ScaleButton buttonRegistration;
    private ScaleButton buttonSwapNumbers;
    private GaiMenuListener listener;
    private Table root;
    private Table tableButtons;
    private Table tableLabels;

    public interface GaiMenuListener extends MenuBase.MenuBaseListener {
        void numberShopClicked();

        void registrationClicked();

        void swapNumbersClicked();
    }

    public GaiMenu(GameStage stage) {
        super(stage, false);
        TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();
        TextureAtlas atlasGai = (TextureAtlas) SRGame.getInstance().getResource().get("atlas/Gai.pack");
        DistanceFieldFont fontNeuropol = SRGame.getInstance().getFontNeuropol();
        this.background = new Image();
        this.background.setRegion(atlasCommon.findRegion("menu_bg_blue"));
        this.background.setFillParent(true);
        addActor(this.background);
        this.background.toBack();
        this.buttonRegistration = new ScaleButton(new TextureRegionDrawable(atlasGai.findRegion("button_registration")), new TextureRegionDrawable(atlasGai.findRegion("button_registration_disabled")), 0.95f, 0.7f);
        this.buttonNumberShop = new ScaleButton(new TextureRegionDrawable(atlasGai.findRegion("button_number_shop")), new TextureRegionDrawable(atlasGai.findRegion("button_number_shop_disabled")), 0.95f, 0.7f);
        this.buttonSwapNumbers = new ScaleButton(new TextureRegionDrawable(atlasGai.findRegion("button_swap_numbers")), new TextureRegionDrawable(atlasGai.findRegion("button_swap_numbers_disabled")), 0.95f, 0.7f);
        this.root = new Table();
        this.tableButtons = new Table();
        this.tableButtons.add(this.buttonRegistration);
        this.tableButtons.add(this.buttonNumberShop).padLeft(48.0f).padRight(48.0f);
        this.tableButtons.add(this.buttonSwapNumbers);
        this.tableLabels = new Table();
        this.tableLabels.setBackground(new NinePatchDrawable(atlasCommon.createPatch("menu_title_bg")));
        AdaptiveLabel.AdaptiveLabelStyle styleLabel = new AdaptiveLabel.AdaptiveLabelStyle();
        styleLabel.font = fontNeuropol;
        styleLabel.fontColor = Color.WHITE;
        styleLabel.fontSize = 24.0f;
        AdaptiveLabel labelRegionstration = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_GAI_MENU_REGISTRATION", new Object[0]), styleLabel);
        labelRegionstration.setAlignment(1);
        AdaptiveLabel labelNumberShop = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_GAI_MENU_NUMBER_SHOP", new Object[0]), styleLabel);
        labelNumberShop.setAlignment(1);
        AdaptiveLabel labelSwapNumbers = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_GAI_MENU_SWAP_NUMBERS", new Object[0]), styleLabel);
        labelSwapNumbers.setAlignment(1);
        this.tableLabels.defaults().expandX().uniformX().padTop(32.0f).padBottom(32.0f);
        this.tableLabels.add(labelRegionstration);
        this.tableLabels.add(labelNumberShop).padLeft(48.0f).padRight(48.0f);
        this.tableLabels.add(labelSwapNumbers);
        this.root.add(this.tableButtons).row();
        this.root.add(this.tableLabels).fillX();
        addActor(this.root);
        addListeners();
    }

    private void addListeners() {
        this.buttonRegistration.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.gai.GaiMenu.1
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object object, int event, Object... objects) {
                if (event == 1 && GaiMenu.this.listener != null) {
                    GaiMenu.this.listener.registrationClicked();
                }
            }
        });
        this.buttonNumberShop.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.gai.GaiMenu.2
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object object, int event, Object... objects) {
                if (event == 1 && GaiMenu.this.listener != null) {
                    GaiMenu.this.listener.numberShopClicked();
                }
            }
        });
        this.buttonSwapNumbers.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.gai.GaiMenu.3
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object object, int event, Object... objects) {
                if (event == 1 && GaiMenu.this.listener != null) {
                    GaiMenu.this.listener.swapNumbersClicked();
                }
            }
        });
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void show(CompleteHandler handler) {
        super.show(handler);
        float width = getWidth();
        float height = getHeight();
        this.background.setColor(UIUtils.COLOR_TRANSPARENT_100);
        this.root.setPosition(width * 0.5f, 0.5f * height, 1);
        this.root.setColor(UIUtils.COLOR_TRANSPARENT_100);
        this.background.addAction(transparent000Action());
        this.root.addAction(transparent000Action());
        updateButtons();
    }

    private void updateButtons() {
        Garage garage = SRGame.getInstance().getUser().getGarage();
        this.buttonRegistration.setDisabled(true);
        this.buttonSwapNumbers.setDisabled(true);
        if (garage.getCurrentCar() != null && garage.getCurrentCar().getNumber().isTransit()) {
            this.buttonRegistration.setDisabled(false);
        }
        if (garage.getCars().size() > 1) {
            for (UserCar userCar : garage.getCars().values()) {
                if (!userCar.getNumber().isTransit()) {
                    this.buttonSwapNumbers.setDisabled(false);
                    return;
                }
            }
        }
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void hide(CompleteHandler handler) {
        super.hide(handler);
        this.background.addAction(transparent100Action());
        this.root.addAction(transparent100Action());
    }

    public void setListener(GaiMenuListener listener) {
        super.setListener((MenuBase.MenuBaseListener) listener);
        this.listener = listener;
    }
}
