package mobi.sr.game.ui.header;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import java.util.ArrayList;
import java.util.List;
import mobi.sr.game.SRGame;
import mobi.sr.game.logic.events.CompleteQuestEvent;
import mobi.sr.game.logic.events.HeaderEvents;
import mobi.sr.game.logic.events.TopPlaceChangeEvent;
import mobi.sr.game.logic.events.UpdateUserEvent;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.garage.chat.events.ChatEvents;
import mobi.sr.game.utils.observer.IObserver;
import mobi.sr.logic.car.UserCar;
import mobi.sr.logic.chat.ChatRoomType;
import mobi.sr.logic.user.User;
import net.engio.mbassy.listener.Handler;

/* JADX INFO: loaded from: classes.dex */
public class HeaderButtonState extends Container {
    private BackButton backButton;
    private BankButton bankButton;
    private List<HeaderButton> buttonsLeft;
    private List<HeaderButton> buttonsRight;
    private ChatButton chatButton;
    private ChatHeaderButton chatCommonButton;
    private ChatHeaderButton chatPrivateButton;
    private ClassButton classButton;
    private HeaderCurrencyButton currencyButton;
    private FuelButton fuelButton;
    private GarageButton garageButton;
    private HPButton hpButton;
    private LevelButton levelButton;
    private Listener listener;
    private QuestButton questButton;
    private SettingsButton settingsButton;
    private ButtonTopPlace topButton;

    /* JADX INFO: loaded from: classes3.dex */
    public interface Listener {
        void currencyClicked();
    }

    HeaderButtonState() {
        TextureAtlas common = SRGame.getInstance().getAtlasCommon();
        this.backButton = BackButton.newInstance(common);
        this.settingsButton = SettingsButton.newInstance(common);
        this.garageButton = GarageButton.newInstance(common);
        this.hpButton = HPButton.newInstance(common);
        this.classButton = ClassButton.newInstance(common);
        this.chatButton = ChatButton.newInstance(common);
        this.questButton = QuestButton.newInstance(common);
        this.levelButton = LevelButton.newInstance(common);
        this.levelButton.setSize(150.0f, 94.0f);
        this.levelButton.setPosition(getWidth(), 0.0f);
        this.topButton = ButtonTopPlace.newInstance(common);
        this.topButton.setPosition(getWidth(), 0.0f);
        this.fuelButton = FuelButton.newInstance(common);
        this.fuelButton.setPosition(getWidth(), 0.0f);
        this.currencyButton = HeaderCurrencyButton.newInstance(common);
        this.currencyButton.setPosition(getWidth(), 0.0f);
        this.bankButton = BankButton.newInstance(common);
        this.bankButton.setPosition(getWidth(), 0.0f);
        this.chatCommonButton = ChatHeaderButton.newInstance(common, ChatRoomType.PUBLIC);
        this.chatPrivateButton = ChatHeaderButton.newInstance(common, ChatRoomType.PRIVATE);
        addActor(this.backButton);
        addActor(this.settingsButton);
        addActor(this.garageButton);
        addActor(this.hpButton);
        addActor(this.classButton);
        addActor(this.chatButton);
        addActor(this.questButton);
        addActor(this.levelButton);
        addActor(this.topButton);
        addActor(this.fuelButton);
        addActor(this.currencyButton);
        addActor(this.bankButton);
        addActor(this.chatCommonButton);
        addActor(this.chatPrivateButton);
        this.backButton.setVisible(false);
        this.settingsButton.setVisible(false);
        this.garageButton.setVisible(false);
        this.hpButton.setVisible(false);
        this.classButton.setVisible(false);
        this.chatButton.setVisible(false);
        this.questButton.setVisible(false);
        this.levelButton.setVisible(false);
        this.topButton.setVisible(false);
        this.fuelButton.setVisible(false);
        this.currencyButton.setVisible(false);
        this.bankButton.setVisible(false);
        this.chatCommonButton.setVisible(false);
        this.chatPrivateButton.setVisible(false);
        this.buttonsLeft = new ArrayList();
        this.buttonsLeft.add(this.backButton);
        this.buttonsLeft.add(this.settingsButton);
        this.buttonsLeft.add(this.garageButton);
        this.buttonsLeft.add(this.hpButton);
        this.buttonsLeft.add(this.classButton);
        this.buttonsLeft.add(this.chatButton);
        this.buttonsLeft.add(this.questButton);
        this.buttonsRight = new ArrayList();
        this.buttonsRight.add(this.bankButton);
        this.buttonsRight.add(this.currencyButton);
        this.buttonsRight.add(this.fuelButton);
        this.buttonsRight.add(this.topButton);
        this.buttonsRight.add(this.levelButton);
        this.buttonsRight.add(this.chatPrivateButton);
        this.buttonsRight.add(this.chatCommonButton);
        this.chatCommonButton.setText(SRGame.getInstance().getString("L_CHAT_MENU_CHAT_COMMON", new Object[0]).toUpperCase());
        this.chatPrivateButton.setText(SRGame.getInstance().getString("L_CHAT_MENU_CHAT_PRIVATE", new Object[0]).toUpperCase());
        setListeners();
    }

    private void setListeners() {
        this.currencyButton.addObserver(new IObserver() { // from class: mobi.sr.game.ui.header.HeaderButtonState.1
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (HeaderButtonState.this.listener != null && event == 1 && HeaderButtonState.this.currencyButton.isShown()) {
                    HeaderButtonState.this.listener.currencyClicked();
                }
            }
        });
        this.backButton.addObserver(new IObserver() { // from class: mobi.sr.game.ui.header.HeaderButtonState.2
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && HeaderButtonState.this.backButton.isShown()) {
                    HeaderButtonState.this.post(new HeaderEvents.BackEvent());
                }
            }
        });
        this.settingsButton.addObserver(new IObserver() { // from class: mobi.sr.game.ui.header.HeaderButtonState.3
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && HeaderButtonState.this.settingsButton.isShown()) {
                    HeaderButtonState.this.post(new HeaderEvents.SettingsEvent());
                }
            }
        });
        this.garageButton.addObserver(new IObserver() { // from class: mobi.sr.game.ui.header.HeaderButtonState.4
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && HeaderButtonState.this.garageButton.isShown()) {
                    HeaderButtonState.this.post(new HeaderEvents.GarageEvent());
                }
            }
        });
        this.hpButton.addObserver(new IObserver() { // from class: mobi.sr.game.ui.header.HeaderButtonState.5
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && HeaderButtonState.this.hpButton.isShown()) {
                    HeaderButtonState.this.post(new HeaderEvents.HpEvent());
                }
            }
        });
        this.chatButton.addObserver(new IObserver() { // from class: mobi.sr.game.ui.header.HeaderButtonState.6
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && HeaderButtonState.this.chatButton.isShown()) {
                    HeaderButtonState.this.post(new HeaderEvents.ChatEvent());
                }
            }
        });
        this.questButton.addObserver(new IObserver() { // from class: mobi.sr.game.ui.header.HeaderButtonState.7
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && HeaderButtonState.this.questButton.isShown()) {
                    HeaderButtonState.this.post(new HeaderEvents.QuestEvent());
                }
            }
        });
        this.topButton.addObserver(new IObserver() { // from class: mobi.sr.game.ui.header.HeaderButtonState.8
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && HeaderButtonState.this.topButton.isShown()) {
                    HeaderButtonState.this.post(new HeaderEvents.TopEvent());
                }
            }
        });
        this.fuelButton.addObserver(new IObserver() { // from class: mobi.sr.game.ui.header.HeaderButtonState.9
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && HeaderButtonState.this.fuelButton.isShown()) {
                    HeaderButtonState.this.post(new HeaderEvents.FuelEvent());
                }
            }
        });
        this.bankButton.addObserver(new IObserver() { // from class: mobi.sr.game.ui.header.HeaderButtonState.10
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && HeaderButtonState.this.bankButton.isShown()) {
                    HeaderButtonState.this.post(new HeaderEvents.BankEvent());
                }
            }
        });
        this.chatCommonButton.addObserver(new IObserver() { // from class: mobi.sr.game.ui.header.HeaderButtonState.11
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1) {
                    HeaderButtonState.this.chatPrivateButton.setChecked(false);
                    HeaderButtonState.this.chatCommonButton.setChecked(true);
                    HeaderButtonState.this.post(new HeaderEvents.ChatCommonEvent());
                }
            }
        });
        this.chatPrivateButton.addObserver(new IObserver() { // from class: mobi.sr.game.ui.header.HeaderButtonState.12
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1) {
                    HeaderButtonState.this.chatPrivateButton.setChecked(true);
                    HeaderButtonState.this.chatCommonButton.setChecked(false);
                    HeaderButtonState.this.post(new HeaderEvents.ChatPrivateEvent());
                }
            }
        });
    }

    @Override // mobi.sr.game.ui.base.Container, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        if (isVisible()) {
            super.act(delta);
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void draw(Batch batch, float parentAlpha) {
        if (isVisible()) {
            super.draw(batch, parentAlpha);
        }
    }

    @Override // mobi.sr.game.ui.base.Container, mobi.sr.game.ui.base.IUpdatableWidget
    public void updateWidget() {
        super.updateWidget();
        float offsetX = 0.0f;
        for (HeaderButton button : this.buttonsLeft) {
            if (button.isShown()) {
                if (isVisible()) {
                    button.addAction(Actions.moveTo(offsetX, 0.0f, 0.15f));
                } else {
                    button.setPosition(offsetX, 0.0f);
                }
            }
            offsetX += button.getWidth();
        }
        float offsetX2 = getWidth();
        for (HeaderButton button2 : this.buttonsRight) {
            if (button2.isShown()) {
                if (isVisible()) {
                    button2.addAction(Actions.moveTo(offsetX2 - button2.getWidth(), 0.0f, 0.15f));
                } else {
                    button2.setPosition(offsetX2 - button2.getWidth(), 0.0f);
                }
            }
            offsetX2 -= button2.getWidth();
        }
    }

    public void setupButtons() {
        float offsetX = 0.0f;
        for (HeaderButton button : this.buttonsLeft) {
            if (button.isShown()) {
                button.setPosition(offsetX, 0.0f);
            }
            offsetX += button.getWidth();
        }
        float offsetX2 = getWidth();
        for (HeaderButton button2 : this.buttonsRight) {
            if (button2.isShown()) {
                button2.setPosition(offsetX2 - button2.getWidth(), 0.0f);
            }
            offsetX2 -= button2.getWidth();
        }
    }

    public void showButton(HeaderButtonType buttonType, boolean isDisabled) {
        HeaderButton button = getButtonByType(buttonType);
        if (button != null) {
            button.setDisabled(isDisabled);
            button.setShown(true);
            button.setVisible(true);
            button.clearActions();
            button.addAction(Actions.alpha(1.0f, 0.15f));
        }
    }

    public void hideButton(HeaderButtonType buttonType) {
        HeaderButton button = getButtonByType(buttonType);
        if (button != null) {
            button.setShown(false);
            button.clearActions();
            button.addAction(Actions.sequence(Actions.alpha(0.0f, 0.15f), Actions.hide()));
        }
    }

    private void hideButton(HeaderButton button) {
        if (button != null) {
            button.setShown(false);
            button.clearActions();
            button.addAction(Actions.sequence(Actions.alpha(0.0f, 0.15f), Actions.hide()));
        }
    }

    public void hideAllButtons() {
        for (HeaderButton button : this.buttonsLeft) {
            hideButton(button);
        }
        for (HeaderButton button2 : this.buttonsRight) {
            hideButton(button2);
        }
    }

    public void updateState() {
        User user = SRGame.getInstance().getUser();
        if (user != null) {
            this.levelButton.setLevel(user.getLevel());
            this.levelButton.setExpValues(user.getExp(), user.getExpToLevel());
            this.topButton.setPlace(user.getTop().getPlace());
            this.fuelButton.setFuel(user.getFuel());
            this.currencyButton.updateMoney(user.getMoney().getMoney(), user.getMoney().getGold());
            this.questButton.showAttention(user.getQuests().hasCompleted());
            updateCar(user.getGarage().getCurrentCar());
            return;
        }
        this.levelButton.reset();
        this.topButton.reset();
        this.fuelButton.reset();
        this.currencyButton.reset();
        this.questButton.showAttention(false);
        updateCar(null);
    }

    public void updateCar(UserCar car) {
        if (car != null) {
            float hpt = car.getConfig().HP / (car.getConfig().CAR_MASS * 0.001f);
            this.hpButton.updateHp(hpt);
            this.classButton.update(car.getCarClass());
        } else {
            this.hpButton.reset();
            this.classButton.reset();
        }
    }

    private HeaderButton getButtonByType(HeaderButtonType buttonType) {
        switch (buttonType) {
            case BACK:
                return this.backButton;
            case SETTINGS:
                return this.settingsButton;
            case GARAGE:
                return this.garageButton;
            case HP:
                return this.hpButton;
            case CAR_CLASS:
                return this.classButton;
            case CHAT:
                return this.chatButton;
            case QUESTS:
                return this.questButton;
            case LEVEL:
                return this.levelButton;
            case TOP:
                return this.topButton;
            case FUEL:
                return this.fuelButton;
            case CURRENCY:
                return this.currencyButton;
            case BANK:
                return this.bankButton;
            case CHAT_COMMON_ROOM:
                return this.chatCommonButton;
            case CHAT_PRIVATE_ROOM:
                return this.chatPrivateButton;
            default:
                return null;
        }
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public void setChecked(HeaderButtonType type) {
        getButtonByType(type).setChecked(true);
    }

    public void checkAll() {
        for (int i = 0; i < this.buttonsLeft.size(); i++) {
            this.buttonsLeft.get(i).setChecked(true);
        }
        for (int i2 = 0; i2 < this.buttonsRight.size(); i2++) {
            this.buttonsRight.get(i2).setChecked(true);
        }
    }

    public void uncheckAll() {
        for (int i = 0; i < this.buttonsLeft.size(); i++) {
            this.buttonsLeft.get(i).setChecked(false);
        }
        for (int i2 = 0; i2 < this.buttonsRight.size(); i2++) {
            this.buttonsRight.get(i2).setChecked(false);
        }
    }

    @Handler
    public void onUserUpdateEvent(UpdateUserEvent event) {
        User user = event.getUser();
        if (user != null) {
            this.levelButton.setLevel(user.getLevel());
            this.levelButton.setExpValues(user.getExp(), user.getExpToLevel());
            this.topButton.setPlace(user.getTop().getPlace());
            this.fuelButton.setFuel(user.getFuel());
            this.currencyButton.updateMoney(user.getMoney().getMoney(), user.getMoney().getGold());
            updateCar(user.getGarage().getCurrentCar());
            return;
        }
        this.levelButton.reset();
        this.topButton.reset();
        this.fuelButton.reset();
        this.currencyButton.reset();
        updateCar(null);
    }

    @Handler
    public void onTopPlaceChange(TopPlaceChangeEvent event) {
        this.topButton.setPlace(event.getPlace());
    }

    @Handler
    public void onCompleteQuestEvent(CompleteQuestEvent event) {
        this.questButton.showAttention(true);
    }

    @Handler
    public void onChatRoomChangeEvent(ChatEvents.OnRoomChanged event) {
        this.chatCommonButton.resetCounter(event.getRoomType());
        this.chatPrivateButton.resetCounter(event.getRoomType());
        if (event.getRoomType() == ChatRoomType.PUBLIC) {
            uncheckAll();
            setChecked(HeaderButtonType.CHAT_COMMON_ROOM);
        } else if (event.getRoomType() == ChatRoomType.PUBLIC) {
            uncheckAll();
            setChecked(HeaderButtonType.CHAT_PRIVATE_ROOM);
        }
    }

    @Handler
    public void onNewMessageEvent(ChatEvents.OnNewMessageEvent event) {
        if (event.getRoom().getType() == ChatRoomType.PUBLIC && !this.chatCommonButton.isChecked()) {
            this.chatCommonButton.setUnreadCount(this.chatCommonButton.getUnreadCount() + 1);
        }
        if (event.getRoom().getType() == ChatRoomType.PRIVATE && !this.chatPrivateButton.isChecked()) {
            this.chatPrivateButton.setUnreadCount(this.chatPrivateButton.getUnreadCount() + 1);
        }
    }
}
