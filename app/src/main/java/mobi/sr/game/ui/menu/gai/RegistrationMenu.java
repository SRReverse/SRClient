package mobi.sr.game.ui.menu.gai;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.DistanceFieldFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.google.protobuf.InvalidProtocolBufferException;
import mobi.square.common.exception.GameException;
import mobi.square.common.net.Pack;
import mobi.square.net.GdxPackListener;
import mobi.sr.game.SRGame;
import mobi.sr.game.stages.GameStage;
import mobi.sr.game.ui.CarNumberWidget;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.base.SRTextButton;
import mobi.sr.game.ui.base.ScaleContainer;
import mobi.sr.game.ui.menu.MenuBase;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.police.CarNumber;

/* JADX INFO: loaded from: classes3.dex */
public class RegistrationMenu extends SelectRegionMenu {
    private RegistrationMenuListener listener;
    private MessageCongratulation messageCongratulation;

    public interface RegistrationMenuListener extends MenuBase.MenuBaseListener {
    }

    public RegistrationMenu(GameStage stage) {
        super(stage);
        TextureAtlas atlasGai = (TextureAtlas) SRGame.getInstance().getResource().get("atlas/Gai.pack");
        getTitle().setText(SRGame.getInstance().getString("L_REGISTRATION_MENU_SELECT_REGION", new Object[0]));
        this.messageCongratulation = MessageCongratulation.newInstance(atlasGai);
        this.messageCongratulation.setVisible(false);
        addActor(this.messageCongratulation);
        addListeners();
    }

    private void addListeners() {
        this.messageCongratulation.setListener(new MessageCongratulation.MessageCongratulationListener() { // from class: mobi.sr.game.ui.menu.gai.RegistrationMenu.1
            @Override // mobi.sr.game.ui.menu.gai.RegistrationMenu.MessageCongratulation.MessageCongratulationListener
            public void okClicked() {
                if (RegistrationMenu.this.listener != null) {
                    RegistrationMenu.this.listener.backClicked();
                }
            }
        });
        super.setListener(new SelectRegionMenu.SelectRegionMenuListener() { // from class: mobi.sr.game.ui.menu.gai.RegistrationMenu.2
            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onShow() {
                if (RegistrationMenu.this.listener != null) {
                    RegistrationMenu.this.listener.onShow();
                }
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onPreShow() {
                if (RegistrationMenu.this.listener != null) {
                    RegistrationMenu.this.listener.onPreShow();
                }
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void onHide() {
                if (RegistrationMenu.this.listener != null) {
                    RegistrationMenu.this.listener.onHide();
                }
            }

            @Override // mobi.sr.game.ui.menu.MenuBase.MenuBaseListener
            public void backClicked() {
                if (RegistrationMenu.this.listener != null) {
                    RegistrationMenu.this.listener.backClicked();
                }
            }

            @Override // mobi.sr.game.ui.menu.gai.SelectRegionMenu.SelectRegionMenuListener
            public void regionSelected(int region) {
                RegistrationMenu.this.register(region);
            }
        });
    }

    @Override // mobi.sr.game.ui.menu.gai.SelectRegionMenu, mobi.sr.game.ui.menu.MenuBase
    public void show(CompleteHandler handler) {
        super.show(handler);
        this.messageCongratulation.setVisible(false);
    }

    @Override // mobi.sr.game.ui.menu.gai.SelectRegionMenu, mobi.sr.game.ui.menu.MenuBase
    public void hide(CompleteHandler handler) {
        super.hide(handler);
        this.messageCongratulation.addAction(transparent100Action());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void register(int region) {
        this.stage.showLoading(SRGame.getInstance().getBaseString("L_LOADING_WIDGET_REGISTRATION"));
        final UserCar userCar = SRGame.getInstance().getUser().getGarage().getCurrentCar();
        try {
            SRGame.getInstance().getController().registerCar(userCar.getId(), region, new GdxPackListener() { // from class: mobi.sr.game.ui.menu.gai.RegistrationMenu.3
                @Override // mobi.square.net.IGdxPackListener
                public void onReceive(Pack pack) {
                    RegistrationMenu.this.stage.hideLoading();
                    if (pack.isOk()) {
                        try {
                            mobi.sr.common.proto.compiled.UserCar.CarNumberProto proto = mobi.sr.common.proto.compiled.UserCar.CarNumberProto.parseFrom(pack.readBytes());
                            SRGame.getInstance().getController().setCarNumber(userCar.getId(), proto);
                            float width = RegistrationMenu.this.getWidth();
                            float height = RegistrationMenu.this.getHeight();
                            RegistrationMenu.this.getListRegions().setTouchable(Touchable.disabled);
                            RegistrationMenu.this.messageCongratulation.setVisible(true);
                            RegistrationMenu.this.messageCongratulation.setCarNumber(userCar.getNumber());
                            RegistrationMenu.this.messageCongratulation.setPosition(width * 0.5f, height * 0.5f, 1);
                            RegistrationMenu.this.messageCongratulation.setAlpha(0.0f);
                            RegistrationMenu.this.messageCongratulation.addAction(Actions.sequence(MenuBase.transparent000Action()));
                            RegistrationMenu.this.getListRegions().addAction(Actions.sequence(MenuBase.transparent100Action(), Actions.visible(false)));
                        } catch (InvalidProtocolBufferException ex) {
                            RegistrationMenu.this.stage.handleException(ex);
                        } catch (GameException ex2) {
                            RegistrationMenu.this.stage.handleGameException(ex2);
                        }
                    }
                }
            });
        } catch (GameException ex) {
            this.stage.handleGameException(ex);
        }
    }

    public void setListener(RegistrationMenuListener listener) {
        super.setListener((MenuBase.MenuBaseListener) listener);
        this.listener = listener;
    }

    public static class MessageCongratulation extends Container {
        private Image background;
        private SRTextButton buttonOk;
        private CarNumberWidget carNumber;
        private ScaleContainer<CarNumberWidget> containerCarNumber;
        private AdaptiveLabel labelMessage;
        private MessageCongratulationListener listener;
        private Table root;

        public interface MessageCongratulationListener {
            void okClicked();
        }

        private MessageCongratulation(TextureAtlas atlas) {
            DistanceFieldFont font = SRGame.getInstance().getFontTahoma();
            this.background = new Image();
            this.background.setFillParent(true);
            this.background.setPatch(atlas.createPatch("message_menu_bg"));
            addActor(this.background);
            this.root = new Table();
            this.root.setFillParent(true);
            addActor(this.root);
            AdaptiveLabel.AdaptiveLabelStyle styleLabel = new AdaptiveLabel.AdaptiveLabelStyle();
            styleLabel.font = font;
            styleLabel.fontSize = 48.0f;
            styleLabel.fontColor = new Color(-2917377);
            this.labelMessage = AdaptiveLabel.newInstance(SRGame.getInstance().getString("M_REGISTRATION_MENU_CONGRATULATION", new Object[0]), styleLabel);
            this.labelMessage.setAlignment(1);
            this.carNumber = CarNumberWidget.newInstance();
            this.containerCarNumber = new ScaleContainer<>(this.carNumber, 2.0f);
            this.buttonOk = SRTextButton.newButton(SRTextButton.ButtonColor.GREEN, SRGame.getInstance().getString("L_OK", new Object[0]));
            this.root.add(this.labelMessage).row();
            this.root.add(this.containerCarNumber).padTop(48.0f).padBottom(48.0f).row();
            this.root.add(this.buttonOk);
            pack();
            this.buttonOk.addObserver(new IObserver() { // from class: mobi.sr.game.ui.menu.gai.RegistrationMenu.MessageCongratulation.1
                @Override // mobi.sr.game.utils.observer.IObserver
                public void onEvent(Object object, int event, Object... objects) {
                    if (event == 1 && MessageCongratulation.this.listener != null) {
                        MessageCongratulation.this.listener.okClicked();
                    }
                }
            });
        }

        public static MessageCongratulation newInstance(TextureAtlas atlas) {
            return new MessageCongratulation(atlas);
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefWidth() {
            return 1238.0f;
        }

        @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
        public float getPrefHeight() {
            return 630.0f;
        }

        public void setCarNumber(CarNumber carNumber) {
            this.carNumber.setCarNumber(carNumber);
        }

        public void setListener(MessageCongratulationListener listener) {
            this.listener = listener;
        }
    }
}
