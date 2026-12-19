package mobi.sr.logic.chat;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import mobi.square.common.exception.GameException;
import mobi.square.common.proto.ProtoConvertor;
import mobi.sr.common.errors.Error;

/* JADX INFO: loaded from: classes3.dex */
public class Chat implements ProtoConvertor<mobi.sr.common.proto.compiled.Chat.ChatProto> {
    private HashMap<ChatRoomType, ChatRoom> rooms;

    public Chat() {
        this.rooms = null;
        this.rooms = new HashMap<>();
    }

    public void addRoom(ChatRoom room) {
        this.rooms.put(room.getType(), room);
    }

    public ChatRoom getRoom(ChatRoomType type) throws GameException {
        if (!isLoaded()) {
            throw new GameException(Error.CHAT_NOT_LOADED);
        }
        if (this.rooms.containsKey(type)) {
            return this.rooms.get(type);
        }
        throw new GameException(Error.ROOM_NOT_FOUND);
    }

    public ChatRoom getRoomById(String roomId) throws GameException {
        if (!isLoaded()) {
            throw new GameException(Error.CHAT_NOT_LOADED);
        }
        Collection<ChatRoom> values = this.rooms.values();
        for (ChatRoom chatRoom : values) {
            if (chatRoom.getId().equals(roomId)) {
                return chatRoom;
            }
        }
        throw new GameException(Error.ROOM_NOT_FOUND);
    }

    public boolean isLoaded() {
        if (this.rooms.size() == 0) {
            return false;
        }
        Collection<ChatRoom> values = this.rooms.values();
        for (ChatRoom chatRoom : values) {
            if (!chatRoom.isLoaded()) {
                return false;
            }
        }
        return true;
    }

    public boolean checkMessageRoomId(String roomId) {
        Collection<ChatRoom> values = this.rooms.values();
        for (ChatRoom chatRoom : values) {
            if (chatRoom.getId().equals(roomId)) {
                return true;
            }
        }
        return false;
    }

    void addMessage(String roomId, ChatMessage message) throws GameException {
        getRoomById(roomId).addMessage(message);
    }

    void deleteMessage(String roomId, long messageId) throws GameException {
        getRoomById(roomId).removeMessage(messageId);
    }

    public ChatMessage getMessage(String roomId, long messageID) throws GameException {
        return getRoomById(roomId).getMessageByID(messageID);
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void fromProto(mobi.sr.common.proto.compiled.Chat.ChatProto proto) {
        reset();
        List<mobi.sr.common.proto.compiled.Chat.ChatRoomProto> list = proto.getRoomsList();
        for (mobi.sr.common.proto.compiled.Chat.ChatRoomProto chatRoomProto : list) {
            ChatRoom room = ChatRoom.newInstance(chatRoomProto);
            this.rooms.put(room.getType(), room);
        }
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public mobi.sr.common.proto.compiled.Chat.ChatProto toProto() {
        mobi.sr.common.proto.compiled.Chat.ChatProto.Builder builder = mobi.sr.common.proto.compiled.Chat.ChatProto.newBuilder();
        Collection<ChatRoom> values = this.rooms.values();
        for (ChatRoom chatRoom : values) {
            builder.addRooms(chatRoom.toProto());
        }
        return builder.build();
    }

    @Override // mobi.square.common.proto.ProtoConvertor
    public void reset() {
        this.rooms.clear();
    }
}
