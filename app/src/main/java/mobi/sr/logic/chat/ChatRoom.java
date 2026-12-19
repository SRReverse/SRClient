package mobi.sr.logic.chat;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class ChatRoom implements ProtoConvertor<mobi.sr.common.proto.compiled.Chat.ChatRoomProto> {
    private int capacity;
    private String id;
    private boolean isBanned;
    private boolean isLoaded;
    private boolean isLocked;
    private List<IChatRoomListener> listeners;
    private List<ChatMessage> messages;
    private ChatRoomType type;

    private ChatRoom(ChatRoomType type, String roomId) {
        this.capacity = 47;
        this.id = null;
        this.type = ChatRoomType.LOCKED;
        this.messages = null;
        this.isLoaded = false;
        this.isLocked = true;
        this.isBanned = false;
        this.listeners = null;
        this.type = type;
        this.id = roomId;
        this.messages = new ArrayList();
        this.listeners = new LinkedList();
    }

    private ChatRoom() {
        this.capacity = 47;
        this.id = null;
        this.type = ChatRoomType.LOCKED;
        this.messages = null;
        this.isLoaded = false;
        this.isLocked = true;
        this.isBanned = false;
        this.listeners = null;
        this.messages = new ArrayList();
        this.listeners = new LinkedList();
    }

    public static String getPrivateId(long uid) {
        return ChatRoomType.PRIVATE.toString() + uid;
    }

    public static ChatRoom createPublic(String lang) {
        String roomId = ChatRoomType.PUBLIC.toString() + lang;
        ChatRoom instance = new ChatRoom(ChatRoomType.PUBLIC, roomId);
        instance.setLocked(false);
        return instance;
    }

    public static ChatRoom createTaxi(User user) {
        String roomId = ChatRoomType.TAXI.toString();
        ChatRoom instance = new ChatRoom(ChatRoomType.TAXI, roomId);
        instance.setLocked(true);
        return instance;
    }

    public static ChatRoom createPrivate(User user) {
        String roomId = ChatRoomType.PRIVATE.toString() + user.getId();
        ChatRoom instance = new ChatRoom(ChatRoomType.PRIVATE, roomId);
        instance.setLocked(false);
        return instance;
    }

    public static ChatRoom newInstance(mobi.sr.common.proto.compiled.Chat.ChatRoomProto proto) {
        ChatRoom instance = new ChatRoom();
        instance.fromProto(proto);
        return instance;
    }

    public void load(List<ChatMessage> messages) {
        this.messages.clear();
        this.messages.addAll(messages);
        this.isLoaded = true;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    void addMessage(ChatMessage message) {
        if (!isLocked()) {
            this.messages.add(0, message);
            notifyListenersOnNew(message);
            while (this.messages.size() > this.capacity) {
                long id = this.messages.get(this.messages.size() - 1).getId();
                removeMessage(id);
                this.messages.remove(Long.valueOf(id));
            }
        }
    }

    void removeMessage(long messageId) {
        Iterator<ChatMessage> iterator = this.messages.iterator();
        while (iterator.hasNext()) {
            ChatMessage chatMessage = iterator.next();
            if (chatMessage.getId() == messageId) {
                iterator.remove();
                notifyListenersOnDelete(chatMessage);
                return;
            }
        }
    }

    public ChatMessage getMessageByID(long id) {
        for (ChatMessage message : this.messages) {
            if (message.getId() == id) {
                return message;
            }
        }
        return null;
    }

    public void addListener(IChatRoomListener listener) {
        this.listeners.add(listener);
    }

    public void removeListener(IChatRoomListener listener) {
        this.listeners.remove(listener);
    }

    public void clearLsteners() {
        this.listeners.clear();
    }

    private void notifyListenersOnNew(ChatMessage message) {
        for (IChatRoomListener iChatRoomListener : this.listeners) {
            iChatRoomListener.onMessage(this, message);
        }
    }

    private void notifyListenersOnDelete(ChatMessage message) {
        for (IChatRoomListener iChatRoomListener : this.listeners) {
            iChatRoomListener.onDelete(this, message);
        }
    }

    public String getId() {
        return this.id;
    }

    public ChatRoomType getType() {
        return this.type;
    }

    public List<ChatMessage> getMessages() {
        return this.messages;
    }

    public boolean isLoaded() {
        return this.isLoaded;
    }

    public boolean isLocked() {
        return this.isLocked;
    }

    public void setLocked(boolean isLocked) {
        this.isLocked = isLocked;
    }

    public boolean isBanned() {
        return this.isBanned;
    }

    public void setBanned(boolean banned) {
        this.isBanned = banned;
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(mobi.sr.common.proto.compiled.Chat.ChatRoomProto proto) {
        reset();
        this.id = proto.getId();
        this.type = ChatRoomType.valueOf(proto.getType().toString());
        List<mobi.sr.common.proto.compiled.Chat.ChatMessageProto> list = proto.getMessagesList();
        this.isLocked = proto.getIsLocked();
        for (int i = list.size() - 1; i >= 0; i--) {
            addMessage(ChatMessage.newInstance(list.get(i)));
        }
        this.isLoaded = proto.getIsLoaded();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.Chat.ChatRoomProto toProto() {
        mobi.sr.common.proto.compiled.Chat.ChatRoomProto.Builder builder = mobi.sr.common.proto.compiled.Chat.ChatRoomProto.newBuilder();
        builder.setId(this.id);
        builder.setType(mobi.sr.common.proto.compiled.Chat.ChatRoomType.valueOf(this.type.toString()));
        for (ChatMessage message : this.messages) {
            builder.addMessages(message.toProto());
        }
        builder.setIsLoaded(this.isLoaded);
        builder.setIsLocked(this.isLocked);
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.messages.clear();
    }
}
