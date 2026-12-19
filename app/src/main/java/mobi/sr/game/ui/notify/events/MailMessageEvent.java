package mobi.sr.game.ui.notify.events;

import java.util.List;
import mobi.sr.logic.mail.MailMessage;

/* JADX INFO: loaded from: classes3.dex */
public class MailMessageEvent {
    private MailMessage message;

    public static class OnUpdateUnreadCountEvent {
    }

    public MailMessageEvent(MailMessage message) {
        this.message = message;
    }

    public MailMessage getMessage() {
        return this.message;
    }

    public static class OnNewMailEvent extends MailMessageEvent {
        public OnNewMailEvent(MailMessage message) {
            super(message);
        }
    }

    public static class OnDeleteMailMessageEvent extends MailMessageEvent {
        public OnDeleteMailMessageEvent(MailMessage message) {
            super(message);
        }
    }

    public static class OnDeleteReadMailMessageEvent {
        private List<Long> IDs;

        public OnDeleteReadMailMessageEvent(List<Long> ids) {
            this.IDs = ids;
        }

        public List<Long> getIDs() {
            return this.IDs;
        }
    }

    public static class OnReadMailMessageEvent extends MailMessageEvent {
        public OnReadMailMessageEvent(MailMessage message) {
            super(message);
        }
    }

    public static class OnReadAllMailMessagesEvent {
        List<MailMessage> messages;

        public OnReadAllMailMessagesEvent(List<MailMessage> messages) {
            this.messages = messages;
        }

        public List<MailMessage> getMessages() {
            return this.messages;
        }
    }
}
