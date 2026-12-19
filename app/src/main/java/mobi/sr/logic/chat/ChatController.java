package mobi.sr.logic.chat;

import mobi.square.common.exception.GameException;
import mobi.sr.common.errors.Error;
import mobi.sr.logic.user.User;

/* JADX INFO: loaded from: classes3.dex */
public class ChatController implements IChatController {
    private final User parent;

    public ChatController(User parent) {
        this.parent = parent;
    }

    public boolean checkMessage(String roomId) {
        return this.parent.getChat().checkMessageRoomId(roomId);
    }

    @Override // mobi.sr.logic.chat.IChatController
    public void updateChat() throws GameException {
        this.parent.getChat().reset();
    }

    @Override // mobi.sr.logic.chat.IChatController
    public ChatMessage createMessage(String message) throws GameException {
        if (message == null || message.isEmpty()) {
            throw new GameException(Error.MESSAGE_IS_EMPTY);
        }
        return new ChatMessage(this.parent, message.trim());
    }

    @Override // mobi.sr.logic.chat.IChatController
    public String sendChatMessage(ChatRoomType type, ChatMessage message) throws GameException {
        if (!this.parent.getChat().isLoaded()) {
            throw new GameException(Error.CHAT_NOT_LOADED);
        }
        if (this.parent.getChat().getRoom(type).isLocked()) {
            throw new GameException(Error.ROOM_IS_LOCKED);
        }
        if (this.parent.getChat().getRoom(type).isBanned()) {
            throw new GameException(Error.YOU_BANNED_IN_THIS_ROOM);
        }
        return this.parent.getChat().getRoom(type).getId();
    }

    @Override // mobi.sr.logic.chat.IChatController
    public String sendPrivateChatMessage(ChatMessage message, long toUid) throws GameException {
        if (this.parent.getChat().isLoaded()) {
            return this.parent.getChat().getRoom(ChatRoomType.PRIVATE).getId();
        }
        throw new GameException(Error.CHAT_NOT_LOADED);
    }

    @Override // mobi.sr.logic.chat.IChatController
    public boolean deleteChatMessage(String roomId, long messageId) throws GameException {
        switch (this.parent.getInfo().getType()) {
            case ADMIN:
            case CHAT_ADMIN:
            case CHAT_MODERATOR:
                return true;
            default:
                return false;
        }
    }

    @Override // mobi.sr.logic.chat.IChatController
    public void onNewChatMessage(String roomId, ChatMessage message) {
        try {
            this.parent.getChat().addMessage(roomId, message);
        } catch (GameException e) {
            e.printStackTrace();
        }
    }

    @Override // mobi.sr.logic.chat.IChatController
    public void onDeleteChatMessage(String roomId, long messageId) {
        try {
            this.parent.getChat().deleteMessage(roomId, messageId);
        } catch (GameException e) {
            e.printStackTrace();
        }
    }

    public ChatMessage getMessage(String roomId, long messageId) {
        try {
            return this.parent.getChat().getMessage(roomId, messageId);
        } catch (GameException ge) {
            ge.printStackTrace();
            return null;
        }
    }

    @Override // mobi.sr.logic.chat.IChatController
    public String getTelegramRegistration() throws GameException {
        return null;
    }
}
