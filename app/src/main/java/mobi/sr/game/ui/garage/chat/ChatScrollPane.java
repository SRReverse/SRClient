package mobi.sr.game.ui.garage.chat;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.VerticalGroup;
import com.badlogic.gdx.utils.Array;
import mobi.sr.game.ui.base.SRScrollPane;
import mobi.sr.logic.chat.ChatMessage;
import mobi.sr.logic.chat.ChatRoom;
import mobi.sr.logic.chat.ChatRoomType;

/* JADX INFO: loaded from: classes3.dex */
public class ChatScrollPane extends SRScrollPane {
    private IChatMessageContainerListener chatMessageContainerListener;
    private VerticalGroup list;
    private SRScrollPane.SRScrollPaneListener listener;
    private Array<ChatMessageContainer> messages;
    private Array<ChatMessage> removedMessages;
    private boolean storeMessages;
    private Array<ChatMessageContainer> storedMessages;

    protected ChatScrollPane(Actor widget, VerticalGroup list) {
        super(widget);
        this.storeMessages = false;
        this.listener = new SRScrollPane.SRScrollPaneListener() { // from class: mobi.sr.game.ui.garage.chat.ChatScrollPane.1
            @Override // mobi.sr.game.ui.base.SRScrollPane.SRScrollPaneListener
            public void scrolled(float x, float y) {
                if (y > 0.01f) {
                    ChatScrollPane.this.storeMessages = true;
                } else {
                    ChatScrollPane.this.storeMessages = false;
                }
            }
        };
        this.chatMessageContainerListener = new IChatMessageContainerListener() { // from class: mobi.sr.game.ui.garage.chat.ChatScrollPane.2
            @Override // mobi.sr.game.ui.garage.chat.IChatMessageContainerListener
            public void expanded(long id) {
                for (int i = 0; i < ChatScrollPane.this.messages.size; i++) {
                    ChatMessageContainer message = (ChatMessageContainer) ChatScrollPane.this.messages.get(i);
                    if (message.getID() != id) {
                        message.setExpanded(false);
                    }
                }
            }
        };
        this.list = list;
        this.messages = new Array<>();
        this.storedMessages = new Array<>();
        this.removedMessages = new Array<>();
        this.storeMessages = false;
        setSRScrollPaneListener(this.listener);
    }

    public static ChatScrollPane newInstance() {
        final VerticalGroup _list = new VerticalGroup();
        _list.fill();
        _list.space(0.0f);
        Table t = new Table() { // from class: mobi.sr.game.ui.garage.chat.ChatScrollPane.3
            @Override // com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.utils.Cullable
            public void setCullingArea(Rectangle cullingArea) {
                super.setCullingArea(cullingArea);
                _list.setCullingArea(cullingArea);
            }
        };
        t.add(_list).expand().growX().top();
        ChatScrollPane instance = new ChatScrollPane(t, _list);
        return instance;
    }

    public void clearList() {
        this.list.clear();
        this.messages.clear();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup, com.badlogic.gdx.scenes.scene2d.utils.Layout
    public void validate() {
        super.validate();
        this.list.validate();
        for (int i = 0; i < this.messages.size; i++) {
            this.messages.get(i).validate();
        }
    }

    public void addMessage(ChatRoom chatRoom, ChatMessage message, ChatRoom currentRoom, boolean maxHeight) {
        ChatMessageContainer newMessage = new ChatMessageContainer(message);
        if (chatRoom.getType() == ChatRoomType.PRIVATE) {
            newMessage.setShowFor(true);
            newMessage.disableAnswerButton();
        }
        if (message.getFromUid() <= 0) {
            newMessage.disablePrivateButton();
            newMessage.disableRaceButton();
        }
        newMessage.setMaxHeight(maxHeight);
        newMessage.updateText();
        newMessage.setChatMessageContainerListener(this.chatMessageContainerListener);
        if (currentRoom != null && chatRoom.getId().equals(currentRoom.getId())) {
            if (!this.storeMessages) {
                addMessage(newMessage);
            } else {
                this.storedMessages.add(newMessage);
            }
        }
    }

    public void addMessage(ChatMessageContainer newMessage) {
        this.messages.add(newMessage);
        this.list.addActorAt(0, newMessage);
        this.list.invalidateHierarchy();
        newMessage.show();
        layout();
        setScrollPercentY(0.0f);
        validate();
    }

    public void removeMessage(ChatRoom chatRoom, ChatMessage message, ChatRoom currentRoom) {
        if (chatRoom.getId().equals(currentRoom.getId())) {
            if (this.storeMessages) {
                this.removedMessages.add(message);
                return;
            }
            for (int i = 0; i < this.messages.size; i++) {
                if (this.messages.get(i).getID() == message.getId()) {
                    this.messages.get(i).hide();
                    this.messages.removeValue(this.messages.get(i), true);
                    return;
                }
            }
        }
    }

    public void removeMessage(ChatMessage message) {
        for (int i = 0; i < this.messages.size; i++) {
            if (this.messages.get(i).getID() == message.getId()) {
                this.messages.get(i).hide();
                this.messages.removeValue(this.messages.get(i), true);
                return;
            }
        }
    }

    public void setStoreMessages(boolean store) {
        this.storeMessages = store;
    }

    public void showStoredMessages() {
        for (int i = 0; i < this.storedMessages.size; i++) {
            addMessage(this.storedMessages.get(i));
        }
        this.storedMessages.clear();
    }

    public void removeDeletedMessages() {
        for (int i = 0; i < this.removedMessages.size; i++) {
            removeMessage(this.removedMessages.get(i));
        }
        this.removedMessages.clear();
    }

    @Override // com.badlogic.gdx.scenes.scene2d.ui.ScrollPane, com.badlogic.gdx.scenes.scene2d.Group, com.badlogic.gdx.scenes.scene2d.Actor
    public void act(float delta) {
        super.act(delta);
        if (this.messages.size <= 0) {
            this.storeMessages = false;
        }
        if (!this.storeMessages) {
            showStoredMessages();
            removeDeletedMessages();
        }
    }
}
