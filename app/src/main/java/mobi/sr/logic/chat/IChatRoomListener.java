package mobi.sr.logic.chat;

/* JADX INFO: loaded from: classes3.dex */
public interface IChatRoomListener {
    void onDelete(ChatRoom chatRoom, ChatMessage chatMessage);

    void onMessage(ChatRoom chatRoom, ChatMessage chatMessage);
}
