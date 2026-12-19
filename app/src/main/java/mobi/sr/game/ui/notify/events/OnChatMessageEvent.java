package mobi.sr.game.ui.notify.events;

import mobi.sr.logic.chat.ChatMessage;
import mobi.sr.logic.chat.ChatRoom;

/* JADX INFO: loaded from: classes3.dex */
public class OnChatMessageEvent {
    private ChatMessage message;
    private ChatRoom room;

    public OnChatMessageEvent(ChatRoom room, ChatMessage message) {
        this.room = room;
        this.message = message;
    }

    public ChatMessage getMessage() {
        return this.message;
    }

    public ChatRoom getRoom() {
        return this.room;
    }
}
