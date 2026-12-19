package mobi.sr.game.ui.garage.chat;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.actions.TemporalAction;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import mobi.sr.game.ColorSchema;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.base.AdaptiveLabel;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.garage.chat.events.ChatEvents;
import mobi.sr.logic.chat.ChatMessage;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class ChatMessageContainer extends Container {
    public static final float EXPAND_DURATION = 0.25f;
    private Arrow arrow;
    private Image bg;
    private IChatMessageContainerListener chatMessageContainerListener;
    private ChatMessage message;
    private String messageSender;
    private ChatMessagePanel panel;
    private AdaptiveLabel text;
    private float y;
    private static boolean evenMessage = false;
    private boolean isExpanded = false;
    private boolean showFor = false;
    private float prefHeight = 0.0f;
    private boolean isMaxHeight = false;
    private TextureAtlas atlasCommon = SRGame.getInstance().getAtlasCommon();

    public ChatMessageContainer(final ChatMessage message) {
        evenMessage = !evenMessage;
        this.bg = new Image(this.atlasCommon.findRegion("chat_message_even_bg"));
        this.bg.setFillParent(true);
        if (evenMessage) {
            addActor(this.bg);
        }
        this.messageSender = message.getFromUserInfo().getName();
        this.message = message;
        BitmapFont font = SRGame.getInstance().getFontTahoma();
        font.getData().markupEnabled = true;
        this.text = AdaptiveLabel.newInstance("", font, Color.WHITE, 40.0f);
        this.text.setWrap(true);
        this.arrow = new Arrow();
        this.panel = new ChatMessagePanel();
        Table t = new Table();
        t.add(this.text).pad(15.0f).padLeft(25.0f).grow();
        t.add(this.arrow).width(30.0f).growY().padTop(1.0f).padBottom(1.0f);
        t.setFillParent(true);
        addActor(t);
        addActor(this.panel);
        addListener(new ClickListener() { // from class: mobi.sr.game.ui.garage.chat.ChatMessageContainer.1
            @Override // com.badlogic.gdx.scenes.scene2d.utils.ClickListener
            public void clicked(InputEvent event, float x, float y) {
                if (message.getFromUid() != SRGame.getInstance().getUser().getId() && message.getFromUid() != -1) {
                    ChatMessageContainer.this.expand();
                }
            }
        });
        this.panel.setListener(new ChatMessagePanel.IChatMessagePanelListener() { // from class: mobi.sr.game.ui.garage.chat.ChatMessageContainer.2
            @Override // mobi.sr.game.ui.garage.chat.ChatMessagePanel.IChatMessagePanelListener
            public void answerPressed() {
                String name = message.getFromUserInfo().getName();
                if (name.isEmpty()) {
                    name = String.valueOf(message.getFromUid());
                }
                SRGame.getInstance().getGlobalBus().post(new ChatEvents.OnAnswerEvent(name)).now();
            }

            @Override // mobi.sr.game.ui.garage.chat.ChatMessagePanel.IChatMessagePanelListener
            public void racePressed() {
                SRGame.getInstance().getGlobalBus().post(new ChatEvents.OnRaceEvent(message.getFromUid())).now();
            }

            @Override // mobi.sr.game.ui.garage.chat.ChatMessagePanel.IChatMessagePanelListener
            public void privatePressed() {
                SRGame.getInstance().getGlobalBus().post(new ChatEvents.OnPrivateEvent(message)).now();
            }
        });
        setVisible(false);
        update();
        setPosition(0.0f, 0.0f);
    }

    private void update() {
        SRGame.getInstance().getUser().getId();
        updateText();
        if (this.message.getFromUid() == SRGame.getInstance().getUser().getId() || this.message.getFromUid() == -1) {
            this.arrow.setVisible(false);
        }
    }

    public void updateText() {
        User user = SRGame.getInstance().getUser();
        String prompt = this.messageSender;
        if (this.showFor && this.message.getFromUid() == user.getId()) {
            prompt = String.format("%s %s", SRGame.getInstance().getString("L_CHAT_ITEM_FOR", new Object[0]), this.message.getToUserInfo().getName());
        }
        String colorPrompt = ColorSchema.CHAT_USER_COLOR_STRING;
        String colorMessage = ColorSchema.CHAT_DEFAULT_COLOR_STRING;
        if (this.message.getMessage().contains(user.getInfo().getName())) {
            colorMessage = ColorSchema.CHAT_ABOUT_ME_COLOR_STRING;
        }
        if (this.message.getFromUid() == SRGame.getInstance().getUser().getId()) {
            colorPrompt = ColorSchema.CHAT_ME_COLOR_STRING;
        }
        if (this.message.getFromUserInfo().getType().isPrivileges() || this.message.getFromUid() == -1) {
            colorPrompt = ColorSchema.CHAT_ADMIN_COLOR_STRING;
        }
        String fullText = String.format("%s%s:[]  %s%s[]", colorPrompt, prompt, colorMessage, this.message.getMessage());
        this.text.setText(fullText);
    }

    public void setShowFor(boolean show) {
        this.showFor = show;
    }

    public void setMaxHeight(boolean maxHeight) {
        this.isMaxHeight = maxHeight;
    }

    public boolean isMaxHeight() {
        return this.isMaxHeight;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Actor
    public void setBounds(float x, float y, float width, float height) {
        if (this.isExpanded) {
            super.setBounds(getX(), y, width, height);
        } else {
            super.setBounds(x, y, width, height);
        }
        this.y = y;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void layout() {
        super.layout();
        this.panel.setPosition(getWidth(), 0.0f);
        this.panel.updateHeight(getPrefHeight());
    }

    public void expand() {
        if (this.isMaxHeight) {
            if (this.isExpanded) {
                this.isExpanded = false;
                clearActions();
                addAction(Actions.moveTo(0.0f, this.y, 0.25f, Interpolation.sine));
                this.arrow.show();
                this.panel.hideArrow();
                return;
            }
            this.panel.blink(0.2f);
            this.isExpanded = true;
            clearActions();
            addAction(Actions.moveTo(-this.panel.getWidth(), this.y, 0.25f, Interpolation.sine));
            this.arrow.hide();
            this.panel.showArrow();
            if (this.chatMessageContainerListener != null) {
                this.chatMessageContainerListener.expanded(getID());
            }
        }
    }

    public void setExpanded(boolean expanded) {
        if (this.isMaxHeight) {
            this.isExpanded = expanded;
            if (this.isExpanded) {
                clearActions();
                addAction(Actions.moveTo(-this.panel.getWidth(), getY(), 0.25f, Interpolation.sine));
                this.arrow.hide();
                this.panel.showArrow();
                return;
            }
            clearActions();
            addAction(Actions.moveTo(0.0f, getY(), 0.25f, Interpolation.sine));
            this.arrow.show();
            this.panel.hideArrow();
        }
    }

    public ChatMessage getChatMessage() {
        return this.message;
    }

    public String getMessage() {
        return this.message.getMessage();
    }

    public long getID() {
        return this.message.getId();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.Actor
    public float getHeight() {
        return getPrefHeight();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        float height = Math.max(this.text.getPrefHeight(), this.panel.getPrefHeight());
        if (this.isMaxHeight) {
            return height;
        }
        float height2 = this.prefHeight;
        return height2;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        if (getParent() != null) {
            return getParent().getWidth();
        }
        return 1920.0f;
    }

    public void setChatMessageContainerListener(IChatMessageContainerListener listener) {
        this.chatMessageContainerListener = listener;
    }

    public void show() {
        setVisible(true);
        if (!this.isMaxHeight) {
            clearActions();
            this.prefHeight = 0.0f;
            this.isMaxHeight = false;
            TemporalAction action = new TemporalAction() { // from class: mobi.sr.game.ui.garage.chat.ChatMessageContainer.3
                @Override // com.badlogic.gdx.scenes.scene2d.actions.TemporalAction
                protected void update(float percent) {
                    ChatMessageContainer.this.prefHeight = Math.max(ChatMessageContainer.this.text.getPrefHeight(), ChatMessageContainer.this.panel.getPrefHeight()) * percent;
                    ChatMessageContainer.this.invalidateHierarchy();
                }

                @Override // com.badlogic.gdx.scenes.scene2d.actions.TemporalAction
                protected void end() {
                    super.end();
                    ChatMessageContainer.this.isMaxHeight = true;
                }
            };
            action.setDuration(0.5f);
            action.setInterpolation(Interpolation.sine);
            addAction(action);
        }
    }

    public void hide() {
        clearActions();
        this.isMaxHeight = false;
        this.prefHeight = Math.max(this.text.getPrefHeight(), this.panel.getPrefHeight());
        TemporalAction action = new TemporalAction() { // from class: mobi.sr.game.ui.garage.chat.ChatMessageContainer.4
            @Override // com.badlogic.gdx.scenes.scene2d.actions.TemporalAction
            protected void update(float percent) {
                ChatMessageContainer.this.prefHeight = Math.max(ChatMessageContainer.this.text.getPrefHeight(), ChatMessageContainer.this.panel.getPrefHeight()) * (1.0f - percent);
                ChatMessageContainer.this.invalidateHierarchy();
            }

            @Override // com.badlogic.gdx.scenes.scene2d.actions.TemporalAction
            protected void end() {
                super.end();
                ChatMessageContainer.this.remove();
            }
        };
        action.setDuration(0.5f);
        action.setInterpolation(Interpolation.sine);
        addAction(action);
    }

    public void disableAnswerButton() {
        this.panel.disableAnswerButton();
    }

    public void enableAnswerButton() {
        this.panel.enableAnswerButton();
    }

    public void disablePrivateButton() {
        this.panel.disablePrivateButton();
    }

    public void enablePrivateButton() {
        this.panel.enablePrivateButton();
    }

    public void disableRaceButton() {
        this.panel.disableRaceButton();
    }

    public void enableRaceButton() {
        this.panel.enableRaceButton();
    }

    public static void resetEvenFlag() {
        evenMessage = false;
    }

    private static class Arrow extends Table {
        private Image arrowLeft;
        private Image bg;

        public Arrow() {
            TextureAtlas common = SRGame.getInstance().getAtlasCommon();
            this.bg = new Image(common.findRegion("chat_item_arrow_bg"));
            this.arrowLeft = new Image(common.findRegion("chat_item_arrow_left"));
            addActor(this.bg);
            this.bg.setFillParent(true);
            add(this.arrowLeft).expand();
            show(0.0f);
        }

        public void show() {
            show(0.25f);
        }

        public void show(float duration) {
            clearActions();
            this.bg.addAction(Actions.alpha(1.0f, duration, Interpolation.sine));
            this.arrowLeft.clearActions();
            this.arrowLeft.addAction(Actions.alpha(1.0f, duration, Interpolation.sine));
        }

        public void hide() {
            hide(0.25f);
        }

        public void hide(float duration) {
            clearActions();
            this.bg.addAction(Actions.alpha(0.0f, duration, Interpolation.sine));
            this.arrowLeft.clearActions();
            this.arrowLeft.addAction(Actions.alpha(0.0f, duration, Interpolation.sine));
        }
    }
}
