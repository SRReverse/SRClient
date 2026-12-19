package mobi.sr.game.ui.garage;

import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.utils.Array;
import mobi.square.common.social.SocialType;
import mobi.sr.game.SRGame;
import mobi.sr.game.platform.v2.social.IPlatformSocialApi;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.utils.observer.IObserver;

/* JADX INFO: loaded from: classes3.dex */
public class SocialButtons extends Container {
    private HighlightButton buttonChat;
    private HighlightButton buttonGoToGameCommunity;
    private HighlightButton buttonGoToSocialCommunity;
    private HighlightButton buttonInvite;
    private HighlightButton buttonJoinToGameCommunity;
    private HighlightButton buttonJoinToSocialCommunity;
    private HighlightButton buttonParent;
    private HighlightButton buttonSocial;
    private Array<HighlightButton> buttons;
    private boolean buttonsVisible;
    private SocialButtonsListener listener;

    public interface SocialButtonsListener {
        void chatClicked();

        void goToGameCommunityClicked();

        void goToSocialCommunityClicked();

        void inviteClicked();

        void joinToGameCommunityClicked();

        void joinToSocialCommunityClicked();

        void socialClicked();
    }

    private SocialButtons() {
        SRGame.getInstance().getPlatformApi();
        this.buttonSocial = HighlightButton.newInstance(HighlightButton.HighlightButtonColor.YELLOW, "icon_main_menu_conversation", SRGame.getInstance().getString("L_SOCIAL_BUTTONS_SOCIAL", new Object[0]));
        this.buttonChat = HighlightButton.newInstance(HighlightButton.HighlightButtonColor.YELLOW, "icon_main_menu_chat", SRGame.getInstance().getString("L_SOCIAL_BUTTONS_CHAT", new Object[0]));
        this.buttons = new Array<>();
        this.buttons.add(this.buttonChat);
        IPlatformSocialApi platformSocialApi = SRGame.getInstance().getPlatformSocialApi();
        if (platformSocialApi != null) {
            SocialType socialType = platformSocialApi.getSocialType();
            if (platformSocialApi.isAvailableInviteFriend()) {
                this.buttonInvite = HighlightButton.newInstance(HighlightButton.HighlightButtonColor.YELLOW, "icon_main_menu_add_friend", SRGame.getInstance().getString("L_SOCIAL_BUTTONS_INVITE", new Object[0]));
            }
            if (platformSocialApi.isAvailableJoinToGameCommunity()) {
                this.buttonJoinToGameCommunity = HighlightButton.newInstance(HighlightButton.HighlightButtonColor.YELLOW, "icon_main_menu_group_of_game", SRGame.getInstance().getString("L_SOCIAL_BUTTONS_JOIN_TO_GAME_COMMUNITY", new Object[0]));
                this.buttonJoinToGameCommunity.setDisabled(true);
                this.buttons.add(this.buttonJoinToGameCommunity);
                this.buttonGoToGameCommunity = HighlightButton.newInstance(HighlightButton.HighlightButtonColor.YELLOW, "icon_main_menu_group_of_game", SRGame.getInstance().getString("L_SOCIAL_BUTTONS_GO_TO_GAME_COMMUNITY", new Object[0]));
                this.buttonGoToGameCommunity.setDisabled(true);
                this.buttons.add(this.buttonGoToGameCommunity);
            }
            if (platformSocialApi.isAvailableJoinToSocialCommunity()) {
                this.buttonJoinToSocialCommunity = HighlightButton.newInstance(HighlightButton.HighlightButtonColor.YELLOW, "icon_main_menu_group", SRGame.getInstance().getString("L_SOCIAL_BUTTONS_JOIN_TO_" + socialType.name() + "_SOCIAL_COMMUNITY", new Object[0]));
                this.buttonJoinToSocialCommunity.setDisabled(true);
                this.buttonGoToSocialCommunity = HighlightButton.newInstance(HighlightButton.HighlightButtonColor.YELLOW, "icon_main_menu_group", SRGame.getInstance().getString("L_SOCIAL_BUTTONS_GO_TO_" + socialType.name() + "_SOCIAL_COMMUNITY", new Object[0]));
                this.buttonGoToSocialCommunity.setDisabled(true);
            }
        }
        if (this.buttons.size > 1) {
            int size = this.buttons.size;
            for (int i = 0; i < size; i++) {
                HighlightButton button = this.buttons.get(i);
                button.setVisible(false);
                addActor(button);
            }
            this.buttonParent = this.buttonSocial;
            addActor(this.buttonParent);
        } else {
            this.buttonParent = this.buttons.get(0);
            addActor(this.buttonParent);
        }
        addListeners();
    }

    private void addListeners() {
        this.buttonSocial.addObserver(new IObserver() { // from class: mobi.sr.game.ui.garage.SocialButtons.1
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1) {
                    if (SocialButtons.this.isShownButtons()) {
                        SocialButtons.this.hideButtons();
                    } else {
                        SocialButtons.this.showButtons();
                    }
                    if (SocialButtons.this.listener != null) {
                        SocialButtons.this.listener.socialClicked();
                    }
                }
            }
        });
        this.buttonChat.addObserver(new IObserver() { // from class: mobi.sr.game.ui.garage.SocialButtons.2
            @Override // mobi.sr.game.utils.observer.IObserver
            public void onEvent(Object sender, int event, Object... objects) {
                if (event == 1 && SocialButtons.this.listener != null) {
                    SocialButtons.this.listener.chatClicked();
                }
            }
        });
        if (this.buttonInvite != null) {
            this.buttonInvite.addObserver(new IObserver() { // from class: mobi.sr.game.ui.garage.SocialButtons.3
                @Override // mobi.sr.game.utils.observer.IObserver
                public void onEvent(Object sender, int event, Object... objects) {
                    if (event == 1 && SocialButtons.this.listener != null) {
                        SocialButtons.this.listener.inviteClicked();
                    }
                }
            });
        }
        if (this.buttonJoinToGameCommunity != null) {
            this.buttonJoinToGameCommunity.addObserver(new IObserver() { // from class: mobi.sr.game.ui.garage.SocialButtons.4
                @Override // mobi.sr.game.utils.observer.IObserver
                public void onEvent(Object sender, int event, Object... objects) {
                    if (event == 1 && SocialButtons.this.listener != null) {
                        SocialButtons.this.listener.joinToGameCommunityClicked();
                    }
                }
            });
        }
        if (this.buttonGoToGameCommunity != null) {
            this.buttonGoToGameCommunity.addObserver(new IObserver() { // from class: mobi.sr.game.ui.garage.SocialButtons.5
                @Override // mobi.sr.game.utils.observer.IObserver
                public void onEvent(Object sender, int event, Object... objects) {
                    if (event == 1 && SocialButtons.this.listener != null) {
                        SocialButtons.this.listener.goToGameCommunityClicked();
                    }
                }
            });
        }
        if (this.buttonJoinToSocialCommunity != null) {
            this.buttonJoinToSocialCommunity.addObserver(new IObserver() { // from class: mobi.sr.game.ui.garage.SocialButtons.6
                @Override // mobi.sr.game.utils.observer.IObserver
                public void onEvent(Object sender, int event, Object... objects) {
                    if (event == 1 && SocialButtons.this.listener != null) {
                        SocialButtons.this.listener.joinToSocialCommunityClicked();
                    }
                }
            });
        }
        if (this.buttonGoToSocialCommunity != null) {
            this.buttonGoToSocialCommunity.addObserver(new IObserver() { // from class: mobi.sr.game.ui.garage.SocialButtons.7
                @Override // mobi.sr.game.utils.observer.IObserver
                public void onEvent(Object sender, int event, Object... objects) {
                    if (event == 1 && SocialButtons.this.listener != null) {
                        SocialButtons.this.listener.goToSocialCommunityClicked();
                    }
                }
            });
        }
    }

    public static SocialButtons newInstance() {
        SocialButtons instance = new SocialButtons();
        return instance;
    }

    public void showButtons() {
        if (this.buttons.size > 1) {
            this.buttonsVisible = true;
            float height = getHeight();
            int index = 0;
            int size = this.buttons.size;
            for (int i = 0; i < size; i++) {
                HighlightButton button = this.buttons.get(i);
                if (!button.isDisabled()) {
                    button.setPosition(0.0f, 0.0f);
                    button.setVisible(true);
                    button.setTouchable(Touchable.disabled);
                    button.clearActions();
                    button.addAction(Actions.sequence(Actions.moveTo(0.0f, (4.0f + height) * (index + 1), 0.35f, Interpolation.exp10), Actions.touchable(Touchable.enabled)));
                    index++;
                }
            }
        }
    }

    public void hideButtons() {
        if (this.buttons.size > 1) {
            this.buttonsVisible = false;
            int size = this.buttons.size;
            for (int i = 0; i < size; i++) {
                HighlightButton button = this.buttons.get(i);
                button.setTouchable(Touchable.disabled);
                button.clearActions();
                button.addAction(Actions.sequence(Actions.moveTo(0.0f, 0.0f, 0.35f, Interpolation.exp10), Actions.visible(false)));
            }
        }
    }

    public boolean isShownButtons() {
        return this.buttons.size <= 1 || this.buttonsVisible;
    }

    private void hideButtonsIfNeeds() {
        if (this.buttons.size > 1 && this.buttonsVisible) {
            hideButtons();
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        if (this.buttonParent != null) {
            return this.buttonParent.getPrefWidth();
        }
        return 0.0f;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        if (this.buttonParent != null) {
            return this.buttonParent.getPrefHeight();
        }
        return 0.0f;
    }

    public void setListener(SocialButtonsListener listener) {
        this.listener = listener;
    }

    public void setUnreadPrivateCount(int unreadCount) {
        if (this.buttonParent != this.buttonChat) {
            this.buttonParent.setHighlighted(unreadCount > 0);
            this.buttonChat.setHighlighted(unreadCount > 0);
        } else {
            this.buttonChat.setHighlighted(unreadCount > 0);
        }
    }

    public boolean isEnabledJoinToGameCommunity() {
        return this.buttonJoinToGameCommunity == null || !this.buttonJoinToGameCommunity.isDisabled();
    }

    public void setEnabledJoinToGameCommunity(boolean isEnabled) {
        if (this.buttonJoinToGameCommunity != null) {
            this.buttonJoinToGameCommunity.setDisabled(!isEnabled);
        }
    }

    public boolean isEnabledGoToGameCommunity() {
        return this.buttonGoToGameCommunity == null || !this.buttonGoToGameCommunity.isDisabled();
    }

    public void setEnabledGoToGameCommunity(boolean isEnabled) {
        if (this.buttonGoToGameCommunity != null) {
            this.buttonGoToGameCommunity.setDisabled(!isEnabled);
        }
    }

    public boolean isEnabledJoinToSocialCommunity() {
        return this.buttonJoinToSocialCommunity == null || !this.buttonJoinToSocialCommunity.isDisabled();
    }

    public void setEnabledJoinToSocialCommunity(boolean isEnabled) {
        if (this.buttonJoinToSocialCommunity != null) {
            this.buttonJoinToSocialCommunity.setDisabled(!isEnabled);
        }
    }

    public boolean isEnabledGoToSocialCommunity() {
        return this.buttonGoToSocialCommunity == null || !this.buttonGoToSocialCommunity.isDisabled();
    }

    public void setEnabledGoToSocialCommunity(boolean isEnabled) {
        if (this.buttonGoToSocialCommunity != null) {
            this.buttonGoToSocialCommunity.setDisabled(!isEnabled);
        }
    }
}
