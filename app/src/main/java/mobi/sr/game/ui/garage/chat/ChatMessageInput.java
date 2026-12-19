package mobi.sr.game.ui.garage.chat;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Disposable;
import mobi.sr.game.SRGame;
import mobi.sr.game.ui.AbstractInputLine;
import mobi.sr.game.ui.base.Container;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.base.VExpandableContainer;
import mobi.sr.logic.user.UserInfo;

/* JADX INFO: loaded from: classes3.dex */
public class ChatMessageInput extends Container implements Disposable {
    private Image background;
    private ChatInputLine chatInputLine;
    private ChatPrivateToWidget chatPrivateToWidget;
    private VExpandableContainer<ChatPrivateToWidget> containerChatPrivateToWidget;
    private ChatMessageInputListener listener;
    private Table root;

    public interface ChatMessageInputListener {
        void cancelPrivateClicked();

        void sendClicked(String str);
    }

    private ChatMessageInput() {
        TextureAtlas common = SRGame.getInstance().getAtlasCommon();
        this.background = new Image(common.createPatch("chat_message_input_bg"));
        this.background.setFillParent(true);
        addActor(this.background);
        this.root = new Table();
        this.root.setFillParent(true);
        addActor(this.root);
        this.chatPrivateToWidget = ChatPrivateToWidget.newInstance();
        this.containerChatPrivateToWidget = new VExpandableContainer<>(this.chatPrivateToWidget);
        this.containerChatPrivateToWidget.setDuration(0.2f);
        this.containerChatPrivateToWidget.fold();
        this.chatInputLine = ChatInputLine.newInstance();
        this.root.add(this.containerChatPrivateToWidget).growY().pad(10.0f);
        this.root.add(this.chatInputLine).grow();
        addListeners();
    }

    public void reset() {
        hidePrivateTo();
        setText("");
    }

    private void addListeners() {
        this.chatPrivateToWidget.setListener(new ChatPrivateToWidget.ChatPrivateToWidgetListener() { // from class: mobi.sr.game.ui.garage.chat.ChatMessageInput.1
            @Override // mobi.sr.game.ui.garage.chat.ChatPrivateToWidget.ChatPrivateToWidgetListener
            public void closeClicked() {
                if (ChatMessageInput.this.listener != null) {
                    ChatMessageInput.this.listener.cancelPrivateClicked();
                }
            }
        });
        this.chatInputLine.setListener(new AbstractInputLine.InputLineListener() { // from class: mobi.sr.game.ui.garage.chat.ChatMessageInput.2
            @Override // mobi.sr.game.ui.AbstractInputLine.InputLineListener
            public void sendClicked(String message) {
                if (ChatMessageInput.this.listener != null) {
                    ChatMessageInput.this.listener.sendClicked(message);
                    if (ChatMessageInput.this.getStage() != null) {
                        ChatMessageInput.this.getStage().unfocusAll();
                        Gdx.input.setOnscreenKeyboardVisible(false);
                    }
                }
            }
        });
    }

    public static ChatMessageInput newInstance() {
        ChatMessageInput instance = new ChatMessageInput();
        return instance;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefWidth() {
        return 0.0f;
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public float getPrefHeight() {
        return this.root.getPrefHeight();
    }

    public void setAnswer(String name) {
        this.chatInputLine.setAnswer(name);
    }

    public void setText(String text) {
        this.chatInputLine.setText(text);
    }

    public boolean isEnabledSendButton() {
        return this.chatInputLine.isEnabledSendButton();
    }

    public void setEnabledSendButton(boolean isEnabledSendButton) {
        this.chatInputLine.setEnabledSendButton(isEnabledSendButton);
    }

    public void showPrivateTo(UserInfo toUserInfo) {
        if (toUserInfo == null) {
            throw new IllegalArgumentException("toUserInfo cannot be null");
        }
        this.chatPrivateToWidget.setToUserInfo(toUserInfo);
        this.containerChatPrivateToWidget.expandAnimate();
    }

    public void hidePrivateTo() {
        this.containerChatPrivateToWidget.foldAnimate();
    }

    public void setListener(ChatMessageInputListener listener) {
        this.listener = listener;
    }

    @Override // com.badlogic.gdx.utils.Disposable
    public void dispose() {
        this.chatPrivateToWidget.dispose();
    }
}
