package mobi.sr.game.ui.garage.chat.events;

import mobi.square.common.exception.GameException;
import mobi.sr.game.SRGame;
import mobi.sr.logic.chat.ChatMessage;
import mobi.sr.logic.chat.ChatRoom;
import mobi.sr.logic.chat.ChatRoomType;

/* JADX INFO: loaded from: classes3.dex */
public class ChatEvents {

    public static class OnNewMessageEvent {
        private ChatMessage message;
        private ChatRoom room;

        public OnNewMessageEvent(ChatRoom room, ChatMessage message) {
            this.room = room;
            this.message = message;
        }

        public OnNewMessageEvent(String roomID, ChatMessage message) {
            try {
                this.room = SRGame.getInstance().getUser().getChat().getRoomById(roomID);
                this.message = message;
            } catch (GameException ge) {
                ge.printStackTrace();
            }
        }

        public ChatRoom getRoom() {
            return this.room;
        }

        public ChatMessage getMessage() {
            return this.message;
        }
    }

    public static class OnMessageDelete extends OnNewMessageEvent {
        public OnMessageDelete(String roomID, ChatMessage message) {
            super(roomID, message);
        }

        public OnMessageDelete(ChatRoom room, ChatMessage message) {
            super(room, message);
        }
    }

    public static class OnAnswerEvent {
        private String name;

        public OnAnswerEvent(String name) {
            this.name = name;
        }

        public String getName() {
            return this.name;
        }
    }

    public static class OnRaceEvent {
        private long enemyID;

        public OnRaceEvent(long enemyID) {
            this.enemyID = enemyID;
        }

        public long getEnemyID() {
            return this.enemyID;
        }
    }

    public static class OnPrivateEvent {
        private ChatMessage message;

        public OnPrivateEvent(ChatMessage message) {
            this.message = message;
        }

        public ChatMessage getMessage() {
            return this.message;
        }
    }

    public static class OnRoomChanged {
        private ChatRoomType roomType;

        public OnRoomChanged(ChatRoomType roomType) {
            this.roomType = roomType;
        }

        public ChatRoomType getRoomType() {
            return this.roomType;
        }
    }
}
