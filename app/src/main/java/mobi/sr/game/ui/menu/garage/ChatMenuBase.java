package mobi.sr.game.ui.menu.garage;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.google.common.collect.Lists;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import mobi.square.common.exception.GameException;
import mobi.sr.game.SRGame;
import mobi.sr.game.logic.events.HeaderEvents;
import mobi.sr.game.res.SRSounds;
import mobi.sr.game.stages.GameStage;
import mobi.sr.game.statistics.Statistics;
import mobi.sr.game.ui.base.CompleteHandler;
import mobi.sr.game.ui.base.Image;
import mobi.sr.game.ui.garage.chat.ChatMessageContainer;
import mobi.sr.game.ui.garage.chat.ChatMessageInput;
import mobi.sr.game.ui.garage.chat.ChatScrollPane;
import mobi.sr.game.ui.garage.chat.events.ChatEvents;
import mobi.sr.game.ui.menu.MenuBase;
import mobi.sr.logic.chat.Chat;
import mobi.sr.logic.chat.ChatMessage;
import mobi.sr.logic.chat.ChatRoom;
import mobi.sr.logic.chat.ChatRoomType;
import mobi.sr.logic.user.UserInfo;
import net.engio.mbassy.listener.Handler;

/* JADX INFO: loaded from: classes.dex */
public class ChatMenuBase extends MenuBase {
    private static final float SOUND_NEW_CHAT_MESSAGE_FREEZE = 0.1f;
    private Image bg;
    private ChatMessageInput input;
    private ChatMenuListener listener;
    private ChatScrollPane pane;
    private ChatPrivateAnswer privateAnswer;
    private ChatRoom room;
    private Table root;
    private float soundFreeze;
    private Sound soundNewChatMessage;

    /* JADX INFO: loaded from: classes3.dex */
    public static abstract class ChatMenuListener extends MenuBase.AbstractMenuBaseListener {
        public abstract void sendClicked(ChatRoom chatRoom, String str);

        public abstract void sendPrivateClicked(ChatRoom chatRoom, long j, String str);

        public abstract void startRaceClicked(long j);
    }

    public ChatMenuBase(GameStage stage) {
        super(stage, false);
        TextureAtlas common = SRGame.getInstance().getAtlasCommon();
        this.soundNewChatMessage = SRGame.getInstance().getSound(SRSounds.NEW_CHAT_MESSAGE);
        this.bg = new Image(common.findRegion("chat_bg"));
        this.bg.setFillParent(true);
        addActor(this.bg);
        this.input = ChatMessageInput.newInstance();
        this.pane = ChatScrollPane.newInstance();
        this.root = new Table();
        this.root.setFillParent(true);
        this.root.padTop(25.0f);
        this.root.add(this.input).growX().row();
        this.root.add(this.pane).grow();
        addActor(this.root);
        this.room = null;
        try {
            Chat chat = SRGame.getInstance().getUser().getChat();
            this.room = chat.getRoom(ChatRoomType.PUBLIC);
        } catch (GameException ex) {
            Statistics.onError(ex);
        }
        addListeners();
        this.input.subscribe(this.input);
        subscribe(this);
    }

    public void addListeners() {
        this.input.setListener(new ChatMessageInput.ChatMessageInputListener() { // from class: mobi.sr.game.ui.menu.garage.ChatMenuBase.1
            @Override // mobi.sr.game.ui.garage.chat.ChatMessageInput.ChatMessageInputListener
            public void sendClicked(String message) {
                try {
                    ChatMessage chatMessage = SRGame.getInstance().getController().createMessage(message);
                    if (ChatMenuBase.this.privateAnswer == null) {
                        SRGame.getInstance().getController().sendChatMessage(ChatMenuBase.this.room.getType(), chatMessage);
                    } else {
                        SRGame.getInstance().getController().sendPrivateChatMessage(chatMessage, ChatMenuBase.this.privateAnswer.userInfo.getId());
                    }
                } catch (GameException e) {
                    e.printStackTrace();
                }
            }

            @Override // mobi.sr.game.ui.garage.chat.ChatMessageInput.ChatMessageInputListener
            public void cancelPrivateClicked() {
                ChatMenuBase.this.setPrivateAnswer(null);
            }
        });
    }

    public void setListener(ChatMenuListener listener) {
        super.setListener((MenuBase.MenuBaseListener) listener);
        this.listener = listener;
    }

    public void setChatRoom(ChatRoom room) {
        this.room = room;
        ChatMessageContainer.resetEvenFlag();
        this.pane.clearList();
        List<ChatMessage> list = Lists.reverse(Collections.synchronizedList(room.getMessages()));
        synchronized (list) {
            Iterator<ChatMessage> it = list.iterator();
            while (it.hasNext()) {
                this.pane.addMessage(room, it.next(), this.room, true);
            }
        }
        setPrivateAnswer(this.privateAnswer);
        this.pane.validate();
        SRGame.getInstance().getGlobalBus().post(new ChatEvents.OnRoomChanged(room.getType())).now();
    }

    public void onMessage(ChatRoom room, ChatMessage message) {
        this.pane.addMessage(room, message, this.room, false);
        if (isVisible() && this.soundFreeze == 0.0f) {
            this.soundFreeze = 0.1f;
            if (this.soundNewChatMessage != null) {
                this.soundNewChatMessage.play();
            }
        }
    }

    public void onDelete(ChatRoom room, ChatMessage message) {
        this.pane.removeMessage(room, message, this.room);
    }

    public void dispose() {
        unsubscribe(this);
        this.input.dispose();
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void preShow() {
        setVisible(true);
        super.preShow();
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void show(CompleteHandler handler) {
        super.show(handler);
        if (this.room != null) {
            setChatRoom(this.room);
        } else {
            try {
                Chat chat = SRGame.getInstance().getUser().getChat();
                ChatRoom chatRoom = chat.getRoom(ChatRoomType.PUBLIC);
                setChatRoom(chatRoom);
            } catch (GameException ex) {
                this.stage.handleGameException(ex);
            }
        }
        this.pane.setStoreMessages(false);
    }

    @Override // mobi.sr.game.ui.menu.MenuBase
    public void hide(CompleteHandler handler) {
        super.hide(handler);
        setVisible(false);
        this.pane.setStoreMessages(true);
        if (getStage() != null) {
            getStage().unfocusAll();
            Gdx.input.setOnscreenKeyboardVisible(false);
        }
    }

    @Override // mobi.sr.game.ui.menu.MenuBase, mobi.sr.game.ui.base.Container, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        if (isVisible()) {
            super.act(delta);
            if (this.soundFreeze > 0.0f) {
                this.soundFreeze -= delta;
                if (this.soundFreeze < 0.0f) {
                    this.soundFreeze = 0.0f;
                }
            }
        }
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void draw(Batch batch, float parentAlpha) {
        if (isVisible()) {
            super.draw(batch, parentAlpha);
        }
    }

    public void setAnswer(String answer) {
        this.input.setAnswer(answer);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setPrivateAnswer(ChatPrivateAnswer answer) {
        this.privateAnswer = answer;
        if (this.privateAnswer == null) {
            this.input.hidePrivateTo();
            if (this.room != null && this.room.getType() == ChatRoomType.PRIVATE) {
                this.input.setEnabledSendButton(false);
                return;
            } else {
                this.input.setEnabledSendButton(true);
                return;
            }
        }
        this.input.showPrivateTo(this.privateAnswer.getUserInfo());
        if (this.room != null && this.room.getType() == ChatRoomType.PRIVATE) {
            this.input.setEnabledSendButton(true);
        }
    }

    @Handler
    public void onAnswerEvent(ChatEvents.OnAnswerEvent event) {
        setAnswer(event.getName());
    }

    @Handler
    public void onChatCommonEvent(HeaderEvents.ChatCommonEvent event) {
        try {
            Chat chat = SRGame.getInstance().getUser().getChat();
            ChatRoom chatRoom = chat.getRoom(ChatRoomType.PUBLIC);
            setChatRoom(chatRoom);
        } catch (GameException ex) {
            this.stage.handleGameException(ex);
        }
    }

    @Handler
    public void onChatPrivateEvent(HeaderEvents.ChatPrivateEvent event) {
        try {
            Chat chat = SRGame.getInstance().getUser().getChat();
            ChatRoom chatRoom = chat.getRoom(ChatRoomType.PRIVATE);
            setChatRoom(chatRoom);
        } catch (GameException ex) {
            this.stage.handleGameException(ex);
        }
    }

    @Handler
    public void onPrivateAnswerEvent(ChatEvents.OnPrivateEvent event) {
        setPrivateAnswer(createPrivateAnswer(event.getMessage()));
    }

    private static ChatPrivateAnswer createPrivateAnswer(ChatMessage chatMessage) {
        if (chatMessage == null) {
            return null;
        }
        long userId = SRGame.getInstance().getUser().getId();
        if (chatMessage.getFromUid() != userId) {
            if (chatMessage.getFromUid() == -1) {
                return null;
            }
            ChatPrivateAnswer chatPrivateAnswer = new ChatPrivateAnswer();
            chatPrivateAnswer.setUserInfo(chatMessage.getFromUserInfo());
            chatPrivateAnswer.setMessageId(chatMessage.getId());
            return chatPrivateAnswer;
        }
        if (chatMessage.getToUid() == userId || chatMessage.getToUid() == -1 || chatMessage.getToUserInfo() == null) {
            return null;
        }
        ChatPrivateAnswer chatPrivateAnswer2 = new ChatPrivateAnswer();
        chatPrivateAnswer2.setUserInfo(chatMessage.getToUserInfo());
        chatPrivateAnswer2.setMessageId(chatMessage.getId());
        return chatPrivateAnswer2;
    }

    /* JADX INFO: loaded from: classes3.dex */
    public static class ChatPrivateAnswer {
        private long messageId;
        private UserInfo userInfo;

        private ChatPrivateAnswer() {
            this.messageId = -1L;
        }

        public UserInfo getUserInfo() {
            return this.userInfo;
        }

        public void setUserInfo(UserInfo userInfo) {
            this.userInfo = userInfo;
        }

        public boolean hasMessageId() {
            return this.messageId != -1;
        }

        public long getMessageId() {
            return this.messageId;
        }

        public void setMessageId(long messageId) {
            this.messageId = messageId;
        }
    }

    @Handler
    public void onNewMessage(ChatEvents.OnNewMessageEvent event) {
        ChatRoom room = event.getRoom();
        ChatMessage message = event.getMessage();
        onMessage(room, message);
    }

    @Handler
    public void onDeleteMessage(ChatEvents.OnMessageDelete event) {
        ChatMessage message = event.getMessage();
        ChatRoom room = event.getRoom();
        onDelete(room, message);
    }
}
