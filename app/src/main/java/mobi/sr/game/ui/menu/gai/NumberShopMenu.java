package mobi.sr.game.ui.menu.gai;

import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.google.protobuf.InvalidProtocolBufferException;
import mobi.square.common.exception.GameException;
import mobi.square.common.net.Pack;
import mobi.square.net.GdxPackListener;
import mobi.sr.game.SRGame;
import mobi.sr.game.logic.NumbersShopList;
import mobi.sr.game.res.SRSounds;
import mobi.sr.game.stages.GameStage;
import mobi.sr.game.ui.CarNumberWidget;
import mobi.sr.game.ui.MoneyWidget;
import mobi.sr.game.ui.UIUtils;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.CarouselList;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.base.ScaleContainer;
import mobi.sr.game.ui.menu.MenuBase;
import mobi.sr.game.ui.windows.gai.BuyNumberWindow;
import mobi.sr.game.ui.windows.gai.ReplaceNumberWindow;
import mobi.sr.game.utils.SRUtils;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.config.Config;
import mobi.sr.logic.money.Money;
import mobi.sr.logic.police.CarNumber;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class NumberShopMenu extends MenuBase {
    private final TextureAtlas atlasGai;
    private Image background;
    private BuyNumberWindow buyNumberWindow;
    private CarouselList listNumbers;
    private NumberShopMenuListener listener;
    private RegistrationMenu.MessageCongratulation messageCongratulation;
    private ReplaceNumberWindow replaceNumberWindow;
    private AdaptiveLabel title;
    private final PriceCarNumberWidget.PriceCarNumberWidgetListener widgetListener;

    public interface NumberShopMenuListener extends MenuBase.MenuBaseListener {
        void goToGai();
    }

    public NumberShopMenu(GameStage stage) {
        super(stage, false);
        this.widgetListener = new PriceCarNumberWidget.PriceCarNumberWidgetListener() { // from class: mobi.sr.game.ui.menu.gai.NumberShopMenu.1
            @Override // mobi.sr.game.ui.menu.gai.NumberShopMenu.PriceCarNumberWidget.PriceCarNumberWidgetListener
            public void clicked(CarNumber carNumber, Money price) {
                User user = SRGame.getInstance().getUser();
                if (user.getMoney().checkMoney(price)) {
                    NumberShopMenu.this.buyNumberWindow.setCarNumber(carNumber);
                    NumberShopMenu.this.buyNumberWindow.setPrice(price);
                    NumberShopMenu.this.buyNumberWindow.show();
                } else if (SRUtils.moneyIsNotEnoughDollar(user, price)) {
                    NumberShopMenu.this.stage.showNotEnoughMoney(price);
                }
            }
        };
        TextureAtlas atlas = SRGame.getInstance().getAtlasCommon();
        DistanceFieldFont font = SRGame.getInstance().getFontNeuropol();
        this.atlasGai = (TextureAtlas) SRGame.getInstance().getResource().get("atlas/Gai.pack");
        this.background = new Image();
        this.background.setFillParent(true);
        this.background.setRegion(this.atlasGai.findRegion("registration_menu_bg"));
        addActor(this.background);
        this.background.toBack();
        this.listNumbers = new CarouselList();
        this.listNumbers.setPadding(24.0f);
        addActorAfter(this.background, this.listNumbers);
        AdaptiveLabel.AdaptiveLabelStyle styleTitle = new AdaptiveLabel.AdaptiveLabelStyle();
        styleTitle.font = font;
        styleTitle.fontSize = 24.0f;
        styleTitle.fontColor = Color.WHITE;
        styleTitle.background = new NinePatchDrawable(atlas.createPatch("menu_title_bg"));
        this.title = AdaptiveLabel.newInstance(SRGame.getInstance().getString("L_NUMBER_SHOP_MENU_TITLE", new Object[0]), styleTitle);
        this.title.setAlignment(1);
        addActorAfter(this.background, this.title);
        this.buyNumberWindow = new BuyNumberWindow();
        stage.addActor(this.buyNumberWindow);
        this.replaceNumberWindow = new ReplaceNumberWindow();
        stage.addActor(this.replaceNumberWindow);
        this.messageCongratulation = RegistrationMenu.MessageCongratulation.newInstance(this.atlasGai);
        this.messageCongratulation.setVisible(false);
        addActor(this.messageCongratulation);
        addListeners();
    }

    private void addListeners() {
        this.messageCongratulation.setListener(new RegistrationMenu.MessageCongratulation.MessageCongratulationListener() { // from class: mobi.sr.game.ui.menu.gai.NumberShopMenu.2
            @Override // mobi.sr.game.ui.menu.gai.RegistrationMenu.MessageCongratulation.MessageCongratulationListener
            public void okClicked() {
                if (NumberShopMenu.this.listener != null) {
                    NumberShopMenu.this.listener.goToGai();
                }
            }
        });
        this.buyNumberWindow.setListener(new BuyNumberWindow.BuyNumberWindowListener() { // from class: mobi.sr.game.ui.menu.gai.NumberShopMenu.3
            @Override // mobi.sr.game.ui.windows.WindowBase.WindowBaseListener
            public void closeClicked() {
            }

            @Override // mobi.sr.game.ui.windows.gai.BuyNumberWindow.BuyNumberWindowListener
            public void buyClicked() {
                if (SRGame.getInstance().getUser().getGarage().getCurrentCar().getNumber().isTransit()) {
                    NumberShopMenu.this.buyNumberWindow.hide();
                    NumberShopMenu.this.buyNumber(NumberShopMenu.this.buyNumberWindow.getCarNumber());
                } else {
                    NumberShopMenu.this.buyNumberWindow.hide();
                    NumberShopMenu.this.replaceNumberWindow.show();
                }
            }
        });
        this.replaceNumberWindow.setListener(new ReplaceNumberWindow.ReplaceNumberWindowListener() { // from class: mobi.sr.game.ui.menu.gai.NumberShopMenu.4
            @Override // mobi.sr.game.ui.windows.WindowBase.WindowBaseListener
            public void closeClicked() {
            }

            @Override // mobi.sr.game.ui.windows.gai.ReplaceNumberWindow.ReplaceNumberWindowListener
            public void replaceClicked() {
                NumberShopMenu.this.replaceNumberWindow.hide();
                NumberShopMenu.this.buyNumber(NumberShopMenu.this.buyNumberWindow.getCarNumber());
            }
        });
        super.setListener(new MenuBase.MenuBaseListener() { // from class: mobi.sr.game.ui.menu.gai.NumberShopMenu.5
            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onShow() {
                if (NumberShopMenu.this.listener != null) {
                    NumberShopMenu.this.listener.onShow();
                }
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onPreShow() {
                if (NumberShopMenu.this.listener != null) {
                    NumberShopMenu.this.listener.onPreShow();
                }
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onHide() {
                if (NumberShopMenu.this.listener != null) {
                    NumberShopMenu.this.listener.onHide();
                }
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void backClicked() {
                if (NumberShopMenu.this.messageCongratulation.isVisible()) {
                    if (NumberShopMenu.this.listener != null) {
                        NumberShopMenu.this.listener.goToGai();
                    }
                } else if (NumberShopMenu.this.listener != null) {
                    NumberShopMenu.this.listener.backClicked();
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void buyNumber(CarNumber carNumber) {
        this.stage.showLoading(SRGame.getInstance().getBaseString("L_LOADING_WIDGET_BUY_NUMBER"));
        UserCar userCar = SRGame.getInstance().getUser().getGarage().getCurrentCar();
        try {
            SRGame.getInstance().getController().buyNumber(userCar.getId(), carNumber.getNumberValue(), carNumber.getRegionValue(), new GdxPackListener() { // from class: mobi.sr.game.ui.menu.gai.NumberShopMenu.6
                @Override // mobi.square.net.IGdxPackListener
                public void onReceive(Pack pack) {
                    NumberShopMenu.this.stage.hideLoading();
                    if (!pack.isError()) {
                        try {
                            CarNumber carNumber2 = SRGame.getInstance().getController().handleBuyNumber(pack);
                            float width = NumberShopMenu.this.getWidth();
                            float height = NumberShopMenu.this.getHeight();
                            NumberShopMenu.this.listNumbers.setTouchable(Touchable.disabled);
                            NumberShopMenu.this.messageCongratulation.setVisible(true);
                            NumberShopMenu.this.messageCongratulation.setCarNumber(carNumber2);
                            NumberShopMenu.this.messageCongratulation.setPosition(width * 0.5f, 0.5f * height, 1);
                            NumberShopMenu.this.messageCongratulation.setAlpha(0.0f);
                            NumberShopMenu.this.messageCongratulation.addAction(Actions.sequence(MenuBase.transparent000Action()));
                            NumberShopMenu.this.listNumbers.addAction(Actions.sequence(MenuBase.transparent100Action(), Actions.visible(false)));
                        } catch (InvalidProtocolBufferException ex) {
                            NumberShopMenu.this.stage.handleException(ex);
                        } catch (GameException ex2) {
                            NumberShopMenu.this.stage.handleGameException(ex2);
                        }
                    }
                }
            });
        } catch (GameException ex) {
            this.stage.handleGameException(ex);
        }
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void show(CompleteHandler handler) {
        super.show(handler);
        this.listNumbers.setTouchable(Touchable.enabled);
        this.listNumbers.setVisible(true);
        float width = getWidth();
        float height = getHeight();
        this.background.setColor(UIUtils.COLOR_TRANSPARENT_100);
        this.title.setSize(width * 0.5f, 150.0f);
        this.title.setPosition((width - this.title.getWidth()) * 0.5f, height);
        this.listNumbers.setColor(UIUtils.COLOR_TRANSPARENT_100);
        this.listNumbers.setSize(width, height - 150.0f);
        this.background.addAction(transparent000Action());
        this.listNumbers.addAction(transparent000Action());
        this.title.addAction(moveToAction((width - this.title.getWidth()) * 0.5f, height - 150.0f));
        this.messageCongratulation.setVisible(false);
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void hide(CompleteHandler handler) {
        super.hide(handler);
        float width = getWidth();
        float height = getHeight();
        this.background.addAction(transparent100Action());
        this.listNumbers.addAction(transparent100Action());
        this.title.addAction(moveToAction((width - this.title.getWidth()) * 0.5f, height));
        this.messageCongratulation.addAction(transparent100Action());
    }

    public void setNumbers(NumbersShopList list) {
        this.listNumbers.clearWidgets();
        int len = list.length();
        for (int i = 0; i < len; i++) {
            PriceCarNumberWidget widget = PriceCarNumberWidget.newInstance(this.atlasGai);
            widget.setNumber(list.getCarNumber(i));
            widget.setPrice(Config.SHOP_NUMBERS_COST);
            widget.setListener(this.widgetListener);
            this.listNumbers.addWidget(widget);
        }
    }

    public void setListener(NumberShopMenuListener listener) {
        this.listener = listener;
    }

    public static class PriceCarNumberWidget extends Container {
        private PriceCarNumberWidgetListener listener;
        private Money price;
        private PriceTag priceTag;
        private Sound soundClick = SRGame.getInstance().getSound(SRSounds.BUTTON_CLICK);
        private CarNumberWidget widget = CarNumberWidget.newInstance();
        private ScaleContainer<CarNumberWidget> container = new ScaleContainer<CarNumberWidget>(this.widget) { // from class: mobi.sr.game.ui.menu.gai.NumberShopMenu.PriceCarNumberWidget.1
            @Override // mobi.sr.game.ui.base.ScaleContainer, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
            public float getPrefWidth() {
                return super.getPrefWidth() * 2.0f;
            }

            @Override // mobi.sr.game.ui.base.ScaleContainer, com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
            public float getPrefHeight() {
                return super.getPrefHeight() * 2.0f;
            }
        };

        public interface PriceCarNumberWidgetListener {
            void clicked(CarNumber carNumber, Money money);
        }

        private PriceCarNumberWidget(TextureAtlas atlas) {
            this.priceTag = PriceTag.newInstance(atlas);
            addActor(this.container);
            addActor(this.priceTag);
            this.container.pack();
            this.priceTag.pack();
            this.container.setPosition(0.0f, 0.0f);
            this.priceTag.setPosition(this.container.getWidth() - 28.0f, this.container.getHeight() * 0.5f, 9);
            addListener(new ClickListener() { // from class: mobi.sr.game.ui.menu.gai.NumberShopMenu.PriceCarNumberWidget.2
                @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
                public void clicked(InputEvent event, float x, float y) {
                    super.clicked(event, x, y);
                    User user = SRGame.getInstance().getUser();
                    if (PriceCarNumberWidget.this.price != null) {
                        if (user.getMoney().checkMoney(PriceCarNumberWidget.this.price) || SRUtils.moneyIsNotEnoughDollar(user, PriceCarNumberWidget.this.price)) {
                            if (PriceCarNumberWidget.this.soundClick != null) {
                                PriceCarNumberWidget.this.soundClick.play();
                            }
                            if (PriceCarNumberWidget.this.listener != null) {
                                PriceCarNumberWidget.this.listener.clicked(PriceCarNumberWidget.this.widget.getCarNumber(), PriceCarNumberWidget.this.priceTag.getPrice());
                            }
                        }
                    }
                }
            });
            this.price = null;
        }

        public static PriceCarNumberWidget newInstance(TextureAtlas atlas) {
            return new PriceCarNumberWidget(atlas);
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefWidth() {
            return (this.widget.getPrefWidth() + this.priceTag.getPrefWidth()) - 28.0f;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefHeight() {
            return Math.max(this.container.getPrefHeight(), this.priceTag.getPrefHeight());
        }

        public void setNumber(CarNumber carNumber) {
            this.widget.setCarNumber(carNumber);
        }

        public void setPrice(Money price) {
            this.price = price;
            this.priceTag.setPrice(price);
        }

        public void setListener(PriceCarNumberWidgetListener listener) {
            this.listener = listener;
        }
    }

    public static class PriceTag extends Table {
        private MoneyWidget price;

        private PriceTag(TextureAtlas atlas) {
            setBackground(new TextureRegionDrawable(atlas.findRegion("price_tag_orange_bg")));
            this.price = MoneyWidget.newInstance();
            this.price.setCheckMoney(true);
            add(this.price);
        }

        public static PriceTag newInstance(TextureAtlas atlas) {
            return new PriceTag(atlas);
        }

        public Money getPrice() {
            return this.price.getPrice();
        }

        public void setPrice(Money money) {
            this.price.setPrice(money);
        }
    }
}
